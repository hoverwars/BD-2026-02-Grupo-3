const cop = new Intl.NumberFormat("es-CO", {
  style: "currency",
  currency: "COP",
  maximumFractionDigits: 0,
});

/** Formats an amount in Colombian pesos, e.g. 289900 -> "$ 289.900". */
export function formatCOP(amount: number): string {
  return cop.format(amount);
}
