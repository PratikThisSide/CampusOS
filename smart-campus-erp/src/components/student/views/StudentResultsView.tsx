import { useState, useEffect } from 'react'
import { Award, Calculator } from 'lucide-react'
import { studentPortalApi, type StudentResultsSummary, type AnonymousCgpaBenchmark } from '@/api/studentPortal'
import { GpaSimulatorModal } from '../GpaSimulatorModal'
import { StudentDataUnavailable } from '../StudentDataUnavailable'

export function StudentResultsView() {
  const [loading, setLoading] = useState(true)
  const [summary, setSummary] = useState<StudentResultsSummary | null>(null)
  const [benchmark, setBenchmark] = useState<AnonymousCgpaBenchmark | null>(null)
  const [simulatorOpen, setSimulatorOpen] = useState(false)
  const [activeSemester, setActiveSemester] = useState<number | null>(null)

  useEffect(() => {
    Promise.all([
      studentPortalApi.getResultsSummary(),
      studentPortalApi.getCgpaBenchmarks().catch(() => null),
    ])
      .then(([results, cohort]) => {
        setSummary(results)
        setBenchmark(cohort)
        setActiveSemester(results.resultsBySemester[0]?.semesterNumber ?? null)
      })
      .catch((error: unknown) => console.error('Failed to load academic results:', error))
      .finally(() => setLoading(false))
  }, [])

  if (loading) {
    return <div className="p-6 text-sm text-[var(--color-muted)]">Loading academic results...</div>
  }
  if (!summary) return <StudentDataUnavailable section="Academic results" />

  const selectedSemester = summary.resultsBySemester.find((item) => item.semesterNumber === activeSemester)
    ?? summary.resultsBySemester[0]
  const cgpa = summary.cumulativeGpa == null ? '—' : Number(summary.cumulativeGpa).toFixed(2)
  const percentile = benchmark?.isCohortSufficient ? benchmark.cohortPercentileRank : null

  return (
    <div className="space-y-6 animate-fade-in pb-12">
      <header className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-black tracking-tight text-[var(--color-text)]">My Academic Results</h1>
          <p className="text-sm text-[var(--color-muted)] mt-1">Published results and official GPA values from your student record.</p>
        </div>
        <button type="button" onClick={() => setSimulatorOpen(true)} className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-[var(--color-accent)] text-white text-xs font-semibold">
          <Calculator size={16} /> Simulate target GPA
        </button>
      </header>

      <section className="grid grid-cols-1 md:grid-cols-3 gap-4" aria-label="Results summary">
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="flex items-center gap-2 text-xs text-[var(--color-muted)]"><Award size={16} /> Cumulative CGPA</div>
          <div className="text-3xl font-bold font-mono mt-3">{cgpa}</div>
        </div>
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="text-xs text-[var(--color-muted)]">Completed credits</div>
          <div className="text-3xl font-bold font-mono mt-3">{summary.completedCredits}</div>
        </div>
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="text-xs text-[var(--color-muted)]">Active backlogs</div>
          <div className="text-3xl font-bold font-mono mt-3">{summary.activeBacklogs}</div>
        </div>
      </section>

      <section className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h2 className="text-sm font-bold">Published results by semester</h2>
          <span className="text-xs text-[var(--color-muted)]">
            {percentile == null ? 'Cohort comparison unavailable' : 'Anonymous cohort percentile: ' + percentile}
          </span>
        </div>

        {summary.resultsBySemester.length === 0 ? (
          <p className="text-sm text-[var(--color-muted)]">No published semester results are available.</p>
        ) : (
          <>
            <div className="flex flex-wrap gap-2" role="group" aria-label="Select semester">
              {summary.resultsBySemester.map((semester) => (
                <button
                  key={semester.semesterNumber}
                  type="button"
                  aria-pressed={selectedSemester?.semesterNumber === semester.semesterNumber}
                  onClick={() => setActiveSemester(semester.semesterNumber)}
                  className="px-3 py-2 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] text-sm"
                >
                  Semester {semester.semesterNumber} · SGPA {Number(semester.sgpa).toFixed(2)}
                </button>
              ))}
            </div>

            {selectedSemester && (
              <div className="overflow-x-auto">
                <table className="w-full text-left text-sm">
                  <thead><tr className="border-b border-[var(--color-border)] text-[var(--color-muted)]">
                    <th className="py-2 pr-3">Course</th><th className="py-2 pr-3">Credits</th><th className="py-2 pr-3">Grade</th><th className="py-2">Status</th>
                  </tr></thead>
                  <tbody>
                    {selectedSemester.results.map((result) => (
                      <tr key={result.courseCode + '-' + result.attemptNumber} className="border-b border-[var(--color-border)]">
                        <td className="py-2 pr-3">{result.courseCode} · {result.courseName}</td>
                        <td className="py-2 pr-3">{result.credits}</td>
                        <td className="py-2 pr-3">{result.grade || '—'}</td>
                        <td className="py-2">{result.resultStatus}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </>
        )}
      </section>

      <GpaSimulatorModal isOpen={simulatorOpen} onClose={() => setSimulatorOpen(false)} />
    </div>
  )
}