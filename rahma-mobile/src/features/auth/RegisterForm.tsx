
import React, { useState } from 'react';
import {
  ActivityIndicator,
  Text,
  TextInput,
  TextInputProps,
  TouchableOpacity,
  View,
} from 'react-native';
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
import RoleSelector from './RoleSelector';

// Normalize Moroccan and international phone numbers
export function normalizePhone(input: string): string {
  const n = input.replace(/[\s().-]/g, '');
  if (n.startsWith('00')) return `+${n.slice(2)}`;
  if (/^0[5-7]\d{8}$/.test(n)) return `+212${n.slice(1)}`;
  return n;
}

export const isValidPhone = (input: string) => {
  const n = normalizePhone(input);
  return n.startsWith('+212')
    ? /^\+212[5-7]\d{8}$/.test(n)
    : /^\+[1-9]\d{7,14}$/.test(n);
};

const schema = z.object({
  fullName: z.string().trim().min(2, 'Enter your full name'),
  phoneNumber: z.string().refine(
    isValidPhone,
    'Enter a valid number, like 06 12 34 56 78'
  ),
  password: z.string().min(8, 'Use at least 8 characters'),
  role: z.enum(['BENEFICIARY', 'VOLUNTEER', 'DONOR']),
});

type FormData = z.infer<typeof schema>;

export default function RegisterForm() {
  const { register } = useAuth();
  const [submitError, setSubmitError] = useState<string | null>(null);
  const [showPassword, setShowPassword] = useState(false);

  // Same fonts as LoginForm
  const [fontsLoaded] = useFonts({
    PlusJakartaSans_500Medium,
    PlusJakartaSans_700Bold,
    PlusJakartaSans_800ExtraBold,
  });

  const font = (name: string) =>
    fontsLoaded ? { fontFamily: name } : undefined;

  const medium = font('PlusJakartaSans_500Medium');
  const bold = font('PlusJakartaSans_700Bold');
  const heavy = font('PlusJakartaSans_800ExtraBold');

  const {
    control,
    handleSubmit,
    setFocus,
    formState: { errors, isSubmitting },
  } = useForm<FormData>({
    resolver: zodResolver(schema),
    mode: 'onTouched',
    defaultValues: {
      fullName: '',
      phoneNumber: '',
      password: '',
      role: 'BENEFICIARY',
    },
  });

  const onSubmit = async (data: FormData) => {
    setSubmitError(null);

    try {
      const result = await register({
        ...data,
        phoneNumber: normalizePhone(data.phoneNumber),
        preferredLanguage: 'FR',
      });

      if (!result.ok) setSubmitError(result.error);
    } catch {
      setSubmitError(
        'Could not create your account. Check your connection and try again.'
      );
    }
  };

  const submit = handleSubmit(onSubmit);

  // Same input styling as LoginForm
  const box = (hasError: boolean) =>
    `flex-row items-center bg-white border rounded-xl ${
      hasError ? 'border-status-danger' : 'border-rahma-sage'
    }`;

  const renderField = (
    label: string,
    inputRef: React.Ref<React.ComponentRef<typeof TextInput>>,
    error: string | undefined,
    inputProps: TextInputProps,
    action?: React.ReactNode,
  ) => (
    <View className="mb-4">
      <Text className="text-rahma-green mb-2" style={bold}>
        {label}
      </Text>

      <View className={box(!!error)} style={{ minHeight: 52 }}>
        <TextInput
          ref={inputRef}
          accessibilityLabel={label}
          placeholderTextColor="#6B7F78"
          className="flex-1 px-4 py-3 text-base text-rahma-green"
          style={medium}
          {...inputProps}
        />
        {action}
      </View>

      {error && (
        <Text
          accessibilityLiveRegion="polite"
          className="text-status-danger mt-1"
          style={medium}
        >
          {error}
        </Text>
      )}
    </View>
  );

  return (
    <View>
      {/* Full name */}
      <Controller
        control={control}
        name="fullName"
        render={({ field }) =>
          renderField(
            'Full name',
            field.ref,
            errors.fullName?.message,
            {
              placeholder: 'Your full name',
              value: field.value,
              onChangeText: field.onChange,
              onBlur: field.onBlur,
              autoCapitalize: 'words',
              autoComplete: 'name',
              textContentType: 'name',
              returnKeyType: 'next',
              onSubmitEditing: () => setFocus('phoneNumber'),
            }
          )
        }
      />

      {/* Phone number */}
      <Controller
        control={control}
        name="phoneNumber"
        render={({ field }) =>
          renderField(
            'Phone number',
            field.ref,
            errors.phoneNumber?.message,
            {
              placeholder: '06 12 34 56 78',
              value: field.value,
              onChangeText: field.onChange,
              onBlur: field.onBlur,
              keyboardType: 'phone-pad',
              autoComplete: 'tel',
              textContentType: 'telephoneNumber',
            }
          )
        }
      />

      {/* Password */}
      <Controller
        control={control}
        name="password"
        render={({ field }) =>
          renderField(
            'Password',
            field.ref,
            errors.password?.message,
            {
              value: field.value,
              onChangeText: field.onChange,
              onBlur: field.onBlur,
              autoCapitalize: 'none',
              autoCorrect: false,
              autoComplete: 'new-password',
              textContentType: 'newPassword',
              returnKeyType: 'done',
              secureTextEntry: !showPassword,
              placeholder: 'At least 8 characters',
            },
            <TouchableOpacity
              accessibilityRole="button"
              accessibilityLabel={
                showPassword ? 'Hide password' : 'Show password'
              }
              onPress={() => setShowPassword((v) => !v)}
              className="px-4 justify-center"
              style={{ minHeight: 44 }}
            >
              <Text className="text-rahma-green" style={bold}>
                {showPassword ? 'Hide' : 'Show'}
              </Text>
            </TouchableOpacity>
          )
        }
      />

      {/* Role */}
      <Text className="text-rahma-green mb-2" style={bold}>
        I am a...
      </Text>

      <Controller
        control={control}
        name="role"
        render={({ field }) => (
          <RoleSelector
            value={field.value}
            onChange={field.onChange}
          />
        )}
      />

      {/* Submit error */}
      {submitError && (
        <View
          accessibilityRole="alert"
          className="bg-status-danger/10 border border-status-danger rounded-xl p-3 mt-4"
        >
          <Text className="text-status-danger" style={medium}>
            {submitError}
          </Text>
        </View>
      )}

      {/* Create account button */}
      <TouchableOpacity
        accessibilityRole="button"
        accessibilityState={{
          disabled: isSubmitting,
          busy: isSubmitting,
        }}
        onPress={() => submit()}
        disabled={isSubmitting}
        className="bg-rahma-green rounded-full items-center justify-center mt-6"
        style={{
          minHeight: 56,
          opacity: isSubmitting ? 0.7 : 1,
        }}
      >
        {isSubmitting ? (
          <ActivityIndicator color="#fff" />
        ) : (
          <Text className="text-white text-lg" style={heavy}>
            Create account
          </Text>
        )}
      </TouchableOpacity>
    </View>
  );
}
