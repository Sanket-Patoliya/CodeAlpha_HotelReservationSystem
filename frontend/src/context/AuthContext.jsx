import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { setAuthToken, setUnauthorizedHandler } from '../services/apiClient'
import { normalizeAuthUser } from '../utils/auth'

const STORAGE_KEY = 'auth-storage'

function readStoredAuth() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return { user: null, token: null }
    const parsed = JSON.parse(raw)
    return {
      user: parsed?.state?.user ?? null,
      token: parsed?.state?.token ?? null,
    }
  } catch {
    return { user: null, token: null }
  }
}

function writeStoredAuth(user, token) {
  localStorage.setItem(
    STORAGE_KEY,
    JSON.stringify({ state: { user, token }, version: 0 }),
  )
}

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const navigate = useNavigate()
  const [user, setUser] = useState(() => readStoredAuth().user)
  const [token, setToken] = useState(() => readStoredAuth().token)

  const logout = useCallback(() => {
    setUser(null)
    setToken(null)
    localStorage.removeItem(STORAGE_KEY)
    setAuthToken(null)
  }, [])

  const setAuth = useCallback((nextUser, nextToken) => {
    const normalized = normalizeAuthUser(nextUser)
    setUser(normalized)
    setToken(nextToken)
    writeStoredAuth(normalized, nextToken)
    setAuthToken(nextToken)
  }, [])

  const isAuthenticated = useCallback(() => Boolean(token), [token])

  useEffect(() => {
    setAuthToken(token)
  }, [token])

  useEffect(() => {
    setUnauthorizedHandler(() => {
      logout()
      navigate('/login', { replace: true })
    })
    return () => setUnauthorizedHandler(null)
  }, [logout, navigate])

  const value = useMemo(
    () => ({
      user,
      token,
      setAuth,
      logout,
      isAuthenticated,
    }),
    [user, token, setAuth, logout, isAuthenticated],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) {
    throw new Error('useAuth must be used within AuthProvider')
  }
  return ctx
}
