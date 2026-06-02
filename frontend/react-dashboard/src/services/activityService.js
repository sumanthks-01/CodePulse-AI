import apiClient from './apiClient'

/**
 * Activity Service — talks to /api/activity/** endpoints.
 */
export const activityService = {

  /**
   * Get today's activity summary for the dashboard.
   */
  getTodaySummary: async () => {
    const response = await apiClient.get('/activity/today')
    return response.data.data
  },

  /**
   * Get paginated activity history.
   */
  getHistory: async (page = 0, size = 20) => {
    const response = await apiClient.get('/activity/history', { params: { page, size } })
    return response.data.data
  },

  /**
   * Record a manual activity event (for testing purposes).
   */
  recordEvent: async (eventType, language, projectName) => {
    const response = await apiClient.post('/activity/event', { eventType, language, projectName })
    return response.data
  },
}
