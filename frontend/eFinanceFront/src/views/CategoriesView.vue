<template>
  <div class="category-view">
    <h1 class="heading">Your categories</h1>
    <p v-if="error" class="error-message">{{ error }}</p>

    <div class="category-list">
      <div v-for="category in categories" :key="category.id" class="category-card">
        <div class="category-type">{{ category.type === 'INCOME' ? 'Income' : 'Expense' }}</div>
        <div class="category-name">{{ category.name }}</div>
        <div v-if="category.global" class="category-badge">Predefined</div>
      </div>
    </div>

    <div class="add-button-wrapper">
      <button class="add-button" @click="openForm">＋ Add category</button>
    </div>

    <div v-if="showForm" class="modal-overlay" @click.self="showForm = false">
      <div class="modal-form">
        <h2>New category</h2>
        <form @submit.prevent="submitCategory">
          <input v-model="newCategory.name" placeholder="Category name" required />
          <select v-model="newCategory.type" required>
            <option disabled value="">Choose a type</option>
            <option value="INCOME">Income</option>
            <option value="EXPENSE">Expense</option>
          </select>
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
import type { ApiResponse, Category } from '@/types'

const categories = ref<Category[]>([])
const showForm = ref(false)
const newCategory = ref({ name: '', type: '' })
const error = ref<string | null>(null)
const formError = ref<string | null>(null)

const fetchCategories = async () => {
  try {
    const res = await api.get<ApiResponse<Category[]>>('/user/categories')
    categories.value = res.data.data ?? []
  } catch (err) {
    error.value = errorMessage(err, 'Could not load categories.')
  }
}

const openForm = () => {
  formError.value = null
  newCategory.value = { name: '', type: '' }
  showForm.value = true
}

const submitCategory = async () => {
  formError.value = null
  try {
    await api.post('/user/categories', newCategory.value)
    showForm.value = false
    await fetchCategories()
  } catch (err) {
    formError.value = errorMessage(err, 'Adding the category failed.')
  }
}

onMounted(fetchCategories)
</script>

<style scoped>
.category-view {
  padding: 2rem;
  max-width: 800px;
  margin: auto;
}

.heading {
  font-size: 2rem;
  font-weight: 600;
  margin-bottom: 1.5rem;
  text-align: center;
}

.category-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 1rem;
}

.category-card {
  background-color: #d6ecff;
  padding: 1rem;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.category-type {
  font-weight: 600;
  color: #3399ff;
}

.category-name {
  font-size: 1.1rem;
}


.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-form {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  padding: 2rem;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  width: 90%;
  max-width: 420px;
  display: flex;
  flex-direction: column;
  gap: 1rem;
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
}

.modal-form button[type="button"] {
  background-color: #ccc;
  color: #333;
}

.add-button-wrapper {
  margin-top: 2rem;
  display: flex;
  justify-content: center;
}

.add-button {
  background-color: #3399ff;
  color: white;
  border: none;
  border-radius: 12px;
  padding: 0.75rem 1.5rem;
  font-size: 1rem;
  cursor: pointer;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.1);
  transition: background-color 0.2s ease;
}

.add-button:hover {
  background-color: #267acc;
}

</style>
