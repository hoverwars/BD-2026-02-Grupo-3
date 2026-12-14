package com.grupo3.flights.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.grupo3.flights.model.FlightSaleEntity;
import com.grupo3.flights.model.InvoiceEntity;
import com.grupo3.flights.model.LuggageRequest;
import com.grupo3.flights.model.PaymentRequest;
import com.grupo3.flights.model.PurchaseReceipt;
import com.grupo3.flights.model.PurchaseRequest;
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
     * Any exception rolls back every insert. READ_COMMITTED makes the seats read after the flight is
     * locked include those sold by the purchase that held the lock before.
     */
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PurchaseReceipt purchase(int clientId, PurchaseRequest request) {
        if (request.flightId() == null) {
            throw new BusinessException(ErrorCode.REQUIRED_FIELD, "flightId");
        }
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        PaymentRequest payment = PaymentValidator.validate(request.payment(), YearMonth.from(now));
        List<LuggageRequest> luggage = request.luggage() == null ? List.of() : request.luggage();

        FlightSaleEntity flight = purchases.lockFlight(request.flightId())
                .orElseThrow(() -> new BusinessException(ErrorCode.FLIGHT_NOT_FOUND));
        if (!STATUSES_ON_SALE.contains(flight.status())
                || !LocalDateTime.of(flight.date(), flight.departureTime()).isAfter(now)) {
            throw new BusinessException(ErrorCode.FLIGHT_NOT_AVAILABLE);
        }
        String seat = firstFreeSeat(flight);

        int invoiceId = purchases.insertInvoice(
                new InvoiceEntity(null, flight.price(), now, payment.method(), clientId));
        int ticketId = purchases.insertTicket(
                new TicketEntity(null, now, flight.price(), clientId, invoiceId));
        purchases.insertSegment(
                new SegmentEntity(null, seat, SEGMENT_STATUS, TRAVEL_CLASS, ticketId, flight.id()));
        luggageService.addToTicket(ticketId, luggage);

        // Last step, so the client is only charged for a ticket that could be written.
        payments.charge(payment, flight.price());

        return new PurchaseReceipt(invoiceId, ticketId, now, flight.price(), payment.method(), seat,
                TRAVEL_CLASS, luggage.size(), flights.findById(flight.id()));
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
