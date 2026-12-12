import * as React from "react"
import { cva, type VariantProps } from "class-variance-authority"
import { cn } from "cn"

const alertVariants = cva(
  "group/alert relative grid w-full gap-0.5 rounded-2xl border-2 border-foreground px-4 py-3.5 text-left text-sm text-foreground shadow-[4px_4px_0_var(--alert-shadow,var(--border))] has-data-[slot=alert-action]:relative has-data-[slot=alert-action]:pr-18 has-[>svg]:grid-cols-[auto_1fr] has-[>svg]:gap-x-3 *:[svg]:row-span-2 *:[svg]:size-9 *:[svg]:self-center *:[svg]:rounded-full *:[svg]:border-2 *:[svg]:border-foreground *:[svg]:bg-(--alert-icon,var(--card)) *:[svg]:p-2 *:[svg]:text-foreground",
  {
    variants: {
      variant: {
        default: "bg-card",
        info: "bg-secondary/20 [--alert-icon:var(--secondary)] [--alert-shadow:var(--secondary)]",
        success: "bg-success/10 [--alert-icon:var(--secondary)] [--alert-shadow:var(--success)]",
        warning: "bg-accent/45 [--alert-icon:var(--accent)] [--alert-shadow:var(--accent)]",
        destructive: "bg-primary/10 [--alert-icon:var(--primary)] [--alert-shadow:var(--primary)] *:[svg]:text-primary-foreground",
      },
    },
    defaultVariants: {
      variant: "default",
    },
  }
)

function Alert({
  className,
  variant,
  ...props
}: React.ComponentProps<"div"> & VariantProps<typeof alertVariants>) {
  return (
    <div
      data-slot="alert"
      role="alert"
      className={cn(alertVariants({ variant }), className)}
      {...props}
    />
  )
}

function AlertTitle({ className, ...props }: React.ComponentProps<"div">) {
  return (
    <div
      data-slot="alert-title"
      className={cn(
        "font-heading font-semibold group-has-[>svg]/alert:col-start-2 [&_a]:underline [&_a]:underline-offset-3 [&_a]:hover:text-foreground",
        className
      )}
      {...props}
    />
  )
}

function AlertDescription({
  className,
  ...props
}: React.ComponentProps<"div">) {
  return (
    <div
      data-slot="alert-description"
      className={cn(
        "text-sm text-balance text-foreground/75 md:text-pretty [&_a]:underline [&_a]:underline-offset-3 [&_a]:hover:text-foreground [&_p:not(:last-child)]:mb-4",
        className
      )}
      {...props}
    />
  )
}

function AlertAction({ className, ...props }: React.ComponentProps<"div">) {
  return (
    <div
      data-slot="alert-action"
      className={cn("absolute top-2 right-2", className)}
      {...props}
    />
  )
}

export { Alert, AlertTitle, AlertDescription, AlertAction }
