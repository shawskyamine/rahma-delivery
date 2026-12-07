import React from 'react';
import { Image, ImageStyle, StyleProp } from 'react-native';

interface Props {
  size?: number;
  style?: StyleProp<ImageStyle>;
}

export default function Logo({ size = 96, style }: Props) {
  return (
    <Image
      source={require('../../assets/rahma-delivery-logo.png')}
      style={[{ width: size, height: size, resizeMode: 'contain' }, style]}
      accessibilityLabel="Rahma Delivery logo"
    />
  );
}