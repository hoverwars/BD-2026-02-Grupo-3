import { Button as ButtonPrimitive } from "@base-ui/react/button"
import { cva, type VariantProps } from "class-variance-authority"
import { cn } from "cn"

// "Pressable" look: ink outline + hard offset shadow that collapses on press.
const solid =
  "border-foreground shadow-[0_var(--lift)_0_var(--shadow-color,var(--foreground))] hover:-translate-y-px hover:shadow-[0_calc(var(--lift)+1px)_0_var(--shadow-color,var(--foreground))] active:translate-y-(--lift) active:shadow-none"

const buttonVariants = cva(
  "group/button inline-flex shrink-0 items-center justify-center rounded-full border-2 border-transparent bg-clip-padding text-sm font-semibold whitespace-nowrap transition-all outline-none select-none [--lift:3px] focus-visible:ring-3 focus-visible:ring-ring/50 focus-visible:ring-offset-2 focus-visible:ring-offset-background disabled:pointer-events-none disabled:opacity-50 aria-invalid:border-destructive aria-invalid:ring-3 aria-invalid:ring-destructive/20 [&_svg]:pointer-events-none [&_svg]:shrink-0 [&_svg:not([class*='size-'])]:size-4",
  {
    variants: {
      variant: {
        default: `${solid} bg-primary text-primary-foreground hover:bg-[color-mix(in_oklch,var(--primary),black_8%)]`,
        secondary: `${solid} bg-secondary text-secondary-foreground hover:bg-[color-mix(in_oklch,var(--secondary),white_15%)]`,
        accent: `${solid} bg-accent text-accent-foreground hover:bg-[color-mix(in_oklch,var(--accent),white_25%)]`,
        dark: `${solid} [--shadow-color:var(--primary)] bg-foreground text-background hover:bg-foreground/90`,
        outline: `${solid} bg-card text-foreground hover:bg-muted aria-expanded:bg-muted`,
        destructive: `${solid} bg-destructive text-white hover:bg-destructive/90`,
        ghost:
          "hover:bg-card hover:text-foreground aria-expanded:bg-card active:translate-y-px",
        link: "text-primary underline decoration-2 underline-offset-4 hover:text-secondary hover:decoration-secondary",
      },
      size: {
        default:
          "h-10 gap-2 px-5 has-data-[icon=inline-end]:pr-4 has-data-[icon=inline-start]:pl-4",
        xs: "h-6 gap-1 px-2.5 text-xs [--lift:2px] has-data-[icon=inline-end]:pr-1.5 has-data-[icon=inline-start]:pl-1.5 [&_svg:not([class*='size-'])]:size-3",
        sm: "h-8 gap-1 px-3.5 text-[0.8rem] [--lift:2px] has-data-[icon=inline-end]:pr-1.5 has-data-[icon=inline-start]:pl-1.5 [&_svg:not([class*='size-'])]:size-3.5",
        lg: "h-12 gap-2 px-7 text-base [--lift:4px] has-data-[icon=inline-end]:pr-5 has-data-[icon=inline-start]:pl-5",
        icon: "size-10",
        "icon-xs": "size-6 [--lift:2px] [&_svg:not([class*='size-'])]:size-3",
        "icon-sm": "size-8 [--lift:2px]",
        "icon-lg": "size-12 [--lift:4px]",
      },
    },
    defaultVariants: {
      variant: "default",
      size: "default",
    },
  }
)

function Button({
  className,
  variant = "default",
  size = "default",
  ...props
}: ButtonPrimitive.Props & VariantProps<typeof buttonVariants>) {
  return (
    <ButtonPrimitive
      data-slot="button"
      className={cn(buttonVariants({ variant, size, className }))}
      {...props}
    />
  )
}

export { Button, buttonVariants }
