import axios from 'axios'

const apiClient = axios.create({
  baseURL: '',
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 30000,
})

// Response interceptor for error handling
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const message = error.response?.data?.error
      || error.response?.data?.message
      || error.message
      || 'An unexpected error occurred'
    return Promise.reject(new Error(message))
  }
)

// ─── OAuth / Auth ─────────────────────────────────────────────────────────────

export const authService = {
  /** Redirect user to Salesforce login */
  login: () => {
    window.location.href = 'http://localhost:9090/oauth/authorize'
  },

  /** Get current auth status */
  getStatus: async () => {
    const { data } = await apiClient.get('/oauth/status')
    return data.data
  },

  /** Logout */
  logout: async () => {
    const { data } = await apiClient.post('/oauth/logout')
    return data
  },
}

// ─── Validation Rules ─────────────────────────────────────────────────────────

export const rulesService = {
  /** Fetch all Account validation rules */
  getAll: async () => {
    const { data } = await apiClient.get('/api/rules')
    return data.data
  },

  /** Enable a single rule */
  enable: async (ruleId) => {
    const { data } = await apiClient.put(`/api/rules/${ruleId}/enable`)
    return data.data
  },

  /** Disable a single rule */
  disable: async (ruleId) => {
    const { data } = await apiClient.put(`/api/rules/${ruleId}/disable`)
    return data.data
  },

  /** Enable all rules */
  enableAll: async () => {
    const { data } = await apiClient.put('/api/rules/toggle-all', { active: true })
    return data.data
  },

  /** Disable all rules */
  disableAll: async () => {
    const { data } = await apiClient.put('/api/rules/toggle-all', { active: false })
    return data.data
  },

  /** Toggle a batch of specific rules */
  toggleBatch: async (ruleIds, active) => {
    const { data } = await apiClient.put('/api/rules/toggle-batch', { ruleIds, active })
    return data.data
  },

  /** Deploy current rule states to Salesforce via Metadata API */
  deploy: async (rules = null) => {
    const { data } = await apiClient.post('/api/rules/deploy', rules)
    return data.data
  },
}

export default apiClient
