export default defineNuxtConfig({
  compatibilityDate: '2024-11-01',
  ssr: false,
  modules: ['@nuxt/ui', '@pinia/nuxt'],
  runtimeConfig: {
    public: {
      apiBase: 'http://localhost:8088/api'
    }
  },
  devtools: {
    enabled: true
  },
  css: ['~/assets/css/main.css'],
  vite: {
    vue: {
      script: {
        defineModel: true
      }
    }
  }
})
