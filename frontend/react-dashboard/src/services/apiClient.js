import axios from 'axios'

/**
 * Axios instance pre-configured with base URL and JWT interceptor.
 * All API services should import this instead of raw axios.
 */
const apiClient = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
  timeout: 30000,
})

// Request interceptor — attach JWT token if present
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('codepulse_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// Response interceptor — handle 401 globally
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('codepulse_token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default apiClient
