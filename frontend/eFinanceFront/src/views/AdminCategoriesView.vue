<template>
  <div class="admin-categories">
    <h1 class="heading">Category management</h1>
    <p class="subtitle">
      Predefined categories are available to every user. A removed category is no longer offered,
      but existing transactions keep it.
    </p>

    <div v-if="error" class="error-message">{{ error }}</div>

    <form class="add-form" @submit.prevent="add">
      <input v-model="newCategory.name" placeholder="New category name" required />
      <select v-model="newCategory.type" required>
        <option disabled value="">Type</option>
        <option value="EXPENSE">Expense</option>
        <option value="INCOME">Income</option>
      </select>
      <button type="submit" :disabled="saving">Add</button>
    </form>
    <p v-if="message" class="success-message">{{ message }}</p>

    <p v-if="loading" class="muted">Loading…</p>

    <template v-else>
      <section class="panel">
        <h2>Active predefined categories <span class="count">{{ active.length }}</span></h2>
        <p v-if="active.length === 0" class="muted">No predefined categories.</p>
        <table v-else class="data-table">
          <thead>
            <tr><th>Name</th><th>Type</th><th class="num">Transactions</th><th></th></tr>
          </thead>
          <tbody>
            <tr v-for="c in active" :key="c.id">
              <td>{{ c.name }}</td>
              <td><span :class="['tip-badge', c.type === 'INCOME' ? 'tip-in' : 'tip-out']">{{ typeLabel(c.type) }}</span></td>
              <td class="num">{{ transactionCount(c.name) }}</td>
              <td class="actions"><button type="button" class="link-button danger" @click="remove(c)">Remove</button></td>
            </tr>
          </tbody>
        </table>
      </section>

      <section v-if="removed.length > 0" class="panel">
        <h2>Removed categories <span class="count">{{ removed.length }}</span></h2>
        <table class="data-table">
          <thead>
            <tr><th>Name</th><th>Type</th><th></th></tr>
          </thead>
          <tbody>
            <tr v-for="c in removed" :key="c.id" class="removed">
              <td>{{ c.name }}</td>
              <td>{{ typeLabel(c.type) }}</td>
              <td class="actions"><button type="button" class="link-button" @click="restore(c)">Restore</button></td>
            </tr>
          </tbody>
        </table>
      </section>

      <p class="muted small">Users' own categories in the system: {{ personalCount }}</p>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { api, errorMessage } from '@/api'
import type { ApiResponse, Category } from '@/types'

interface CategoryUsage {
  categoryName: string
  transactionCount: number
}

const categories = ref<Category[]>([])
const usage = ref<CategoryUsage[]>([])
const loading = ref(true)
const saving = ref(false)
const error = ref<string | null>(null)
const message = ref<string | null>(null)
const newCategory = ref({ name: '', type: '' })

const byName = (a: Category, b: Category) => a.name.localeCompare(b.name)
const active = computed(() => categories.value.filter((c) => c.global && c.predefined).sort(byName))
const removed = computed(() => categories.value.filter((c) => c.global && !c.predefined).sort(byName))
const personalCount = computed(() => categories.value.filter((c) => !c.global).length)

const typeLabel = (type: string) => (type === 'INCOME' ? 'Income' : 'Expense')
const transactionCount = (name: string) => usage.value.find((u) => u.categoryName === name)?.transactionCount ?? 0

const load = async () => {
  error.value = null
  try {
    const [categoryRes, usageRes] = await Promise.all([
      api.get<ApiResponse<Category[]>>('/admin/categories'),
      api.get<ApiResponse<CategoryUsage[]>>('/admin/categories/usage'),
    ])
    categories.value = categoryRes.data.data ?? []
    usage.value = usageRes.data.data ?? []
  } catch (err) {
    error.value = errorMessage(err, 'Could not load categories.')
  } finally {
    loading.value = false
  }
}

const saveCategory = async (name: string, type: string): Promise<boolean> => {
  saving.value = true
  error.value = null
  message.value = null
  try {
    const res = await api.post<ApiResponse<null>>('/admin/categories', { name, type })
    message.value = res.data.message
    await load()
    return true
  } catch (err) {
    error.value = errorMessage(err, 'Adding the category failed.')
    return false
  } finally {
    saving.value = false
  }
}

const add = async () => {
  if (await saveCategory(newCategory.value.name.trim(), newCategory.value.type)) {
    newCategory.value = { name: '', type: '' }
  }
}

const restore = (c: Category) => saveCategory(c.name, c.type)

const remove = async (c: Category) => {
  if (!confirm(`Remove the predefined category "${c.name}"?`)) return
  error.value = null
  message.value = null
  try {
    await api.put(`/admin/categories/${c.id}/remove`)
    message.value = `The category "${c.name}" was removed.`
    await load()
  } catch (err) {
    error.value = errorMessage(err, 'Removing the category failed.')
  }
}

onMounted(load)
</script>

<style scoped>
.admin-categories {
  padding: 2rem;
  width: 100%;
  max-width: 850px;
  margin: auto;
  align-self: flex-start;
}

.heading {
  font-size: 2rem;
  font-weight: 600;
  margin-bottom: 0.5rem;
  text-align: center;
}

.subtitle {
  text-align: center;
  color: #666;
  margin-bottom: 1.5rem;
}

.add-form {
  display: flex;
  gap: 0.75rem;
  flex-wrap: wrap;
  background: white;
  padding: 1rem;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 1rem;
}

.add-form input {
  flex: 1;
  min-width: 200px;
}

.add-form input,
.add-form select {
  padding: 0.65rem 0.75rem;
  border-radius: 8px;
  border: 1px solid #ccc;
  font-size: 0.95rem;
}

.add-form button {
  padding: 0.65rem 1.4rem;
  border: none;
  border-radius: 8px;
  background: #3399ff;
  color: white;
  font-size: 0.95rem;
  cursor: pointer;
}

.add-form button:disabled {
  background: #aaa;
}

.panel {
  background: white;
  padding: 1.25rem;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 1rem;
}

.panel h2 {
  font-size: 1.1rem;
  font-weight: 600;
  margin-bottom: 0.75rem;
}

.count {
  font-size: 0.8rem;
  background: #d6ecff;
  color: #1d5f9e;
  padding: 0.1rem 0.5rem;
  border-radius: 10px;
  margin-left: 0.4rem;
}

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

.actions {
  text-align: right !important;
}

.removed td {
  color: #888;
}

.tip-badge {
  padding: 0.15rem 0.6rem;
  border-radius: 12px;
  font-size: 0.75rem;
  font-weight: 700;
}

.tip-in {
  background: #d1fae5;
  color: #065f46;
}

.tip-out {
  background: #fee2e2;
  color: #991b1b;
}

.link-button {
  background: none;
  border: none;
  color: #3399ff;
  cursor: pointer;
  font-size: 0.9rem;
}

.link-button.danger {
  color: #b3261e;
}

.muted {
  color: #777;
  text-align: center;
  padding: 0.5rem;
}

.small {
  font-size: 0.85rem;
}

.error-message,
.success-message {
  padding: 0.6rem;
  border-radius: 8px;
  text-align: center;
  margin-bottom: 1rem;
}

.error-message {
  background: #fdecec;
  color: #b3261e;
}

.success-message {
  background: #e6f7ef;
  color: #1f7a52;
}
</style>
