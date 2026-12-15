import { useEffect, useState } from "react";
import { Trans, useTranslation } from "react-i18next";
import { Link, useNavigate } from "react-router";
import { LogOut } from "lucide-react";

import type { Route } from "./+types/home";
import { DevComponentsButton } from "~/components/dev-components-button";
import { Button } from "~/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "~/components/ui/card";
import i18n from "~/i18n";
import { api } from "~/lib/api";
import { requireClient } from "~/lib/session";

export function meta({}: Route.MetaArgs) {
  return [
    { title: i18n.t("home.metaTitle") },
    { name: "description", content: i18n.t("home.metaDescription") },
  ];
}

export function clientLoader() {
  return requireClient();
}

type HelloResponse = { message: string };
type State =
  | { status: "loading" }
  | { status: "success"; message: string }
  | { status: "error"; error: string };

export default function Home() {
  const { t } = useTranslation();
  const [state, setState] = useState<State>({ status: "loading" });
  const navigate = useNavigate();
  const [logoutFailed, setLogoutFailed] = useState(false);

  async function logout() {
    setLogoutFailed(false);
    try {
      await api("/clients/logout", { method: "POST" });
      await navigate("/login", { replace: true });
    } catch {
      setLogoutFailed(true);
    }
  }

  useEffect(() => {
    const controller = new AbortController();

    fetch("/api/hello", { signal: controller.signal })
      .then((res) => {
        if (!res.ok) {
          throw new Error(i18n.t("home.unexpectedStatus", { status: res.status }));
        }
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
    <main className="flex min-h-screen flex-col items-center justify-center gap-5 p-6">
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
      <Button
          size="lg"
          nativeButton={false}
          render={<Link to="/flights" />}
      >
        {t("flights.search")}
      </Button>

      <Button
        variant="outline"
        size="lg"
        nativeButton={false}
        render={<Link to="/my-flights" />}
      >
        {t("home.myFlights")}
      </Button>

      <Button variant="outline" onClick={logout}>
        <LogOut data-icon="inline-start" />
        {t("home.logout")}
      </Button>

      {logoutFailed && (
        <p role="alert" className="text-destructive text-sm">
          {t("errors.UNKNOWN")}
        </p>
      )}
      <DevComponentsButton />
    </main>
  );
}
