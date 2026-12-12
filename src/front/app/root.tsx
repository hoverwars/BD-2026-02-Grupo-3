import {
  isRouteErrorResponse,
  Links,
  Meta,
  Outlet,
  Scripts,
  ScrollRestoration,
} from "react-router";

import type { Route } from "./+types/root";
import { Skeleton } from "~/components/ui/skeleton";
import i18n from "./i18n";
import "./app.css";

export function Layout({ children }: { children: React.ReactNode }) {
  return (
    <html lang={i18n.language}>
      <head>
        <meta charSet="utf-8" />
        <meta name="viewport" content="width=device-width, initial-scale=1" />
        <Meta />
        <Links />
      </head>
      <body>
        {children}
        <ScrollRestoration />
        <Scripts />
      </body>
    </html>
  );
}

export default function App() {
  return <Outlet />;
}

// Shown while the first page loads, since there is no server-side rendering.
export function HydrateFallback() {
  return (
    <main
      className="flex min-h-screen items-center justify-center p-6"
      aria-busy="true"
      aria-label={i18n.t("common.loading")}
    >
      <Skeleton className="h-40 w-full max-w-md" />
    </main>
  );
}

export function ErrorBoundary({ error }: Route.ErrorBoundaryProps) {
  let message: string = i18n.t("root.errorTitle");
  let details: string = i18n.t("root.errorGeneric");
  let stack: string | undefined;

  if (isRouteErrorResponse(error)) {
    message =
      error.status === 404
        ? i18n.t("root.notFoundTitle")
        : i18n.t("root.errorTitleStatus");
    details =
      error.status === 404
        ? i18n.t("root.notFoundDetails")
        : error.statusText || details;
  } else if (import.meta.env.DEV && error && error instanceof Error) {
    details = error.message;
    stack = error.stack;
  }

  return (
    <main className="pt-16 p-4 container mx-auto">
      <h1>{message}</h1>
      <p>{details}</p>
      {stack && (
        <pre className="w-full p-4 overflow-x-auto">
          <code>{stack}</code>
        </pre>
      )}
    </main>
  );
}
