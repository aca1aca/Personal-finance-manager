<template>
  <div class="admin-dashboard">
    <h1 class="admin-heading">Monitoring & Dashboard</h1>

    <section class="dashboard-section">
      <h2 class="section-title">Overview</h2>
      <LoadingSpinner v-if="loadingDashboard" message="Loading dashboard data…" />
      <div v-else class="dashboard-grid">
        <div class="card total-balance-card">
          <h3>Total balance of all wallets</h3>
          <p class="balance-value">{{ formatEur(totalBalance) }}</p>
          <span class="info-text">Sum of every user's wallets, converted to EUR.</span>
        </div>
        <div class="card stat-card">
          <h3>Registered users</h3>
          <p class="stat-value">{{ userCount ?? '–' }}</p>
          <span class="info-text">Administrators not included.</span>
        </div>
        <div class="card stat-card">
          <h3>Active users</h3>
          <p class="stat-value">{{ activeCount ?? '–' }}</p>
          <span class="info-text">Logged in during the last month.</span>
        </div>
        <div class="card stat-card">
          <h3>Average balance of active users</h3>
          <p class="stat-value">{{ formatEur(averageBalance) }}</p>
          <span class="info-text">Average total of wallets per active user.</span>
        </div>
        <div class="card transaction-list-card">
          <h3>Top 10 transactions (last month)</h3>
          <TransactionTable :transactions="topMonthly" />
        </div>
        <div class="card transaction-list-card">
          <h3>Top 10 transactions (last 2 minutes)</h3>
          <TransactionTable :transactions="topRecent" />
        </div>
      </div>
    </section>

    <section class="monitoring-section">
      <h2 class="section-title">Transaction monitoring</h2>

      <div class="filter-form">
        <div class="input-group">
          <label for="user">User:</label>
          <select id="user" v-model="filter.userId">
            <option value="">All users</option>
            <option v-for="u in users" :key="u.id" :value="u.id">
              {{ u.firstName }} {{ u.lastName }} ({{ u.email }})
            </option>
          </select>
        </div>
        <div class="input-group">
          <label for="category">Category:</label>
          <select id="category" v-model="filter.categoryId">
            <option value="">All categories</option>
            <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>
        </div>
        <div class="input-group">
          <label for="date">Transaction date:</label>
          <input type="date" id="date" v-model="filter.date" />
        </div>
        <div class="input-group">
          <label for="type">Transaction type:</label>
          <select id="type" v-model="filter.type">
            <option value="ALL">All</option>
            <option value="INCOME">Income</option>
            <option value="EXPENSE">Expense</option>
          </select>
        </div>
        <div class="input-group">
          <label for="sortBy">Sort by:</label>
          <select id="sortBy" v-model="filter.sortBy">
            <option value="DATE">Date</option>
            <option value="AMOUNT">Amount</option>
            <option value="CATEGORY">Category</option>
          </select>
        </div>
        <button class="action-btn filter-btn" @click="applyFilter" :disabled="loadingMonitoring">
          {{ loadingMonitoring ? 'Searching…' : 'Apply filter' }}
        </button>
      </div>

      <div class="monitoring-results">
        <h3 class="results-heading">Results</h3>
        <LoadingSpinner v-if="loadingMonitoring" message="Loading transactions…" />
        <div v-else>
          <div v-if="monitoringError" class="status-message error-message">{{ monitoringError }}</div>
          <TransactionTable v-else :transactions="results" />
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { api, errorMessage } from '@/api'
import TransactionTable from '@/components/TransactionTable.vue'
import LoadingSpinner from '@/components/LoadingSpinner.vue'
import type { ApiResponse, Category, Transaction, UserInfo } from '@/types'

const topMonthly = ref<Transaction[]>([])
const topRecent = ref<Transaction[]>([])
const totalBalance = ref<number | null>(null)
const userCount = ref<number | null>(null)
const activeCount = ref<number | null>(null)
const averageBalance = ref<number | null>(null)
const loadingDashboard = ref(true)

const results = ref<Transaction[]>([])
const loadingMonitoring = ref(false)
const monitoringError = ref<string | null>(null)

const users = ref<UserInfo[]>([])
const categories = ref<Category[]>([])
const filter = ref({ userId: '', categoryId: '', date: '', type: 'ALL', sortBy: 'DATE' })

const formatEur = (amount: number | null) =>
  amount === null ? '–' : new Intl.NumberFormat('en-US', { style: 'currency', currency: 'EUR' }).format(amount)

const get = async <T,>(url: string): Promise<T> => (await api.get<ApiResponse<T>>(url)).data.data

const loadDashboard = async () => {
  loadingDashboard.value = true
  try {
    const [total, top, recent, count, active, average] = await Promise.all([
      get<number>('/admin/dashboard/total-balance'),
      get<Transaction[]>('/admin/dashboard/top-month'),
      get<Transaction[]>('/admin/dashboard/top-recent'),
      get<number>('/admin/dashboard/user-count'),
      get<UserInfo[]>('/admin/dashboard/active-users'),
      get<number>('/admin/dashboard/average-balance'),
    ])
    totalBalance.value = total
    topMonthly.value = top
    topRecent.value = recent
    userCount.value = count
    activeCount.value = active.length
    averageBalance.value = average
  } catch (err) {
    console.error('Failed to load the dashboard:', err)
  } finally {
    loadingDashboard.value = false
  }
}

const loadFilterOptions = async () => {
  try {
    users.value = await get<UserInfo[]>('/admin/users')
    categories.value = await get<Category[]>('/admin/categories')
  } catch (err) {
    console.error('Failed to load filter options:', err)
  }
}

const applyFilter = async () => {
  loadingMonitoring.value = true
  monitoringError.value = null
  try {
    const res = await api.post<ApiResponse<Transaction[]>>('/admin/dashboard/monitor', {
      userId: filter.value.userId ? Number(filter.value.userId) : null,
      categoryId: filter.value.categoryId ? Number(filter.value.categoryId) : null,
      date: filter.value.date || null,
      type: filter.value.type,
      sortBy: filter.value.sortBy,
    })
    results.value = res.data.data ?? []
  } catch (err) {
    monitoringError.value = errorMessage(err, 'Could not load transactions. Check the filters.')
    results.value = []
  } finally {
    loadingMonitoring.value = false
  }
}

onMounted(() => {
  loadDashboard()
  loadFilterOptions()
  applyFilter()
})
</script>

<style scoped>

.admin-dashboard {
  padding: 2rem;
  max-width: 1200px;
  margin: 0 auto;
}

.admin-heading {
  font-size: 2rem;
  margin-bottom: 2rem;
  color: #34495e;
  border-bottom: 2px solid #4f46e5;
  padding-bottom: 0.5rem;
}

.section-title {
  font-size: 1.5rem;
  margin-top: 2rem;
  margin-bottom: 1.5rem;
  color: #4f46e5;
}

/* --- DASHBOARD GRID --- */
.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  align-items: start;
}

/* the tables span two columns, below the row of numbers */
.dashboard-grid .transaction-list-card {
  grid-column: span 2;
}

@media (max-width: 1000px) {
  .dashboard-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }
  .dashboard-grid .transaction-list-card {
    grid-column: span 1;
  }
}

.card {
  background: white;
  padding: 1.5rem;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.total-balance-card {
  background-color: #eef2ff; /* Light indigo background */
  border: 1px solid #c7d2fe;
}

.total-balance-card h3 {
  color: #4f46e5;
  margin-bottom: 0.5rem;
}

.balance-value {
  font-size: 2.5rem;
  font-weight: 700;
  color: #1e40af;
  margin-bottom: 0.5rem;
}

.info-text {
  font-size: 0.9rem;
  color: #6366f1;
}

.transaction-list-card {
  display: flex;
  flex-direction: column;
}

.transaction-list-card h3 {
  margin-bottom: 1rem;
  color: #34495e;
}

.stat-card h3 {
  font-size: 1rem;
  color: #374151;
  margin-bottom: 0.5rem;
}

.stat-value {
  font-size: 1.8rem;
  font-weight: 700;
  color: #4f46e5;
  font-variant-numeric: tabular-nums;
  margin-bottom: 0.25rem;
}

/* --- MONITORING FILTER --- */
.filter-form {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  padding: 1.5rem;
  background: #f8f8f8;
  border-radius: 8px;
  margin-bottom: 2rem;
  border: 1px solid #eee;
}

.input-group {
  display: flex;
  flex-direction: column;
  min-width: 200px;
  flex-grow: 1;
}

.input-group label {
  font-weight: 600;
  margin-bottom: 0.3rem;
  color: #34495e;
  font-size: 0.9rem;
}

.input-group select,
.input-group input {
  padding: 0.6rem;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 0.9rem;
  min-height: 40px;
}

.action-btn {
  padding: 0.6rem 1.2rem;
  border: none;
  border-radius: 4px;
  background-color: #4f46e5;
  color: white;
  cursor: pointer;
  font-weight: 600;
  transition: background-color 0.3s;
  align-self: flex-end; /* keep the button at the bottom of the group */
  min-height: 40px;
}

.action-btn:hover {
  background-color: #4338ca;
}

.action-btn:disabled {
  background-color: #9ca3af;
  cursor: not-allowed;
}

.results-heading {
  font-size: 1.25rem;
  margin-bottom: 1rem;
  color: #34495e;
}

.status-message {
  padding: 1rem;
  margin-top: 1rem;
  border-radius: 4px;
  font-weight: 500;
}

.error-message {
  background-color: #fee2e2;
  color: #dc2626;
  border: 1px solid #fca5a5;
}
</style>
