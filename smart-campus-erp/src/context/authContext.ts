import { createContext, useContext } from 'react'
import type { UserRole } from '@/types'

export interface AuthState {
  user: { username: string; role: UserRole; enabled: boolean } | null
  isAuthenticated: boolean
  mustChangePassword: boolean
  requiresMfaSetup: boolean
  isLoading: boolean
  error: string | null
}

export interface AuthContextValue extends AuthState {
  login: (username: string, password: string, mfaCode?: string) => Promise<void>
  completeMfaSetup: () => void
  changePassword: (currentPassword: string, newPassword: string) => Promise<void>
  logout: () => Promise<void>
  clearError: () => void
}

export const AuthContext = createContext<AuthContextValue | null>(null)

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
