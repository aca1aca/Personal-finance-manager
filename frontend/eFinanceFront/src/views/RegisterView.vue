<template>
  <div class="auth-card">
    <h2>Sign up</h2>

    <form @submit.prevent="handleRegister">
      <div v-if="error" class="error-message">{{ error }}</div>

      <input type="text" v-model="firstName" placeholder="First name" required />
      <input type="text" v-model="lastName" placeholder="Last name" required />

      <div class="dob-fields">
        <input type="number" v-model="day" placeholder="Day" min="1" max="31" required />
        <input type="number" v-model="month" placeholder="Month" min="1" max="12" required />
        <input type="number" v-model="year" placeholder="Year" min="1900" :max="new Date().getFullYear()" required />
      </div>

      <input type="email" v-model="email" :class="{ 'input-error': error }" placeholder="Email" required />
      <input type="password" v-model="password" placeholder="Password" required />

      <button type="submit" :disabled="!isFormValid">Create account</button>
    </form>

    <button @click="router.push('/login')">Back to log in</button>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { api, errorMessage } from '@/api'

const router = useRouter()

const firstName = ref('')
const lastName = ref('')
const day = ref<number | null>(null)
const month = ref<number | null>(null)
const year = ref<number | null>(null)
const email = ref('')
const password = ref('')
const error = ref<string | null>(null)

const isFormValid = computed(() =>
  firstName.value.trim() && lastName.value.trim() && day.value && month.value && year.value &&
  email.value.includes('@') && password.value.trim()
)

const handleRegister = async (): Promise<void> => {
  error.value = null
  try {
    await api.post('/auth/register', {
      firstName: firstName.value,
      lastName: lastName.value,
      dateOfBirth: `${year.value}-${String(month.value).padStart(2, '0')}-${String(day.value).padStart(2, '0')}`,
      email: email.value,
      password: password.value,
    })
    router.push('/login')
  } catch (err) {
    error.value = errorMessage(err, 'Registration failed. Please try again.')
  }
}
</script>

<style scoped>
.auth-card {
  background: white;
  padding: 2rem;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  width: 300px;
   justify-content: center;
    align-items: center;
}
.auth-card h2 {
  margin-bottom: 1rem;
}
.auth-card input {
  width: 100%;
  padding: 0.75rem;
  margin-bottom: 1rem;
  border: 1px solid #ccc;
  border-radius: 4px;
}
.auth-card input.input-error {
  border-color: red;
}
.auth-card button {
  width: 100%;
  padding: 0.75rem;
  background: #42b983;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}
.auth-card button:disabled {
  background: #ccc;
  cursor: not-allowed;
}
.dob-fields {
  display: flex;
  gap: 0.5rem;
  margin-bottom: 1rem;
}
.dob-fields input {
  flex: 1;
}
.error-message {
  color: red;
  margin-bottom: 0.5rem;
  font-size: 0.9rem;
}
</style>
