# Flights API

Provides airport information and the search of direct and connecting journeys, with optional price
filtering.

## Airports

`GET /api/airports`

Returns the list of airports ordered by city and IATA code.

## Flight search

`GET /api/flights`

| Parameter | Required | Description |
|---|---|---|
| origin | Yes | Origin airport IATA code |
| destination | Yes | Destination airport IATA code |
| date | Yes | Flight date (YYYY-MM-DD) |
| maxPrice | No | Maximum price of the whole journey, in COP |
| sort | No | `price` (default), `departure` (earliest first) or `departureDesc` (latest first) |

Example:

`GET /api/flights?origin=BOG&destination=MDE&date=2026-12-20&maxPrice=400000`

The response is a list of journeys. `flights` is in travel order, `price` is their sum:

```json
[
  {
    "flights": [
      { "id": 42, "routeNumber": "AN001", "originCode": "BOG", "destinationCode": "MDE", "...": "..." },
      { "id": 51, "routeNumber": "AN007", "originCode": "MDE", "destinationCode": "CLO", "...": "..." }
    ],
    "price": 540000
  }
]
```

## Price calendar

`GET /api/flights/prices?origin=BOG&destination=MDE&date=2026-12-20`

For each of the 14 days starting on `date`, the cheapest direct flight on sale that has not departed and the number of
direct flights. Connecting journeys are not counted, and a day without a direct flight is left out.
The three parameters are required and checked like those of the search.

```json
[{ "date": "2026-12-20", "lowestPrice": 189000, "flights": 3 }]
```

## One journey

`GET /api/itineraries?flights=42,51`

Returns the journey made of these flights, in travel order, shown on the checkout page. Errors:
`400` `REQUIRED_FIELD`, `404` `FLIGHT_NOT_FOUND`, `409` `INVALID_ITINERARY`. Buying it is described in
[purchases.md](purchases.md).

## Connections

- A journey has at most three flights (two connections).
- All its flights are on the same day.
- Each flight leaves from the airport where the previous one landed, at least 45 minutes later. The
  actual times are used, delay included.
- An airport is visited once.
- A delay announced after a purchase may break a connection: this is not handled.

## Business rules

- Both airports must exist.
- Origin and destination must be different.
- Past dates are not accepted.
- Maximum price must be a positive integer when provided.
- Only scheduled (`Programado`) and delayed (`Retrasado`) flights are returned.
- A flight that has departed, delay included, is neither listed nor counted in the price calendar.
- `departureTime` and `arrivalTime` are the actual times, delay included.
- `scheduledDepartureTime` and `scheduledArrivalTime` are the times planned by the route. Both
  endpoints return them.
- With `sort=price`, results are ordered by ascending price, number of flights, departure and flight
  identifiers. With `departure` and `departureDesc`, they are ordered by departure of the first flight
  (ascending or descending), then price, number of flights and identifiers.
- A search without matching journeys returns an empty list.

## Database

Flight searches use hand-written SQL through Spring JdbcClient. Connections are computed by one query
that joins the flights of the day with themselves, once per connection.

Migration V5 adds composite indexes for airport pairs and flight search filters.

Migration V8 adds the `ev_generar_retrasos` event: every 5 minutes it randomly delays some of the
flights departing within the next 2 hours, by 15 to 120 minutes.

Migration V12 adds the trigger `trg_vuelo_retraso`: each change of departure time of a flight is kept
in the table `HistorialRetraso`, with the previous and new departure and arrival times.

## Responses

- 200: Successful query.
- 400: Invalid search parameters (`INVALID_SORT` for an unknown `sort`).