import { memo } from 'react'
import { Search, Menu, Sun, Moon, LogOut, Shield } from 'lucide-react'
import { useApp } from '@/context/appContext'
import { useAuth } from '@/context/authContext'
import { NotificationBell } from '@/components/notifications/NotificationBell'

export const Header = memo(function Header() {
  const { setCommandOpen, theme, setTheme, setMobileOpen } = useApp()
  const { user, logout } = useAuth()

  const roleLabel = user?.role === 'ADMIN' ? 'Administrator'
    : user?.role === 'FACULTY' ? 'Faculty'
    : user?.role === 'STUDENT' ? 'Student'
    : user?.role === 'HOD' ? 'HOD'
    : user?.role === 'PRINCIPAL' ? 'Principal'
    : 'User'

  const roleColorClass = user?.role === 'ADMIN' ? 'bg-indigo-500/15 text-indigo-300 border-indigo-500/30'
    : user?.role === 'FACULTY' ? 'bg-emerald-500/15 text-emerald-300 border-emerald-500/30'
    : user?.role === 'STUDENT' ? 'bg-amber-500/15 text-amber-300 border-amber-500/30'
    : 'bg-slate-800 text-slate-300 border-slate-700'

  const initials = user?.username ? user.username.substring(0, 2).toUpperCase() : 'CO'

  return (
    <header className="app-header" style={{ marginLeft: 0 }}>
      <button className="icon-btn md:hidden" onClick={() => setMobileOpen(true)}>
        <Menu size={18} />
      </button>

      <button className="search-trigger" onClick={() => setCommandOpen(true)}>
        <Search size={16} />
        <span>Ask CampusOS anything...</span>
        <kbd>⌘K</kbd>
      </button>

      <div className="header-actions">
        {/* Authoritative Server Role Badge (Read-Only) */}
        <div className={`hidden sm:flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-semibold border ${roleColorClass}`}>
          <Shield size={13} className="shrink-0" />
          <span>{roleLabel}</span>
        </div>

        <button
          className="icon-btn"
          onClick={() => setTheme(theme === 'dark' ? 'light' : 'dark')}
          aria-label="Toggle theme"
          title="Toggle Theme"
        >
          {theme === 'dark' ? <Sun size={17} /> : <Moon size={17} />}
        </button>

        <NotificationBell />

        <div className="flex items-center gap-2 pl-1 border-l border-slate-800">
          <div className="avatar font-bold" title={user?.username}>{initials}</div>
          <button
            className="icon-btn text-slate-400 hover:text-rose-400 transition"
            onClick={logout}
            title="Log Out"
          >
            <LogOut size={16} />
          </button>
        </div>
      </div>
    </header>
  )
})
