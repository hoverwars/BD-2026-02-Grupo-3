import { Badge } from "~/components/ui/badge";

// Flight status as stored in the database
export const DELAYED = "Retrasado";
const CANCELLED = "Cancelado";

/** Status of a flight, on a solid background so it also reads on coloured panels. */
export function FlightStatusBadge({ status }: { status: string }) {
  if (status === CANCELLED) {
    return <Badge className="bg-card text-destructive">{status}</Badge>;
  }
  return <Badge variant={status === DELAYED ? "warning" : "secondary"}>{status}</Badge>;
}
