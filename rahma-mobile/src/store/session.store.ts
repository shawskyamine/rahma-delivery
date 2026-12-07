import { create } from 'zustand';
import * as SecureStore from 'expo-secure-store';
import type { User } from '../types/api.types';

const ACCESS_KEY = 'rahma_access_token';
const REFRESH_KEY = 'rahma_refresh_token';
const USER_KEY = 'rahma_user';

export type SessionStatus = 'loading' | 'anonymous' | 'authenticated';

interface SessionState {
  status: SessionStatus;
  user: User | null;
  accessToken: string | null;
  refreshToken: string | null;
  hydrate: () => Promise<void>;
  setSession: (user: User, accessToken: string, refreshToken: string) => Promise<void>;
  clear: () => Promise<void>;
}

export const useSession = create<SessionState>((set) => ({
  status: 'loading',
  user: null,
  accessToken: null,
  refreshToken: null,

  hydrate: async () => {
    try {
      const [access, refresh, userJson] = await Promise.all([
        SecureStore.getItemAsync(ACCESS_KEY),
        SecureStore.getItemAsync(REFRESH_KEY),
        SecureStore.getItemAsync(USER_KEY),
      ]);
      if (access && refresh && userJson) {
        const user = JSON.parse(userJson) as User;
        set({ status: 'authenticated', user, accessToken: access, refreshToken: refresh });
      } else {
        set({ status: 'anonymous' });
      }
    } catch {
      set({ status: 'anonymous' });
    }
  },

  setSession: async (user, accessToken, refreshToken) => {
    await Promise.all([
      SecureStore.setItemAsync(ACCESS_KEY, accessToken),
      SecureStore.setItemAsync(REFRESH_KEY, refreshToken),
      SecureStore.setItemAsync(USER_KEY, JSON.stringify(user)),
    ]);
    set({ status: 'authenticated', user, accessToken, refreshToken });
  },

  clear: async () => {
    await Promise.all([
      SecureStore.deleteItemAsync(ACCESS_KEY),
      SecureStore.deleteItemAsync(REFRESH_KEY),
      SecureStore.deleteItemAsync(USER_KEY),
    ]);
    set({ status: 'anonymous', user: null, accessToken: null, refreshToken: null });
  },
}));