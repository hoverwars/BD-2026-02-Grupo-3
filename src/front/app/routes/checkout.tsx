import { Fragment, useState } from "react";
import { useTranslation } from "react-i18next";
import { Link, useLoaderData } from "react-router";
import { CreditCard } from "lucide-react";

import type { Route } from "./+types/checkout";
import { FlightTime } from "~/components/flight-time";
import { FormField } from "~/components/form-field";
import { Layover } from "~/components/layover";
import {
  LuggageFields,
  toLuggageRequests,
  type LuggageDraft,
} from "~/components/luggage-fields";
import { RouteLine } from "~/components/route-line";
import { Alert, AlertDescription } from "~/components/ui/alert";
import { Button } from "~/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "~/components/ui/card";
import { Label } from "~/components/ui/label";
import { RadioGroup, RadioGroupItem } from "~/components/ui/radio-group";
import i18n from "~/i18n";
import { api, ApiError } from "~/lib/api";
import type { Flight, Itinerary } from "~/lib/flights";
import { formatCOP } from "~/lib/format";
import { requireClient } from "~/lib/session";
import { useApiForm } from "~/lib/use-api-form";

type Receipt = {
  invoiceId: number;
  ticketId: number;
  purchasedAt: string;
  total: number;
  paymentMethod: PaymentMethod;
  travelClass: string;
  luggageCount: number;
  flights: { flight: Flight; seat: string }[];
};

const paymentMethods = ["TARJETA_CREDITO", "TARJETA_DEBITO"] as const;
type PaymentMethod = (typeof paymentMethods)[number];

const fieldNames = ["cardHolder", "cardNumber", "expiry", "cvv"];

export function meta() {
  return [{ title: i18n.t("checkout.metaTitle") }];
}

export async function clientLoader({ params }: Route.ClientLoaderArgs) {
  await requireClient();
  const flightIds = params.flightIds.split("-").join(",");
  try {
    const itinerary = await api<Itinerary>(
      `/itineraries?flights=${encodeURIComponent(flightIds)}`,
    );
    return { itinerary, error: null };
  } catch (error) {
    // An unknown flight or a lost connection is shown as a message, not as a crash.
    if (error instanceof ApiError && [400, 404, 409].includes(error.status)) {
      return { itinerary: null, error: error.code };
    }
    throw error;
  }
}

function Detail({ label, value }: { label: string; value: React.ReactNode }) {
  return (
    <div className="flex justify-between gap-4">
      <dt className="text-muted-foreground">{label}</dt>
      <dd className="text-right font-semibold">{value}</dd>
    </div>
  );
}

function FlightRows({ flight }: { flight: Flight }) {
  const { t } = useTranslation();
  return (
    <>
      <Detail
        label={t("checkout.flight")}
        value={`${flight.company} · ${flight.routeNumber}`}
      />
      <Detail
        label={t("checkout.itinerary")}
        value={`${flight.originCity} (${flight.originCode}) → ${flight.destinationCity} (${flight.destinationCode})`}
      />
      <Detail
        label={t("flights.date")}
        value={
          <>
            {flight.date} ·{" "}
            <FlightTime
              kind="departure"
              time={flight.departureTime}
              scheduledTime={flight.scheduledDepartureTime}
            />{" "}
            –{" "}
            <FlightTime
              kind="arrival"
              time={flight.arrivalTime}
              scheduledTime={flight.scheduledArrivalTime}
            />
          </>
        }
      />
      <Detail label={t("checkout.status")} value={flight.status} />
    </>
  );
}

function Invoice({ receipt }: { receipt: Receipt }) {
  const { t } = useTranslation();
  return (
    <Card>
      <CardHeader>
        <CardTitle role="status">{t("checkout.success")}</CardTitle>
        <CardDescription>
          {t("checkout.invoiceNumber", { number: receipt.invoiceId })}
        </CardDescription>
      </CardHeader>
      <CardContent>
        <dl className="flex flex-col gap-2 text-sm">
          <Detail label={t("checkout.ticket")} value={receipt.ticketId} />
          <Detail
            label={t("checkout.purchasedAt")}
            value={receipt.purchasedAt.replace("T", " ")}
          />
          {receipt.flights.map(({ flight, seat }) => (
            <div
              key={flight.id}
              className="flex flex-col gap-2 border-y-2 border-dashed border-input py-2"
            >
              <FlightRows flight={flight} />
              <Detail label={t("checkout.seat")} value={seat} />
            </div>
          ))}
          <Detail label={t("checkout.travelClass")} value={receipt.travelClass} />
          <Detail label={t("luggage.title")} value={receipt.luggageCount} />
          <Detail
            label={t("checkout.method")}
            value={t(`checkout.methods.${receipt.paymentMethod}`)}
          />
          <Detail label={t("checkout.total")} value={formatCOP(receipt.total)} />
        </dl>
        <Link to="/my-flights" className="mt-4 inline-block text-sm font-semibold text-primary">
          {t("home.myFlights")}
        </Link>
      </CardContent>
    </Card>
  );
}

/** The journey being bought, flight by flight. */
function Journey({ itinerary }: { itinerary: Itinerary }) {
  const { t } = useTranslation();
  const { flights, price } = itinerary;
  const first = flights[0];
  const last = flights[flights.length - 1];

  return (
    <Card>
      <CardContent className="flex flex-col gap-4">
        <RouteLine
          codes={[first.originCode, ...flights.map((flight) => flight.destinationCode)]}
          from={first.originCity}
          to={last.destinationCity}
        />
        {flights.map((flight, index) => (
          <Fragment key={flight.id}>
            {index > 0 && (
              <Layover
                city={flight.originCity}
                arrivalTime={flights[index - 1].arrivalTime}
                departureTime={flight.departureTime}
              />
            )}
            <dl className="flex flex-col gap-2 text-sm">
              <FlightRows flight={flight} />
            </dl>
          </Fragment>
        ))}
        <dl className="border-t-2 border-dashed border-input pt-4 text-sm">
          <Detail label={t("checkout.total")} value={formatCOP(price)} />
        </dl>
      </CardContent>
    </Card>
  );
}

function PurchaseForm({
  itinerary,
  onPurchased,
}: {
  itinerary: Itinerary;
  onPurchased: (receipt: Receipt) => void;
}) {
  const { t } = useTranslation();
  const [luggage, setLuggage] = useState<LuggageDraft[]>([]);

  const { pending, error, onSubmit } = useApiForm(async (data) => {
    const items = toLuggageRequests(luggage);
    if (!items) throw new ApiError("INVALID_LUGGAGE", "luggage", 400);

    onPurchased(
      await api<Receipt>("/purchases", {
        method: "POST",
        body: {
          flightIds: itinerary.flights.map((flight) => flight.id),
          payment: {
            method: data.get("method"),
            cardHolder: data.get("cardHolder"),
            cardNumber: data.get("cardNumber"),
            expiry: data.get("expiry"),
            cvv: data.get("cvv"),
          },
          luggage: items,
        },
      }),
    );
  });

  const errorFor = (field: string) =>
    error?.field === field ? t(`errors.${error.code}`) : undefined;
  const generalError =
    error && !fieldNames.includes(error.field ?? "")
      ? t(`errors.${error.code}`)
      : undefined;

  return (
    // noValidate: the API validates, so messages are always in our language.
    <form onSubmit={onSubmit} noValidate>
      <fieldset disabled={pending} className="flex flex-col gap-6">
        <LuggageFields value={luggage} onChange={setLuggage} />

        <Card>
          <CardHeader>
            <CardTitle>{t("checkout.payment")}</CardTitle>
            <CardDescription>{t("checkout.fakePayment")}</CardDescription>
          </CardHeader>
          <CardContent className="grid items-start gap-4 sm:grid-cols-2">
            <RadioGroup
              name="method"
              defaultValue={paymentMethods[0]}
              aria-label={t("checkout.method")}
              className="flex flex-wrap gap-6 sm:col-span-2"
            >
              {paymentMethods.map((method) => (
                <Label key={method} className="flex items-center gap-2">
                  <RadioGroupItem value={method} />
                  {t(`checkout.methods.${method}`)}
                </Label>
              ))}
            </RadioGroup>
            <div className="sm:col-span-2">
              <FormField
                name="cardHolder"
                label={t("checkout.cardHolder")}
                autoComplete="cc-name"
                error={errorFor("cardHolder")}
              />
            </div>
            <div className="sm:col-span-2">
              <FormField
                name="cardNumber"
                label={t("checkout.cardNumber")}
                inputMode="numeric"
                autoComplete="cc-number"
                error={errorFor("cardNumber")}
              />
            </div>
            <FormField
              name="expiry"
              label={t("checkout.expiry")}
              placeholder={t("checkout.expiryPlaceholder")}
              autoComplete="cc-exp"
              error={errorFor("expiry")}
            />
            <FormField
              name="cvv"
              label={t("checkout.cvv")}
              inputMode="numeric"
              autoComplete="cc-csc"
              error={errorFor("cvv")}
            />
          </CardContent>
        </Card>

        {generalError && (
          <Alert variant="destructive">
            <AlertDescription>{generalError}</AlertDescription>
          </Alert>
        )}

        <Button type="submit" size="lg">
          <CreditCard />
          {pending
            ? t("checkout.paying")
            : t("checkout.pay", { amount: formatCOP(itinerary.price) })}
        </Button>
      </fieldset>
    </form>
  );
}

export default function Checkout() {
  const { t } = useTranslation();
  const { itinerary, error } = useLoaderData<typeof clientLoader>();
  const [receipt, setReceipt] = useState<Receipt | null>(null);

  return (
    <main className="mx-auto flex min-h-screen max-w-2xl flex-col gap-6 p-6 md:p-10">
      <Link to="/flights" className="text-sm font-semibold text-primary">
        {t("checkout.back")}
      </Link>

      <h1 className="font-heading text-4xl font-bold">{t("checkout.title")}</h1>

      {error && <p role="alert">{t(`errors.${error}`)}</p>}

      {receipt && <Invoice receipt={receipt} />}

      {itinerary && !receipt && (
        <>
          <Journey itinerary={itinerary} />
          <PurchaseForm itinerary={itinerary} onPurchased={setReceipt} />
        </>
      )}
    </main>
  );
}
