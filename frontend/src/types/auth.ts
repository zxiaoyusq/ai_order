export type UserRole = 'CLIENT' | 'DEVELOPER' | 'ADMIN'

export interface AuthUser {
  id: number
  username: string
  nickname?: string
  avatarUrl?: string
  role: UserRole
  email?: string
  phone?: string
  status?: string
}

export interface LoginResponse {
  token: string
  userId: number
  username: string
  role: UserRole
  nickname?: string
}
