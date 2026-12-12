import { Toaster as Sonner, type ToasterProps } from "sonner"
import { CircleCheckIcon, InfoIcon, TriangleAlertIcon, OctagonXIcon, Loader2Icon } from "lucide-react"

const Toaster = ({ ...props }: ToasterProps) => {
  return (
    <Sonner
      theme="light"
      className="toaster group"
      icons={{
        success: (
          <CircleCheckIcon className="size-4" />
        ),
        info: (
          <InfoIcon className="size-4" />
        ),
        warning: (
          <TriangleAlertIcon className="size-4" />
        ),
        error: (
          <OctagonXIcon className="size-4" />
        ),
        loading: (
          <Loader2Icon className="size-4 animate-spin" />
        ),
      }}
      richColors
      style={
        {
          "--normal-bg": "var(--card)",
          "--normal-text": "var(--foreground)",
          "--normal-border": "var(--foreground)",
          "--success-bg": "color-mix(in oklch, var(--secondary) 35%, var(--card))",
          "--success-text": "var(--foreground)",
          "--success-border": "var(--foreground)",
          "--info-bg": "var(--card)",
          "--info-text": "var(--foreground)",
          "--info-border": "var(--foreground)",
          "--warning-bg": "color-mix(in oklch, var(--accent) 70%, var(--card))",
          "--warning-text": "var(--foreground)",
          "--warning-border": "var(--foreground)",
          "--error-bg": "color-mix(in oklch, var(--primary) 16%, var(--card))",
          "--error-text": "var(--foreground)",
          "--error-border": "var(--foreground)",
          "--border-radius": "1.25rem",
        } as React.CSSProperties
      }
      toastOptions={{
        classNames: {
          toast:
            "font-sans! border-2! shadow-[4px_4px_0_var(--foreground)]! py-3.5! px-4!",
          title: "font-heading! text-sm! font-semibold!",
          description: "text-foreground/70! text-xs!",
          icon: "bg-foreground text-background size-6! rounded-full p-1",
          actionButton:
            "bg-foreground! text-background! rounded-full! font-semibold! px-3!",
          cancelButton:
            "bg-muted! text-foreground! rounded-full! font-semibold! px-3!",
        },
      }}
      {...props}
    />
  )
}

export { Toaster }
