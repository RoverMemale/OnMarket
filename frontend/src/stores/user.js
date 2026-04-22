import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authAPI } from '@/api'

export const useUserStore = defineStore('user', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('token'))

  const isLoggedIn = computed(() => !!user.value)

  const setUser = (userData) => {
    user.value = userData
  }

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const login = async (loginData) => {
    const response = await authAPI.login(loginData)
    if (response.success) {
      const authData = response.data
      setToken(authData.token)
      setUser({
        id: authData.userId,
        username: authData.username,
        email: authData.email,
        role: authData.role
      })
    }
    return response
  }

  const register = async (registerData) => {
    const response = await authAPI.register(registerData)
    if (response.success) {
      const authData = response.data
      setToken(authData.token)
      setUser({
        id: authData.userId,
        username: authData.username,
        email: authData.email,
        role: authData.role
      })
    }
    return response
  }

  const logout = () => {
    user.value = null
    token.value = null
    localStorage.removeItem('token')
  }

  const initAuth = () => {
    const savedToken = localStorage.getItem('token')
    if (savedToken) {
      token.value = savedToken
    }
  }

  return {
    user,
    token,
    isLoggedIn,
    setUser,
    setToken,
    login,
    register,
    logout,
    initAuth
  }
})
