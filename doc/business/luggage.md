# Luggage validation

## Business rules

Luggage is optional and associated with a purchased ticket.

All measurements must be positive. Weight is expressed in kilograms and dimensions in centimeters.

| Type | Maximum weight | Maximum dimensions |
|---|---|---|
| cabina | 10 kg | 55 × 35 × 25 cm |
| bodega | 23 kg | 158 linear cm |

## Database constraints

Migration `V7__luggage_constraints.sql` adds:

- `chk_maleta_tipo`
- `chk_maleta_medidas_positivas`
- `chk_maleta_limites`

These constraints prevent invalid luggage records during INSERT and UPDATE operations.

## Backend integration

The purchase service must call `ILuggageService.addToTicket(ticketId, luggage)` within its purchase transaction.

The luggage service validates all items before inserting them using JDBC. Invalid luggage generates the `INVALID_LUGGAGE` business error.

## Frontend integration

The reusable `LuggageFields` component allows customers to add, remove and validate luggage items.

The `toLuggageRequests` function converts the form data into purchase request items and returns null when validation fails.

The component can be tested in the development component gallery.

## Scope

Luggage is added on the checkout page and written in the purchase transaction
(see [purchases.md](../api/purchases.md)). Luggage pricing is not defined: it does not change the total.
