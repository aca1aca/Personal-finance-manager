<template>
  <div class="auth-container">
    <div class="auth-card">
      <h2>Log in</h2>
      <form @submit.prevent="handleLogin">
        <div v-if="error" class="error-message">{{ error }}</div>
        <input type="email" v-model="email" placeholder="Email" required />
        <input type="password" v-model="password" placeholder="Password" required />
        <button type="submit" :disabled="loading">{{ loading ? 'Logging in…' : 'Log in' }}</button>
      </form>
      <p class="switch-view">
        Don't have an account?
        <router-link to="/register">Sign up</router-link>
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { api, errorMessage } from '@/api'
import { useAuthStore, type AuthUser } from '@/stores/auth'
import type { ApiResponse } from '@/types'

const email = ref('')
const password = ref('')
const error = ref<string | null>(null)
const loading = ref(false)

const router = useRouter()
const auth = useAuthStore()

const handleLogin = async (): Promise<void> => {
  error.value = null
  loading.value = true
  try {
    const response = await api.post<ApiResponse<AuthUser>>('/auth/login', {
      email: email.value,
      password: password.value,
    })
    auth.login(response.data.data)
    router.push(auth.user?.role === 'ADMIN' ? '/admin/dashboard' : '/dashboard')
  } catch (err) {
    error.value = errorMessage(err, 'Login failed. Please try again.')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-card {
  background-color: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 360px;
}
.auth-card h2 {
  margin-bottom: 1rem;
  font-size: 1.5rem;
  text-align: center;
}
.auth-card input {
  width: 100%;
  padding: 0.75rem;
  margin-bottom: 1rem;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 14px;
}
.auth-card button {
  width: 100%;
  padding: 0.75rem;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
  font-size: 14px;
  transition: background-color 0.2s ease;
}
.auth-card button:hover {
  background-color: #2c8f6b;
}
.switch-view {
  margin-top: 1rem;
  text-align: center;
  font-size: 14px;
}
.switch-view a {
  color: #42b983;
  cursor: pointer;
  text-decoration: none;
  font-weight: 500;
}
.switch-view a:hover {
  text-decoration: underline;
}
</style>
