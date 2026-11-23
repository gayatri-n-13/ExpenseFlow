import api from './api'
export const reportService = {
  async generate(userId) { const { data } = await api.post(`/reports/generate/${userId}`); return data },
  async getForUser(userId) { const { data } = await api.get(`/reports/user/${userId}`); return data },
}
