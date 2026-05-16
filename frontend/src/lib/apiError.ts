import { isAxiosError } from 'axios'

export function getApiErrorMessage(error: unknown, fallback: string): string {
  if (!isAxiosError(error)) {
    return error instanceof Error ? error.message : fallback
  }

  const data = error.response?.data

  if (!data) {
    if (error.code === 'ERR_NETWORK') {
      return 'Cannot reach the server. Start the backend on port 8080, then restart the frontend dev server.'
    }
    if (error.message?.toLowerCase().includes('cors')) {
      return 'Connection blocked (CORS). Restart the frontend with npm run dev and open http://localhost:5173'
    }
    return fallback
  }

  if (typeof data === 'string') {
    return data
  }

  if (typeof data === 'object' && data !== null) {
    const body = data as Record<string, unknown>

    if (typeof body.message === 'string' && body.message) {
      return body.message
    }

    // Spring validation errors: { email: "...", password: "..." }
    const fieldMessages = Object.values(body).filter((v) => typeof v === 'string') as string[]
    if (fieldMessages.length > 0) {
      return fieldMessages.join('. ')
    }
  }

  return fallback
}
