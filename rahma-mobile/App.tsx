import "./global.css";
import React, { useState } from "react";
import { SafeAreaProvider } from "react-native-safe-area-context";
import { PaperProvider } from "react-native-paper";
import { useTranslation } from "react-i18next";
import {
  View,
  Text,
  I18nManager,
  TouchableOpacity,
  ScrollView,
} from "react-native";
import "./src/i18n";
import i18n from "./src/i18n";
import { paperTheme } from "./src/theme/paperTheme";
import Button from "./src/components/Button";
import Card from "./src/components/Card";
import SimulationBadge from "./src/components/SimulationBadge";

export default function App() {
  return (
    <SafeAreaProvider>
      <PaperProvider theme={paperTheme}>
        <Root />
      </PaperProvider>
    </SafeAreaProvider>
  );
}

function Root() {
  const { t } = useTranslation();
  const [lang, setLang] = useState(i18n.language);

  const changeLang = async (next: "fr" | "ar" | "en") => {
    await i18n.changeLanguage(next);
    I18nManager.forceRTL(next === "ar");
    setLang(next);
  };

  return (
    <ScrollView className="flex-1 bg-rahma-offwhite">
      <View className="p-6 gap-4">
        <SimulationBadge />

        <Text className="text-3xl font-bold text-rahma-green mt-4">
          {t("app.hello")}
        </Text>
        <Text className="text-base text-rahma-navy">
          {t("app.name")}
        </Text>

        <Card>
          <Text className="text-rahma-green text-sm mb-2 font-semibold">
            {t("language")}
          </Text>
          <View className="flex-row gap-2">
            {(["fr", "ar", "en"] as const).map((l) => (
              <TouchableOpacity
                key={l}
                onPress={() => changeLang(l)}
                className={`px-4 py-2 rounded-lg ${
                  lang === l ? "bg-rahma-green" : "bg-rahma-sage/30"
                }`}
              >
                <Text
                  className={`font-semibold ${
                    lang === l ? "text-white" : "text-rahma-green"
                  }`}
                >
                  {l.toUpperCase()}
                </Text>
              </TouchableOpacity>
            ))}
          </View>
        </Card>

        <Card>
          <Text className="text-rahma-green font-semibold mb-2">
            Palette preview
          </Text>
          <View className="flex-row gap-2">
            <View className="w-10 h-10 rounded bg-rahma-green" />
            <View className="w-10 h-10 rounded bg-rahma-navy" />
            <View className="w-10 h-10 rounded bg-rahma-sage" />
            <View className="w-10 h-10 rounded bg-status-success" />
            <View className="w-10 h-10 rounded bg-status-warning" />
            <View className="w-10 h-10 rounded bg-status-danger" />
          </View>
        </Card>

        <View className="mt-4">
          <Button title="Primary action" onPress={() => {}} />
        </View>
        <View>
          <Button title="Outline action" variant="outline" onPress={() => {}} />
        </View>
      </View>
    </ScrollView>
  );
}