export type Role = 'BENEFICIARY' | 'VOLUNTEER' | 'DONOR' | 'ASSOCIATION_ADMIN' | 'PLATFORM_ADMIN';
export type UserStatus = 'PENDING_VERIFICATION' | 'ACTIVE' | 'SUSPENDED';
export type Language = 'FR' | 'AR' | 'EN';

export interface User {
  id: string;
  email?: string | null;
  phoneNumber: string;
  fullName: string;
  role: Role;
  status: UserStatus;
  preferredLanguage: Language;
  organizationId?: string | null;
  phoneVerified: boolean;
  lastLoginAt?: string | null;
  createdAt?: string | null;
  volunteerProfile?: unknown | null;
  donorProfile?: unknown | null;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  expiresInSeconds: number;
  user: User;
}

export interface LoginRequest {
  phoneNumber?: string;
  email?: string;
  password: string;
  deviceInfo?: string;
}

export interface RegisterRequest {
  email?: string;
  phoneNumber: string;
  password: string;
  fullName: string;
  role: Role;
  preferredLanguage?: Language;
}

export interface RefreshRequest {
  refreshToken: string;
}

export interface ApiError {
  timestamp: string;
  status: number;
  code: string;
  message: string;
  path: string;
  details?: string[];
}