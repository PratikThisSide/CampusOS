import { useCallback, useEffect, useState } from 'react'
import {
  AlertCircle,
  ArrowDownRight,
  ArrowUpRight,
  Calculator,
  Info,
  Play,
  Plus,
  Trash2,
  X,
} from 'lucide-react'
import {
  studentPortalApi,
  type CourseSimulationOption,
  type GpaSimulationResponse,
} from '@/api/studentPortal'

interface GpaSimulatorModalProps {
  isOpen: boolean
  onClose: () => void
}

interface Scenario {
  id: string
  name: string
  expectedMarks: Record<string, string>
  result?: GpaSimulationResponse
}

let scenarioSequence = 0
const MAX_SCENARIOS = 3

function createScenario(name: string, courses: CourseSimulationOption[], source?: Scenario): Scenario {
  return {
    id: `gpa-scenario-${++scenarioSequence}`,
    name,
    expectedMarks: Object.fromEntries(courses.map(course => [
      course.courseCode,
      source?.expectedMarks[course.courseCode] ?? '',
    ])),
  }
}

function formatGpa(value: number) {
  return Number(value).toFixed(2)
}

export function GpaSimulatorModal({ isOpen, onClose }: GpaSimulatorModalProps) {
  const [courses, setCourses] = useState<CourseSimulationOption[]>([])
  const [scenarios, setScenarios] = useState<Scenario[]>([])
  const [activeScenarioId, setActiveScenarioId] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)
  const [calculatingScenarioId, setCalculatingScenarioId] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)

  const activeScenario = scenarios.find(scenario => scenario.id === activeScenarioId) ?? null
  const completedScenarios = scenarios.filter(scenario => scenario.result)
  const comparisonHasDifferentBaselines = new Set(
    completedScenarios.map(scenario => formatGpa(scenario.result!.currentCgpa))
  ).size > 1

  const loadCourses = useCallback(async () => {
    setLoading(true)
    setError(null)
    setCourses([])
    setScenarios([])
    setActiveScenarioId(null)
    try {
      const options = await studentPortalApi.getSimulationOptions()
      setCourses(options)
      if (options.length > 0) {
        const initialScenario = createScenario('Scenario 1', options)
        setScenarios([initialScenario])
        setActiveScenarioId(initialScenario.id)
      }
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Unable to load your active course registrations.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    if (isOpen) void loadCourses()
  }, [isOpen, loadCourses])

  const updateScenarioName = (scenarioId: string, name: string) => {
    setScenarios(previous => previous.map(scenario =>
      scenario.id === scenarioId ? { ...scenario, name } : scenario
    ))
  }

  const updateExpectedMarks = (scenarioId: string, courseCode: string, value: string) => {
    setError(null)
    setScenarios(previous => previous.map(scenario => scenario.id === scenarioId
      ? {
          ...scenario,
          expectedMarks: { ...scenario.expectedMarks, [courseCode]: value },
          result: undefined,
        }
      : scenario
    ))
  }

  const addScenario = () => {
    if (scenarios.length >= MAX_SCENARIOS) return
    const next = createScenario(`Scenario ${scenarios.length + 1}`, courses, activeScenario ?? undefined)
    setScenarios(previous => [...previous, next])
    setActiveScenarioId(next.id)
    setError(null)
  }

  const removeActiveScenario = () => {
    if (!activeScenario || scenarios.length <= 1) return
    const remaining = scenarios.filter(scenario => scenario.id !== activeScenario.id)
    setScenarios(remaining)
    setActiveScenarioId(remaining[0].id)
    setError(null)
  }

  const runSimulation = async () => {
    if (!activeScenario) return

    const inputs = courses.map(course => {
      const value = activeScenario.expectedMarks[course.courseCode]?.trim() ?? ''
      const expectedMarks = value === '' ? Number.NaN : Number(value)
      return { courseCode: course.courseCode, expectedMarks }
    })
    if (inputs.some(input => !Number.isFinite(input.expectedMarks) || input.expectedMarks < 0 || input.expectedMarks > 100)) {
      setError('Enter an expected mark from 0 to 100 for every active course before calculating.')
      return
    }

    setError(null)
    setCalculatingScenarioId(activeScenario.id)
    try {
      const result = await studentPortalApi.simulateGpa(inputs)
      setScenarios(previous => previous.map(scenario =>
        scenario.id === activeScenario.id ? { ...scenario, result } : scenario
      ))
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Unable to calculate this scenario.')
    } finally {
      setCalculatingScenarioId(null)
    }
  }

  if (!isOpen) return null

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-sm animate-fade-in">
      <div className="relative w-full max-w-5xl bg-[var(--color-surface)] border border-[var(--color-border)] rounded-2xl shadow-2xl flex flex-col max-h-[92vh] overflow-hidden">
        <div className="flex items-center justify-between px-6 py-4 border-b border-[var(--color-border)] bg-[var(--color-surface-2)]">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-[var(--color-accent)]/15 text-[var(--color-accent)] flex items-center justify-center">
              <Calculator size={22} />
            </div>
            <div>
              <h2 className="text-lg font-bold">Academic Recovery Simulator</h2>
              <p className="text-xs text-[var(--color-muted)]">Compare temporary score plans for your active courses.</p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close simulator"
            className="p-2 rounded-lg hover:bg-[var(--color-surface)] text-[var(--color-muted)] hover:text-[var(--color-text)] transition-colors"
          >
            <X size={20} />
          </button>
        </div>

        {error && (
          <div role="alert" className="mx-6 mt-4 p-3 rounded-lg bg-rose-500/15 border border-rose-500/30 text-rose-300 text-xs flex items-center justify-between gap-3">
            <span className="flex items-center gap-2"><AlertCircle size={16} />{error}</span>
            {courses.length === 0 && !loading && (
              <button type="button" onClick={() => void loadCourses()} className="font-bold underline">Retry</button>
            )}
          </div>
        )}

        <div className="flex-1 overflow-y-auto px-6 py-5 space-y-5">
          {loading ? (
            <div className="py-14 text-center text-sm text-[var(--color-muted)]">Loading your active course registrations…</div>
          ) : courses.length === 0 ? (
            <div className="py-12 px-6 rounded-xl border border-dashed border-[var(--color-border)] text-center">
              <h3 className="font-bold text-sm">No active course registrations found</h3>
              <p className="text-xs text-[var(--color-muted)] mt-2">The simulator needs your current enrolled courses and their official credits.</p>
            </div>
          ) : activeScenario ? (
            <>
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div className="flex flex-wrap gap-2" role="tablist" aria-label="Score scenarios">
                  {scenarios.map((scenario, index) => (
                    <button
                      type="button"
                      role="tab"
                      aria-selected={scenario.id === activeScenario.id}
                      key={scenario.id}
                      onClick={() => { setActiveScenarioId(scenario.id); setError(null) }}
                      className={`px-3 py-2 rounded-lg border text-xs font-semibold transition-colors ${scenario.id === activeScenario.id
                        ? 'bg-[var(--color-accent)]/15 border-[var(--color-accent)]/50 text-[var(--color-accent)]'
                        : 'bg-[var(--color-surface-2)] border-[var(--color-border)] text-[var(--color-muted)] hover:text-[var(--color-text)]'}`}
                    >
                      {scenario.name || `Scenario ${index + 1}`}{scenario.result ? ' ✓' : ''}
                    </button>
                  ))}
                </div>
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={addScenario}
                    disabled={scenarios.length >= MAX_SCENARIOS}
                    className="btn btn-secondary text-xs disabled:opacity-50"
                  >
                    <Plus size={14} /> Add scenario
                  </button>
                  <button
                    type="button"
                    onClick={removeActiveScenario}
                    disabled={scenarios.length <= 1}
                    aria-label="Remove active scenario"
                    className="p-2 rounded-lg border border-[var(--color-border)] text-[var(--color-muted)] hover:text-rose-400 disabled:opacity-40"
                  >
                    <Trash2 size={15} />
                  </button>
                </div>
              </div>

              <div className="p-4 rounded-xl border border-[var(--color-border)] bg-[var(--color-surface-2)]">
                <label htmlFor="scenario-name" className="block text-xs font-semibold text-[var(--color-muted)] mb-2">Scenario name</label>
                <input
                  id="scenario-name"
                  value={activeScenario.name}
                  maxLength={40}
                  onChange={event => updateScenarioName(activeScenario.id, event.target.value)}
                  className="w-full max-w-sm px-3 py-2 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface)] text-sm font-semibold outline-none focus:border-[var(--color-accent)]"
                />
              </div>

              <div className="border border-[var(--color-border)] rounded-xl overflow-hidden bg-[var(--color-surface-2)]">
                <div className="overflow-x-auto">
                  <table className="w-full min-w-[620px] text-left border-collapse text-sm">
                    <thead>
                      <tr className="border-b border-[var(--color-border)] bg-[var(--color-surface-3)] text-xs text-[var(--color-muted)]">
                        <th className="py-3 px-4">Course</th>
                        <th className="py-3 px-4 w-24 text-center">Official credits</th>
                        <th className="py-3 px-4 w-48">Expected final marks (0–100)</th>
                        <th className="py-3 px-4 w-28 text-center">Grade</th>
                        <th className="py-3 px-4 w-28 text-right">Weighted points</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-[var(--color-border)]">
                      {courses.map(course => {
                        const breakdown = activeScenario.result?.subjectBreakdown.find(item => item.courseCode === course.courseCode)
                        return (
                          <tr key={course.courseCode}>
                            <td className="py-3 px-4">
                              <span className="font-mono font-bold text-xs">{course.courseCode}</span>
                              <span className="block text-xs text-[var(--color-muted)] mt-0.5">{course.courseName}</span>
                            </td>
                            <td className="py-3 px-4 text-center font-mono text-xs">{course.officialCredits}</td>
                            <td className="py-3 px-4">
                              <input
                                type="number"
                                min={0}
                                max={100}
                                step={0.1}
                                value={activeScenario.expectedMarks[course.courseCode] ?? ''}
                                disabled={calculatingScenarioId === activeScenario.id}
                                aria-label={`Expected final marks for ${course.courseCode}`}
                                onChange={event => updateExpectedMarks(activeScenario.id, course.courseCode, event.target.value)}
                                placeholder="Enter marks"
                                className="w-full px-3 py-2 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface)] text-sm font-mono outline-none focus:border-[var(--color-accent)] disabled:opacity-60"
                              />
                            </td>
                            <td className="py-3 px-4 text-center">
                              {breakdown && (
                                <span className={`inline-flex px-2 py-1 rounded text-xs font-bold ${breakdown.isPassing
                                  ? 'bg-emerald-500/15 text-emerald-400'
                                  : 'bg-rose-500/15 text-rose-400'}`}>
                                  {breakdown.projectedGrade}{breakdown.isPassing ? '' : ' · Fail'}
                                </span>
                              )}
                            </td>
                            <td className="py-3 px-4 text-right font-mono text-xs">{breakdown ? formatGpa(breakdown.weightedPoints) : '—'}</td>
                          </tr>
                        )
                      })}
                    </tbody>
                  </table>
                </div>
              </div>

              <div className="flex flex-wrap items-center justify-between gap-3">
                <p className="text-xs text-[var(--color-muted)]">Marks are hypothetical final percentages; the institution’s active grading policy determines grades and grade points.</p>
                <button
                  type="button"
                  onClick={() => void runSimulation()}
                  disabled={calculatingScenarioId !== null}
                  className="btn btn-primary disabled:opacity-60"
                >
                  <Play size={14} /> {calculatingScenarioId === activeScenario.id ? 'Calculating…' : 'Calculate scenario'}
                </button>
              </div>

              {activeScenario.result && (
                <div className="grid grid-cols-2 lg:grid-cols-4 gap-3" aria-live="polite">
                  <Metric label="Official CGPA" value={formatGpa(activeScenario.result.currentCgpa)} />
                  <Metric label="Projected SGPA" value={formatGpa(activeScenario.result.projectedSgpa)} />
                  <Metric label="Projected CGPA" value={formatGpa(activeScenario.result.projectedCgpa)} />
                  <Metric
                    label="CGPA change"
                    value={`${activeScenario.result.cgpaDelta >= 0 ? '+' : ''}${formatGpa(activeScenario.result.cgpaDelta)}`}
                    positive={activeScenario.result.cgpaDelta >= 0}
                  />
                </div>
              )}

              {completedScenarios.length > 1 && (
                <section className="space-y-3" aria-labelledby="scenario-comparison-heading">
                  <div>
                    <h3 id="scenario-comparison-heading" className="text-sm font-bold">Scenario comparison</h3>
                    <p className="text-xs text-[var(--color-muted)] mt-1">Each projection uses the official record loaded when you calculate it.</p>
                  </div>
                  {comparisonHasDifferentBaselines && (
                    <div role="status" className="p-3 rounded-lg bg-amber-500/10 border border-amber-500/25 text-amber-300 text-xs">
                      Your official CGPA changed between calculations. Recalculate the older scenarios before comparing them.
                    </div>
                  )}
                  <div className="overflow-x-auto border border-[var(--color-border)] rounded-xl">
                    <table className="w-full min-w-[480px] text-sm">
                      <thead className="bg-[var(--color-surface-2)] text-xs text-[var(--color-muted)]">
                        <tr>
                          <th className="text-left p-3">Scenario</th>
                          <th className="text-right p-3">Projected SGPA</th>
                          <th className="text-right p-3">Projected CGPA</th>
                          <th className="text-right p-3">CGPA change</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-[var(--color-border)]">
                        {completedScenarios.map(scenario => (
                          <tr key={scenario.id}>
                            <td className="p-3 font-semibold">{scenario.name || 'Untitled scenario'}</td>
                            <td className="p-3 text-right font-mono">{formatGpa(scenario.result!.projectedSgpa)}</td>
                            <td className="p-3 text-right font-mono">{formatGpa(scenario.result!.projectedCgpa)}</td>
                            <td className={`p-3 text-right font-mono ${scenario.result!.cgpaDelta >= 0 ? 'text-emerald-400' : 'text-rose-400'}`}>
                              {scenario.result!.cgpaDelta >= 0 ? '+' : ''}{formatGpa(scenario.result!.cgpaDelta)}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </section>
              )}
            </>
          ) : null}

          <div className="p-3 rounded-lg bg-[var(--color-accent-soft)] text-xs text-[var(--color-accent)] flex items-start gap-2">
            <Info size={15} className="shrink-0 mt-0.5" />
            <span>These are simulations, not official results. Courses and credits come from your active registrations; only your entered marks vary. Nothing is saved to your academic record.</span>
          </div>
        </div>

        <div className="flex justify-end px-6 py-4 border-t border-[var(--color-border)] bg-[var(--color-surface-2)]">
          <button type="button" onClick={onClose} className="px-5 py-2 text-xs font-semibold rounded-lg bg-[var(--color-surface-3)] hover:bg-[var(--color-surface)] text-[var(--color-text)] border border-[var(--color-border)] transition-colors">
            Close simulator
          </button>
        </div>
      </div>
    </div>
  )
}

function Metric({ label, value, positive }: { label: string; value: string; positive?: boolean }) {
  return (
    <div className="p-4 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)]">
      <div className="text-xs text-[var(--color-muted)] font-medium">{label}</div>
      <div className={`flex items-center gap-1 mt-2 text-2xl font-black font-mono ${positive === undefined ? 'text-[var(--color-text)]' : positive ? 'text-emerald-400' : 'text-rose-400'}`}>
        {positive !== undefined && (positive ? <ArrowUpRight size={19} /> : <ArrowDownRight size={19} />)}
        {value}
      </div>
    </div>
  )
}
