import api from './api'
export const authService = {
  async login(credentials) { const { data } = await api.post('/auth/login', credentials); return data },
  async register(credentials) { const { data } = await api.post('/auth/register', credentials); return data },
  async getProfile(userId) { const { data } = await api.get(`/auth/profile/${userId}`); return data },
  async updateProfile(userId, changes) { const { data } = await api.put(`/auth/profile/${userId}`, changes); return data },
}
