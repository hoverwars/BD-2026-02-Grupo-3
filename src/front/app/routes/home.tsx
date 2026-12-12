import { useEffect, useState } from "react";
import { Trans, useTranslation } from "react-i18next";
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
import i18n from "~/i18n";

export function meta({}: Route.MetaArgs) {
  return [
    { title: i18n.t("home.metaTitle") },
    { name: "description", content: i18n.t("home.metaDescription") },
  ];
}

type HelloResponse = { message: string };
type State =
  | { status: "loading" }
  | { status: "success"; message: string }
  | { status: "error"; error: string };

export default function Home() {
  const { t } = useTranslation();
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
          error: err instanceof Error ? err.message : i18n.t("common.unknownError"),
        });
      });

    return () => controller.abort();
  }, []);

  return (
    <main className="flex min-h-screen items-center justify-center p-6">
      <Card className="w-full max-w-md">
        <CardHeader>
          <CardTitle>{t("home.title")}</CardTitle>
          <CardDescription>
            <Trans i18nKey="home.description" components={{ code: <code /> }} />
          </CardDescription>
        </CardHeader>
        <CardContent>
          {state.status === "loading" && (
            <p className="text-muted-foreground">{t("common.loading")}</p>
          )}
          {state.status === "success" && (
            <p className="text-lg font-medium">{state.message}</p>
          )}
          {state.status === "error" && (
            <p className="text-destructive">
              {t("home.apiError", { error: state.error })}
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
