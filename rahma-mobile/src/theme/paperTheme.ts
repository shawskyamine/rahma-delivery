import { MD3LightTheme } from "react-native-paper";
import { colors } from "./colors";

export const paperTheme = {
  ...MD3LightTheme,
  colors: {
    ...MD3LightTheme.colors,
    primary:      colors.rahma.green,
    secondary:    colors.rahma.navy,
    background:   colors.rahma.offwhite,
    surface:      colors.rahma.offwhite,
    tertiary:    colors.rahma.sage,
    onTertiary:  colors.rahma.lime,
    error:        colors.status.danger,
    onPrimary:    "#FFFFFF",
    onBackground: colors.rahma.green,
  },
};