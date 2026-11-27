/** Shapes of the backend's JSON responses. */

export interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
  errors: unknown
}

export type TransactionType = 'INCOME' | 'EXPENSE'

export interface Wallet {
  id: number
  name: string
  currentBalance: number
  currency: string
  owner: string
  savings: boolean
  createdDate: string
  archived: boolean
}

export interface Transaction {
  id: number
  name: string
  date: string
  transfer: boolean
  walletName: string
  targetWalletName: string | null
  currency: string
  category: string
  amount: number
  type: TransactionType
  recurring: boolean
  frequency: string | null
}

export interface Category {
  id: number
  name: string
  type: TransactionType
  predefined: boolean
  global: boolean
}

export interface Currency {
  code: string
  rateToEur: number
}

export interface UserInfo {
  id: number
  email: string
  firstName: string
  lastName: string
  dateOfBirth: string
  blocked: boolean
  adminNote: string | null
  lastActive: string
}

export interface SavingsGoal {
  id: number
  targetAmount: number
  deadline: string
  walletId: number
  walletName: string
  currency: string
  currentBalance: number
  archived: boolean
}

export interface Page<T> {
  content: T[]
  totalPages: number
  totalElements: number
  number: number
}

/** Formats a number with two decimals (and an optional currency code). */
export function formatMoney(amount: number, currency = ''): string {
  const text = new Intl.NumberFormat('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(amount)
  return currency ? `${text} ${currency}` : text
}

/** Formats an ISO date (YYYY-MM-DD) as e.g. "Nov 27, 2026". */
export function formatDate(iso: string | null | undefined): string {
  if (!iso) return '–'
  const d = new Date(iso.length === 10 ? iso + 'T00:00:00' : iso)
  return isNaN(d.getTime()) ? iso : d.toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' })
}

/** Today's date as YYYY-MM-DD in local time. */
export function todayIso(offsetDays = 0): string {
  const d = new Date()
  d.setDate(d.getDate() + offsetDays)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}
