import { memo, useState, useCallback, useMemo } from 'react'
import { ArrowUpRight } from 'lucide-react'

interface Scenario {
  attendance: number
  facultyWorkload: number
  classroomUtil: number
  feeCollection: number
}

const baseline: Scenario = { attendance: 72, facultyWorkload: 78, classroomUtil: 71, feeCollection: 87 }

function calcImpact(s: Scenario) {
  const aImpact = Math.round((s.attendance - baseline.attendance) * 0.28)
  const rImpact = Math.round((s.classroomUtil - baseline.classroomUtil) * 0.35)
  const fImpact = Math.round((s.feeCollection - baseline.feeCollection) * 0.12)
  const fwImpact = Math.round((s.facultyWorkload - baseline.facultyWorkload) * 0.08)
  const total = aImpact + rImpact + fImpact - fwImpact
  return {
    total,
    academicRisk: -8 + Math.max(0, total),
    attendanceEligibility: 11 + Math.max(0, total),
    roomUtilization: 14 + Math.max(0, total),
    feeCollection: 5 + Math.max(0, total),
  }
}

export const SimulatorPage = memo(function SimulatorPage() {
  const [scenario, setScenario] = useState<Scenario>({
    attendance: 72, facultyWorkload: 78, classroomUtil: 71, feeCollection: 87,
  })

  const impact = useMemo(() => calcImpact(scenario), [scenario])

  const update = useCallback((key: keyof Scenario, val: number) => {
    setScenario(prev => ({ ...prev, [key]: val }))
  }, [])

  const sliders: { key: keyof Scenario; label: string }[] = [
    { key: 'attendance', label: 'Attendance' },
    { key: 'facultyWorkload', label: 'Faculty workload' },
    { key: 'classroomUtil', label: 'Classroom utilization' },
    { key: 'feeCollection', label: 'Fee collection' },
  ]

  const impactRows = [
    { label: 'Academic Risk', value: impact.academicRisk },
    { label: 'Attendance Eligibility', value: impact.attendanceEligibility },
    { label: 'Room Utilization', value: impact.roomUtilization },
    { label: 'Fee Collection', value: impact.feeCollection },
  ]

  return (
    <div className="animate-fade-in">
      <div className="page-hero flex items-start justify-between flex-wrap gap-4">
        <div>
          <div className="eyebrow">DECISION SUPPORT</div>
          <h1>Campus Scenario Simulator</h1>
          <p>Change operating conditions and see projected institutional impact.</p>
        </div>
        <div className="live-badge"><span className="live-dot" /> Simulation mode</div>
      </div>

      <div className="sim-grid">
        <div className="panel">
          <div className="panel-head">
            <div>
              <div className="eyebrow">SCENARIO INPUTS</div>
              <h3>Adjust parameters</h3>
            </div>
          </div>
          <div className="panel-body">
            {sliders.map(s => (
              <div key={s.key} className="slider-group">
                <div className="slider-head">
                  <span>{s.label}</span>
                  <b>{scenario[s.key]}%</b>
                </div>
                <input
                  type="range"
                  min={40}
                  max={100}
                  value={scenario[s.key]}
                  onChange={e => update(s.key, +e.target.value)}
                />
              </div>
            ))}
          </div>
        </div>

        <div className="panel">
          <div className="panel-head">
            <div>
              <div className="eyebrow">PROJECTED IMPACT</div>
              <h3>Scenario vs baseline</h3>
            </div>
          </div>
          <div className="panel-body">
            <div className="text-center py-4">
              <div style={{ fontFamily: 'Manrope, system-ui, sans-serif', fontSize: 42, fontWeight: 800 }} className={impact.total >= 0 ? 'text-[var(--color-green)]' : 'text-[var(--color-red)]'}>
                {impact.total >= 0 ? '+' : ''}{impact.total}%
              </div>
              <p className="text-[13px] text-[var(--color-muted)] mt-2">Estimated improvement in campus health</p>
            </div>

            <div className="mt-4">
              {impactRows.map(row => (
                <div key={row.label} className="impact-row">
                  <span>{row.label}</span>
                  <b className={row.value >= 0 ? 'positive' : 'negative'}>
                    {row.value >= 0 ? '+' : ''}{row.value}%
                  </b>
                </div>
              ))}
            </div>

            <div className="mt-4 p-3 rounded-lg bg-[var(--color-accent-soft)] text-[12px] text-[var(--color-accent)] font-semibold">
              All outputs are PROJECTED estimates based on simulated parameters.
            </div>

            <button className="btn btn-primary w-full justify-center mt-4">
              Apply scenario <ArrowUpRight size={15} />
            </button>
          </div>
        </div>
      </div>
    </div>
  )
})
