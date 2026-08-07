export function normalizeAuthUser(raw) {
  return {
    id: Number(raw.id),
    name: raw.name,
    email: raw.email,
    role: raw.role === 'ADMIN' ? 'ADMIN' : 'USER',
  }
}
