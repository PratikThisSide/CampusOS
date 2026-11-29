import { useState, useEffect } from 'react'
import { Sparkles, UserCheck } from 'lucide-react'
import { studentPortalApi, type StudentInterventionOutcomeStats, type StudentInterventionRecord } from '@/api/studentPortal'
import { StudentDataUnavailable } from '../StudentDataUnavailable'

export function StudentInterventionsView() {
  const [loading, setLoading] = useState(true)
  const [interventions, setInterventions] = useState<StudentInterventionRecord[]>([])
  const [outcomes, setOutcomes] = useState<StudentInterventionOutcomeStats | null>(null)
  const [failed, setFailed] = useState(false)

  useEffect(() => {
    Promise.all([studentPortalApi.getInterventions(), studentPortalApi.getInterventionOutcomeStats()])
      .then(([items, stats]) => {
        setInterventions(items)
        setOutcomes(stats)
      })
      .catch(() => setFailed(true))
      .finally(() => setLoading(false))
  }, [])

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[400px] gap-3">
        <div className="w-8 h-8 rounded-full border-2 border-[var(--color-accent)] border-t-transparent animate-spin" />
        <span className="text-sm text-[var(--color-muted)]">Loading support & intervention history...</span>
      </div>
    )
  }
  if (failed) return <StudentDataUnavailable section="Academic support records" />

  const outcomeAvailable = outcomes?.status === 'AVAILABLE'

  return (
    <div className="space-y-6 animate-fade-in pb-12">
      {/* Header */}
      <div className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
        <h1 className="text-2xl font-black tracking-tight text-[var(--color-text)]">My Academic Support & Interventions</h1>
        <p className="text-xs md:text-sm text-[var(--color-muted)] mt-1">
          Personalized faculty mentoring sessions and academic assistance records.
        </p>
      </div>

      {/* Anonymous Outcome Benchmark Banner */}
      <div className="p-5 rounded-2xl bg-gradient-to-r from-blue-900/25 to-purple-900/25 border border-blue-500/20 flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div className="space-y-1">
          <div className="flex items-center gap-2 text-xs font-bold text-blue-400">
            <Sparkles size={15} />
            <span>Anonymous Institutional Cohort Outcome (k ≥ 5)</span>
          </div>
          <p className="text-xs text-[var(--color-text)] font-medium">
            {outcomeAvailable ? outcomes.message : (outcomes?.message || 'Institutional outcome statistics are unavailable.')}
          </p>
        </div>
        <div className="px-4 py-2 rounded-xl bg-[var(--color-surface)] border border-[var(--color-border)] text-xs font-mono font-bold text-[var(--color-text)] self-start md:self-auto">
          {outcomeAvailable && outcomes.averageScoreDeltaPercentage != null
            ? `${outcomes.averageScoreDeltaPercentage > 0 ? '+' : ''}${outcomes.averageScoreDeltaPercentage.toFixed(1)}% average change · n=${outcomes.sampleSize}`
            : 'Measured average unavailable'}
        </div>
      </div>

      {/* Active / Past Interventions */}
      <div className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] space-y-4">
        <h2 className="text-sm font-bold text-[var(--color-text)]">Intervention Records</h2>
        {interventions.length > 0 ? (
          <div className="space-y-3">
            {interventions.map((item, idx) => (
              <div
                key={idx}
                className="p-4 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] flex items-start justify-between gap-4"
              >
                <div className="space-y-1">
                  <div className="text-xs font-bold text-[var(--color-text)]">{item.title || item.interventionType}</div>
                  {item.notes && <div className="text-xs text-[var(--color-muted)]">{item.notes}</div>}
                  <div className="text-[11px] text-[var(--color-muted)] flex items-center gap-2 pt-1">
                    <UserCheck size={13} />
                    <span>Faculty: {item.facultyName || 'Unassigned'}</span>
                  </div>
                </div>
                <span className="px-2.5 py-0.5 rounded text-[10px] font-bold bg-emerald-500/15 text-emerald-400 border border-emerald-500/30">
                  {item.status || 'Status unavailable'}
                </span>
              </div>
            ))}
          </div>
        ) : (
          <div className="p-8 rounded-xl bg-[var(--color-surface-2)] text-center text-xs text-[var(--color-muted)]">
            No intervention records were found for this student.
          </div>
        )}
      </div>
    </div>
  )
}
