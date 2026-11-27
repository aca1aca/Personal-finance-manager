<template>
  <div class="savings-view">
    <h1 class="heading">Savings goals</h1>

    <div v-if="error" class="error-message">{{ error }}</div>

    <p v-if="!loading && goals.length === 0" class="empty-state">
      You don't have any savings goals yet. Pick a wallet and set how much you want to save.
    </p>

    <div class="goal-list">
      <div v-for="g in goals" :key="g.id" class="goal-card" :class="{ done: progress(g) >= 100 }">
        <div class="goal-header">
          <span class="goal-wallet">{{ g.walletName }}</span>
          <span v-if="g.archived" class="badge">archived</span>
          <span v-else-if="progress(g) >= 100" class="badge success">goal reached</span>
        </div>

        <div class="goal-amounts">
          <span class="current">{{ formatMoney(g.currentBalance, g.currency) }}</span>
          <span class="target">of {{ formatMoney(g.targetAmount, g.currency) }}</span>
        </div>

        <div class="progress-track">
          <div class="progress-fill" :style="{ width: Math.min(progress(g), 100) + '%' }"></div>
        </div>

        <div class="goal-footer">
          <span>{{ progress(g) }}%</span>
          <span :class="{ late: daysLeft(g) < 0 && progress(g) < 100 }">{{ deadlineText(g) }}</span>
        </div>

        <p v-if="progress(g) < 100 && daysLeft(g) > 0" class="hint">
          {{ formatMoney(remaining(g), g.currency) }} to go · about {{ formatMoney(monthlyAmount(g), g.currency) }} per month
        </p>

        <div class="goal-actions">
          <button type="button" class="link-button" @click="openEdit(g)">Edit</button>
          <button type="button" class="link-button danger" @click="removeGoal(g)">Remove goal</button>
        </div>
      </div>
    </div>

    <div class="add-button-wrapper">
      <button class="add-button" :disabled="wallets.length === 0" @click="openNew">＋ New savings goal</button>
      <p v-if="!loading && wallets.length === 0" class="muted">Create a wallet first.</p>
    </div>

    <div v-if="showForm" class="modal-overlay" @click.self="showForm = false">
      <div class="modal-form">
        <h2>{{ editing ? 'Edit savings goal' : 'New savings goal' }}</h2>
        <form @submit.prevent="save">
          <label>Wallet</label>
          <select v-model="form.walletName" required :disabled="editing">
            <option disabled value="">Choose a wallet</option>
            <option v-for="w in wallets" :key="w.id" :value="w.name">{{ w.name }} ({{ w.currency }})</option>
          </select>

          <label>Target amount</label>
          <input type="number" min="0.01" step="any" v-model.number="form.targetAmount" placeholder="e.g. 100000" required />

          <label>Deadline</label>
          <input type="date" v-model="form.deadline" :min="today" required />

          <p v-if="formError" class="form-error">{{ formError }}</p>
          <button type="submit">Save</button>
          <button type="button" @click="showForm = false">Cancel</button>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { api, errorMessage } from '@/api'
import { formatDate, formatMoney, todayIso, type ApiResponse, type SavingsGoal, type Wallet } from '@/types'

const goals = ref<SavingsGoal[]>([])
const wallets = ref<Wallet[]>([])
const loading = ref(true)
const error = ref<string | null>(null)

const showForm = ref(false)
const editing = ref(false)
const formError = ref<string | null>(null)
const form = ref({ walletName: '', targetAmount: null as number | null, deadline: '' })

const today = todayIso()

const progress = (g: SavingsGoal): number => {
  const target = Number(g.targetAmount)
  return target ? Math.max(0, Math.round((Number(g.currentBalance) / target) * 100)) : 0
}

const daysLeft = (g: SavingsGoal): number => {
  const deadline = new Date(g.deadline + 'T00:00:00')
  const now = new Date(today + 'T00:00:00')
  return Math.round((deadline.getTime() - now.getTime()) / 86400000)
}

const remaining = (g: SavingsGoal): number => Math.max(0, Number(g.targetAmount) - Number(g.currentBalance))

const monthlyAmount = (g: SavingsGoal): number => remaining(g) / Math.max(1, daysLeft(g) / 30)

const deadlineText = (g: SavingsGoal): string => {
  const days = daysLeft(g)
  if (days > 1) return `due ${formatDate(g.deadline)} · ${days} days left`
  if (days === 1) return 'due tomorrow'
  if (days === 0) return 'due today'
  return `deadline passed on ${formatDate(g.deadline)}`
}

const load = async () => {
  loading.value = true
  error.value = null
  try {
    const [goalRes, walletRes] = await Promise.all([
      api.get<ApiResponse<SavingsGoal[]>>('/user/savings-goals'),
      api.get<ApiResponse<Wallet[]>>('/user/wallets'),
    ])
    goals.value = goalRes.data.data ?? []
    wallets.value = (walletRes.data.data ?? []).filter((w) => !w.archived)
  } catch (err) {
    error.value = errorMessage(err, 'Could not load savings goals.')
  } finally {
    loading.value = false
  }
}

const openNew = () => {
  editing.value = false
  formError.value = null
  // Suggest the first wallet that has no goal yet.
  const free = wallets.value.find((w) => !goals.value.some((g) => g.walletId === w.id))
  form.value = { walletName: free?.name ?? '', targetAmount: null, deadline: '' }
  showForm.value = true
}

const openEdit = (g: SavingsGoal) => {
  editing.value = true
  formError.value = null
  form.value = { walletName: g.walletName, targetAmount: Number(g.targetAmount), deadline: g.deadline }
  showForm.value = true
}

const save = async () => {
  formError.value = null
  try {
    await api.post('/user/savings-goals', form.value)
    showForm.value = false
    await load()
  } catch (err) {
    formError.value = errorMessage(err, 'Saving failed.')
  }
}

const removeGoal = async (g: SavingsGoal) => {
  if (!confirm(`Remove the savings goal for "${g.walletName}"? The wallet and its money stay.`)) return
  try {
    await api.delete(`/user/savings-goals/${g.walletId}`)
    await load()
  } catch (err) {
    error.value = errorMessage(err, 'Removing the goal failed.')
  }
}

onMounted(load)
</script>

<style scoped>
.savings-view {
  padding: 2rem;
  width: 100%;
  max-width: 900px;
  margin: auto;
  align-self: flex-start;
}

.heading {
  font-size: 2rem;
  font-weight: 600;
  margin-bottom: 1.5rem;
  text-align: center;
}

.goal-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 300px));
  justify-content: center;
  gap: 1rem;
}

.goal-card {
  background: #d6ecff;
  padding: 1.25rem;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}

.goal-card.done {
  background: #e6f7ef;
}

.goal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 0.5rem;
}

.goal-wallet {
  font-weight: 600;
  font-size: 1.1rem;
  color: #1d5f9e;
}

.badge {
  font-size: 0.75rem;
  font-weight: 600;
  padding: 0.15rem 0.55rem;
  border-radius: 10px;
  background: #e5e7eb;
  color: #555;
}

.badge.success {
  background: #42b983;
  color: white;
}

.goal-amounts {
  display: flex;
  align-items: baseline;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.current {
  font-size: 1.4rem;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

.target {
  color: #555;
  font-variant-numeric: tabular-nums;
}

.progress-track {
  height: 12px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 6px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: #3399ff;
  border-radius: 6px;
  transition: width 0.3s ease;
}

.done .progress-fill {
  background: #42b983;
}

.goal-footer {
  display: flex;
  justify-content: space-between;
  font-size: 0.85rem;
  color: #555;
}

.late {
  color: #b3261e;
  font-weight: 600;
}

.hint {
  font-size: 0.85rem;
  color: #555;
}

.goal-actions {
  display: flex;
  gap: 1rem;
}

.link-button {
  background: none;
  border: none;
  padding: 0;
  color: #3399ff;
  cursor: pointer;
  font-size: 0.9rem;
}

.link-button.danger {
  color: #b3261e;
}

.add-button-wrapper {
  margin-top: 1.5rem;
  text-align: center;
}

.add-button {
  padding: 0.75rem 1.5rem;
  border-radius: 8px;
  border: none;
  background: #3399ff;
  color: white;
  font-size: 1rem;
  cursor: pointer;
}

.add-button:disabled {
  background: #aaa;
  cursor: not-allowed;
}

.muted,
.empty-state {
  color: #777;
  text-align: center;
  padding: 0.75rem;
}

.error-message,
.form-error {
  background: #fdecec;
  color: #b3261e;
  padding: 0.6rem;
  border-radius: 8px;
  text-align: center;
  margin-bottom: 1rem;
}

.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-form {
  background: rgba(255, 255, 255, 0.95);
  padding: 2rem;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  width: 90%;
  max-width: 420px;
}

.modal-form form {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}

.modal-form h2 {
  margin-bottom: 1rem;
}

.modal-form label {
  font-size: 0.85rem;
  font-weight: 600;
  color: #555;
}

.modal-form input,
.modal-form select {
  padding: 0.75rem;
  border-radius: 8px;
  border: 1px solid #ccc;
  font-size: 1rem;
}

.modal-form button {
  padding: 0.75rem;
  border-radius: 8px;
  border: none;
  font-size: 1rem;
  cursor: pointer;
}

.modal-form button[type="submit"] {
  background-color: #3399ff;
  color: white;
  margin-top: 0.5rem;
}

.modal-form button[type="button"] {
  background-color: #ccc;
  color: #333;
}
</style>
