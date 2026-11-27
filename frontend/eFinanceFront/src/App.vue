<template>
  <div class="page-container">
    <nav class="main-nav">
      <template v-if="auth.isLoggedIn">
        <div class="nav-center">
          <template v-if="auth.user?.role === 'USER'">
            <router-link to="/dashboard">Home</router-link>
            <router-link to="/transactions">Transactions</router-link>
            <router-link to="/wallets">Wallets</router-link>
            <router-link to="/categories">Categories</router-link>
            <router-link to="/statistics">Statistics</router-link>
            <router-link to="/savings">Savings</router-link>
          </template>
          <template v-else-if="auth.user?.role === 'ADMIN'">
            <router-link to="/admin/users">Users</router-link>
            <router-link to="/admin/categories">Categories</router-link>
            <router-link to="/admin/currencies">Currencies</router-link>
            <router-link to="/admin/dashboard">Dashboard</router-link>
          </template>
        </div>

        <div class="user-menu">
          <span class="user-trigger" @click="isOpen = !isOpen">{{ auth.user?.firstName }}</span>
          <div v-if="isOpen" class="dropdown" @click="isOpen = false">
            <router-link to="/profile">My profile</router-link>
            <button @click="handleLogout">Log out</button>
          </div>
        </div>
      </template>

      <div v-else class="nav-right">
        <router-link to="/login">Log in</router-link>
      </div>
    </nav>

    <main class="auth-background">
      <RouterView />
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { RouterLink, RouterView, useRouter } from 'vue-router'
import { useAuthStore } from './stores/auth'

const auth = useAuthStore()
const router = useRouter()
const isOpen = ref(false)

const handleLogout = () => {
  auth.logout()
  router.push('/')
}
</script>

<style scoped>

.user-menu {
  position: relative;
  display: inline-block;
  
}

.user-trigger {
  cursor: pointer;
  font-weight: 500;
  color: #42b983;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  transition: background-color 0.2s ease;
}

.user-trigger:hover {
  background-color: rgba(66, 185, 131, 0.1);
}

.dropdown {
  position: absolute;
  right: 0;
  top: 100%;
  background: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-radius: 6px;
  padding: 0.5rem 0;
  min-width: 140px;
  z-index: 100;
  display: flex;
  flex-direction: column;
}

.dropdown a,
.dropdown button {
  padding: 0.5rem 1rem;
  text-align: left;
  background: none;
  border: none;
  font-size: 14px;
  color: #333;
  cursor: pointer;
}

.dropdown a:hover,
.dropdown button:hover {
  background-color: #f0f0f0;
}

.login-link {
  color: #42b983;
  font-weight: 500;
  text-decoration: none;
  padding: 0.5rem 1rem;
}
.login-link:hover {
  text-decoration: underline;
}




header {
  line-height: 1.5;
  max-height: 100vh;
}

.logo {
  display: block;
  margin: 0 auto 2rem;
}

nav {
  width: 100%;
  text-align: center;
  margin-top: 2rem;
  background: white;
  padding: 1rem 2rem;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  font-size: 14px;
  display: flex;
  justify-content: center;
  gap: 1.5rem;
}

nav a {
  color: #42b983;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.2s ease;
}

nav a:hover {
  color: #2c8f6b;
}


nav a.router-link-exact-active {
  color: var(--color-text);
}

nav a.router-link-exact-active:hover {
  background-color: transparent;
}



nav a:first-of-type {
  border: 0;
}

@media (min-width: 1024px) {
  header {
    display: flex;
    place-items: center;
    padding-right: calc(var(--section-gap) / 2);
  }

  .logo {
    margin: 0 2rem 0 0;
  }

  header .wrapper {
    display: flex;
    place-items: flex-start;
    flex-wrap: wrap;
  }

  nav {
    text-align: left;
    margin-left: -1rem;
    font-size: 1rem;

    padding: 1rem 0;
    margin-top: 1rem;
  }
}
</style>
