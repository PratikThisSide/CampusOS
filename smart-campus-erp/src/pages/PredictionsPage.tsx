import { memo } from 'react'
import { BrainCircuit, ShieldAlert } from 'lucide-react'

function AnalyticsUnavailable({ anomalies = false }: { anomalies?: boolean }) {
  const title = anomalies ? 'Anomaly detection is not configured' : 'Predictive analytics is not configured'
  const description = anomalies
    ? 'This workspace has no verified anomaly detection feed connected. No risk scores or anomaly counts are being generated here.'
    : 'This workspace has no verified predictive model connected. No confidence scores, student risk totals, or recommendations are being generated here.'
  const Icon = anomalies ? ShieldAlert : BrainCircuit

  return (
    <div className="animate-fade-in space-y-6">
      <div className="page-hero">
        <div className="eyebrow">{anomalies ? 'DATA QUALITY' : 'PREDICTIVE ANALYTICS'}</div>
        <h1>{anomalies ? 'Anomalies' : 'Predictions'}</h1>
        <p>{anomalies ? 'Review data quality signals backed by verified evidence.' : 'Review institutionally grounded academic insights.'}</p>
      </div>
      <section className="panel p-8" role="status">
        <div className="flex items-start gap-4">
          <Icon className="w-6 h-6 text-slate-400 shrink-0" aria-hidden="true" />
          <div>
            <h2 className="text-lg font-semibold">{title}</h2>
            <p className="text-sm text-slate-400 mt-2 max-w-2xl">{description}</p>
            <p className="text-sm text-slate-400 mt-3">Available, recorded academic risk reviews are shown in the Results workspace.</p>
            <a className="inline-flex mt-4 text-sm text-brand-400 hover:text-brand-300" href="#results">Open Results</a>
          </div>
        </div>
      </section>
    </div>
  )
}

export const PredictionsPage = memo(function PredictionsPage() {
  return <AnalyticsUnavailable />
})

export const AnomaliesPage = memo(function AnomaliesPage() {
  return <AnalyticsUnavailable anomalies />
})
