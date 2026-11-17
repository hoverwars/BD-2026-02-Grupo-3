import { useEffect, useState } from "react";

import type { Route } from "./+types/home";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "~/components/ui/card";

export function meta({}: Route.MetaArgs) {
  return [
    { title: "Flights - Hello world" },
    { name: "description", content: "Flight reservations application" },
  ];
}

type HelloResponse = { message: string };
type State =
  | { status: "loading" }
  | { status: "success"; message: string }
  | { status: "error"; error: string };

export default function Home() {
  const [state, setState] = useState<State>({ status: "loading" });

  useEffect(() => {
    const controller = new AbortController();

    fetch("/api/hello", { signal: controller.signal })
      .then((res) => {
        if (!res.ok) throw new Error(`Unexpected status ${res.status}`);
        return res.json() as Promise<HelloResponse>;
      })
      .then((data) => setState({ status: "success", message: data.message }))
      .catch((err: unknown) => {
        if (controller.signal.aborted) return;
        setState({
          status: "error",
          error: err instanceof Error ? err.message : "Unknown error",
        });
      });

    return () => controller.abort();
  }, []);

  return (
    <main className="flex min-h-screen items-center justify-center p-6">
      <Card className="w-full max-w-md">
        <CardHeader>
          <CardTitle>Hello world</CardTitle>
          <CardDescription>
            Response from <code>GET /api/hello</code>
          </CardDescription>
        </CardHeader>
        <CardContent>
          {state.status === "loading" && (
            <p className="text-muted-foreground">Loading...</p>
          )}
          {state.status === "success" && (
            <p className="text-lg font-medium">{state.message}</p>
          )}
          {state.status === "error" && (
            <p className="text-destructive">
              Could not reach the API: {state.error}
            </p>
          )}
        </CardContent>
      </Card>
    </main>
  );
}
