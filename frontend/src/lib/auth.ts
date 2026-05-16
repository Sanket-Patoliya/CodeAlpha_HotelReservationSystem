import type { User } from '../store/useAuthStore'

export type AuthResponsePayload = {
  token: string
  user: {
    id: number
    name: string
    email: string
    role: string
  }
}

export function normalizeAuthUser(raw: AuthResponsePayload['user']): User {
  return {
    id: Number(raw.id),
    name: raw.name,
    email: raw.email,
    role: raw.role === 'ADMIN' ? 'ADMIN' : 'USER',
  }
}
