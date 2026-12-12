import { useTranslation } from "react-i18next";
import { Link } from "react-router";
import { Palette } from "lucide-react";

import { Button } from "~/components/ui/button";

/** Floating link to the component gallery. Renders nothing in production. */
export function DevComponentsButton() {
  const { t } = useTranslation();

  if (!import.meta.env.DEV) return null;

  return (
    <Button
      variant="dark"
      nativeButton={false}
      render={<Link to="/dev/components" />}
      className="fixed right-6 bottom-6 shadow-lg"
    >
      <Palette data-icon="inline-start" />
      {t("common.devComponents")}
    </Button>
  );
}
