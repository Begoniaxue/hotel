import { defineStore } from 'pinia'
import type { User, LoginRequest, LoginResponse, UserRole } from '~/types'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: '' as string,
    user: null as User | null
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    userRole: (state): UserRole | null => state.user?.role || null,
    userName: (state) => state.user?.name || '',
    hasPermission: (state) => (allowedRoles: UserRole[]) => {
      if (!state.user) return false
      return allowedRoles.includes(state.user.role)
    }
  },

  actions: {
    async login(credentials: LoginRequest) {
      const api = useApi()
      const response = await api.post<LoginResponse>('/auth/login', credentials)
      this.token = response.data.token
      this.user = response.data.user
      this.saveToStorage()
      return response.data
    },

    logout() {
      this.token = ''
      this.user = null
      this.clearStorage()
    },

    saveToStorage() {
      if (typeof window !== 'undefined') {
        localStorage.setItem('hotel_token', this.token)
        localStorage.setItem('hotel_user', JSON.stringify(this.user))
      }
    },

    loadFromStorage() {
      if (typeof window !== 'undefined') {
        const token = localStorage.getItem('hotel_token')
        const userStr = localStorage.getItem('hotel_user')
        if (token) {
          this.token = token
        }
        if (userStr) {
          try {
            this.user = JSON.parse(userStr)
          } catch (e) {
            console.error('Failed to parse user from storage', e)
          }
        }
      }
    },

    clearStorage() {
      if (typeof window !== 'undefined') {
        localStorage.removeItem('hotel_token')
        localStorage.removeItem('hotel_user')
      }
    }
  }
})
