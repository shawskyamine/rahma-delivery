
import React from 'react';
import { Text, TouchableOpacity, View } from 'react-native';

import {
  useFonts,
  PlusJakartaSans_500Medium,
  PlusJakartaSans_700Bold,
} from '@expo-google-fonts/plus-jakarta-sans';

import {
  HouseLine,
  HandHeart,
  HandCoins,
  Check,
} from 'phosphor-react-native';

import type { Role } from '../../types/api.types';

const LIME = '#9AF03A';

export type PublicRole = Extract<
  Role,
  'BENEFICIARY' | 'VOLUNTEER' | 'DONOR'
>;

const ROLES = [
  {
    value: 'BENEFICIARY',
    label: 'My family needs support',
    description: 'Get connected with help and essential supplies.',
    Icon: HouseLine,
    accent: '#E8F3E8',
  },
  {
    value: 'VOLUNTEER',
    label: 'I want to volunteer',
    description: 'Give your time and help deliver aid.',
    Icon: HandHeart,
    accent: '#EAF4D9',
  },
  {
    value: 'DONOR',
    label: 'I want to donate',
    description: 'Share what you can to support families.',
    Icon: HandCoins,
    accent: '#F8EEDC',
  },
] satisfies {
  value: PublicRole;
  label: string;
  description: string;
  Icon: React.ElementType;
  accent: string;
}[];

interface Props {
  value: PublicRole;
  onChange: (role: PublicRole) => void;
}

export default function RoleSelector({ value, onChange }: Props) {
  const [fontsLoaded] = useFonts({
    PlusJakartaSans_500Medium,
    PlusJakartaSans_700Bold,
  });

  const medium = fontsLoaded
    ? { fontFamily: 'PlusJakartaSans_500Medium' }
    : undefined;

  const bold = fontsLoaded
    ? { fontFamily: 'PlusJakartaSans_700Bold' }
    : undefined;

  return (
    <View
      accessibilityRole="radiogroup"
      className="mb-4"
      style={{ gap: 10 }}
    >
      {ROLES.map((r) => {
        const selected = value === r.value;
        const Icon = r.Icon;

        return (
          <TouchableOpacity
            key={r.value}
            accessibilityRole="radio"
            accessibilityState={{ checked: selected }}
            onPress={() => onChange(r.value)}
            activeOpacity={0.85}
            className={`flex-row items-center rounded-2xl border p-4 ${
              selected
                ? 'bg-rahma-green border-rahma-green'
                : 'bg-white border-rahma-sage'
            }`}
            style={{
              minHeight: 88,
              borderWidth: selected ? 2 : 1,
            }}
          >
            {/* Role Icon */}
            <View
              className="items-center justify-center rounded-2xl mr-3"
              style={{
                width: 52,
                height: 52,
                backgroundColor: selected ? '#FFFFFF20' : r.accent,
              }}
            >
              <Icon
                size={29}
                weight="duotone"
                color={selected ? '#FFFFFF' : '#246447'}
              />
            </View>

            {/* Role Text */}
            <View className="flex-1">
              <Text
                className={`text-sm ${
                  selected ? 'text-white' : 'text-rahma-green'
                }`}
                style={[bold, { lineHeight: 21 }]}
              >
                {r.label}
              </Text>

              <Text
                className={`text-xs mt-1 ${
                  selected ? 'text-rahma-offwhite' : 'text-rahma-navy'
                }`}
                style={[
                  medium,
                  {
                    lineHeight: 18,
                    opacity: selected ? 0.9 : 0.8,
                  },
                ]}
              >
                {r.description}
              </Text>
            </View>

            {/* Selection Indicator */}
            <View
              className="items-center justify-center rounded-full ml-2"
              style={{
                width: 23,
                height: 23,
                borderWidth: selected ? 0 : 1.5,
                borderColor: selected ? LIME : '#A8B9B0',
                backgroundColor: selected ? LIME : 'transparent',
              }}
            >
              {selected && (
                <Check
                  size={15}
                  weight="bold"
                  color="#173F35"
                />
              )}
            </View>
          </TouchableOpacity>
        );
      })}
    </View>
  );
}
