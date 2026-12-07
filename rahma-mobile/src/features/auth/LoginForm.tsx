import React, { useState } from 'react';
import { View, Text, TextInput, TouchableOpacity, ActivityIndicator } from 'react-native';
import { useForm, Controller } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import {
  useFonts,
  PlusJakartaSans_500Medium,
  PlusJakartaSans_700Bold,
  PlusJakartaSans_800ExtraBold,
} from '@expo-google-fonts/plus-jakarta-sans';
import { useAuth } from '../../hooks/useAuth';
import { isValidPhone, normalizePhone } from './RegisterForm';

const schema = z.object({
  phoneNumber: z.string().refine(isValidPhone, 'Enter a valid number, like 06 12 34 56 78'),
  password: z.string().min(1, 'Enter your password'),
});

type FormData = z.infer<typeof schema>;

export default function LoginForm() {
  const { login } = useAuth();
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [showPassword, setShowPassword] = useState(false);
  const [fontsLoaded] = useFonts({
    PlusJakartaSans_500Medium,
    PlusJakartaSans_700Bold,
    PlusJakartaSans_800ExtraBold,
  });
  const font = (name: string) => (fontsLoaded ? { fontFamily: name } : undefined);
  const medium = font('PlusJakartaSans_500Medium');
  const bold = font('PlusJakartaSans_700Bold');
  const heavy = font('PlusJakartaSans_800ExtraBold');

  const { control, handleSubmit, formState: { errors, isSubmitting } } = useForm<FormData>({
    resolver: zodResolver(schema),
    // Test account is pre-filled in development builds only
    defaultValues: {
      phoneNumber: __DEV__ ? '+212600000001' : '',
      password: __DEV__ ? 'Passw0rd!' : '',
    },
  });

  const onSubmit = async (data: FormData) => {
    setSubmitError(null);
    try {
      const result = await login({ ...data, phoneNumber: normalizePhone(data.phoneNumber) });
      if (!result.ok) setSubmitError(result.error);
    } catch {
      setSubmitError('Could not log you in. Check your connection and try again.');
    }
  };

  const submit = handleSubmit(onSubmit);
  const box = (hasError: boolean) =>
    `flex-row items-center bg-white border rounded-xl ${hasError ? 'border-status-danger' : 'border-rahma-sage'}`;

  return (
    <View>
      <Text className="text-rahma-green mb-2" style={bold}>Phone number</Text>
      <Controller
        control={control}
        name="phoneNumber"
        render={({ field }) => (
          <View className={box(!!errors.phoneNumber)} style={{ minHeight: 52 }}>
            <TextInput
              ref={field.ref}
              value={field.value}
              onChangeText={field.onChange}
              onBlur={field.onBlur}
              accessibilityLabel="Phone number"
              placeholder="06 12 34 56 78"
              placeholderTextColor="#6B7F78"
              keyboardType="phone-pad"
              autoComplete="tel"
              textContentType="telephoneNumber"
              className="flex-1 px-4 py-3 text-base text-rahma-green"
              style={medium}
            />
          </View>
        )}
      />
      {errors.phoneNumber && (
        <Text className="text-status-danger mt-1" style={medium}>{errors.phoneNumber.message}</Text>
      )}

      <Text className="text-rahma-green mb-2 mt-4" style={bold}>Password</Text>
      <Controller
        control={control}
        name="password"
        render={({ field }) => (
          <View className={box(!!errors.password)} style={{ minHeight: 52 }}>
            <TextInput
              ref={field.ref}
              value={field.value}
              onChangeText={field.onChange}
              onBlur={field.onBlur}
              accessibilityLabel="Password"
              placeholder="Your password"
              placeholderTextColor="#6B7F78"
              secureTextEntry={!showPassword}
              autoCapitalize="none"
              autoCorrect={false}
              autoComplete="current-password"
              textContentType="password"
              returnKeyType="done"
              onSubmitEditing={() => submit()}
              className="flex-1 px-4 py-3 text-base text-rahma-green"
              style={medium}
            />
            <TouchableOpacity
              accessibilityRole="button"
              accessibilityLabel={showPassword ? 'Hide password' : 'Show password'}
              onPress={() => setShowPassword((v) => !v)}
              className="px-4 justify-center"
              style={{ minHeight: 44 }}
            >
              <Text className="text-rahma-green" style={bold}>{showPassword ? 'Hide' : 'Show'}</Text>
            </TouchableOpacity>
          </View>
        )}
      />
      {errors.password && (
        <Text className="text-status-danger mt-1" style={medium}>{errors.password.message}</Text>
      )}

      {submitError && (
        <View accessibilityRole="alert" className="bg-status-danger/10 border border-status-danger rounded-xl p-3 mt-4">
          <Text className="text-status-danger" style={medium}>{submitError}</Text>
        </View>
      )}

      <TouchableOpacity
        accessibilityRole="button"
        onPress={() => submit()}
        disabled={isSubmitting}
        className="bg-rahma-green rounded-full items-center justify-center mt-6"
        style={{ minHeight: 56, opacity: isSubmitting ? 0.7 : 1 }}
      >
        {isSubmitting ? (
          <ActivityIndicator color="#fff" />
        ) : (
          <Text className="text-white text-lg" style={heavy}>Log in</Text>
        )}
      </TouchableOpacity>
    </View>
  );
}