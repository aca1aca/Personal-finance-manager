import { defineStore } from 'pinia'

/** The logged-in user, as returned by POST /api/auth/login. */
export interface AuthUser {
  id: number
  email: string
  firstName: string
  token: string
  role: 'USER' | 'ADMIN'
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    isLoggedIn: false as boolean,
    user: null as AuthUser | null,
  }),
  getters: {
    isAdmin: (state) => state.user?.role === 'ADMIN',
  },
  actions: {
    login(user: AuthUser) {
      this.isLoggedIn = true
      this.user = user
    },
    logout() {
      this.isLoggedIn = false
      this.user = null
    },
  },
  // New storage key, so a session saved by the old (Serbian) version is not reused
  persist: { key: 'efinance-auth' },
})
