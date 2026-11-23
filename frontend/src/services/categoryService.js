import api from './api'
export const categoryService = {
  async list() { const { data } = await api.get('/categories'); return data },
  async get(id) { const { data } = await api.get(`/categories/${id}`); return data },
  async create(category) { const { data } = await api.post('/categories', category); return data },
}
