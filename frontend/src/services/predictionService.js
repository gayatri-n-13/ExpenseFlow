import api from './api'

export const predictionService = {
  async generate(userId) {
    const { data } = await api.post(`/predictions/user/${userId}`, {}, { timeout: 60000 })
    return data
  },
  async getLatest(userId) {
    const { data } = await api.get(`/predictions/user/${userId}`)
    return data
  }
}
