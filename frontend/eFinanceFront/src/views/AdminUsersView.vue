<template>
  <div class="admin-panel">
    <h2 class="admin-heading">User management</h2>

    <div v-if="loading" class="status-message loading">Loading…</div>

    <div v-else>
      <div v-if="error" class="status-message error-message">{{ error }}</div>

      <div v-if="!showTransactions">
        <table class="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Last name</th>
              <th>First name</th>
              <th>Email</th>
              <th class="status-column">Status</th>
              <th class="actions-column">Transactions</th>
              <th class="actions-column">Note</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="!users.length">
              <td colspan="7" class="text-center">No users</td>
            </tr>
            <tr v-for="u in users" :key="u.id">
              <td>{{ u.id }}</td>
              <td>{{ u.lastName }}</td>
              <td>{{ u.firstName }}</td>
              <td>{{ u.email }}</td>
              <td class="action-buttons-status">
                <button v-if="!u.blocked" class="action-btn block-btn" @click="block(u)">Block</button>
                <button v-else class="action-btn unblock-btn" @click="unblock(u)">Unblock</button>
              </td>
              <td class="action-buttons-tx">
                <button class="action-btn view-tx-btn" @click="loadTransactions(u)">Show</button>
              </td>
              <td class="action-buttons-note">
                <button class="action-btn note-btn" :title="u.adminNote ?? ''" @click="editNote(u)">
                  {{ u.adminNote ? 'View / edit' : 'Add' }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div v-else>
        <button class="back-btn" @click="backToUsers">&larr; Back to users</button>
        <h3 class="transactions-heading">Transactions of {{ selectedUser }}</h3>
        <table class="data-table small-table">
          <thead>
            <tr>
              <th>#</th>
              <th>Date</th>
              <th>Amount</th>
              <th>Type</th>
              <th>Name</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="!transactions.length">
              <td colspan="5" class="text-center">No transactions</td>
            </tr>
            <tr v-for="t in transactions" :key="t.id">
              <td>{{ t.id }}</td>
              <td>{{ formatDate(t.date) }}</td>
              <td>{{ formatMoney(t.amount, t.currency) }}</td>
              <td>{{ t.type === 'INCOME' ? 'Income' : 'Expense' }}</td>
              <td>{{ t.name }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { api, errorMessage } from '@/api'
import { formatDate, formatMoney, type ApiResponse, type Transaction, type UserInfo } from '@/types'

const users = ref<UserInfo[]>([])
const transactions = ref<Transaction[]>([])
const showTransactions = ref(false)
const selectedUser = ref('')
const loading = ref(false)
const error = ref<string | null>(null)

const loadUsers = async () => {
  loading.value = true
  error.value = null
  try {
    const res = await api.get<ApiResponse<UserInfo[]>>('/admin/users')
    users.value = res.data.data ?? []
  } catch (err) {
    error.value = errorMessage(err, 'Could not load users.')
    users.value = []
  } finally {
    loading.value = false
  }
}

const loadTransactions = async (u: UserInfo) => {
  showTransactions.value = true
  selectedUser.value = `${u.firstName} ${u.lastName}`
  loading.value = true
  error.value = null
  try {
    const res = await api.get<ApiResponse<Transaction[]>>(`/admin/users/${u.id}/transactions`)
    transactions.value = res.data.data ?? []
  } catch (err) {
    error.value = errorMessage(err, 'Could not load transactions.')
    transactions.value = []
  } finally {
    loading.value = false
  }
}

const block = async (u: UserInfo) => {
  try {
    await api.put(`/admin/users/${u.id}/block`)
    u.blocked = true
    error.value = null
  } catch (err) {
    error.value = errorMessage(err, 'Blocking failed.')
  }
}

const unblock = async (u: UserInfo) => {
  try {
    await api.put(`/admin/users/${u.id}/unblock`)
    u.blocked = false
    error.value = null
  } catch (err) {
    error.value = errorMessage(err, 'Unblocking failed.')
  }
}

const editNote = async (u: UserInfo) => {
  const note = prompt(`Note for ${u.firstName} ${u.lastName}`, u.adminNote ?? '')
  if (note === null) return
  try {
    await api.put(`/admin/users/${u.id}/note`, note, { headers: { 'Content-Type': 'text/plain; charset=utf-8' } })
    u.adminNote = note
    error.value = null
  } catch (err) {
    error.value = errorMessage(err, 'Saving the note failed.')
  }
}

const backToUsers = () => {
  showTransactions.value = false
  transactions.value = []
  loadUsers()
}

onMounted(loadUsers)
</script>

<style scoped>
.admin-panel {
  padding: 2rem;
  background-color: #f0f4f8;
  border-radius: 12px;
  min-height: calc(100vh - 80px);
  max-width: 1200px;
  margin: 0 auto;
}

.admin-heading, .transactions-heading {
  font-size: 1.5rem;
  margin-bottom: 1.5rem;
  color: #2c3e50;
  border-bottom: 2px solid #ccc;
  padding-bottom: 0.5rem;
}

.status-message {
  padding: 1rem;
  border-radius: 8px;
  margin-bottom: 1rem;
  font-weight: 500;
}

.status-message.loading {
  background-color: #e3f2fd;
  color: #1565c0;
}

.status-message.error-message {
  background-color: #ffe0e0;
  color: #c0392b;
  border: 1px solid #c0392b;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 1rem;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
  background: white;
  border-radius: 12px;
  overflow: hidden;
}

.data-table th,
.data-table td {
  border-bottom: 1px solid #eee;
  padding: 0.75rem 1rem;
  text-align: left;
  font-size: 0.9rem;
}

.data-table th {
  background-color: #f7f7f7;
  color: #2c3e50;
  font-weight: 600;
  white-space: nowrap;
}

.data-table tr:nth-child(even) {
  background-color: #fafafa;
}

.action-buttons-status,
.action-buttons-tx,
.action-buttons-note {
  white-space: nowrap;
  min-width: 120px;
  text-align: center;
}

.action-buttons-status button,
.action-buttons-tx button,
.action-buttons-note button {
  margin: 0;
  width: 90%;
}

.action-btn, .back-btn {
  padding: 0.5rem 0.8rem;
  border: none;
  border-radius: 4px;
  background-color: #42b983;
  color: white;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: background-color 0.2s ease;
}

.action-btn:hover, .back-btn:hover {
  background-color: #2c8f6b;
}

.back-btn {
  margin-bottom: 1rem;
  padding: 0.75rem 1.2rem;
}

/* action buttons */
.block-btn {
  background-color: #f44336;
}

.block-btn:hover {
  background-color: #d32f2f;
}

.unblock-btn {
  background-color: #388e3c;
}
.unblock-btn:hover {
  background-color: #2e7d32;
}

.note-btn {
  background-color: #1e88e5;
}
.note-btn:hover {
  background-color: #1565c0;
}

.text-center {
  text-align: center;
  font-style: italic;
  color: #888;
}
</style>
