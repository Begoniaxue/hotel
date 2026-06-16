<template>
  <div class="flex h-screen bg-gray-100">
    <aside class="w-64 bg-white shadow-lg flex-shrink-0 flex flex-col">
      <div class="p-6 border-b">
        <h1 class="text-xl font-bold text-primary-600">🏨 酒店管理系统</h1>
      </div>
      <nav class="flex-1 py-4 overflow-y-auto">
        <ul class="space-y-1">
          <li v-for="item in menuItems" :key="item.path">
            <NuxtLink
              :to="item.path"
              class="sidebar-menu-item flex items-center px-6 py-3 text-gray-700"
              :class="{ 'active': $route.path === item.path }"
            >
              <span class="mr-3 text-lg">{{ item.icon }}</span>
              <span>{{ item.label }}</span>
            </NuxtLink>
          </li>
        </ul>
      </nav>
    </aside>

    <div class="flex-1 flex flex-col overflow-hidden">
      <header class="bg-white shadow-sm h-16 flex items-center justify-between px-6 flex-shrink-0">
        <div class="flex items-center">
          <h2 class="text-lg font-semibold text-gray-800">{{ currentPageTitle }}</h2>
        </div>
        <div class="flex items-center space-x-4">
          <div class="flex items-center space-x-2">
            <UAvatar :text="authStore.userName" size="sm" />
            <div>
              <p class="text-sm font-medium text-gray-700">{{ authStore.userName }}</p>
              <p class="text-xs text-gray-500">{{ roleLabel }}</p>
            </div>
          </div>
          <UButton
            variant="ghost"
            size="sm"
            @click="handleLogout"
          >
            退出登录
          </UButton>
        </div>
      </header>

      <main class="flex-1 overflow-auto">
        <slot />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { UserRole } from '~/types'

const authStore = useAuthStore()
const route = useRoute()

const allMenuItems = [
  { path: '/', label: '首页', icon: '📊', roles: ['ADMIN', 'MANAGER', 'RECEPTION', 'CLEANER'] as UserRole[] },
  { path: '/room-calendar', label: '房态日历', icon: '📆', roles: ['ADMIN', 'MANAGER', 'RECEPTION'] as UserRole[] },
  { path: '/room-types', label: '房型管理', icon: '🛏️', roles: ['ADMIN', 'MANAGER', 'RECEPTION'] as UserRole[] },
  { path: '/rooms', label: '房间管理', icon: '🚪', roles: ['ADMIN', 'MANAGER', 'RECEPTION', 'CLEANER'] as UserRole[] },
  { path: '/bookings', label: '预订管理', icon: '📅', roles: ['ADMIN', 'MANAGER', 'RECEPTION'] as UserRole[] },
  { path: '/orders', label: '订单管理', icon: '📋', roles: ['ADMIN', 'MANAGER', 'RECEPTION'] as UserRole[] },
  { path: '/checkins', label: '入住登记', icon: '✅', roles: ['ADMIN', 'MANAGER', 'RECEPTION'] as UserRole[] },
  { path: '/checkouts', label: '退房结算', icon: '💰', roles: ['ADMIN', 'MANAGER', 'RECEPTION'] as UserRole[] },
  { path: '/cleaning-tasks', label: '保洁任务', icon: '🧹', roles: ['ADMIN', 'MANAGER', 'RECEPTION', 'CLEANER'] as UserRole[] },
  { path: '/users', label: '用户管理', icon: '👥', roles: ['ADMIN'] as UserRole[] }
]

const menuItems = computed(() => {
  const role = authStore.userRole
  if (!role) return []
  return allMenuItems.filter(item => item.roles.includes(role))
})

const roleLabel = computed(() => {
  const labels: Record<UserRole, string> = {
    ADMIN: '管理员',
    MANAGER: '店长',
    RECEPTION: '前台',
    CLEANER: '保洁员'
  }
  return labels[authStore.userRole as UserRole] || ''
})

const currentPageTitle = computed(() => {
  const item = allMenuItems.find(m => m.path === route.path)
  return item?.label || '酒店管理系统'
})

const handleLogout = () => {
  authStore.logout()
  navigateTo('/login')
}
</script>
