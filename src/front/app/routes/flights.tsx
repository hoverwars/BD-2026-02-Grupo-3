import { useRef, useState, type FormEvent } from "react";
import { Link, useLoaderData } from "react-router";
import { useTranslation } from "react-i18next";
import { format } from "date-fns";
import { Search } from "lucide-react";

import { FlightTime } from "~/components/flight-time";
import { RouteLine } from "~/components/route-line";
import { Badge } from "~/components/ui/badge";
import { Button } from "~/components/ui/button";
import { Input } from "~/components/ui/input";
import {
    Card,
    CardContent,
    CardFooter,
} from "~/components/ui/card";

import { api, ApiError } from "~/lib/api";
import { formatDate, formatDuration } from "~/lib/client-flights";
import { DELAYED, journeyStatus, type DailyPrice, type Itinerary } from "~/lib/flights";
import { requireClient } from "~/lib/session";
import { formatCOP } from "~/lib/format";
import i18n from "~/i18n";

const SORTS = ["price", "departure", "departureDesc"] as const;

type Sort = (typeof SORTS)[number];

type Airport = {
    code: string;
    name: string;
    city: string;
};

export function meta() {
    return [{ title: i18n.t("flights.metaTitle") }];
}

export async function clientLoader() {
    await requireClient();
    return api<Airport[]>("/airports");
}

/** A journey of the results: its airports, first departure, last arrival and total price. */
function ItineraryCard({ itinerary }: { itinerary: Itinerary }) {
    const { t } = useTranslation();
    const { flights, price } = itinerary;
    const first = flights[0];
    const last = flights[flights.length - 1];
    const status = journeyStatus(flights);

    return (
        <Card>
            <CardContent className="flex flex-col gap-4">
                <div className="flex flex-wrap items-center justify-between gap-3">
                    <div className="flex gap-2">
                        <Badge variant="secondary">
                            {flights.length === 1
                                ? t("flights.direct")
                                : t("flights.stops", { count: flights.length - 1 })}
                        </Badge>
                        <Badge variant={status === DELAYED ? "warning" : "outline"}>
                            {status}
                        </Badge>
                    </div>
                    <p className="font-heading text-2xl font-bold">
                        {formatCOP(price)}
                    </p>
                </div>

                <RouteLine
                    codes={[first.originCode, ...flights.map((flight) => flight.destinationCode)]}
                    from={
                        <>
                            <p className="font-semibold">
                                <FlightTime
                                    kind="departure"
                                    time={first.departureTime}
                                    scheduledTime={first.scheduledDepartureTime}
                                />
                            </p>
                            <p className="text-muted-foreground">{first.originCity}</p>
                        </>
                    }
                    to={
                        <>
                            <p className="font-semibold">
                                <FlightTime
                                    kind="arrival"
                                    time={last.arrivalTime}
                                    scheduledTime={last.scheduledArrivalTime}
                                />
                            </p>
                            <p className="text-muted-foreground">{last.destinationCity}</p>
                        </>
                    }
                />

                <p className="text-center text-sm font-semibold">
                    {formatDuration(first.departureTime, last.arrivalTime)}
                </p>
            </CardContent>

            <CardFooter className="justify-between gap-4">
                <p className="text-muted-foreground text-sm">
                    {flights
                        .map((flight) => `${flight.company} ${flight.routeNumber}`)
                        .join(" · ")}
                    {" · "}
                    {first.date}
                </p>
                <Button
                    nativeButton={false}
                    render={
                        <Link to={`/checkout/${flights.map((flight) => flight.id).join("-")}`} />
                    }
                >
                    {t("flights.buy")}
                </Button>
            </CardFooter>
        </Card>
    );
}

/** The cheapest direct flight of the days from the searched date; a day can be picked. */
function PriceCalendar({ prices, selected, disabled, onPick }: {
    prices: DailyPrice[];
    selected: string;
    disabled: boolean;
    onPick: (date: string) => void;
}) {
    const { t } = useTranslation();

    return (
        <section className="flex flex-col gap-3">
            <h2 className="font-heading text-xl font-bold">
                {t("flights.priceCalendar")}
            </h2>
            <ul className="flex gap-2 overflow-x-auto pb-2">
                {prices.map((day) => (
                    <li key={day.date}>
                        <Button
                            variant={day.date === selected ? "default" : "outline"}
                            aria-pressed={day.date === selected}
                            disabled={disabled}
                            className="h-auto flex-col gap-1 py-2"
                            onClick={() => onPick(day.date)}
                        >
                            <span>{formatDate(day.date, "EEE d MMM")}</span>
                            <span className="font-bold">{formatCOP(day.lowestPrice)}</span>
                            <span className="text-xs">
                                {t("flights.directFlights", { count: day.flights })}
                            </span>
                        </Button>
                    </li>
                ))}
            </ul>
        </section>
    );
}

export default function Flights() {
    const { t } = useTranslation();
    const airports = useLoaderData<typeof clientLoader>();

    const [itineraries, setItineraries] =
        useState<Itinerary[] | null>(null);

    const [pending, setPending] = useState(false);
    const [error, setError] = useState("");

    const today = format(new Date(), "yyyy-MM-dd");

    const [prices, setPrices] = useState<DailyPrice[]>([]);
    const [searched, setSearched] = useState<URLSearchParams | null>(null);
    const formRef = useRef<HTMLFormElement>(null);
    const [sort, setSort] = useState<Sort>("price");

    /** The calendar is only a help: the search works without it. */
    async function loadPrices(params: URLSearchParams) {
        const query = new URLSearchParams(params);
        query.delete("maxPrice");
        try {
            setPrices(await api<DailyPrice[]>(`/flights/prices?${query.toString()}`));
        } catch {
            setPrices([]);
        }
    }

    function search(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();

        const form = new FormData(event.currentTarget);
        const params = new URLSearchParams();

        for (const field of [
            "origin",
            "destination",
            "date",
            "maxPrice",
        ]) {
            const value = String(form.get(field) ?? "");

            if (value.trim()) {
                params.set(field, value);
            }
        }

        params.set("sort", sort);

        setPrices([]);
        void loadPrices(params);
        void findItineraries(params);
    }

    /** Searches another day of the calendar, keeping the other filters. */
    function pickDate(date: string) {
        const params = new URLSearchParams(searched ?? undefined);
        params.set("date", date);

        const input = formRef.current?.elements.namedItem("date");
        if (input instanceof HTMLInputElement) {
            input.value = date;
        }
        void findItineraries(params);
    }

    /** Runs the last search again in the new order. */
    function changeSort(value: Sort) {
        setSort(value);
        const params = new URLSearchParams(searched ?? undefined);
        params.set("sort", value);
        void findItineraries(params);
    }

    async function findItineraries(params: URLSearchParams) {
        setSearched(params);
        setPending(true);
        setError("");
        setItineraries(null);

        try {
            const results = await api<Itinerary[]>(
                `/flights?${params.toString()}`
            );

            setItineraries(results);
        } catch (err) {
            setError(
                err instanceof ApiError
                    ? t(`errors.${err.code}`)
                    : t("errors.UNKNOWN")
            );
        } finally {
            setPending(false);
        }
    }

    const selectClass =
        "h-10 w-full rounded-xl border-2 border-input " +
        "bg-card px-3 text-sm outline-none " +
        "focus-visible:border-foreground";

    return (
        <main className="mx-auto flex min-h-screen max-w-5xl
                     flex-col gap-8 p-6 md:p-10">

            <Link
                to="/home"
                className="text-sm font-semibold text-primary"
            >
                {t("flights.back")}
            </Link>

            <header className="space-y-2">
                <h1 className="font-heading text-4xl font-bold">
                    {t("flights.title")}
                </h1>

                <p className="text-muted-foreground">
                    {t("flights.description")}
                </p>
            </header>

            <Card>
                <CardContent>
                    <form ref={formRef} onSubmit={search}>

                        <fieldset
                            disabled={pending}
                            className="grid gap-4 md:grid-cols-2"
                        >

                            <label className="space-y-2 text-sm font-medium">
                                <span>{t("flights.origin")}</span>

                                <select
                                    name="origin"
                                    required
                                    className={selectClass}
                                    defaultValue=""
                                >
                                    <option value="" disabled>
                                        {t("flights.selectAirport")}
                                    </option>

                                    {airports.map((airport) => (
                                        <option
                                            key={airport.code}
                                            value={airport.code}
                                        >
                                            {airport.city} ({airport.code})
                                        </option>
                                    ))}
                                </select>
                            </label>

                            <label className="space-y-2 text-sm font-medium">
                                <span>{t("flights.destination")}</span>

                                <select
                                    name="destination"
                                    required
                                    className={selectClass}
                                    defaultValue=""
                                >
                                    <option value="" disabled>
                                        {t("flights.selectAirport")}
                                    </option>

                                    {airports.map((airport) => (
                                        <option
                                            key={airport.code}
                                            value={airport.code}
                                        >
                                            {airport.city} ({airport.code})
                                        </option>
                                    ))}
                                </select>
                            </label>

                            <label className="space-y-2 text-sm font-medium">
                                <span>{t("flights.date")}</span>

                                <Input
                                    name="date"
                                    type="date"
                                    min={today}
                                    required
                                />
                            </label>

                            <label className="space-y-2 text-sm font-medium">
                                <span>{t("flights.maxPrice")}</span>

                                <Input
                                    name="maxPrice"
                                    type="number"
                                    min={1}
                                    step={1}
                                    placeholder={t("flights.optionalPrice")}
                                />
                            </label>

                            <Button
                                type="submit"
                                size="lg"
                                className="md:col-span-2"
                            >
                                <Search />
                                {pending
                                    ? t("flights.searching")
                                    : t("flights.search")}
                            </Button>

                        </fieldset>
                    </form>

                    {error && (
                        <p
                            role="alert"
                            className="mt-4 text-sm text-destructive"
                        >
                            {error}
                        </p>
                    )}

                </CardContent>
            </Card>

            {prices.length > 0 && (
                <PriceCalendar
                    prices={prices}
                    selected={searched?.get("date") ?? ""}
                    disabled={pending}
                    onPick={pickDate}
                />
            )}

            <section
                aria-live="polite"
                aria-busy={pending}
                className="flex flex-col gap-4"
            >
                {searched !== null && (
                    <div className="flex flex-wrap items-center justify-between gap-3">
                        <h2 className="font-heading text-2xl font-bold">
                            {t("flights.results")}
                            {itineraries !== null && ` (${itineraries.length})`}
                        </h2>
                        <label className="flex items-center gap-2 text-sm font-medium">
                            <span className="shrink-0">{t("flights.sortBy")}</span>
                            <select
                                value={sort}
                                disabled={pending}
                                onChange={(event) => changeSort(event.target.value as Sort)}
                                className={selectClass}
                            >
                                {SORTS.map((value) => (
                                    <option key={value} value={value}>
                                        {t(`flights.sort.${value}`)}
                                    </option>
                                ))}
                            </select>
                        </label>
                    </div>
                )}

                {itineraries?.length === 0 && (
                    <p className="text-muted-foreground">
                        {t("flights.empty")}
                    </p>
                )}

                {itineraries?.map((itinerary) => (
                    <ItineraryCard
                        key={itinerary.flights.map((flight) => flight.id).join("-")}
                        itinerary={itinerary}
                    />
                ))}
            </section>

        </main>
    );
}