import apiClient from './apiClient'

/**
 * Auth Service — handles registration, login, and profile fetch.
 */
export const authService = {

  /**
   * Register a new user account.
   */
  register: async (username, email, password, fullName) => {
    const response = await apiClient.post('/auth/register', {
      username,
      email,
      password,
      fullName,
    })
    return response.data.data
  },

  /**
   * Login with email and password. Returns { token, user }.
   */
  login: async (email, password) => {
    const response = await apiClient.post('/auth/login', { email, password })
    return response.data.data
  },

  /**
   * Fetch the authenticated user's profile.
   */
  getProfile: async () => {
    const response = await apiClient.get('/auth/profile')
    return response.data.data
  },

}
