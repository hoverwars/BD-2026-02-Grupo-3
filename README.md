# BD-2026-02-Grupo-3

This repository contains an aplication which allow to buy, cancel y handle flight reservations.


## Tech stack

| Layer    | Technology                     |
|----------|--------------------------------|
| Backend  | Java 25, Spring Boot, Maven    |
| Frontend | React Router, Vite, TypeScript, Tailwind CSS, shadcn/ui |
| Database | MySQL                          |

### Backend

The backend lives in `src/back` and is a classic Spring Boot REST API (Spring Web, built with Maven).
API routes are prefixed with `/api` (e.g. `GET /api/hello`).
Swagger UI is available at `/swagger-ui.html` only when the `ENVIRONMENT` environment variable is set to `DEV`.
The backend talks to MySQL through plain JDBC (`JdbcClient`, hand-written SQL, no ORM).
Connection settings live in `src/back/src/main/resources/application.yml` and can be overridden with the
environment variables `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`
(defaults: `localhost:3306`, database `aviacion`, user `flights`, password `flights`).
The schema is managed by Flyway migrations in `src/back/src/main/resources/db/migration`, applied at startup.

The code is layered as `controller` → `service` → `persistence`; business rules live in the services.
Services and repositories sit behind interfaces and are injected through constructors.
Interfaces are prefixed with `I` (`IClientService`), records live in `model/`, and those that map
database rows are suffixed with `Entity`.
Client accounts are served under `/api/clients` (see [doc/api/clients.md](doc/api/clients.md)).
Tickets are bought through `/api/purchases`, with a fake payment (see [doc/api/purchases.md](doc/api/purchases.md)).

**Run it** (requires JDK 25 only; Maven is provided by the Maven Wrapper):

```bash
cd src/back
./mvnw spring-boot:run          # Windows: .\mvnw.cmd spring-boot:run
# with Swagger enabled:
# Bash:       ENVIRONMENT=DEV ./mvnw spring-boot:run
# PowerShell: $env:ENVIRONMENT="DEV"; .\mvnw.cmd spring-boot:run
```

The API is served on `http://localhost:8080`. See [doc/dev/run_back.md](doc/dev/run_back.md) for details.


### Frontend

The frontend lives in `src/front` and is a React Router (framework mode) single-page app, without
server-side rendering, built with Vite and TypeScript.
Styling is done with Tailwind CSS and shadcn/ui components, themed in `app/app.css`.
The interface is in Spanish; every text lives in `app/i18n/locales/es.ts`.
Pages and their access rules are listed in [doc/front/pages.md](doc/front/pages.md).
In development, the Vite dev server proxies `/api/*` requests to the backend (`http://localhost:8080`),
so the frontend only ever calls its own origin (in production, front and back share the same server).

**Run it** (requires Node.js 22+; start the backend first to get a response from the API):

```bash
cd src/front
npm install
npm run dev
```

The app is served on `http://localhost:5173`. See [doc/dev/run_front.md](doc/dev/run_front.md) for details.


### Deployment

Every push to `main` deploys the application as Docker containers. See [doc/dev/deploy.md](doc/dev/deploy.md).
