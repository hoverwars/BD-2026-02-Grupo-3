import { Plane } from "lucide-react";
import { cn } from "cn";

type RouteLineProps = {
  /** Airport codes in travel order: at least the origin and the destination. */
  codes: string[];
  /** Shown under the origin. */
  from?: React.ReactNode;
  /** Shown under the destination. */
  to?: React.ReactNode;
  className?: string;
};

/** Every airport of a journey on one line. It takes the colour of the surrounding text. */
export function RouteLine({ codes, from, to, className }: RouteLineProps) {
  const connecting = codes.length > 2;
  // Sizes follow the width of the line itself, not of the screen: a ticket is narrow on any screen.
  return (
    <div className={cn("@container flex flex-col gap-1", className)}>
      <ol className="flex items-center">
        {codes.map((code, index) => (
          <li
            key={code}
            className={cn("flex items-center", index > 0 && "flex-1")}
          >
            {index > 0 && (
              <span
                aria-hidden
                className="flex min-w-3 flex-1 items-center gap-1 px-1 @lg:px-3"
              >
                <span className="flex-1 border-t-2 border-dashed border-current opacity-40" />
                {/* On a narrow line, the codes need the room of the planes. */}
                <Plane
                  className={cn("size-4 rotate-45", connecting && "hidden @lg:block")}
                />
                <span className="flex-1 border-t-2 border-dashed border-current opacity-40" />
              </span>
            )}
            <span
              className={cn(
                "font-heading leading-none font-bold",
                connecting ? "text-xl @xs:text-2xl @lg:text-4xl" : "text-4xl @sm:text-5xl",
              )}
            >
              {code}
            </span>
          </li>
        ))}
      </ol>
      {(from || to) && (
        <div className="flex justify-between gap-4 text-sm">
          <div>{from}</div>
          <div className="text-right">{to}</div>
        </div>
      )}
    </div>
  );
}
