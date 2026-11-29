import { useState, useEffect } from 'react'
import { GraduationCap, TrendingUp } from 'lucide-react'
import { studentPortalApi, type CreditCompletionProgress } from '@/api/studentPortal'
import { StudentDataUnavailable } from '../StudentDataUnavailable'

export function StudentProgressView() {
  const [loading, setLoading] = useState(true)
  const [progress, setProgress] = useState<CreditCompletionProgress | null>(null)

  useEffect(() => {
    studentPortalApi.getCreditProgress()
      .then(setProgress)
      .catch((error: unknown) => console.error('Failed to load degree progress:', error))
      .finally(() => setLoading(false))
  }, [])

  if (loading) {
    return <div className="p-6 text-sm text-[var(--color-muted)]">Loading degree progression...</div>
  }
  if (!progress) return <StudentDataUnavailable section="Degree progress" />

  const percentage = progress.completionPercentage != null && Number.isFinite(progress.completionPercentage)
    ? Math.max(0, Math.min(100, progress.completionPercentage))
    : null

  return (
    <div className="space-y-6 animate-fade-in pb-12">
      <header className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
        <div className="flex items-center gap-2">
          <GraduationCap size={18} className="text-[var(--color-accent)]" />
          <h1 className="text-2xl font-black tracking-tight text-[var(--color-text)]">My Degree Progress</h1>
        </div>
        <p className="text-sm text-[var(--color-muted)] mt-2">Credit totals from your academic record. Completion estimates require an institutional graduation-credit policy.</p>
      </header>

      <section className="grid grid-cols-1 md:grid-cols-4 gap-4" aria-label="Degree progress summary">
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="text-xs text-[var(--color-muted)]">Completed credits</div>
          <div className="text-3xl font-bold font-mono mt-2">{progress.completedCredits}</div>
        </div>
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="text-xs text-[var(--color-muted)]">Registered credits</div>
          <div className="text-3xl font-bold font-mono mt-2">{progress.registeredCredits}</div>
        </div>
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="text-xs text-[var(--color-muted)]">Credits remaining</div>
          <div className="text-3xl font-bold font-mono mt-2">{progress.remainingCredits ?? '—'}</div>
        </div>
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="text-xs text-[var(--color-muted)]">Graduation requirement</div>
          <div className="text-3xl font-bold font-mono mt-2">{progress.graduationRequirementCredits ?? '—'}</div>
        </div>
      </section>

      <section className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] space-y-4">
        <div className="flex items-center justify-between gap-4">
          <div className="flex items-center gap-2 text-sm font-semibold"><TrendingUp size={16} /> Degree completion</div>
          <span className="font-mono text-sm">{percentage == null ? '—' : percentage + '%'}</span>
        </div>
        <div className="w-full bg-[var(--color-surface-2)] rounded-full h-3 overflow-hidden" role={percentage == null ? undefined : 'progressbar'} aria-label={percentage == null ? undefined : 'Degree completion'} aria-valuemin={percentage == null ? undefined : 0} aria-valuemax={percentage == null ? undefined : 100} aria-valuenow={percentage ?? undefined}>
          <div className="bg-[var(--color-accent)] h-full rounded-full" style={{ width: (percentage ?? 0) + '%' }} />
        </div>
        <div className="flex flex-wrap justify-between gap-2 text-sm text-[var(--color-muted)]">
          <span>Status: {progress.status === 'UNAVAILABLE' ? 'Unavailable' : (progress.status || 'Unavailable')}</span>
          <span>Projected graduation: {progress.projectedGraduationSemester || 'Unavailable'}</span>
        </div>
      </section>
    </div>
  )
}
