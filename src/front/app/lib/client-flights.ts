import { format, parseISO } from "date-fns";
import { es } from "date-fns/locale";

import { api } from "~/lib/api";
import { requireClient } from "~/lib/session";

export type Stop = {
  airportCode: string;
  airport: string;
  city: string;
  terminal: string;
  gate: string;
};

export type Luggage = {
  number: string;
  type: "cabina" | "bodega";
  weight: number;
  length: number;
  width: number;
  height: number;
};

/** One of the flights of a ticket. */
export type ClientFlight = {
  flightId: number;
  routeNumber: string;
  company: string;
  status: string;
  date: string;
  departureTime: string;
  scheduledDepartureTime: string;
  arrivalTime: string;
  scheduledArrivalTime: string;
  seat: string;
  departure: Stop;
  arrival: Stop;
};

/** A ticket bought by the client, as returned by GET /api/purchases. */
export type ClientTicket = {
  ticketId: number;
  invoiceId: number;
  purchasedAt: string;
  price: number;
  travelClass: string;
  cancellable: boolean;
  /** In travel order. */
  flights: ClientFlight[];
  luggage: Luggage[];
};

export type ClientFlights = { upcoming: ClientTicket[]; past: ClientTicket[] };

/** Totals of the tickets of the client, as returned by GET /api/purchases/summary. */
export type PurchaseSummary = {
  tickets: number;
  totalSpent: number;
  averagePrice: number;
  highestPrice: number;
};

/** A city with at least two tickets, as returned by GET /api/purchases/frequent-destinations. */
export type FrequentDestination = { code: string; city: string; visits: number };

export async function loadClientFlights(): Promise<ClientFlights> {
  await requireClient();
  return api<ClientFlights>("/purchases");
}

/** "2027-03-14" -> "dom 14 mar 2027" */
export function formatDate(date: string, pattern = "EEE d MMM yyyy"): string {
  return format(parseISO(date), pattern, { locale: es });
}

/** "07:45:00" -> "07:45" */
export function formatTime(time: string): string {
  return time.slice(0, 5);
}

/** Time between departure and arrival, e.g. "1 h 05 min". */
export function formatDuration(departure: string, arrival: string): string {
  const minutes = (time: string) =>
    Number(time.slice(0, 2)) * 60 + Number(time.slice(3, 5));
  // A flight landing after midnight arrives "before" it left.
  const total = (minutes(arrival) - minutes(departure) + 24 * 60) % (24 * 60);
  return `${Math.floor(total / 60)} h ${String(total % 60).padStart(2, "0")} min`;
}

/** Whether the flight no longer keeps the times planned by its route. */
export function isDelayed(flight: ClientFlight): boolean {
  return (
    flight.departureTime !== flight.scheduledDepartureTime ||
    flight.arrivalTime !== flight.scheduledArrivalTime
  );
}

/** Airport codes of a ticket, in travel order. */
export function airportCodes(flights: ClientFlight[]): string[] {
  return [
    flights[0].departure.airportCode,
    ...flights.map((flight) => flight.arrival.airportCode),
  ];
}

/** Gates are stored as "Puerta BOG-1": the label already says it is a gate. */
export function gateCode(gate: string): string {
  return gate.replace(/^Puerta\s+/i, "");
}
