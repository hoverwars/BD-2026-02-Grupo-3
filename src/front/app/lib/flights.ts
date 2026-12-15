/** A flight on sale, as returned by the search and checkout endpoints. */
export type Flight = {
  id: number;
  routeNumber: string;
  date: string;
  departureTime: string;
  scheduledDepartureTime: string;
  arrivalTime: string;
  scheduledArrivalTime: string;
  price: number;
  status: string;
  company: string;
  originCode: string;
  originCity: string;
  destinationCode: string;
  destinationCity: string;
};

/** One flight, or several connecting ones in travel order. */
export type Itinerary = { flights: Flight[]; price: number };

// Flight statuses as stored in the database
export const DELAYED = "Retrasado";
export const CANCELLED = "Cancelado";

/** The status to show for a whole journey: the most serious one of its flights. */
export function journeyStatus(flights: { status: string }[]): string {
  const statuses = flights.map((flight) => flight.status);
  return (
    [CANCELLED, DELAYED].find((status) => statuses.includes(status)) ??
    statuses[0]
  );
}

/** The direct flights of one day, as returned by GET /api/flights/prices. */
export type DailyPrice = { date: string; lowestPrice: number; flights: number };
