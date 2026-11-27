<script setup lang="ts">
import { formatDate, formatMoney, type Transaction } from '@/types'

defineProps<{ transactions: Transaction[] }>()

// Expenses are already negative; income gets a "+" sign.
const formatAmount = (t: Transaction) => `${t.amount > 0 ? '+' : ''}${formatMoney(t.amount, t.currency)}`
</script>

<template>
  <div class="transaction-table-wrapper">
    <table class="data-table">
      <thead>
        <tr>
          <th>Date</th>
          <th>Amount</th>
          <th>Name</th>
          <th>Category</th>
          <th>Type</th>
          <th>From wallet</th>
          <th>To wallet</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="!transactions || transactions.length === 0">
          <td colspan="7" class="text-center">No transactions to show.</td>
        </tr>
        <tr v-for="t in transactions" :key="t.id">
          <td>{{ formatDate(t.date) }}</td>
          <td :class="t.type === 'INCOME' ? 'amount-in' : 'amount-out'">{{ formatAmount(t) }}</td>
          <td>{{ t.name }}</td>
          <td>{{ t.category }}</td>
          <td>
            <span :class="['tip-badge', t.transfer ? 'tip-transfer' : t.type === 'INCOME' ? 'tip-in' : 'tip-out']">
              {{ t.transfer ? 'Transfer' : t.type === 'INCOME' ? 'Income' : 'Expense' }}
            </span>
          </td>
          <td>{{ t.walletName }}</td>
          <td>
            <span v-if="t.transfer">{{ t.targetWalletName }}</span>
            <span v-else class="not-applicable">N/A</span>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<style scoped>
.transaction-table-wrapper {
  overflow-x: auto;
  border-radius: 8px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.05);
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  min-width: 700px; /* keeps the table readable on small screens */
}

.data-table th,
.data-table td {
  border-bottom: 1px solid #eee;
  padding: 0.75rem 1rem;
  text-align: left;
  font-size: 0.9rem;
}

.data-table th {
  background-color: #f3f4f6;
  color: #374151;
  font-weight: 600;
  white-space: nowrap;
}

.data-table tr:hover {
  background-color: #f9f9f9;
}

.text-center {
  text-align: center;
  font-style: italic;
  color: #6b7280;
  padding: 1.5rem 1rem !important;
}

.amount-in {
  color: #10b981; /* Green */
  font-weight: 600;
}

.amount-out {
  color: #ef4444; /* Red */
  font-weight: 600;
}

.tip-badge {
  padding: 0.2rem 0.6rem;
  border-radius: 12px;
  font-size: 0.75rem;
  font-weight: 700;
  white-space: nowrap;
}

.tip-in {
  background-color: #d1fae5;
  color: #065f46;
}

.tip-out {
  background-color: #fee2e2;
  color: #991b1b;
}

.tip-transfer {
  background-color: #e0f2fe;
  color: #0c4a6e;
}

.not-applicable {
  color: #9ca3af;
}
</style>
