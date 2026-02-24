import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '../services/api'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const refreshToken = ref(localStorage.getItem('refreshToken') || '')
  const nickname = ref(localStorage.getItem('nickname') || '')
  const userId = ref(localStorage.getItem('userId') || '')

  const isAuthenticated = computed(() => !!token.value)

  function save(data) {
    token.value = data.token
    refreshToken.value = data.refreshToken
    nickname.value = data.nickname
    userId.value = data.userId
    localStorage.setItem('token', data.token)
    localStorage.setItem('refreshToken', data.refreshToken)
    localStorage.setItem('nickname', data.nickname)
    localStorage.setItem('userId', data.userId)
  }

  function clear() {
    token.value = ''
    refreshToken.value = ''
    nickname.value = ''
    userId.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('nickname')
    localStorage.removeItem('userId')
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
  }

  return { token, refreshToken, nickname, userId, isAuthenticated, login, signup, refresh, logout, save, clear }
})
