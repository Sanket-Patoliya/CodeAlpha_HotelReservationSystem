import axios from 'axios'

const apiBaseURL = import.meta.env.DEV
  ? '/api'
  : (import.meta.env.VITE_API_BASE_URL ?? '/api')

export const apiClient = axios.create({
  baseURL: apiBaseURL,
  headers: {
    'Content-Type': 'application/json',
  },
})

let authToken = null
let onUnauthorized = null

export function setAuthToken(token) {
  authToken = token
}

export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler
}

apiClient.interceptors.request.use(
  (config) => {
    if (authToken) {
      config.headers.Authorization = `Bearer ${authToken}`
    }
    return config
  },
  (error) => Promise.reject(error),
)

function unwrapPayload(data, keepPagination) {
  if (!data || typeof data !== 'object' || !('success' in data) || !('data' in data)) {
    return data
  }
  const payload = data.data
  if (
    !keepPagination &&
    payload &&
    typeof payload === 'object' &&
    Array.isArray(payload.content)
  ) {
    return payload.content
  }
  return payload
}

apiClient.interceptors.response.use(
  (response) => {
    const keepPagination = response.config.keepPagination === true
    return {
      ...response,
      data: unwrapPayload(response.data, keepPagination),
    }
  },
  (error) => {
    const status = error.response?.status
    const url = error.config?.url ?? ''
    if (status === 401 && !url.includes('/auth/')) {
      onUnauthorized?.()
    }
    return Promise.reject(error)
  },
)

export default apiClient
