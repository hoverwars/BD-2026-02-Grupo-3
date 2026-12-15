# Frontend pages

| Page              | Access                                   |
|-------------------|------------------------------------------|
| `/`               | Public landing page                      |
| `/register`       | Create a client account                  |
| `/login`          | Client login                             |
| `/home`           | Logged-in clients only                   |
| `/dev/components` | Component gallery, development only      |
| `/flights`        | Logged-in clients only                   |
| `/checkout/:flightId` | Logged-in clients only: luggage, fake payment and invoice |
| `/my-flights`     | Logged-in clients only: flights bought, in the tabs upcoming and past |
| `/my-flights/:ticketId` | Logged-in clients only: boarding, luggage and purchase of one ticket, which can be cancelled before departure |

A logged-in client who opens `/`, `/register` or `/login` is sent to `/home`.

Server-side rendering is disabled (`ssr: false`), so route modules use `clientLoader`, never `loader`.
The guards of the table above are in `src/front/app/lib/session.ts`.
