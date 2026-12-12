import { Field, FieldDescription, FieldError, FieldLabel } from "~/components/ui/field";
import { Input } from "~/components/ui/input";

/** Labelled input with an optional hint and error message. */
export function FormField({
  name,
  label,
  hint,
  error,
  ...inputProps
}: React.ComponentProps<"input"> & {
  name: string;
  label: string;
  hint?: string;
  error?: string;
}) {
  return (
    <Field data-invalid={Boolean(error)}>
      <FieldLabel htmlFor={name}>{label}</FieldLabel>
      <Input id={name} name={name} aria-invalid={Boolean(error)} {...inputProps} />
      {hint && !error && <FieldDescription>{hint}</FieldDescription>}
      <FieldError>{error}</FieldError>
    </Field>
  );
}
