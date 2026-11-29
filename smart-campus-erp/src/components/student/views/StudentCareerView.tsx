import { useState, useEffect } from 'react'
import { studentPortalApi, type StudentCareerReadiness } from '@/api/studentPortal'
import { StudentDataUnavailable } from '../StudentDataUnavailable'

export function StudentCareerView() {
  const [loading, setLoading] = useState(true)
  const [career, setCareer] = useState<StudentCareerReadiness | null>(null)

  useEffect(() => {
    studentPortalApi.getCareerReadiness()
      .then(setCareer)
      .catch(console.error)
      .finally(() => setLoading(false))
  }, [])

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[400px] gap-3">
        <div className="w-8 h-8 rounded-full border-2 border-[var(--color-accent)] border-t-transparent animate-spin" />
        <span className="text-sm text-[var(--color-muted)]">Loading career & placement analytics...</span>
      </div>
    )
  }

  if (!career) return <StudentDataUnavailable section="Career readiness" />

  const score = career.placementReadinessScore
  const percentile = career.isCohortSufficient ? career.cohortPercentileRank : null
  const eligibleDrives = career.eligibleDrivesCount
  const activeApps = career.activeApplicationsCount

  return (
    <div className="space-y-6 animate-fade-in pb-12">
      {/* Header */}
      <div className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
        <h1 className="text-2xl font-black tracking-tight text-[var(--color-text)]">My Career & Placement Center</h1>
        <p className="text-xs md:text-sm text-[var(--color-muted)] mt-1">
          Placement readiness diagnostics, campus drive eligibility, and interview credentials.
        </p>
      </div>

      {/* Vitals */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="text-xs text-[var(--color-muted)] font-medium">Placement Readiness</div>
          <div className="text-3xl font-black text-emerald-400 font-mono mt-2">{score != null ? score + '%' : '—'}</div>
          <div className="text-[11px] text-[var(--color-muted)] font-medium mt-1">{career.readinessCategory || 'Readiness category unavailable'}</div>
        </div>

        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="text-xs text-[var(--color-muted)] font-medium">Class Percentile (k ≥ 5)</div>
          <div className="text-3xl font-black text-purple-400 font-mono mt-2">{percentile == null ? '—' : 'Top ' + (100 - percentile) + '%'}</div>
          <div className="text-[11px] text-[var(--color-muted)] mt-1">{career.isCohortSufficient ? 'Anonymous cohort comparison' : 'Cohort comparison unavailable'}</div>
        </div>

        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="text-xs text-[var(--color-muted)] font-medium">Eligible Campus Drives</div>
          <div className="text-3xl font-black text-blue-400 font-mono mt-2">{eligibleDrives}</div>
          <div className="text-[11px] text-[var(--color-muted)] mt-1">Eligible drives in your current record</div>
        </div>

        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="text-xs text-[var(--color-muted)] font-medium">Active Applications</div>
          <div className="text-3xl font-black text-[var(--color-text)] font-mono mt-2">{activeApps}</div>
          <div className="text-[11px] text-[var(--color-muted)] font-medium mt-1">Applications in your current record</div>
        </div>
      </div>

      {/* Verified Skills */}
      <div className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] space-y-4">
        <h2 className="text-sm font-bold text-[var(--color-text)]">Skills and competencies</h2>
        <p className="text-sm text-[var(--color-muted)]">Detailed verified skill records are not yet connected to the student portal.</p>
      </div>
    </div>
  )
}
