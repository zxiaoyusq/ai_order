import { defineStore } from 'pinia'
import type { AuthUser, LoginResponse, UserRole } from '@/types/auth'

const STORAGE_KEY = 'aip:auth'

interface StoredAuth {
  token: string
  user: AuthUser
}

function loadFromStorage(): StoredAuth | null {
  try {
    const s = localStorage.getItem(STORAGE_KEY)
    if (!s) return null
    return JSON.parse(s) as StoredAuth
  } catch {
    return null
  }
}

export const useAuthStore = defineStore('auth', {
  state: () => {
    const stored = loadFromStorage()
    return {
      token: stored?.token || '',
      user: stored?.user || null as AuthUser | null
    }
  },
  getters: {
    isLoggedIn(): boolean { return !!this.token && !!this.user },
    role(): UserRole | '' { return this.user?.role || '' }
  },
  actions: {
    setLogin(resp: LoginResponse) {
      this.token = resp.token
      this.user = {
        id: resp.userId,
        username: resp.username,
        role: resp.role,
        nickname: resp.nickname
      }
      this.persist()
    },
    setUser(u: AuthUser) {
      this.user = u
      this.persist()
    },
    clear() {
      this.token = ''
      this.user = null
      localStorage.removeItem(STORAGE_KEY)
    },
    persist() {
      if (this.token && this.user) {
        localStorage.setItem(STORAGE_KEY, JSON.stringify({ token: this.token, user: this.user }))
      }
    }
  }
})
