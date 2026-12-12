import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import { ArrowLeft, TriangleAlert } from "lucide-react";

import { Alert, AlertTitle } from "~/components/ui/alert";
import { Button } from "~/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "~/components/ui/card";

/** Centered card shared by the sign-up and login pages. */
export function AuthCard({
  title,
  description,
  errorMessage,
  footer,
  wide = false,
  children,
}: {
  /** Leaves room for a two-column form. */
  wide?: boolean;
  title: string;
  description: string;
  /** Error that is not tied to a particular field. */
  errorMessage?: string;
  footer: React.ReactNode;
  children: React.ReactNode;
}) {
  const { t } = useTranslation();

  return (
    <main className="flex min-h-screen flex-col items-center justify-center gap-4 p-6">
      <Button variant="ghost" nativeButton={false} render={<Link to="/" />}>
        <ArrowLeft data-icon="inline-start" />
        {t("common.backToStart")}
      </Button>
      <Card className={wide ? "w-full max-w-2xl" : "w-full max-w-md"}>
        <CardHeader>
          <CardTitle>
            <h1 className="text-2xl">{title}</h1>
          </CardTitle>
          <CardDescription>{description}</CardDescription>
        </CardHeader>
        <CardContent className="flex flex-col gap-5">
          {errorMessage && (
            <Alert variant="destructive">
              <TriangleAlert />
              <AlertTitle>{errorMessage}</AlertTitle>
            </Alert>
          )}
          {children}
        </CardContent>
        <CardFooter className="justify-center gap-2">{footer}</CardFooter>
      </Card>
    </main>
  );
}
