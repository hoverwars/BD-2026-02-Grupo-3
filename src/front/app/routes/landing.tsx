import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import { CalendarX, PlaneTakeoff, Ticket } from "lucide-react";

import { DevComponentsButton } from "~/components/dev-components-button";
import { Badge } from "~/components/ui/badge";
import { Button } from "~/components/ui/button";
import {
  Card,
  CardDescription,
  CardHeader,
  CardTitle,
} from "~/components/ui/card";
import i18n from "~/i18n";
import { requireGuest } from "~/lib/session";

export function meta() {
  return [
    { title: i18n.t("landing.metaTitle") },
    { name: "description", content: i18n.t("landing.metaDescription") },
  ];
}

export function clientLoader() {
  return requireGuest();
}

const features = [
  { key: "buy", Icon: Ticket },
  { key: "cancel", Icon: CalendarX },
  { key: "manage", Icon: PlaneTakeoff },
] as const;

export default function Landing() {
  const { t } = useTranslation();

  return (
    <main className="mx-auto flex min-h-screen max-w-5xl flex-col justify-center gap-14 px-6 py-12">
      <header className="flex flex-col items-start gap-5">
        <Badge variant="outline">{t("landing.badge")}</Badge>
        <h1 className="max-w-2xl text-5xl font-semibold">{t("landing.title")}</h1>
        <p className="text-muted-foreground max-w-xl text-lg">
          {t("landing.description")}
        </p>
        <div className="flex flex-wrap gap-3">
          <Button size="lg" nativeButton={false} render={<Link to="/register" />}>
            {t("landing.register")}
          </Button>
          <Button
            size="lg"
            variant="outline"
            nativeButton={false}
            render={<Link to="/login" />}
          >
            {t("landing.login")}
          </Button>
        </div>
      </header>

      <section className="grid gap-5 sm:grid-cols-3">
        {features.map(({ key, Icon }) => (
          <Card key={key}>
            <CardHeader>
              <Icon className="text-primary mb-2 size-7" />
              <CardTitle>
                <h2>{t(`landing.features.${key}.title`)}</h2>
              </CardTitle>
              <CardDescription>
                {t(`landing.features.${key}.description`)}
              </CardDescription>
            </CardHeader>
          </Card>
        ))}
      </section>

      <DevComponentsButton />
    </main>
  );
}
