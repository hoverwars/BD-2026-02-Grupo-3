import { Fragment } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLoaderData, useNavigate } from "react-router";
import {
  Armchair,
  ArrowLeft,
  Backpack,
  DoorOpen,
  Luggage as SuitcaseIcon,
  PlaneLanding,
  PlaneTakeoff,
  Star,
  Building2,
  type LucideIcon,
} from "lucide-react";

import type { Route } from "./+types/my-flight";
import { FlightStatusBadge } from "~/components/flight-status-badge";
import { FlightTime } from "~/components/flight-time";
import { Layover } from "~/components/layover";
import { RouteLine } from "~/components/route-line";
import { Button } from "~/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "~/components/ui/card";
import {
  Dialog,
  DialogClose,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "~/components/ui/dialog";
import i18n from "~/i18n";
import { api } from "~/lib/api";
import {
  airportCodes,
  formatDate,
  formatDuration,
  gateCode,
  isDelayed,
  loadClientFlights,
  type ClientFlight,
  type ClientTicket,
  type Luggage,
  type Stop,
} from "~/lib/client-flights";
import { journeyStatus } from "~/lib/flights";
import { formatCOP } from "~/lib/format";
import { useApiForm } from "~/lib/use-api-form";

export function meta() {
  return [{ title: i18n.t("myFlights.detailMetaTitle") }];
}

export async function clientLoader({ params }: Route.ClientLoaderArgs) {
  // Looked up among the client's own tickets, so another client's ticket is never shown.
  const { upcoming, past } = await loadClientFlights();
  const ofUrl = (ticket: ClientTicket) => String(ticket.ticketId) === params.ticketId;
  return {
    ticket: [...upcoming, ...past].find(ofUrl),
    isPast: past.some(ofUrl),
  };
}

function Hero({ flights }: { flights: ClientFlight[] }) {
  const { t } = useTranslation();
  const first = flights[0];
  const last = flights[flights.length - 1];

  return (
    <section className="flex flex-col gap-6 rounded-3xl border-2 border-foreground bg-primary p-6 text-primary-foreground shadow-[5px_5px_0_var(--secondary)] md:p-8">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <p className="text-sm font-medium">
          {flights.map((flight) => `${flight.company} ${flight.routeNumber}`).join(" · ")}
        </p>
        <FlightStatusBadge status={journeyStatus(flights)} />
      </div>

      <h1 className="sr-only">
        {first.departure.city} → {last.arrival.city}
      </h1>
      <RouteLine
        codes={airportCodes(flights)}
        from={first.departure.city}
        to={last.arrival.city}
      />
      <p className="text-center text-xs font-semibold">
        {formatDuration(first.departureTime, last.arrivalTime)}
      </p>

      <div className="flex flex-wrap items-end justify-between gap-3">
        <p className="font-heading text-lg font-semibold first-letter:uppercase">
          {formatDate(first.date, "EEEE d 'de' MMMM 'de' yyyy")}
        </p>
        {(isDelayed(first) || isDelayed(last)) && (
          <p className="flex flex-wrap gap-x-3 rounded-full bg-accent px-3 py-1 text-xs font-semibold text-accent-foreground">
            <span>
              {t("myFlights.departure")}{" "}
              <FlightTime
                kind="departure"
                time={first.departureTime}
                scheduledTime={first.scheduledDepartureTime}
              />
            </span>
            <span>
              {t("myFlights.arrival")}{" "}
              <FlightTime
                kind="arrival"
                time={last.arrivalTime}
                scheduledTime={last.scheduledArrivalTime}
              />
            </span>
          </p>
        )}
      </div>
    </section>
  );
}

function Fact({ icon: Icon, label, value }: { icon: LucideIcon; label: string; value: string }) {
  return (
    <div className="flex flex-col gap-1 rounded-2xl border-2 border-foreground bg-accent/50 p-4">
      <dt className="flex items-center gap-2 text-xs font-semibold tracking-widest text-muted-foreground uppercase">
        <Icon className="size-4" />
        {label}
      </dt>
      <dd className="font-heading text-xl font-bold">{value}</dd>
    </div>
  );
}

/** One end of the flight, on the vertical line of the itinerary. */
function TimelineStop({
  icon: Icon,
  title,
  kind,
  time,
  scheduledTime,
  stop,
}: {
  icon: LucideIcon;
  title: string;
  kind: "departure" | "arrival";
  time: string;
  scheduledTime: string;
  stop: Stop;
}) {
  const { t } = useTranslation();
  return (
    <li className="group relative flex gap-4 pb-8 last:pb-0">
      {/* The line joining this stop to the next one. */}
      <span
        aria-hidden
        className="absolute top-10 bottom-0 left-5 border-l-2 border-dashed border-input group-last:hidden"
      />
      <span className="grid size-10 shrink-0 place-items-center rounded-full border-2 border-foreground bg-secondary text-secondary-foreground">
        <Icon className="size-5" />
      </span>
      <div className="flex flex-1 flex-col gap-2">
        <div>
          <p className="text-xs font-semibold tracking-widest text-muted-foreground uppercase">
            {title}
          </p>
          <p className="font-heading text-3xl font-bold [&_s]:text-xl [&_s]:font-medium [&_s]:text-muted-foreground">
            <FlightTime kind={kind} time={time} scheduledTime={scheduledTime} />
          </p>
          <p className="font-medium">
            {stop.airport} ({stop.airportCode})
          </p>
        </div>
        <dl className="flex flex-wrap gap-2 text-sm">
          <div className="rounded-full bg-muted px-3 py-1">
            <dt className="sr-only">{t("myFlights.terminal")}</dt>
            <dd>{stop.terminal}</dd>
          </div>
          <div className="flex gap-1 rounded-full bg-muted px-3 py-1">
            <dt>{t("ticket.gate")}</dt>
            <dd className="font-semibold">{gateCode(stop.gate)}</dd>
          </div>
        </dl>
      </div>
    </li>
  );
}

/** Boarding details and itinerary of one flight of the ticket. */
function FlightSection({
  flight,
  travelClass,
  title,
}: {
  flight: ClientFlight;
  travelClass: string;
  /** Tells the flights of a connecting journey apart. */
  title?: string;
}) {
  const { t } = useTranslation();
  return (
    <>
      {title && (
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h2 className="font-heading text-2xl font-bold">
            {title} · {flight.departure.airportCode} → {flight.arrival.airportCode}
          </h2>
          <FlightStatusBadge status={flight.status} />
        </div>
      )}

      <dl className="grid grid-cols-2 gap-3 md:grid-cols-4">
        <Fact icon={Armchair} label={t("ticket.seat")} value={flight.seat} />
        <Fact icon={DoorOpen} label={t("ticket.gate")} value={gateCode(flight.departure.gate)} />
        <Fact icon={Building2} label={t("myFlights.terminal")} value={flight.departure.terminal} />
        <Fact icon={Star} label={t("checkout.travelClass")} value={travelClass} />
      </dl>

      <Card>
        <CardHeader>
          <CardTitle>{t("myFlights.itinerary")}</CardTitle>
        </CardHeader>
        <CardContent>
          <ol>
            <TimelineStop
              icon={PlaneTakeoff}
              title={t("myFlights.boarding")}
              kind="departure"
              time={flight.departureTime}
              scheduledTime={flight.scheduledDepartureTime}
              stop={flight.departure}
            />
            <TimelineStop
              icon={PlaneLanding}
              title={t("myFlights.arrival")}
              kind="arrival"
              time={flight.arrivalTime}
              scheduledTime={flight.scheduledArrivalTime}
              stop={flight.arrival}
            />
          </ol>
        </CardContent>
      </Card>
    </>
  );
}

function LuggageCard({ luggage }: { luggage: Luggage[] }) {
  const { t } = useTranslation();
  return (
    <Card>
      <CardHeader>
        <CardTitle>{t("luggage.title")}</CardTitle>
      </CardHeader>
      <CardContent>
        {luggage.length === 0 ? (
          <p className="text-muted-foreground">{t("myFlights.noLuggage")}</p>
        ) : (
          <ul className="grid gap-3 sm:grid-cols-2">
            {luggage.map((bag) => {
              const Icon = bag.type === "cabina" ? Backpack : SuitcaseIcon;
              return (
                <li key={bag.number} className="flex gap-3 rounded-2xl bg-muted p-4">
                  <Icon className="size-8 shrink-0 text-primary" />
                  <div>
                    <p className="font-semibold">
                      {t(bag.type === "cabina" ? "luggage.cabin" : "luggage.hold")}
                    </p>
                    <p className="font-heading text-2xl font-bold">{bag.weight} kg</p>
                    <p className="text-muted-foreground">
                      {bag.length} × {bag.width} × {bag.height} cm
                    </p>
                  </div>
                </li>
              );
            })}
          </ul>
        )}
      </CardContent>
    </Card>
  );
}

function PurchaseCard({ ticket }: { ticket: ClientTicket }) {
  const { t } = useTranslation();
  const rows = [
    [t("checkout.ticket"), ticket.ticketId],
    [t("myFlights.invoice"), ticket.invoiceId],
    [t("checkout.purchasedAt"), formatDate(ticket.purchasedAt, "d MMM yyyy, HH:mm")],
  ];
  return (
    <Card>
      <CardHeader>
        <CardTitle>{t("myFlights.purchase")}</CardTitle>
      </CardHeader>
      <CardContent className="flex flex-col gap-4">
        <dl className="flex flex-col gap-2">
          {rows.map(([label, value]) => (
            <div key={label} className="flex justify-between gap-4">
              <dt className="text-muted-foreground">{label}</dt>
              <dd className="text-right font-semibold">{value}</dd>
            </div>
          ))}
        </dl>
        <div className="flex items-baseline justify-between gap-4 border-t-2 border-dashed border-input pt-4">
          <p className="font-semibold">{t("checkout.total")}</p>
          <p className="font-heading text-3xl font-bold text-primary">{formatCOP(ticket.price)}</p>
        </div>
      </CardContent>
    </Card>
  );
}

/** Cancels the whole ticket, after a confirmation. */
function CancelTicket({ ticketId }: { ticketId: number }) {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { pending, error, onSubmit } = useApiForm(async () => {
    await api(`/purchases/${ticketId}`, { method: "DELETE" });
    // Replaced, so going back does not open the deleted ticket.
    await navigate("/my-flights", { replace: true });
  });

  return (
    <Dialog>
      <DialogTrigger render={<Button variant="destructive" size="lg" className="self-center" />}>
        {t("myFlights.cancel")}
      </DialogTrigger>
      <DialogContent showCloseButton={false}>
        <DialogHeader>
          <DialogTitle>{t("myFlights.cancelTitle")}</DialogTitle>
          <DialogDescription>{t("myFlights.cancelDescription")}</DialogDescription>
        </DialogHeader>
        {error && (
          <p role="alert" className="text-destructive">
            {t(`errors.${error.code}`)}
          </p>
        )}
        <form onSubmit={onSubmit}>
          <DialogFooter>
            <DialogClose render={<Button variant="outline" />}>{t("myFlights.keep")}</DialogClose>
            <Button type="submit" variant="destructive" disabled={pending}>
              {t(pending ? "myFlights.cancelling" : "myFlights.cancelConfirm")}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}

export default function MyFlight() {
  const { t } = useTranslation();
  const { ticket, isPast } = useLoaderData<typeof clientLoader>();

  return (
    <main className="mx-auto flex min-h-screen max-w-3xl flex-col gap-6 p-6 md:p-10">
      <Link
        to={isPast ? "/my-flights?tab=past" : "/my-flights"}
        className="flex w-fit items-center gap-1 text-sm font-semibold text-primary"
      >
        <ArrowLeft className="size-4" />
        {t("home.myFlights")}
      </Link>

      {!ticket ? (
        <p role="alert">{t("myFlights.notFound")}</p>
      ) : (
        <>
          <Hero flights={ticket.flights} />
          {ticket.flights.map((flight, index) => (
            <Fragment key={flight.flightId}>
              {index > 0 && (
                <Layover
                  city={flight.departure.city}
                  arrivalTime={ticket.flights[index - 1].arrivalTime}
                  departureTime={flight.departureTime}
                />
              )}
              <FlightSection
                flight={flight}
                travelClass={ticket.travelClass}
                title={
                  ticket.flights.length > 1
                    ? t("myFlights.flightOf", {
                        number: index + 1,
                        total: ticket.flights.length,
                      })
                    : undefined
                }
              />
            </Fragment>
          ))}
          <LuggageCard luggage={ticket.luggage} />
          <PurchaseCard ticket={ticket} />
          {ticket.cancellable && <CancelTicket ticketId={ticket.ticketId} />}
        </>
      )}
    </main>
  );
}
