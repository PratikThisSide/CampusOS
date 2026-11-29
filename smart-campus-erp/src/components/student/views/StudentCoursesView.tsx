import { useEffect, useState } from 'react'
import { BookOpen, CheckCircle2 } from 'lucide-react'
import { studentPortalApi, type StudentCourse } from '@/api/studentPortal'
import { StudentDataUnavailable } from '../StudentDataUnavailable'

export function StudentCoursesView() {
  const [courses, setCourses] = useState<StudentCourse[]>([])
  const [loading, setLoading] = useState(true)
  const [failed, setFailed] = useState(false)

  useEffect(() => {
    let active = true
    studentPortalApi.getCourses()
      .then((items) => { if (active) setCourses(items) })
      .catch(() => { if (active) setFailed(true) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [])

  if (loading) return <div className="p-6 text-sm text-[var(--color-muted)]">Loading enrolled courses…</div>
  if (failed) return <StudentDataUnavailable section="Enrolled courses" />

  const totalCredits = courses.reduce((total, course) => total + (course.credits ?? 0), 0)

  return (
    <div className="space-y-6 animate-fade-in pb-12">
      <div className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] flex flex-col md:flex-row md:items-center md:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-black tracking-tight text-[var(--color-text)]">My Enrolled Courses</h1>
          <p className="text-xs md:text-sm text-[var(--color-muted)] mt-1">Courses enrolled for the active academic term.</p>
        </div>
        <div className="px-4 py-2 rounded-xl bg-[var(--color-accent)]/15 border border-[var(--color-accent)]/30 text-xs font-mono font-bold text-[var(--color-accent)] self-start md:self-auto">
          {courses.length} courses · {totalCredits} credits
        </div>
      </div>

      {courses.length === 0 ? (
        <div className="p-8 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] text-center">
          <BookOpen className="mx-auto mb-3 text-[var(--color-muted)]" size={22} />
          <p className="text-sm font-semibold text-[var(--color-text)]">No active enrollments found</p>
          <p className="text-xs text-[var(--color-muted)] mt-1">Your course list will appear when enrollments are recorded for the active term.</p>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {courses.map((course) => (
            <div key={course.id} className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] flex flex-col justify-between space-y-3">
              <div>
                <div className="flex items-center justify-between gap-3">
                  <span className="font-mono font-bold text-xs text-[var(--color-accent)]">{course.code}</span>
                  <span className="px-2.5 py-0.5 rounded-full text-[10px] font-bold bg-[var(--color-surface-2)] text-[var(--color-muted)] border border-[var(--color-border)]">
                    {course.credits == null ? 'Credits unavailable' : `${course.credits} credits`}
                  </span>
                </div>
                <h2 className="text-sm font-bold text-[var(--color-text)] mt-2">{course.name}</h2>
                {course.description && <p className="text-xs text-[var(--color-muted)] leading-relaxed mt-2">{course.description}</p>}
              </div>
              <div className="pt-3 border-t border-[var(--color-border)] flex items-center justify-between text-[11px] text-[var(--color-muted)]">
                <span className="inline-flex items-center gap-1.5 font-medium text-emerald-400"><CheckCircle2 size={13} /> Enrollment recorded</span>
                <span>{course.semesterOffered == null ? 'Semester unavailable' : `Semester ${course.semesterOffered}`}</span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
