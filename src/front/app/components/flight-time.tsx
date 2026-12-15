import { useTranslation } from "react-i18next";

import { formatTime } from "~/lib/client-flights";

const labels = {
  departure: ["flights.scheduledDeparture", "flights.actualDeparture"],
  arrival: ["flights.scheduledArrival", "flights.actualArrival"],
} as const;

type FlightTimeProps = {
  time: string;
  /** Time planned by the route: struck through when the flight no longer keeps it. */
  scheduledTime?: string;
  kind: keyof typeof labels;
};

/** Departure or arrival time of a flight, with the planned one next to it after a delay. */
export function FlightTime({ time, scheduledTime, kind }: FlightTimeProps) {
  const { t } = useTranslation();
  const actual = formatTime(time);
  const scheduled = scheduledTime && formatTime(scheduledTime);
  if (!scheduled || scheduled === actual) return <>{actual}</>;

  const [scheduledLabel, actualLabel] = labels[kind];
  return (
    // Both times wrap together on narrow screens.
    <span className="inline-block whitespace-nowrap">
      <span className="sr-only">{t(scheduledLabel)}: </span>
      <s className="font-normal">{scheduled}</s>{" "}
      <span className="sr-only">{t(actualLabel)}: </span>
      <strong>{actual}</strong>
    </span>
  );
}
