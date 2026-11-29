import { memo } from 'react'
import { FileText, CheckCircle2, AlertTriangle, ArrowRight, ShieldCheck } from 'lucide-react'
import { useMyDocumentCompleteness } from '@/hooks/useDocuments'
import { useAuth } from '@/context/authContext'

export const CampusHubPage = memo(function CampusHubPage() {
  const { user } = useAuth()
  const isStudent = user?.role === 'STUDENT'
  const { data: completeness } = useMyDocumentCompleteness()
  return (
    <div className="animate-fade-in space-y-6">
      <div className="page-hero">
        <div className="eyebrow">CONNECTED CAMPUS</div>
        <h1>Campus Hub & Services</h1>
        <p>One intelligent front door to academic records, verified document vault, and university systems.</p>
      </div>

      {/* Verified Document Vault Tile */}
      {isStudent && (
        <div className="p-6 rounded-2xl bg-gradient-to-r from-indigo-900/90 via-slate-900 to-indigo-950 text-white border border-indigo-500/30 shadow-lg relative overflow-hidden">
          <div className="flex flex-col md:flex-row md:items-center justify-between gap-6 relative z-10">
            <div className="space-y-2 flex-1">
              <div className="flex items-center gap-2">
                <span className="px-2.5 py-0.5 rounded-full text-xs font-bold uppercase tracking-wider bg-indigo-500/30 text-indigo-300 border border-indigo-400/30 flex items-center gap-1">
                  <ShieldCheck className="w-3.5 h-3.5" /> Institutional Document Vault
                </span>
                {completeness?.profileStatus === 'COMPLETE' ? (
                  <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-emerald-500/20 text-emerald-300 border border-emerald-500/40 flex items-center gap-1">
                    <CheckCircle2 className="w-3 h-3 text-emerald-400" /> 100% Compliant
                  </span>
                ) : (
                  <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-amber-500/20 text-amber-300 border border-amber-500/40 flex items-center gap-1">
                    <AlertTriangle className="w-3 h-3 text-amber-400" /> Action Required
                  </span>
                )}
              </div>

              <h2 className="text-xl font-bold font-display">
                {completeness ? `${completeness.completionPercentage}% Documents Registered` : 'Document Verification Center'}
              </h2>
              <p className="text-xs text-slate-300 max-w-xl">
                {completeness?.uploadedDocumentsCount || 0} of {completeness?.totalRequiredDocuments || 0} mandatory marksheets and certificates verified.
                {completeness && completeness.missingMandatoryCount > 0 && (
                  <span className="text-rose-300 font-medium ml-1">
                    ({completeness.missingMandatoryCount} missing mandatory items)
                  </span>
                )}
              </p>

              {/* Progress Bar */}
              <div className="w-full bg-white/10 h-2.5 rounded-full overflow-hidden mt-2">
                <div
                  className={`h-full rounded-full transition-all duration-500 ${
                    (completeness?.completionPercentage || 0) >= 100
                      ? 'bg-emerald-400'
                      : (completeness?.completionPercentage || 0) >= 75
                      ? 'bg-indigo-400'
                      : 'bg-amber-400'
                  }`}
                  style={{ width: `${completeness?.completionPercentage || 0}%` }}
                />
              </div>
            </div>

            <div className="flex items-center gap-3">
              <button
                onClick={() => window.location.hash = '#documents'}
                className="px-4 py-2.5 bg-white text-slate-900 hover:bg-slate-100 font-semibold text-xs rounded-xl transition shadow-md flex items-center gap-1.5"
              >
                <FileText className="w-4 h-4 text-indigo-600" /> Open Documents Center <ArrowRight className="w-3.5 h-3.5" />
              </button>
            </div>
          </div>
        </div>
      )}

      {!isStudent && (
        <section className="panel p-6" role="status">
          <h2 className="text-base font-semibold">External campus portals are not connected</h2>
          <p className="text-sm text-slate-400 mt-2">No LMS, examination, hostel, or other external system integration is configured for this deployment.</p>
        </section>
      )}
    </div>
  )
})
