import { useCallback } from 'react';
import { useSession } from '../store/session.store';
import { authApi } from '../services/auth-api';
import { extractErrorMessage } from '../services/api';
import type { LoginRequest, RegisterRequest } from '../types/api.types';

export function useAuth() {
  const { status, user, accessToken, setSession, clear } = useSession();

  const login = useCallback(async (payload: LoginRequest) => {
    try {
      const auth = await authApi.login(payload);
      await setSession(auth.user, auth.accessToken, auth.refreshToken);
      return { ok: true as const };
    } catch (e) {
      return { ok: false as const, error: extractErrorMessage(e) };
    }
  }, [setSession]);

  const register = useCallback(async (payload: RegisterRequest) => {
    try {
      const auth = await authApi.register(payload);
      await setSession(auth.user, auth.accessToken, auth.refreshToken);
      return { ok: true as const };
    } catch (e) {
      return { ok: false as const, error: extractErrorMessage(e) };
    }
  }, [setSession]);

  const logout = useCallback(async () => {
    const { refreshToken } = useSession.getState();
    try {
      if (refreshToken) await authApi.logout(refreshToken);
    } catch { /* silent */ }
    await clear();
  }, [clear]);

  return { status, user, accessToken, login, register, logout };
}