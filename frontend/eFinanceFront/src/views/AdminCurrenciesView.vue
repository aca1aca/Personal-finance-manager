<template>
  <div class="admin-panel">
    <h2 class="admin-heading">Currencies & exchange rates</h2>

    <div v-if="error" class="status-message error-message">{{ error }}</div>

    <div class="form-container">
      <h3>Add a currency</h3>
      <div class="input-group">
        <label for="new-code">Currency code (e.g. USD):</label>
        <input id="new-code" v-model="newCurrency.code" type="text" placeholder="Code" />
      </div>
      <div class="input-group">
        <label for="new-rate">Value in EUR (rate):</label>
        <input id="new-rate" v-model.number="newCurrency.rateToEur" type="number" step="any" placeholder="e.g. 0.85" />
      </div>
      <button class="action-btn add-btn" @click="addCurrency">Add currency</button>
    </div>

    <hr />

    <h3>Currencies</h3>
    <div v-if="loading" class="status-message loading">Loading currencies…</div>
    <table v-else class="data-table">
      <thead>
        <tr>
          <th>Code</th>
          <th>Rate (1 unit = X EUR)</th>
          <th class="actions-column">Change rate</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="!currencies.length">
          <td colspan="3" class="text-center">No currencies yet</td>
        </tr>
        <tr v-for="c in currencies" :key="c.code">
          <td>{{ c.code }}</td>
          <td>
            <input v-if="c.editing" v-model.number="c.draftRate" type="number" step="any" class="edit-input" />
            <span v-else>{{ c.rateToEur }} EUR</span>
          </td>
          <td class="action-buttons-status">
            <button v-if="!c.editing" class="action-btn note-btn" @click="c.editing = true">Change rate</button>
            <button v-else class="action-btn save-btn" @click="updateRate(c)">Save</button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { api, errorMessage } from '@/api'
import type { ApiResponse, Currency } from '@/types'

/** A currency row with a draft value for the inline editor. */
interface CurrencyRow extends Currency {
  draftRate: number
  editing: boolean
}

const currencies = ref<CurrencyRow[]>([])
const loading = ref(false)
const error = ref<string | null>(null)
const newCurrency = ref<{ code: string; rateToEur: number | null }>({ code: '', rateToEur: 1 })

const loadCurrencies = async () => {
  loading.value = true
  error.value = null
  try {
    const res = await api.get<ApiResponse<Currency[]>>('/admin/currencies')
    currencies.value = (res.data.data ?? []).map((c) => ({ ...c, draftRate: c.rateToEur, editing: false }))
  } catch (err) {
    error.value = errorMessage(err, 'Could not load currencies.')
  } finally {
    loading.value = false
  }
}

const addCurrency = async () => {
  error.value = null
  if (!newCurrency.value.code || !newCurrency.value.rateToEur) {
    error.value = 'Enter a currency code and its rate.'
    return
  }
  try {
    await api.post('/admin/currencies', { code: newCurrency.value.code.toUpperCase(), rateToEur: newCurrency.value.rateToEur })
    newCurrency.value = { code: '', rateToEur: 1 }
    await loadCurrencies()
  } catch (err) {
    error.value = errorMessage(err, 'Adding the currency failed.')
  }
}

const updateRate = async (c: CurrencyRow) => {
  error.value = null
  try {
    await api.put('/admin/currencies', { code: c.code, rateToEur: c.draftRate })
    await loadCurrencies()
  } catch (err) {
    error.value = errorMessage(err, 'Changing the rate failed.')
  }
}

onMounted(loadCurrencies)
</script>

<style scoped>
.admin-panel {
  padding: 2rem;
  background-color: #f0f4f8;
  border-radius: 12px;
  min-height: calc(100vh - 80px);
  max-width: 900px;
  margin: 0 auto;
}

.admin-heading, h3 {
  font-size: 1.5rem;
  margin-bottom: 1.5rem;
  color: #2c3e50;
  border-bottom: 2px solid #ccc;
  padding-bottom: 0.5rem;
}

h3 {
  margin-top: 1.5rem;
  font-size: 1.2rem;
}

hr {
  margin: 2rem 0;
  border: 0;
  border-top: 1px solid #ddd;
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

.form-container {
  padding: 1.5rem;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 1.5rem;
}

.input-group {
  margin-bottom: 1rem;
  display: flex;
  flex-direction: column;
}

.input-group label {
  font-weight: 600;
  margin-bottom: 0.3rem;
  color: #34495e;
}

.input-group input {
  padding: 0.6rem;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 1rem;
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

.edit-input {
  padding: 0.4rem;
  border: 1px solid #42b983;
  border-radius: 4px;
  width: 100px;
}

.action-btn {
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 4px;
  color: white;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: background-color 0.2s ease;
}

.add-btn {
  background-color: #42b983;
}
.add-btn:hover {
  background-color: #2c8f6b;
}

.note-btn {
  background-color: #1e88e5;
}
.note-btn:hover {
  background-color: #1565c0;
}

.save-btn {
  background-color: #f39c12;
}
.save-btn:hover {
  background-color: #d38b10;
}

.text-center {
  text-align: center;
  font-style: italic;
  color: #888;
}

.actions-column {
  width: 150px;
  text-align: center;
}
</style>
