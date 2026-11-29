import { useState, useCallback, type ReactNode } from 'react'
import type { Page, Theme } from '@/types'
import { AppContext } from './appContext'

export function AppProvider({ children }: { children: ReactNode }) {
  const [page, setPage] = useState<Page>('Home')
  const [theme, setThemeState] = useState<Theme>(() => {
    try {
      return (localStorage.getItem('campus-theme') as Theme) || 'dark'
    } catch {
      return 'dark'
    }
  })
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false)
  const [commandOpen, setCommandOpen] = useState(false)
  const [drawerOpen, setDrawerOpen] = useState(true)
  const [mobileOpen, setMobileOpen] = useState(false)
  const [selectedStudentId, setSelectedStudentId] = useState<string | null>(null)

  const setTheme = useCallback((t: Theme) => {
    setThemeState(t)
    try { localStorage.setItem('campus-theme', t) } catch { /* noop */ }
    const root = document.documentElement
    root.classList.remove('light', 'dark')
    if (t === 'system') {
      root.classList.add(window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light')
    } else {
      root.classList.add(t)
    }
  }, [])

  const navigate = useCallback((p: Page) => {
    setPage(p)
    setMobileOpen(false)
  }, [])

  const toggleSidebar = useCallback(() => setSidebarCollapsed(prev => !prev), [])

  // Apply initial theme
  useState(() => {
    const root = document.documentElement
    root.classList.remove('light', 'dark')
    if (theme === 'system') {
      root.classList.add(window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light')
    } else {
      root.classList.add(theme)
    }
  })

  return (
    <AppContext.Provider value={{
      page, theme, sidebarCollapsed, commandOpen, drawerOpen, mobileOpen, selectedStudentId,
      setPage, setTheme, toggleSidebar, setCommandOpen, setDrawerOpen, setMobileOpen, setSelectedStudentId, navigate,
    }}>
      {children}
    </AppContext.Provider>
  )
}
