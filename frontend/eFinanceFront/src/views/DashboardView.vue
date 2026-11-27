<template>
  <h1>Hello, {{ auth.user?.firstName }}!</h1>
</template>

<script setup lang="ts">
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
</script>
