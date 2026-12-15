# Purchases API

A logged-in client buys one ticket for one flight, with optional luggage, lists the flights bought and
cancels tickets.

| Route                             | Success                          |
|-----------------------------------|----------------------------------|
| `GET /api/flights/{flightId}`     | `200`, the flight to buy         |
| `POST /api/purchases`             | `201`, receipt (session required) |
| `GET /api/purchases`              | `200`, the flights bought (session required) |
| `DELETE /api/purchases/{ticketId}` | `204`, the ticket is cancelled (session required) |

## Request

```json
{
  "flightId": 42,
  "payment": {
    "method": "TARJETA_CREDITO",
    "cardHolder": "Ana Gómez",
    "cardNumber": "4242 4242 4242 4242",
    "expiry": "12/28",
    "cvv": "123"
  },
  "luggage": [
    { "type": "cabina", "weight": 8, "length": 50, "width": 30, "height": 20 }
  ]
}
```

- `method` is `TARJETA_CREDITO` or `TARJETA_DEBITO`.
- The card number has 13 to 19 digits and a valid check digit (Luhn). Spaces are ignored.
- `expiry` is `MM/YY`, not in the past. `cvv` has 3 or 4 digits.
- `luggage` may be empty. Its limits are in [luggage.md](../business/luggage.md).
- The price is not sent: it is the one of the flight.

## Fake payment

No money moves and no real card should be used. Card data is neither stored nor logged; the invoice
only keeps the payment method.

| Card number           | Result                                     |
|-----------------------|--------------------------------------------|
| `4242 4242 4242 4242` | Accepted                                   |
| `4000 0000 0000 0002` | **Declined** (`402`, `PAYMENT_DECLINED`)   |

Any other number with a valid check digit is accepted.

## Response

```json
{
  "invoiceId": 1,
  "ticketId": 1,
  "purchasedAt": "2026-12-14T14:03:00",
  "total": 289000,
  "paymentMethod": "TARJETA_CREDITO",
  "seat": "1A",
  "travelClass": "Economica",
  "luggageCount": 1,
  "flight": { "id": 42, "routeNumber": "AN001", "...": "..." }
}
```

## Business rules

- A flight is on sale when it is `Programado` or `Retrasado` and has not departed. The departure
  time used includes the delay.
- The first free seat is assigned (`1A` to `1F`, then `2A`...), up to the capacity of the aircraft.
- Only economy class is sold, one ticket per purchase.

## Transaction

The invoice (`Factura`), ticket (`Boleto`), seat (`Trayecto`), luggage (`Maleta`) and payment form one
database transaction: if any step fails, including a declined card, nothing is written.

The flight row is locked during the purchase, so two clients cannot get the same seat. A unique
constraint on `Trayecto (trayecto, asiento)` (migration `V9`) also forbids it.

The payment is the last step. A real gateway could not be rolled back with the database: replacing the
fake one would require refunding the charge if the commit failed.

## Flights bought

`GET /api/purchases` returns the flights of the logged-in client only.

```json
{
  "upcoming": [
    {
      "ticketId": 1,
      "invoiceId": 1,
      "purchasedAt": "2026-12-14T14:03:00",
      "price": 289000,
      "seat": "1A",
      "travelClass": "Economica",
      "flightId": 42,
      "routeNumber": "AN001",
      "company": "...",
      "status": "Programado",
      "date": "2026-12-20",
      "departureTime": "08:00:00",
      "scheduledDepartureTime": "08:00:00",
      "arrivalTime": "09:00:00",
      "scheduledArrivalTime": "09:00:00",
      "departure": { "airportCode": "BOG", "airport": "...", "city": "Bogota", "terminal": "...", "gate": "..." },
      "arrival": { "airportCode": "MDE", "airport": "...", "city": "Medellin", "terminal": "...", "gate": "..." },
      "luggage": [
        { "number": "...", "type": "cabina", "weight": 8, "length": 50, "width": 30, "height": 20 }
      ]
    }
  ],
  "past": []
}
```

- One element per flight of a ticket.
- A flight is `past` once its departure time, delay included, is over. `upcoming` is ordered soonest
  first and `past` latest first.
- The data is read from the view `vista_vuelos_cliente` (migrations `V10` and `V11`), which has one row per
  flight and bag.

## Cancellation

`DELETE /api/purchases/{ticketId}` cancels a ticket of the logged-in client. It has no body.

- A ticket can be cancelled until its flight departs, delay included.
- Its luggage (`Maleta`), seat (`Trayecto`), ticket (`Boleto`) and invoice (`Factura`) are deleted, in
  that order, in one transaction: if any step fails, nothing is deleted.
- The seat is free again and the flight stays on sale.
- The payment is fake, so nothing is refunded.
- The ticket of another client is reported as not found.

## Errors

Same format as the [clients API](clients.md#errors).

| Status | Codes |
|--------|-------|
| `400`  | `REQUIRED_FIELD`, `FIELD_TOO_LONG`, `INVALID_PAYMENT_METHOD`, `INVALID_CARD_NUMBER`, `INVALID_CARD_EXPIRY`, `INVALID_CVV`, `INVALID_LUGGAGE`, `INVALID_REQUEST` |
| `401`  | `NOT_AUTHENTICATED` |
| `402`  | `PAYMENT_DECLINED` |
| `404`  | `FLIGHT_NOT_FOUND`, `TICKET_NOT_FOUND` |
| `409`  | `FLIGHT_NOT_AVAILABLE`, `FLIGHT_FULL`, `TICKET_NOT_CANCELLABLE` |
