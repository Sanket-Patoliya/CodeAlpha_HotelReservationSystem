import axios from 'axios'
import { useAuthStore } from '../store/useAuthStore'

// In dev, always use Vite proxy (/api → localhost:8080) to avoid CORS.
const apiBaseURL = import.meta.env.DEV
  ? '/api'
  : (import.meta.env.VITE_API_BASE_URL ?? '/api')

export const api = axios.create({
  baseURL: apiBaseURL,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Request interceptor to add token
api.interceptors.request.use(
  (config) => {
    const token = useAuthStore.getState().token
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  (response) => {
    if (response.data && typeof response.data === 'object' && 'success' in response.data && 'data' in response.data) {
      const dataPayload = response.data.data;
      if (dataPayload && typeof dataPayload === 'object' && 'content' in dataPayload && Array.isArray((dataPayload as any).content)) {
        return {
          ...response,
          data: (dataPayload as any).content
        };
      }
      return {
        ...response,
        data: dataPayload
      };
    }
    return response;
  },
  (error) => {
    if (error.response?.status === 401 && !error.config?.url?.includes('/auth/')) {
      useAuthStore.getState().logout()
    }
    return Promise.reject(error)
  }
)
