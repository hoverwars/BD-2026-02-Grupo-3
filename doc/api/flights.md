# Flights API

Provides airport information and flight search with optional price filtering.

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
| maxPrice | No | Maximum price in COP |

Example:

`GET /api/flights?origin=BOG&destination=MDE&date=2026-12-20&maxPrice=400000`

## One flight

`GET /api/flights/{flightId}`

Returns the flight shown on the checkout page, or `404` with `FLIGHT_NOT_FOUND`.
Buying it is described in [purchases.md](purchases.md).

## Business rules

- Both airports must exist.
- Origin and destination must be different.
- Past dates are not accepted.
- Maximum price must be a positive integer when provided.
- Only scheduled (`Programado`) and delayed (`Retrasado`) flights are returned.
- `departureTime` and `arrivalTime` are the actual times, delay included.
- `scheduledDepartureTime` and `scheduledArrivalTime` are the times planned by the route. Both
  endpoints return them.
- Results are ordered by ascending price and flight identifier.
- A search without matching flights returns an empty list.

## Database

Flight searches use hand-written SQL through Spring JdbcClient.

Migration V5 adds composite indexes for airport pairs and flight search filters.

Migration V8 adds the `ev_generar_retrasos` event: every 5 minutes it randomly delays some of the
flights departing within the next 2 hours, by 15 to 120 minutes.

## Responses

- 200: Successful query.
- 400: Invalid search parameters.