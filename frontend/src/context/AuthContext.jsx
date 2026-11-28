import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { authService } from '../services/authService'

const AuthContext = createContext(null)
const savedUser = () => { try { return JSON.parse(localStorage.getItem('expenseflow_user')) } catch { return null } }
export function AuthProvider({ children }) {
  const [user, setUser] = useState(savedUser)
  const [token, setToken] = useState(() => localStorage.getItem('expenseflow_token'))
  useEffect(() => { const reset = () => { setUser(null); setToken(null) }; window.addEventListener('expenseflow:unauthorized', reset); return () => window.removeEventListener('expenseflow:unauthorized', reset) }, [])
  const value = useMemo(() => ({ user, token, async login(username, password) { const result = await authService.login({ username, password }); if (!result?.token || result.userId == null) throw new Error('The login response is missing a token or user ID.'); const next = { userId: result.userId, username: result.username || username }; localStorage.setItem('expenseflow_token', result.token); localStorage.setItem('expenseflow_user', JSON.stringify(next)); setToken(result.token); setUser(next) }, async register(username, password, email) { return authService.register({ username, password, email }) }, logout() { localStorage.removeItem('expenseflow_token'); localStorage.removeItem('expenseflow_user'); setToken(null); setUser(null) } }), [user, token])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
export const useAuth = () => useContext(AuthContext)
