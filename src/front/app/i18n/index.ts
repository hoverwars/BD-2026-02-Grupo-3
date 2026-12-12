import i18n from "i18next";
import { initReactI18next } from "react-i18next";

import es from "./locales/es";

export const defaultLocale = "es";
export const supportedLocales = ["es"] as const;

export const resources = {
  es: { translation: es },
} as const;

if (!i18n.isInitialized) {
  i18n.use(initReactI18next).init({
    resources,
    lng: defaultLocale,
    fallbackLng: defaultLocale,
    supportedLngs: supportedLocales,
    interpolation: { escapeValue: false }, // React already escapes values
    initAsync: false, // synchronous init so SSR renders translated text
  });
}

export default i18n;
