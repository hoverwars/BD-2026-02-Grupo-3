import { Badge } from "~/components/ui/badge";
import { CANCELLED, DELAYED } from "~/lib/flights";


/** Status of a flight, on a solid background so it also reads on coloured panels. */
export function FlightStatusBadge({ status }: { status: string }) {
  if (status === CANCELLED) {
    return <Badge className="bg-card text-destructive">{status}</Badge>;
  }
  return <Badge variant={status === DELAYED ? "warning" : "secondary"}>{status}</Badge>;
}
