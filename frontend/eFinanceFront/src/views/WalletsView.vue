<template>
  <div class="wallet-grid">
    <h1 class="wallet-heading">Your wallets</h1>
    <p v-if="error" class="error-message">{{ error }}</p>
    <p v-if="!loading && wallets.length === 0" class="empty-state">You don't have any wallets yet.</p>

    <div v-for="wallet in wallets" :key="wallet.id" class="wallet-card">
      <div class="wallet-info">
        <div class="wallet-left">
          <p class="archived-label" v-if="wallet.archived">Archived</p>
          <h2>{{ wallet.name }}</h2>
          <p class="balance">Current balance: {{ formatMoney(wallet.currentBalance, wallet.currency) }}</p>
        </div>
        <div class="wallet-right">
          <button @click="toggleTransactions(wallet.id)">
            {{ openWallet === wallet.id ? 'Hide transactions' : 'Show transactions' }}
          </button>
          <button v-if="!wallet.archived" @click="archiveWallet(wallet.id)">Archive</button>
          <button class="delete" @click="deleteWallet(wallet)">Delete wallet</button>
        </div>
      </div>

      <div v-if="openWallet === wallet.id" class="wallet-transactions">
        <h3>Transactions</h3>
        <p v-if="(transactions[wallet.id] ?? []).length === 0">No transactions yet.</p>
        <div class="transaction-list">
          <div v-for="tx in transactions[wallet.id]" :key="tx.id" class="transaction-item">
            <span><strong>Description:</strong> {{ tx.name }}</span>
            <span><strong>Amount:</strong> {{ formatMoney(tx.amount, tx.currency) }}</span>
            <span><strong>Date:</strong> {{ formatDate(tx.date) }}</span>
          </div>
        </div>
      </div>
    </div>

    <button class="add-wallet-button" @click="openForm">Add wallet</button>
  </div>

  <div v-if="showForm" class="modal-overlay">
    <div class="modal-form">
      <h2>New wallet</h2>
      <form @submit.prevent="submitWallet">
        <p>Wallet name</p>
        <input v-model="newWallet.name" placeholder="Wallet name" required />
        <p>Initial balance</p>
        <input v-model.number="newWallet.initialBalance" type="number" step="any" placeholder="Initial balance" required />
        <p>Currency</p>
        <select v-model="newWallet.currency" required>
          <option v-for="currency in currencies" :key="currency.code" :value="currency.code">{{ currency.code }}</option>
        </select>
        <button type="submit">Create</button>
        <button type="button" @click="showForm = false">Cancel</button>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { api, errorMessage } from '@/api'
import { formatDate, formatMoney, type ApiResponse, type Currency, type Transaction, type Wallet } from '@/types'

const wallets = ref<Wallet[]>([])
const transactions = ref<Record<number, Transaction[]>>({})
const openWallet = ref<number | null>(null)
const currencies = ref<Currency[]>([])
const showForm = ref(false)
const newWallet = ref({ name: '', initialBalance: 0, currency: '' })
const loading = ref(true)
const error = ref<string | null>(null)

const loadWallets = async () => {
  try {
    const response = await api.get<ApiResponse<Wallet[]>>('/user/wallets')
    wallets.value = response.data.data ?? []
  } catch (err) {
    error.value = errorMessage(err, 'Could not load your wallets.')
  } finally {
    loading.value = false
  }
}

const toggleTransactions = async (walletId: number) => {
  if (openWallet.value === walletId) {
    openWallet.value = null
    return
  }
  openWallet.value = walletId
  try {
    const response = await api.get<ApiResponse<Transaction[]>>(`/user/wallets/${walletId}/transactions`)
    transactions.value[walletId] = response.data.data ?? []
  } catch (err) {
    error.value = errorMessage(err, 'Could not load transactions.')
  }
}

const archiveWallet = async (walletId: number) => {
  try {
    await api.put(`/user/wallets/${walletId}/archive`)
    const wallet = wallets.value.find((w) => w.id === walletId)
    if (wallet) wallet.archived = true
  } catch (err) {
    error.value = errorMessage(err, 'Archiving failed.')
  }
}

const deleteWallet = async (wallet: Wallet) => {
  if (!confirm(`Delete the wallet "${wallet.name}" and all its transactions?`)) return
  try {
    await api.delete(`/user/wallets/${wallet.id}`)
    wallets.value = wallets.value.filter((w) => w.id !== wallet.id)
  } catch (err) {
    error.value = errorMessage(err, 'Deleting the wallet failed.')
  }
}

const openForm = async () => {
  showForm.value = true
  try {
    const response = await api.get<ApiResponse<Currency[]>>('/user/currencies')
    currencies.value = response.data.data ?? []
    newWallet.value = { name: '', initialBalance: 0, currency: currencies.value[0]?.code ?? '' }
  } catch (err) {
    error.value = errorMessage(err, 'Could not load currencies.')
  }
}

const submitWallet = async () => {
  try {
    const response = await api.post<ApiResponse<Wallet>>('/user/wallets', { ...newWallet.value, savings: false })
    wallets.value.push(response.data.data)
    showForm.value = false
  } catch (err) {
    error.value = errorMessage(err, 'Creating the wallet failed.')
  }
}

onMounted(loadWallets)
</script>

<style scoped>


.wallet-grid {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
  width: 100%;
}

.wallet-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
  padding: 1rem;
  width: 100%;
  box-sizing: border-box;
}

.wallet-info {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 2rem;
  flex-wrap: wrap;
}

.wallet-left {
  flex: 1;
  position: relative;
  
}

.wallet-left h2 {
  margin: 0 0 0.5rem;
  font-size: 1.25rem;
  color: #2c3e50;
}

.balance {
  font-weight: 500;
  color: #42b983;
}

.archived-label {
  
  top: 0;
  left: 0;
  background-color: #ccc;
  color: #333;
  padding: 0.25rem 0.5rem;
  font-size: 12px;
  border-radius: 4px;
}

.wallet-right {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.wallet-right button {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  background-color: #f0f0f0;
}

.wallet-right .delete {
  background-color: #ffdddd;
  color: #a00;
}

.wallet-transactions {
  align-items: flex-start;
  margin-top: 1rem;
  width: 100%;
}

.wallet-transactions h3 {
  margin-bottom: 0.5rem;
  color: #2c3e50;
  font-size: 1.2rem;
}

.transaction-list {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
 
}

.transaction-item {
  display: flex;
  justify-content: flex-start;
  gap: 2rem;
  flex-wrap: wrap;
  background: #f9f9f9;
  padding: 0.75rem 1rem;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
 
}

.transaction-item span {
  font-size: 0.95rem;
  color: #333;
}


.tx-left {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  width: 100%;
  gap: 0.25rem;

}

.tx-amount {
  font-weight: bold;
  color: #42b983;
}

.tx-name {
  font-size: 0.95rem;
  color: #333;
}

.tx-date {
  font-size: 0.85rem;
  color: #777;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(0, 0, 0, 0.55); /* dark transparent background */
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000; /* make sure it's over everything */
}

.modal-form {
  background: #ffffff;
  padding: 24px 32px;
  border-radius: 12px;
  width: 400px;
  max-width: 90%;
  text-align: center;
  box-shadow: 0 8px 28px rgba(0, 0, 0, 0.25);
  animation: popup 0.25s ease-out;
}

.modal-form h2 {
  margin-bottom: 16px;
}

.modal-form input,select {
  width: 100%;
  padding: 10px;
  margin: 8px 0;
  border-radius: 6px;
  border: 1px solid #ccc;
}

.modal-form button {
  margin: 10px 5px 0;
  padding: 10px 20px;
  border-radius: 6px;
  border: none;
  cursor: pointer;
}

.modal-form button[type="submit"] {
  background: #43a047;
  color: white;
}

.modal-form button[type="button"] {
  background: #d32f2f;
  color: white;
}

/* popup animation */
@keyframes popup {
  from {
    transform: scale(0.9);
    opacity: 0.4;
  }
  to {
    transform: scale(1);
    opacity: 1;
  }
}

</style>
