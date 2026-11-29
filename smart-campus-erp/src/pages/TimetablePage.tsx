import { memo, useState, useEffect } from 'react'
import {
  Calendar,
  Sparkles,
  AlertTriangle,
  Plus,
  RefreshCw,
  Clock,
  MapPin,
  User as UserIcon,
  CheckCircle,
  ArrowRight,
  X,
  ShieldCheck,
  RotateCcw,
  Sliders,
  Check,
  UserX,
  Building2,
  BookOpen
} from 'lucide-react'
import { useAuth } from '@/context/authContext'
import { useTimetableGrid, useClassrooms, useTimeSlots, useTimetableConflicts } from '@/hooks/useTimetable'
import { timetableApi } from '@/api/timetable'
import { attendanceApi } from '@/api/attendance'
import { api, type FacultyDTO } from '@/api/client'
import type {
  TimetableConflict,
  ResolutionOption,
  CreateTimetableEntryPayload,
  TimetableEntry,
  TimetableAiAuditResult,
  TimetableAiConfig,
  CandidateFaculty,
  TimetableAiSuggestion
} from '@/types/timetable'
import type { Section, Course, AcademicTerm } from '@/types/attendance'

export const TimetablePage = memo(function TimetablePage() {
  const { user } = useAuth()
  const isAdmin = user?.role === 'ADMIN'
  const isFaculty = user?.role === 'FACULTY'

  // View state
  const [viewMode, setViewMode] = useState<'SECTION' | 'FACULTY' | 'CLASSROOM' | 'CONFLICTS'>('SECTION')
  const [selectedSectionId, setSelectedSectionId] = useState<string>('')
  const [selectedFacultyId, setSelectedFacultyId] = useState<string>('')
  const [selectedRoomId, setSelectedRoomId] = useState<string>('')
  const [selectedTermId, setSelectedTermId] = useState<string>('')

  // Reference data
  const [sections, setSections] = useState<Section[]>([])
  const [courses, setCourses] = useState<Course[]>([])
  const [faculties, setFaculties] = useState<FacultyDTO[]>([])
  const [terms, setTerms] = useState<AcademicTerm[]>([])
  const { classrooms } = useClassrooms()
  const { timeSlots } = useTimeSlots()

  // Conflicts hook
  const {
    conflicts,
    refetch: refetchConflicts,
    resolveConflict,
  } = useTimetableConflicts(selectedTermId || undefined)

  // Target ID for grid hook
  const targetId =
    viewMode === 'FACULTY'
      ? selectedFacultyId
      : viewMode === 'CLASSROOM'
      ? selectedRoomId
      : selectedSectionId

  const { grid, loading: gridLoading, refetch: refetchGrid } = useTimetableGrid({
    viewMode: viewMode === 'CONFLICTS' ? 'SECTION' : viewMode,
    targetId: viewMode === 'CONFLICTS' ? '' : targetId,
    termId: selectedTermId || undefined,
  })

  // Modals & Drawers
  const [showAddModal, setShowAddModal] = useState(false)
  const [activeConflict, setActiveConflict] = useState<TimetableConflict | null>(null)
  const [resolutionOptions, setResolutionOptions] = useState<ResolutionOption[]>([])
  const [loadingSuggestions, setLoadingSuggestions] = useState(false)
  const [actionSuccess, setActionSuccess] = useState<string | null>(null)
  const [actionError, setActionError] = useState<string | null>(null)

  // Phase 10.2 AI Timetable Intelligence State
  const [showAiAuditModal, setShowAiAuditModal] = useState(false)
  const [aiAuditing, setAiAuditing] = useState(false)
  const [aiAuditResult, setAiAuditResult] = useState<TimetableAiAuditResult | null>(null)

  const [showAiConfigModal, setShowAiConfigModal] = useState(false)
  const [aiConfig, setAiConfig] = useState<TimetableAiConfig | null>(null)
  const [savingConfig, setSavingConfig] = useState(false)

  const [selectedEntryForDrawer, setSelectedEntryForDrawer] = useState<TimetableEntry | null>(null)
  const [drawerCandidates, setDrawerCandidates] = useState<CandidateFaculty[]>([])
  const [loadingDrawerCandidates, setLoadingDrawerCandidates] = useState(false)
  const [applyingSubstituteId, setApplyingSubstituteId] = useState<string | null>(null)

  const [absenceFacultyId, setAbsenceFacultyId] = useState<string>('')
  const [absenceReason, setAbsenceReason] = useState<string>('Medical leave')
  const [triggeringAbsence, setTriggeringAbsence] = useState(false)

  // New Entry Form State
  const [formTermId, setFormTermId] = useState('')
  const [formSectionId, setFormSectionId] = useState('')
  const [formCourseId, setFormCourseId] = useState('')
  const [formFacultyId, setFormFacultyId] = useState('')
  const [formRoomId, setFormRoomId] = useState('')
  const [formSlotId, setFormSlotId] = useState('')
  const [formNotes, setFormNotes] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [formError, setFormError] = useState<string | null>(null)

  // Load baseline reference data
  useEffect(() => {
    async function loadRefs() {
      try {
        const [termList, coursePage, facultyPage] = await Promise.all([
          attendanceApi.listTerms(),
          attendanceApi.listCourses(),
          api.getFaculty({ size: 100 }),
        ])
        setTerms(termList)
        setCourses(coursePage.content || [])
        setFaculties(facultyPage.content || [])

        if (facultyPage.content && facultyPage.content.length > 0) {
          setSelectedFacultyId(facultyPage.content[0].id)
          setFormFacultyId(facultyPage.content[0].id)
          setAbsenceFacultyId(facultyPage.content[0].id)
        }

        if (termList.length > 0) {
          const activeTerm = termList.find(t => t.active) || termList[0]
          setSelectedTermId(activeTerm.id)
          setFormTermId(activeTerm.id)

          const secPage = await attendanceApi.listSections(undefined, activeTerm.id)
          const secList = secPage.content || []
          setSections(secList)
          if (secList.length > 0) {
            setSelectedSectionId(secList[0].id)
            setFormSectionId(secList[0].id)
          }
        }
      } catch (err) {
        console.error('Failed to load initial metadata', err)
      }
    }
    loadRefs()
  }, [])

  // Auto-set defaults when classrooms load
  useEffect(() => {
    if (classrooms.length > 0 && !selectedRoomId) {
      setSelectedRoomId(classrooms[0].id)
      setFormRoomId(classrooms[0].id)
    }
  }, [classrooms, selectedRoomId])

  // Load AI Configuration
  const loadAiConfig = async () => {
    try {
      const cfg = await timetableApi.getAiConfig()
      setAiConfig(cfg)
    } catch (err) {
      console.error('Failed to load Timetable AI Config', err)
    }
  }

  // Handle opening AI resolution options for legacy conflicts
  const handleOpenAiResolver = async (conflict: TimetableConflict) => {
    setActiveConflict(conflict)
    setLoadingSuggestions(true)
    setResolutionOptions([])
    try {
      const res = await timetableApi.getResolutionSuggestions(conflict.id)
      setResolutionOptions(res.suggestions || [])
    } catch (err) {
      console.error('Failed to fetch suggestions', err)
    } finally {
      setLoadingSuggestions(false)
    }
  }

  // Apply resolution
  const handleApplyResolution = async (opt: ResolutionOption) => {
    if (!activeConflict) return
    try {
      await resolveConflict(activeConflict.id, {
        action: opt.action,
        targetEntryId: opt.targetEntryId,
        targetClassroomId: opt.targetClassroomId,
        targetTimeSlotId: opt.targetTimeSlotId,
        targetFacultyId: opt.targetFacultyId,
        resolutionNotes: `Applied AI recommendation: ${opt.title}`,
      })
      setActiveConflict(null)
      setActionSuccess(`Successfully resolved: ${opt.title}`)
      refetchGrid()
      refetchConflicts()
      setTimeout(() => setActionSuccess(null), 4000)
    } catch (err) {
      console.error('Resolution failed', err)
    }
  }

  // Handle Full AI Timetable Audit
  const handleRunAiAudit = async () => {
    setAiAuditing(true)
    setShowAiAuditModal(true)
    setActionError(null)
    try {
      const result = await timetableApi.runAiAudit(selectedTermId || undefined)
      setAiAuditResult(result)
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'AI Timetable Audit encountered an error.'
      setActionError(msg)
    } finally {
      setAiAuditing(false)
    }
  }

  // Apply Substitute from AI Audit or Drawer
  const handleApplySubstitute = async (entryId: string, substituteFacultyId: string, notes?: string) => {
    setApplyingSubstituteId(substituteFacultyId)
    setActionError(null)
    try {
      const res = await timetableApi.applySubstitution(entryId, substituteFacultyId, notes)
      setActionSuccess(res.message || 'Faculty substitute assigned successfully!')
      refetchGrid()
      refetchConflicts()
      if (selectedTermId) {
        const auditRes = await timetableApi.runAiAudit(selectedTermId)
        setAiAuditResult(auditRes)
      }
      setTimeout(() => setActionSuccess(null), 4000)
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Failed to apply substitute.'
      setActionError(msg)
    } finally {
      setApplyingSubstituteId(null)
    }
  }

  // Trigger Faculty Absence (Simulate Scenario)
  const handleTriggerAbsence = async () => {
    if (!absenceFacultyId) return
    setTriggeringAbsence(true)
    setActionError(null)
    try {
      const res = await timetableApi.triggerFacultyAbsence(absenceFacultyId, absenceReason)
      setActionSuccess(`Faculty unavailability registered (Event: ${res.id.substring(0, 8)}). Autonomous orchestrator executed.`)
      refetchGrid()
      refetchConflicts()
      const auditRes = await timetableApi.runAiAudit(selectedTermId || undefined)
      setAiAuditResult(auditRes)
      setTimeout(() => setActionSuccess(null), 4000)
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Failed to trigger faculty absence.'
      setActionError(msg)
    } finally {
      setTriggeringAbsence(false)
    }
  }

  // Safe Rollback
  const handleRevertAction = async (actionId: string) => {
    setActionError(null)
    try {
      await timetableApi.revertSubstitution(actionId, 'Reverted via Timetable Management UI')
      setActionSuccess('Autonomous substitution reverted to previous faculty successfully.')
      refetchGrid()
      refetchConflicts()
      if (selectedTermId) {
        const auditRes = await timetableApi.runAiAudit(selectedTermId)
        setAiAuditResult(auditRes)
      }
      setTimeout(() => setActionSuccess(null), 4000)
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Failed to revert action.'
      setActionError(msg)
    }
  }

  // Handle cell click -> Open Inspector Drawer
  const handleCellClick = async (entry: TimetableEntry) => {
    setSelectedEntryForDrawer(entry)
    setDrawerCandidates([])
    setLoadingDrawerCandidates(true)
    try {
      const audit = await timetableApi.runAiAudit(selectedTermId || undefined)
      const match = audit.aiResolutions.find(r => r.targetEntryId === entry.id)
      if (match && match.allCandidates) {
        setDrawerCandidates(match.allCandidates)
      }
    } catch (err) {
      console.error('Failed to load candidate faculty for drawer', err)
    } finally {
      setLoadingDrawerCandidates(false)
    }
  }

  // Save AI Config
  const handleSaveConfig = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!aiConfig) return
    setSavingConfig(true)
    try {
      const updated = await timetableApi.updateAiConfig(aiConfig)
      setAiConfig(updated)
      setShowAiConfigModal(false)
      setActionSuccess('AI Automation & Autonomy settings updated successfully!')
      setTimeout(() => setActionSuccess(null), 4000)
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Failed to update AI settings.'
      setActionError(msg)
    } finally {
      setSavingConfig(false)
    }
  }

  // Handle create new entry
  const handleCreateEntry = async (e: React.FormEvent) => {
    e.preventDefault()
    setSubmitting(true)
    setFormError(null)
    try {
      const payload: CreateTimetableEntryPayload = {
        academicTermId: formTermId,
        sectionId: formSectionId,
        courseId: formCourseId,
        facultyId: formFacultyId,
        classroomId: formRoomId,
        timeSlotId: formSlotId,
        notes: formNotes,
      }
      await timetableApi.createEntry(payload)
      setShowAddModal(false)
      setActionSuccess('Timetable slot scheduled successfully!')
      refetchGrid()
      refetchConflicts()
      setTimeout(() => setActionSuccess(null), 4000)
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Failed to schedule class'
      setFormError(msg)
    } finally {
      setSubmitting(false)
    }
  }

  const days = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY']

  return (
    <div className="animate-fade-in space-y-6">
      {/* Page Header */}
      <div className="page-hero flex items-start justify-between flex-wrap gap-4">
        <div>
          <div className="eyebrow flex items-center gap-1.5 text-[var(--color-accent)] font-semibold">
            <Sparkles size={14} className="animate-pulse text-[var(--color-accent)]" />
            CAMPUSOS AUTONOMOUS TIMETABLE INTELLIGENCE
          </div>
          <h1 className="text-2xl font-bold tracking-tight">Smart Timetable & Class Automation</h1>
          <p className="text-[13px] text-[var(--color-muted)]">
            Deterministic candidate matching, AI-ranked faculty substitutions, atomic ERP validation, and clash-free scheduling.
          </p>
        </div>

        <div className="flex items-center gap-3 flex-wrap">
          <button
            onClick={handleRunAiAudit}
            disabled={aiAuditing}
            className="btn btn-secondary flex items-center gap-2 text-[12px] border-[var(--color-accent)]/30 hover:border-[var(--color-accent)] shadow-sm"
          >
            <Sparkles size={15} className={aiAuditing ? 'animate-spin text-[var(--color-accent)]' : 'text-[var(--color-accent)]'} />
            {aiAuditing ? 'AI Auditing Schedules...' : '✦ Run AI Timetable Audit'}
          </button>

          {(isAdmin || isFaculty) && (
            <button
              onClick={() => {
                loadAiConfig()
                setShowAiConfigModal(true)
              }}
              className="btn btn-ghost border border-[var(--color-border)] flex items-center gap-1.5 text-[12px]"
              title="AI Autonomy Policy & Safety Settings"
            >
              <Sliders size={14} /> AI Settings
            </button>
          )}

          {(isAdmin || isFaculty) && (
            <button
              onClick={() => setShowAddModal(true)}
              className="btn btn-primary flex items-center gap-2 text-[12px]"
            >
              <Plus size={15} /> Schedule Class
            </button>
          )}

          <button onClick={() => { refetchGrid(); refetchConflicts(); }} className="btn btn-ghost p-2" title="Refresh">
            <RefreshCw size={15} />
          </button>
        </div>
      </div>

      {/* Success notification */}
      {actionSuccess && (
        <div className="p-3.5 rounded-xl bg-emerald-500/10 border border-emerald-500/20 text-emerald-600 dark:text-emerald-400 text-[13px] flex items-center gap-2 animate-fade-in shadow-sm">
          <CheckCircle size={17} className="flex-shrink-0" />
          <span>{actionSuccess}</span>
        </div>
      )}

      {/* Error notification */}
      {actionError && (
        <div className="p-3.5 rounded-xl bg-red-500/10 border border-red-500/20 text-red-600 dark:text-red-400 text-[13px] flex items-center gap-2 animate-fade-in shadow-sm">
          <AlertTriangle size={17} className="flex-shrink-0" />
          <span>{actionError}</span>
        </div>
      )}

      {/* Conflict Ribbon Alert */}
      {conflicts.length > 0 && (
        <div className="p-4 rounded-xl bg-amber-500/10 border border-amber-500/25 flex items-center justify-between flex-wrap gap-3">
          <div className="flex items-center gap-3">
            <div className="w-9 h-9 rounded-lg bg-amber-500/20 text-amber-500 grid place-items-center flex-shrink-0">
              <AlertTriangle size={18} />
            </div>
            <div>
              <div className="text-[13px] font-bold text-amber-900 dark:text-amber-200">
                {conflicts.length} Timetable {conflicts.length === 1 ? 'Conflict' : 'Conflicts'} Detected
              </div>
              <div className="text-[12px] text-amber-800/80 dark:text-amber-300/80">
                Overlapping faculty bookings, room clashes, or section bottlenecks found in active schedules.
              </div>
            </div>
          </div>
          <div className="flex items-center gap-2">
            <button
              onClick={() => handleRunAiAudit()}
              className="btn btn-secondary text-[12px] bg-amber-500/20 hover:bg-amber-500/30 border-amber-500/30 text-amber-900 dark:text-amber-100 flex items-center gap-1.5"
            >
              <Sparkles size={14} /> Audit & Fix with AI
            </button>
            <button
              onClick={() => setViewMode('CONFLICTS')}
              className="btn btn-ghost text-[12px] text-amber-900 dark:text-amber-100"
            >
              View Clashes ({conflicts.length})
            </button>
          </div>
        </div>
      )}

      {/* View Mode Navigation & Selector Bar */}
      <div className="panel p-4 flex items-center justify-between flex-wrap gap-4">
        <div className="flex items-center gap-2 border-b border-[var(--color-border)] md:border-b-0 pb-2 md:pb-0">
          <button
            onClick={() => setViewMode('SECTION')}
            className={`px-3 py-1.5 rounded-lg text-[12px] font-semibold transition-all ${
              viewMode === 'SECTION'
                ? 'bg-[var(--color-accent)] text-white shadow-sm'
                : 'text-[var(--color-muted)] hover:text-[var(--color-text)] hover:bg-[var(--color-surface-2)]'
            }`}
          >
            By Section
          </button>
          <button
            onClick={() => setViewMode('FACULTY')}
            className={`px-3 py-1.5 rounded-lg text-[12px] font-semibold transition-all ${
              viewMode === 'FACULTY'
                ? 'bg-[var(--color-accent)] text-white shadow-sm'
                : 'text-[var(--color-muted)] hover:text-[var(--color-text)] hover:bg-[var(--color-surface-2)]'
            }`}
          >
            By Faculty
          </button>
          <button
            onClick={() => setViewMode('CLASSROOM')}
            className={`px-3 py-1.5 rounded-lg text-[12px] font-semibold transition-all ${
              viewMode === 'CLASSROOM'
                ? 'bg-[var(--color-accent)] text-white shadow-sm'
                : 'text-[var(--color-muted)] hover:text-[var(--color-text)] hover:bg-[var(--color-surface-2)]'
            }`}
          >
            By Classroom
          </button>
          <button
            onClick={() => setViewMode('CONFLICTS')}
            className={`px-3 py-1.5 rounded-lg text-[12px] font-semibold transition-all flex items-center gap-1.5 ${
              viewMode === 'CONFLICTS'
                ? 'bg-amber-600 text-white shadow-sm'
                : 'text-[var(--color-muted)] hover:text-[var(--color-text)] hover:bg-[var(--color-surface-2)]'
            }`}
          >
            Conflict Center
            {conflicts.length > 0 && (
              <span className="px-1.5 py-0.2 rounded-full text-[10px] bg-white/20 font-bold">
                {conflicts.length}
              </span>
            )}
          </button>
        </div>

        {/* Dynamic Filters */}
        <div className="flex items-center gap-3 flex-wrap">
          {viewMode === 'SECTION' && (
            <div className="flex items-center gap-2">
              <label className="text-[12px] text-[var(--color-muted)] font-medium">Section:</label>
              <select
                value={selectedSectionId}
                onChange={e => setSelectedSectionId(e.target.value)}
                className="input text-[12px] py-1 px-2.5 rounded-lg"
              >
                {sections.map(s => (
                  <option key={s.id} value={s.id}>
                    Section {s.sectionName}
                  </option>
                ))}
              </select>
            </div>
          )}

          {viewMode === 'FACULTY' && (
            <div className="flex items-center gap-2">
              <label className="text-[12px] text-[var(--color-muted)] font-medium">Faculty:</label>
              <select
                value={selectedFacultyId}
                onChange={e => setSelectedFacultyId(e.target.value)}
                className="input text-[12px] py-1 px-2.5 rounded-lg"
              >
                {faculties.map(f => (
                  <option key={f.id} value={f.id}>
                    {f.fullName} ({f.designation})
                  </option>
                ))}
              </select>
            </div>
          )}

          {viewMode === 'CLASSROOM' && (
            <div className="flex items-center gap-2">
              <label className="text-[12px] text-[var(--color-muted)] font-medium">Room:</label>
              <select
                value={selectedRoomId}
                onChange={e => setSelectedRoomId(e.target.value)}
                className="input text-[12px] py-1 px-2.5 rounded-lg"
              >
                {classrooms.map(c => (
                  <option key={c.id} value={c.id}>
                    {c.roomNumber} ({c.building} - {c.roomType})
                  </option>
                ))}
              </select>
            </div>
          )}

          {terms.length > 0 && (
            <div className="flex items-center gap-2">
              <label className="text-[12px] text-[var(--color-muted)] font-medium">Term:</label>
              <select
                value={selectedTermId}
                onChange={e => setSelectedTermId(e.target.value)}
                className="input text-[12px] py-1 px-2.5 rounded-lg"
              >
                {terms.map(t => (
                  <option key={t.id} value={t.id}>
                    {t.termName}
                  </option>
                ))}
              </select>
            </div>
          )}
        </div>
      </div>

      {/* Main Content Area */}
      {viewMode === 'CONFLICTS' ? (
        <div className="space-y-4">
          <div className="panel p-5">
            <div className="panel-head flex items-center justify-between pb-3 border-b border-[var(--color-border)]">
              <div>
                <div className="eyebrow">AI CLASH DETECTION ENGINE</div>
                <h3 className="text-base font-bold">Active Timetable Clashes & AI Resolutions</h3>
              </div>
              <button
                onClick={() => handleRunAiAudit()}
                disabled={aiAuditing}
                className="btn btn-primary text-[12px] flex items-center gap-1.5 bg-gradient-to-r from-[var(--color-accent)] to-indigo-600"
              >
                <Sparkles size={13} className={aiAuditing ? 'animate-spin' : ''} /> Run AI Timetable Audit
              </button>
            </div>

            {conflicts.length === 0 ? (
              <div className="p-8 text-center text-[var(--color-muted)]">
                <CheckCircle size={36} className="mx-auto text-emerald-500 mb-2 opacity-80" />
                <div className="text-sm font-semibold text-[var(--color-text)]">No Timetable Clashes Detected</div>
                <p className="text-[12px] mt-1">All section schedules, faculty assignments, and classrooms are conflict-free.</p>
              </div>
            ) : (
              <div className="divide-y divide-[var(--color-border)] mt-2">
                {conflicts.map(conflict => (
                  <div key={conflict.id} className="py-4 flex items-start justify-between flex-wrap gap-4">
                    <div className="space-y-1.5 flex-1 min-w-[280px]">
                      <div className="flex items-center gap-2">
                        <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-red-500/10 text-red-500 border border-red-500/20">
                          {conflict.conflictType.replace('_', ' ')}
                        </span>
                        <span className="text-[11px] text-[var(--color-muted)] flex items-center gap-1">
                          <Clock size={12} /> Detected recently
                        </span>
                      </div>
                      <p className="text-[13px] font-medium text-[var(--color-text)]">{conflict.description}</p>
                      {conflict.entry1 && (
                        <div className="text-[11px] text-[var(--color-muted)] flex items-center gap-3">
                          <span>Primary: <b>{conflict.entry1.courseCode}</b> (Room {conflict.entry1.roomNumber})</span>
                          {conflict.entry2 && (
                            <span>Overlapping: <b>{conflict.entry2.courseCode}</b> (Room {conflict.entry2.roomNumber})</span>
                          )}
                        </div>
                      )}
                    </div>

                    <div className="flex items-center gap-2">
                      <button
                        onClick={() => handleOpenAiResolver(conflict)}
                        className="btn btn-primary text-[12px] flex items-center gap-1.5 bg-gradient-to-r from-[var(--color-accent)] to-indigo-600"
                      >
                        <Sparkles size={14} /> Resolve with AI
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      ) : (
        <div className="panel overflow-hidden">
          <div className="panel-head flex items-center justify-between p-4 border-b border-[var(--color-border)]">
            <div>
              <div className="eyebrow">{grid?.gridType || viewMode} SCHEDULE MATRIX</div>
              <h3 className="text-base font-bold">{grid?.targetTitle || 'Academic Timetable'}</h3>
              {grid?.targetSubtitle && (
                <p className="text-[12px] text-[var(--color-muted)]">{grid.targetSubtitle}</p>
              )}
            </div>
            <div className="text-right">
              <span className="text-[12px] font-semibold text-[var(--color-accent)]">
                {grid?.totalWeeklyClasses || 0} classes/week
              </span>
            </div>
          </div>

          {gridLoading ? (
            <div className="p-12 text-center text-[var(--color-muted)]">
              <div className="w-6 h-6 border-2 border-[var(--color-accent)] border-t-transparent rounded-full animate-spin mx-auto mb-2" />
              <span className="text-[12px]">Loading schedule matrix...</span>
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse min-w-[850px]">
                <thead>
                  <tr className="border-b border-[var(--color-border)] bg-[var(--color-surface-2)]">
                    <th className="p-3 text-[11px] font-bold text-[var(--color-muted)] uppercase tracking-wider w-28">
                      Time Slot
                    </th>
                    {days.map(day => (
                      <th
                        key={day}
                        className="p-3 text-[11px] font-bold text-[var(--color-muted)] uppercase tracking-wider text-center"
                      >
                        {day.substring(0, 3)}
                      </th>
                    ))}
                  </tr>
                </thead>
                <tbody className="divide-y divide-[var(--color-border)]">
                  {timeSlots.map(slot => (
                    <tr key={slot.id} className="hover:bg-[var(--color-surface-2)]/40 transition-colors">
                      <td className="p-3 text-[11px] font-semibold text-[var(--color-muted)] whitespace-nowrap bg-[var(--color-surface)]">
                        <div className="font-bold text-[var(--color-text)]">{slot.slotLabel}</div>
                        <div className="text-[10px] text-[var(--color-muted)] opacity-70">
                          {slot.startTime.substring(0, 5)} - {slot.endTime.substring(0, 5)}
                        </div>
                      </td>

                      {days.map(day => {
                        const dayEntries = grid?.schedule?.[day] || []
                        const matchingEntry = dayEntries.find(
                          e =>
                            e.timeSlotId === slot.id ||
                            (e.startTime === slot.startTime && e.dayOfWeek === day)
                        )

                        return (
                          <td key={day} className="p-2 align-top h-28 min-w-[140px] border-l border-[var(--color-border)]/50">
                            {matchingEntry ? (
                              <div
                                onClick={() => handleCellClick(matchingEntry)}
                                className="h-full p-2.5 rounded-xl bg-[var(--color-accent-soft)]/50 border border-[var(--color-accent)]/25 flex flex-col justify-between hover:shadow-md hover:border-[var(--color-accent)] cursor-pointer transition-all group"
                              >
                                <div>
                                  <div className="flex items-center justify-between mb-1">
                                    <span className="text-[12px] font-bold text-[var(--color-accent)] group-hover:underline">
                                      {matchingEntry.courseCode}
                                    </span>
                                    <span className="text-[9px] px-1.5 py-0.2 rounded bg-[var(--color-surface)] font-semibold text-[var(--color-muted)]">
                                      {matchingEntry.sectionName ? `Sec ${matchingEntry.sectionName}` : ''}
                                    </span>
                                  </div>
                                  <div className="text-[11px] font-medium text-[var(--color-text)] truncate" title={matchingEntry.courseName}>
                                    {matchingEntry.courseName}
                                  </div>
                                </div>

                                <div className="mt-2 pt-1.5 border-t border-[var(--color-border)]/40 text-[10px] text-[var(--color-muted)] space-y-0.5">
                                  {viewMode !== 'CLASSROOM' && (
                                    <div className="flex items-center gap-1 truncate">
                                      <MapPin size={10} className="flex-shrink-0 text-[var(--color-accent)]" />
                                      <span>Room {matchingEntry.roomNumber || 'TBD'}</span>
                                    </div>
                                  )}
                                  {viewMode !== 'FACULTY' && (
                                    <div className="flex items-center gap-1 truncate">
                                      <UserIcon size={10} className="flex-shrink-0 text-[var(--color-accent)]" />
                                      <span>{matchingEntry.facultyName || 'TBD'}</span>
                                    </div>
                                  )}
                                </div>
                              </div>
                            ) : (
                              <div className="h-full rounded-xl border border-dashed border-[var(--color-border)]/40 grid place-items-center opacity-30 hover:opacity-100 transition-opacity">
                                <span className="text-[10px] text-[var(--color-muted)]">Free Slot</span>
                              </div>
                            )}
                          </td>
                        )
                      })}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* Slide-Out Inspector Drawer for Selected Cell */}
      {selectedEntryForDrawer && (
        <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex justify-end animate-fade-in">
          <div className="w-full max-w-md bg-[var(--color-surface)] h-full shadow-2xl p-6 overflow-y-auto space-y-6 border-l border-[var(--color-border)] flex flex-col justify-between">
            <div className="space-y-5">
              <div className="flex items-center justify-between pb-3 border-b border-[var(--color-border)]">
                <div className="flex items-center gap-2">
                  <div className="w-8 h-8 rounded-lg bg-[var(--color-accent-soft)] text-[var(--color-accent)] grid place-items-center">
                    <BookOpen size={16} />
                  </div>
                  <div>
                    <div className="eyebrow">TIMETABLE SLOT DETAILS</div>
                    <h3 className="text-base font-bold">{selectedEntryForDrawer.courseCode} — {selectedEntryForDrawer.courseName}</h3>
                  </div>
                </div>
                <button
                  onClick={() => setSelectedEntryForDrawer(null)}
                  className="p-1 rounded-lg text-[var(--color-muted)] hover:bg-[var(--color-surface-2)]"
                >
                  <X size={18} />
                </button>
              </div>

              {/* Slot Meta Cards */}
              <div className="grid grid-cols-2 gap-3">
                <div className="p-3 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] space-y-1">
                  <div className="text-[10px] text-[var(--color-muted)] uppercase font-semibold flex items-center gap-1">
                    <Clock size={11} /> Time & Day
                  </div>
                  <div className="text-[12px] font-bold text-[var(--color-text)]">
                    {selectedEntryForDrawer.dayOfWeek}
                  </div>
                  <div className="text-[11px] text-[var(--color-muted)]">
                    {selectedEntryForDrawer.slotLabel || `${selectedEntryForDrawer.startTime} - ${selectedEntryForDrawer.endTime}`}
                  </div>
                </div>

                <div className="p-3 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] space-y-1">
                  <div className="text-[10px] text-[var(--color-muted)] uppercase font-semibold flex items-center gap-1">
                    <Building2 size={11} /> Classroom
                  </div>
                  <div className="text-[12px] font-bold text-[var(--color-text)]">
                    Room {selectedEntryForDrawer.roomNumber}
                  </div>
                  <div className="text-[11px] text-[var(--color-muted)]">
                    {selectedEntryForDrawer.building} ({selectedEntryForDrawer.roomType})
                  </div>
                </div>
              </div>

              {/* Assigned Faculty Section */}
              <div className="p-4 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] space-y-2">
                <div className="text-[11px] font-bold text-[var(--color-muted)] uppercase">Assigned Instructor</div>
                <div className="flex items-center gap-3">
                  <div className="w-10 h-10 rounded-full bg-[var(--color-accent)] text-white font-bold grid place-items-center">
                    {selectedEntryForDrawer.facultyName ? selectedEntryForDrawer.facultyName.charAt(0) : 'F'}
                  </div>
                  <div>
                    <div className="text-[13px] font-bold text-[var(--color-text)]">
                      {selectedEntryForDrawer.facultyName || 'Unassigned'}
                    </div>
                    <div className="text-[11px] text-[var(--color-muted)]">
                      {selectedEntryForDrawer.facultyEmail || 'instructor@campus.edu'}
                    </div>
                  </div>
                </div>
                {selectedEntryForDrawer.notes && (
                  <div className="mt-2 text-[11px] text-[var(--color-muted)] italic bg-[var(--color-surface)] p-2 rounded-lg border border-[var(--color-border)]">
                    {selectedEntryForDrawer.notes}
                  </div>
                )}
              </div>

              {/* AI Substitute Recommendations for this Slot */}
              <div className="space-y-3 pt-2">
                <div className="flex items-center justify-between">
                  <div className="text-[12px] font-bold flex items-center gap-1.5 text-[var(--color-accent)]">
                    <Sparkles size={14} /> AI Candidate Faculty Recommendations
                  </div>
                  <span className="text-[10px] text-[var(--color-muted)]">Deterministic + AI Ranked</span>
                </div>

                {loadingDrawerCandidates ? (
                  <div className="p-6 text-center text-[var(--color-muted)]">
                    <div className="w-5 h-5 border-2 border-[var(--color-accent)] border-t-transparent rounded-full animate-spin mx-auto mb-2" />
                    <span className="text-[11px]">Evaluating department match & clash matrix...</span>
                  </div>
                ) : drawerCandidates.length === 0 ? (
                  <div className="p-4 rounded-xl border border-dashed border-[var(--color-border)] text-center text-[11px] text-[var(--color-muted)]">
                    No alternative candidates found for this subject/timeslot.
                  </div>
                ) : (
                  <div className="space-y-2.5">
                    {drawerCandidates.map(c => (
                      <div
                        key={c.facultyId}
                        className="p-3.5 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] hover:border-[var(--color-accent)]/50 transition-all space-y-2"
                      >
                        <div className="flex items-start justify-between">
                          <div>
                            <div className="text-[12px] font-bold text-[var(--color-text)] flex items-center gap-1.5">
                              {c.fullName}
                              <span className="px-1.5 py-0.2 rounded text-[9px] bg-[var(--color-accent-soft)] text-[var(--color-accent)] font-semibold">
                                {Math.round(c.compositeScore * 100)}% Match
                              </span>
                            </div>
                            <div className="text-[10px] text-[var(--color-muted)]">
                              {c.departmentName} · Workload: {c.currentWeeklySlots}/{c.maxWeeklySlots} hrs
                            </div>
                          </div>
                          <button
                            onClick={() => handleApplySubstitute(selectedEntryForDrawer.id, c.facultyId, `Manual assignment of AI Candidate: ${c.fullName}`)}
                            disabled={applyingSubstituteId === c.facultyId}
                            className="btn btn-primary text-[10px] py-1 px-2.5 flex items-center gap-1"
                          >
                            {applyingSubstituteId === c.facultyId ? 'Assigning...' : 'Assign Substitute'}
                          </button>
                        </div>
                        <div className="text-[11px] text-[var(--color-muted)] bg-[var(--color-surface)] p-2 rounded-lg border border-[var(--color-border)]/50">
                          {c.matchRationale}
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>

            <div className="pt-4 border-t border-[var(--color-border)]">
              <button
                onClick={() => setSelectedEntryForDrawer(null)}
                className="btn btn-ghost w-full text-[12px]"
              >
                Close Inspector
              </button>
            </div>
          </div>
        </div>
      )}

      {/* AI Timetable Audit & Intelligence Hub Modal */}
      {showAiAuditModal && (
        <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-[var(--color-surface)] rounded-2xl border border-[var(--color-border)] max-w-3xl w-full p-6 shadow-2xl space-y-5 animate-fade-in max-h-[90vh] overflow-y-auto">
            <div className="flex items-start justify-between pb-3 border-b border-[var(--color-border)]">
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 rounded-xl bg-[var(--color-accent-soft)] text-[var(--color-accent)] grid place-items-center flex-shrink-0">
                  <Sparkles size={20} />
                </div>
                <div>
                  <h3 className="text-base font-bold">Autonomous Timetable Intelligence Hub</h3>
                  <p className="text-[12px] text-[var(--color-muted)]">
                    Conflict scanning, vacancy mitigation, candidate evaluation, and automated class resolutions.
                  </p>
                </div>
              </div>
              <button
                onClick={() => setShowAiAuditModal(false)}
                className="p-1 rounded-lg text-[var(--color-muted)] hover:bg-[var(--color-surface-2)]"
              >
                <X size={18} />
              </button>
            </div>

            {/* Audit Status KPIs */}
            {aiAuditResult && (
              <div className="grid grid-cols-3 gap-3">
                <div className="p-3.5 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] text-center">
                  <div className="text-[10px] text-[var(--color-muted)] uppercase font-semibold">Total Audited</div>
                  <div className="text-xl font-bold text-[var(--color-text)] mt-0.5">
                    {aiAuditResult.totalEntriesChecked}
                  </div>
                  <div className="text-[10px] text-[var(--color-muted)] mt-0.5">Active Class Slots</div>
                </div>

                <div className="p-3.5 rounded-xl bg-amber-500/10 border border-amber-500/20 text-center">
                  <div className="text-[10px] text-amber-700 dark:text-amber-300 uppercase font-semibold">Clashes Found</div>
                  <div className="text-xl font-bold text-amber-600 dark:text-amber-400 mt-0.5">
                    {aiAuditResult.totalClashesDetected}
                  </div>
                  <div className="text-[10px] text-amber-700/80 dark:text-amber-300/80 mt-0.5">Hard Conflicts</div>
                </div>

                <div className="p-3.5 rounded-xl bg-emerald-500/10 border border-emerald-500/20 text-center">
                  <div className="text-[10px] text-emerald-700 dark:text-emerald-300 uppercase font-semibold">AI Proposals</div>
                  <div className="text-xl font-bold text-emerald-600 dark:text-emerald-400 mt-0.5">
                    {aiAuditResult.aiResolutions.length}
                  </div>
                  <div className="text-[10px] text-emerald-700/80 dark:text-emerald-300/80 mt-0.5">Validated Substitutions</div>
                </div>
              </div>
            )}

            {/* Simulated Absence Testing Widget (Admin) */}
            {isAdmin && (
              <div className="p-4 rounded-xl bg-[var(--color-accent-soft)]/40 border border-[var(--color-accent)]/30 space-y-3">
                <div className="flex items-center justify-between">
                  <div className="text-[12px] font-bold flex items-center gap-1.5 text-[var(--color-accent)]">
                    <UserX size={15} /> Autonomous Faculty Absence Simulation
                  </div>
                  <span className="text-[10px] px-2 py-0.5 rounded bg-[var(--color-accent)]/10 font-semibold text-[var(--color-accent)]">
                    Live Event Pipeline
                  </span>
                </div>
                <p className="text-[11px] text-[var(--color-muted)]">
                  Simulate an urgent faculty absence. CampusOS AI will detect affected classes, rank eligible substitutes, simulate ERP validation, and auto-execute if policy permits.
                </p>

                <div className="flex items-center gap-3 flex-wrap">
                  <select
                    value={absenceFacultyId}
                    onChange={e => setAbsenceFacultyId(e.target.value)}
                    className="input text-[12px] py-1.5 px-3 flex-1 min-w-[200px]"
                  >
                    {faculties.map(f => (
                      <option key={f.id} value={f.id}>
                        {f.fullName} ({f.departmentName || f.designation})
                      </option>
                    ))}
                  </select>

                  <input
                    type="text"
                    value={absenceReason}
                    onChange={e => setAbsenceReason(e.target.value)}
                    placeholder="Reason (e.g., Medical leave)"
                    className="input text-[12px] py-1.5 px-3 flex-1 min-w-[160px]"
                  />

                  <button
                    onClick={handleTriggerAbsence}
                    disabled={triggeringAbsence}
                    className="btn btn-primary text-[12px] flex items-center gap-1.5 whitespace-nowrap"
                  >
                    {triggeringAbsence ? <RefreshCw size={13} className="animate-spin" /> : <Sparkles size={13} />}
                    Simulate Absence Event
                  </button>
                </div>
              </div>
            )}

            {/* AI Resolution Proposals List */}
            <div className="space-y-3">
              <div className="text-[12px] font-bold text-[var(--color-text)] uppercase tracking-wider">
                AI Substitution & Optimization Queue
              </div>

              {aiAuditing ? (
                <div className="p-10 text-center text-[var(--color-muted)]">
                  <div className="w-8 h-8 border-2 border-[var(--color-accent)] border-t-transparent rounded-full animate-spin mx-auto mb-2" />
                  <span className="text-[12px]">Analyzing timetable slots and ranking eligible faculty substitutes...</span>
                </div>
              ) : !aiAuditResult || aiAuditResult.aiResolutions.length === 0 ? (
                <div className="p-8 text-center text-[var(--color-muted)] border border-dashed border-[var(--color-border)] rounded-xl">
                  <CheckCircle size={32} className="mx-auto text-emerald-500 mb-2 opacity-80" />
                  <div className="text-sm font-semibold text-[var(--color-text)]">All Timetable Slots Healthy</div>
                  <p className="text-[12px] mt-1">No vacancies or unassigned faculty commitments detected.</p>
                </div>
              ) : (
                <div className="space-y-3">
                  {aiAuditResult.aiResolutions.map((res: TimetableAiSuggestion, idx: number) => (
                    <div
                      key={idx}
                      className="p-4 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] space-y-3 hover:border-[var(--color-accent)]/50 transition-all"
                    >
                      <div className="flex items-start justify-between flex-wrap gap-2">
                        <div className="space-y-0.5">
                          <div className="flex items-center gap-2">
                            <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-amber-500/10 text-amber-500 border border-amber-500/20">
                              {res.issueType}
                            </span>
                            <span className="text-[12px] font-bold text-[var(--color-text)]">
                              {res.courseCode} · Sec {res.sectionName}
                            </span>
                          </div>
                          <div className="text-[11px] text-[var(--color-muted)] flex items-center gap-2">
                            <span>{res.timeSlotLabel}</span>
                            <span>•</span>
                            <span>Room {res.roomNumber}</span>
                          </div>
                        </div>

                        <div className="flex items-center gap-2">
                          {res.autoResolved ? (
                            <span className="px-2.5 py-1 rounded-full text-[10px] font-bold bg-emerald-500/15 text-emerald-500 border border-emerald-500/30 flex items-center gap-1">
                              <CheckCircle size={12} /> Auto-Resolved by CampusOS
                            </span>
                          ) : (
                            <span className="px-2.5 py-1 rounded-full text-[10px] font-bold bg-indigo-500/15 text-indigo-500 border border-indigo-500/30 flex items-center gap-1">
                              <Sparkles size={12} /> Proposal Ready
                            </span>
                          )}

                          {res.actionId && (
                            <button
                              onClick={() => handleRevertAction(res.actionId!)}
                              className="btn btn-ghost text-[11px] text-red-500 hover:bg-red-500/10 flex items-center gap-1 py-1"
                              title="Revert autonomous modification"
                            >
                              <RotateCcw size={12} /> Revert
                            </button>
                          )}
                        </div>
                      </div>

                      {/* Recommended Substitute Card */}
                      <div className="p-3 rounded-lg bg-[var(--color-surface)] border border-[var(--color-border)] space-y-2">
                        <div className="flex items-center justify-between">
                          <div className="flex items-center gap-2">
                            <ShieldCheck size={16} className="text-[var(--color-accent)]" />
                            <span className="text-[12px] font-bold text-[var(--color-text)]">
                              Recommended Substitute: {res.recommendedFacultyName || 'Eligible Faculty'}
                            </span>
                          </div>
                          {res.confidence && (
                            <span className="text-[11px] font-semibold text-[var(--color-accent)]">
                              Confidence: {Math.round(res.confidence * 100)}%
                            </span>
                          )}
                        </div>
                        <p className="text-[11px] text-[var(--color-muted)]">{res.reason}</p>

                        {/* Validation Checklist Badges */}
                        <div className="flex items-center gap-2 flex-wrap pt-1">
                          {res.validationChecks.map((chk, cIdx) => (
                            <span
                              key={cIdx}
                              className="px-2 py-0.5 rounded text-[10px] font-medium bg-emerald-500/10 text-emerald-600 dark:text-emerald-400 border border-emerald-500/20 flex items-center gap-1"
                            >
                              <Check size={10} /> {chk}
                            </span>
                          ))}
                          {res.validationViolations.map((v, vIdx) => (
                            <span
                              key={vIdx}
                              className="px-2 py-0.5 rounded text-[10px] font-medium bg-red-500/10 text-red-600 dark:text-red-400 border border-red-500/20 flex items-center gap-1"
                            >
                              <X size={10} /> {v}
                            </span>
                          ))}
                        </div>
                      </div>

                      {/* Manual Execution Button if not auto-resolved */}
                      {!res.autoResolved && res.recommendedFacultyId && (
                        <div className="flex justify-end pt-1">
                          <button
                            onClick={() => handleApplySubstitute(res.targetEntryId, res.recommendedFacultyId!, `Approved AI recommendation: ${res.recommendedFacultyName}`)}
                            disabled={applyingSubstituteId === res.recommendedFacultyId}
                            className="btn btn-primary text-[11px] flex items-center gap-1.5"
                          >
                            <Check size={12} /> Apply AI Substitution
                          </button>
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              )}
            </div>

            <div className="flex justify-end pt-3 border-t border-[var(--color-border)]">
              <button onClick={() => setShowAiAuditModal(false)} className="btn btn-ghost text-[12px]">
                Close Audit Hub
              </button>
            </div>
          </div>
        </div>
      )}

      {/* AI Autonomy & Policy Configuration Drawer */}
      {showAiConfigModal && aiConfig && (
        <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-[var(--color-surface)] rounded-2xl border border-[var(--color-border)] max-w-md w-full p-6 shadow-2xl space-y-5 animate-fade-in">
            <div className="flex items-center justify-between pb-3 border-b border-[var(--color-border)]">
              <div className="flex items-center gap-2">
                <div className="w-8 h-8 rounded-lg bg-[var(--color-accent-soft)] text-[var(--color-accent)] grid place-items-center">
                  <Sliders size={16} />
                </div>
                <div>
                  <h3 className="text-base font-bold">Timetable AI Autonomy Settings</h3>
                  <p className="text-[11px] text-[var(--color-muted)]">Institutional automation policies and guardrails</p>
                </div>
              </div>
              <button onClick={() => setShowAiConfigModal(false)} className="p-1 rounded-lg text-[var(--color-muted)] hover:bg-[var(--color-surface-2)]">
                <X size={18} />
              </button>
            </div>

            <form onSubmit={handleSaveConfig} className="space-y-4">
              <div className="flex items-center justify-between p-3 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)]">
                <div>
                  <div className="text-[12px] font-bold text-[var(--color-text)]">Autonomous Execution</div>
                  <div className="text-[10px] text-[var(--color-muted)]">Allow AI orchestrator to perform low-risk mutations</div>
                </div>
                <input
                  type="checkbox"
                  checked={aiConfig.automationEnabled}
                  onChange={e => setAiConfig({ ...aiConfig, automationEnabled: e.target.checked })}
                  className="toggle"
                />
              </div>

              <div>
                <label className="text-[11px] font-semibold text-[var(--color-muted)] block mb-1">
                  Autonomy Level
                </label>
                <select
                  value={aiConfig.autonomyLevel}
                  onChange={e => setAiConfig({ ...aiConfig, autonomyLevel: e.target.value as typeof aiConfig.autonomyLevel })}
                  className="input w-full text-[12px] py-1.5"
                >
                  <option value="OBSERVE">OBSERVE — Audit only, no autonomous action</option>
                  <option value="RECOMMEND">RECOMMEND — Generate proposals & notify staff</option>
                  <option value="AUTO_EXECUTE_LOW_RISK">AUTO_EXECUTE_LOW_RISK — Auto-assign verified substitutes</option>
                  <option value="AUTONOMOUS">AUTONOMOUS — Full autonomous timetable resolution</option>
                </select>
              </div>

              <div>
                <div className="flex items-center justify-between mb-1">
                  <label className="text-[11px] font-semibold text-[var(--color-muted)]">
                    Minimum Confidence Threshold
                  </label>
                  <span className="text-[11px] font-bold text-[var(--color-accent)]">
                    {Math.round(aiConfig.minConfidenceThreshold * 100)}%
                  </span>
                </div>
                <input
                  type="range"
                  min="0.5"
                  max="1.0"
                  step="0.05"
                  value={aiConfig.minConfidenceThreshold}
                  onChange={e => setAiConfig({ ...aiConfig, minConfidenceThreshold: parseFloat(e.target.value) })}
                  className="w-full accent-[var(--color-accent)]"
                />
                <div className="text-[10px] text-[var(--color-muted)] mt-1">
                  Actions with composite confidence below this threshold will always require manual HOD approval.
                </div>
              </div>

              <div className="flex justify-end gap-2 pt-3 border-t border-[var(--color-border)]">
                <button
                  type="button"
                  onClick={() => setShowAiConfigModal(false)}
                  className="btn btn-ghost text-[12px]"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={savingConfig}
                  className="btn btn-primary text-[12px]"
                >
                  {savingConfig ? 'Saving...' : 'Save Settings'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* AI Resolution Modal (Legacy/Manual Clash) */}
      {activeConflict && (
        <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-[var(--color-surface)] rounded-2xl border border-[var(--color-border)] max-w-xl w-full p-6 shadow-2xl space-y-5 animate-fade-in">
            <div className="flex items-start justify-between">
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 rounded-xl bg-[var(--color-accent-soft)] text-[var(--color-accent)] grid place-items-center flex-shrink-0">
                  <Sparkles size={20} />
                </div>
                <div>
                  <h3 className="text-base font-bold">AI Timetable Optimizer</h3>
                  <p className="text-[12px] text-[var(--color-muted)]">
                    Autonomous clash resolution proposals calculated for this conflict.
                  </p>
                </div>
              </div>
              <button
                onClick={() => setActiveConflict(null)}
                className="p-1 rounded-lg text-[var(--color-muted)] hover:bg-[var(--color-surface-2)]"
              >
                <X size={18} />
              </button>
            </div>

            <div className="p-3 rounded-lg bg-red-500/10 border border-red-500/20 text-[12px] text-red-600 dark:text-red-300">
              <b>Conflict:</b> {activeConflict.description}
            </div>

            <div className="space-y-3">
              <div className="text-[12px] font-bold text-[var(--color-text)] uppercase tracking-wider">
                Recommended Alternative Options:
              </div>

              {loadingSuggestions ? (
                <div className="p-8 text-center text-[var(--color-muted)]">
                  <div className="w-6 h-6 border-2 border-[var(--color-accent)] border-t-transparent rounded-full animate-spin mx-auto mb-2" />
                  <span className="text-[12px]">Analyzing room capacities and faculty slot availability...</span>
                </div>
              ) : resolutionOptions.length === 0 ? (
                <div className="p-6 text-center text-[var(--color-muted)] text-[12px]">
                  No automatic slot alternatives available. Please reschedule manually or adjust section constraints.
                </div>
              ) : (
                <div className="space-y-2.5">
                  {resolutionOptions.map((opt, idx) => (
                    <div
                      key={idx}
                      className="p-3 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] hover:border-[var(--color-accent)]/50 transition-all flex items-center justify-between gap-3"
                    >
                      <div className="space-y-1">
                        <div className="text-[13px] font-bold text-[var(--color-text)]">{opt.title}</div>
                        <p className="text-[11px] text-[var(--color-muted)]">{opt.rationale}</p>
                      </div>
                      <button
                        onClick={() => handleApplyResolution(opt)}
                        className="btn btn-primary text-[11px] whitespace-nowrap flex items-center gap-1"
                      >
                        Apply Fix <ArrowRight size={12} />
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </div>

            <div className="flex justify-end pt-2">
              <button onClick={() => setActiveConflict(null)} className="btn btn-ghost text-[12px]">
                Close
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Add Schedule Modal */}
      {showAddModal && (
        <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-[var(--color-surface)] rounded-2xl border border-[var(--color-border)] max-w-lg w-full p-6 shadow-2xl space-y-4 animate-fade-in">
            <div className="flex items-center justify-between pb-3 border-b border-[var(--color-border)]">
              <h3 className="text-base font-bold flex items-center gap-2">
                <Calendar size={18} className="text-[var(--color-accent)]" /> Schedule New Class Slot
              </h3>
              <button onClick={() => setShowAddModal(false)} className="p-1 rounded-lg text-[var(--color-muted)] hover:bg-[var(--color-surface-2)]">
                <X size={18} />
              </button>
            </div>

            {formError && (
              <div className="p-3 rounded-lg bg-red-500/10 border border-red-500/20 text-red-500 text-[12px]">
                {formError}
              </div>
            )}

            <form onSubmit={handleCreateEntry} className="space-y-3">
              <div>
                <label className="text-[11px] font-semibold text-[var(--color-muted)] block mb-1">Section *</label>
                <select
                  value={formSectionId}
                  onChange={e => setFormSectionId(e.target.value)}
                  required
                  className="input w-full text-[12px] py-1.5"
                >
                  <option value="">Select Section</option>
                  {sections.map(s => (
                    <option key={s.id} value={s.id}>
                      Section {s.sectionName}
                    </option>
                  ))}
                </select>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="text-[11px] font-semibold text-[var(--color-muted)] block mb-1">Course *</label>
                  <select
                    value={formCourseId}
                    onChange={e => setFormCourseId(e.target.value)}
                    required
                    className="input w-full text-[12px] py-1.5"
                  >
                    <option value="">Select Course</option>
                    {courses.map(c => (
                      <option key={c.id} value={c.id}>
                        {c.code} — {c.name}
                      </option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="text-[11px] font-semibold text-[var(--color-muted)] block mb-1">Faculty *</label>
                  <select
                    value={formFacultyId}
                    onChange={e => setFormFacultyId(e.target.value)}
                    required
                    className="input w-full text-[12px] py-1.5"
                  >
                    <option value="">Select Faculty</option>
                    {faculties.map(f => (
                      <option key={f.id} value={f.id}>
                        {f.fullName} ({f.designation})
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="text-[11px] font-semibold text-[var(--color-muted)] block mb-1">Classroom *</label>
                  <select
                    value={formRoomId}
                    onChange={e => setFormRoomId(e.target.value)}
                    required
                    className="input w-full text-[12px] py-1.5"
                  >
                    <option value="">Select Room</option>
                    {classrooms.map(c => (
                      <option key={c.id} value={c.id}>
                        {c.roomNumber} ({c.building} - {c.capacity} seats)
                      </option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="text-[11px] font-semibold text-[var(--color-muted)] block mb-1">Time Slot *</label>
                  <select
                    value={formSlotId}
                    onChange={e => setFormSlotId(e.target.value)}
                    required
                    className="input w-full text-[12px] py-1.5"
                  >
                    <option value="">Select Slot</option>
                    {timeSlots.map(ts => (
                      <option key={ts.id} value={ts.id}>
                        {ts.dayOfWeek.substring(0, 3)}: {ts.slotLabel}
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              <div>
                <label className="text-[11px] font-semibold text-[var(--color-muted)] block mb-1">Notes</label>
                <input
                  type="text"
                  value={formNotes}
                  onChange={e => setFormNotes(e.target.value)}
                  placeholder="e.g., Weekly Lab Session"
                  className="input w-full text-[12px] py-1.5"
                />
              </div>

              <div className="flex justify-end gap-2 pt-3 border-t border-[var(--color-border)]">
                <button
                  type="button"
                  onClick={() => setShowAddModal(false)}
                  className="btn btn-ghost text-[12px]"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={submitting}
                  className="btn btn-primary text-[12px]"
                >
                  {submitting ? 'Saving...' : 'Add Slot'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
})
