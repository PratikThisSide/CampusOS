import { useState, useEffect, useCallback } from 'react'
import {
  Sparkles, Award, TrendingUp, Calendar, AlertTriangle,
  Clock, ShieldCheck, FileWarning, ArrowRight,
  BookOpen, Calculator, Bot, UserCheck
} from 'lucide-react'
import {
  studentPortalApi,
  type StudentDashboardOverview,
  type AnonymousAttendanceBenchmark,
  type AnonymousCgpaBenchmark,
  type CreditCompletionProgress,
  type CourseAttendanceMargin
} from '@/api/studentPortal'
import { GpaSimulatorModal } from './GpaSimulatorModal'
import { useApp } from '@/context/appContext'
import { StudentDataUnavailable } from './StudentDataUnavailable'

export function StudentDashboard() {
  const { navigate } = useApp()
  const [loading, setLoading] = useState(true)
  const [overview, setOverview] = useState<StudentDashboardOverview | null>(null)
  const [attendanceBenchmark, setAttendanceBenchmark] = useState<AnonymousAttendanceBenchmark | null>(null)
  const [cgpaBenchmark, setCgpaBenchmark] = useState<AnonymousCgpaBenchmark | null>(null)
  const [progress, setProgress] = useState<CreditCompletionProgress | null>(null)
  const [margins, setMargins] = useState<CourseAttendanceMargin[]>([])
  const [simulatorOpen, setSimulatorOpen] = useState(false)

  const loadData = useCallback(async () => {
    setLoading(true)
    try {
      const [dash, attBm, cgBm, prog, courseMargins] = await Promise.all([
        studentPortalApi.getDashboardOverview(),
        studentPortalApi.getAttendanceBenchmarks().catch(() => null),
        studentPortalApi.getCgpaBenchmarks().catch(() => null),
        studentPortalApi.getCreditProgress().catch(() => null),
        studentPortalApi.getAttendanceMargins().catch(() => []),
      ])
      setOverview(dash)
      setAttendanceBenchmark(attBm)
      setCgpaBenchmark(cgBm)
      setProgress(prog)
      setMargins(courseMargins || [])
    } catch (err) {
      console.error('Failed to load student dashboard data:', err)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void loadData()
  }, [loadData])

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[450px] gap-3">
        <div className="w-8 h-8 rounded-full border-2 border-[var(--color-accent)] border-t-transparent animate-spin" />
        <span className="text-sm text-[var(--color-muted)]">Loading your personal academic overview...</span>
      </div>
    )
  }

  if (!overview) return <StudentDataUnavailable section="Student dashboard" />

  const name = overview.studentName || 'Student'
  const cgpa = overview.cgpa != null ? Number(overview.cgpa).toFixed(2) : '—'
  const attendance = overview.attendancePercentage != null ? Number(overview.attendancePercentage).toFixed(1) : '—'
  const completedCredits = progress?.completedCredits ?? overview.completedCredits ?? null
  const requiredCredits = progress?.graduationRequirementCredits ?? overview.requiredCredits ?? null
  const creditPercent = progress?.completionPercentage != null
    ? Math.round(Number(progress.completionPercentage))
    : completedCredits != null && requiredCredits != null && requiredCredits > 0
      ? Math.round((completedCredits / requiredCredits) * 100)
      : null
  const focusItems = overview?.focusItems || []

  return (
    <div className="space-y-6 animate-fade-in pb-12">
      {/* 1. Welcome & Semester Banner */}
      <div className="relative overflow-hidden rounded-2xl bg-gradient-to-r from-blue-950/50 via-[var(--color-surface-2)] to-purple-950/40 border border-[var(--color-border)] p-6 md:p-8">
        <div className="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="space-y-2">
            <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full text-xs font-semibold bg-[var(--color-accent)]/15 text-[var(--color-accent)] border border-[var(--color-accent)]/30">
              <Sparkles size={13} />
              <span>Semester {overview.currentSemester ?? '—'} • {overview.department || 'Department unavailable'}</span>
            </div>
            <h1 className="text-2xl md:text-3xl font-black tracking-tight text-[var(--color-text)]">
              Welcome back, {name}
            </h1>
            <p className="text-xs md:text-sm text-[var(--color-muted)] max-w-xl">
              Roll No: <span className="font-mono text-[var(--color-text)] font-semibold">{overview.enrollmentNo || '—'}</span> • Your personal academic overview.
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            <button
              onClick={() => setSimulatorOpen(true)}
              className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[var(--color-accent)] text-white font-semibold text-xs shadow-lg shadow-[var(--color-accent)]/20 hover:opacity-95 transition-all"
            >
              <Calculator size={16} />
              <span>Simulate Target GPA</span>
            </button>
            <button
              onClick={() => navigate('My AI Assistant')}
              className="inline-flex items-center gap-2 px-4 py-2.5 rounded-xl bg-[var(--color-surface)] border border-[var(--color-border)] font-semibold text-xs text-[var(--color-text)] hover:bg-[var(--color-surface-2)] transition-all"
            >
              <Bot size={16} />
              <span>Ask AI Copilot</span>
            </button>
          </div>
        </div>
      </div>

      {/* 2. Key Academic Vital Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        {/* Cumulative CGPA */}
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] shadow-sm flex flex-col justify-between">
          <div className="flex items-center justify-between text-xs text-[var(--color-muted)] font-medium">
            <span>Authoritative CGPA</span>
            <Award size={18} className="text-amber-400" />
          </div>
          <div className="mt-3">
            <div className="text-3xl font-black text-[var(--color-text)] font-mono">{cgpa}</div>
            <div className="text-[11px] text-[var(--color-muted)] font-medium mt-1">{cgpa === '—' ? 'CGPA unavailable' : 'Official student record'}</div>
          </div>
          <div className="mt-4 pt-3 border-t border-[var(--color-border)] text-[11px] text-[var(--color-muted)]">
            {cgpaBenchmark && cgpaBenchmark.isCohortSufficient ? (
              <span>Top {100 - (cgpaBenchmark.cohortPercentileRank || 0)}% in Class Cohort (n={cgpaBenchmark.cohortSize})</span>
            ) : (
              <span>Cohort comparison unavailable</span>
            )}
          </div>
        </div>

        {/* Attendance */}
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] shadow-sm flex flex-col justify-between">
          <div className="flex items-center justify-between text-xs text-[var(--color-muted)] font-medium">
            <span>Overall Attendance</span>
            <ShieldCheck size={18} className="text-blue-400" />
          </div>
          <div className="mt-3">
            <div className="text-3xl font-black text-blue-400 font-mono">{attendance}%</div>
            <div className="text-[11px] text-blue-400/80 font-medium mt-1">Institutional attendance policy</div>
          </div>
          <div className="mt-4 pt-3 border-t border-[var(--color-border)] text-[11px] text-[var(--color-muted)]">
            {attendanceBenchmark && attendanceBenchmark.isCohortSufficient && attendanceBenchmark.differencePercentagePoints != null ? (
              <span>
                {attendanceBenchmark.differencePercentagePoints >= 0 ? '+' : ''}
                {attendanceBenchmark.differencePercentagePoints.toFixed(1)}% vs Class Average
              </span>
            ) : (
              <span>Class benchmark unavailable</span>
            )}
          </div>
        </div>

        {/* Degree Progress */}
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] shadow-sm flex flex-col justify-between">
          <div className="flex items-center justify-between text-xs text-[var(--color-muted)] font-medium">
            <span>Credit Completion</span>
            <TrendingUp size={18} className="text-emerald-400" />
          </div>
          <div className="mt-3">
            <div className="text-3xl font-black text-emerald-400 font-mono">
                {completedCredits ?? '—'} <span className="text-sm font-normal text-[var(--color-muted)]">/ {requiredCredits ?? '—'} cr</span>
            </div>
            <div className="w-full bg-[var(--color-surface-2)] rounded-full h-2 mt-2.5 overflow-hidden">
              <div
                className="bg-emerald-500 h-full rounded-full transition-all duration-500"
                style={{ width: String(Math.min(100, creditPercent ?? 0)) + '%' }}
              />
            </div>
          </div>
          <div className="mt-4 pt-3 border-t border-[var(--color-border)] text-[11px] text-[var(--color-muted)] flex items-center justify-between">
            <span>{creditPercent == null ? 'Progress unavailable' : String(creditPercent) + '% Complete'}</span>
            <span>{requiredCredits != null && completedCredits != null ? String(Math.max(0, requiredCredits - completedCredits)) + ' cr remaining' : '— cr remaining'}</span>
          </div>
        </div>

        {/* Active Backlogs */}
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] shadow-sm flex flex-col justify-between">
          <div className="flex items-center justify-between text-xs text-[var(--color-muted)] font-medium">
            <span>Backlog Status</span>
            <UserCheck size={18} className="text-purple-400" />
          </div>
          <div className="mt-3">
            <div className="text-3xl font-black text-purple-400 font-mono">
              {overview.activeBacklogs ?? '—'}
            </div>
            <div className="text-[11px] text-emerald-400 font-medium mt-1">
              {overview.activeBacklogs == null ? 'Backlog count unavailable' : String(overview.activeBacklogs) + ' uncleared backlog' + (overview.activeBacklogs === 1 ? '' : 's')}
            </div>
          </div>
          <div className="mt-4 pt-3 border-t border-[var(--color-border)] text-[11px] text-[var(--color-muted)]">
            Backlog total from your current record
          </div>
        </div>
      </div>

      {/* 3. Main Dashboard Grid: Capped Focus Items & Course Safety Margins */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Weekly Focus Items (Capped at 5) */}
        <div className="lg:col-span-1 p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] space-y-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Clock size={16} className="text-[var(--color-accent)]" />
              <h2 className="text-sm font-bold">This Week's Focus Plan</h2>
            </div>
            <span className="text-[10px] px-2 py-0.5 rounded font-mono font-semibold bg-[var(--color-surface-2)] text-[var(--color-muted)]">
              Max 5 Priorities
            </span>
          </div>

          <p className="text-xs text-[var(--color-muted)]">
            Synthesized deterministically from your timetable, attendance margins, deadlines, and fee schedule.
          </p>

          <div className="space-y-2.5 pt-1">
            {focusItems.length > 0 ? (
              focusItems.map((item, idx) => (
                <div
                  key={idx}
                  className="p-3.5 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] flex items-start gap-3 hover:border-[var(--color-accent)]/40 transition-colors"
                >
                  <div className="w-5 h-5 rounded-full bg-[var(--color-accent)]/15 text-[var(--color-accent)] text-xs font-bold flex items-center justify-center flex-shrink-0 mt-0.5">
                    {idx + 1}
                  </div>
                  <div className="text-xs text-[var(--color-text)] font-medium leading-relaxed">
                    {item}
                  </div>
                </div>
              ))
            ) : (
              <div className="p-4 rounded-xl bg-[var(--color-surface-2)] text-xs text-[var(--color-muted)] text-center">
                No focus items are available.
              </div>
            )}
          </div>

          {/* Fee / Document Alerts */}
          {(overview?.feeDueAmount || (overview?.expiringDocumentsCount && overview.expiringDocumentsCount > 0)) && (
            <div className="pt-2 space-y-2">
              {overview?.feeDueAmount != null && overview.feeDueAmount > 0 ? (
                <div className="p-3 rounded-xl bg-amber-500/10 border border-amber-500/25 flex items-center justify-between text-xs text-amber-300">
                  <div className="flex items-center gap-2">
                    <AlertTriangle size={15} />
                    <span>Fee Due: ₹{Number(overview.feeDueAmount).toLocaleString('en-IN')}</span>
                  </div>
                  <span className="font-semibold">{overview.daysUntilFeeDue != null ? `${overview.daysUntilFeeDue} days remaining` : 'Due date unavailable'}</span>
                </div>
              ) : null}

              {overview?.expiringDocumentsCount && overview.expiringDocumentsCount > 0 ? (
                <div className="p-3 rounded-xl bg-purple-500/10 border border-purple-500/25 flex items-center justify-between text-xs text-purple-300">
                  <div className="flex items-center gap-2">
                    <FileWarning size={15} />
                    <span>{overview.expiringDocumentsCount} Document Expiring Soon</span>
                  </div>
                  <button onClick={() => navigate('My Documents')} className="underline hover:text-white font-semibold">
                    Review
                  </button>
                </div>
              ) : null}
            </div>
          )}
        </div>

        {/* Course Attendance Safety Margins & Recovery Calculator */}
        <div className="lg:col-span-2 p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] space-y-4">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-sm font-bold">Course Attendance Safety Margins</h2>
              <p className="text-xs text-[var(--color-muted)] mt-0.5">
                Calculated dynamically: <span className="font-mono text-[var(--color-text)]">M = ⌊(P - 0.75·C) / 0.75⌋</span> or Recovery needed <span className="font-mono text-[var(--color-text)]">N = ⌈(0.75·C - P) / 0.25⌉</span>
              </p>
            </div>
            <button
              onClick={() => navigate('My Attendance')}
              className="text-xs font-semibold text-[var(--color-accent)] hover:underline flex items-center gap-1"
            >
              <span>View Full Ledger</span>
              <ArrowRight size={13} />
            </button>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse text-xs">
              <thead>
                <tr className="border-b border-[var(--color-border)] text-[var(--color-muted)] font-medium">
                  <th className="py-2.5 px-3">Subject</th>
                  <th className="py-2.5 px-3 text-center">Attended</th>
                  <th className="py-2.5 px-3 text-center">Percentage</th>
                  <th className="py-2.5 px-3">Margin / Recovery Buffer</th>
                  <th className="py-2.5 px-3 text-center">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-[var(--color-border)]">
                {margins.length > 0 ? (
                  margins.map((m) => {
                    const attended = m.attendedClasses ?? m.attendedSessions ?? null
                    const total = m.conductedClasses ?? m.totalSessions ?? null
                    const margin = m.absencesAllowedBeforeIneligible ?? m.marginClassesCanMiss ?? null
                    const isBelow = m.isBelowThreshold ?? (m.status === 'CRITICAL')
                    const status = m.status ?? (margin == null ? 'UNAVAILABLE' : (isBelow ? 'CRITICAL' : (margin > 0 ? 'SAFE' : 'BORDERLINE')))

                    return (
                      <tr key={m.courseCode} className="hover:bg-[var(--color-surface-2)]/50 transition-colors">
                        <td className="py-3 px-3">
                          <div className="font-mono font-bold text-[var(--color-text)]">{m.courseCode}</div>
                          <div className="text-[11px] text-[var(--color-muted)] truncate max-w-[220px]">{m.courseName}</div>
                        </td>
                        <td className="py-3 px-3 text-center font-mono font-semibold">
                          {attended ?? '—'} / {total ?? '—'}
                        </td>
                        <td className="py-3 px-3 text-center font-mono font-bold">
                          {m.attendancePercentage != null ? Number(m.attendancePercentage).toFixed(1) : '—'}%
                        </td>
                        <td className="py-3 px-3 text-[11px]">
                          {status === 'UNAVAILABLE' ? (
                            <span className="text-[var(--color-muted)] font-medium">Session-level records unavailable</span>
                          ) : status === 'CRITICAL' ? (
                            <span className="text-rose-400 font-semibold">
                              Needs {m.recoveryClassesNeeded ?? 1} consecutive attended classes
                            </span>
                          ) : margin != null && margin > 0 ? (
                            <span className="text-emerald-400 font-medium">
                              Can miss up to {margin} class{margin > 1 ? 'es' : ''} safely
                            </span>
                          ) : (
                            <span className="text-amber-400 font-medium">
                              Zero margin — attend next session
                            </span>
                          )}
                        </td>
                        <td className="py-3 px-3 text-center">
                          <span
                            className={`inline-block px-2 py-0.5 rounded text-[10px] font-bold ${
                              status === 'UNAVAILABLE'
                                ? 'bg-[var(--color-surface-2)] text-[var(--color-muted)]'
                                : status === 'SAFE'
                                ? 'bg-emerald-500/15 text-emerald-400 border border-emerald-500/30'
                                : status === 'BORDERLINE'
                                ? 'bg-amber-500/15 text-amber-400 border border-amber-500/30'
                                : 'bg-rose-500/15 text-rose-400 border border-rose-500/30'
                            }`}
                          >
                            {status}
                          </span>
                        </td>
                      </tr>
                    )
                  })
                ) : (
                  <tr>
                    <td colSpan={5} className="py-6 text-center text-[var(--color-muted)]">
                      No course attendance records are available yet.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>

          {/* Recommended Study Slots */}
          {overview?.studySlotSuggestions && overview.studySlotSuggestions.length > 0 && (
            <div className="mt-4 pt-4 border-t border-[var(--color-border)]">
              <div className="flex items-center gap-2 mb-2 text-xs font-bold text-[var(--color-text)]">
                <Calendar size={14} className="text-blue-400" />
                <span>Deterministic Study Slot Suggestions (Timetable Free Periods)</span>
              </div>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-2">
                {overview.studySlotSuggestions.slice(0, 2).map((slot, idx) => (
                  <div key={idx} className="p-2.5 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] text-xs">
                    <div className="font-semibold text-[var(--color-text)] flex items-center justify-between">
                      <span>{slot.dayOfWeek} • {slot.timeRange}</span>
                      <span className="text-[10px] text-blue-400 font-mono font-normal">Optimal Gap</span>
                    </div>
                    <div className="text-[11px] text-[var(--color-muted)] mt-1">{slot.rationale}</div>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>

      {/* 4. Quick Navigation Hub */}
      <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-6 gap-3">
        {[
          { label: 'My Attendance', icon: ShieldCheck, page: 'My Attendance' as const },
          { label: 'My Timetable', icon: Calendar, page: 'My Timetable' as const },
          { label: 'My Courses', icon: BookOpen, page: 'My Courses' as const },
          { label: 'My Results', icon: Award, page: 'My Results' as const },
          { label: 'My Career', icon: TrendingUp, page: 'My Career' as const },
          { label: 'My Documents', icon: FileWarning, page: 'My Documents' as const },
        ].map(({ label, icon: Icon, page }) => (
          <button
            key={label}
            onClick={() => navigate(page)}
            className="p-4 rounded-xl bg-[var(--color-surface)] border border-[var(--color-border)] hover:border-[var(--color-accent)] hover:bg-[var(--color-surface-2)] transition-all flex flex-col items-center gap-2 group text-center"
          >
            <div className="w-8 h-8 rounded-lg bg-[var(--color-surface-2)] group-hover:bg-[var(--color-accent)]/15 text-[var(--color-muted)] group-hover:text-[var(--color-accent)] flex items-center justify-center transition-colors">
              <Icon size={18} />
            </div>
            <span className="text-xs font-semibold text-[var(--color-text)]">{label}</span>
          </button>
        ))}
      </div>

      {/* Academic Recovery Simulator */}
      <GpaSimulatorModal
        isOpen={simulatorOpen}
        onClose={() => setSimulatorOpen(false)}
      />
    </div>
  )
}
