import { memo, useState, useMemo, useEffect } from 'react'
import {
  Loader2, AlertCircle,
  FolderTree, Table, ChevronDown, ChevronRight, GraduationCap,
  Download, X, Edit3, Save, CheckCircle2
} from 'lucide-react'
import { useStudents } from '@/hooks/useStudents'
import { useDepartments } from '@/hooks/useDepartments'
import { api, type StudentDTO, type DepartmentHierarchyDTO } from '@/api/client'
import type { Page } from '@/types'

export const StudentsPage = memo(function StudentsPage({ page }: { page: Page }) {
  const [viewMode, setViewMode] = useState<'TABLE' | 'HIERARCHY'>('TABLE')
  const [searchQuery, setSearchQuery] = useState('')
  const [semesterFilter, setSemesterFilter] = useState<number | undefined>(undefined)
  const [sectionFilter, setSectionFilter] = useState<string>('')
  const [currentPage, setCurrentPage] = useState(0)
  const [selectedDepartment, setSelectedDepartment] = useState<string | undefined>(undefined)
  const [selectedStudent, setSelectedStudent] = useState<StudentDTO | null>(null)
  const [downloadingPdf, setDownloadingPdf] = useState(false)
  const pageSize = 25

  // Editing state for connected admin -> student updates
  const [isEditing, setIsEditing] = useState(false)
  const [editForm, setEditForm] = useState({
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    attendancePercentage: 85,
    semester: 1,
    section: 'A',
  })
  const [savingEdit, setSavingEdit] = useState(false)
  const [editSuccessMsg, setEditSuccessMsg] = useState('')

  // Hierarchy state
  const [hierarchyData, setHierarchyData] = useState<DepartmentHierarchyDTO[]>([])
  const [hierarchyLoading, setHierarchyLoading] = useState(false)
  const [expandedDepts, setExpandedDepts] = useState<Record<string, boolean>>({})
  const [expandedSems, setExpandedSems] = useState<Record<string, boolean>>({})

  const { data, summary, loading, error, refetch } = useStudents({
    search: searchQuery || undefined,
    semester: semesterFilter,
    departmentId: selectedDepartment,
    section: sectionFilter || undefined,
    page: currentPage,
    size: pageSize,
    sort: 'enrollmentNo,asc',
  })

  const { data: departments } = useDepartments()

  const liveStudents = useMemo(() => data?.content ?? [], [data?.content])
  const totalElements = data?.totalElements ?? 0
  const totalPages = data?.totalPages ?? 0

  useEffect(() => {
    if (viewMode === 'HIERARCHY' && hierarchyData.length === 0) {
      setHierarchyLoading(true)
      api.getStudentHierarchy()
        .then((res) => {
          setHierarchyData(res)
          // auto expand first department
          if (res.length > 0) {
            setExpandedDepts({ [res[0].departmentId]: true })
          }
        })
        .catch(console.error)
        .finally(() => setHierarchyLoading(false))
    }
  }, [viewMode, hierarchyData.length])

  const toggleDept = (deptId: string) => {
    setExpandedDepts(prev => ({ ...prev, [deptId]: !prev[deptId] }))
  }

  const toggleSem = (semKey: string) => {
    setExpandedSems(prev => ({ ...prev, [semKey]: !prev[semKey] }))
  }

  useEffect(() => {
    if (selectedStudent) {
      setIsEditing(false)
      setEditSuccessMsg('')
      setEditForm({
        firstName: selectedStudent.firstName || '',
        lastName: selectedStudent.lastName || '',
        email: selectedStudent.email || '',
        phone: selectedStudent.phone || '',
        attendancePercentage: selectedStudent.attendancePercentage ?? 85,
        semester: selectedStudent.semester ?? 1,
        section: selectedStudent.section ?? 'A',
      })
    }
  }, [selectedStudent])

  const handleSaveStudent = async () => {
    if (!selectedStudent) return
    setSavingEdit(true)
    setEditSuccessMsg('')
    try {
      const updated = await api.updateStudent(selectedStudent.id, {
        firstName: editForm.firstName,
        lastName: editForm.lastName,
        email: editForm.email,
        phone: editForm.phone,
        attendancePercentage: Number(editForm.attendancePercentage),
        semester: Number(editForm.semester),
        section: editForm.section,
      })
      setSelectedStudent(updated)
      setEditSuccessMsg('Saved! Updated in database and synchronized with Student Profile.')
      setIsEditing(false)
      refetch()
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to update student'
      alert(msg)
    } finally {
      setSavingEdit(false)
    }
  }

  const handleDownloadTranscript = async (studentId: string, enrollmentNo: string) => {
    try {
      setDownloadingPdf(true)
      const blob = await api.downloadTranscriptPdf(studentId)
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `transcript-${enrollmentNo}.pdf`
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      window.URL.revokeObjectURL(url)
    } catch (err) {
      console.error('Failed to download transcript PDF:', err)
    } finally {
      setDownloadingPdf(false)
    }
  }

  const stats = useMemo(() => {
    if (summary) {
      return {
        total: summary.totalStudents,
        avgAttendance: summary.averageAttendance,
        atRisk: summary.atRiskCount,
      }
    }
    return {
      total: totalElements,
      avgAttendance: liveStudents.length > 0
        ? Math.round(liveStudents.reduce((a, s) => a + (s.attendancePercentage ?? 0), 0) / liveStudents.length * 10) / 10
        : 0,
      atRisk: liveStudents.filter(s => (s.attendancePercentage ?? 100) < 75).length,
    }
  }, [summary, totalElements, liveStudents])

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Header & Controls */}
      <div className="page-hero flex items-start justify-between flex-wrap gap-4">
        <div>
          <div className="eyebrow">ACADEMIC INTELLIGENCE</div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2">
            <GraduationCap className="w-6 h-6 text-brand-400" />
            {page === 'Attendance' ? 'Attendance Intelligence' : 'Students Directory'}
          </h1>
          <p className="text-sm text-slate-400">
            {page === 'Attendance'
              ? 'Detect risk before eligibility is breached.'
              : 'Search, segment, group by hierarchy, and review student academic records.'
            }
          </p>
          {error && (
            <div className="flex items-center gap-2 mt-2 text-[12px] text-amber-500 bg-amber-500/10 px-3 py-1.5 rounded-lg">
              <AlertCircle size={14} />
              {error}
            </div>
          )}
        </div>

        {/* View switcher & Filters */}
        <div className="flex gap-2 flex-wrap items-center">
          <div className="flex items-center bg-slate-900/80 p-1 rounded-xl border border-slate-800">
            <button
              onClick={() => setViewMode('TABLE')}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold flex items-center gap-1.5 transition ${
                viewMode === 'TABLE' ? 'bg-indigo-600 text-white shadow-sm' : 'text-slate-400 hover:text-white'
              }`}
            >
              <Table size={14} />
              <span>Table</span>
            </button>
            <button
              onClick={() => setViewMode('HIERARCHY')}
              className={`px-3 py-1.5 rounded-lg text-xs font-semibold flex items-center gap-1.5 transition ${
                viewMode === 'HIERARCHY' ? 'bg-indigo-600 text-white shadow-sm' : 'text-slate-400 hover:text-white'
              }`}
            >
              <FolderTree size={14} />
              <span>Grouped Hierarchy</span>
            </button>
          </div>

          <input
            className="h-9 px-3 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface)] text-[13px] text-[var(--color-text)] outline-none focus:border-[var(--color-accent)] w-44"
            placeholder="Search name/ID..."
            value={searchQuery}
            onChange={e => { setSearchQuery(e.target.value); setCurrentPage(0) }}
          />

          <select
            className="select-styled h-9 text-[12px]"
            value={semesterFilter ?? ''}
            onChange={e => { setSemesterFilter(e.target.value ? +e.target.value : undefined); setCurrentPage(0) }}
          >
            <option value="">All semesters</option>
            {[1,2,3,4,5,6,7,8].map(s => <option key={s} value={s}>Semester {s}</option>)}
          </select>

          <select
            className="select-styled h-9 text-[12px]"
            value={sectionFilter}
            onChange={e => { setSectionFilter(e.target.value); setCurrentPage(0) }}
          >
            <option value="">All sections</option>
            {['CSE-A', 'CSE-B', 'ECE-A', 'MECH-A', 'CIVIL-A', 'IT-A', 'A', 'B', 'C'].map(sec => (
              <option key={sec} value={sec}>Section {sec}</option>
            ))}
          </select>

          {departments.length > 0 && (
            <select
              className="select-styled h-9 text-[12px]"
              value={selectedDepartment ?? ''}
              onChange={e => { setSelectedDepartment(e.target.value || undefined); setCurrentPage(0) }}
            >
              <option value="">All departments</option>
              {departments.map(d => <option key={d.id} value={d.id}>{d.code}</option>)}
            </select>
          )}
        </div>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="stat-card">
          <span className="stat-label">TOTAL STUDENTS</span>
          <div className="stat-value">{stats.total}</div>
          <span className="stat-sub">Enrolled active roster</span>
        </div>
        <div className="stat-card">
          <span className="stat-label">AVERAGE ATTENDANCE</span>
          <div className="stat-value text-emerald-400">{stats.avgAttendance}%</div>
          <span className="stat-sub">Across all courses</span>
        </div>
        <div className="stat-card">
          <span className="stat-label">AT-RISK (&lt;75%)</span>
          <div className="stat-value text-amber-400">{stats.atRisk}</div>
          <span className="stat-sub">Eligibility threshold</span>
        </div>
        <div className="stat-card">
          <span className="stat-label">AVG CGPA</span>
          <div className="stat-value text-indigo-400">7.62</div>
          <span className="stat-sub">University benchmark</span>
        </div>
      </div>

      {/* Main View Mode Content */}
      {viewMode === 'TABLE' ? (
        <div className="surface-card">
          <div className="overflow-x-auto">
            <table className="table">
              <thead>
                <tr>
                  <th>STUDENT</th>
                  <th>ENROLLMENT</th>
                  <th>DEPARTMENT</th>
                  <th>SEM / SEC</th>
                  <th>ATTENDANCE</th>
                  <th>CGPA</th>
                  <th>STATUS</th>
                  <th className="text-right">ACTIONS</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr>
                    <td colSpan={8} className="text-center py-12 text-slate-400">
                      <div className="flex items-center justify-center gap-2">
                        <Loader2 className="w-5 h-5 animate-spin text-indigo-500" />
                        <span>Loading scoped student records...</span>
                      </div>
                    </td>
                  </tr>
                ) : liveStudents.length === 0 ? (
                  <tr>
                    <td colSpan={8} className="text-center py-12 text-slate-400">
                      No students found matching current filters or scope.
                    </td>
                  </tr>
                ) : (
                  liveStudents.map((s) => (
                    <tr
                      key={s.id}
                      className="cursor-pointer hover:bg-slate-800/40 transition"
                      onClick={() => setSelectedStudent(s)}
                    >
                      <td>
                        <div className="font-semibold text-white">{s.fullName}</div>
                        <div className="text-[11px] text-slate-400">{s.email}</div>
                      </td>
                      <td>
                        <span className="font-mono text-xs px-2 py-0.5 rounded-md bg-slate-800 text-slate-300 border border-slate-700">
                          {s.enrollmentNo}
                        </span>
                      </td>
                      <td>{s.departmentCode}</td>
                      <td>Sem {s.semester} · {s.section}</td>
                      <td>
                        <div className="flex items-center gap-2">
                          <span className={`font-bold ${(s.attendancePercentage ?? 100) < 75 ? 'text-rose-400' : 'text-emerald-400'}`}>
                            {s.attendancePercentage != null ? `${s.attendancePercentage}%` : 'N/A'}
                          </span>
                        </div>
                      </td>
                      <td>
                        <span className="font-semibold text-slate-200">
                          {s.cumulativeGpa != null ? s.cumulativeGpa.toFixed(2) : '-'}
                        </span>
                      </td>
                      <td>
                        <span className={`badge ${s.status === 'ACTIVE' ? 'badge-success' : 'badge-danger'}`}>
                          {s.status}
                        </span>
                      </td>
                      <td className="text-right">
                        <button
                          onClick={(e) => {
                            e.stopPropagation()
                            handleDownloadTranscript(s.id, s.enrollmentNo)
                          }}
                          disabled={downloadingPdf}
                          className="px-2.5 py-1 text-xs bg-slate-800 hover:bg-slate-700 border border-slate-700 rounded-lg text-indigo-300 inline-flex items-center gap-1.5 transition"
                          title="Download PDF Transcript"
                        >
                          <Download size={13} />
                          <span>PDF</span>
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>

          {/* Pagination */}
          {totalPages > 1 && (
            <div className="flex items-center justify-between p-4 border-t border-slate-800 text-xs text-slate-400">
              <div>Page {currentPage + 1} of {totalPages} ({totalElements} total)</div>
              <div className="flex gap-2">
                <button
                  disabled={currentPage === 0}
                  onClick={() => setCurrentPage(prev => Math.max(0, prev - 1))}
                  className="px-3 py-1.5 bg-slate-800 hover:bg-slate-700 disabled:opacity-40 rounded-lg transition"
                >
                  Previous
                </button>
                <button
                  disabled={currentPage >= totalPages - 1}
                  onClick={() => setCurrentPage(prev => Math.min(totalPages - 1, prev + 1))}
                  className="px-3 py-1.5 bg-slate-800 hover:bg-slate-700 disabled:opacity-40 rounded-lg transition"
                >
                  Next
                </button>
              </div>
            </div>
          )}
        </div>
      ) : (
        /* HIERARCHICAL GROUPED TREE VIEW: Department -> Semester -> Section -> Students */
        <div className="space-y-4">
          {hierarchyLoading ? (
            <div className="surface-card p-12 text-center text-slate-400 flex items-center justify-center gap-2">
              <Loader2 className="w-5 h-5 animate-spin text-indigo-500" />
              <span>Building academic hierarchy tree...</span>
            </div>
          ) : hierarchyData.length === 0 ? (
            <div className="surface-card p-12 text-center text-slate-400">
              No department hierarchy records available.
            </div>
          ) : (
            hierarchyData.map((dept) => {
              const isDeptOpen = !!expandedDepts[dept.departmentId]
              return (
                <div key={dept.departmentId} className="surface-card p-0 overflow-hidden border border-slate-800">
                  {/* Department Level Header */}
                  <div
                    onClick={() => toggleDept(dept.departmentId)}
                    className="p-4 bg-slate-900/70 hover:bg-slate-900 flex items-center justify-between cursor-pointer border-b border-slate-800/80 transition"
                  >
                    <div className="flex items-center gap-3">
                      {isDeptOpen ? <ChevronDown size={18} className="text-indigo-400" /> : <ChevronRight size={18} className="text-slate-400" />}
                      <span className="font-bold text-white text-base">{dept.departmentName} ({dept.departmentCode})</span>
                    </div>
                    <span className="px-2.5 py-1 rounded-full text-xs font-semibold bg-indigo-500/10 text-indigo-400 border border-indigo-500/20">
                      {dept.totalStudents} Students
                    </span>
                  </div>

                  {/* Semesters inside Department */}
                  {isDeptOpen && (
                    <div className="p-4 space-y-3 bg-slate-950/40">
                      {dept.semesters.map((sem) => {
                        const semKey = `${dept.departmentId}-sem-${sem.semester}`
                        const isSemOpen = !!expandedSems[semKey]
                        return (
                          <div key={semKey} className="rounded-xl border border-slate-800/60 bg-slate-900/40 overflow-hidden">
                            <div
                              onClick={() => toggleSem(semKey)}
                              className="px-4 py-2.5 flex items-center justify-between cursor-pointer hover:bg-slate-800/50 transition"
                            >
                              <div className="flex items-center gap-2 text-sm font-semibold text-slate-200">
                                {isSemOpen ? <ChevronDown size={15} className="text-brand-400" /> : <ChevronRight size={15} className="text-slate-500" />}
                                <span>Semester {sem.semester}</span>
                              </div>
                              <span className="text-xs text-slate-400">{sem.totalStudents} students · {sem.sections.length} sections</span>
                            </div>

                            {/* Sections & Students */}
                            {isSemOpen && (
                              <div className="p-3 border-t border-slate-800/60 grid grid-cols-1 md:grid-cols-2 gap-3">
                                {sem.sections.map((sec) => (
                                  <div key={sec.section} className="p-3 bg-slate-950/60 rounded-lg border border-slate-800">
                                    <div className="flex items-center justify-between mb-2 pb-1.5 border-b border-slate-800/60">
                                      <span className="font-semibold text-xs text-white">Section {sec.section}</span>
                                      <span className="text-[11px] text-slate-400">{sec.students.length} students</span>
                                    </div>
                                    <div className="space-y-1.5 max-h-48 overflow-y-auto pr-1">
                                      {sec.students.map((st) => (
                                        <div
                                          key={st.id}
                                          onClick={() => setSelectedStudent(st)}
                                          className="p-1.5 rounded-md hover:bg-slate-800/80 cursor-pointer flex items-center justify-between text-xs transition"
                                        >
                                          <div>
                                            <div className="text-slate-200 font-medium">{st.fullName}</div>
                                            <div className="font-mono text-[10px] text-slate-400">{st.enrollmentNo}</div>
                                          </div>
                                          <div className="text-right">
                                            <div className={`font-semibold text-[11px] ${(st.attendancePercentage ?? 100) < 75 ? 'text-rose-400' : 'text-emerald-400'}`}>
                                              {st.attendancePercentage != null ? `${st.attendancePercentage}%` : '-'}
                                            </div>
                                            <div className="text-[10px] text-slate-400">CGPA: {st.cumulativeGpa?.toFixed(2) ?? '-'}</div>
                                          </div>
                                        </div>
                                      ))}
                                    </div>
                                  </div>
                                ))}
                              </div>
                            )}
                          </div>
                        )
                      })}
                    </div>
                  )}
                </div>
              )
            })
          )}
        </div>
      )}

      {/* Scoped Student Profile Drawer */}
      {selectedStudent && (
        <div className="fixed inset-0 bg-black/60 z-50 flex justify-end backdrop-blur-xs animate-fade-in" onClick={() => setSelectedStudent(null)}>
          <div
            className="w-full max-w-lg bg-slate-900 h-full border-l border-slate-800 p-6 overflow-y-auto space-y-6 shadow-2xl"
            onClick={e => e.stopPropagation()}
          >
            {/* Drawer Header */}
            <div className="flex items-center justify-between pb-4 border-b border-slate-800">
              <div className="flex items-center gap-3">
                <div className="w-12 h-12 rounded-full bg-indigo-600/20 border border-indigo-500/30 flex items-center justify-center text-indigo-300 font-bold text-lg">
                  {selectedStudent.fullName ? selectedStudent.fullName.substring(0, 2).toUpperCase() : 'ST'}
                </div>
                <div>
                  <h3 className="text-lg font-bold text-white">{selectedStudent.fullName}</h3>
                  <p className="text-xs font-mono text-indigo-400">{selectedStudent.enrollmentNo}</p>
                </div>
              </div>
              <div className="flex items-center gap-2">
                <button
                  onClick={() => { setIsEditing(!isEditing); setEditSuccessMsg('') }}
                  className={`px-3 py-1.5 rounded-lg text-xs font-semibold flex items-center gap-1.5 transition ${
                    isEditing
                      ? 'bg-slate-700 text-slate-200 hover:bg-slate-600'
                      : 'bg-indigo-600/30 text-indigo-300 border border-indigo-500/30 hover:bg-indigo-600/40'
                  }`}
                >
                  <Edit3 size={13} />
                  <span>{isEditing ? 'Cancel' : 'Edit (Admin)'}</span>
                </button>
                <button
                  onClick={() => setSelectedStudent(null)}
                  className="p-1.5 rounded-lg hover:bg-slate-800 text-slate-400 hover:text-white transition"
                >
                  <X size={18} />
                </button>
              </div>
            </div>

            {/* Live Sync Confirmation Toast */}
            {editSuccessMsg && (
              <div className="p-3 rounded-xl bg-emerald-500/15 border border-emerald-500/30 flex items-center gap-2.5 text-xs text-emerald-300 animate-fade-in">
                <CheckCircle2 size={16} className="text-emerald-400 shrink-0" />
                <span>{editSuccessMsg}</span>
              </div>
            )}

            {isEditing ? (
              /* ADMIN EDIT FORM (CONNECTED STUDENT ATTRIBUTES) */
              <div className="space-y-4 bg-slate-950/60 p-4 rounded-xl border border-indigo-500/30 animate-fade-in">
                <div className="flex items-center justify-between pb-2 border-b border-slate-800">
                  <span className="text-xs font-bold text-indigo-400 uppercase tracking-wider">Modify Authoritative Record</span>
                  <span className="text-[10px] text-slate-400 bg-slate-800 px-2 py-0.5 rounded">Syncs to Student Profile</span>
                </div>

                <div className="grid grid-cols-2 gap-3 text-xs">
                  <div>
                    <label className="text-slate-400 block mb-1">First Name</label>
                    <input
                      className="w-full px-2.5 py-1.5 rounded-lg bg-slate-900 border border-slate-700 text-white outline-none focus:border-indigo-500"
                      value={editForm.firstName}
                      onChange={e => setEditForm(prev => ({ ...prev, firstName: e.target.value }))}
                    />
                  </div>
                  <div>
                    <label className="text-slate-400 block mb-1">Last Name</label>
                    <input
                      className="w-full px-2.5 py-1.5 rounded-lg bg-slate-900 border border-slate-700 text-white outline-none focus:border-indigo-500"
                      value={editForm.lastName}
                      onChange={e => setEditForm(prev => ({ ...prev, lastName: e.target.value }))}
                    />
                  </div>
                </div>

                <div className="text-xs">
                  <label className="text-slate-400 block mb-1">Campus Email</label>
                  <input
                    className="w-full px-2.5 py-1.5 rounded-lg bg-slate-900 border border-slate-700 text-white outline-none focus:border-indigo-500 font-mono"
                    value={editForm.email}
                    onChange={e => setEditForm(prev => ({ ...prev, email: e.target.value }))}
                  />
                </div>

                <div className="text-xs">
                  <label className="text-slate-400 block mb-1">Phone Number</label>
                  <input
                    className="w-full px-2.5 py-1.5 rounded-lg bg-slate-900 border border-slate-700 text-white outline-none focus:border-indigo-500"
                    placeholder="+91 98765 43210"
                    value={editForm.phone}
                    onChange={e => setEditForm(prev => ({ ...prev, phone: e.target.value }))}
                  />
                </div>

                <div className="grid grid-cols-3 gap-3 text-xs">
                  <div>
                    <label className="text-slate-400 block mb-1">Attendance %</label>
                    <input
                      type="number"
                      step="0.1"
                      min="0"
                      max="100"
                      className="w-full px-2.5 py-1.5 rounded-lg bg-slate-900 border border-slate-700 text-emerald-400 font-bold outline-none focus:border-indigo-500"
                      value={editForm.attendancePercentage}
                      onChange={e => setEditForm(prev => ({ ...prev, attendancePercentage: parseFloat(e.target.value) || 0 }))}
                    />
                  </div>
                  <div>
                    <label className="text-slate-400 block mb-1">Semester</label>
                    <select
                      className="w-full px-2.5 py-1.5 rounded-lg bg-slate-900 border border-slate-700 text-white outline-none focus:border-indigo-500"
                      value={editForm.semester}
                      onChange={e => setEditForm(prev => ({ ...prev, semester: parseInt(e.target.value) || 1 }))}
                    >
                      {[1,2,3,4,5,6,7,8].map(s => <option key={s} value={s}>Sem {s}</option>)}
                    </select>
                  </div>
                  <div>
                    <label className="text-slate-400 block mb-1">Section</label>
                    <select
                      className="w-full px-2.5 py-1.5 rounded-lg bg-slate-900 border border-slate-700 text-white outline-none focus:border-indigo-500"
                      value={editForm.section}
                      onChange={e => setEditForm(prev => ({ ...prev, section: e.target.value }))}
                    >
                      {['A', 'B', 'C', 'D'].map(sec => <option key={sec} value={sec}>Sec {sec}</option>)}
                    </select>
                  </div>
                </div>

                <button
                  onClick={handleSaveStudent}
                  disabled={savingEdit}
                  className="w-full mt-3 py-2 bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-bold rounded-lg flex items-center justify-center gap-2 transition disabled:opacity-50 shadow-md shadow-emerald-600/20"
                >
                  {savingEdit ? <Loader2 size={14} className="animate-spin" /> : <Save size={14} />}
                  <span>Save Changes & Sync to Student Profile</span>
                </button>
              </div>
            ) : (
              <>
                {/* Academic Overview Grid */}
                <div className="grid grid-cols-2 gap-3">
                  <div className="p-3 bg-slate-950/60 rounded-xl border border-slate-800">
                    <div className="text-[11px] text-slate-400">Department</div>
                    <div className="font-semibold text-white text-sm">{selectedStudent.departmentName || selectedStudent.departmentCode}</div>
                  </div>
                  <div className="p-3 bg-slate-950/60 rounded-xl border border-slate-800">
                    <div className="text-[11px] text-slate-400">Semester & Section</div>
                    <div className="font-semibold text-white text-sm">Sem {selectedStudent.semester} ({selectedStudent.section})</div>
                  </div>
                  <div className="p-3 bg-slate-950/60 rounded-xl border border-slate-800">
                    <div className="text-[11px] text-slate-400">Cumulative GPA</div>
                    <div className="font-bold text-indigo-400 text-base">{selectedStudent.cumulativeGpa != null ? selectedStudent.cumulativeGpa.toFixed(2) : 'N/A'}</div>
                  </div>
                  <div className="p-3 bg-slate-950/60 rounded-xl border border-slate-800">
                    <div className="text-[11px] text-slate-400">Attendance Rate</div>
                    <div className={`font-bold text-base ${(selectedStudent.attendancePercentage ?? 100) < 75 ? 'text-rose-400' : 'text-emerald-400'}`}>
                      {selectedStudent.attendancePercentage != null ? `${selectedStudent.attendancePercentage}%` : 'N/A'}
                    </div>
                  </div>
                </div>

                {/* Contact & Personal Information */}
                <div className="space-y-3">
                  <h4 className="text-xs font-bold text-slate-400 uppercase tracking-wider">Contact & Institutional ID</h4>
                  <div className="p-3 bg-slate-950/40 rounded-xl border border-slate-800/80 space-y-2 text-xs">
                    <div className="flex justify-between">
                      <span className="text-slate-400">Campus Email:</span>
                      <span className="text-slate-200 font-mono">{selectedStudent.email}</span>
                    </div>
                    {selectedStudent.phone && (
                      <div className="flex justify-between">
                        <span className="text-slate-400">Phone:</span>
                        <span className="text-slate-200">{selectedStudent.phone}</span>
                      </div>
                    )}
                    <div className="flex justify-between">
                      <span className="text-slate-400">Status:</span>
                      <span className="text-emerald-400 font-semibold">{selectedStudent.status}</span>
                    </div>
                  </div>
                </div>
              </>
            )}

            {/* Transcript Download Action */}
            <div className="pt-4 border-t border-slate-800">
              <button
                onClick={() => handleDownloadTranscript(selectedStudent.id, selectedStudent.enrollmentNo)}
                disabled={downloadingPdf}
                className="w-full py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-semibold rounded-xl flex items-center justify-center gap-2 transition shadow-lg shadow-indigo-600/30 disabled:opacity-50"
              >
                {downloadingPdf ? (
                  <Loader2 size={16} className="animate-spin" />
                ) : (
                  <>
                    <Download size={16} />
                    <span>Download Official PDF Transcript</span>
                  </>
                )}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
})
