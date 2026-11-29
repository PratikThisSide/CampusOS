import { memo, useMemo, useState, useEffect, useCallback } from 'react'
import { AreaChart, Area, XAxis, YAxis, Tooltip, ResponsiveContainer } from 'recharts'
import { ArrowUpRight, Bot, RefreshCw, AlertCircle, Users, CalendarCheck, TriangleAlert, BookOpen, Activity, LayoutDashboard } from 'lucide-react'
import { useApp } from '@/context/appContext'
import { useAuth } from '@/context/authContext'
import { financeApi } from '@/api/finance'
import { attendanceApi } from '@/api/attendance'
import type { DashboardStats } from '@/types/attendance'
import { getTimeGreeting } from '@/lib/utils'

function HealthRing({ stats, loading }: { stats: DashboardStats | null; loading: boolean }) {
  const attendance = stats?.averageAttendance ?? null
  const circumference = 2 * Math.PI * 52
  const dashOffset = circumference * (1 - (attendance ?? 0) / 100)

  if (loading) {
    return (
      <div className="panel">
        <div className="panel-head">
          <div>
            <div className="eyebrow">ATTENDANCE</div>
            <h3>Attendance summary</h3>
          </div>
        </div>
        <div className="p-6 flex gap-6 items-center">
          <div className="w-[120px] h-[120px] rounded-full bg-[var(--color-surface-3)] animate-pulse" style={{ animation: 'skeleton-pulse 1.5s ease-in-out infinite' }} />
          <div className="flex-1 space-y-3">
            <div className="skeleton-text w-2/3" />
            <div className="skeleton-text w-full" />
            <div className="skeleton-text w-1/2" />
          </div>
        </div>
      </div>
    )
  }

  if (!stats || attendance == null) {
    return (
      <div className="panel">
        <div className="panel-head"><div><div className="eyebrow">ATTENDANCE</div><h3>Attendance summary</h3></div></div>
        <div className="panel-body text-sm text-[var(--color-muted)]">Attendance summary is unavailable.</div>
      </div>
    )
  }

  return (
    <div className="panel">
      <div className="panel-head">
        <div>
          <div className="eyebrow">ATTENDANCE</div>
          <h3>Attendance summary</h3>
        </div>
        <span className="text-[11px] text-emerald-600 bg-emerald-500/10 px-2.5 py-1 rounded-full font-semibold">Live</span>
      </div>
      <div className="health-ring-wrap">
        <div className="health-ring">
          <svg width="120" height="120" viewBox="0 0 120 120" role="img" aria-label={`Average attendance ${attendance.toFixed(1)} percent`}>
            <circle cx="60" cy="60" r="52" fill="none" stroke="var(--color-surface-3)" strokeWidth="8" />
            <circle
              cx="60" cy="60" r="52" fill="none"
              stroke="var(--color-accent)"
              strokeWidth="8"
              strokeDasharray={circumference}
              strokeDashoffset={dashOffset}
              strokeLinecap="round"
              style={{ transition: 'stroke-dashoffset 0.8s ease' }}
            />
          </svg>
          <div className="ring-value">
            <b>{attendance.toFixed(1)}</b>
            <span>%</span>
          </div>
        </div>
        <div className="health-info">
          <h4>{attendance >= stats.threshold ? 'At or above the attendance threshold' : 'Below the attendance threshold'}</h4>
          <p>Average attendance {attendance.toFixed(1)}% · {stats.presentCount} present / {stats.totalRecords} records · Threshold {stats.threshold}%</p>
          <div className="mini-stats">
            <span><b>{stats.totalSessions} sessions</b></span>
            <span><b>{stats.atRiskCount} at risk</b></span>
          </div>
        </div>
      </div>
    </div>
  )
}

function TrendChart({ trend }: { trend: Array<{ month: string; averageAttendance: number }> | null }) {
  const isLive = trend && trend.length > 0
  const data = isLive ? trend.map(p => ({ month: p.month.slice(5), score: p.averageAttendance })) : []
  return (
    <div className="panel">
      <div className="panel-head">
        <div>
          <div className="eyebrow">ATTENDANCE TREND</div>
          <h3>Attendance over time</h3>
        </div>
        <div style={{ fontFamily: 'Manrope, system-ui, sans-serif', fontSize: 22, fontWeight: 800 }}>
          {isLive ? `${trend[trend.length - 1].averageAttendance.toFixed(1)}%` : '—'}
        </div>
      </div>
      {isLive ? (
        <div style={{ height: 200, padding: '12px 16px' }}>
          <ResponsiveContainer width="100%" height="100%">
            <AreaChart data={data}>
              <defs>
                <linearGradient id="gradScore" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="0%" stopColor="var(--color-accent)" stopOpacity={0.2} />
                  <stop offset="100%" stopColor="var(--color-accent)" stopOpacity={0} />
                </linearGradient>
              </defs>
              <XAxis dataKey="month" axisLine={false} tickLine={false} tick={{ fontSize: 11, fill: 'var(--color-muted)' }} />
              <YAxis hide domain={[0, 100]} />
              <Tooltip
                contentStyle={{
                  background: 'var(--color-surface)',
                  border: '1px solid var(--color-border)',
                  borderRadius: 8,
                  fontSize: 12,
                }}
              />
              <Area type="monotone" dataKey="score" stroke="var(--color-accent)" strokeWidth={2} fill="url(#gradScore)" />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      ) : <div role="status" className="panel-body text-sm text-[var(--color-muted)]">Attendance trend data is unavailable.</div>}
    </div>
  )
}

function StatSkeleton() {
  return (
    <div className="stat-grid">
      {Array.from({ length: 4 }).map((_, i) => (
        <div key={i} className="stat-card">
          <div className="skeleton-text w-1/3 mb-3" />
          <div className="skeleton-text w-1/2" style={{ height: 28 }} />
          <div className="skeleton-text w-2/3 mt-2" style={{ height: 12 }} />
        </div>
      ))}
    </div>
  )
}

export const DashboardPage = memo(function DashboardPage() {
  const { navigate } = useApp()
  const { user } = useAuth()
  const greeting = useMemo(() => getTimeGreeting(), [])
  const role = user?.role ?? 'STUDENT'
  const username = user?.username ?? 'Pratik'

  const [stats, setStats] = useState<DashboardStats | null>(null)
  const [trend, setTrend] = useState<Array<{ month: string; averageAttendance: number }> | null>(null)
  const [financeScore, setFinanceScore] = useState<number | undefined>(undefined)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [refreshing, setRefreshing] = useState(false)
  const [lastUpdated, setLastUpdated] = useState<Date | null>(null)

  const fetchStats = useCallback(async (isRefresh = false) => {
    if (isRefresh) setRefreshing(true)
    else setLoading(true)
    setError(null)
    try {
      const [data, trendDataLive, finDash] = await Promise.all([
        attendanceApi.getDashboardStats(),
        attendanceApi.getDashboardTrend().catch(() => null),
        financeApi.getDashboard().catch(() => null),
      ])
      setStats(data)
      if (trendDataLive?.points) setTrend(trendDataLive.points)
      if (finDash?.collectionRate !== undefined) setFinanceScore(finDash.collectionRate)
      setLastUpdated(new Date())
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to load dashboard'
      const code = err && typeof err === 'object' && 'status' in err ? (err as { status: number }).status : 0
      if (code === 401) setError('Session expired — please log in again.')
      else if (code === 403) setError('Access restricted — you do not have permission to view attendance analytics.')
      else setError(msg)
    } finally {
      setLoading(false)
      setRefreshing(false)
    }
  }, [])

  useEffect(() => { fetchStats() }, [fetchStats])

  const roleLabel = useMemo(() => {
    switch (role) {
      case 'STUDENT': return 'Your overview'
      case 'FACULTY': return 'Faculty overview'
      case 'HOD': return 'Department overview'
      case 'ADMIN': return 'Institution overview'
      case 'PRINCIPAL': return 'Executive overview'
      default: return 'Overview'
    }
  }, [role])

  return (
    <div className="animate-fade-in">
      <div className="page-hero flex items-start justify-between flex-wrap gap-4">
        <div>
          <div className="eyebrow"><span className="live-dot" /> CAMPUS OVERVIEW · {roleLabel.toUpperCase()}</div>
          <h1>{greeting}, {username}.</h1>
          <p>{role === 'STUDENT' ? 'Your attendance, schedule and alerts — at a glance.' : 'Review attendance, sessions, and recent academic activity.'}</p>
          {lastUpdated && !loading && !error && (
            <div className="flex items-center gap-2 mt-2 text-[11px] text-emerald-600 bg-emerald-500/10 px-3 py-1.5 rounded-full w-fit">
              <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse" />
              Live attendance · Updated {lastUpdated.toLocaleTimeString()} · {stats?.totalSessions ?? 0} sessions
            </div>
          )}
        </div>
        <div className="flex gap-2">
          <button className="btn btn-secondary" onClick={() => fetchStats(true)} disabled={refreshing} aria-label="Refresh dashboard">
            <RefreshCw size={16} className={refreshing ? 'animate-spin' : ''} /> {refreshing ? 'Refreshing…' : 'Refresh'}
          </button>
          <button className="btn btn-secondary" onClick={() => navigate('AI Copilot')}>
            <Bot size={16} /> Ask Campus Copilot
          </button>
        </div>
      </div>

      {error && (
        <div className="flex items-center gap-3 mb-4 p-3 rounded-xl border border-red-200 bg-red-50 dark:bg-red-500/10 dark:border-red-500/20 text-[13px] text-red-700 dark:text-red-300">
          <AlertCircle size={16} className="shrink-0" />
          <span className="flex-1">{error}</span>
          <button className="btn btn-secondary text-[12px] shrink-0" onClick={() => fetchStats()}>Retry</button>
        </div>
      )}

      {loading ? <StatSkeleton /> : stats ? (
        <div className="stat-grid">
          <div className="stat-card">
            <div className="label flex items-center gap-1.5"><Activity size={12} /> Avg attendance</div>
            <div className="value" style={{ color: stats.averageAttendance < stats.threshold ? 'var(--color-red)' : stats.averageAttendance < 80 ? 'var(--color-amber)' : 'var(--color-green)' }}>{stats.averageAttendance.toFixed(1)}%</div>
            <div className={`trend ${stats.averageAttendance >= 75 ? 'up' : 'down'}`}>{stats.presentCount} present / {stats.totalRecords} records</div>
          </div>
          <div className="stat-card">
            <div className="label flex items-center gap-1.5"><CalendarCheck size={12} /> Sessions</div>
            <div className="value">{stats.totalSessions}</div>
            <div className="trend neutral">{stats.totalRecords} attendance records</div>
          </div>
          <div className="stat-card">
            <div className="label flex items-center gap-1.5"><TriangleAlert size={12} /> At-risk</div>
            <div className="value" style={{ color: stats.atRiskCount > 0 ? 'var(--color-red)' : undefined }}>{stats.atRiskCount}</div>
            <div className={`trend ${stats.atRiskCount > 0 ? 'down' : 'up'}`}>Below {stats.threshold}% threshold</div>
          </div>
          <div className="stat-card">
            <div className="label flex items-center gap-1.5"><BookOpen size={12} /> Threshold</div>
            <div className="value">{stats.threshold}%</div>
            <div className="trend neutral">{stats.excusedCount} excused · {stats.absentCount} absent</div>
          </div>
        </div>
      ) : null}

      {!loading && stats && stats.departmentBreakdown.length > 0 && (
        <div className="panel mb-4">
          <div className="panel-head">
            <div>
              <div className="eyebrow">ATTENDANCE BY DEPARTMENT — LIVE</div>
              <h3>Department attendance</h3>
            </div>
          </div>
          <div className="p-4 space-y-3">
            {stats.departmentBreakdown.map(d => (
              <div key={d.departmentCode} className="flex items-center gap-3">
                <div className="w-10 text-[12px] font-bold text-[var(--color-muted)]">{d.departmentCode}</div>
                <div className="flex-1">
                  <div className="flex justify-between text-[12px] mb-1">
                    <span className="font-semibold">{d.departmentName}</span>
                    <span className={d.averageAttendance < (stats.threshold) ? 'text-red-500 font-bold' : d.averageAttendance < 80 ? 'text-amber-600 font-semibold' : 'text-emerald-600 font-semibold'}>{d.averageAttendance.toFixed(1)}%</span>
                  </div>
                  <div className="h-1.5 rounded-full bg-[var(--color-surface-3)] overflow-hidden">
                    <div className="h-full rounded-full transition-all duration-500" style={{ width: `${Math.min(100, d.averageAttendance)}%`, background: d.averageAttendance < stats.threshold ? 'var(--color-red)' : d.averageAttendance < 80 ? 'var(--color-amber)' : 'var(--color-green)' }} />
                  </div>
                </div>
                <div className="text-[11px] text-[var(--color-muted)] w-20 text-right">{d.presentCount}/{d.totalRecords}</div>
              </div>
            ))}
          </div>
        </div>
      )}

      {role === 'STUDENT' && (
        <div className="panel mb-4 border-dashed">
          <div className="panel-body flex items-start gap-3">
            <div className="w-9 h-9 rounded-lg bg-blue-500/10 text-blue-600 grid place-items-center shrink-0"><Users size={16} /></div>
            <div>
              <div className="font-bold text-[13px]" style={{ fontFamily: 'Manrope, system-ui, sans-serif' }}>Student view</div>
              <p className="text-[12px] text-[var(--color-muted)] mt-1">Your personal attendance is available under <button className="underline font-semibold text-[var(--color-accent)]" onClick={() => navigate('My Attendance')}>My Attendance</button>.</p>
            </div>
          </div>
        </div>
      )}
      {role === 'FACULTY' && stats && (
        <div className="panel mb-4 border-dashed">
          <div className="panel-body flex items-start gap-3">
            <div className="w-9 h-9 rounded-lg bg-amber-500/10 text-amber-600 grid place-items-center shrink-0"><LayoutDashboard size={16} /></div>
            <div>
              <div className="font-bold text-[13px]" style={{ fontFamily: 'Manrope, system-ui, sans-serif' }}>Faculty view</div>
              <p className="text-[12px] text-[var(--color-muted)] mt-1">You see institution attendance intelligence here. To mark attendance for your sections, go to <button className="underline font-semibold text-[var(--color-accent)]" onClick={() => navigate('Attendance')}>Attendance → Take Attendance</button>. Section-scoped filtering by assigned faculty is enforced on the backend for write operations.</p>
            </div>
          </div>
        </div>
      )}

      {!loading && stats && stats.recentSessions.length > 0 && (
        <div className="panel mb-4">
          <div className="panel-head">
            <div>
              <div className="eyebrow">RECENT ACTIVITY — LIVE</div>
              <h3>Recent sessions</h3>
            </div>
            <button className="btn btn-ghost text-[12px]" onClick={() => navigate('Attendance')}>View all <ArrowUpRight size={13} /></button>
          </div>
          <div className="divide-y divide-[var(--color-border)]">
            {stats.recentSessions.map(s => (
              <div key={s.id} className="flex items-center gap-3 px-4 py-3 hover:bg-[var(--color-surface-2)] transition-colors">
                <div className="w-8 h-8 rounded-lg bg-[var(--color-surface-3)] grid place-items-center text-[11px] font-bold">{s.courseCode.slice(0, 3)}</div>
                <div className="flex-1 min-w-0">
                  <div className="text-[13px] font-semibold truncate">{s.courseCode} · {s.sectionName}</div>
                  <div className="text-[11px] text-[var(--color-muted)]">{s.sessionDate}{s.startTime ? ` · ${s.startTime}` : ''} · {s.facultyName}</div>
                </div>
                <span className={`text-[11px] font-semibold px-2 py-1 rounded-full shrink-0 ${s.status === 'COMPLETED' ? 'bg-emerald-500/10 text-emerald-600' : s.status === 'IN_PROGRESS' ? 'bg-blue-500/10 text-blue-600' : 'bg-zinc-500/10 text-zinc-600'}`}>{s.status}</span>
              </div>
            ))}
          </div>
        </div>
      )}

      <div className="dashboard-grid">
        <HealthRing stats={stats} loading={loading} />
        <TrendChart trend={trend} />
        <div className="panel">
          <div className="panel-head"><div><div className="eyebrow">FINANCE</div><h3>Fee collection</h3></div></div>
          <div className="panel-body">
            {financeScore === undefined ? <p className="text-sm text-[var(--color-muted)]">Collection rate is unavailable.</p> : <p className="text-3xl font-bold">{financeScore}%</p>}
          </div>
        </div>
      </div>
    </div>
  )
})
