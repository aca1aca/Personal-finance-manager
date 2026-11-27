<script setup lang="ts">
defineProps<{ message?: string }>()
</script>

<template>
  <div class="spinner-overlay">
    <div class="spinner-container">
      <div class="loader"></div>
      <p class="loading-message">{{ message ?? 'Loading…' }}</p>
    </div>
  </div>
</template>

<style scoped>
.spinner-overlay {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  padding: 2rem 0;
}

.spinner-container {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.loader {
  border: 4px solid #f3f3f3; /* Light grey */
  border-top: 4px solid #4f46e5; /* Primary color */
  border-radius: 50%;
  width: 40px;
  height: 40px;
  animation: spin 1s linear infinite;
  margin-bottom: 10px;
}

.loading-message {
  font-size: 1rem;
  color: #4f46e5;
  font-weight: 500;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>
