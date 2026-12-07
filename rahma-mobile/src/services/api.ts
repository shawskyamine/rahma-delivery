import axios, { AxiosError, InternalAxiosRequestConfig } from 'axios';
import { useSession } from '../store/session.store';
import type { AuthResponse, ApiError } from '../types/api.types';

const BASE_URL = process.env.EXPO_PUBLIC_API_URL ?? 'http://192.168.1.7:8080';

export const api = axios.create({
  baseURL: BASE_URL,
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = useSession.getState().accessToken;
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

let refreshingPromise: Promise<string | null> | null = null;

async function refreshAccessToken(): Promise<string | null> {
  const { refreshToken, setSession, clear } = useSession.getState();
  if (!refreshToken) {
    await clear();
    return null;
  }
  try {
    const res = await axios.post<AuthResponse>(
      `${BASE_URL}/api/v1/auth/refresh`,
      { refreshToken },
      { headers: { 'Content-Type': 'application/json' } }
    );
    await setSession(res.data.user, res.data.accessToken, res.data.refreshToken);
    return res.data.accessToken;
  } catch {
    await clear();
    return null;
  }
}

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError<ApiError>) => {
    const original = error.config as InternalAxiosRequestConfig & { _retry?: boolean };
    if (error.response?.status === 401 && !original._retry) {
      original._retry = true;
      if (!refreshingPromise) {
        refreshingPromise = refreshAccessToken().finally(() => {
          refreshingPromise = null;
        });
      }
      const newToken = await refreshingPromise;
      if (newToken) {
        original.headers.Authorization = `Bearer ${newToken}`;
        return api(original);
      }
    }
    return Promise.reject(error);
  }
);

export function extractErrorMessage(e: unknown): string {
  const err = e as AxiosError<ApiError>;
  if (err.response?.data?.message) return err.response.data.message;
  if (err.response?.data?.code) return err.response.data.code;
  if (err.message) return err.message;
  return 'Unexpected error';
}