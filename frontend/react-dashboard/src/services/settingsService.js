import apiClient from './apiClient'

/**
 * Settings Service — manages AI provider configuration per user.
 */
export const settingsService = {

  /**
   * Fetch current user's AI settings.
   * Note: API key is never returned — only a boolean `aiApiKeySet`.
   */
  getSettings: async () => {
    const response = await apiClient.get('/settings')
    return response.data.data
  },

  /**
   * Update settings (partial — only provided fields are changed).
   */
  updateSettings: async (payload) => {
    const response = await apiClient.patch('/settings', payload)
    return response.data.data
  },
}
