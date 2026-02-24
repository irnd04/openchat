<template>
  <div class="auth-page">
    <div class="auth-box">
      <h1><i>OpenChat</i></h1>
      <div class="tab-bar">
        <button class="tab" :class="{ active: tab === 'login' }" @click="tab = 'login'">로그인</button>
        <button class="tab" :class="{ active: tab === 'signup' }" @click="tab = 'signup'">회원가입</button>
      </div>

      <form v-if="tab === 'login'" class="auth-form active" @submit.prevent="handleLogin">
        <input v-model="nickname" type="text" placeholder="닉네임" required>
        <input v-model="password" type="password" placeholder="비밀번호" required>
        <button type="submit">로그인</button>
      </form>

      <form v-else class="auth-form active" @submit.prevent="handleSignup">
        <input v-model="nickname" type="text" placeholder="닉네임" required>
        <input v-model="password" type="password" placeholder="비밀번호" required>
        <button type="submit">회원가입</button>
      </form>

      <p class="error-msg">{{ error }}</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()

const tab = ref('login')
const nickname = ref('')
const password = ref('')
const error = ref('')

async function handleLogin() {
  error.value = ''
  try {
    await auth.login(nickname.value, password.value)
    router.push('/lobby')
  } catch (e) {
    error.value = e.response?.data?.error || '로그인에 실패했습니다.'
  }
}

async function handleSignup() {
  error.value = ''
  try {
    await auth.signup(nickname.value, password.value)
    tab.value = 'login'
    error.value = ''
    alert('회원가입 성공! 로그인해주세요.')
  } catch (e) {
    error.value = e.response?.data?.error || '회원가입에 실패했습니다.'
  }
}
</script>
