import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import { useAuthStore } from '../stores/auth'

declare module 'vue-router' {
  interface RouteMeta {
    /** Role required to open the page; pages without it are public. */
    role?: 'USER' | 'ADMIN'
  }
}

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', name: 'home', component: HomeView },
    { path: '/login', name: 'login', component: () => import('../views/LoginView.vue') },
    { path: '/register', name: 'register', component: () => import('../views/RegisterView.vue') },
    { path: '/profile', name: 'profile', component: () => import('../views/ProfileView.vue') },

    // User pages
    { path: '/dashboard', name: 'dashboard', component: () => import('../views/DashboardView.vue'), meta: { role: 'USER' } },
    { path: '/wallets', name: 'wallets', component: () => import('../views/WalletsView.vue'), meta: { role: 'USER' } },
    { path: '/transactions', name: 'transactions', component: () => import('../views/TransactionsView.vue'), meta: { role: 'USER' } },
    { path: '/categories', name: 'categories', component: () => import('../views/CategoriesView.vue'), meta: { role: 'USER' } },
    { path: '/statistics', name: 'statistics', component: () => import('../views/StatisticsView.vue'), meta: { role: 'USER' } },
    { path: '/savings', name: 'savings', component: () => import('../views/SavingsView.vue'), meta: { role: 'USER' } },

    // Admin pages
    { path: '/admin/users', name: 'admin-users', component: () => import('../views/AdminUsersView.vue'), meta: { role: 'ADMIN' } },
    { path: '/admin/categories', name: 'admin-categories', component: () => import('../views/AdminCategoriesView.vue'), meta: { role: 'ADMIN' } },
    { path: '/admin/currencies', name: 'admin-currencies', component: () => import('../views/AdminCurrenciesView.vue'), meta: { role: 'ADMIN' } },
    { path: '/admin/dashboard', name: 'admin-dashboard', component: () => import('../views/AdminDashboardView.vue'), meta: { role: 'ADMIN' } },

    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
})

// Pages with a role require login with that role.
router.beforeEach((to) => {
  if (!to.meta.role) return true
  const auth = useAuthStore()
  if (!auth.isLoggedIn) return { name: 'login' }
  if (auth.user?.role !== to.meta.role) return { name: 'home' }
  return true
})

export default router
