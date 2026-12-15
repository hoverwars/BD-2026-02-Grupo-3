import { useTranslation } from "react-i18next";
import {
  Link,
  useLoaderData,
  useSearchParams,
  type ShouldRevalidateFunctionArgs,
} from "react-router";
import { PlaneTakeoff, TicketsPlane } from "lucide-react";

import { FlightStatusBadge } from "~/components/flight-status-badge";
import { Button } from "~/components/ui/button";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "~/components/ui/tabs";
import { Ticket } from "~/components/ui/ticket";
import i18n from "~/i18n";
import {
  formatDate,
  formatTime,
  gateCode,
  isDelayed,
  loadClientFlights,
  type ClientFlight,
} from "~/lib/client-flights";
import { formatCOP } from "~/lib/format";

export function meta() {
  return [{ title: i18n.t("myFlights.metaTitle") }];
}

export function clientLoader() {
  return loadClientFlights();
}

// Switching tabs only changes the URL: the flights are already loaded.
export function shouldRevalidate({
  currentUrl,
  nextUrl,
  defaultShouldRevalidate,
}: ShouldRevalidateFunctionArgs) {
  const tabChange =
    currentUrl.pathname === nextUrl.pathname && currentUrl.search !== nextUrl.search;
  return tabChange ? false : defaultShouldRevalidate;
}

function FlightTicket({ flight }: { flight: ClientFlight }) {
  const { t } = useTranslation();
  // The label replaces the content of the link, so it has to mention the delay too.
  const label = [
    t("myFlights.openDetails", {
      from: flight.departure.city,
      to: flight.arrival.city,
      date: formatDate(flight.date),
    }),
    isDelayed(flight) &&
      t("myFlights.delayed", {
        scheduledDeparture: formatTime(flight.scheduledDepartureTime),
        departure: formatTime(flight.departureTime),
        scheduledArrival: formatTime(flight.scheduledArrivalTime),
        arrival: formatTime(flight.arrivalTime),
      }),
  ];

  return (
    <Link
      to={`/my-flights/${flight.ticketId}`}
      aria-label={label.filter(Boolean).join(". ")}
      className="block rounded-3xl outline-none transition-transform hover:-translate-y-1 focus-visible:ring-4 focus-visible:ring-ring"
    >
      <Ticket
        from={{
          code: flight.departure.airportCode,
          city: flight.departure.city,
          time: formatTime(flight.departureTime),
          scheduledTime: formatTime(flight.scheduledDepartureTime),
        }}
        to={{
          code: flight.arrival.airportCode,
          city: flight.arrival.city,
          time: formatTime(flight.arrivalTime),
          scheduledTime: formatTime(flight.scheduledArrivalTime),
        }}
        flight={`${flight.company} · ${flight.routeNumber}`}
        date={formatDate(flight.date)}
        seat={flight.seat}
        gate={gateCode(flight.departure.gate)}
        price={formatCOP(flight.price)}
        status={<FlightStatusBadge status={flight.status} />}
      />
    </Link>
  );
}

function FlightList({ flights, empty }: { flights: ClientFlight[]; empty: string }) {
  const { t } = useTranslation();

  if (flights.length === 0) {
    return (
      <div className="flex flex-col items-center gap-4 rounded-3xl border-2 border-dashed border-input p-10 text-center">
        <TicketsPlane className="size-10 text-muted-foreground" />
        <p className="text-muted-foreground">{empty}</p>
        <Button nativeButton={false} render={<Link to="/flights" />}>
          {t("flights.search")}
        </Button>
      </div>
    );
  }

  return (
    <ul className="flex flex-col gap-6">
      {flights.map((flight) => (
        // A ticket may have several segments, one per flight.
        <li key={`${flight.ticketId}-${flight.flightId}-${flight.seat}`}>
          <FlightTicket flight={flight} />
        </li>
      ))}
    </ul>
  );
}

export default function MyFlights() {
  const { t } = useTranslation();
  const { upcoming, past } = useLoaderData<typeof clientLoader>();
  // The tab is kept in the URL, so coming back from a flight reopens it.
  const [searchParams, setSearchParams] = useSearchParams();
  const tab = searchParams.get("tab") === "past" ? "past" : "upcoming";

  return (
    <main className="mx-auto flex min-h-screen max-w-3xl flex-col gap-8 p-6 md:p-10">
      <Link to="/home" className="text-sm font-semibold text-primary">
        {t("flights.back")}
      </Link>

      <header className="space-y-2">
        <h1 className="flex items-center gap-3 font-heading text-4xl font-bold">
          <PlaneTakeoff className="size-9 text-primary" />
          {t("myFlights.title")}
        </h1>
        <p className="text-muted-foreground">{t("myFlights.description")}</p>
      </header>

      <Tabs
        value={tab}
        onValueChange={(value) => setSearchParams({ tab: String(value) }, { replace: true })}
        className="gap-6"
      >
        <TabsList className="w-full">
          <TabsTrigger value="upcoming">
            {t("myFlights.upcoming")} ({upcoming.length})
          </TabsTrigger>
          <TabsTrigger value="past">
            {t("myFlights.past")} ({past.length})
          </TabsTrigger>
        </TabsList>
        <TabsContent value="upcoming">
          <FlightList flights={upcoming} empty={t("myFlights.noUpcoming")} />
        </TabsContent>
        <TabsContent value="past">
          <FlightList flights={past} empty={t("myFlights.noPast")} />
        </TabsContent>
      </Tabs>
    </main>
  );
}
