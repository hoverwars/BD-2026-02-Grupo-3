package com.grupo3.flights.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.grupo3.flights.model.BookedFlight;
import com.grupo3.flights.model.ClientTicket;
import com.grupo3.flights.model.Itinerary;
import com.grupo3.flights.model.ClientFlight;
import com.grupo3.flights.model.ClientFlightRowEntity;
import com.grupo3.flights.model.ClientFlights;
import com.grupo3.flights.model.FlightSaleEntity;
import com.grupo3.flights.model.FlightStop;
import com.grupo3.flights.model.FrequentDestination;
import com.grupo3.flights.model.InvoiceEntity;
import com.grupo3.flights.model.Luggage;
import com.grupo3.flights.model.LuggageRequest;
import com.grupo3.flights.model.PaymentRequest;
import com.grupo3.flights.model.PurchaseReceipt;
import com.grupo3.flights.model.PurchaseRequest;
import com.grupo3.flights.model.PurchaseSummary;
import com.grupo3.flights.model.PurchaseSummaryEntity;
import com.grupo3.flights.model.SegmentEntity;
import com.grupo3.flights.model.TicketEntity;
import com.grupo3.flights.persistence.IPurchaseRepository;

@Service
public class PurchaseService implements IPurchaseService {

    private static final Set<String> STATUSES_ON_SALE = Set.of("Programado", "Retrasado");
    private static final String SEGMENT_STATUS = "Confirmado";
    private static final String TRAVEL_CLASS = "Economica";
    private static final String SEAT_LETTERS = "ABCDEF";

    private final IPurchaseRepository purchases;
    private final IFlightService flights;
    private final ILuggageService luggageService;
    private final IPaymentService payments;
    private final Clock clock;

    public PurchaseService(IPurchaseRepository purchases, IFlightService flights,
            ILuggageService luggageService, IPaymentService payments, Clock clock) {
        this.purchases = purchases;
        this.flights = flights;
        this.luggageService = luggageService;
        this.payments = payments;
        this.clock = clock;
    }

    /**
     * Any exception rolls back every insert. READ_COMMITTED makes the seats read after a flight is
     * locked include those sold by the purchase that held the lock before.
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PurchaseReceipt purchase(int clientId, PurchaseRequest request) {
        List<Integer> flightIds = request.flightIds();
        ItineraryValidator.validateFlightIds(flightIds, "flightIds");
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        PaymentRequest payment = PaymentValidator.validate(request.payment(), YearMonth.from(now));
        List<LuggageRequest> luggage = request.luggage() == null ? List.of() : request.luggage();

        Map<Integer, FlightSaleEntity> sales = lockFlightsOnSale(flightIds, now);
        Itinerary itinerary = flights.findItinerary(flightIds);
        List<BookedFlight> booked = itinerary.flights().stream()
                .map(flight -> new BookedFlight(flight, firstFreeSeat(sales.get(flight.id()))))
                .toList();

        int invoiceId = purchases.insertInvoice(
                new InvoiceEntity(null, itinerary.price(), now, payment.method(), clientId));
        int ticketId = purchases.insertTicket(
                new TicketEntity(null, now, itinerary.price(), clientId, invoiceId));
        // One segment per flight, in travel order.
        for (BookedFlight flight : booked) {
            purchases.insertSegment(new SegmentEntity(
                    null, flight.seat(), SEGMENT_STATUS, TRAVEL_CLASS, ticketId, flight.flight().id()));
        }
        luggageService.addToTicket(ticketId, luggage);

        // Last step, so the client is only charged for a ticket that could be written.
        payments.charge(payment, itinerary.price());

        return new PurchaseReceipt(invoiceId, ticketId, now, itinerary.price(), payment.method(),
                TRAVEL_CLASS, luggage.size(), booked);
    }

    /**
     * Locks the flights by ascending id, so two purchases sharing flights cannot block each other.
     */
    private Map<Integer, FlightSaleEntity> lockFlightsOnSale(List<Integer> flightIds, LocalDateTime now) {
        Map<Integer, FlightSaleEntity> sales = new HashMap<>();
        for (int flightId : flightIds.stream().sorted().distinct().toList()) {
            FlightSaleEntity flight = purchases.lockFlight(flightId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.FLIGHT_NOT_FOUND));
            if (!STATUSES_ON_SALE.contains(flight.status())
                    || !LocalDateTime.of(flight.date(), flight.departureTime()).isAfter(now)) {
                throw new BusinessException(ErrorCode.FLIGHT_NOT_AVAILABLE);
            }
            sales.put(flightId, flight);
        }
        return sales;
    }

    /** A ticket can be cancelled until its first flight departs, delay included. */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void cancel(int clientId, int ticketId) {
        // The lock makes a second cancellation of the ticket wait, then not find it.
        int invoiceId = purchases.lockTicket(ticketId, clientId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TICKET_NOT_FOUND));
        LocalDateTime now = LocalDateTime.now(clock);
        if (purchases.findDepartures(ticketId).stream().anyMatch(departure -> !departure.isAfter(now))) {
            throw new BusinessException(ErrorCode.TICKET_NOT_CANCELLABLE);
        }

        // Each row is deleted before the one its foreign key points to.
        luggageService.removeFromTicket(ticketId);
        purchases.deleteSegments(ticketId);
        purchases.deleteTicket(ticketId);
        purchases.deleteInvoice(invoiceId);
    }

    /** A ticket stays upcoming until its last flight departs. */
    @Override
    public ClientFlights findFlights(int clientId) {
        // The rows of a ticket follow each other; the map keeps their order.
        Map<Integer, List<ClientFlightRowEntity>> rowsByTicket = purchases.findFlightsByClient(clientId)
                .stream()
                .collect(Collectors.groupingBy(
                        ClientFlightRowEntity::ticketId, LinkedHashMap::new, Collectors.toList()));

        LocalDateTime now = LocalDateTime.now(clock);
        List<ClientTicket> upcoming = new ArrayList<>();
        List<ClientTicket> past = new ArrayList<>();
        for (List<ClientFlightRowEntity> rows : rowsByTicket.values()) {
            ClientTicket ticket = toTicket(rows, now);
            boolean flying = ticket.flights().stream().anyMatch(flight -> departure(flight).isAfter(now));
            (flying ? upcoming : past).add(ticket);
        }

        Comparator<ClientTicket> byDeparture =
                Comparator.comparing(ticket -> departure(ticket.flights().getFirst()));
        upcoming.sort(byDeparture);
        past.sort(byDeparture.reversed());
        return new ClientFlights(upcoming, past);
    }

    @Override
    public PurchaseSummary summarize(int clientId) {
        PurchaseSummaryEntity summary = purchases.summarize(clientId);
        return new PurchaseSummary(summary.tickets(), summary.totalSpent(), summary.averagePrice(),
                summary.highestPrice());
    }

    @Override
    public List<FrequentDestination> findFrequentDestinations(int clientId) {
        return purchases.findFrequentDestinations(clientId).stream()
                .map(destination -> new FrequentDestination(
                        destination.airportCode(), destination.city(), destination.visits()))
                .toList();
    }

    private static ClientTicket toTicket(List<ClientFlightRowEntity> rows, LocalDateTime now) {
        // The view repeats a segment once per bag, and a bag once per segment.
        Map<Integer, ClientFlight> flights = new LinkedHashMap<>();
        Map<String, Luggage> luggage = new LinkedHashMap<>();
        for (ClientFlightRowEntity row : rows) {
            flights.putIfAbsent(row.segmentId(), toFlight(row));
            if (row.luggageNumber() != null) {
                luggage.putIfAbsent(row.luggageNumber(), new Luggage(row.luggageNumber(), row.luggageType(),
                        row.weight(), row.length(), row.width(), row.height()));
            }
        }

        ClientFlightRowEntity first = rows.getFirst();
        // Same rule as cancel(): no flight of the ticket has departed, delay included.
        boolean cancellable = flights.values().stream().allMatch(flight -> departure(flight).isAfter(now));
        return new ClientTicket(first.ticketId(), first.invoiceId(), first.purchasedAt(), first.price(),
                first.travelClass(), cancellable, List.copyOf(flights.values()), List.copyOf(luggage.values()));
    }

    private static ClientFlight toFlight(ClientFlightRowEntity row) {
        return new ClientFlight(row.flightId(), row.routeNumber(), row.company(), row.status(), row.date(),
                row.departureTime(), row.scheduledDepartureTime(), row.arrivalTime(), row.scheduledArrivalTime(),
                row.seat(),
                new FlightStop(row.originCode(), row.originAirport(), row.originCity(),
                        row.departureTerminal(), row.departureGate()),
                new FlightStop(row.destinationCode(), row.destinationAirport(), row.destinationCity(),
                        row.arrivalTerminal(), row.arrivalGate()));
    }

    /** The departure time includes the delay. */
    private static LocalDateTime departure(ClientFlight flight) {
        return LocalDateTime.of(flight.date(), flight.departureTime());
    }

    /** Seats are numbered 1A to 1F, then 2A, and so on up to the capacity of the aircraft. */
    private String firstFreeSeat(FlightSaleEntity flight) {
        Set<String> taken = purchases.findTakenSeats(flight.id());
        for (int i = 0; i < flight.capacity(); i++) {
            String seat = (i / SEAT_LETTERS.length() + 1) + "" + SEAT_LETTERS.charAt(i % SEAT_LETTERS.length());
            if (!taken.contains(seat)) {
                return seat;
            }
        }
        throw new BusinessException(ErrorCode.FLIGHT_FULL);
    }
}
