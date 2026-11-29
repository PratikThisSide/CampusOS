import { memo, useState, useMemo, useCallback, useRef, useEffect } from 'react'
import { motion, AnimatePresence } from 'framer-motion'
import {
  Search,
  Sparkles,
  ArrowUpRight,
  FileText,
  Users,
  Calendar,
  BarChart3,
  Bot,
  Network,
  LayoutDashboard,
  Activity,
  CalendarDays,
  BookOpen,
  Target,
  TrendingUp,
  AlertTriangle,
  HeartHandshake,
  BriefcaseBusiness,
  UserCheck,
} from 'lucide-react'
import { useApp } from '@/context/appContext'
import { useAuth } from '@/context/authContext'
import type { Page } from '@/types'

interface CommandItem {
  label: string
  page: Page
  category: string
  icon: React.ComponentType<{ size?: number }>
}

const allCommands: CommandItem[] = [
  { label: 'Find students below 75% attendance', page: 'Students', category: 'Data', icon: Users },
  { label: 'Show students at academic risk', page: 'Students', category: 'Data', icon: Users },
  { label: 'Open my PBL submissions', page: 'Campus Hub', category: 'Portal', icon: Network },
  { label: "Show this month's fee collection", page: 'Fees', category: 'Data', icon: BarChart3 },
  { label: 'Find the examination policy', page: 'Knowledge Center', category: 'Document', icon: FileText },
  { label: 'Generate attendance report', page: 'Attendance', category: 'Action', icon: Calendar },
  { label: 'Which classrooms are underutilized?', page: 'Timetable', category: 'Data', icon: BarChart3 },
  { label: 'Compare CSE and ECE attendance', page: 'Students', category: 'Insight', icon: Sparkles },
  { label: 'Show faculty workload distribution', page: 'Faculty', category: 'Data', icon: Users },
  { label: 'Predict placement readiness', page: 'Predictions', category: 'Insight', icon: Sparkles },
  { label: 'Open Campus Copilot', page: 'AI Copilot', category: 'Action', icon: Bot },
  { label: 'Run what-if scenario', page: 'What-If Simulator', category: 'Action', icon: BarChart3 },
  { label: 'Show fee default predictions', page: 'Predictions', category: 'Insight', icon: Sparkles },
  { label: 'View audit log', page: 'Audit Log', category: 'Data', icon: FileText },
  { label: 'Open Campus Hub', page: 'Campus Hub', category: 'Portal', icon: Network },
  { label: 'Show timetable conflicts', page: 'Timetable', category: 'Data', icon: Calendar },
  { label: 'View anomalies', page: 'Anomalies', category: 'Data', icon: BarChart3 },
  { label: 'Knowledge center', page: 'Knowledge Center', category: 'Document', icon: FileText },
  { label: 'Manage AI agents', page: 'AI Agents', category: 'Action', icon: Bot },
  { label: 'Student placement intelligence', page: 'Placement', category: 'Data', icon: BarChart3 },
]

const studentCommands: CommandItem[] = [
  { label: 'Go to My Dashboard', page: 'My Dashboard', category: 'Portal', icon: LayoutDashboard },
  { label: 'Check attendance & safety margins', page: 'My Attendance', category: 'Academics', icon: Activity },
  { label: 'View semester timetable & study slots', page: 'My Timetable', category: 'Schedule', icon: CalendarDays },
  { label: 'View enrolled courses & credits', page: 'My Courses', category: 'Academics', icon: BookOpen },
  { label: 'View academic results & semester ledger', page: 'My Results', category: 'Academics', icon: Target },
  { label: 'Track degree credit completion', page: 'My Progress', category: 'Audit', icon: TrendingUp },
  { label: 'Check academic risk & trajectory', page: 'My Risk', category: 'Support', icon: AlertTriangle },
  { label: 'Review faculty interventions & support', page: 'My Interventions', category: 'Support', icon: HeartHandshake },
  { label: 'Campus placement readiness & drives', page: 'My Career', category: 'Career', icon: BriefcaseBusiness },
  { label: 'Check document validity & expiry countdown', page: 'My Documents', category: 'Records', icon: FileText },
  { label: 'Ask Student AI Copilot', page: 'My AI Assistant', category: 'AI', icon: Bot },
  { label: 'View my student profile & advisor', page: 'My Profile', category: 'Profile', icon: UserCheck },
]

export const CommandPalette = memo(function CommandPalette() {
  const { commandOpen, setCommandOpen, navigate } = useApp()
  const { user } = useAuth()
  const isStudent = user?.role === 'STUDENT'
  const activeCommands = isStudent ? studentCommands : allCommands

  const [query, setQuery] = useState('')
  const [selectedIdx, setSelectedIdx] = useState(0)
  const inputRef = useRef<HTMLInputElement>(null)

  const filtered = useMemo(() => {
    if (!query.trim()) return activeCommands
    const q = query.toLowerCase()
    return activeCommands.filter(c =>
      c.label.toLowerCase().includes(q) ||
      c.page.toLowerCase().includes(q) ||
      c.category.toLowerCase().includes(q)
    )
  }, [query, activeCommands])

  useEffect(() => {
    if (commandOpen) {
      setQuery('')
      setSelectedIdx(0)
      setTimeout(() => inputRef.current?.focus(), 50)
    }
  }, [commandOpen])

  useEffect(() => {
    setSelectedIdx(0)
  }, [query])

  const handleKeyDown = useCallback((e: React.KeyboardEvent) => {
    if (e.key === 'ArrowDown') {
      e.preventDefault()
      setSelectedIdx(prev => Math.min(prev + 1, filtered.length - 1))
    } else if (e.key === 'ArrowUp') {
      e.preventDefault()
      setSelectedIdx(prev => Math.max(prev - 1, 0))
    } else if (e.key === 'Enter' && filtered[selectedIdx]) {
      navigate(filtered[selectedIdx].page)
      setCommandOpen(false)
    }
  }, [filtered, selectedIdx, navigate, setCommandOpen])

  if (!commandOpen) return null

  return (
    <AnimatePresence>
      <motion.div
        className="cmd-overlay"
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        exit={{ opacity: 0 }}
        transition={{ duration: 0.15 }}
        onClick={() => setCommandOpen(false)}
      >
        <motion.div
          className="cmd-panel"
          initial={{ y: -20, scale: 0.98, opacity: 0 }}
          animate={{ y: 0, scale: 1, opacity: 1 }}
          exit={{ y: -20, scale: 0.98, opacity: 0 }}
          transition={{ duration: 0.15 }}
          onClick={e => e.stopPropagation()}
        >
          <div className="cmd-input-wrap">
            <Search size={18} className="text-[var(--color-muted)]" />
            <input
              ref={inputRef}
              placeholder="Ask CampusOS anything..."
              value={query}
              onChange={e => setQuery(e.target.value)}
              onKeyDown={handleKeyDown}
            />
            <kbd style={{
              background: 'var(--color-surface-2)',
              border: '1px solid var(--color-border)',
              borderRadius: 5,
              padding: '2px 8px',
              fontSize: 11,
              fontFamily: 'inherit',
              color: 'var(--color-muted)',
            }}>ESC</kbd>
          </div>

          <div className="cmd-results">
            {filtered.length === 0 && (
              <div className="p-6 text-center text-[13px] text-[var(--color-muted)]">
                No matching commands found.
              </div>
            )}
            {filtered.map((cmd, idx) => {
              const Icon = cmd.icon
              return (
                <button
                  key={cmd.label}
                  className="cmd-item"
                  style={idx === selectedIdx ? { background: 'var(--color-surface-2)' } : undefined}
                  onClick={() => { navigate(cmd.page); setCommandOpen(false) }}
                  onMouseEnter={() => setSelectedIdx(idx)}
                >
                  <div className="cmd-icon">
                    <Icon size={15} />
                  </div>
                  <div className="cmd-text">
                    <span>{cmd.label}</span>
                    <small>{cmd.page}</small>
                  </div>
                  <span className="cmd-category">{cmd.category}</span>
                  <ArrowUpRight size={14} className="text-[var(--color-muted)]" />
                </button>
              )
            })}
          </div>

          <div className="cmd-footer">
            <span><kbd>↑↓</kbd> Navigate</span>
            <span><kbd>↵</kbd> Open</span>
            <span><kbd>Esc</kbd> Close</span>
          </div>
        </motion.div>
      </motion.div>
    </AnimatePresence>
  )
})
