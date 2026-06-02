import apiClient from './apiClient'

/**
 * Streak Service — talks to /api/streak/** endpoints.
 */
export const streakService = {

  /**
   * Get the current user's streak data.
   */
  getCurrentStreak: async () => {
    const response = await apiClient.get('/streak/current')
    return response.data.data
  },
}
