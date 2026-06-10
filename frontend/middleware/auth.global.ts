import type { UserRole } from '~/types'

const rolePermissions: Record<string, UserRole[]> = {
  '/users': ['ADMIN'],
  '/room-types': ['ADMIN', 'MANAGER', 'RECEPTION'],
  '/rooms': ['ADMIN', 'MANAGER', 'RECEPTION', 'CLEANER'],
  '/bookings': ['ADMIN', 'MANAGER', 'RECEPTION'],
  '/checkins': ['ADMIN', 'MANAGER', 'RECEPTION'],
  '/checkouts': ['ADMIN', 'MANAGER', 'RECEPTION'],
  '/cleaning-tasks': ['ADMIN', 'MANAGER', 'RECEPTION', 'CLEANER']
}

export default defineNuxtRouteMiddleware((to) => {
  const authStore = useAuthStore()

  if (typeof window !== 'undefined') {
    authStore.loadFromStorage()
  }

  if (to.path === '/login') {
    if (authStore.isLoggedIn) {
      return navigateTo('/')
    }
    return
  }

  if (!authStore.isLoggedIn) {
    return navigateTo('/login')
  }

  for (const [path, roles] of Object.entries(rolePermissions)) {
    if (to.path.startsWith(path)) {
      if (!authStore.hasPermission(roles)) {
        return navigateTo('/')
      }
      break
    }
  }
})
