import React from 'react';
import { View, Text, ActivityIndicator } from 'react-native';
import { useSession } from '../store/session.store';
import AuthStack from './AuthStack';
import BeneficiaryTabs from './BeneficiaryTabs';
import VolunteerTabs from './VolunteerTabs';
import DonorTabs from './DonorTabs';
import AdminTabs from './AdminTabs';

function Splash() {
  return (
    <View className="flex-1 bg-rahma-green items-center justify-center">
      <ActivityIndicator size="large" color="#A8BDAF" />
      <Text className="text-rahma-sage mt-4 text-lg">Rahma Delivery</Text>
    </View>
  );
}

export default function RootNavigator() {
  const { status, user } = useSession();

  if (status === 'loading') return <Splash />;
  if (status === 'anonymous' || !user) return <AuthStack />;

  switch (user.role) {
    case 'BENEFICIARY':       return <BeneficiaryTabs />;
    case 'VOLUNTEER':         return <VolunteerTabs />;
    case 'DONOR':             return <DonorTabs />;
    case 'ASSOCIATION_ADMIN':
    case 'PLATFORM_ADMIN':    return <AdminTabs />;
    default:                  return <AuthStack />;
  }
}