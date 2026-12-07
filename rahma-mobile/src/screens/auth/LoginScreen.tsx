import React from 'react';
import type { NativeStackScreenProps } from '@react-navigation/native-stack';
import type { AuthStackParamList } from '../../navigation/types';
import LoginForm from '../../features/auth/LoginForm';
import AuthLayout from '../../components/AuthLayout';

type Props = NativeStackScreenProps<AuthStackParamList, 'Login'>;

export default function LoginScreen({ navigation }: Props) {
  return (
    <AuthLayout
      title="Welcome back"
      subtitle="Enter your phone number to log in."
      onBack={() => navigation.goBack()}
      footerPrompt="New to Rahma?"
      footerAction="Create an account"
      onFooterPress={() => navigation.navigate('Register')}
    >
      <LoginForm />
    </AuthLayout>
  );
}