import { useTranslation } from "react-i18next";
import { Clock } from "lucide-react";

import { formatDuration } from "~/lib/client-flights";

type LayoverProps = {
  city: string;
  arrivalTime: string;
  departureTime: string;
};

/** The wait between two connecting flights. */
export function Layover({ city, arrivalTime, departureTime }: LayoverProps) {
  const { t } = useTranslation();
  return (
    <p className="flex items-center justify-center gap-2 rounded-full border-2 border-dashed border-input px-4 py-2 text-sm font-semibold">
      <Clock aria-hidden className="size-4" />
      {t("flights.layover", { city })}
      {/* A delay may leave no time at all: no duration is better than a wrong one. */}
      {departureTime >= arrivalTime &&
        ` · ${formatDuration(arrivalTime, departureTime)}`}
    </p>
  );
}
