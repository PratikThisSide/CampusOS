import { memo, useState, useMemo, useCallback, useRef, useEffect } from 'react'
import {
  CalendarDays, Clock, Users, Upload, AlertTriangle, ChevronRight,
  CheckCircle2, Loader2, AlertCircle, Trash2,
  Search, FileSpreadsheet, RefreshCw, Settings,
  ChevronLeft, BookOpen, Edit3, Eye, X,
} from 'lucide-react'
import { useAuth } from '@/context/authContext'
import {
  useAttendanceSessions,
  useSessionRoster,
  useSections,
  useTerms,
  useCourses,
} from '@/hooks/useAttendance'
import { attendanceApi, type ColumnMapping } from '@/api/attendance'
import type {
  AttendanceSession,
  AttendanceRecord,
  AttendanceImport,
  AttendanceImportRecord,
  AttendanceConflict,
  AttendanceStatus,
  ConflictResolution,
} from '@/types/attendance'
import clsx from 'clsx'

// ─── Sub-tab type ────────────────────────────────────────────────────────────
type SubTab = 'sessions' | 'take' | 'import' | 'conflicts' | 'history'

// ─── Utility helpers ─────────────────────────────────────────────────────────
function formatDate(iso: string) {
  return new Date(iso).toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' })
}
function formatTime(t: string | null) {
  if (!t) return '—'
  return t.slice(0, 5)
}
function getInitials(name: string) {
  return name.split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase()
}
function statusColor(s: string) {
  if (s === 'PRESENT') return 'bg-emerald-500/10 text-emerald-500'
  if (s === 'ABSENT') return 'bg-red-500/10 text-red-500'
  if (s === 'EXCUSED') return 'bg-amber-500/10 text-amber-500'
  return 'bg-gray-500/10 text-gray-500'
}
function sessionStatusColor(s: string) {
  if (s === 'SCHEDULED') return 'bg-blue-500/10 text-blue-500'
  if (s === 'IN_PROGRESS') return 'bg-amber-500/10 text-amber-500'
  if (s === 'COMPLETED') return 'bg-emerald-500/10 text-emerald-500'
  if (s === 'CANCELLED') return 'bg-red-500/10 text-red-500'
  return 'bg-gray-500/10 text-gray-500'
}
function importStatusColor(s: string) {
  if (s === 'COMPLETED') return 'bg-emerald-500/10 text-emerald-500'
  if (s === 'FAILED') return 'bg-red-500/10 text-red-500'
  if (s === 'PROCESSING') return 'bg-amber-500/10 text-amber-500'
  return 'bg-gray-500/10 text-gray-500'
}
function importRecordColor(s: string) {
  if (s === 'VALID') return 'bg-emerald-500/10 text-emerald-500'
  if (s === 'INVALID' || s === 'UNKNOWN_STUDENT') return 'bg-red-500/10 text-red-500'
  if (s === 'DUPLICATE') return 'bg-amber-500/10 text-amber-500'
  if (s === 'CONFLICT') return 'bg-purple-500/10 text-purple-500'
  return 'bg-gray-500/10 text-gray-500'
}
function formatBytes(b: number) {
  if (b < 1024) return b + ' B'
  if (b < 1048576) return (b / 1024).toFixed(1) + ' KB'
  return (b / 1048576).toFixed(1) + ' MB'
}

// ─── Main component ──────────────────────────────────────────────────────────
export const AttendancePage = memo(function AttendancePage() {
  const { user } = useAuth()
  const isAdmin = user?.role === 'ADMIN' || user?.role === 'PRINCIPAL' || user?.role === 'HOD'

  // ── Sub-tab state ──────────────────────────────────────────────────────────
  const [activeTab, setActiveTab] = useState<SubTab>('sessions')

  // ── Sessions state ─────────────────────────────────────────────────────────
  const [sessionCourseFilter, setSessionCourseFilter] = useState<string | undefined>(undefined)
  const [sessionSectionFilter, setSessionSectionFilter] = useState<string | undefined>(undefined)
  const [sessionTermFilter, setSessionTermFilter] = useState<string | undefined>(undefined)
  const [sessionStatusFilter, setSessionStatusFilter] = useState<string>('')
  const [sessionDateFrom, setSessionDateFrom] = useState('')
  const [sessionDateTo, setSessionDateTo] = useState('')
  const [selectedSessionId, setSelectedSessionId] = useState<string | null>(null)
  const [showCreateForm, setShowCreateForm] = useState(false)
  const [deleteConfirmId, setDeleteConfirmId] = useState<string | null>(null)
  const [sessionPage, setSessionPage] = useState(0)

  // ── Create form state ──────────────────────────────────────────────────────
  const [formCourseId, setFormCourseId] = useState('')
  const [formSectionId, setFormSectionId] = useState('')
  const [formFacultyId, setFormFacultyId] = useState('')
  const [formTermId, setFormTermId] = useState('')
  const [formDate, setFormDate] = useState('')
  const [formStartTime, setFormStartTime] = useState('')
  const [formEndTime, setFormEndTime] = useState('')
  const [formTopic, setFormTopic] = useState('')
  const [creatingSession, setCreatingSession] = useState(false)

  // ── Take attendance state ──────────────────────────────────────────────────
  const [marks, setMarks] = useState<Record<string, AttendanceStatus>>({})
  const [takeSearch, setTakeSearch] = useState('')
  const [submittingAttendance, setSubmittingAttendance] = useState(false)
  const [takeSessionId, setTakeSessionId] = useState<string | null>(null)
  const [focusedIndex, setFocusedIndex] = useState(0)
  const searchDebounceRef = useRef<ReturnType<typeof setTimeout> | null>(null)
  const [debouncedSearch, setDebouncedSearch] = useState('')
  const takeSearchRef = useRef<HTMLInputElement>(null)

  // ── Import state ───────────────────────────────────────────────────────────
  const [importFile, setImportFile] = useState<File | null>(null)
  const [importStep, setImportStep] = useState<'upload' | 'mapping' | 'preview' | 'result'>('upload')
  const [detectedColumns, setDetectedColumns] = useState<string[]>([])
  const [columnMapping, setColumnMapping] = useState<ColumnMapping>({
    enrollmentNoColumn: 0,
    studentNameColumn: 1,
    courseCodeColumn: 2,
    sectionNameColumn: 3,
    dateColumn: 4,
    statusColumn: 5,
  })
  const [uploading, setUploading] = useState(false)
  const [currentImport, setCurrentImport] = useState<AttendanceImport | null>(null)
  const [importRecords, setImportRecords] = useState<AttendanceImportRecord[]>([])
  const [confirmingImport, setConfirmingImport] = useState(false)
  const fileInputRef = useRef<HTMLInputElement>(null)

  // ── Conflicts state ────────────────────────────────────────────────────────
  const [conflicts, setConflicts] = useState<AttendanceConflict[]>([])
  const [loadingConflicts, setLoadingConflicts] = useState(false)
  const [conflictReason, setConflictReason] = useState<Record<string, string>>({})
  const [resolvingId, setResolvingId] = useState<string | null>(null)

  // ── Import history state ───────────────────────────────────────────────────
  const [importHistory, setImportHistory] = useState<AttendanceImport[]>([])
  const [loadingHistory, setLoadingHistory] = useState(false)

  // ── Threshold state ────────────────────────────────────────────────────────
  const [threshold, setThreshold] = useState<number | null>(null)
  const [thresholdInput, setThresholdInput] = useState('')
  const [savingThreshold, setSavingThreshold] = useState(false)

  // ── Error state ────────────────────────────────────────────────────────────
  const [error, setError] = useState<string | null>(null)

  // ── Hooks ──────────────────────────────────────────────────────────────────
  const { data: courses } = useCourses()
  const { data: terms } = useTerms()
  const { data: sections } = useSections(
    sessionCourseFilter || formCourseId || undefined,
    sessionTermFilter || formTermId || undefined
  )

  const { data: sessionsData, loading: sessionsLoading, error: sessionsError, refetch: refetchSessions } = useAttendanceSessions({
    courseId: sessionCourseFilter,
    sectionId: sessionSectionFilter,
    termId: sessionTermFilter,
    status: sessionStatusFilter || undefined,
    page: sessionPage,
    size: 20,
  })

  const takeRecords = useSessionRoster(takeSessionId)

  const sessions = useMemo(() => sessionsData?.content ?? [], [sessionsData?.content])
  const totalSessions = sessionsData?.totalElements ?? 0
  const totalSessionPages = sessionsData?.totalPages ?? 0

  // ── Selected session ───────────────────────────────────────────────────────
  const selectedSession = useMemo(
    () => sessions.find(s => s.id === selectedSessionId) ?? null,
    [sessions, selectedSessionId]
  )

  const takeSession = useMemo(
    () => sessions.find(s => s.id === takeSessionId) ?? null,
    [sessions, takeSessionId]
  )

  // ── Load threshold ─────────────────────────────────────────────────────────
  useEffect(() => {
    attendanceApi.getThreshold()
      .then(r => { setThreshold(r.minimumAttendancePercentage); setThresholdInput(String(r.minimumAttendancePercentage)) })
      .catch(() => {})
  }, [])

  // ── Debounce search ────────────────────────────────────────────────────────
  useEffect(() => {
    if (searchDebounceRef.current) clearTimeout(searchDebounceRef.current)
    searchDebounceRef.current = setTimeout(() => setDebouncedSearch(takeSearch), 300)
    return () => { if (searchDebounceRef.current) clearTimeout(searchDebounceRef.current) }
  }, [takeSearch])

  // ── Keyboard shortcuts for take attendance ─────────────────────────────────
  useEffect(() => {
    if (activeTab !== 'take') return
    const handler = (e: KeyboardEvent) => {
      const studentList = takeRecords.records
      if (!studentList.length) return
      if (e.key === 'ArrowDown') {
        e.preventDefault()
        setFocusedIndex(i => Math.min(i + 1, studentList.length - 1))
      } else if (e.key === 'ArrowUp') {
        e.preventDefault()
        setFocusedIndex(i => Math.max(i - 1, 0))
      } else if (e.key === '1') {
        e.preventDefault()
        setMarks(m => ({ ...m, [studentList[focusedIndex]?.studentId]: 'PRESENT' }))
      } else if (e.key === '2') {
        e.preventDefault()
        setMarks(m => ({ ...m, [studentList[focusedIndex]?.studentId]: 'ABSENT' }))
      } else if (e.key === '3') {
        e.preventDefault()
        setMarks(m => ({ ...m, [studentList[focusedIndex]?.studentId]: 'EXCUSED' }))
      }
    }
    window.addEventListener('keydown', handler)
    return () => window.removeEventListener('keydown', handler)
  }, [activeTab, focusedIndex, takeRecords.records])

  // ── Stats ──────────────────────────────────────────────────────────────────
  const sessionStats = useMemo(() => {
    return {
      total: totalSessions,
      scheduled: sessions.filter(s => s.status === 'SCHEDULED').length,
      inProgress: sessions.filter(s => s.status === 'IN_PROGRESS').length,
      completed: sessions.filter(s => s.status === 'COMPLETED').length,
    }
  }, [sessions, totalSessions])

  const takeStats = useMemo(() => {
    const entries = Object.values(marks)
    return {
      present: entries.filter(s => s === 'PRESENT').length,
      absent: entries.filter(s => s === 'ABSENT').length,
      excused: entries.filter(s => s === 'EXCUSED').length,
      total: takeRecords.records.length,
    }
  }, [marks, takeRecords.records.length])

  const filteredStudents = useMemo(() => {
    if (!debouncedSearch) return takeRecords.records
    const q = debouncedSearch.toLowerCase()
    return takeRecords.records.filter(r =>
      r.studentName.toLowerCase().includes(q) || r.enrollmentNo.toLowerCase().includes(q)
    )
  }, [takeRecords.records, debouncedSearch])

  // ── Session form validation ────────────────────────────────────────────────
  const isFormValid = formCourseId && formSectionId && formFacultyId && formTermId && formDate

  // ═══════════════════════════════════════════════════════════════════════════
  // HANDLERS
  // ═══════════════════════════════════════════════════════════════════════════

  const handleCreateSession = useCallback(async () => {
    if (!isFormValid) return
    setCreatingSession(true)
    setError(null)
    try {
      await attendanceApi.createSession({
        courseId: formCourseId,
        sectionId: formSectionId,
        facultyId: formFacultyId,
        academicTermId: formTermId,
        sessionDate: formDate,
        startTime: formStartTime || undefined,
        endTime: formEndTime || undefined,
        topic: formTopic || undefined,
      })
      setShowCreateForm(false)
      setFormCourseId('')
      setFormSectionId('')
      setFormFacultyId('')
      setFormTermId('')
      setFormDate('')
      setFormStartTime('')
      setFormEndTime('')
      setFormTopic('')
      refetchSessions()
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to create session'
      setError(msg)
    } finally {
      setCreatingSession(false)
    }
  }, [isFormValid, formCourseId, formSectionId, formFacultyId, formTermId, formDate, formStartTime, formEndTime, formTopic, refetchSessions])

  const handleDeleteSession = useCallback(async (id: string) => {
    try {
      await attendanceApi.deleteSession(id)
      setDeleteConfirmId(null)
      if (selectedSessionId === id) setSelectedSessionId(null)
      refetchSessions()
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to delete session'
      setError(msg)
    }
  }, [selectedSessionId, refetchSessions])

  const handleStartTakeAttendance = useCallback((sessionId: string) => {
    setTakeSessionId(sessionId)
    setMarks({})
    setTakeSearch('')
    setDebouncedSearch('')
    setFocusedIndex(0)
    setActiveTab('take')
  }, [])

  const handleSubmitAttendance = useCallback(async () => {
    if (!takeSessionId) return
    const marksList = Object.entries(marks).map(([studentId, status]) => ({ studentId, status }))
    if (marksList.length === 0) return
    setSubmittingAttendance(true)
    setError(null)
    try {
      await attendanceApi.submitBatchAttendance(takeSessionId, marksList)
      setMarks({})
      takeRecords.refetch()
      refetchSessions()
      setActiveTab('sessions')
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to submit attendance'
      setError(msg)
    } finally {
      setSubmittingAttendance(false)
    }
  }, [takeSessionId, marks, takeRecords, refetchSessions])

  const handleFileSelect = useCallback(async (file: File) => {
    setImportFile(file)
    setImportStep('mapping')
    setError(null)
    try {
      const detection = await attendanceApi.detectColumns(file)
      const cols = detection.columns.map(c => c.trim().replace(/"/g, ''))
      setDetectedColumns(cols)
      setColumnMapping({
        enrollmentNoColumn: cols.findIndex(c => /enroll|id|reg|roll/i.test(c)),
        studentNameColumn: cols.findIndex(c => /name|student/i.test(c)),
        courseCodeColumn: cols.findIndex(c => /course|code|subject/i.test(c)),
        sectionNameColumn: cols.findIndex(c => /section|sec/i.test(c)),
        dateColumn: cols.findIndex(c => /date/i.test(c)),
        statusColumn: cols.findIndex(c => /status|attend/i.test(c)),
      })
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to read file'
      setError(msg)
      setImportStep('upload')
    }
  }, [])

  const handleUploadImport = useCallback(async () => {
    if (!importFile) return
    setUploading(true)
    setError(null)
    try {
      const result = await attendanceApi.uploadImport(importFile, columnMapping)
      setCurrentImport(result)
      setImportStep('preview')
      const records = await attendanceApi.getImportRecords(result.id)
      setImportRecords(records)
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to upload file'
      setError(msg)
    } finally {
      setUploading(false)
    }
  }, [importFile, columnMapping])

  const handleConfirmImport = useCallback(async () => {
    if (!currentImport) return
    setConfirmingImport(true)
    setError(null)
    try {
      const result = await attendanceApi.confirmImport(currentImport.id)
      setCurrentImport(result)
      setImportStep('result')
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to confirm import'
      setError(msg)
    } finally {
      setConfirmingImport(false)
    }
  }, [currentImport])

  const handleResetImport = useCallback(() => {
    setImportFile(null)
    setCurrentImport(null)
    setImportRecords([])
    setImportStep('upload')
    setDetectedColumns([])
    setError(null)
  }, [])

  const handleResolveConflict = useCallback(async (id: string, resolution: ConflictResolution) => {
    setResolvingId(id)
    setError(null)
    try {
      await attendanceApi.resolveConflict(id, resolution, conflictReason[id] || undefined)
      setConflicts(prev => prev.filter(c => c.id !== id))
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to resolve conflict'
      setError(msg)
    } finally {
      setResolvingId(null)
    }
  }, [conflictReason])

  const handleLoadConflicts = useCallback(async () => {
    setLoadingConflicts(true)
    setError(null)
    try {
      const impPage = await attendanceApi.listImports(undefined, 0, 100)
      const allConflicts: AttendanceConflict[] = []
      for (const imp of impPage.content) {
        try {
          const confs = await attendanceApi.getImportConflicts(imp.id)
          allConflicts.push(...confs.filter(c => !c.resolution))
        } catch { /* skip */ }
      }
      setConflicts(allConflicts)
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to load conflicts'
      setError(msg)
    } finally {
      setLoadingConflicts(false)
    }
  }, [])

  const handleLoadHistory = useCallback(async () => {
    setLoadingHistory(true)
    try {
      const result = await attendanceApi.listImports(undefined, 0, 50)
      setImportHistory(result.content)
    } catch { /* noop */ }
    finally { setLoadingHistory(false) }
  }, [])

  const handleSaveThreshold = useCallback(async () => {
    setSavingThreshold(true)
    setError(null)
    try {
      await attendanceApi.updateThreshold(thresholdInput)
      setThreshold(Number(thresholdInput))
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to save threshold'
      setError(msg)
    } finally {
      setSavingThreshold(false)
    }
  }, [thresholdInput])

  // ═══════════════════════════════════════════════════════════════════════════
  // RENDER
  // ═══════════════════════════════════════════════════════════════════════════

  const TABS: { key: SubTab; label: string; icon: React.ReactNode }[] = [
    { key: 'sessions', label: 'Sessions', icon: <CalendarDays size={16} /> },
    { key: 'take', label: 'Take Attendance', icon: <CheckCircle2 size={16} /> },
    { key: 'import', label: 'Import', icon: <Upload size={16} /> },
    { key: 'conflicts', label: 'Conflicts', icon: <AlertTriangle size={16} /> },
    { key: 'history', label: 'Import History', icon: <FileSpreadsheet size={16} /> },
  ]

  return (
    <div className="animate-fade-in">
      {/* ── Hero ──────────────────────────────────────────────────────────── */}
      <div className="page-hero flex items-start justify-between flex-wrap gap-4">
        <div>
          <div className="eyebrow">ATTENDANCE MANAGEMENT</div>
          <h1>Attendance</h1>
          <p>Create sessions, mark attendance, import records and resolve conflicts.</p>
          {error && (
            <div className="flex items-center gap-3 mt-2 text-[12px] text-red-500 bg-red-500/10 px-3 py-2 rounded-lg">
              <AlertCircle size={14} />
              <span>{error}</span>
              <button onClick={() => setError(null)} className="underline font-semibold hover:text-red-400">Dismiss</button>
            </div>
          )}
        </div>
      </div>

      {/* ── Sub-tabs ──────────────────────────────────────────────────────── */}
      <div className="flex gap-1 mb-5 p-1 rounded-xl bg-[var(--color-surface)] border border-[var(--color-border)]">
        {TABS.map(tab => (
          <button
            key={tab.key}
            className={clsx(
              'flex items-center gap-2 px-4 py-2 rounded-lg text-[13px] font-semibold transition-all',
              activeTab === tab.key
                ? 'bg-[var(--color-accent)] text-white'
                : 'text-[var(--color-muted)] hover:text-[var(--color-text)] hover:bg-[var(--color-surface-2)]'
            )}
            onClick={() => {
              setActiveTab(tab.key)
              if (tab.key === 'conflicts') handleLoadConflicts()
              if (tab.key === 'history') handleLoadHistory()
            }}
          >
            {tab.icon}
            {tab.label}
          </button>
        ))}
      </div>

      {/* ═════════════════════════════════════════════════════════════════════ */}
      {/* TAB 1: SESSIONS                                                     */}
      {/* ═════════════════════════════════════════════════════════════════════ */}
      {activeTab === 'sessions' && (
        <div>
          {/* Stats */}
          <div className="stat-grid">
            <div className="stat-card">
              <div className="label">Total Sessions</div>
              <div className="value">{sessionsLoading ? <Loader2 size={20} className="animate-spin" /> : sessionStats.total}</div>
            </div>
            <div className="stat-card">
              <div className="label">Scheduled</div>
              <div className="value text-blue-500">{sessionsLoading ? <Loader2 size={20} className="animate-spin" /> : sessionStats.scheduled}</div>
            </div>
            <div className="stat-card">
              <div className="label">In Progress</div>
              <div className="value text-amber-500">{sessionsLoading ? <Loader2 size={20} className="animate-spin" /> : sessionStats.inProgress}</div>
            </div>
            <div className="stat-card">
              <div className="label">Completed</div>
              <div className="value text-emerald-500">{sessionsLoading ? <Loader2 size={20} className="animate-spin" /> : sessionStats.completed}</div>
            </div>
          </div>

          <div className="flex gap-4" style={{ minHeight: 400 }}>
            {/* ── Left panel: Filters + Session list ──────────────────────── */}
            <div className="flex-1 min-w-0">
              <div className="panel mb-4">
                <div className="panel-head">
                  <div>
                    <div className="eyebrow">FILTERS</div>
                    <h3>Session Filters</h3>
                  </div>
                  <div className="flex gap-2">
                    <button className="btn btn-ghost text-[12px]" onClick={() => {
                      setSessionCourseFilter(undefined)
                      setSessionSectionFilter(undefined)
                      setSessionTermFilter(undefined)
                      setSessionStatusFilter('')
                      setSessionDateFrom('')
                      setSessionDateTo('')
                    }}>
                      <RefreshCw size={14} /> Reset
                    </button>
                    <button className="btn btn-primary text-[12px]" onClick={() => setShowCreateForm(true)}>
                      + New Session
                    </button>
                  </div>
                </div>
                <div className="panel-body">
                  <div className="flex flex-wrap gap-3">
                    <select
                      className="select-styled h-9 text-[12px]"
                      value={sessionCourseFilter ?? ''}
                      onChange={e => { setSessionCourseFilter(e.target.value || undefined); setSessionSectionFilter(undefined); setSessionPage(0) }}
                    >
                      <option value="">All courses</option>
                      {courses.map(c => <option key={c.id} value={c.id}>{c.code} — {c.name}</option>)}
                    </select>
                    <select
                      className="select-styled h-9 text-[12px]"
                      value={sessionSectionFilter ?? ''}
                      onChange={e => { setSessionSectionFilter(e.target.value || undefined); setSessionPage(0) }}
                    >
                      <option value="">All sections</option>
                      {sections.map(s => <option key={s.id} value={s.id}>{s.sectionName}</option>)}
                    </select>
                    <select
                      className="select-styled h-9 text-[12px]"
                      value={sessionTermFilter ?? ''}
                      onChange={e => { setSessionTermFilter(e.target.value || undefined); setSessionPage(0) }}
                    >
                      <option value="">All terms</option>
                      {terms.map(t => <option key={t.id} value={t.id}>{t.termName}</option>)}
                    </select>
                    <select
                      className="select-styled h-9 text-[12px]"
                      value={sessionStatusFilter}
                      onChange={e => { setSessionStatusFilter(e.target.value); setSessionPage(0) }}
                    >
                      <option value="">All statuses</option>
                      <option value="SCHEDULED">Scheduled</option>
                      <option value="IN_PROGRESS">In Progress</option>
                      <option value="COMPLETED">Completed</option>
                      <option value="CANCELLED">Cancelled</option>
                    </select>
                    <input
                      type="date"
                      className="h-9 px-3 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface)] text-[12px] text-[var(--color-text)] outline-none focus:border-[var(--color-accent)]"
                      value={sessionDateFrom}
                      onChange={e => setSessionDateFrom(e.target.value)}
                      placeholder="From"
                    />
                    <input
                      type="date"
                      className="h-9 px-3 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface)] text-[12px] text-[var(--color-text)] outline-none focus:border-[var(--color-accent)]"
                      value={sessionDateTo}
                      onChange={e => setSessionDateTo(e.target.value)}
                      placeholder="To"
                    />
                  </div>
                </div>
              </div>

              {/* Session list */}
              <div className="panel">
                <div className="panel-head">
                  <div>
                    <div className="eyebrow">SESSIONS</div>
                    <h3>Attendance Sessions ({totalSessions})</h3>
                  </div>
                </div>

                {sessionsLoading && (
                  <div className="flex flex-col items-center justify-center py-12">
                    <div className="skeleton-table">
                      {Array.from({ length: 4 }).map((_, i) => (
                        <div key={i} className="skeleton-card" style={{ animationDelay: `${i * 0.1}s` }} />
                      ))}
                    </div>
                    <span className="mt-3 text-[13px] text-[var(--color-muted)]">Loading sessions...</span>
                  </div>
                )}

                {!sessionsLoading && sessions.length === 0 && (
                  <div className="flex flex-col items-center justify-center py-12 text-[13px] text-[var(--color-muted)]">
                    <CalendarDays size={32} className="mb-2 opacity-50" />
                    {sessionsError ? 'Failed to load sessions.' : 'No sessions found.'}
                    {sessionsError && (
                      <button className="btn btn-secondary mt-3 text-[12px]" onClick={refetchSessions}>Retry</button>
                    )}
                  </div>
                )}

                {!sessionsLoading && sessions.length > 0 && (
                  <div className="flex flex-col gap-2 p-4">
                    {sessions.map(s => (
                      <div
                        key={s.id}
                        className={clsx(
                          'p-4 rounded-xl border cursor-pointer transition-all',
                          selectedSessionId === s.id
                            ? 'border-[var(--color-accent)] bg-[var(--color-accent-soft)]'
                            : 'border-[var(--color-border)] bg-[var(--color-surface-2)] hover:border-[var(--color-accent)]/50'
                        )}
                        onClick={() => setSelectedSessionId(selectedSessionId === s.id ? null : s.id)}
                      >
                        <div className="flex items-start justify-between gap-3">
                          <div className="flex-1 min-w-0">
                            <div className="flex items-center gap-2 mb-1">
                              <span className="font-bold text-[14px]">{s.courseCode}</span>
                              <span className="text-[var(--color-muted)] text-[12px]">· {s.sectionName}</span>
                              <span className={clsx('text-[10px] font-bold px-2 py-0.5 rounded-full', sessionStatusColor(s.status))}>
                                {s.status.replace('_', ' ')}
                              </span>
                            </div>
                            <div className="flex items-center gap-3 text-[12px] text-[var(--color-muted)]">
                              <span className="flex items-center gap-1"><CalendarDays size={12} /> {formatDate(s.sessionDate)}</span>
                              <span className="flex items-center gap-1"><Clock size={12} /> {formatTime(s.startTime)} – {formatTime(s.endTime)}</span>
                            </div>
                            {s.topic && <div className="text-[12px] text-[var(--color-muted)] mt-1 italic">{s.topic}</div>}
                            <div className="flex items-center gap-3 mt-2 text-[11px]">
                              <span className="text-emerald-500 font-semibold">✓ {s.presentCount} present</span>
                              <span className="text-red-500 font-semibold">✗ {s.absentCount} absent</span>
                              <span className="text-amber-500 font-semibold">○ {s.excusedCount} excused</span>
                              <span className="text-[var(--color-muted)]">/ {s.totalStudents} total</span>
                            </div>
                          </div>
                          <div className="flex items-center gap-1 flex-shrink-0">
                            <button
                              className="btn btn-primary text-[11px] px-3"
                              onClick={(e) => { e.stopPropagation(); handleStartTakeAttendance(s.id) }}
                            >
                              <CheckCircle2 size={13} /> Mark
                            </button>
                            <button
                              className="btn btn-ghost text-[var(--color-red)] text-[11px] px-2"
                              onClick={(e) => { e.stopPropagation(); setDeleteConfirmId(s.id) }}
                            >
                              <Trash2 size={13} />
                            </button>
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                )}

                {!sessionsLoading && totalSessionPages > 1 && (
                  <div className="flex items-center justify-between px-4 py-3 border-t border-[var(--color-border)]">
                    <span className="text-[12px] text-[var(--color-muted)]">
                      Page {sessionPage + 1} of {totalSessionPages}
                    </span>
                    <div className="flex gap-1">
                      <button
                        className="btn btn-ghost text-[12px] px-2"
                        disabled={sessionPage === 0}
                        onClick={() => setSessionPage(p => Math.max(0, p - 1))}
                      >← Prev</button>
                      <button
                        className="btn btn-ghost text-[12px] px-2"
                        disabled={sessionPage >= totalSessionPages - 1}
                        onClick={() => setSessionPage(p => Math.min(totalSessionPages - 1, p + 1))}
                      >Next →</button>
                    </div>
                  </div>
                )}
              </div>
            </div>

            {/* ── Right panel: Session detail ─────────────────────────────── */}
            <div className="w-[380px] flex-shrink-0">
              {selectedSession ? (
                <SessionDetail
                  session={selectedSession}
                  onMarkAttendance={handleStartTakeAttendance}
                  onDelete={() => setDeleteConfirmId(selectedSession.id)}
                />
              ) : (
                <div className="panel">
                  <div className="flex flex-col items-center justify-center py-16 text-[13px] text-[var(--color-muted)]">
                    <Eye size={32} className="mb-2 opacity-50" />
                    Select a session to view details
                  </div>
                </div>
              )}
            </div>
          </div>

          {/* ── Attendance Policy ─────────────────────────────────────────── */}
          <div className="panel mt-4">
            <div className="panel-head">
              <div>
                <div className="eyebrow">POLICY</div>
                <h3>Attendance Threshold</h3>
              </div>
            </div>
            <div className="panel-body flex items-center gap-4">
              <div className="flex-1">
                <p className="text-[13px] text-[var(--color-muted)] mb-2">
                  Students falling below this minimum percentage are flagged as at-risk.
                </p>
                <div className="flex items-center gap-3">
                  {isAdmin ? (
                    <>
                      <input
                        type="number"
                        min={0}
                        max={100}
                        className="h-9 w-24 px-3 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface)] text-[13px] text-[var(--color-text)] outline-none focus:border-[var(--color-accent)] text-center"
                        value={thresholdInput}
                        onChange={e => setThresholdInput(e.target.value)}
                      />
                      <span className="text-[13px] text-[var(--color-muted)]">%</span>
                      <button
                        className="btn btn-primary text-[12px]"
                        onClick={handleSaveThreshold}
                        disabled={savingThreshold || thresholdInput === String(threshold)}
                      >
                        {savingThreshold ? <Loader2 size={14} className="animate-spin" /> : <Settings size={14} />}
                        Save
                      </button>
                    </>
                  ) : (
                    <span className="font-bold text-[20px]" style={{ fontFamily: 'Manrope, system-ui, sans-serif' }}>
                      {threshold ?? '—'}%
                    </span>
                  )}
                </div>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* ═════════════════════════════════════════════════════════════════════ */}
      {/* TAB 2: TAKE ATTENDANCE                                               */}
      {/* ═════════════════════════════════════════════════════════════════════ */}
      {activeTab === 'take' && (
        <div>
          {!takeSessionId ? (
            <div className="panel">
              <div className="panel-head">
                <div>
                  <div className="eyebrow">SELECT SESSION</div>
                  <h3>Choose a session to mark attendance</h3>
                </div>
                <button className="btn btn-secondary text-[12px]" onClick={() => setActiveTab('sessions')}>
                  <ChevronLeft size={14} /> Back to Sessions
                </button>
              </div>
              <div className="p-4 flex flex-col gap-2">
                {sessions.filter(s => s.status !== 'COMPLETED').map(s => (
                  <div
                    key={s.id}
                    className="p-4 rounded-xl border border-[var(--color-border)] bg-[var(--color-surface-2)] hover:border-[var(--color-accent)]/50 cursor-pointer transition-all flex items-center justify-between"
                    onClick={() => handleStartTakeAttendance(s.id)}
                  >
                    <div>
                      <div className="font-bold text-[13px]">{s.courseCode} — {s.sectionName}</div>
                      <div className="text-[12px] text-[var(--color-muted)]">{formatDate(s.sessionDate)} · {s.topic || 'No topic'}</div>
                    </div>
                    <ChevronRight size={16} className="text-[var(--color-muted)]" />
                  </div>
                ))}
                {sessions.filter(s => s.status !== 'COMPLETED').length === 0 && !sessionsLoading && (
                  <div className="text-center py-8 text-[13px] text-[var(--color-muted)]">No available sessions to mark.</div>
                )}
              </div>
            </div>
          ) : (
            <>
              {/* Top bar */}
              <div className="panel mb-4">
                <div className="panel-head">
                  <div className="flex items-center gap-3">
                    <button className="btn btn-ghost text-[12px] px-2" onClick={() => { setTakeSessionId(null); setActiveTab('sessions') }}>
                      <ChevronLeft size={14} /> Back
                    </button>
                    <div>
                      <div className="eyebrow">MARKING</div>
                      <h3>{takeSession?.courseCode} — {takeSession?.sectionName}</h3>
                    </div>
                  </div>
                  <div className="flex items-center gap-2 text-[12px] text-[var(--color-muted)]">
                    <CalendarDays size={14} /> {takeSession && formatDate(takeSession.sessionDate)}
                    <span className="mx-1">·</span>
                    <Users size={14} /> {takeRecords.records.length} students
                  </div>
                </div>
              </div>

              {/* Toolbar */}
              <div className="flex items-center gap-3 mb-4">
                <div className="relative flex-1 max-w-sm">
                  <Search size={14} className="absolute left-3 top-1/2 -translate-y-1/2 text-[var(--color-muted)]" />
                  <input
                    ref={takeSearchRef}
                    className="h-9 pl-9 pr-3 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface)] text-[13px] text-[var(--color-text)] outline-none focus:border-[var(--color-accent)] w-full"
                    placeholder="Search by name or enrollment no..."
                    value={takeSearch}
                    onChange={e => setTakeSearch(e.target.value)}
                  />
                </div>
                <button
                  className="btn btn-secondary text-[12px]"
                  onClick={() => {
                    const updates: Record<string, AttendanceStatus> = {}
                    filteredStudents.forEach(r => { updates[r.studentId] = 'PRESENT' })
                    setMarks(m => ({ ...m, ...updates }))
                  }}
                >
                  All Present
                </button>
                <button
                  className="btn btn-secondary text-[12px]"
                  onClick={() => {
                    const updates: Record<string, AttendanceStatus> = {}
                    filteredStudents.forEach(r => { updates[r.studentId] = 'ABSENT' })
                    setMarks(m => ({ ...m, ...updates }))
                  }}
                >
                  All Absent
                </button>
              </div>

              {/* Student list */}
              <div className="panel">
                {takeRecords.loading && (
                  <div className="flex flex-col items-center justify-center py-12">
                    <div className="skeleton-table">
                      {Array.from({ length: 8 }).map((_, i) => (
                        <div key={i} className="skeleton-row" style={{ animationDelay: `${i * 0.05}s` }} />
                      ))}
                    </div>
                    <span className="mt-3 text-[13px] text-[var(--color-muted)]">Loading students...</span>
                  </div>
                )}

                {!takeRecords.loading && filteredStudents.length === 0 && (
                  <div className="flex flex-col items-center justify-center py-12 text-[13px] text-[var(--color-muted)]">
                    <Users size={32} className="mb-2 opacity-50" />
                    {takeRecords.error ? 'Failed to load students.' : 'No students found.'}
                  </div>
                )}

                {!takeRecords.loading && filteredStudents.length > 0 && (
                  <div style={{ maxHeight: '60vh', overflowY: 'auto' }}>
                    <table className="data-table">
                      <thead className="sticky top-0 bg-[var(--color-surface)] z-10">
                        <tr>
                          <th style={{ width: 40 }}>#</th>
                          <th>Student</th>
                          <th>Enrollment</th>
                          <th style={{ textAlign: 'center' }}>Status</th>
                        </tr>
                      </thead>
                      <tbody>
                        {filteredStudents.map((r, idx) => {
                          const currentStatus = marks[r.studentId] ?? r.status
                          return (
                            <tr
                              key={r.studentId}
                              className={clsx(focusedIndex === idx && 'bg-[var(--color-accent-soft)]')}
                              onClick={() => setFocusedIndex(idx)}
                            >
                              <td className="text-[var(--color-muted)] text-[12px]">{idx + 1}</td>
                              <td>
                                <div className="flex items-center gap-3">
                                  <div className="avatar sm">{getInitials(r.studentName)}</div>
                                  <span className="font-semibold text-[13px]">{r.studentName}</span>
                                </div>
                              </td>
                              <td className="text-[var(--color-muted)] text-[12px]">{r.enrollmentNo}</td>
                              <td>
                                <div className="flex items-center justify-center gap-1">
                                  {(['PRESENT', 'ABSENT', 'EXCUSED'] as AttendanceStatus[]).map(status => (
                                    <button
                                      key={status}
                                      className={clsx(
                                        'px-3 py-1 rounded-lg text-[11px] font-semibold transition-all border',
                                        currentStatus === status
                                          ? statusColor(status) + ' border-current'
                                          : 'border-transparent text-[var(--color-muted)] hover:bg-[var(--color-surface-2)]'
                                      )}
                                      onClick={(e) => {
                                        e.stopPropagation()
                                        setMarks(m => ({ ...m, [r.studentId]: status }))
                                      }}
                                    >
                                      {status === 'PRESENT' ? '✓ Present' : status === 'ABSENT' ? '✗ Absent' : '○ Excused'}
                                    </button>
                                  ))}
                                </div>
                              </td>
                            </tr>
                          )
                        })}
                      </tbody>
                    </table>
                  </div>
                )}
              </div>

              {/* Bottom bar */}
              <div className="sticky bottom-0 mt-4 p-4 rounded-xl border border-[var(--color-border)] bg-[var(--color-surface)] flex items-center justify-between gap-4" style={{ boxShadow: '0 -4px 20px rgba(0,0,0,0.05)' }}>
                <div className="flex items-center gap-6 text-[13px]">
                  <span className="text-emerald-500 font-semibold">✓ {takeStats.present} present</span>
                  <span className="text-red-500 font-semibold">✗ {takeStats.absent} absent</span>
                  <span className="text-amber-500 font-semibold">○ {takeStats.excused} excused</span>
                  <span className="text-[var(--color-muted)]">/ {takeStats.total} total</span>
                </div>
                <div className="flex items-center gap-4">
                  <div className="w-40">
                    <div className="flex justify-between text-[11px] text-[var(--color-muted)] mb-1">
                      <span>Completion</span>
                      <span>{takeStats.total > 0 ? Math.round(((takeStats.present + takeStats.absent + takeStats.excused) / takeStats.total) * 100) : 0}%</span>
                    </div>
                    <div className="h-2 rounded-full bg-[var(--color-surface-3)] overflow-hidden">
                      <div
                        className="h-full rounded-full bg-[var(--color-accent)] transition-all"
                        style={{ width: `${takeStats.total > 0 ? ((takeStats.present + takeStats.absent + takeStats.excused) / takeStats.total) * 100 : 0}%` }}
                      />
                    </div>
                  </div>
                  <button
                    className="btn btn-primary"
                    disabled={submittingAttendance || (takeStats.present + takeStats.absent + takeStats.excused) === 0}
                    onClick={handleSubmitAttendance}
                  >
                    {submittingAttendance ? <Loader2 size={14} className="animate-spin" /> : <CheckCircle2 size={14} />}
                    Submit Attendance
                  </button>
                </div>
              </div>
            </>
          )}
        </div>
      )}

      {/* ═════════════════════════════════════════════════════════════════════ */}
      {/* TAB 3: IMPORT                                                        */}
      {/* ═════════════════════════════════════════════════════════════════════ */}
      {activeTab === 'import' && (
        <div>
          {/* Steps indicator */}
          <div className="panel mb-4">
            <div className="flex items-center justify-between p-4">
              {(['upload', 'mapping', 'preview', 'result'] as const).map((step, idx) => (
                <div key={step} className="flex items-center gap-2">
                  <div className={clsx(
                    'w-8 h-8 rounded-full flex items-center justify-center text-[12px] font-bold',
                    importStep === step ? 'bg-[var(--color-accent)] text-white' :
                    (['upload', 'mapping', 'preview', 'result'].indexOf(importStep) > idx) ? 'bg-emerald-500 text-white' :
                    'bg-[var(--color-surface-3)] text-[var(--color-muted)]'
                  )}>
                    {idx + 1}
                  </div>
                  <span className={clsx(
                    'text-[12px] font-semibold',
                    importStep === step ? 'text-[var(--color-text)]' : 'text-[var(--color-muted)]'
                  )}>
                    {step === 'upload' ? 'Upload' : step === 'mapping' ? 'Map Columns' : step === 'preview' ? 'Preview' : 'Result'}
                  </span>
                  {idx < 3 && <ChevronRight size={14} className="text-[var(--color-muted)] mx-2" />}
                </div>
              ))}
            </div>
          </div>

          {/* Step 1: Upload */}
          {importStep === 'upload' && (
            <div className="panel">
              <div className="panel-head">
                <div>
                  <div className="eyebrow">UPLOAD</div>
                  <h3>Upload attendance file</h3>
                </div>
              </div>
              <div className="panel-body">
                <div
                  className="border-2 border-dashed border-[var(--color-border)] rounded-xl p-12 text-center cursor-pointer hover:border-[var(--color-accent)] transition-all"
                  onClick={() => fileInputRef.current?.click()}
                  onDragOver={e => e.preventDefault()}
                  onDrop={e => { e.preventDefault(); const file = e.dataTransfer.files[0]; if (file) handleFileSelect(file) }}
                >
                  <input
                    ref={fileInputRef}
                    type="file"
                    accept=".csv,.xlsx,.xls"
                    className="hidden"
                    onChange={e => { const file = e.target.files?.[0]; if (file) handleFileSelect(file) }}
                  />
                  <Upload size={40} className="mx-auto mb-3 text-[var(--color-muted)]" />
                  <p className="text-[14px] font-semibold mb-1">Drop file here or click to browse</p>
                  <p className="text-[12px] text-[var(--color-muted)]">Accepts .csv, .xlsx, .xls files</p>
                </div>
                {importFile && (
                  <div className="mt-4 p-4 rounded-xl border border-[var(--color-border)] bg-[var(--color-surface-2)] flex items-center gap-3">
                    <FileSpreadsheet size={20} className="text-[var(--color-accent)]" />
                    <div className="flex-1">
                      <div className="text-[13px] font-semibold">{importFile.name}</div>
                      <div className="text-[11px] text-[var(--color-muted)]">{formatBytes(importFile.size)} · {importFile.type || 'Unknown type'}</div>
                    </div>
                    <button className="btn btn-ghost text-[var(--color-red)] text-[12px]" onClick={() => setImportFile(null)}>
                      <X size={14} /> Remove
                    </button>
                  </div>
                )}
              </div>
            </div>
          )}

          {/* Step 2: Column mapping */}
          {importStep === 'mapping' && (
            <div className="panel">
              <div className="panel-head">
                <div>
                  <div className="eyebrow">COLUMN MAPPING</div>
                  <h3>Map file columns to fields</h3>
                </div>
                <button className="btn btn-secondary text-[12px]" onClick={() => setImportStep('upload')}>
                  <ChevronLeft size={14} /> Back
                </button>
              </div>
              <div className="panel-body">
                <p className="text-[13px] text-[var(--color-muted)] mb-4">
                  Detected {detectedColumns.length} columns. Map each to the required field.
                </p>
                <div className="flex flex-col gap-4 max-w-lg">
                  {([
                    { key: 'enrollmentNoColumn', label: 'Student ID (Enrollment No)', required: true },
                    { key: 'studentNameColumn', label: 'Student Name', required: true },
                    { key: 'courseCodeColumn', label: 'Course Code', required: false },
                    { key: 'sectionNameColumn', label: 'Section Name', required: false },
                    { key: 'dateColumn', label: 'Date', required: false },
                    { key: 'statusColumn', label: 'Status', required: false },
                  ] as const).map(field => (
                    <div key={field.key} className="flex items-center gap-3">
                      <label className="w-48 text-[13px] font-semibold">
                        {field.label}
                        {field.required && <span className="text-[var(--color-red)] ml-1">*</span>}
                      </label>
                      <select
                        className="select-styled h-9 text-[12px] flex-1"
                        value={columnMapping[field.key]}
                        onChange={e => setColumnMapping(m => ({ ...m, [field.key]: Number(e.target.value) }))}
                      >
                        <option value={-1}>— Skip —</option>
                        {detectedColumns.map((col, i) => (
                          <option key={i} value={i}>Col {i + 1}: {col}</option>
                        ))}
                      </select>
                    </div>
                  ))}
                </div>
                <div className="flex gap-2 mt-6">
                  <button className="btn btn-primary" onClick={handleUploadImport} disabled={uploading || columnMapping.enrollmentNoColumn < 0}>
                    {uploading ? <Loader2 size={14} className="animate-spin" /> : <Upload size={14} />}
                    Process File
                  </button>
                  <button className="btn btn-secondary" onClick={() => setImportStep('upload')}>Cancel</button>
                </div>
              </div>
            </div>
          )}

          {/* Step 3: Preview */}
          {importStep === 'preview' && currentImport && (
            <div>
              <div className="stat-grid">
                <div className="stat-card">
                  <div className="label">Total Rows</div>
                  <div className="value">{currentImport.totalRows}</div>
                </div>
                <div className="stat-card">
                  <div className="label">Valid</div>
                  <div className="value text-emerald-500">{currentImport.validRows}</div>
                </div>
                <div className="stat-card">
                  <div className="label">Invalid</div>
                  <div className="value text-red-500">{currentImport.invalidRows}</div>
                </div>
                <div className="stat-card">
                  <div className="label">Duplicates</div>
                  <div className="value text-amber-500">{currentImport.duplicateRows}</div>
                </div>
                <div className="stat-card">
                  <div className="label">Conflicts</div>
                  <div className="value text-purple-500">{currentImport.conflictRows}</div>
                </div>
                <div className="stat-card">
                  <div className="label">Unknown Students</div>
                  <div className="value text-red-500">{currentImport.unknownStudents}</div>
                </div>
              </div>

              <div className="panel">
                <div className="panel-head">
                  <div>
                    <div className="eyebrow">RECORDS</div>
                    <h3>Import Preview ({importRecords.length} rows)</h3>
                  </div>
                  <div className="flex gap-2">
                    <button className="btn btn-secondary text-[12px]" onClick={() => setImportStep('mapping')}>
                      <ChevronLeft size={14} /> Remap
                    </button>
                    <button
                      className="btn btn-primary text-[12px]"
                      onClick={handleConfirmImport}
                      disabled={confirmingImport || currentImport.validRows === 0}
                    >
                      {confirmingImport ? <Loader2 size={14} className="animate-spin" /> : <CheckCircle2 size={14} />}
                      Confirm Import ({currentImport.validRows} valid)
                    </button>
                  </div>
                </div>
                <div style={{ overflowX: 'auto', maxHeight: '50vh' }}>
                  <table className="data-table">
                    <thead className="sticky top-0 bg-[var(--color-surface)] z-10">
                      <tr>
                        <th>Row</th>
                        <th>Enrollment No</th>
                        <th>Student Name</th>
                        <th>Course</th>
                        <th>Section</th>
                        <th>Date</th>
                        <th>Status</th>
                        <th>Validation</th>
                      </tr>
                    </thead>
                    <tbody>
                      {importRecords.map(rec => (
                        <tr key={rec.id}>
                          <td className="text-[12px] text-[var(--color-muted)]">{rec.rowNumber}</td>
                          <td className="text-[13px]">{rec.enrollmentNo ?? '—'}</td>
                          <td className="text-[13px]">{rec.studentName ?? '—'}</td>
                          <td className="text-[13px]">{rec.courseCode ?? '—'}</td>
                          <td className="text-[13px]">{rec.sectionName ?? '—'}</td>
                          <td className="text-[12px]">{rec.sessionDate ?? '—'}</td>
                          <td className="text-[12px]">{rec.normalizedStatus ?? rec.status ?? '—'}</td>
                          <td>
                            <span className={clsx('text-[10px] font-bold px-2 py-0.5 rounded-full', importRecordColor(rec.validationStatus))}>
                              {rec.validationStatus}
                            </span>
                            {rec.validationErrors && (
                              <div className="text-[10px] text-[var(--color-red)] mt-0.5">{rec.validationErrors}</div>
                            )}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          )}

          {/* Step 4: Result */}
          {importStep === 'result' && currentImport && (
            <div className="panel">
              <div className="panel-head">
                <div>
                  <div className="eyebrow">IMPORT COMPLETE</div>
                  <h3>Import Result</h3>
                </div>
              </div>
              <div className="panel-body text-center py-8">
                <CheckCircle2 size={48} className="mx-auto mb-4 text-emerald-500" />
                <h3 className="text-[18px] font-bold mb-2" style={{ fontFamily: 'Manrope, system-ui, sans-serif' }}>
                  Import Successful
                </h3>
                <div className="flex items-center justify-center gap-6 mt-4 text-[13px]">
                  <div className="text-center">
                    <div className="font-bold text-emerald-500 text-[20px]">{currentImport.validRows}</div>
                    <div className="text-[var(--color-muted)]">Imported</div>
                  </div>
                  <div className="text-center">
                    <div className="font-bold text-red-500 text-[20px]">{currentImport.invalidRows}</div>
                    <div className="text-[var(--color-muted)]">Rejected</div>
                  </div>
                  <div className="text-center">
                    <div className="font-bold text-amber-500 text-[20px]">{currentImport.duplicateRows}</div>
                    <div className="text-[var(--color-muted)]">Duplicates</div>
                  </div>
                  <div className="text-center">
                    <div className="font-bold text-purple-500 text-[20px]">{currentImport.conflictRows}</div>
                    <div className="text-[var(--color-muted)]">Conflicts</div>
                  </div>
                </div>
                <div className="flex items-center justify-center gap-3 mt-6">
                  {currentImport.conflictRows > 0 && (
                    <button className="btn btn-secondary" onClick={() => { setActiveTab('conflicts'); handleLoadConflicts() }}>
                      <AlertTriangle size={14} /> View Conflicts
                    </button>
                  )}
                  <button className="btn btn-primary" onClick={handleResetImport}>
                    <Upload size={14} /> Import Another
                  </button>
                </div>
              </div>
            </div>
          )}
        </div>
      )}

      {/* ═════════════════════════════════════════════════════════════════════ */}
      {/* TAB 4: CONFLICTS                                                     */}
      {/* ═════════════════════════════════════════════════════════════════════ */}
      {activeTab === 'conflicts' && (
        <div>
          <div className="panel">
            <div className="panel-head">
              <div>
                <div className="eyebrow">CONFLICTS</div>
                <h3>Attendance Conflicts ({conflicts.length})</h3>
              </div>
              <button className="btn btn-secondary text-[12px]" onClick={handleLoadConflicts} disabled={loadingConflicts}>
                {loadingConflicts ? <Loader2 size={14} className="animate-spin" /> : <RefreshCw size={14} />}
                Refresh
              </button>
            </div>

            {loadingConflicts && (
              <div className="flex items-center justify-center py-12">
                <Loader2 size={24} className="animate-spin text-[var(--color-accent)]" />
                <span className="ml-3 text-[13px] text-[var(--color-muted)]">Loading conflicts...</span>
              </div>
            )}

            {!loadingConflicts && conflicts.length === 0 && (
              <div className="flex flex-col items-center justify-center py-12 text-[13px] text-[var(--color-muted)]">
                <CheckCircle2 size={32} className="mb-2 text-emerald-500 opacity-50" />
                No unresolved conflicts. All clear!
              </div>
            )}

            {!loadingConflicts && conflicts.length > 0 && (
              <div className="flex flex-col gap-3 p-4">
                {conflicts.map(c => (
                  <div key={c.id} className="p-4 rounded-xl border border-[var(--color-border)] bg-[var(--color-surface-2)]">
                    <div className="flex items-start justify-between gap-3 mb-3">
                      <div className="flex items-center gap-3">
                        <div className="avatar sm">{getInitials(c.studentName)}</div>
                        <div>
                          <div className="font-semibold text-[13px]">{c.studentName}</div>
                          <div className="text-[11px] text-[var(--color-muted)]">{c.enrollmentNo}</div>
                        </div>
                      </div>
                      <AlertTriangle size={16} className="text-amber-500 flex-shrink-0" />
                    </div>
                    <div className="flex items-center gap-4 mb-3">
                      <div className="flex-1">
                        <div className="text-[11px] font-semibold text-[var(--color-muted)] mb-1">EXISTING</div>
                        <span className={clsx('text-[11px] font-bold px-2 py-0.5 rounded-full', statusColor(c.existingStatus))}>
                          {c.existingStatus}
                        </span>
                      </div>
                      <div className="text-[var(--color-muted)]">→</div>
                      <div className="flex-1">
                        <div className="text-[11px] font-semibold text-[var(--color-muted)] mb-1">IMPORTED</div>
                        <span className={clsx('text-[11px] font-bold px-2 py-0.5 rounded-full', statusColor(c.importedStatus))}>
                          {c.importedStatus}
                        </span>
                      </div>
                    </div>
                    <input
                      className="h-8 px-3 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface)] text-[12px] text-[var(--color-text)] outline-none focus:border-[var(--color-accent)] w-full mb-3"
                      placeholder="Optional reason..."
                      value={conflictReason[c.id] ?? ''}
                      onChange={e => setConflictReason(r => ({ ...r, [c.id]: e.target.value }))}
                    />
                    <div className="flex gap-2">
                      <button
                        className="btn btn-secondary text-[11px]"
                        disabled={resolvingId === c.id}
                        onClick={() => handleResolveConflict(c.id, 'USE_EXISTING')}
                      >
                        {resolvingId === c.id ? <Loader2 size={12} className="animate-spin" /> : null}
                        Keep Existing
                      </button>
                      <button
                        className="btn btn-primary text-[11px]"
                        disabled={resolvingId === c.id}
                        onClick={() => handleResolveConflict(c.id, 'USE_IMPORTED')}
                      >
                        {resolvingId === c.id ? <Loader2 size={12} className="animate-spin" /> : null}
                        Use Imported
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* ═════════════════════════════════════════════════════════════════════ */}
      {/* TAB 5: IMPORT HISTORY                                                */}
      {/* ═════════════════════════════════════════════════════════════════════ */}
      {activeTab === 'history' && (
        <div className="panel">
          <div className="panel-head">
            <div>
              <div className="eyebrow">IMPORT HISTORY</div>
              <h3>Recent Imports ({importHistory.length})</h3>
            </div>
            <button className="btn btn-secondary text-[12px]" onClick={handleLoadHistory} disabled={loadingHistory}>
              {loadingHistory ? <Loader2 size={14} className="animate-spin" /> : <RefreshCw size={14} />}
              Refresh
            </button>
          </div>

          {loadingHistory && (
            <div className="flex items-center justify-center py-12">
              <Loader2 size={24} className="animate-spin text-[var(--color-accent)]" />
            </div>
          )}

          {!loadingHistory && importHistory.length === 0 && (
            <div className="flex flex-col items-center justify-center py-12 text-[13px] text-[var(--color-muted)]">
              <FileSpreadsheet size={32} className="mb-2 opacity-50" />
              No import history yet.
            </div>
          )}

          {!loadingHistory && importHistory.length > 0 && (
            <div style={{ overflowX: 'auto' }}>
              <table className="data-table">
                <thead>
                  <tr>
                    <th>File</th>
                    <th>Status</th>
                    <th>Total</th>
                    <th>Valid</th>
                    <th>Invalid</th>
                    <th>Duplicates</th>
                    <th>Conflicts</th>
                    <th>Date</th>
                  </tr>
                </thead>
                <tbody>
                  {importHistory.map(imp => (
                    <tr key={imp.id}>
                      <td className="font-semibold text-[13px]">{imp.filename}</td>
                      <td>
                        <span className={clsx('text-[10px] font-bold px-2 py-0.5 rounded-full', importStatusColor(imp.status))}>
                          {imp.status}
                        </span>
                      </td>
                      <td className="text-[13px]">{imp.totalRows}</td>
                      <td className="text-[13px] text-emerald-500">{imp.validRows}</td>
                      <td className="text-[13px] text-red-500">{imp.invalidRows}</td>
                      <td className="text-[13px] text-amber-500">{imp.duplicateRows}</td>
                      <td className="text-[13px] text-purple-500">{imp.conflictRows}</td>
                      <td className="text-[12px] text-[var(--color-muted)]">{formatDate(imp.createdAt)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* ═════════════════════════════════════════════════════════════════════ */}
      {/* MODALS                                                               */}
      {/* ═════════════════════════════════════════════════════════════════════ */}

      {/* Create session modal */}
      {showCreateForm && (
        <div className="cmd-overlay" onClick={() => setShowCreateForm(false)}>
          <div className="cmd-panel" style={{ maxWidth: 520 }} onClick={e => e.stopPropagation()}>
            <div className="cmd-input-wrap">
              <CalendarDays size={18} className="text-[var(--color-accent)]" />
              <span className="font-semibold text-[15px]" style={{ fontFamily: 'Manrope, system-ui, sans-serif' }}>New Attendance Session</span>
              <button className="ml-auto btn btn-ghost p-1" onClick={() => setShowCreateForm(false)}><X size={16} /></button>
            </div>
            <div className="p-5 flex flex-col gap-4">
              <div className="flex flex-col gap-1.5">
                <label className="text-[12px] font-semibold">Course <span className="text-[var(--color-red)]">*</span></label>
                <select
                  className="select-styled h-9 text-[12px]"
                  value={formCourseId}
                  onChange={e => { setFormCourseId(e.target.value); setFormSectionId('') }}
                >
                  <option value="">Select course</option>
                  {courses.map(c => <option key={c.id} value={c.id}>{c.code} — {c.name}</option>)}
                </select>
              </div>
              <div className="flex flex-col gap-1.5">
                <label className="text-[12px] font-semibold">Section <span className="text-[var(--color-red)]">*</span></label>
                <select
                  className="select-styled h-9 text-[12px]"
                  value={formSectionId}
                  onChange={e => {
                    setFormSectionId(e.target.value)
                    const sec = sections.find(s => s.id === e.target.value)
                    setFormFacultyId(sec?.facultyId ?? '')
                  }}
                  disabled={!formCourseId}
                >
                  <option value="">Select section</option>
                  {sections.map(s => <option key={s.id} value={s.id}>{s.sectionName} — {s.facultyName ?? 'No faculty'}</option>)}
                </select>
              </div>
              {formSectionId && (() => {
                const sec = sections.find(s => s.id === formSectionId)
                if (!sec) return null
                return (
                  <div className="flex flex-col gap-1.5">
                    <label className="text-[12px] font-semibold">Faculty (auto-populated)</label>
                    <input
                      className="h-9 px-3 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface-2)] text-[13px] text-[var(--color-muted)]"
                      value={sec.facultyName ?? '—'}
                      readOnly
                    />
                  </div>
                )
              })()}
              <div className="flex flex-col gap-1.5">
                <label className="text-[12px] font-semibold">Term <span className="text-[var(--color-red)]">*</span></label>
                <select
                  className="select-styled h-9 text-[12px]"
                  value={formTermId}
                  onChange={e => setFormTermId(e.target.value)}
                >
                  <option value="">Select term</option>
                  {terms.map(t => <option key={t.id} value={t.id}>{t.termName}</option>)}
                </select>
              </div>
              <div className="flex flex-col gap-1.5">
                <label className="text-[12px] font-semibold">Date <span className="text-[var(--color-red)]">*</span></label>
                <input
                  type="date"
                  className="h-9 px-3 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface)] text-[13px] text-[var(--color-text)] outline-none focus:border-[var(--color-accent)]"
                  value={formDate}
                  onChange={e => setFormDate(e.target.value)}
                />
              </div>
              <div className="flex gap-3">
                <div className="flex-1 flex flex-col gap-1.5">
                  <label className="text-[12px] font-semibold">Start Time</label>
                  <input
                    type="time"
                    className="h-9 px-3 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface)] text-[13px] text-[var(--color-text)] outline-none focus:border-[var(--color-accent)]"
                    value={formStartTime}
                    onChange={e => setFormStartTime(e.target.value)}
                  />
                </div>
                <div className="flex-1 flex flex-col gap-1.5">
                  <label className="text-[12px] font-semibold">End Time</label>
                  <input
                    type="time"
                    className="h-9 px-3 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface)] text-[13px] text-[var(--color-text)] outline-none focus:border-[var(--color-accent)]"
                    value={formEndTime}
                    onChange={e => setFormEndTime(e.target.value)}
                  />
                </div>
              </div>
              <div className="flex flex-col gap-1.5">
                <label className="text-[12px] font-semibold">Topic</label>
                <input
                  className="h-9 px-3 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface)] text-[13px] text-[var(--color-text)] outline-none focus:border-[var(--color-accent)]"
                  placeholder="Optional topic..."
                  value={formTopic}
                  onChange={e => setFormTopic(e.target.value)}
                />
              </div>
            </div>
            <div className="flex items-center justify-end gap-2 p-4 border-t border-[var(--color-border)]">
              <button className="btn btn-secondary text-[12px]" onClick={() => setShowCreateForm(false)}>Cancel</button>
              <button
                className="btn btn-primary text-[12px]"
                disabled={!isFormValid || creatingSession}
                onClick={handleCreateSession}
              >
                {creatingSession ? <Loader2 size={14} className="animate-spin" /> : <CheckCircle2 size={14} />}
                Create Session
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Delete confirmation modal */}
      {deleteConfirmId && (
        <div className="cmd-overlay" onClick={() => setDeleteConfirmId(null)}>
          <div className="cmd-panel" style={{ maxWidth: 400 }} onClick={e => e.stopPropagation()}>
            <div className="p-6 text-center">
              <AlertTriangle size={36} className="mx-auto mb-3 text-amber-500" />
              <h3 className="text-[16px] font-bold mb-2" style={{ fontFamily: 'Manrope, system-ui, sans-serif' }}>Delete Session?</h3>
              <p className="text-[13px] text-[var(--color-muted)] mb-6">This action cannot be undone. All attendance records for this session will be removed.</p>
              <div className="flex items-center justify-center gap-3">
                <button className="btn btn-secondary text-[12px]" onClick={() => setDeleteConfirmId(null)}>Cancel</button>
                <button className="btn text-[12px] bg-[var(--color-red)] text-white hover:opacity-90" onClick={() => handleDeleteSession(deleteConfirmId)}>
                  <Trash2 size={14} /> Delete
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  )
})

// ─── Session Detail sub-component ────────────────────────────────────────────
const SessionDetail = memo(function SessionDetail({
  session,
  onMarkAttendance,
  onDelete,
}: {
  session: AttendanceSession
  onMarkAttendance: (id: string) => void
  onDelete: () => void
}) {
  const [records, setRecords] = useState<AttendanceRecord[]>([])
  const [loadingRecords, setLoadingRecords] = useState(false)

  useEffect(() => {
    setLoadingRecords(true)
    attendanceApi.getSessionRecords(session.id, 0, 500)
      .then(r => setRecords(r.content))
      .catch(() => setRecords([]))
      .finally(() => setLoadingRecords(false))
  }, [session.id])

  const presentCount = records.filter(r => r.status === 'PRESENT').length
  const absentCount = records.filter(r => r.status === 'ABSENT').length
  const excusedCount = records.filter(r => r.status === 'EXCUSED').length

  return (
    <div className="panel">
      <div className="panel-head">
        <div>
          <div className="eyebrow">SESSION DETAILS</div>
          <h3>{session.courseCode} — {session.sectionName}</h3>
        </div>
      </div>
      <div className="panel-body">
        <div className="flex flex-col gap-3 mb-4">
          <div className="flex items-center gap-2 text-[13px]">
            <CalendarDays size={14} className="text-[var(--color-muted)]" />
            <span>{formatDate(session.sessionDate)}</span>
          </div>
          <div className="flex items-center gap-2 text-[13px]">
            <Clock size={14} className="text-[var(--color-muted)]" />
            <span>{formatTime(session.startTime)} – {formatTime(session.endTime)}</span>
          </div>
          <div className="flex items-center gap-2 text-[13px]">
            <BookOpen size={14} className="text-[var(--color-muted)]" />
            <span>{session.facultyName}</span>
          </div>
          <div className="flex items-center gap-2 text-[13px]">
            <Users size={14} className="text-[var(--color-muted)]" />
            <span>{session.totalStudents} enrolled</span>
          </div>
          {session.topic && (
            <div className="flex items-center gap-2 text-[13px]">
              <Edit3 size={14} className="text-[var(--color-muted)]" />
              <span className="italic">{session.topic}</span>
            </div>
          )}
        </div>

        <div className="flex items-center gap-2 mb-4">
          <span className={clsx('text-[10px] font-bold px-2 py-0.5 rounded-full', sessionStatusColor(session.status))}>
            {session.status.replace('_', ' ')}
          </span>
        </div>

        {/* Record counts */}
        <div className="flex gap-4 mb-4 p-3 rounded-lg bg-[var(--color-surface-2)]">
          <div className="flex-1 text-center">
            <div className="font-bold text-emerald-500 text-[18px]">{presentCount}</div>
            <div className="text-[11px] text-[var(--color-muted)]">Present</div>
          </div>
          <div className="flex-1 text-center">
            <div className="font-bold text-red-500 text-[18px]">{absentCount}</div>
            <div className="text-[11px] text-[var(--color-muted)]">Absent</div>
          </div>
          <div className="flex-1 text-center">
            <div className="font-bold text-amber-500 text-[18px]">{excusedCount}</div>
            <div className="text-[11px] text-[var(--color-muted)]">Excused</div>
          </div>
        </div>

        {/* Records list */}
        {loadingRecords && (
          <div className="flex items-center justify-center py-4">
            <Loader2 size={16} className="animate-spin text-[var(--color-accent)]" />
          </div>
        )}

        {!loadingRecords && records.length > 0 && (
          <div className="max-h-[240px] overflow-y-auto mb-4">
            {records.map(r => (
              <div key={r.id} className="flex items-center justify-between py-2 border-b border-[var(--color-border)] last:border-0">
                <div className="flex items-center gap-2">
                  <div className="avatar sm" style={{ width: 22, height: 22, fontSize: 9 }}>{getInitials(r.studentName)}</div>
                  <span className="text-[12px]">{r.studentName}</span>
                </div>
                <span className={clsx('text-[10px] font-bold px-2 py-0.5 rounded-full', statusColor(r.status))}>
                  {r.status}
                </span>
              </div>
            ))}
          </div>
        )}

        {!loadingRecords && records.length === 0 && session.status !== 'SCHEDULED' && (
          <div className="text-center py-4 text-[12px] text-[var(--color-muted)]">No attendance records yet.</div>
        )}

        {/* Actions */}
        <div className="flex gap-2">
          <button className="btn btn-primary text-[12px] flex-1" onClick={() => onMarkAttendance(session.id)}>
            <CheckCircle2 size={14} /> Mark Attendance
          </button>
          <button className="btn btn-ghost text-[var(--color-red)] text-[12px]" onClick={onDelete}>
            <Trash2 size={14} />
          </button>
        </div>
      </div>
    </div>
  )
})
