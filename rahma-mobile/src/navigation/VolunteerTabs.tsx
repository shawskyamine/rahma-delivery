import React from 'react';
import { createBottomTabNavigator } from '@react-navigation/bottom-tabs';
import { View, Text, TouchableOpacity } from 'react-native';
import type { VolunteerTabParamList } from './types';
import { useAuth } from '../hooks/useAuth';

const Tab = createBottomTabNavigator<VolunteerTabParamList>();

function Placeholder({ title }: { title: string }) {
  return (
    <View className="flex-1 bg-rahma-offwhite p-6">
      <Text className="text-xl font-bold text-rahma-green">{title}</Text>
    </View>
  );
}

function ProfileScreen() {
  const { user, logout } = useAuth();
  return (
    <View className="flex-1 bg-rahma-offwhite p-6">
      <Text className="text-xl font-bold text-rahma-green mb-2">Profile</Text>
      <Text className="text-rahma-navy">{user?.fullName}</Text>
      <Text className="text-rahma-navy mb-6">Role: {user?.role}</Text>
      <TouchableOpacity onPress={logout} className="bg-status-danger px-6 py-3 rounded-xl items-center">
        <Text className="text-white font-semibold">Logout</Text>
      </TouchableOpacity>
    </View>
  );
}

export default function VolunteerTabs() {
  return (
    <Tab.Navigator screenOptions={{ headerShown: false, tabBarActiveTintColor: '#173F35', tabBarInactiveTintColor: '#A8BDAF' }}>
      <Tab.Screen name="Missions" children={() => <Placeholder title="Missions" />} />
      <Tab.Screen name="Map" children={() => <Placeholder title="Map" />} />
      <Tab.Screen name="Profile" component={ProfileScreen} />
    </Tab.Navigator>
  );
}