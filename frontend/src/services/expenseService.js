import api from './api'
export const expenseService = {
  async listForUser(userId) { const { data } = await api.get(`/expenses/user/${userId}`); return data },
  async create(expense) { const { data } = await api.post('/expenses', expense); return data },
}
