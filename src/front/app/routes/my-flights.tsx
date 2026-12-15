import { useTranslation } from "react-i18next";
import {
  Link,
  useLoaderData,
  useSearchParams,
  type ShouldRevalidateFunctionArgs,
} from "react-router";
import { PlaneTakeoff, TicketsPlane } from "lucide-react";

import { FlightStatusBadge } from "~/components/flight-status-badge";
import { Badge } from "~/components/ui/badge";
import { Button } from "~/components/ui/button";
import { Card, CardContent } from "~/components/ui/card";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "~/components/ui/tabs";
import { Ticket } from "~/components/ui/ticket";
import i18n from "~/i18n";
import { api } from "~/lib/api";
import {
  airportCodes,
  formatDate,
  formatTime,
  gateCode,
  isDelayed,
  loadClientFlights,
  type ClientTicket,
  type FrequentDestination,
  type PurchaseSummary,
} from "~/lib/client-flights";
import { journeyStatus } from "~/lib/flights";
import { formatCOP } from "~/lib/format";

export function meta() {
  return [{ title: i18n.t("myFlights.metaTitle") }];
}

export async function clientLoader() {
  // First, because it redirects a visitor who is not logged in.
  const flights = await loadClientFlights();
  const [summary, destinations] = await Promise.all([
    api<PurchaseSummary>("/purchases/summary"),
    api<FrequentDestination[]>("/purchases/frequent-destinations"),
  ]);
  return { ...flights, summary, destinations };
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

function FlightTicket({ ticket }: { ticket: ClientTicket }) {
  const { t } = useTranslation();
  const { flights } = ticket;
  const first = flights[0];
  const last = flights[flights.length - 1];
  const stopCities = flights.slice(1).map((flight) => flight.departure.city);
  // The label replaces the content of the link, so it has to mention the stops and delays too.
  const label = [
    t("myFlights.openDetails", {
      from: first.departure.city,
      to: last.arrival.city,
      date: formatDate(first.date),
    }),
    stopCities.length > 0 &&
      t("myFlights.via", { cities: stopCities.join(", ") }),
    ...flights.filter(isDelayed).map((flight) =>
      t("myFlights.delayed", {
        scheduledDeparture: formatTime(flight.scheduledDepartureTime),
        departure: formatTime(flight.departureTime),
        scheduledArrival: formatTime(flight.scheduledArrivalTime),
        arrival: formatTime(flight.arrivalTime),
      }),
    ),
  ];

  return (
    <Link
      to={`/my-flights/${ticket.ticketId}`}
      aria-label={label.filter(Boolean).join(". ")}
      className="block rounded-3xl outline-none transition-transform hover:-translate-y-1 focus-visible:ring-4 focus-visible:ring-ring"
    >
      <Ticket
        from={{
          code: first.departure.airportCode,
          city: first.departure.city,
          time: formatTime(first.departureTime),
          scheduledTime: formatTime(first.scheduledDepartureTime),
        }}
        to={{
          code: last.arrival.airportCode,
          city: last.arrival.city,
          time: formatTime(last.arrivalTime),
          scheduledTime: formatTime(last.scheduledArrivalTime),
        }}
        via={airportCodes(flights).slice(1, -1)}
        flight={flights
          .map((flight) => `${flight.company} ${flight.routeNumber}`)
          .join(" · ")}
        date={formatDate(first.date)}
        seat={flights.map((flight) => flight.seat).join(" · ")}
        gate={gateCode(first.departure.gate)}
        price={formatCOP(ticket.price)}
        status={<FlightStatusBadge status={journeyStatus(flights)} />}
      />
    </Link>
  );
}

function FlightList({ tickets, empty }: { tickets: ClientTicket[]; empty: string }) {
  const { t } = useTranslation();

  if (tickets.length === 0) {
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
      {tickets.map((ticket) => (
        <li key={ticket.ticketId}>
          <FlightTicket ticket={ticket} />
        </li>
      ))}
    </ul>
  );
}

function Summary({
  summary,
  destinations,
}: {
  summary: PurchaseSummary;
  destinations: FrequentDestination[];
}) {
  const { t } = useTranslation();
  const figures = [
    { label: t("myFlights.summary.tickets"), value: summary.tickets },
    { label: t("myFlights.summary.totalSpent"), value: formatCOP(summary.totalSpent) },
    { label: t("myFlights.summary.averagePrice"), value: formatCOP(summary.averagePrice) },
    { label: t("myFlights.summary.highestPrice"), value: formatCOP(summary.highestPrice) },
  ];

  return (
    <Card>
      <CardContent className="flex flex-col gap-4">
        {summary.tickets > 0 && (
          <dl className="grid grid-cols-2 gap-4 sm:grid-cols-4">
            {figures.map(({ label, value }) => (
              <div key={label}>
                <dt className="text-sm text-muted-foreground">{label}</dt>
                <dd className="font-heading text-xl font-bold">{value}</dd>
              </div>
            ))}
          </dl>
        )}

        {destinations.length > 0 ? (
          <div className="flex flex-wrap items-center gap-2">
            <h2 className="text-sm font-semibold">{t("myFlights.frequentDestinations")}</h2>
            {destinations.map(({ code, city, visits }) => (
              <Badge key={code} variant="secondary">
                {city} ({code}) · {t("myFlights.visits", { count: visits })}
              </Badge>
            ))}
          </div>
        ) : (
          <p className="text-sm text-muted-foreground">{t("myFlights.noFrequentDestinations")}</p>
        )}
      </CardContent>
    </Card>
  );
}

export default function MyFlights() {
  const { t } = useTranslation();
  const { upcoming, past, summary, destinations } = useLoaderData<typeof clientLoader>();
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

      <Summary summary={summary} destinations={destinations} />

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
          <FlightList tickets={upcoming} empty={t("myFlights.noUpcoming")} />
        </TabsContent>
        <TabsContent value="past">
          <FlightList tickets={past} empty={t("myFlights.noPast")} />
        </TabsContent>
      </Tabs>
    </main>
  );
}
