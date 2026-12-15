import * as React from "react"
import { useTranslation } from "react-i18next"
import { Plane } from "lucide-react"
import { cn } from "cn"

type Endpoint = {
  code: string
  city: string
  time: string
  /** Time planned before a delay, shown struck through next to the new one. */
  scheduledTime?: string
}

type TicketProps = {
  from: Endpoint
  to: Endpoint
  flight: string
  date: string
  seat?: string
  gate?: string
  price?: string
  status?: React.ReactNode
  className?: string
}

function Time({ time, scheduledTime }: Endpoint) {
  const { t } = useTranslation()
  if (!scheduledTime) return <>{time}</>
  return (
    // Both times wrap together on narrow screens.
    <span className="inline-block whitespace-nowrap">
      <span className="sr-only">{t("flights.scheduledDeparture")}: </span>
      <s>{scheduledTime}</s>{" "}
      <span className="sr-only">{t("flights.actualDeparture")}: </span>
      <strong className="text-foreground">{time}</strong>
    </span>
  )
}

function Field({ label, value }: { label: string; value?: string }) {
  if (!value) return null
  return (
    <div>
      <p className="text-muted-foreground text-[0.65rem] font-semibold tracking-widest uppercase">
        {label}
      </p>
      <p className="font-heading text-lg font-semibold">{value}</p>
    </div>
  )
}

/** Boarding-pass style card with a perforated stub. */
function Ticket({
  from,
  to,
  flight,
  date,
  seat,
  gate,
  price,
  status,
  className,
}: TicketProps) {
  const { t } = useTranslation()
  return (
    <div
      data-slot="ticket"
      className={cn(
        "flex flex-col overflow-hidden rounded-3xl border-2 border-foreground bg-card text-card-foreground shadow-[5px_5px_0_var(--secondary)] md:flex-row",
        className
      )}
    >
      <div className="flex flex-1 flex-col justify-center gap-5 p-6">
        <div className="flex items-center justify-between gap-3">
          <p className="text-muted-foreground text-sm font-medium">
            {flight} · {date}
          </p>
          {status}
        </div>
        <div className="flex items-center gap-4">
          <div>
            <p className="font-heading text-5xl leading-none font-semibold">
              {from.code}
            </p>
            <p className="text-muted-foreground mt-1 text-sm">
              {from.city} · <Time {...from} />
            </p>
          </div>
          <div className="flex min-w-12 flex-1 items-center gap-2">
            <span className="border-foreground/40 flex-1 border-t-2 border-dashed" />
            <span className="bg-accent border-foreground grid size-9 place-items-center rounded-full border-2">
              <Plane className="size-4 rotate-90" />
            </span>
            <span className="border-foreground/40 flex-1 border-t-2 border-dashed" />
          </div>
          <div className="text-right">
            <p className="font-heading text-5xl leading-none font-semibold">
              {to.code}
            </p>
            <p className="text-muted-foreground mt-1 text-sm">
              {to.city} · <Time {...to} />
            </p>
          </div>
        </div>
      </div>

      <div
        className={cn(
          "bg-accent/40 relative flex flex-row items-center justify-between gap-6 border-t-2 border-dashed border-foreground/60 p-6 md:w-56 md:flex-col md:items-start md:border-t-0 md:border-l-2",
          // Notches on both ends of the perforation, in the page background colour.
          "before:bg-background before:border-foreground before:absolute before:-top-3 before:-left-3 before:size-6 before:rounded-full before:border-2 before:content-['']",
          "after:bg-background after:border-foreground after:absolute after:-top-3 after:-right-3 after:size-6 after:rounded-full after:border-2 after:content-[''] md:after:top-auto md:after:right-auto md:after:-bottom-3 md:after:-left-3"
        )}
      >
        <div className="flex gap-6 md:flex-col md:gap-3">
          <Field label={t("ticket.seat")} value={seat} />
          <Field label={t("ticket.gate")} value={gate} />
        </div>
        <div className="flex flex-col items-end gap-2 md:items-start">
          <Field label={t("ticket.fare")} value={price} />
          <span
            aria-hidden
            className="h-8 w-28 rounded-sm opacity-80 [background:repeating-linear-gradient(90deg,var(--foreground)_0_2px,transparent_2px_5px,var(--foreground)_5px_6px,transparent_6px_9px)]"
          />
        </div>
      </div>
    </div>
  )
}

export { Ticket }
