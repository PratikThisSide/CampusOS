import { memo, useState, useEffect, useCallback } from 'react'
import {
  FileText,
  CheckCircle2,
  Upload,
  AlertCircle,
  Loader2,
  X,
  ChevronDown,
  ChevronUp,
  RefreshCw,
} from 'lucide-react'
import { useAuth } from '@/context/authContext'
import { knowledgeApi } from '@/api/knowledge'
import type { KnowledgeDocument, KnowledgeChunk } from '@/api/knowledge'

const DOCUMENT_TYPES: Array<KnowledgeDocument['documentType']> = [
  'ACADEMIC_REGULATION',
  'ATTENDANCE_POLICY',
  'EXAMINATION_POLICY',
  'ADMINISTRATIVE_NOTICE',
  'SCHOLARSHIP_POLICY',
  'RESEARCH_POLICY',
  'ACADEMIC_CALENDAR',
  'OTHER',
]

function formatDate(iso: string): string {
  try {
    return new Date(iso).toLocaleDateString(undefined, { year: 'numeric', month: 'short', day: 'numeric' })
  } catch {
    return iso
  }
}

function statusBadge(status: string): { label: string; className: string } {
  const s = status.toUpperCase()
  if (s === 'READY') return { label: 'READY', className: 'bg-emerald-500/10 text-emerald-600 border border-emerald-500/20' }
  if (s === 'PROCESSING') return { label: 'PROCESSING', className: 'bg-amber-500/10 text-amber-600 border border-amber-500/20' }
  if (s === 'FAILED') return { label: 'FAILED', className: 'bg-red-500/10 text-red-600 border border-red-500/20' }
  return { label: status, className: 'bg-zinc-500/10 text-zinc-600 border border-zinc-500/20' }
}

function embeddingBadge(
  embeddingStatus: string | undefined,
  embedded: number,
  total: number,
): { label: string; className: string } {
  const s = (embeddingStatus ?? 'NOT_EMBEDDED').toUpperCase()
  if (s === 'READY') return { label: `${embedded}/${total} embedded`, className: 'bg-emerald-500/10 text-emerald-600 border border-emerald-500/20' }
  if (s === 'PARTIAL') return { label: `${embedded}/${total} embedded`, className: 'bg-amber-500/10 text-amber-600 border border-amber-500/20' }
  if (s === 'FAILED') return { label: 'Embedding failed', className: 'bg-red-500/10 text-red-600 border border-red-500/20' }
  if (s === 'PROCESSING') return { label: `Embedding: ${embedded}/${total}`, className: 'bg-amber-500/10 text-amber-600 border border-amber-500/20' }
  // NOT_EMBEDDED — muted
  return { label: `Embedding: ${embedded}/${total}`, className: 'bg-zinc-500/10 text-zinc-500 border border-zinc-500/20 dark:bg-zinc-800 dark:text-zinc-400 dark:border-zinc-700' }
}

export const KnowledgePage = memo(function KnowledgePage() {
  const { user } = useAuth()
  const isAdmin = user?.role === 'ADMIN'

  // document list state
  const [page, setPage] = useState(0)
  const size = 10
  const [data, setData] = useState<{ content: KnowledgeDocument[]; totalElements: number; totalPages: number } | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  // upload form state
  const [showUpload, setShowUpload] = useState(false)
  const [file, setFile] = useState<File | null>(null)
  const [title, setTitle] = useState('')
  const [documentType, setDocumentType] = useState<string>('OTHER')
  const [source, setSource] = useState('')
  const [version, setVersion] = useState('')
  const [fileError, setFileError] = useState<string | null>(null)
  const [uploading, setUploading] = useState(false)
  const [uploadError, setUploadError] = useState<string | null>(null)
  const [uploadSuccess, setUploadSuccess] = useState<string | null>(null)

  // embedding action state
  const [embedLoadingId, setEmbedLoadingId] = useState<string | null>(null)
  const [embedError, setEmbedError] = useState<string | null>(null)
  const [embedSuccess, setEmbedSuccess] = useState<string | null>(null)

  // chunks modal state
  const [selectedDoc, setSelectedDoc] = useState<KnowledgeDocument | null>(null)
  const [chunks, setChunks] = useState<KnowledgeChunk[] | null>(null)
  const [chunksLoading, setChunksLoading] = useState(false)
  const [chunksError, setChunksError] = useState<string | null>(null)
  const [expanded, setExpanded] = useState<Set<number>>(new Set())

  const fetchDocs = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const res = await knowledgeApi.listDocuments(page, size, 'createdAt,desc')
      setData(res)
    } catch (err: unknown) {
      const msg =
        err && typeof err === 'object' && 'message' in err
          ? String((err as { message: unknown }).message)
          : 'Failed to load documents'
      const status = err && typeof err === 'object' && 'status' in err ? (err as { status: number }).status : 0
      if (status === 401) setError('Session expired — please log in again.')
      else if (status === 403) setError('Access restricted for knowledge documents.')
      else setError(msg)
    } finally {
      setLoading(false)
    }
  }, [page])

  useEffect(() => {
    fetchDocs()
  }, [fetchDocs])

  const handleEmbed = useCallback(
    async (doc: KnowledgeDocument, e?: React.MouseEvent) => {
      e?.stopPropagation()
      if (!isAdmin) {
        setEmbedError('Only ADMIN can generate embeddings')
        return
      }
      setEmbedLoadingId(doc.id)
      setEmbedError(null)
      setEmbedSuccess(null)
      try {
        const res = await knowledgeApi.embedDocument(doc.id)
        setEmbedSuccess(`Embeddings generated: ${res.embeddedChunks}/${res.totalChunks} · ${res.provider}/${res.model} · dim ${res.dimension}`)
        await fetchDocs()
      } catch (err: unknown) {
        const apiErr = err as { status?: number; message?: string; code?: string }
        if (apiErr.status === 403) setEmbedError(apiErr.message || 'Forbidden — Only ADMIN can generate embeddings')
        else if (apiErr.status === 400) setEmbedError(apiErr.message || 'Document must be READY before embedding')
        else if (apiErr.status === 404) setEmbedError(apiErr.message || 'Document not found')
        else if (apiErr.status === 500) {
          const msg = apiErr.message || ''
          const lower = msg.toLowerCase()
          if (lower.includes('gemini') || lower.includes('unavailable') || lower.includes('embedding')) {
            if (lower.includes('local embedding service unavailable')) setEmbedError(msg)
            else setEmbedError('Local embedding service unavailable')
          } else {
            setEmbedError(msg ? `Local embedding service unavailable — ${msg}` : 'Local embedding service unavailable')
          }
          // if backend already sent friendly message, keep it
          if (msg && lower.includes('local embedding service unavailable')) setEmbedError(msg)
          else if (!msg) setEmbedError('Local embedding service unavailable')
        } else setEmbedError(apiErr.message || 'Embedding failed — please try again')
      } finally {
        setEmbedLoadingId(null)
      }
    },
    [isAdmin, fetchDocs],
  )

  const validateFile = useCallback((f: File): string | null => {
    const name = f.name.toLowerCase()
    const ext = name.split('.').pop()
    if (ext !== 'pdf' && ext !== 'txt') return 'Only PDF and TXT files are allowed'
    if (f.size > 10 * 1024 * 1024) return 'File exceeds 10 MB limit'
    return null
  }, [])

  const handleFileChange = useCallback(
    (e: React.ChangeEvent<HTMLInputElement>) => {
      const f = e.target.files?.[0] ?? null
      setUploadError(null)
      setUploadSuccess(null)
      setFileError(null)
      if (!f) {
        setFile(null)
        return
      }
      const v = validateFile(f)
      if (v) {
        setFile(null)
        setFileError(v)
        // reset input value so same file can be reselected after fix if needed
        e.target.value = ''
        return
      }
      setFile(f)
      // auto-fill title from filename if empty
      if (!title.trim()) {
        const base = f.name.replace(/\.[^/.]+$/, '')
        setTitle(base.slice(0, 255))
      }
    },
    [validateFile, title],
  )

  const handleUpload = useCallback(async () => {
    setUploadError(null)
    setUploadSuccess(null)
    setFileError(null)
    if (!isAdmin) {
      setUploadError('Only ADMIN can upload — your role is ' + (user?.role ?? 'unknown'))
      return
    }
    if (!file) {
      setFileError('Please select a PDF or TXT file')
      return
    }
    const v = validateFile(file)
    if (v) {
      setFileError(v)
      return
    }
    if (!title.trim()) {
      setUploadError('Title is required')
      return
    }
    if (!documentType) {
      setUploadError('Document type is required')
      return
    }
    setUploading(true)
    try {
      const doc = await knowledgeApi.uploadDocument(
        file,
        title.trim(),
        documentType,
        source.trim() || undefined,
        version.trim() || undefined,
      )
      setUploadSuccess(`Uploaded "${doc.title}" — ${doc.chunkCount} chunks · Status: ${doc.status}`)
      setFile(null)
      // keep title reset? clear for next upload
      setTitle('')
      setSource('')
      setVersion('')
      setDocumentType('OTHER')
      setFileError(null)
      // reset file input via state ; actual input will be cleared because file null
      // refresh list
      if (page !== 0) setPage(0)
      else await fetchDocs()
    } catch (err: unknown) {
      const apiErr = err as { status?: number; message?: string; code?: string }
      if (apiErr.status === 403) setUploadError(apiErr.message || 'Forbidden — Only ADMIN can upload')
      else if (apiErr.status === 409) setUploadError(apiErr.message || 'Duplicate document — same content already exists (409)')
      else if (apiErr.status === 400) setUploadError(apiErr.message || 'Invalid file or data — check file type, size and fields (400)')
      else setUploadError(apiErr.message || 'Upload failed — please try again')
    } finally {
      setUploading(false)
    }
  }, [file, title, documentType, source, version, isAdmin, user?.role, validateFile, page, fetchDocs])

  const handleDocClick = useCallback(async (doc: KnowledgeDocument) => {
    setSelectedDoc(doc)
    setChunks(null)
    setChunksError(null)
    setChunksLoading(true)
    setExpanded(new Set())
    try {
      const res = await knowledgeApi.getChunks(doc.id)
      setChunks(res)
    } catch (err: unknown) {
      const msg =
        err && typeof err === 'object' && 'message' in err
          ? String((err as { message: unknown }).message)
          : 'Failed to load chunks'
      setChunksError(msg)
    } finally {
      setChunksLoading(false)
    }
  }, [])

  const toggleExpand = useCallback((idx: number) => {
    setExpanded(prev => {
      const next = new Set(prev)
      if (next.has(idx)) next.delete(idx)
      else next.add(idx)
      return next
    })
  }, [])

  const closeChunks = useCallback(() => {
    setSelectedDoc(null)
    setChunks(null)
    setChunksError(null)
    setChunksLoading(false)
    setExpanded(new Set())
  }, [])

  const totalElements = data?.totalElements ?? 0
  const totalPages = data?.totalPages ?? 0
  const docs = data?.content ?? []

  return (
    <div className="animate-fade-in">
      <div className="page-hero flex items-start justify-between flex-wrap gap-4">
        <div>
          <div className="eyebrow">INSTITUTIONAL RAG</div>
          <h1>Knowledge Center</h1>
          <p>Turn university documents into source-backed answers.</p>
          {!isAdmin && (
            <div className="flex items-center gap-2 mt-3 text-[12px] text-amber-700 bg-amber-500/10 border border-amber-500/20 px-3 py-2 rounded-lg">
              <AlertCircle size={14} className="shrink-0" />
              Only ADMIN can upload — your role is {user?.role ?? 'unknown'}. Upload is read-only for you.
            </div>
          )}
        </div>
        <button
          className="btn btn-primary disabled:opacity-60 disabled:cursor-not-allowed"
          disabled={!isAdmin}
          title={!isAdmin ? 'Only ADMIN can upload' : 'Upload institutional document'}
          onClick={() => {
            if (!isAdmin) return
            setShowUpload(v => !v)
            setUploadError(null)
            setUploadSuccess(null)
          }}
        >
          <Upload size={16} /> {showUpload ? 'Close upload' : 'Upload document'}
        </button>
      </div>

      {showUpload && (
        <div className="panel mb-4 animate-fade-in">
          <div className="panel-head">
            <div>
              <div className="eyebrow">INGEST DOCUMENT</div>
              <h3>Upload institutional knowledge</h3>
            </div>
            <span className={`text-[11px] font-semibold px-2.5 py-1 rounded-full ${isAdmin ? 'bg-emerald-500/10 text-emerald-600' : 'bg-red-500/10 text-red-600'}`}>
              {isAdmin ? 'ADMIN' : 'READ-ONLY'}
            </span>
          </div>
          <div className="panel-body space-y-4">
            {!isAdmin && (
              <div className="flex items-center gap-2 p-3 rounded-lg border border-red-200 bg-red-50 dark:bg-red-500/10 dark:border-red-500/20 text-[12px] text-red-700 dark:text-red-300">
                <AlertCircle size={14} /> Only ADMIN can upload documents. Please contact an administrator.
              </div>
            )}

            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="flex flex-col gap-1.5">
                <label className="text-[11px] font-bold tracking-widest text-[var(--color-muted)]">FILE — PDF or TXT, max 10 MB *</label>
                <input
                  type="file"
                  accept=".pdf,.txt"
                  disabled={!isAdmin || uploading}
                  onChange={handleFileChange}
                  className="h-10 px-3 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface-2)] text-[13px] outline-none focus:border-[var(--color-accent)] disabled:opacity-60 file:mr-3 file:py-1.5 file:px-3 file:rounded-lg file:border-0 file:bg-[var(--color-accent-soft)] file:text-[var(--color-accent)] file:text-[12px] file:font-semibold"
                />
                {file && !fileError && (
                  <span className="text-[11px] text-emerald-600">
                    Selected: {file.name} · {(file.size / 1024).toFixed(1)} KB
                  </span>
                )}
                {fileError && <span className="text-[11px] text-red-600">{fileError}</span>}
              </div>

              <div className="flex flex-col gap-1.5">
                <label className="text-[11px] font-bold tracking-widest text-[var(--color-muted)]">TITLE *</label>
                <input
                  className="h-10 px-4 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface-2)] text-[13px] outline-none focus:border-[var(--color-accent)] disabled:opacity-60"
                  placeholder="e.g. University Attendance Regulation"
                  value={title}
                  disabled={!isAdmin || uploading}
                  onChange={e => setTitle(e.target.value)}
                  maxLength={255}
                />
              </div>

              <div className="flex flex-col gap-1.5">
                <label className="text-[11px] font-bold tracking-widest text-[var(--color-muted)]">DOCUMENT TYPE *</label>
                <select
                  className="select-styled h-10 text-[13px] disabled:opacity-60"
                  value={documentType}
                  disabled={!isAdmin || uploading}
                  onChange={e => setDocumentType(e.target.value)}
                >
                  {DOCUMENT_TYPES.map(t => (
                    <option key={t} value={t}>
                      {t}
                    </option>
                  ))}
                </select>
              </div>

              <div className="flex flex-col gap-1.5">
                <label className="text-[11px] font-bold tracking-widest text-[var(--color-muted)]">SOURCE</label>
                <input
                  className="h-10 px-4 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface-2)] text-[13px] outline-none focus:border-[var(--color-accent)] disabled:opacity-60"
                  placeholder="e.g. Academic Office"
                  value={source}
                  disabled={!isAdmin || uploading}
                  onChange={e => setSource(e.target.value)}
                  maxLength={255}
                />
              </div>

              <div className="flex flex-col gap-1.5">
                <label className="text-[11px] font-bold tracking-widest text-[var(--color-muted)]">VERSION</label>
                <input
                  className="h-10 px-4 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface-2)] text-[13px] outline-none focus:border-[var(--color-accent)] disabled:opacity-60"
                  placeholder="e.g. v4.1"
                  value={version}
                  disabled={!isAdmin || uploading}
                  onChange={e => setVersion(e.target.value)}
                  maxLength={50}
                />
              </div>
            </div>

            {uploadError && (
              <div className="flex items-start gap-2 p-3 rounded-lg border border-red-200 bg-red-50 dark:bg-red-500/10 dark:border-red-500/20 text-[12px] text-red-700 dark:text-red-300">
                <AlertCircle size={14} className="shrink-0 mt-0.5" />
                <span className="flex-1 break-words">{uploadError}</span>
              </div>
            )}
            {uploadSuccess && (
              <div className="flex items-start gap-2 p-3 rounded-lg border border-emerald-200 bg-emerald-50 dark:bg-emerald-500/10 dark:border-emerald-500/20 text-[12px] text-emerald-700 dark:text-emerald-300">
                <CheckCircle2 size={14} className="shrink-0 mt-0.5" />
                <span className="flex-1 break-words">{uploadSuccess}</span>
              </div>
            )}

            <div className="flex gap-2">
              <button
                className="btn btn-primary disabled:opacity-60 disabled:cursor-not-allowed"
                onClick={handleUpload}
                disabled={!isAdmin || uploading}
              >
                {uploading ? (
                  <>
                    <Loader2 size={15} className="animate-spin" /> Uploading…
                  </>
                ) : (
                  <>
                    <Upload size={15} /> Upload
                  </>
                )}
              </button>
              <button
                className="btn btn-secondary"
                disabled={uploading}
                onClick={() => {
                  setFile(null)
                  setTitle('')
                  setSource('')
                  setVersion('')
                  setDocumentType('OTHER')
                  setFileError(null)
                  setUploadError(null)
                  setUploadSuccess(null)
                }}
              >
                Reset
              </button>
            </div>
            <p className="text-[11px] text-[var(--color-muted)]">Accepted: .pdf, .txt · Max 10 MB · Duplicate content (checksum) returns 409 · Only ADMIN allowed (403 otherwise).</p>
          </div>
        </div>
      )}

      <div className="panel mb-4">
        <div className="panel-head">
          <div>
            <div className="eyebrow">DOCUMENT SEARCH</div>
            <h3>Source-backed policy Q&amp;A</h3>
          </div>
        </div>
        <div className="panel-body">
          <div role="status" className="flex items-start gap-2 p-3 rounded-lg bg-amber-500/10 border border-amber-500/20 text-[12px] text-amber-700 dark:text-amber-300">
            <AlertCircle size={13} className="shrink-0" />
            <span>Document Q&amp;A is unavailable because source-grounded retrieval is not connected. Use the document list below to browse uploaded material and its actual processing status.</span>
          </div>
        </div>
      </div>

      <div className="panel">
        <div className="panel-head">
          <div>
            <div className="eyebrow">DOCUMENTS — LIVE</div>
            <h3>Institutional knowledge</h3>
          </div>
          <div className="flex items-center gap-2">
            <span className="text-[11px] text-[var(--color-muted)] hidden sm:inline">
              {loading ? 'Loading…' : `${totalElements} document${totalElements !== 1 ? 's' : ''}`}
            </span>
            <button className="btn btn-ghost text-[12px]" onClick={() => fetchDocs()} disabled={loading} title="Refresh">
              <RefreshCw size={14} className={loading ? 'animate-spin' : ''} /> Refresh
            </button>
          </div>
        </div>

        {error && (
          <div className="flex items-center gap-3 m-4 p-3 rounded-xl border border-red-200 bg-red-50 dark:bg-red-500/10 dark:border-red-500/20 text-[13px] text-red-700 dark:text-red-300">
            <AlertCircle size={16} className="shrink-0" />
            <span className="flex-1 break-words">{error}</span>
            <button className="btn btn-secondary text-[12px] shrink-0" onClick={() => fetchDocs()}>
              Retry
            </button>
          </div>
        )}

        {embedError && (
          <div className="flex items-start gap-2 m-4 p-3 rounded-xl border border-red-200 bg-red-50 dark:bg-red-500/10 dark:border-red-500/20 text-[13px] text-red-700 dark:text-red-300">
            <AlertCircle size={16} className="shrink-0 mt-0.5" />
            <span className="flex-1 break-words">{embedError}</span>
            <button className="icon-btn shrink-0" onClick={() => setEmbedError(null)} aria-label="Dismiss">
              <X size={14} />
            </button>
          </div>
        )}
        {embedSuccess && (
          <div className="flex items-start gap-2 m-4 p-3 rounded-xl border border-emerald-200 bg-emerald-50 dark:bg-emerald-500/10 dark:border-emerald-500/20 text-[13px] text-emerald-700 dark:text-emerald-300">
            <CheckCircle2 size={16} className="shrink-0 mt-0.5" />
            <span className="flex-1 break-words">{embedSuccess}</span>
            <button className="icon-btn shrink-0" onClick={() => setEmbedSuccess(null)} aria-label="Dismiss">
              <X size={14} />
            </button>
          </div>
        )}

        {loading && (
          <div className="flex flex-col items-center justify-center py-10">
            <div className="skeleton-table w-full">
              {Array.from({ length: 5 }).map((_, i) => (
                <div key={i} className="skeleton-row" style={{ animationDelay: `${i * 0.08}s` }} />
              ))}
            </div>
            <span className="mt-3 text-[13px] text-[var(--color-muted)] flex items-center gap-2">
              <Loader2 size={14} className="animate-spin" /> Loading documents…
            </span>
          </div>
        )}

        {!loading && !error && docs.length === 0 && (
          <div className="flex flex-col items-center justify-center py-12 text-[13px] text-[var(--color-muted)] px-6 text-center">
            <div className="w-10 h-10 rounded-xl bg-[var(--color-surface-2)] grid place-items-center mb-3">
              <FileText size={18} />
            </div>
            <div className="font-semibold text-[var(--color-text)]">No documents yet</div>
            <p className="mt-1 max-w-md">No institutional documents have been uploaded. {isAdmin ? 'Use the upload form above to ingest your first PDF or TXT document.' : 'Ask an ADMIN to upload the first document.'}</p>
          </div>
        )}

        {!loading && !error && docs.length > 0 && (
          <>
            <div style={{ overflowX: 'auto' }}>
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Title</th>
                    <th>Type</th>
                    <th>Source</th>
                    <th>Version</th>
                    <th>Status</th>
                    <th>Chunks</th>
                    <th>Created</th>
                    {isAdmin && <th>Actions</th>}
                  </tr>
                </thead>
                <tbody>
                  {docs.map(doc => {
                    const badge = statusBadge(doc.status)
                    const emb = embeddingBadge(doc.embeddingStatus, doc.embeddedChunkCount ?? 0, doc.chunkCount ?? 0)
                    const showEmbedBtn = isAdmin && (doc.embeddingStatus ?? 'NOT_EMBEDDED').toUpperCase() !== 'READY'
                    return (
                      <tr key={doc.id} onClick={() => handleDocClick(doc)} title="Click to view chunks">
                        <td>
                          <div className="flex items-start gap-3">
                            <div className="w-8 h-8 rounded-lg bg-[var(--color-accent-soft)] text-[var(--color-accent)] grid place-items-center shrink-0 mt-0.5">
                              <FileText size={14} />
                            </div>
                            <div className="min-w-0">
                              <div className="font-semibold text-[13px] truncate max-w-[280px]">{doc.title}</div>
                              <div className="text-[11px] text-[var(--color-muted)] truncate max-w-[280px]">{doc.fileName} · {(doc.fileSize / 1024).toFixed(1)} KB</div>
                              {doc.status.toUpperCase() === 'FAILED' && doc.errorMessage && (
                                <div className="text-[11px] text-red-600 mt-1 max-w-[320px] break-words">Error: {doc.errorMessage}</div>
                              )}
                            </div>
                          </div>
                        </td>
                        <td>
                          <span className="text-[11px] font-semibold px-2 py-1 rounded-full bg-[var(--color-surface-2)] border border-[var(--color-border)] whitespace-nowrap">
                            {doc.documentType}
                          </span>
                        </td>
                        <td className="text-[12px] max-w-[140px] truncate">{doc.source ?? '—'}</td>
                        <td className="text-[12px]">{doc.version ?? '—'}</td>
                        <td>
                          <div className="flex flex-wrap items-center gap-1.5">
                            <span className={`text-[11px] font-bold px-2.5 py-1 rounded-full whitespace-nowrap ${badge.className}`}>{badge.label}</span>
                            <span className={`text-[11px] font-bold px-2.5 py-1 rounded-full whitespace-nowrap border ${emb.className}`} title={`Embeddings ${doc.embeddedChunkCount ?? 0}/${doc.chunkCount ?? 0} — ${doc.embeddingStatus}`}>
                              {emb.label}
                            </span>
                          </div>
                        </td>
                        <td className="text-[12px] font-semibold">{doc.chunkCount}</td>
                        <td className="text-[11px] text-[var(--color-muted)] whitespace-nowrap">{formatDate(doc.createdAt)}</td>
                        {isAdmin && (
                          <td onClick={e => e.stopPropagation()}>
                            {showEmbedBtn ? (
                              <button
                                className="btn btn-secondary text-[11px] px-2.5 py-1.5 whitespace-nowrap disabled:opacity-60 disabled:cursor-not-allowed"
                                disabled={embedLoadingId === doc.id}
                                onClick={e => handleEmbed(doc, e)}
                                title={doc.status.toUpperCase() !== 'READY' ? 'Document must be READY to embed' : 'Generate embeddings'}
                              >
                                {embedLoadingId === doc.id ? (
                                  <>
                                    <Loader2 size={12} className="animate-spin" /> Embedding…
                                  </>
                                ) : (
                                  'Generate Embeddings'
                                )}
                              </button>
                            ) : (
                              <span className="text-[11px] text-[var(--color-muted)]">—</span>
                            )}
                          </td>
                        )}
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>

            {totalPages > 1 && (
              <div className="flex items-center justify-between px-4 py-3 border-t border-[var(--color-border)] flex-wrap gap-3">
                <span className="text-[12px] text-[var(--color-muted)]">
                  Showing {page * size + 1}–{Math.min((page + 1) * size, totalElements)} of {totalElements.toLocaleString()}
                </span>
                <div className="flex gap-1 items-center">
                  <button
                    className="btn btn-ghost text-[12px] px-2"
                    disabled={page === 0}
                    onClick={() => setPage(p => Math.max(0, p - 1))}
                  >
                    ← Prev
                  </button>
                  {Array.from({ length: Math.min(5, totalPages) }, (_, i) => {
                    const startPage = Math.max(0, Math.min(page - 2, totalPages - 5))
                    const p = startPage + i
                    return (
                      <button
                        key={p}
                        className={`btn text-[12px] px-2.5 ${p === page ? 'btn-primary' : 'btn-ghost'}`}
                        onClick={() => setPage(p)}
                      >
                        {p + 1}
                      </button>
                    )
                  })}
                  <button
                    className="btn btn-ghost text-[12px] px-2"
                    disabled={page >= totalPages - 1}
                    onClick={() => setPage(p => Math.min(totalPages - 1, p + 1))}
                  >
                    Next →
                  </button>
                </div>
              </div>
            )}
          </>
        )}
      </div>

      {selectedDoc && (
        <div className="cmd-overlay" onClick={closeChunks} role="dialog" aria-modal="true" aria-label="Document chunks">
          <div
            className="cmd-panel"
            style={{ width: 760, maxWidth: '92vw', maxHeight: '86vh', display: 'flex', flexDirection: 'column' }}
            onClick={e => e.stopPropagation()}
          >
            <div className="flex items-start justify-between gap-3 p-4 border-b border-[var(--color-border)] shrink-0">
              <div className="min-w-0">
                <div className="eyebrow text-[var(--color-accent)]">CHUNKS · {chunks?.length ?? '—'} total</div>
                <h3 className="font-bold text-[15px] truncate" style={{ fontFamily: 'Manrope, system-ui, sans-serif' }}>
                  {selectedDoc.title}
                </h3>
                <div className="text-[11px] text-[var(--color-muted)] mt-0.5 flex flex-wrap gap-2">
                  <span>{selectedDoc.documentType}</span>
                  <span>·</span>
                  <span className={`font-bold ${selectedDoc.status === 'READY' ? 'text-emerald-600' : selectedDoc.status === 'FAILED' ? 'text-red-600' : 'text-amber-600'}`}>
                    {selectedDoc.status}
                  </span>
                  <span>·</span>
                  <span className={`font-bold ${(() => { const s = (selectedDoc.embeddingStatus ?? 'NOT_EMBEDDED').toUpperCase(); if (s==='READY') return 'text-emerald-600'; if (s==='PARTIAL') return 'text-amber-600'; if (s==='FAILED') return 'text-red-600'; return 'text-zinc-500'; })()}`}>
                    {(() => {
                      const eb = embeddingBadge(selectedDoc.embeddingStatus, selectedDoc.embeddedChunkCount ?? 0, selectedDoc.chunkCount ?? 0)
                      return `${selectedDoc.embeddingStatus} · ${eb.label}`
                    })()}
                  </span>
                  <span>·</span>
                  <span>{formatDate(selectedDoc.createdAt)}</span>
                  <span>·</span>
                  <span>{selectedDoc.fileName}</span>
                </div>
                {selectedDoc.errorMessage && selectedDoc.status.toUpperCase() === 'FAILED' && (
                  <div className="mt-2 text-[11px] text-red-600 bg-red-50 dark:bg-red-500/10 border border-red-200 dark:border-red-500/20 rounded-lg px-2.5 py-1.5 break-words">
                    Error: {selectedDoc.errorMessage}
                  </div>
                )}
              </div>
              <button className="icon-btn shrink-0" onClick={closeChunks} aria-label="Close">
                <X size={16} />
              </button>
            </div>

            <div className="flex-1 overflow-y-auto p-2">
              {chunksLoading && (
                <div className="flex flex-col items-center justify-center py-10 gap-3">
                  <Loader2 size={18} className="animate-spin text-[var(--color-accent)]" />
                  <span className="text-[13px] text-[var(--color-muted)]">Loading chunks…</span>
                  <div className="skeleton-table w-full px-4">
                    {Array.from({ length: 3 }).map((_, i) => (
                      <div key={i} className="skeleton-row" style={{ animationDelay: `${i * 0.08}s` }} />
                    ))}
                  </div>
                </div>
              )}

              {chunksError && !chunksLoading && (
                <div className="flex items-center gap-2 m-3 p-3 rounded-lg border border-red-200 bg-red-50 dark:bg-red-500/10 dark:border-red-500/20 text-[13px] text-red-700 dark:text-red-300">
                  <AlertCircle size={16} />
                  <span className="flex-1">{chunksError}</span>
                  <button className="btn btn-secondary text-[12px]" onClick={() => selectedDoc && handleDocClick(selectedDoc)}>
                    Retry
                  </button>
                </div>
              )}

              {!chunksLoading && !chunksError && chunks && chunks.length === 0 && (
                <div className="text-center py-10 text-[13px] text-[var(--color-muted)]">No chunks found for this document.</div>
              )}

              {!chunksLoading && !chunksError && chunks && chunks.length > 0 && (
                <div className="space-y-2 p-2">
                  {chunks.map(ch => {
                    const isExpanded = expanded.has(ch.chunkIndex)
                    const preview = ch.content.length > 200 ? ch.content.slice(0, 200) + '…' : ch.content
                    return (
                      <div key={ch.id} className="rounded-xl border border-[var(--color-border)] bg-[var(--color-surface)] overflow-hidden">
                        <div className="flex items-center gap-2 px-3 py-2.5 bg-[var(--color-surface-2)] border-b border-[var(--color-border)] flex-wrap">
                          <span className="text-[11px] font-bold px-2 py-1 rounded-full bg-[var(--color-accent-soft)] text-[var(--color-accent)]">#{ch.chunkIndex}</span>
                          <span className="text-[11px] text-[var(--color-muted)]">
                            {ch.section ? `Section: ${ch.section}` : 'Section: —'} · Page {ch.pageNumber ?? '—'} · {ch.tokenCount} tokens
                          </span>
                          <button className="btn btn-ghost ml-auto text-[11px] px-2 py-1" onClick={() => toggleExpand(ch.chunkIndex)}>
                            {isExpanded ? (
                              <>
                                Show less <ChevronUp size={12} />
                              </>
                            ) : (
                              <>
                                {ch.content.length > 200 ? 'Expand' : 'View'} <ChevronDown size={12} />
                              </>
                            )}
                          </button>
                        </div>
                        <div className="p-3">
                          <p className="text-[12px] leading-relaxed text-[var(--color-text)] whitespace-pre-wrap break-words">
                            {isExpanded ? ch.content : preview}
                          </p>
                          {ch.content.length > 200 && !isExpanded && (
                            <button className="text-[11px] font-semibold text-[var(--color-accent)] mt-2" onClick={() => toggleExpand(ch.chunkIndex)}>
                              Show full content ({ch.content.length} chars)
                            </button>
                          )}
                        </div>
                      </div>
                    )
                  })}
                </div>
              )}
            </div>

            <div className="p-3 border-t border-[var(--color-border)] flex justify-end shrink-0">
              <button className="btn btn-secondary" onClick={closeChunks}>
                Close
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
})
