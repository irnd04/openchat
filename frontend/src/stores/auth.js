import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '../services/api'
import router from '../router'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const refreshToken = ref(localStorage.getItem('refreshToken') || '')
  const nickname = ref(localStorage.getItem('nickname') || '')

  const isAuthenticated = computed(() => !!token.value)

  function save(data) {
    token.value = data.token
    refreshToken.value = data.refreshToken
    nickname.value = data.nickname
    localStorage.setItem('token', data.token)
    localStorage.setItem('refreshToken', data.refreshToken)
    localStorage.setItem('nickname', data.nickname)
  }

  function clear() {
    token.value = ''
    refreshToken.value = ''
    nickname.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('nickname')
  }

  async function login(nick, password) {
    const { data } = await api.post('/auth/login', { nickname: nick, password })
    save(data)
  }

  async function signup(nick, password) {
    await api.post('/auth/signup', { nickname: nick, password })
  }

  async function refresh() {
    try {
      const { data } = await api.post('/auth/refresh', { refreshToken: refreshToken.value })
      save(data)
      return true
    } catch {
      return false
    }
  }

  function logout() {
    clear()
    router.push('/login')
  }

  return { token, refreshToken, nickname, isAuthenticated, login, signup, refresh, logout, save, clear }
})
