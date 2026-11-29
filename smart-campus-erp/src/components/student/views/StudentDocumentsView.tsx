import { useState, useEffect } from 'react'
import { FileText, FileWarning, CheckCircle2, Upload } from 'lucide-react'
import { studentPortalApi, type StudentDocumentItem } from '@/api/studentPortal'

export function StudentDocumentsView() {
  const [loading, setLoading] = useState(true)
  const [documents, setDocuments] = useState<StudentDocumentItem[]>([])

  useEffect(() => {
    studentPortalApi.getDocuments()
      .then(setDocuments)
      .catch(console.error)
      .finally(() => setLoading(false))
  }, [])

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[400px] gap-3">
        <div className="w-8 h-8 rounded-full border-2 border-[var(--color-accent)] border-t-transparent animate-spin" />
        <span className="text-sm text-[var(--color-muted)]">Loading verified documents vault...</span>
      </div>
    )
  }

  return (
    <div className="space-y-6 animate-fade-in pb-12">
      {/* Header */}
      <div className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-black tracking-tight text-[var(--color-text)]">My Documents Vault</h1>
          <p className="text-xs md:text-sm text-[var(--color-muted)] mt-1">
            Official student credentials, government identity proofs, and document expiry countdowns.
          </p>
        </div>
        <button className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-[var(--color-accent)] text-white font-semibold text-xs shadow-lg shadow-[var(--color-accent)]/20 hover:opacity-95 transition-all self-start md:self-auto">
          <Upload size={14} />
          <span>Upload Document</span>
        </button>
      </div>

      {/* Documents List */}
      <div className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] space-y-4">
        <h2 className="text-sm font-bold text-[var(--color-text)]">Verified University Documents</h2>

        <div className="space-y-3">
          {documents.map((doc) => (
            <div
              key={doc.id}
              className="p-4 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] flex flex-col sm:flex-row sm:items-center justify-between gap-3"
            >
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 rounded-xl bg-[var(--color-surface-3)] text-[var(--color-accent)] flex items-center justify-center flex-shrink-0">
                  <FileText size={20} />
                </div>
                <div>
                  <div className="text-xs font-bold text-[var(--color-text)]">{doc.title}</div>
                  <div className="text-[11px] text-[var(--color-muted)] mt-0.5">Type: {doc.documentType}</div>
                </div>
              </div>

              <div className="flex items-center gap-3 self-end sm:self-auto">
                {doc.expiryStatus === 'EXPIRING_SOON' ? (
                  <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-semibold bg-amber-500/15 text-amber-400 border border-amber-500/30">
                    <FileWarning size={13} />
                    <span>Expires in {doc.daysUntilExpiry} days</span>
                  </span>
                ) : (
                  <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-semibold bg-emerald-500/15 text-emerald-400 border border-emerald-500/30">
                    <CheckCircle2 size={13} />
                    <span>Valid</span>
                  </span>
                )}
                <span className="px-2.5 py-1 rounded-lg text-xs font-medium bg-[var(--color-surface-3)] text-[var(--color-text)]">
                  {doc.verificationStatus}
                </span>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
