<template>
  <div class="stat-view">
    <h1 class="heading">Statistics</h1>

    <div v-if="wallets.length === 0 && !loading" class="empty-state">
      You don't have any wallets yet. Create one to see statistics.
    </div>

    <template v-else>
      <div class="filters">
        <div class="field">
          <label>Wallet</label>
          <select v-model="selectedWallet" @change="fetchStats">
            <option v-for="w in wallets" :key="w.id" :value="w.name">{{ w.name }} ({{ w.currency }})</option>
          </select>
        </div>

        <div class="field">
          <label>Period</label>
          <div class="period-buttons">
            <button v-for="p in periods" :key="p.key" type="button"
                    :class="{ active: period === p.key }" @click="setPeriod(p.key)">
              {{ p.label }}
            </button>
          </div>
        </div>

        <div v-if="period === 'custom'" class="field date-range">
          <label>From – to</label>
          <div class="dates">
            <input type="date" v-model="customFrom" @change="fetchStats" />
            <input type="date" v-model="customTo" @change="fetchStats" />
          </div>
        </div>

        <div class="field">
          <label>Category</label>
          <select v-model="selectedCategory">
            <option value="">All categories</option>
            <option v-for="c in categoryNames" :key="c" :value="c">{{ c }}</option>
          </select>
        </div>

        <div class="field">
          <label>Minimum amount</label>
          <input type="number" min="0" step="any" v-model.number="minAmount" placeholder="0" />
        </div>
      </div>

      <p class="range-label">{{ rangeLabel }}</p>

      <div v-if="error" class="error-message">{{ error }}</div>
      <div v-else-if="loading" class="loading">Loading…</div>

      <template v-else>
        <div class="summary">
          <div class="summary-card income">
            <span class="summary-title">Income</span>
            <span class="summary-value">+{{ format(totalIncome) }}</span>
          </div>
          <div class="summary-card expense">
            <span class="summary-title">Expenses</span>
            <span class="summary-value">−{{ format(totalExpense) }}</span>
          </div>
          <div class="summary-card net" :class="{ negative: net < 0 }">
            <span class="summary-title">Net</span>
            <span class="summary-value">{{ net >= 0 ? '+' : '−' }}{{ format(Math.abs(net)) }}</span>
          </div>
        </div>

        <div v-if="filtered.length === 0" class="empty-state">
          No transactions for the selected period and filters.
        </div>

        <template v-else>
          <div class="panels">
            <section class="panel">
              <h2>Expenses by category</h2>
              <p v-if="expenseByCategory.length === 0" class="muted">No expenses.</p>
              <div v-for="row in expenseByCategory" :key="row.name" class="bar-row">
                <div class="bar-label">
                  <span>{{ row.name }}</span>
                  <span class="bar-amount">{{ format(row.total) }} · {{ row.percent }}%</span>
                </div>
                <div class="bar-track"><div class="bar-fill expense-fill" :style="{ width: row.percent + '%' }"></div></div>
              </div>
            </section>

            <section class="panel">
              <h2>Income by category</h2>
              <p v-if="incomeByCategory.length === 0" class="muted">No income.</p>
              <div v-for="row in incomeByCategory" :key="row.name" class="bar-row">
                <div class="bar-label">
                  <span>{{ row.name }}</span>
                  <span class="bar-amount">{{ format(row.total) }} · {{ row.percent }}%</span>
                </div>
                <div class="bar-track"><div class="bar-fill income-fill" :style="{ width: row.percent + '%' }"></div></div>
              </div>
            </section>
          </div>

          <section class="panel">
            <h2>Top 10 expenses</h2>
            <p v-if="topExpenses.length === 0" class="muted">No expenses.</p>
            <table v-else class="data-table">
              <thead>
                <tr><th>#</th><th>Date</th><th>Name</th><th>Category</th><th class="num">Amount</th></tr>
              </thead>
              <tbody>
                <tr v-for="(t, i) in topExpenses" :key="t.id">
                  <td>{{ i + 1 }}</td>
                  <td>{{ formatDate(t.date) }}</td>
                  <td>{{ t.name }}</td>
                  <td>{{ t.category }}</td>
                  <td class="num expense-text">−{{ format(Math.abs(t.amount)) }}</td>
                </tr>
              </tbody>
            </table>
          </section>
        </template>
      </template>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { api, errorMessage } from '@/api'
import { formatDate, formatMoney, todayIso, type ApiResponse, type Transaction, type Wallet } from '@/types'

interface CategoryRow {
  name: string
  total: number
  percent: number
}

type PeriodKey = 'day' | 'week' | 'month' | 'year' | 'custom'

const periods: { key: PeriodKey; label: string }[] = [
  { key: 'day', label: 'Today' },
  { key: 'week', label: 'Week' },
  { key: 'month', label: 'Month' },
  { key: 'year', label: 'Year' },
  { key: 'custom', label: 'Custom' },
]

const wallets = ref<Wallet[]>([])
const selectedWallet = ref('')
const period = ref<PeriodKey>('month')
const customFrom = ref('')
const customTo = ref('')
const selectedCategory = ref('')
const minAmount = ref<number | null>(null)
const transactions = ref<Transaction[]>([])
const loading = ref(true)
const error = ref<string | null>(null)

const toIso = (d: Date) =>
  `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`

// The selected period as an inclusive date range.
const dateRange = computed((): { from: string; to: string } => {
  const today = new Date()
  const start = new Date(today)
  switch (period.value) {
    case 'week':
      start.setDate(today.getDate() - 6)
      break
    case 'month':
      start.setDate(1)
      break
    case 'year':
      start.setMonth(0, 1)
      break
    case 'custom':
      return { from: customFrom.value, to: customTo.value }
  }
  return { from: toIso(start), to: toIso(today) }
})

const rangeLabel = computed(() => {
  const { from, to } = dateRange.value
  if (!from || !to) return 'Choose a start and end date.'
  return from === to ? formatDate(from) : `${formatDate(from)} – ${formatDate(to)}`
})

const currentCurrency = computed(() => wallets.value.find((w) => w.name === selectedWallet.value)?.currency ?? '')
const format = (amount: number) => formatMoney(amount, currentCurrency.value)

// Calculations on the filtered list
const categoryNames = computed(() => [...new Set(transactions.value.map((t) => t.category))].sort())

const filtered = computed(() =>
  transactions.value.filter((t) =>
    (!selectedCategory.value || t.category === selectedCategory.value) &&
    (!minAmount.value || Math.abs(t.amount) >= minAmount.value)
  )
)

const totalIncome = computed(() => filtered.value.filter((t) => t.amount > 0).reduce((s, t) => s + t.amount, 0))
const totalExpense = computed(() => filtered.value.filter((t) => t.amount < 0).reduce((s, t) => s + Math.abs(t.amount), 0))
const net = computed(() => totalIncome.value - totalExpense.value)

const groupByCategory = (list: Transaction[]): CategoryRow[] => {
  const totals = new Map<string, number>()
  for (const t of list) totals.set(t.category, (totals.get(t.category) ?? 0) + Math.abs(t.amount))
  const sum = [...totals.values()].reduce((a, b) => a + b, 0)
  return [...totals.entries()]
    .map(([name, total]) => ({ name, total, percent: sum ? Math.round((total / sum) * 100) : 0 }))
    .sort((a, b) => b.total - a.total)
}

const expenseByCategory = computed(() => groupByCategory(filtered.value.filter((t) => t.amount < 0)))
const incomeByCategory = computed(() => groupByCategory(filtered.value.filter((t) => t.amount > 0)))
const topExpenses = computed(() =>
  filtered.value.filter((t) => t.amount < 0).sort((a, b) => a.amount - b.amount).slice(0, 10)
)

const fetchWallets = async () => {
  try {
    const res = await api.get<ApiResponse<Wallet[]>>('/user/wallets')
    wallets.value = res.data.data ?? []
    if (wallets.value[0]) selectedWallet.value = wallets.value[0].name
  } catch (err) {
    error.value = errorMessage(err, 'Could not load your wallets.')
  }
}

const fetchStats = async () => {
  const { from, to } = dateRange.value
  if (!selectedWallet.value || !from || !to) {
    transactions.value = []
    return
  }
  loading.value = true
  error.value = null
  try {
    const res = await api.post<ApiResponse<Transaction[]>>('/user/statistics', { from, to, walletName: selectedWallet.value })
    transactions.value = (res.data.data ?? []).map((t) => ({ ...t, amount: Number(t.amount) }))
  } catch (err) {
    error.value = errorMessage(err, 'Could not load statistics.')
    transactions.value = []
  } finally {
    loading.value = false
  }
}

const setPeriod = (p: PeriodKey) => {
  period.value = p
  if (p === 'custom' && !customFrom.value) {
    customFrom.value = todayIso(-29)
    customTo.value = todayIso()
  }
  selectedCategory.value = ''
  fetchStats()
}

onMounted(async () => {
  await fetchWallets()
  await fetchStats()
  loading.value = false
})
</script>

<style scoped>
.stat-view {
  padding: 2rem;
  width: 100%;
  max-width: 1000px;
  margin: auto;
  align-self: flex-start;
}

.heading {
  font-size: 2rem;
  font-weight: 600;
  margin-bottom: 1.5rem;
  text-align: center;
}

.filters {
  display: flex;
  flex-wrap: wrap;
  gap: 1rem;
  background: white;
  padding: 1.25rem;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.field {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  min-width: 160px;
}

.field label {
  font-size: 0.85rem;
  font-weight: 600;
  color: #555;
}

.field select,
.field input {
  padding: 0.55rem 0.7rem;
  border-radius: 8px;
  border: 1px solid #ccc;
  font-size: 0.95rem;
}

.dates {
  display: flex;
  gap: 0.5rem;
}

.period-buttons {
  display: flex;
  gap: 0.25rem;
  flex-wrap: wrap;
}

.period-buttons button {
  padding: 0.55rem 0.8rem;
  border-radius: 8px;
  border: 1px solid #cfe3f7;
  background: #f4f9ff;
  color: #3399ff;
  cursor: pointer;
  font-size: 0.9rem;
}

.period-buttons button.active {
  background: #3399ff;
  border-color: #3399ff;
  color: white;
}

.range-label {
  margin: 1rem 0;
  color: #666;
  text-align: center;
}

.summary {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.summary-card {
  padding: 1.25rem;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.summary-title {
  font-weight: 600;
  font-size: 0.9rem;
}

.summary-value {
  font-size: 1.5rem;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

.income { background: #e6f7ef; color: #1f7a52; }
.expense { background: #fdecec; color: #b3261e; }
.net { background: #d6ecff; color: #1d5f9e; }
.net.negative { background: #fdecec; color: #b3261e; }

.panels {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1rem;
  margin-bottom: 1rem;
}

.panel {
  background: white;
  padding: 1.25rem;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.panel h2 {
  font-size: 1.1rem;
  font-weight: 600;
  margin-bottom: 1rem;
}

.bar-row {
  margin-bottom: 0.8rem;
}

.bar-label {
  display: flex;
  justify-content: space-between;
  gap: 0.5rem;
  font-size: 0.9rem;
  margin-bottom: 0.3rem;
}

.bar-amount {
  color: #666;
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}

.bar-track {
  height: 10px;
  background: #f0f2f5;
  border-radius: 5px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  border-radius: 5px;
  min-width: 2px;
}

.expense-fill { background: #e5534b; }
.income-fill { background: #42b983; }

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 0.6rem 0.75rem;
  border-bottom: 1px solid #eee;
  text-align: left;
  font-size: 0.9rem;
}

.data-table th {
  background: #f3f4f6;
  font-weight: 600;
}

.num {
  text-align: right !important;
  font-variant-numeric: tabular-nums;
}

.expense-text {
  color: #b3261e;
  font-weight: 600;
}

.muted,
.loading,
.empty-state {
  color: #777;
  text-align: center;
  padding: 1rem;
}

.error-message {
  background: #fdecec;
  color: #b3261e;
  padding: 0.75rem;
  border-radius: 8px;
  text-align: center;
}
</style>
