import React, { useEffect, useRef, useState } from 'react';
import {
  AccessibilityInfo,
  Animated,
  Easing,
  Image,
  Pressable,
  ScrollView,
  StatusBar,
  StyleSheet,
  Text,
  View,
  useWindowDimensions,
} from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import {
  useFonts,
  PlusJakartaSans_500Medium,
  PlusJakartaSans_700Bold,
  PlusJakartaSans_800ExtraBold,
} from '@expo-google-fonts/plus-jakarta-sans';

import { Gift, DeliveryTruck, Home, ArrowRight } from 'iconoir-react-native';

import type { AuthStackParamList } from '../../navigation/types';

const LOGO = require('../../../assets/rahma-delivery-logo.png');
const LOGO_RATIO = 1145 / 486;

// Animated GIF with a transparent background, cropped tight to the scooter.
const SCOOTER = require('../../../assets/illustrations/scooter-delivery-rahma-transparent (1).gif');
const SCOOTER_RATIO = 423 / 422;

type Props = NativeStackScreenProps<AuthStackParamList, 'Welcome'>;

const LIME = '#9AF03A';
const SAGE = '#A8BDAF';
const ARCH_FILL = '#1E4A3E';

const WORDS = ['Food', 'Essentials', 'Care'];

const TILES = [
  { icon: Gift, label: 'Donate', color: '#B4E986' },
  { icon: DeliveryTruck, label: 'Deliver', color: SAGE },
  { icon: Home, label: 'Get help', color: '#2F7D5B' },
];

const SWAP_EVERY = 3600;

/* ========================================================================== */
/*  Animation helpers                                                         */
/* ========================================================================== */

/** Eases 0 -> 1 -> 0 forever. One shared value drives every idle motion. */
function usePingPong(duration: number, enabled: boolean) {
  const v = useRef(new Animated.Value(0)).current;

  useEffect(() => {
    if (!enabled) return;
    const loop = Animated.loop(
      Animated.sequence([
        Animated.timing(v, {
          toValue: 1,
          duration,
          easing: Easing.inOut(Easing.sin),
          useNativeDriver: true,
        }),
        Animated.timing(v, {
          toValue: 0,
          duration,
          easing: Easing.inOut(Easing.sin),
          useNativeDriver: true,
        }),
      ]),
    );
    loop.start();
    return () => loop.stop();
  }, [duration, enabled, v]);

  return v;
}

/**
 * A value that runs 0 -> 1 on a linear loop. `offset` (0..1) is where it
 * starts, so several items using the same hook don't move in lockstep.
 */
function useLoop(duration: number, offset: number, enabled: boolean) {
  const v = useRef(new Animated.Value(offset)).current;

  useEffect(() => {
    if (!enabled) return;
    let alive = true;
    v.setValue(offset);

    Animated.timing(v, {
      toValue: 1,
      duration: Math.max(duration * (1 - offset), 1),
      easing: Easing.linear,
      useNativeDriver: true,
    }).start(({ finished }) => {
      if (!finished || !alive) return;
      Animated.loop(
        Animated.timing(v, {
          toValue: 1,
          duration,
          easing: Easing.linear,
          useNativeDriver: true,
        }),
        { iterations: -1, resetBeforeIteration: true },
      ).start();
    });

    return () => {
      alive = false;
      v.stopAnimation();
    };
  }, [duration, offset, enabled, v]);

  return v;
}

/* ========================================================================== */
/*  Quiet background: drifting clouds + slowly rising dots                    */
/* ========================================================================== */

function Cloud({
  top,
  size,
  duration,
  offset,
  opacity,
  screenW,
  enabled,
}: {
  top: number;
  size: number;
  duration: number;
  offset: number;
  opacity: number;
  screenW: number;
  enabled: boolean;
}) {
  const p = useLoop(duration, offset, enabled);
  const W = size * 1.4;
  const H = size * 0.6;

  return (
    <Animated.View
      pointerEvents="none"
      style={{
        position: 'absolute',
        top,
        left: 0,
        width: W,
        height: H,
        opacity,
        transform: [
          {
            translateX: p.interpolate({
              inputRange: [0, 1],
              outputRange: [-W, screenW],
            }),
          },
        ],
      }}
    >
      {/* flat base + three puffs */}
      <View
        style={{
          position: 'absolute',
          left: 0,
          bottom: 0,
          width: W,
          height: H * 0.5,
          borderRadius: H * 0.25,
          backgroundColor: SAGE,
        }}
      />
      {[
        { l: 0.14, b: 0.22, d: 0.58 },
        { l: 0.36, b: 0.26, d: 0.82 },
        { l: 0.64, b: 0.22, d: 0.56 },
      ].map((c, i) => (
        <View
          key={i}
          style={{
            position: 'absolute',
            left: W * c.l,
            bottom: H * c.b,
            width: H * c.d,
            height: H * c.d,
            borderRadius: (H * c.d) / 2,
            backgroundColor: SAGE,
          }}
        />
      ))}
    </Animated.View>
  );
}

type DotCfg = {
  x: number; // 0..1 of screen width
  size: number;
  duration: number;
  offset: number;
  opacity: number;
  sway: number;
  color: string;
};

const DOTS: DotCfg[] = [
  { x: 0.08, size: 6, duration: 14000, offset: 0.1, opacity: 0.4, sway: 10, color: LIME },
  { x: 0.24, size: 4, duration: 17000, offset: 0.6, opacity: 0.35, sway: 14, color: SAGE },
  { x: 0.42, size: 5, duration: 15000, offset: 0.85, opacity: 0.35, sway: 8, color: LIME },
  { x: 0.62, size: 4, duration: 18000, offset: 0.35, opacity: 0.3, sway: 12, color: SAGE },
  { x: 0.8, size: 6, duration: 16000, offset: 0.7, opacity: 0.4, sway: 10, color: LIME },
  { x: 0.93, size: 4, duration: 19000, offset: 0.2, opacity: 0.3, sway: 14, color: SAGE },
];

function Dot({
  cfg,
  screenW,
  screenH,
  enabled,
}: {
  cfg: DotCfg;
  screenW: number;
  screenH: number;
  enabled: boolean;
}) {
  const p = useLoop(cfg.duration, cfg.offset, enabled);

  return (
    <Animated.View
      pointerEvents="none"
      style={{
        position: 'absolute',
        left: cfg.x * screenW,
        top: screenH - 40,
        width: cfg.size,
        height: cfg.size,
        borderRadius: cfg.size / 2,
        backgroundColor: cfg.color,
        opacity: p.interpolate({
          inputRange: [0, 0.15, 0.75, 1],
          outputRange: [0, cfg.opacity, cfg.opacity, 0],
        }),
        transform: [
          {
            translateY: p.interpolate({
              inputRange: [0, 1],
              outputRange: [0, -screenH * 0.75],
            }),
          },
          {
            translateX: p.interpolate({
              inputRange: [0, 0.25, 0.5, 0.75, 1],
              outputRange: [0, cfg.sway, 0, -cfg.sway, 0],
            }),
          },
        ],
      }}
    />
  );
}

/* ========================================================================== */
/*  Small UI helper                                                           */
/* ========================================================================== */

/** Button wrapper with a springy press-in / press-out. */
function PressScale({
  children,
  style,
  className,
  onPress,
  to = 0.96,
}: {
  children: React.ReactNode;
  style?: any;
  className?: string;
  onPress: () => void;
  to?: number;
}) {
  const scale = useRef(new Animated.Value(1)).current;
  const spring = (v: number) =>
    Animated.spring(scale, {
      toValue: v,
      useNativeDriver: true,
      speed: 40,
      bounciness: 6,
    }).start();

  return (
    <Pressable
      accessibilityRole="button"
      onPress={onPress}
      onPressIn={() => spring(to)}
      onPressOut={() => spring(1)}
    >
      <Animated.View
        className={className}
        style={[style, { transform: [{ scale }] }]}
      >
        {children}
      </Animated.View>
    </Pressable>
  );
}

/* ========================================================================== */
/*  Screen                                                                    */
/* ========================================================================== */

export default function WelcomeScreen({ navigation }: Props) {
  const insets = useSafeAreaInsets();
  const { width, height } = useWindowDimensions();

  const [fontsLoaded] = useFonts({
    PlusJakartaSans_500Medium,
    PlusJakartaSans_700Bold,
    PlusJakartaSans_800ExtraBold,
  });

  const font = (name: string) => (fontsLoaded ? { fontFamily: name } : null);
  const medium = font('PlusJakartaSans_500Medium');
  const bold = font('PlusJakartaSans_700Bold');
  const heavy = font('PlusJakartaSans_800ExtraBold');

  // Respect the system "reduce motion" setting: no loops, no GIF, no background.
  const [motion, setMotion] = useState(false);

  const entrance = useRef(new Animated.Value(0)).current;
  const word = useRef(new Animated.Value(1)).current;
  const [index, setIndex] = useState(0);

  const float = usePingPong(2200, motion);

  useEffect(() => {
    let cancelled = false;
    let timer: ReturnType<typeof setInterval> | undefined;

    const slide = (toValue: number) =>
      Animated.timing(word, {
        toValue,
        duration: 280,
        easing: Easing.inOut(Easing.cubic),
        useNativeDriver: true,
      });

    AccessibilityInfo.isReduceMotionEnabled().then((reduce) => {
      if (cancelled) return;

      if (reduce) {
        entrance.setValue(1);
        return;
      }

      setMotion(true);

      Animated.timing(entrance, {
        toValue: 1,
        duration: 900,
        easing: Easing.out(Easing.cubic),
        useNativeDriver: true,
      }).start();

      timer = setInterval(() => {
        slide(0).start(() => {
          setIndex((i) => (i + 1) % WORDS.length);
          slide(1).start();
        });
      }, SWAP_EVERY);
    });

    return () => {
      cancelled = true;
      if (timer) clearInterval(timer);
    };
  }, [entrance, word]);

  const rise = (start: number) => ({
    opacity: entrance.interpolate({
      inputRange: [start, start + 0.4],
      outputRange: [0, 1],
      extrapolate: 'clamp',
    }),
    transform: [
      {
        translateY: entrance.interpolate({
          inputRange: [start, start + 0.4],
          outputRange: [24, 0],
          extrapolate: 'clamp',
        }),
      },
    ],
  });

  // ---- Hero geometry: the original arch + logo ------------------------------
  const archWidth = Math.min(width - 64, 340);
  const archHeight = Math.min(archWidth * 0.8, height * 0.28);
  const radius = archWidth / 2;

  // Scooter sits to the right of the rotating word, no container
  const chipW = Math.min(128, (width - 48) * 0.38);
  const chipH = chipW / SCOOTER_RATIO;

  const headline = [
    heavy ?? { fontWeight: '800' as const },
    { fontSize: 38, lineHeight: 46, letterSpacing: -1 },
  ];

  // Faint clouds, spread over the upper half so they pass behind the arch and copy
  const clouds = [
    { top: height * 0.06, size: 90, duration: 90000, offset: 0.1, opacity: 0.12 },
    { top: height * 0.22, size: 64, duration: 120000, offset: 0.55, opacity: 0.09 },
    { top: height * 0.4, size: 80, duration: 105000, offset: 0.8, opacity: 0.1 },
  ];

  return (
    <View className="flex-1 bg-rahma-green">
      <StatusBar barStyle="light-content" />

      {/* ------------------------- QUIET BACKGROUND ------------------------- */}
      {motion && (
        <View
          pointerEvents="none"
          style={StyleSheet.absoluteFill}
          accessibilityElementsHidden
          importantForAccessibility="no-hide-descendants"
        >
          {clouds.map((c, i) => (
            <Cloud key={i} {...c} screenW={width} enabled={motion} />
          ))}
          {DOTS.map((cfg, i) => (
            <Dot
              key={i}
              cfg={cfg}
              screenW={width}
              screenH={height}
              enabled={motion}
            />
          ))}
        </View>
      )}

      <ScrollView
        bounces={false}
        showsVerticalScrollIndicator={false}
        contentContainerStyle={{
          flexGrow: 1,
          paddingTop: insets.top + 20,
          paddingBottom: Math.max(insets.bottom, 16) + 8,
        }}
      >
        {/* ------------------------------ HERO ------------------------------ */}
        <Animated.View style={[{ alignItems: 'center' }, rise(0)]}>
          <View
            style={{
              width: archWidth,
              height: archHeight,
              backgroundColor: ARCH_FILL,
              borderTopLeftRadius: radius,
              borderTopRightRadius: radius,
              borderBottomLeftRadius: 24,
              borderBottomRightRadius: 24,
              alignItems: 'center',
              justifyContent: 'center',
            }}
          >
            <Image
              source={LOGO}
              accessibilityLabel="Rahma Delivery, humanitarian aid"
              resizeMode="contain"
              style={{
                width: archWidth * 0.72,
                height: (archWidth * 0.72) / LOGO_RATIO,
              }}
            />
          </View>
        </Animated.View>

        {/* ----------------------------- COPY ------------------------------- */}
        <Animated.View style={[{ flex: 1 }, rise(0.2)]} className="px-6 pt-7">
          {motion && (
            <View
              pointerEvents="none"
              accessible={false}
              importantForAccessibility="no-hide-descendants"
              style={{
                position: 'absolute',
                right: 16,
                top: 28 + 46 - chipH + 6, // wheels land on the headline's first line
                width: chipW,
                height: chipH,
              }}
            >
              <Image
                source={SCOOTER}
                resizeMode="contain"
                style={{ width: chipW, height: chipH }}
              />
            </View>
          )}

          <View
            accessible
            accessibilityRole="header"
            accessibilityLabel="Food and essentials, delivered with dignity."
          >
            <View
              style={{
                flexDirection: 'row',
                alignItems: 'center',
                paddingRight: motion ? chipW + 4 : 0,
              }}
            >
              <Animated.Text
                numberOfLines={1}
                adjustsFontSizeToFit
                style={[
                  headline,
                  {
                    flexShrink: 1,
                    color: LIME,
                    opacity: word,
                    transform: [
                      {
                        translateY: word.interpolate({
                          inputRange: [0, 1],
                          outputRange: [14, 0],
                        }),
                      },
                    ],
                  },
                ]}
              >
                {WORDS[index]}
              </Animated.Text>
            </View>

            <Text className="text-rahma-offwhite" style={headline}>
              delivered with dignity.
            </Text>
          </View>

          <Text
            className="text-rahma-sage text-base mt-3"
            style={[medium, { lineHeight: 24 }]}
          >
            Donors, volunteers and families, connected through verified associations.
          </Text>

          <View className="flex-row mt-5 mb-6" style={{ gap: 10 }}>
            {TILES.map((t, i) => {
              const Icon = t.icon;

              return (
                <Animated.View
                  key={t.label}
                  style={[{ flex: 1 }, rise(0.3 + i * 0.07)]}
                >
                  <View
                    className="items-center rounded-2xl py-3"
                    style={{ backgroundColor: ARCH_FILL }}
                  >
                    <Icon width={30} height={30} color={t.color} strokeWidth={1.8} />
                    <Text
                      className="text-rahma-offwhite text-sm mt-1"
                      style={bold}
                    >
                      {t.label}
                    </Text>
                  </View>
                </Animated.View>
              );
            })}
          </View>
        </Animated.View>

        {/* ----------------------------- ACTIONS ---------------------------- */}
        <Animated.View style={rise(0.55)} className="px-6">
          <PressScale
            onPress={() => navigation.navigate('Register')}
            className="rounded-full flex-row items-center justify-center"
            style={{ backgroundColor: LIME, minHeight: 58, gap: 8 }}
          >
            <Text className="text-rahma-green text-lg" style={heavy}>
              Create account
            </Text>
            <Animated.View
              style={{
                transform: [
                  {
                    translateX: float.interpolate({
                      inputRange: [0, 1],
                      outputRange: [0, 5],
                    }),
                  },
                ],
              }}
            >
              <ArrowRight width={22} height={22} color="#0F3D2E" strokeWidth={2.4} />
            </Animated.View>
          </PressScale>

          <PressScale
            onPress={() => navigation.navigate('Login')}
            className="items-center justify-center mt-2"
            style={{ minHeight: 48 }}
            to={0.97}
          >
            <Text className="text-rahma-offwhite text-base" style={bold}>
              I already have an account
            </Text>
          </PressScale>

          <Text
            className="text-rahma-sage text-xs text-center mt-3"
            style={[medium, { lineHeight: 18 }]}
          >
            By continuing, you agree to our Terms of Service and Privacy Policy.
          </Text>
        </Animated.View>
      </ScrollView>
    </View>
  );
}