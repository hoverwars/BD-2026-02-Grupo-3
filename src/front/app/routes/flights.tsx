import { useState, type FormEvent } from "react";
import { Link, useLoaderData } from "react-router";
import { useTranslation } from "react-i18next";
import { format } from "date-fns";
import { Plane, Search } from "lucide-react";

import { Badge } from "~/components/ui/badge";
import { Button } from "~/components/ui/button";
import { Input } from "~/components/ui/input";
import {
    Card,
    CardContent,
    CardHeader,
    CardTitle,
    CardDescription,
    CardFooter,
} from "~/components/ui/card";

import { api, ApiError } from "~/lib/api";
import { requireClient } from "~/lib/session";
import { formatCOP } from "~/lib/format";
import i18n from "~/i18n";

type Airport = {
    code: string;
    name: string;
    city: string;
};

type Flight = {
    id: number;
    routeNumber: string;
    date: string;
    departureTime: string;
    scheduledDepartureTime: string;
    arrivalTime: string;
    price: number;
    status: string;
    company: string;
    originCode: string;
    originCity: string;
    destinationCode: string;
    destinationCity: string;
};

// Flight status as stored in the database
const DELAYED = "Retrasado";

export function meta() {
    return [{ title: i18n.t("flights.metaTitle") }];
}

export async function clientLoader() {
    await requireClient();
    return api<Airport[]>("/airports");
}

export default function Flights() {
    const { t } = useTranslation();
    const airports = useLoaderData<typeof clientLoader>();

    const [flights, setFlights] =
        useState<Flight[] | null>(null);

    const [pending, setPending] = useState(false);
    const [error, setError] = useState("");

    const today = format(new Date(), "yyyy-MM-dd");

    async function search(
        event: FormEvent<HTMLFormElement>
    ) {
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

        setPending(true);
        setError("");
        setFlights(null);

        try {
            const results = await api<Flight[]>(
                `/flights?${params.toString()}`
            );

            setFlights(results);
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
                    <form onSubmit={search}>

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

            <section
                aria-live="polite"
                aria-busy={pending}
                className="flex flex-col gap-4"
            >
                {flights !== null && (
                    <h2 className="font-heading text-2xl font-bold">
                        {t("flights.results")} ({flights.length})
                    </h2>
                )}

                {flights?.length === 0 && (
                    <p className="text-muted-foreground">
                        {t("flights.empty")}
                    </p>
                )}

                {flights?.map((flight) => (
                    <Card key={flight.id}>

                        <CardHeader>
                            <CardTitle>{flight.company}</CardTitle>

                            <CardDescription>
                                {t("flights.route")} {flight.routeNumber}
                                {" · "}
                                {flight.date}
                            </CardDescription>
                        </CardHeader>

                        <CardContent
                            className="flex flex-wrap items-center
                         justify-between gap-6"
                        >
                            <div className="flex items-start gap-6">

                                <div>
                                    <p className="font-heading text-3xl font-bold">
                                        {flight.originCode}
                                    </p>
                                    <p>{flight.originCity}</p>
                                    {flight.status === DELAYED ? (
                                        <dl className="text-sm">
                                            <div className="flex gap-1 text-muted-foreground">
                                                <dt>{t("flights.scheduledDeparture")}:</dt>
                                                <dd className="line-through">
                                                    {flight.scheduledDepartureTime.slice(0, 5)}
                                                </dd>
                                            </div>
                                            <div className="flex gap-1 font-semibold">
                                                <dt>{t("flights.actualDeparture")}:</dt>
                                                <dd>{flight.departureTime.slice(0, 5)}</dd>
                                            </div>
                                        </dl>
                                    ) : (
                                        <p className="text-muted-foreground">
                                            {flight.departureTime.slice(0, 5)}
                                        </p>
                                    )}
                                </div>

                                <Plane className="mt-1.5 size-6 text-primary" />

                                <div>
                                    <p className="font-heading text-3xl font-bold">
                                        {flight.destinationCode}
                                    </p>
                                    <p>{flight.destinationCity}</p>
                                    <p className="text-muted-foreground">
                                        {flight.arrivalTime.slice(0, 5)}
                                    </p>
                                </div>

                            </div>

                            <div className="text-right">
                                <p className="font-heading text-2xl font-bold">
                                    {formatCOP(flight.price)}
                                </p>
                                <Badge
                                    variant={flight.status === DELAYED ? "warning" : "outline"}
                                >
                                    {flight.status}
                                </Badge>
                            </div>

                        </CardContent>

                        <CardFooter className="justify-end">
                            <Button
                                nativeButton={false}
                                render={<Link to={`/checkout/${flight.id}`} />}
                            >
                                {t("flights.buy")}
                            </Button>
                        </CardFooter>
                    </Card>
                ))}
            </section>

        </main>
    );
}