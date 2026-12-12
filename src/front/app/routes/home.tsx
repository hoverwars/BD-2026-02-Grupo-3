import { useEffect, useState } from "react";
import { Link } from "react-router";
import { Palette } from "lucide-react";

import type { Route } from "./+types/home";
import { Button } from "~/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "~/components/ui/card";

export function meta({}: Route.MetaArgs) {
  return [
    { title: "Vuelos - Hola mundo" },
    { name: "description", content: "Aplicación de reserva de vuelos" },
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
        if (!res.ok) throw new Error(`Estado inesperado ${res.status}`);
        return res.json() as Promise<HelloResponse>;
      })
      .then((data) => setState({ status: "success", message: data.message }))
      .catch((err: unknown) => {
        if (controller.signal.aborted) return;
        setState({
          status: "error",
          error: err instanceof Error ? err.message : "Error desconocido",
        });
      });

    return () => controller.abort();
  }, []);

  return (
    <main className="flex min-h-screen items-center justify-center p-6">
      <Card className="w-full max-w-md">
        <CardHeader>
          <CardTitle>Hola mundo</CardTitle>
          <CardDescription>
            Respuesta de <code>GET /api/hello</code>
          </CardDescription>
        </CardHeader>
        <CardContent>
          {state.status === "loading" && (
            <p className="text-muted-foreground">Cargando...</p>
          )}
          {state.status === "success" && (
            <p className="text-lg font-medium">{state.message}</p>
          )}
          {state.status === "error" && (
            <p className="text-destructive">
              No se pudo contactar con la API: {state.error}
            </p>
          )}
        </CardContent>
      </Card>
      {import.meta.env.DEV && (
        <Button
          variant="dark"
          nativeButton={false}
          render={<Link to="/dev/components" />}
          className="fixed right-6 bottom-6 shadow-lg"
        >
          <Palette data-icon="inline-start" />
          Componentes (dev)
        </Button>
      )}
    </main>
  );
}
