import i18n from "i18next";
import { initReactI18next } from "react-i18next";
import * as Localization from "expo-localization";
import fr from "./fr.json";
import ar from "./ar.json";
import en from "./en.json";

const deviceLang = Localization.getLocales()[0]?.languageCode ?? "fr";

i18n.use(initReactI18next).init({
  compatibilityJSON: "v4",
  resources: {
    fr: { translation: fr },
    ar: { translation: ar },
    en: { translation: en },
  },
  lng: ["fr", "ar", "en"].includes(deviceLang) ? deviceLang : "fr",
  fallbackLng: "fr",
  interpolation: { escapeValue: false },
});

export default i18n;