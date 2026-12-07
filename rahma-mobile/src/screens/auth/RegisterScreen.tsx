
import React from 'react';
import { Text, View } from 'react-native';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import type { AuthStackParamList } from '../../navigation/types';
import RegisterForm from '../../features/auth/RegisterForm';
import AuthLayout from '../../components/AuthLayout';

type Props = NativeStackScreenProps<AuthStackParamList, 'Register'>;

export default function RegisterScreen({ navigation }: Props) {
  return (
    <AuthLayout
      title="Join Rahma"
      subtitle="Create your account and become part of a community helping deliver aid to those who need it."
      note="By creating an account, you agree to our Terms of Service and Privacy Policy. Your details are only shared with the verified association handling your request."
      onBack={() => navigation.goBack()}
      footerPrompt="Already have an account?"
      footerAction="Log in"
      onFooterPress={() => navigation.navigate('Login')}
    >
      <View>
        {/* Registration introduction */}
        <View className="mb-5">
          <Text
            className="text-rahma-green text-base"
            style={{ fontFamily: 'PlusJakartaSans_700Bold' }}
          >
            Let's get started
          </Text>

          <Text
            className="text-rahma-navy text-sm mt-1"
            style={{ fontFamily: 'PlusJakartaSans_500Medium' }}
          >
            Enter your details and choose how you'd like to participate in
            Rahma.
          </Text>
        </View>

        <RegisterForm />
      </View>
    </AuthLayout>
  );
}
