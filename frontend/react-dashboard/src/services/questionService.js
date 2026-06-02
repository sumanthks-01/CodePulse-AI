import apiClient from './apiClient'

export const questionService = {
  generate: async ({ difficulty, topic, language }) => {
    const response = await apiClient.post('/questions/generate', { difficulty, topic, language })
    return response.data.data
  },

  list: async ({ status, difficulty, page = 0, size = 20 } = {}) => {
    const response = await apiClient.get('/questions', { params: { status, difficulty, page, size } })
    return response.data.data
  },

  get: async (id) => {
    const response = await apiClient.get(`/questions/${id}`)
    return response.data.data
  },

  update: async (id, payload) => {
    const response = await apiClient.patch(`/questions/${id}`, payload)
    return response.data.data
  },
}
