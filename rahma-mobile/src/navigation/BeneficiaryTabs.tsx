import React from 'react';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { View, Text, TouchableOpacity, ScrollView } from 'react-native';
import type { BeneficiaryTabParamList } from './types';
import { useAuth } from '../hooks/useAuth';

const Tab = createBottomTabNavigator<BeneficiaryTabParamList>();

function HomeScreen() {
  const { user } = useAuth();
  return (
    <ScrollView className="flex-1 bg-rahma-offwhite p-6">
      <Text className="text-2xl font-bold text-rahma-green mb-2">
        Welcome, {user?.fullName ?? 'Beneficiary'}
      </Text>
      <Text className="text-rahma-navy">Your aid requests will appear here.</Text>
    </ScrollView>
  );
}

function RequestsScreen() {
  return (
    <View className="flex-1 bg-rahma-offwhite p-6">
      <Text className="text-xl font-bold text-rahma-green">My Requests</Text>
      <Text className="text-rahma-navy mt-2">No active requests yet.</Text>
    </View>
  );
}

function ProfileScreen() {
  const { user, logout } = useAuth();
  return (
    <View className="flex-1 bg-rahma-offwhite p-6">
      <Text className="text-xl font-bold text-rahma-green mb-2">Profile</Text>
      <Text className="text-rahma-navy">{user?.fullName}</Text>
      <Text className="text-rahma-navy">{user?.phoneNumber}</Text>
      <Text className="text-rahma-navy mb-6">Role: {user?.role}</Text>
      <TouchableOpacity onPress={logout} className="bg-status-danger px-6 py-3 rounded-xl items-center">
        <Text className="text-white font-semibold">Logout</Text>
      </TouchableOpacity>
    </View>
  );
}

export default function BeneficiaryTabs() {
  return (
    <Tab.Navigator
      screenOptions={{
        headerShown: false,
        tabBarActiveTintColor: '#173F35',
        tabBarInactiveTintColor: '#A8BDAF',
      }}
    >
      <Tab.Screen name="Home" component={HomeScreen} />
      <Tab.Screen name="Requests" component={RequestsScreen} />
      <Tab.Screen name="Profile" component={ProfileScreen} />
    </Tab.Navigator>
  );
}