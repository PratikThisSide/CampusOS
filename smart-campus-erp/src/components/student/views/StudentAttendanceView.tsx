import { useState, useEffect, useCallback } from 'react'
import { ShieldCheck, AlertTriangle, ArrowUpRight, RefreshCw } from 'lucide-react'
import { studentPortalApi, type AttendanceBreakdown, type AnonymousAttendanceBenchmark, type CourseAttendanceMargin } from '@/api/studentPortal'
import { StudentDataUnavailable } from '../StudentDataUnavailable'

export function StudentAttendanceView() {
  const [loading, setLoading] = useState(true)
  const [data, setData] = useState<AttendanceBreakdown | null>(null)
  const [benchmark, setBenchmark] = useState<AnonymousAttendanceBenchmark | null>(null)

  const loadAttendance = useCallback(async () => {
    setLoading(true)
    try {
      const [att, bm] = await Promise.all([
        studentPortalApi.getAttendanceBreakdown(),
        studentPortalApi.getAttendanceBenchmarks().catch(() => null),
      ])
      setData(att)
      setBenchmark(bm)
    } catch (err) {
      console.error(err)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    void loadAttendance()
  }, [loadAttendance])

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[400px] gap-3">
        <div className="w-8 h-8 rounded-full border-2 border-[var(--color-accent)] border-t-transparent animate-spin" />
        <span className="text-sm text-[var(--color-muted)]">Loading attendance ledger & safety margins...</span>
      </div>
    )
  }

  if (!data) return <StudentDataUnavailable section="Attendance ledger" />

  const overall = data.overallAttendance != null ? Number(data.overallAttendance).toFixed(1) : '—'
  const threshold = data.minimumThreshold
  const margins = data.courseMargins ?? []
  const availableMargins = margins.filter((margin) => margin.status !== 'UNAVAILABLE' && margin.attendancePercentage != null)
  const safetyStatus = availableMargins.length === 0
    ? 'Unavailable'
    : availableMargins.some((margin) => margin.status === 'CRITICAL' || margin.isBelowThreshold === true)
      ? 'Action needed'
      : availableMargins.some((margin) => margin.status === 'BORDERLINE' || (margin.absencesAllowedBeforeIneligible ?? margin.marginClassesCanMiss) === 0)
        ? 'Borderline'
        : 'Safe'

  return (
    <div className="space-y-6 animate-fade-in pb-12">
      {/* Header */}
      <div className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-black tracking-tight text-[var(--color-text)]">My Attendance Ledger</h1>
          <p className="text-xs md:text-sm text-[var(--color-muted)] mt-1">
            Authoritative session-level attendance records, dynamic safety margins, and recovery calculations.
          </p>
        </div>
        <button
          onClick={loadAttendance}
          className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] text-xs font-semibold hover:bg-[var(--color-surface-3)] transition-colors self-start md:self-auto"
        >
          <RefreshCw size={14} />
          <span>Refresh Ledger</span>
        </button>
      </div>

      {/* Metric Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="flex items-center justify-between text-xs text-[var(--color-muted)] font-medium">
            <span>Overall Attendance</span>
            <ShieldCheck size={18} className="text-blue-400" />
          </div>
          <div className="text-3xl font-black text-blue-400 font-mono mt-3">{overall}%</div>
          <div className="text-xs text-[var(--color-muted)] mt-1">
            Institutional minimum: {threshold != null ? threshold + '%' : 'Unavailable'}
          </div>
        </div>

        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="flex items-center justify-between text-xs text-[var(--color-muted)] font-medium">
            <span>Cohort Benchmark (k ≥ 5)</span>
            <ArrowUpRight size={18} className="text-emerald-400" />
          </div>
          <div className="text-3xl font-black text-emerald-400 font-mono mt-3">
            {benchmark && benchmark.differencePercentagePoints != null ? (
              `${benchmark.differencePercentagePoints >= 0 ? '+' : ''}${benchmark.differencePercentagePoints.toFixed(1)}%`
            ) : '—'}
          </div>
          <div className="text-xs text-[var(--color-muted)] mt-1">
            {benchmark?.benchmarkLabel || 'Class benchmark unavailable'}
          </div>
        </div>

        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="flex items-center justify-between text-xs text-[var(--color-muted)] font-medium">
            <span>Safety Margin Status</span>
            <AlertTriangle size={18} className="text-amber-400" />
          </div>
          <div className="text-3xl font-black text-emerald-400 font-mono mt-3">{safetyStatus}</div>
          <div className="text-xs text-[var(--color-muted)] mt-1">
            {margins.length === 0 ? 'No course-level attendance data available' : 'Calculated from your course attendance records'}
          </div>
        </div>
      </div>

      {/* Course Breakdown Table */}
      <div className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] space-y-4">
        <h2 className="text-sm font-bold text-[var(--color-text)]">Course-Level Attendance Safety Margins</h2>
        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse text-xs">
            <thead>
              <tr className="border-b border-[var(--color-border)] text-[var(--color-muted)] font-medium">
                <th className="py-3 px-3">Subject Code</th>
                <th className="py-3 px-3">Subject Name</th>
                <th className="py-3 px-3 text-center">Attended / Total</th>
                <th className="py-3 px-3 text-center">Percentage</th>
                <th className="py-3 px-3">Safety Margin / Recovery Buffer</th>
                <th className="py-3 px-3 text-center">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[var(--color-border)]">
              {margins.map((m: CourseAttendanceMargin) => {
                const attended = m.attendedClasses ?? m.attendedSessions ?? null
                const total = m.conductedClasses ?? m.totalSessions ?? null
                const margin = m.absencesAllowedBeforeIneligible ?? m.marginClassesCanMiss ?? null
                const isBelow = m.isBelowThreshold ?? (m.status === 'CRITICAL')
                const status = m.status ?? (margin == null ? 'UNAVAILABLE' : (isBelow ? 'CRITICAL' : (margin > 0 ? 'SAFE' : 'BORDERLINE')))

                return (
                  <tr key={m.courseCode} className="hover:bg-[var(--color-surface-2)]/50 transition-colors">
                    <td className="py-3 px-3 font-mono font-bold text-[var(--color-text)]">{m.courseCode}</td>
                    <td className="py-3 px-3 font-medium text-[var(--color-text)]">{m.courseName}</td>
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
                          Must attend next {m.recoveryClassesNeeded ?? '—'} consecutive classes
                        </span>
                      ) : margin != null && margin > 0 ? (
                        <span className="text-emerald-400 font-medium">
                          Can miss up to {margin} class{margin > 1 ? 'es' : ''} safely
                        </span>
                      ) : (
                        <span className="text-amber-400 font-medium">
                          Zero margin — attend upcoming session
                        </span>
                      )}
                    </td>
                    <td className="py-3 px-3 text-center">
                      <span
                        className={`inline-block px-2.5 py-0.5 rounded text-[10px] font-bold ${
                          status === 'SAFE'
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
              })}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}
