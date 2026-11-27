<template>
  <div class="home-wrapper">
    <div class="home-content">
      <h1>Welcome to eFinance, your personal finance tracker</h1>
      <p>
        eFinance helps you stay on top of your money. Track your transactions, organise them
        into wallets and follow your savings goals, all in one place.
      </p>
      <p class="user-count">
        <strong>{{ userCount }}</strong> people already use eFinance.
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { api } from '@/api'

const userCount = ref<string | number>('...')

onMounted(async () => {
  try {
    const response = await api.get('/public/user-count')
    userCount.value = response.data.data
  } catch (error) {
    console.error('Failed to fetch user count:', error)
    userCount.value = 'Many'
  }
})
</script>

<style scoped>
.home-wrapper {
  min-height: calc(100vh - 80px);
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #e0f7fa, #fce4ec);
  padding: 2rem;
}

.home-content {
  
  background: white;
  padding: 2rem;
  border-radius: 12px;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
  text-align: center;
}

.home-content h1 {
  font-size: 2rem;
  margin-bottom: 1rem;
  color: #2c3e50;
}

.home-content p {
  font-size: 1rem;
  line-height: 1.6;
  margin-bottom: 1rem;
  color: #555;
}

.user-count {
  font-weight: 500;
  color: #42b983;
}
</style>
