import axios from 'axios'

const localApiFallback = import.meta.env.DEV ? 'http://localhost:8080' : ''
const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL || localApiFallback, headers: { 'Content-Type': 'application/json' }, timeout: 12000 })
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('expenseflow_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})
api.interceptors.response.use((response) => response, (error) => {
  if (error.response?.status === 401 && !error.config?.url?.startsWith('/auth/')) {
    localStorage.removeItem('expenseflow_token'); localStorage.removeItem('expenseflow_user')
    window.dispatchEvent(new Event('expenseflow:unauthorized'))
  }
  return Promise.reject(error)
})
export function messageFromError(error) {
  const data = error?.response?.data
  return (typeof data === 'string' ? data : data?.message || data?.error) || (error?.code === 'ECONNABORTED' ? 'The service took too long to respond.' : 'Could not connect to ExpenseFlow services. Check that the backend is running.')
}
export default api
