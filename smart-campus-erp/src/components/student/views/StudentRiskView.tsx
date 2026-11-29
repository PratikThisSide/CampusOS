import { useState, useEffect } from 'react'
import { CheckCircle2, Info, Sparkles } from 'lucide-react'
import { studentPortalApi, type ExplainableRisk } from '@/api/studentPortal'
import { StudentDataUnavailable } from '../StudentDataUnavailable'

export function StudentRiskView() {
  const [loading, setLoading] = useState(true)
  const [risk, setRisk] = useState<ExplainableRisk | null>(null)

  useEffect(() => {
    studentPortalApi.getExplainableRisk()
      .then(setRisk)
      .catch(console.error)
      .finally(() => setLoading(false))
  }, [])

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[400px] gap-3">
        <div className="w-8 h-8 rounded-full border-2 border-[var(--color-accent)] border-t-transparent animate-spin" />
        <span className="text-sm text-[var(--color-muted)]">Loading explainable academic risk diagnostics...</span>
      </div>
    )
  }

  if (!risk) return <StudentDataUnavailable section="Academic risk profile" />

  const score = risk.riskScore == null ? '—' : risk.riskScore
  const level = risk.riskLevel ?? '—'
  const trajectory = risk.trajectory ?? '—'
  const explanations = risk.factorExplanations ?? []

  return (
    <div className="space-y-6 animate-fade-in pb-12">
      {/* Header */}
      <div className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
        <h1 className="text-2xl font-black tracking-tight text-[var(--color-text)]">My Academic Risk Profile</h1>
        <p className="text-xs md:text-sm text-[var(--color-muted)] mt-1">
          Deterministic academic standing diagnostics and risk factor explanations.
        </p>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="text-xs text-[var(--color-muted)] font-medium">Composite Risk Score</div>
          <div className="text-3xl font-black text-emerald-400 font-mono mt-3">{score === '—' ? score : String(score) + ' / 100'}</div>
          <div className="text-xs text-[var(--color-muted)] mt-1">Lower score indicates higher safety</div>
        </div>

        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="text-xs text-[var(--color-muted)] font-medium">Current Risk Tier</div>
          <div className="text-3xl font-black text-emerald-400 font-mono mt-3">{level}</div>
          <div className="text-xs text-[var(--color-muted)] font-medium mt-1">Calculated from your current academic records</div>
        </div>

        <div className="p-5 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
          <div className="text-xs text-[var(--color-muted)] font-medium">Trajectory Trend</div>
          <div className="text-3xl font-black text-blue-400 font-mono mt-3">{trajectory}</div>
          <div className="text-xs text-[var(--color-muted)] mt-1">Based on recorded semester history</div>
        </div>
      </div>

      {/* Factor Explanations */}
      <div className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] space-y-4">
        <div className="flex items-center gap-2">
          <Sparkles size={16} className="text-[var(--color-accent)]" />
          <h2 className="text-sm font-bold text-[var(--color-text)]">Diagnostic Factor Breakdown</h2>
        </div>

        <div className="space-y-3 pt-1">
          {explanations.length === 0 ? (
            <p className="text-sm text-[var(--color-muted)]">No factor explanations are available for this assessment.</p>
          ) : explanations.map((exp, idx) => (
            <div
              key={idx}
              className="p-4 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] flex items-start gap-3"
            >
              <CheckCircle2 size={18} className="text-emerald-400 flex-shrink-0 mt-0.5" />
              <div className="text-xs text-[var(--color-text)] leading-relaxed font-medium">
                {exp}
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Educational Disclaimer */}
      <div className="p-4 rounded-2xl bg-[var(--color-surface-2)] border border-[var(--color-border)] flex items-center gap-3 text-xs text-[var(--color-muted)]">
        <Info size={18} className="text-blue-400 flex-shrink-0" />
        <div>
          {risk?.disclaimer || 'AI provides explanatory narrative only. Authoritative risk status is deterministically computed from ERP records.'}
        </div>
      </div>
    </div>
  )
}
