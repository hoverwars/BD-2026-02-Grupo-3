import { useTranslation } from "react-i18next";
import { Link, useNavigate } from "react-router";

import { AuthCard } from "~/components/auth-card";
import { FormField } from "~/components/form-field";
import { Button } from "~/components/ui/button";
import { FieldGroup } from "~/components/ui/field";
import i18n from "~/i18n";
import { api } from "~/lib/api";
import { requireGuest } from "~/lib/session";
import { useApiForm } from "~/lib/use-api-form";

export function meta() {
  return [{ title: i18n.t("login.metaTitle") }];
}

export function clientLoader() {
  return requireGuest();
}

export default function Login() {
  const { t } = useTranslation();
  const navigate = useNavigate();

  const { pending, error, onSubmit } = useApiForm(async (data) => {
    await api("/clients/login", {
      method: "POST",
      body: { email: data.get("email"), password: data.get("password") },
    });
    await navigate("/home", { replace: true });
  });

  const errorFor = (field: string) =>
    error?.field === field ? t(`errors.${error.code}`) : undefined;

  return (
    <AuthCard
      title={t("login.title")}
      description={t("login.description")}
      errorMessage={
        error && error.field === null ? t(`errors.${error.code}`) : undefined
      }
      footer={
        <>
          <span>{t("login.noAccount")}</span>
          <Button variant="link" nativeButton={false} render={<Link to="/register" />}>
            {t("login.register")}
          </Button>
        </>
      }
    >
      <form onSubmit={onSubmit} noValidate>
        <FieldGroup>
          <FormField
            name="email"
            label={t("login.email")}
            type="email"
            autoComplete="email"
            error={errorFor("email")}
          />
          <FormField
            name="password"
            label={t("login.password")}
            type="password"
            autoComplete="current-password"
            error={errorFor("password")}
          />
          <Button type="submit" size="lg" disabled={pending}>
            {pending ? t("login.submitting") : t("login.submit")}
          </Button>
        </FieldGroup>
      </form>
    </AuthCard>
  );
}
