import { memo } from 'react'
import {
  LayoutDashboard, BrainCircuit, Users, BookOpen, Activity,
  ClipboardList, CalendarDays, Target, GraduationCap, WalletCards,
  FileText, BriefcaseBusiness, Sparkles, Bot,
  SlidersHorizontal, AlertTriangle, Network, Bell, ShieldCheck,
  Settings, ChevronLeft, ChevronRight, X, TrendingUp, HeartHandshake, UserCheck
} from 'lucide-react'
import { useApp } from '@/context/appContext'
import { useAuth } from '@/context/authContext'
import type { Page } from '@/types'

type NavItem = [string, React.ComponentType<{ size?: number }>, Page, string[]?]
type NavSection = [string, NavItem[]]

// Institutional / Administrative Staff Navigation
const navigation: NavSection[] = [
  ['OVERVIEW', [
    ['Home', LayoutDashboard, 'Home', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
    ['Campus Intelligence', BrainCircuit, 'Campus Intelligence', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
  ]],
  ['ACADEMIC', [
    ['Students', Users, 'Students', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
    ['Courses', BookOpen, 'Courses', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
    ['Attendance', Activity, 'Attendance', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
    ['Examinations', ClipboardList, 'Examinations', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
    ['Timetable', CalendarDays, 'Timetable', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
    ['Results', Target, 'Results', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
  ]],
  ['ADMINISTRATION', [
    ['Faculty', GraduationCap, 'Faculty', ['ADMIN', 'PRINCIPAL', 'HOD']],
    ['Fees', WalletCards, 'Fees', ['ADMIN', 'PRINCIPAL', 'HOD']],
    ['Documents', FileText, 'Documents', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
  ]],
  ['CAREER', [
    ['Placement', BriefcaseBusiness, 'Placement', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
    ['Internships', Target, 'Internships', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
    ['Skills', Sparkles, 'Skills', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
  ]],
  ['INTELLIGENCE', [
    ['AI Copilot', Bot, 'AI Copilot', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
    ['Predictions', BrainCircuit, 'Predictions', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
    ['What-If Simulator', SlidersHorizontal, 'What-If Simulator', ['ADMIN', 'PRINCIPAL', 'HOD']],
    ['Anomalies', AlertTriangle, 'Anomalies', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
  ]],
  ['CONNECTED CAMPUS', [
    ['Campus Hub', Network, 'Campus Hub', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
  ]],
  ['SYSTEM', [
    ['Notifications', Bell, 'Notifications', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
    ['Audit Log', ShieldCheck, 'Audit Log', ['ADMIN', 'PRINCIPAL']],
    ['User Management', Users, 'User Management', ['ADMIN']],
    ['Settings', Settings, 'Settings', ['ADMIN', 'PRINCIPAL', 'HOD', 'FACULTY']],
  ]],
]

// Strictly Scoped Personal Student Navigation (12 Distinct Items)
const studentNavigation: NavSection[] = [
  ['MY ACADEMICS', [
    ['My Dashboard', LayoutDashboard, 'My Dashboard'],
    ['My Attendance', Activity, 'My Attendance'],
    ['My Timetable', CalendarDays, 'My Timetable'],
    ['My Courses', BookOpen, 'My Courses'],
    ['My Results', Target, 'My Results'],
    ['My Progress', TrendingUp, 'My Progress'],
  ]],
  ['MY SUPPORT & RISK', [
    ['My Risk', AlertTriangle, 'My Risk'],
    ['My Interventions', HeartHandshake, 'My Interventions'],
  ]],
  ['MY SUCCESS & PROFILE', [
    ['My Career', BriefcaseBusiness, 'My Career'],
    ['My Documents', FileText, 'My Documents'],
    ['My AI Assistant', Bot, 'My AI Assistant'],
    ['My Profile', UserCheck, 'My Profile'],
  ]],
]

export const Sidebar = memo(function Sidebar() {
  const { page, navigate, sidebarCollapsed, toggleSidebar, mobileOpen, setMobileOpen } = useApp()
  const { user } = useAuth()
  const currentRole = user?.role ?? 'STUDENT'
  const initials = user?.username ? user.username.substring(0, 2).toUpperCase() : 'CO'

  return (
    <>
      {mobileOpen && (
        <button
          type="button"
          className="fixed inset-0 bg-black/40 z-30 md:hidden"
          aria-label="Close navigation"
          onClick={() => setMobileOpen(false)}
        />
      )}
      <aside className={`sidebar ${sidebarCollapsed ? 'collapsed' : ''} ${mobileOpen ? 'mobile-open' : ''}`}>
        <div className="flex items-center gap-3 px-4 h-[60px] border-b border-[var(--color-border)]">
          <div className="w-9 h-9 rounded-[10px] bg-[var(--color-accent)] text-white grid place-items-center flex-shrink-0">
            <Sparkles size={18} />
          </div>
          {!sidebarCollapsed && (
            <div className="flex-1 min-w-0">
              <b className="text-[15px] font-extrabold" style={{ fontFamily: 'Manrope, system-ui, sans-serif' }}>CampusOS</b>
              <span className="text-[10px] text-[var(--color-muted)] block leading-tight">Intelligent University</span>
            </div>
          )}
          <button
            className="icon-btn hidden md:grid"
            type="button"
            onClick={toggleSidebar}
            aria-label="Toggle sidebar"
          >
            {sidebarCollapsed ? <ChevronRight size={16} /> : <ChevronLeft size={16} />}
          </button>
          <button
            className="icon-btn md:hidden"
            type="button"
            onClick={() => setMobileOpen(false)}
            aria-label="Close navigation"
          >
            <X size={18} />
          </button>
        </div>

        <div className="flex-1 overflow-y-auto px-2.5 py-3">
          {(currentRole === 'STUDENT' ? studentNavigation : navigation).map(([section, items]) => {
            const visibleItems = items.filter(([,,, allowedRoles]) => !allowedRoles || allowedRoles.includes(currentRole))
            if (visibleItems.length === 0) return null

            return (
              <div key={section} className="mb-4">
                {!sidebarCollapsed && <div className="nav-label">{section}</div>}
                {visibleItems.map(([name, Icon, target]) => (
                  <button
                    key={name}
                    type="button"
                    className={`nav-item ${page === target ? 'active' : ''}`}
                    onClick={() => navigate(target)}
                    title={sidebarCollapsed ? name : undefined}
                    aria-current={page === target ? 'page' : undefined}
                  >
                    <Icon size={17} />
                    {!sidebarCollapsed && (
                      <>
                        <span>{name}</span>
                      </>
                    )}
                  </button>
                ))}
              </div>
            )
          })}
        </div>

        {!sidebarCollapsed && (
          <div className="border-t border-[var(--color-border)] p-3">
            <div className="flex items-center gap-3 p-2 rounded-lg">
              <div className="avatar font-bold">{initials}</div>
              <div className="flex-1 min-w-0">
                <div className="text-[12px] font-bold truncate">{user?.username ?? 'User'}</div>
                <div className="text-[10px] text-[var(--color-muted)]">{currentRole}</div>
              </div>
            </div>
          </div>
        )}
      </aside>
    </>
  )
})
