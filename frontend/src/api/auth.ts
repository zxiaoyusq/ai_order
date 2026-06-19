import request from '@/utils/request'
import type { AuthUser, LoginResponse, UserRole } from '@/types/auth'

export interface RegisterRequest {
  username: string
  password: string
  role: 'CLIENT' | 'DEVELOPER'
  nickname?: string
  email?: string
  phone?: string
}

export interface LoginRequest {
  username: string
  password: string
}

export const authApi = {
  register: (req: RegisterRequest) => request.post<any, LoginResponse>('/api/auth/register', req),
  login: (req: LoginRequest) => request.post<any, LoginResponse>('/api/auth/login', req),
  logout: () => request.post<any, void>('/api/auth/logout'),
  me: () => request.get<any, AuthUser>('/api/auth/me')
}
