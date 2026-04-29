import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const username = computed(() => userInfo.value?.name || '')
  const role = computed(() => userInfo.value?.role || '')

  async function login(loginData) {
    try {
      const response = await loginApi(loginData)
      const data = response.data
      
      token.value = data.token
      userInfo.value = {
        id: data.id,
        username: data.username,
        name: data.name,
        role: data.role
      }
      
      localStorage.setItem('token', data.token)
      localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
      
      router.push('/dashboard')
      return true
    } catch (error) {
      throw error
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    router.push('/login')
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    username,
    role,
    login,
    logout
  }
})
