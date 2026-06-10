import type { ApiResponse } from '~/types'

export const useApi = () => {
  const config = useRuntimeConfig()
  const authStore = useAuthStore()

  const request = async <T>(
    url: string,
    options: RequestInit = {}
  ): Promise<ApiResponse<T>> => {
    const headers: Record<string, string> = {
      'Content-Type': 'application/json'
    }

    if (authStore.token) {
      headers['Authorization'] = `Bearer ${authStore.token}`
    }

    try {
      const response = await fetch(`${config.public.apiBase}${url}`, {
        ...options,
        headers: {
          ...headers,
          ...(options.headers as Record<string, string>)
        }
      })

      const data: ApiResponse<T> = await response.json()

      if (data.code !== 200) {
        if (data.code === 401) {
          authStore.logout()
          navigateTo('/login')
        }
        throw new Error(data.message || '请求失败')
      }

      return data
    } catch (error: any) {
      if (error.message === 'Failed to fetch') {
        throw new Error('网络连接失败，请检查后端服务是否启动')
      }
      throw error
    }
  }

  const get = <T>(url: string, params?: Record<string, any>) => {
    const query = params ? '?' + new URLSearchParams(params).toString() : ''
    return request<T>(`${url}${query}`, { method: 'GET' })
  }

  const post = <T>(url: string, data?: any) => {
    return request<T>(url, {
      method: 'POST',
      body: data ? JSON.stringify(data) : undefined
    })
  }

  const put = <T>(url: string, data?: any) => {
    return request<T>(url, {
      method: 'PUT',
      body: data ? JSON.stringify(data) : undefined
    })
  }

  const del = <T>(url: string) => {
    return request<T>(url, { method: 'DELETE' })
  }

  const upload = async <T>(url: string, file: File): Promise<ApiResponse<T>> => {
    const formData = new FormData()
    formData.append('file', file)

    const headers: Record<string, string> = {}
    if (authStore.token) {
      headers['Authorization'] = `Bearer ${authStore.token}`
    }

    try {
      const response = await fetch(`${config.public.apiBase}${url}`, {
        method: 'POST',
        headers,
        body: formData
      })

      const data: ApiResponse<T> = await response.json()

      if (data.code !== 200) {
        if (data.code === 401) {
          authStore.logout()
          navigateTo('/login')
        }
        throw new Error(data.message || '上传失败')
      }

      return data
    } catch (error: any) {
      if (error.message === 'Failed to fetch') {
        throw new Error('网络连接失败，请检查后端服务是否启动')
      }
      throw error
    }
  }

  return {
    get,
    post,
    put,
    del,
    upload
  }
}
