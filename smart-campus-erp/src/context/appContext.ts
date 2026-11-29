import { createContext, useContext } from 'react'
import type { Page, Theme } from '@/types'

interface AppState {
  page: Page
  theme: Theme
  sidebarCollapsed: boolean
  commandOpen: boolean
  drawerOpen: boolean
  mobileOpen: boolean
  selectedStudentId: string | null
}

interface AppContextValue extends AppState {
  setPage: (p: Page) => void
  setTheme: (t: Theme) => void
  toggleSidebar: () => void
  setCommandOpen: (o: boolean) => void
  setDrawerOpen: (o: boolean) => void
  setMobileOpen: (o: boolean) => void
  setSelectedStudentId: (id: string | null) => void
  navigate: (p: Page) => void
}

export const AppContext = createContext<AppContextValue | null>(null)

export function useApp() {
  const ctx = useContext(AppContext)
  if (!ctx) throw new Error('useApp must be used within AppProvider')
  return ctx
}
