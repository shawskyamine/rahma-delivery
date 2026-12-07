import { api } from './api';
import type { AuthResponse, LoginRequest, RegisterRequest } from '../types/api.types';

export const authApi = {
  register: async (payload: RegisterRequest): Promise<AuthResponse> => {
    const { data } = await api.post<AuthResponse>('/api/v1/auth/register', payload);
    return data;
  },
  login: async (payload: LoginRequest): Promise<AuthResponse> => {
    const { data } = await api.post<AuthResponse>('/api/v1/auth/login', payload);
    return data;
  },
  refresh: async (refreshToken: string): Promise<AuthResponse> => {
    const { data } = await api.post<AuthResponse>('/api/v1/auth/refresh', { refreshToken });
    return data;
  },
  logout: async (refreshToken: string): Promise<void> => {
    await api.post('/api/v1/auth/logout', { refreshToken });
  },
};