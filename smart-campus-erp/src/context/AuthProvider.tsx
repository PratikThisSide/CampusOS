import { useState, useCallback, useEffect, type ReactNode } from 'react'
import { api, type AuthResponse } from '@/api/client'
import type { UserRole } from '@/types'
import { AuthContext } from './authContext'
import type { AuthContextValue, AuthState } from './authContext'

const noLoginDemoState: AuthContextValue = {
  user: { username: 'local-demo-admin', role: 'ADMIN', enabled: true },
  isAuthenticated: true,
  mustChangePassword: false,
  requiresMfaSetup: false,
  isLoading: false,
  error: null,
  login: async () => { throw new Error('Sign-in is disabled in the local demo.') },
  completeMfaSetup: () => undefined,
  changePassword: async () => { throw new Error('Password management is disabled in the local demo.') },
  logout: async () => undefined,
  clearError: () => undefined,
}

export function NoLoginDemoProvider({ children }: { children: ReactNode }) {
  return <AuthContext.Provider value={noLoginDemoState}>{children}</AuthContext.Provider>
}

function mapRole(backendRole: string): UserRole | null {
  const map: Record<string, UserRole> = {
    STUDENT: 'STUDENT',
    FACULTY: 'FACULTY',
    HOD: 'HOD',
    ADMIN: 'ADMIN',
    PRINCIPAL: 'PRINCIPAL',
  }
  return map[backendRole] ?? null
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [state, setState] = useState<AuthState>({
    user: null,
    isAuthenticated: false,
    mustChangePassword: false,
    requiresMfaSetup: false,
    isLoading: true,
    error: null,
  })

  const handleUnauthorized = useCallback(() => {
    api.clearTokens()
    setState({ user: null, isAuthenticated: false, mustChangePassword: false, requiresMfaSetup: false, isLoading: false, error: null })
  }, [])

  useEffect(() => {
    api.setOnUnauthorized(handleUnauthorized)

    const initAuth = async () => {
      try {
        const me = await api.getMe()
        const role = mapRole(me.role)
        if (!role) throw new Error('Your account role is not recognized. Contact your campus administrator.')
        setState({
          user: { username: me.username, role, enabled: me.enabled },
          isAuthenticated: true,
          mustChangePassword: me.mustChangePassword,
          requiresMfaSetup: me.requiresMfaSetup,
          isLoading: false,
          error: null,
        })
      } catch {
        api.clearTokens()
        setState({ user: null, isAuthenticated: false, mustChangePassword: false, requiresMfaSetup: false, isLoading: false, error: null })
      }
    }
    initAuth()
  }, [handleUnauthorized])

  const login = useCallback(async (username: string, password: string, mfaCode?: string) => {
    setState(prev => ({ ...prev, error: null }))
    try {
      const response: AuthResponse = await api.login(username, password, mfaCode)
      const role = mapRole(response.role)
      if (!role) {
        api.clearTokens()
        throw new Error('Your account role is not recognized. Contact your campus administrator.')
      }
      api.setTokens(response.accessToken, response.refreshToken)
      setState({
        user: { username: response.username, role, enabled: true },
        isAuthenticated: true,
        mustChangePassword: response.requiresPasswordChange,
        requiresMfaSetup: response.requiresMfaSetup,
        isLoading: false,
        error: null,
      })
    } catch (err: unknown) {
      const message = err && typeof err === 'object' && 'message' in err
        ? String((err as { message: unknown }).message)
        : 'Login failed'
      setState(prev => ({ ...prev, error: message, isLoading: false }))
      throw err
    }
  }, [])

  const changePassword = useCallback(async (currentPassword: string, newPassword: string) => {
    await api.changePassword(currentPassword, newPassword)
    setState(previous => ({ ...previous, mustChangePassword: false, error: null }))
  }, [])

  const completeMfaSetup = useCallback(() => {
    setState(previous => ({ ...previous, requiresMfaSetup: false, error: null }))
  }, [])

  const logout = useCallback(async () => {
    try { await api.logout() } catch { api.clearTokens() }
    setState({ user: null, isAuthenticated: false, mustChangePassword: false, requiresMfaSetup: false, isLoading: false, error: null })
  }, [])

  const clearError = useCallback(() => {
    setState(prev => ({ ...prev, error: null }))
  }, [])

  return (
    <AuthContext.Provider value={{ ...state, login, completeMfaSetup, changePassword, logout, clearError }}>
      {children}
    </AuthContext.Provider>
  )
}
