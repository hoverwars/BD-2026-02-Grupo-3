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

/** A flight bought by the client, as returned by GET /api/purchases. */
export type ClientFlight = {
  ticketId: number;
  invoiceId: number;
  purchasedAt: string;
  price: number;
  seat: string;
  travelClass: string;
  flightId: number;
  routeNumber: string;
  company: string;
  status: string;
  date: string;
  departureTime: string;
  scheduledDepartureTime: string;
  arrivalTime: string;
  scheduledArrivalTime: string;
  departure: Stop;
  arrival: Stop;
  luggage: Luggage[];
};

export type ClientFlights = { upcoming: ClientFlight[]; past: ClientFlight[] };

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

/** Gates are stored as "Puerta BOG-1": the label already says it is a gate. */
export function gateCode(gate: string): string {
  return gate.replace(/^Puerta\s+/i, "");
}
