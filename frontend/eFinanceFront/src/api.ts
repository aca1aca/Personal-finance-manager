import axios from 'axios'
import { useAuthStore } from './stores/auth'

/** Axios instance for the backend API. Adds the JWT of the logged-in user to every request. */
export const api = axios.create({
  baseURL: 'http://localhost:9090/api',
})

api.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.user?.token) {
    config.headers.Authorization = `Bearer ${auth.user.token}`
  }
  return config
})

/** Returns the backend's message from a failed request, or the given fallback. */
export function errorMessage(err: unknown, fallback: string): string {
  if (axios.isAxiosError(err) && err.response?.data?.message) {
    return err.response.data.message
  }
  return fallback
}
