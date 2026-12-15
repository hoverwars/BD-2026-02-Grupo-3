# Purchases API

A logged-in client buys one ticket for a journey of one or several
[connecting flights](flights.md#connections), with optional luggage, lists the tickets bought and
cancels them.

| Route                             | Success                          |
|-----------------------------------|----------------------------------|
| `GET /api/itineraries?flights=…`  | `200`, the journey to buy        |
| `POST /api/purchases`             | `201`, receipt (session required) |
| `GET /api/purchases`              | `200`, the tickets bought (session required) |
| `DELETE /api/purchases/{ticketId}` | `204`, the ticket is cancelled (session required) |
| `GET /api/purchases/summary`      | `200`, totals of the tickets (session required) |
| `GET /api/purchases/frequent-destinations` | `200`, cities bought more than once (session required) |

## Request

```json
{
  "flightIds": [42, 51],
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

- `flightIds` has one to three flights, in travel order.
- `method` is `TARJETA_CREDITO` or `TARJETA_DEBITO`.
- The card number has 13 to 19 digits and a valid check digit (Luhn). Spaces are ignored.
- `expiry` is `MM/YY`, not in the past. `cvv` has 3 or 4 digits.
- `luggage` may be empty. Its limits are in [luggage.md](../business/luggage.md).
- The price is not sent: it is the sum of those of the flights.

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
  "total": 540000,
  "paymentMethod": "TARJETA_CREDITO",
  "travelClass": "Economica",
  "luggageCount": 1,
  "flights": [
    { "flight": { "id": 42, "routeNumber": "AN001", "...": "..." }, "seat": "1A" },
    { "flight": { "id": 51, "routeNumber": "AN007", "...": "..." }, "seat": "3C" }
  ]
}
```

## Business rules

- A flight is on sale when it is `Programado` or `Retrasado` and has not departed. The departure
  time used includes the delay.
- The flights must still connect when they are bought.
- One invoice and one ticket cover the whole journey, with one seat per flight. The first free seat of
  each flight is assigned (`1A` to `1F`, then `2A`...), up to the capacity of the aircraft.
- Luggage belongs to the ticket: it is checked through to the last airport.
- Only economy class is sold, one ticket per purchase.

## Transaction

The invoice (`Factura`), ticket (`Boleto`), seats (`Trayecto`), luggage (`Maleta`) and payment form one
database transaction: if any step fails, including a declined card, nothing is written.

The flight rows are locked during the purchase, by ascending identifier to avoid deadlocks, so two
clients cannot get the same seat. A unique
constraint on `Trayecto (trayecto, asiento)` (migration `V9`) also forbids it.

The payment is the last step. A real gateway could not be rolled back with the database: replacing the
fake one would require refunding the charge if the commit failed.

## Tickets bought

`GET /api/purchases` returns the tickets of the logged-in client only.

```json
{
  "upcoming": [
    {
      "ticketId": 1,
      "invoiceId": 1,
      "purchasedAt": "2026-12-14T14:03:00",
      "price": 540000,
      "travelClass": "Economica",
      "cancellable": true,
      "flights": [
        {
          "flightId": 42,
          "routeNumber": "AN001",
          "company": "...",
          "status": "Programado",
          "date": "2026-12-20",
          "departureTime": "06:00:00",
          "scheduledDepartureTime": "06:00:00",
          "arrivalTime": "07:00:00",
          "scheduledArrivalTime": "07:00:00",
          "seat": "1A",
          "departure": { "airportCode": "BOG", "airport": "...", "city": "Bogota", "terminal": "...", "gate": "..." },
          "arrival": { "airportCode": "MDE", "airport": "...", "city": "Medellin", "terminal": "...", "gate": "..." }
        }
      ],
      "luggage": [
        { "number": "...", "type": "cabina", "weight": 8, "length": 50, "width": 30, "height": 20 }
      ]
    }
  ],
  "past": []
}
```

- `flights` is in travel order.
- A ticket is `past` once its last flight has departed, delay included. `upcoming` is ordered soonest
  first and `past` latest first, by first departure.
- `cancellable` is true until the first flight departs.
- The data is read from the view `vista_vuelos_cliente` (migrations `V10` and `V11`), which has one row per
  flight and bag.

## Summary

`GET /api/purchases/summary` aggregates the tickets of the logged-in client. Amounts are in COP and
are zero without tickets; the average is rounded to the peso.

```json
{ "tickets": 2, "totalSpent": 750000, "averagePrice": 375000, "highestPrice": 450000 }
```

## Frequent destinations

`GET /api/purchases/frequent-destinations` returns the airports where at least two tickets of the
client end, most visited first. A ticket ends where its last flight lands: connections do not count.

```json
[{ "code": "MDE", "city": "Medellin", "visits": 2 }]
```

## Cancellation

`DELETE /api/purchases/{ticketId}` cancels a ticket of the logged-in client. It has no body.

- A ticket can be cancelled until its first flight departs, delay included.
- Its luggage (`Maleta`), seats (`Trayecto`), ticket (`Boleto`) and invoice (`Factura`) are deleted, in
  that order, in one transaction: if any step fails, nothing is deleted.
- The seats are free again and the flights stay on sale.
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
| `409`  | `FLIGHT_NOT_AVAILABLE`, `FLIGHT_FULL`, `INVALID_ITINERARY`, `TICKET_NOT_CANCELLABLE` |
