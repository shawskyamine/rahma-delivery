import React from "react";
import { TouchableOpacity, Text, ActivityIndicator } from "react-native";

type Props = {
  title: string;
  onPress?: () => void;
  variant?: "primary" | "outline";
  loading?: boolean;
};

export default function Button({ title, onPress, variant = "primary", loading }: Props) {
  const isPrimary = variant === "primary";
  return (
    <TouchableOpacity
      onPress={onPress}
      disabled={loading}
      className={`px-6 py-3 rounded-xl items-center ${
        isPrimary ? "bg-rahma-green" : "border border-rahma-green"
      }`}
    >
      {loading ? (
        <ActivityIndicator color={isPrimary ? "#fff" : "#173F35"} />
      ) : (
        <Text className={`font-semibold ${isPrimary ? "text-white" : "text-rahma-green"}`}>
          {title}
        </Text>
      )}
    </TouchableOpacity>
  );
}