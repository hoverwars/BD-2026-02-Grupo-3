import { useState } from "react";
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
  return [{ title: i18n.t("register.metaTitle") }];
}

export function clientLoader() {
  return requireGuest();
}

const fieldNames = [
  "documentNumber",
  "firstNames",
  "lastNames",
  "birthDate",
  "email",
  "password",
];

export default function Register() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const [mismatch, setMismatch] = useState(false);

  const { pending, error, onSubmit } = useApiForm(async (data) => {
    const differ = data.get("password") !== data.get("passwordConfirmation");
    setMismatch(differ);
    if (differ) return;

    await api("/clients", {
      method: "POST",
      body: {
        documentNumber: data.get("documentNumber"),
        firstNames: data.get("firstNames"),
        lastNames: data.get("lastNames"),
        birthDate: data.get("birthDate") || null,
        email: data.get("email"),
        password: data.get("password"),
      },
    });
    await navigate("/home", { replace: true });
  });

  const errorFor = (field: string) =>
    error?.field === field ? t(`errors.${error.code}`) : undefined;
  const generalError =
    error && !fieldNames.includes(error.field ?? "")
      ? t(`errors.${error.code}`)
      : undefined;

  return (
    <AuthCard
      wide
      title={t("register.title")}
      description={t("register.description")}
      errorMessage={generalError}
      footer={
        <>
          <span>{t("register.hasAccount")}</span>
          <Button variant="link" nativeButton={false} render={<Link to="/login" />}>
            {t("register.login")}
          </Button>
        </>
      }
    >
      {/* noValidate: the API validates, so messages are always in our language. */}
      <form onSubmit={onSubmit} noValidate>
        {/* Two columns, pairing related fields, to keep the page short. */}
        <FieldGroup className="grid items-start gap-4 sm:grid-cols-2">
          <FormField
            name="firstNames"
            label={t("register.firstNames")}
            autoComplete="given-name"
            error={errorFor("firstNames")}
          />
          <FormField
            name="lastNames"
            label={t("register.lastNames")}
            autoComplete="family-name"
            error={errorFor("lastNames")}
          />
          <FormField
            name="documentNumber"
            label={t("register.documentNumber")}
            error={errorFor("documentNumber")}
          />
          <FormField
            name="birthDate"
            label={t("register.birthDate")}
            type="date"
            autoComplete="bday"
            hint={t("register.birthDateHint")}
            error={errorFor("birthDate")}
          />
          <div className="sm:col-span-2">
            <FormField
              name="email"
              label={t("register.email")}
              type="email"
              autoComplete="email"
              error={errorFor("email")}
            />
          </div>
          <FormField
            name="password"
            label={t("register.password")}
            type="password"
            autoComplete="new-password"
            hint={t("register.passwordHint")}
            error={errorFor("password")}
          />
          <FormField
            name="passwordConfirmation"
            label={t("register.passwordConfirmation")}
            type="password"
            autoComplete="new-password"
            error={mismatch ? t("register.passwordMismatch") : undefined}
          />
          <Button
            type="submit"
            size="lg"
            className="sm:col-span-2"
            disabled={pending}
          >
            {pending ? t("register.submitting") : t("register.submit")}
          </Button>
        </FieldGroup>
      </form>
    </AuthCard>
  );
}
