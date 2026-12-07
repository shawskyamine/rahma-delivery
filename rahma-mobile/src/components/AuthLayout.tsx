
import React from 'react';
import {
  Image,
  KeyboardAvoidingView,
  Platform,
  ScrollView,
  StatusBar,
  Text,
  TouchableOpacity,
  View,
} from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import {
  useFonts,
  PlusJakartaSans_500Medium,
  PlusJakartaSans_700Bold,
  PlusJakartaSans_800ExtraBold,
} from '@expo-google-fonts/plus-jakarta-sans';

// Logo lives in src/assets/ (transparent, cropped lockup, 1145x486)
const LOGO = require('../../assets/rahma-delivery-logo.png');
const LOGO_RATIO = 1145 / 486;
const LOGO_WIDTH = 230;
const LIME = '#9AF03A';

type Props = {
  title: string;
  subtitle: string;
  onBack: () => void;
  children: React.ReactNode;
  chips?: string[];
  note?: string;
  footerPrompt: string;
  footerAction: string;
  onFooterPress: () => void;
};

export default function AuthLayout({
  title,
  subtitle,
  onBack,
  children,
  chips,
  note,
  footerPrompt,
  footerAction,
  onFooterPress,
}: Props) {
  const insets = useSafeAreaInsets();

  const [fontsLoaded] = useFonts({
    PlusJakartaSans_500Medium,
    PlusJakartaSans_700Bold,
    PlusJakartaSans_800ExtraBold,
  });

  const medium = fontsLoaded
    ? { fontFamily: 'PlusJakartaSans_500Medium' }
    : undefined;

  const bold = fontsLoaded
    ? { fontFamily: 'PlusJakartaSans_700Bold' }
    : undefined;

  const heavy = fontsLoaded
    ? { fontFamily: 'PlusJakartaSans_800ExtraBold' }
    : undefined;

  return (
    <KeyboardAvoidingView
      behavior={Platform.OS === 'ios' ? 'padding' : undefined}
      className="flex-1 bg-rahma-green"
    >
      <StatusBar barStyle="light-content" />

      <ScrollView
        contentContainerStyle={{ flexGrow: 1 }}
        keyboardShouldPersistTaps="handled"
        showsVerticalScrollIndicator={false}
        bounces={false}
      >
        {/* Brand header - unchanged */}
        <View style={{ paddingTop: insets.top + 8 }} className="px-4 pb-10">
          <TouchableOpacity
            accessibilityRole="button"
            accessibilityLabel="Go back"
            hitSlop={{ top: 8, bottom: 8, left: 8, right: 8 }}
            onPress={onBack}
            className="items-center justify-center rounded-full"
            style={{ width: 44, height: 44, backgroundColor: '#FFFFFF1A' }}
          >
            <Text
              className="text-rahma-offwhite text-2xl"
              style={{ marginTop: -2 }}
            >
              ‹
            </Text>
          </TouchableOpacity>

          <View className="items-center mt-1">
            <Image
              source={LOGO}
              accessibilityLabel="Rahma Delivery, humanitarian aid"
              resizeMode="contain"
              style={{
                width: LOGO_WIDTH,
                height: LOGO_WIDTH / LOGO_RATIO,
              }}
            />
          </View>
        </View>

        {/* Form sheet */}
        <View
          className="flex-1 bg-rahma-offwhite px-6 pt-7"
          style={{
            borderTopLeftRadius: 32,
            borderTopRightRadius: 32,
            paddingBottom: Math.max(insets.bottom, 16) + 16,
          }}
        >
          {/* Heading */}
          <Text
            accessibilityRole="header"
            className="text-rahma-green text-3xl"
            style={[
              heavy,
              {
                letterSpacing: -0.8,
                lineHeight: 40,
              },
            ]}
          >
            {title}
          </Text>

          <Text
            className="text-rahma-navy text-base mt-2"
            style={[medium, { lineHeight: 24 }]}
          >
            {subtitle}
          </Text>

          {/* Optional chips */}
          {chips && chips.length > 0 && (
            <View className="flex-row flex-wrap mt-4" style={{ gap: 8 }}>
              {chips.map((c) => (
                <View
                  key={c}
                  className="flex-row items-center rounded-full px-3 py-2"
                  style={{ backgroundColor: '#173F3512' }}
                >
                  <View
                    style={{
                      width: 8,
                      height: 8,
                      borderRadius: 4,
                      backgroundColor: LIME,
                      borderWidth: 1,
                      borderColor: '#173F35',
                      marginRight: 8,
                    }}
                  />
                  <Text
                    className="text-rahma-green text-sm"
                    style={bold}
                  >
                    {c}
                  </Text>
                </View>
              ))}
            </View>
          )}

          {/* Form */}
          <View className="mt-7">
            {children}
          </View>

          {/* Legal note */}
          {note ? (
            <View
              className="mt-5 rounded-xl px-4 py-3"
              style={{ backgroundColor: '#173F350A' }}
            >
              <Text
                className="text-rahma-navy text-xs"
                style={[
                  medium,
                  {
                    lineHeight: 19,
                    opacity: 0.85,
                  },
                ]}
              >
                {note}
              </Text>
            </View>
          ) : null}

          {/* Login / Register navigation */}
          <TouchableOpacity
            accessibilityRole="button"
            accessibilityLabel={footerAction}
            onPress={onFooterPress}
            activeOpacity={0.7}
            className="mt-5 items-center justify-center"
            style={{ minHeight: 48 }}
          >
            <Text
              className="text-rahma-navy text-base"
              style={medium}
            >
              {footerPrompt}{' '}
              <Text
                className="text-rahma-green underline"
                style={bold}
              >
                {footerAction}
              </Text>
            </Text>
          </TouchableOpacity>
        </View>
      </ScrollView>
    </KeyboardAvoidingView>
  );
}
