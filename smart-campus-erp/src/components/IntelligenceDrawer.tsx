import { memo, useState, useEffect } from 'react'
import { motion, AnimatePresence } from 'framer-motion'
import { X, Sparkles, ArrowUpRight, Activity, TriangleAlert, CalendarCheck } from 'lucide-react'
import { useApp } from '@/context/appContext'
import { attendanceApi } from '@/api/attendance'
import type { DashboardStats } from '@/types/attendance'
function AttendanceContext({ stats, loading }: { stats: DashboardStats | null; loading: boolean }) {
  if (loading) return <div role="status" className="text-[12px] text-[var(--color-muted)] py-4 text-center">Loading attendance context…</div>
  if (!stats) return <div role="status" className="text-[12px] text-[var(--color-muted)] py-4 text-center">Live attendance context is unavailable.</div>
  return (
    <div className="space-y-3">
      <div className="grid grid-cols-3 gap-2">
        <div className="rounded-xl border border-[var(--color-border)] p-3 text-center">
          <div className="flex justify-center mb-1 text-[var(--color-muted)]"><Activity size={14} /></div>
          <div className="text-[16px] font-extrabold" style={{ fontFamily: 'Manrope, system-ui, sans-serif' }}>{stats.averageAttendance.toFixed(1)}%</div>
          <div className="text-[10px] text-[var(--color-muted)] font-semibold tracking-wide">AVG ATTENDANCE</div>
        </div>
        <div className="rounded-xl border border-[var(--color-border)] p-3 text-center">
          <div className="flex justify-center mb-1 text-[var(--color-muted)]"><TriangleAlert size={14} /></div>
          <div className="text-[16px] font-extrabold" style={{ color: stats.atRiskCount > 0 ? 'var(--color-red)' : undefined }}>{stats.atRiskCount}</div>
          <div className="text-[10px] text-[var(--color-muted)] font-semibold tracking-wide">AT RISK</div>
        </div>
        <div className="rounded-xl border border-[var(--color-border)] p-3 text-center">
          <div className="flex justify-center mb-1 text-[var(--color-muted)]"><CalendarCheck size={14} /></div>
          <div className="text-[16px] font-extrabold">{stats.totalSessions}</div>
          <div className="text-[10px] text-[var(--color-muted)] font-semibold tracking-wide">SESSIONS</div>
        </div>
      </div>
      <div className="rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] p-3">
        <div className="text-[11px] font-bold tracking-wide text-[var(--color-muted)] mb-2">THRESHOLD · {stats.threshold}%</div>
        <div className="h-1.5 rounded-full bg-[var(--color-surface-3)] overflow-hidden">
          <div className="h-full rounded-full" style={{ width: `${Math.min(100, stats.averageAttendance)}%`, background: stats.averageAttendance < stats.threshold ? 'var(--color-red)' : 'var(--color-green)' }} />
        </div>
        <div className="flex justify-between text-[11px] text-[var(--color-muted)] mt-1.5">
          <span>{stats.presentCount} present</span>
          <span>{stats.absentCount} absent · {stats.excusedCount} excused</span>
        </div>
      </div>
      {stats.departmentBreakdown.length > 0 && (
        <div className="space-y-2">
          <div className="text-[11px] font-bold tracking-wide text-[var(--color-muted)]">BY DEPARTMENT</div>
          {stats.departmentBreakdown.slice(0, 4).map(d => (
            <div key={d.departmentCode} className="flex items-center gap-2 text-[12px]">
              <span className="w-12 font-bold text-[var(--color-muted)]">{d.departmentCode}</span>
              <div className="flex-1 h-1.5 rounded-full bg-[var(--color-surface-3)] overflow-hidden">
                <div className="h-full rounded-full" style={{ width: `${Math.min(100, d.averageAttendance)}%`, background: d.averageAttendance < stats.threshold ? 'var(--color-red)' : 'var(--color-accent)' }} />
              </div>
              <span className="w-10 text-right font-semibold">{d.averageAttendance.toFixed(1)}%</span>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}

export const IntelligenceDrawer = memo(function IntelligenceDrawer() {
  const { drawerOpen, setDrawerOpen, page, navigate } = useApp()
  const [stats, setStats] = useState<DashboardStats | null>(null)
  const [statsLoading, setStatsLoading] = useState(false)

  useEffect(() => {
    if (!drawerOpen) return
    const needsAttendance = page === 'Attendance' || page === 'Home' || page === 'Campus Intelligence' || page === 'Students'
    if (!needsAttendance) return
    let active = true
    setStatsLoading(true)
    attendanceApi.getDashboardStats()
      .then(result => { if (active) setStats(result) })
      .catch(() => { if (active) setStats(null) })
      .finally(() => { if (active) setStatsLoading(false) })
    return () => { active = false }
  }, [drawerOpen, page])
  const isAttendanceContext = page === 'Attendance' || page === 'Home' || page === 'Campus Intelligence'

  return (
    <>
      {!drawerOpen && (
        <button
          className="intel-drawer-tab"
          onClick={() => setDrawerOpen(true)}
          aria-label="Open intelligence drawer"
        >
          <Sparkles size={14} />
          Intelligence
        </button>
      )}

      <AnimatePresence>
        {drawerOpen && (
          <>
            <motion.div
              className="fixed inset-0 bg-black/20 z-30 hidden md:block"
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              onClick={() => setDrawerOpen(false)}
            />
            <motion.div
              className="intel-drawer"
              initial={{ x: '100%' }}
              animate={{ x: 0 }}
              exit={{ x: '100%' }}
              transition={{ type: 'spring', damping: 25, stiffness: 200 }}
            >
              <div className="intel-drawer-head">
                <div>
                  <small>CONTEXTUAL AI</small>
                  <h2>Intelligence</h2>
                </div>
                <button className="icon-btn" onClick={() => setDrawerOpen(false)} aria-label="Close drawer">
                  <X size={18} />
                </button>
              </div>

              <div className="context-badge">
                <Sparkles size={13} className="text-[var(--color-accent)]" />
                Context: {page}
              </div>

              <div className="drawer-body">
                {isAttendanceContext && (
                  <div className="mb-4">
                    <div className="eyebrow mb-2">LIVE ATTENDANCE</div>
                    <AttendanceContext stats={stats} loading={statsLoading} />
                    <div className="h-px bg-[var(--color-border)] my-4" />
                  </div>
                )}

                <div className="rounded-xl border border-[var(--color-border)] bg-[var(--color-surface-2)] p-4">
                  <div className="eyebrow mb-2">LIVE INSIGHTS</div>
                  <p className="text-[12px] text-[var(--color-muted)]">No live, permission-aware insight feed is connected to this panel yet.</p>
                </div>
              </div>

              <div className="drawer-foot">
                <button
                  className="btn btn-primary w-full justify-center"
                  onClick={() => { navigate('AI Copilot'); setDrawerOpen(false) }}
                >
                  Open Campus Copilot <ArrowUpRight size={15} />
                </button>
              </div>
            </motion.div>
          </>
        )}
      </AnimatePresence>
    </>
  )
})
