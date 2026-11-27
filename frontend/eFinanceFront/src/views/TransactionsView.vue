<template>
  <div class="transactions-view">
    <div class="action-bar">
      <button @click="openAddForm">➕ New transaction</button>
    </div>

    <div class="filter-bar">
      <p>Show transactions for:</p>
      <select v-model="period" @change="reload">
        <option value="TODAY">Today</option>
        <option value="WEEK">The last 7 days</option>
        <option value="RANGE">Custom range</option>
      </select>

      <div v-if="period === 'RANGE'" class="date-range">
        <label>From:</label>
        <input type="date" @change="reload" v-model="dateFrom" />
        <label>To:</label>
        <input type="date" @change="reload" v-model="dateTo" />
      </div>
    </div>

    <p v-if="error" class="error-message">{{ error }}</p>
    <p v-if="transactions.length === 0" class="empty-state">No transactions for this period.</p>

    <div class="transaction-list">
      <div v-for="tx in transactions" :key="tx.id" @click="openRecurringForm(tx.id)" class="transaction-card"
           title="Click to make this transaction recurring">
        <h3><b>Name</b>: {{ tx.name }}</h3>
        <p><b>Amount</b>: {{ formatMoney(tx.amount, tx.currency) }}</p>
        <p><b>Date</b>: {{ formatDate(tx.date) }}</p>
        <p><b>Wallet</b>: {{ tx.walletName }}</p>
        <p v-if="tx.transfer"><b>Transferred to</b>: {{ tx.targetWalletName }}</p>
        <p v-if="tx.recurring"><b>Repeats</b>: {{ tx.frequency?.toLowerCase() }}</p>
      </div>
    </div>

    <div class="pagination-bar">
      <button @click="changePage(-1)" :disabled="page === 0">⬅</button>
      <span>Page {{ page + 1 }} of {{ Math.max(totalPages, 1) }}</span>
      <button @click="changePage(1)" :disabled="page >= totalPages - 1">➡</button>
    </div>

    <!-- New transaction -->
    <div v-if="showAddForm" class="modal-overlay">
      <div class="modal-form">
        <h2>New transaction</h2>
        <form @submit.prevent="submitTransaction">
          <label>
            <input type="checkbox" v-model="newTx.isTransfer" />
            Transfer between wallets
          </label>

          <input v-if="!newTx.isTransfer" v-model="newTx.name" placeholder="Name" required />
          <input v-model.number="newTx.amount" type="number" step="any"
                 :placeholder="newTx.isTransfer ? 'Amount' : 'Amount (negative for an expense)'" required />

          <select v-model="newTx.walletId" required>
            <option disabled :value="null">{{ newTx.isTransfer ? 'From wallet' : 'Wallet' }}</option>
            <option v-for="w in activeWallets" :key="w.id" :value="w.id">{{ w.name }} ({{ w.currency }})</option>
          </select>

          <select v-if="newTx.isTransfer" v-model="newTx.toWalletId" required>
            <option disabled :value="null">To wallet</option>
            <option v-for="w in activeWallets" :key="w.id" :value="w.id">{{ w.name }} ({{ w.currency }})</option>
          </select>

          <select v-model="newTx.categoryName" required>
            <option disabled value="">Choose a category</option>
            <option v-for="c in categories" :key="c.id" :value="c.name">{{ c.name }}</option>
          </select>

          <p v-if="formError" class="form-error">{{ formError }}</p>
          <button type="submit">Add</button>
          <button type="button" @click="showAddForm = false">Cancel</button>
        </form>
      </div>
    </div>

    <!-- Make recurring -->
    <div v-if="showRecurringForm" class="modal-overlay">
      <div class="modal-form">
        <h2>Make this transaction recurring</h2>
        <form @submit.prevent="submitRecurring">
          <select v-model="recurring.frequency" required>
            <option disabled value="">Repeat:</option>
            <option value="DAILY">Daily</option>
            <option value="WEEKLY">Weekly</option>
            <option value="MONTHLY">Monthly</option>
          </select>
          <label>Until:</label>
          <input type="date" v-model="recurring.endDate" required />
          <p v-if="formError" class="form-error">{{ formError }}</p>
          <button type="submit">Save</button>
          <button type="button" @click="showRecurringForm = false">Cancel</button>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { api, errorMessage } from '@/api'
import { formatDate, formatMoney, todayIso, type ApiResponse, type Category, type Page, type Transaction, type Wallet } from '@/types'

const PAGE_SIZE = 3

const transactions = ref<Transaction[]>([])
const page = ref(0)
const totalPages = ref(1)
const period = ref<'TODAY' | 'WEEK' | 'RANGE'>('RANGE')
const dateFrom = ref(todayIso(-30))
const dateTo = ref(todayIso())
const wallets = ref<Wallet[]>([])
const categories = ref<Category[]>([])
const error = ref<string | null>(null)
const formError = ref<string | null>(null)

const showAddForm = ref(false)
const newTx = ref({
  isTransfer: false,
  name: '',
  amount: null as number | null,
  walletId: null as number | null,
  toWalletId: null as number | null,
  categoryName: '',
})

const showRecurringForm = ref(false)
const selectedTransaction = ref<number | null>(null)
const recurring = ref({ frequency: '', endDate: todayIso(365) })

const activeWallets = computed(() => wallets.value.filter((w) => !w.archived))

const fetchTransactions = async () => {
  const body = period.value === 'RANGE'
    ? { period: 'RANGE', date: dateFrom.value, dateTo: dateTo.value, page: page.value, size: PAGE_SIZE }
    : { period: period.value, date: todayIso(), page: page.value, size: PAGE_SIZE }
  try {
    const response = await api.post<Page<Transaction>>('/user/transactions/search', body)
    transactions.value = response.data.content ?? []
    totalPages.value = response.data.totalPages
    error.value = null
  } catch (err) {
    error.value = errorMessage(err, 'Could not load transactions.')
  }
}

const reload = () => {
  page.value = 0
  fetchTransactions()
}

const changePage = (delta: number) => {
  const next = page.value + delta
  if (next >= 0 && next < totalPages.value) {
    page.value = next
    fetchTransactions()
  }
}

const loadFormData = async () => {
  const [walletRes, categoryRes] = await Promise.all([
    api.get<ApiResponse<Wallet[]>>('/user/wallets'),
    api.get<ApiResponse<Category[]>>('/user/categories'),
  ])
  wallets.value = walletRes.data.data ?? []
  categories.value = categoryRes.data.data ?? []
}

const openAddForm = () => {
  formError.value = null
  newTx.value = { isTransfer: false, name: '', amount: null, walletId: null, toWalletId: null, categoryName: '' }
  showAddForm.value = true
}

const submitTransaction = async () => {
  formError.value = null
  try {
    if (newTx.value.isTransfer) {
      await api.post('/user/transactions/transfer', {
        fromWalletId: newTx.value.walletId,
        toWalletId: newTx.value.toWalletId,
        amount: newTx.value.amount,
        categoryName: newTx.value.categoryName,
      })
    } else {
      await api.post('/user/transactions', {
        walletId: newTx.value.walletId,
        name: newTx.value.name,
        amount: newTx.value.amount,
        date: todayIso(),
        categoryName: newTx.value.categoryName,
      })
    }
    showAddForm.value = false
    await Promise.all([fetchTransactions(), loadFormData()])
  } catch (err) {
    formError.value = errorMessage(err, 'Saving the transaction failed.')
  }
}

const openRecurringForm = (id: number) => {
  formError.value = null
  selectedTransaction.value = id
  recurring.value = { frequency: '', endDate: todayIso(365) }
  showRecurringForm.value = true
}

const submitRecurring = async () => {
  formError.value = null
  try {
    await api.put(`/user/transactions/${selectedTransaction.value}/recurrence`, recurring.value)
    showRecurringForm.value = false
    await fetchTransactions()
  } catch (err) {
    formError.value = errorMessage(err, 'Saving failed.')
  }
}

onMounted(async () => {
  await fetchTransactions()
  try {
    await loadFormData()
  } catch (err) {
    error.value = errorMessage(err, 'Could not load wallets and categories.')
  }
})
</script>

<style scoped>
.transactions-view {
  display: flex;
  flex-direction: column;
  width: 80vw;
  gap: 1.5rem;
  padding: 2rem;
}

.action-bar,
.filter-bar,
.pagination-bar {
  display: flex;
  gap: 1rem;
  align-items: center;
  justify-content: flex-start;
}

.transaction-list {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}


.transaction-card {
  background-color: rgba(214, 236, 255, 0.9);
  padding: 1rem;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.05);
  transition: transform 0.2s ease;
}

.transaction-card:hover {
  transform: scale(1.02);
}


.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(0,0,0,0.6);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
}

.modal-form {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  padding: 2rem;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  width: 90%;
  max-width: 420px;
  display: flex;
  flex-direction: column;
  gap: 1.2rem;
}

.modal-form h2 {
  font-size: 1.5rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  text-align: center;
}

.modal-form form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.modal-form input,
.modal-form select {
  padding: 0.75rem 1rem;
  border: 1px solid #ccc;
  border-radius: 8px;
  font-size: 1rem;
  background-color: #f9f9f9;
  transition: border-color 0.2s ease;
}

.modal-form input:focus,
.modal-form select:focus {
  border-color: #3399ff;
  outline: none;
}

.modal-form button {
  padding: 0.75rem 1rem;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  cursor: pointer;
  background-color: #3399ff;
  color: white;
  transition: background-color 0.2s ease;
}

.modal-form button:hover {
  background-color: #267acc;
}

.modal-form button[type="button"] {
  background-color: #ccc;
  color: #333;
}

.modal-form button[type="button"]:hover {
  background-color: #bbb;
}

</style>
