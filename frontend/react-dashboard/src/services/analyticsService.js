import apiClient from './apiClient'

export const analyticsService = {
  getAnalytics: async (days = 7) => {
    const response = await apiClient.get('/analytics', { params: { days } })
    return response.data.data
  },
}
