# Running the frontend

The frontend is a React Router (framework mode) single-page application built with Vite, located in
`src/front`. Server-side rendering is disabled (`ssr: false`), so route modules use `clientLoader`, never `loader`.

| Page              | Access                                   |
|-------------------|------------------------------------------|
| `/`               | Public landing page                      |
| `/register`       | Create a client account                  |
| `/login`          | Client login                             |
| `/home`           | Logged-in clients only                   |
| `/dev/components` | Component gallery, development only      |

A logged-in client who opens `/`, `/register` or `/login` is sent to `/home`.

## Prerequisites

- Node.js 22+ (and npm)

Check your installation:

```bash
node -v
npm -v
```

## Install dependencies

```bash
cd src/front
npm install
```

## Start the dev server

```bash
npm run dev
```

The app is then available at `http://localhost:5173`.

## API proxy

The frontend always calls the API on its own origin, using relative URLs such as `/api/hello`.
In development, the Vite dev server (see `vite.config.ts`) proxies every `/api/*` request to the backend,
which is expected at `http://localhost:8080` by default. In production, front and back are served from the
same server, so no proxy is needed.

To use another backend URL:

Bash:

```bash
API_URL=http://localhost:9090 npm run dev
```

PowerShell:

```powershell
$env:API_URL = "http://localhost:9090"
npm run dev
```

Start the backend first (see [run_back.md](run_back.md)): without it, the public pages display but
accounts cannot be created or used.

## Other commands

| Command             | Description                              |
|---------------------|------------------------------------------|
| `npm run typecheck` | Generate route types and run TypeScript  |
| `npm run build`     | Create a production build in `build/`    |
| `npm run start`     | Preview the production build locally     |

The production build is static (`build/client/`). The server hosting it must answer unknown paths with
`index.html` and forward `/api/*` to the backend.

## Adding shadcn/ui components

```bash
npx shadcn@latest add <component>
```

Components are generated in `src/front/app/components/ui`.
