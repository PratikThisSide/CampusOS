import { useState, useEffect } from 'react'
import { Award, GraduationCap, UserCheck } from 'lucide-react'
import { studentPortalApi, type StudentDashboardOverview } from '@/api/studentPortal'
import { StudentDataUnavailable } from '../StudentDataUnavailable'
import { GpaSimulatorModal } from '../GpaSimulatorModal'

export function StudentProfileView() {
  const [loading, setLoading] = useState(true)
  const [overview, setOverview] = useState<StudentDashboardOverview | null>(null)
  const [simulatorOpen, setSimulatorOpen] = useState(false)

  useEffect(() => {
    studentPortalApi.getDashboardOverview()
      .then(setOverview)
      .catch((error: unknown) => console.error('Failed to load student profile:', error))
      .finally(() => setLoading(false))
  }, [])

  if (loading) {
    return <div className="p-6 text-sm text-[var(--color-muted)]">Loading student profile...</div>
  }
  if (!overview) return <StudentDataUnavailable section="Student profile" />

  const cgpa = overview.cgpa == null ? '—' : Number(overview.cgpa).toFixed(2)
  const attendance = overview.attendancePercentage == null ? '—' : Number(overview.attendancePercentage).toFixed(1) + '%'

  return (
    <div className="space-y-6 animate-fade-in pb-12">
      <header className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-black tracking-tight text-[var(--color-text)]">My Profile</h1>
          <p className="text-sm text-[var(--color-muted)] mt-1">Identity and academic summary from your authenticated student record.</p>
          <p className="text-sm text-[var(--color-text)] mt-3">
            {overview.studentName || 'Student'} · {overview.enrollmentNo || 'Enrollment number unavailable'}
          </p>
          <p className="text-xs text-[var(--color-muted)] mt-1">
            {overview.department || 'Department unavailable'} · Semester {overview.currentSemester ?? '—'}
          </p>
        </div>
        <button type="button" onClick={() => setSimulatorOpen(true)} className="px-4 py-2 rounded-xl bg-[var(--color-accent)] text-white font-semibold text-xs">
          Simulate target CGPA
        </button>
      </header>

      <section className="grid grid-cols-1 md:grid-cols-3 gap-4" aria-label="Academic summary">
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="flex items-center gap-2 text-xs text-[var(--color-muted)]"><Award size={16} /> Official CGPA</div>
          <div className="text-2xl font-bold font-mono mt-3">{cgpa}</div>
        </div>
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="flex items-center gap-2 text-xs text-[var(--color-muted)]"><UserCheck size={16} /> Attendance</div>
          <div className="text-2xl font-bold font-mono mt-3">{attendance}</div>
        </div>
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="flex items-center gap-2 text-xs text-[var(--color-muted)]"><GraduationCap size={16} /> Credits</div>
          <div className="text-2xl font-bold font-mono mt-3">
            {overview.completedCredits ?? '—'} / {overview.requiredCredits ?? '—'}
          </div>
        </div>
      </section>

      <p className="text-sm text-[var(--color-muted)]">
        Contact, advisor, residence and emergency-contact details are not yet returned by the student profile API.
      </p>

      <GpaSimulatorModal isOpen={simulatorOpen} onClose={() => setSimulatorOpen(false)} />
    </div>
  )
}