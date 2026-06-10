<template>
  <div class="login-container">
    <div class="login-card">
      <h1 class="login-title">🏨 酒店管理系统</h1>
      <p class="login-subtitle">请登录您的账户</p>
      
      <form @submit.prevent="handleLogin">
        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
            <input 
              v-model="formState.username" 
              type="text"
              placeholder="请输入用户名"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">密码</label>
            <input 
              v-model="formState.password" 
              type="password"
              placeholder="请输入密码"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>
          
          <button 
            type="submit" 
            :disabled="loading"
            class="w-full py-3 bg-blue-600 hover:bg-blue-700 disabled:bg-blue-400 text-white rounded-lg font-medium transition-colors"
          >
            <span v-if="loading">登录中...</span>
            <span v-else>登录</span>
          </button>
        </div>
      </form>
      
      <div v-if="errorMessage" class="mt-4 p-3 bg-red-50 border border-red-200 rounded-lg text-red-600 text-sm text-center">
        {{ errorMessage }}
      </div>
      
      <div class="mt-6 text-center text-sm text-gray-500">
        <p>测试账号（密码均为 123456）：</p>
        <p>admin (管理员)</p>
        <p>manager (店长)</p>
        <p>reception (前台)</p>
        <p>cleaner1 (保洁)</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'

const authStore = useAuthStore()
const loading = ref(false)
const errorMessage = ref('')

const formState = reactive({
  username: '',
  password: ''
})

const handleLogin = async () => {
  if (!formState.username) {
    errorMessage.value = '请输入用户名'
    return
  }
  if (!formState.password || formState.password.length < 6) {
    errorMessage.value = '密码至少6位'
    return
  }
  try {
    errorMessage.value = ''
    loading.value = true
    await authStore.login({
      username: formState.username,
      password: formState.password
    })
    navigateTo('/')
  } catch (error: any) {
    errorMessage.value = error.message || '登录失败，请重试'
  } finally {
    loading.value = false
  }
}
</script>
