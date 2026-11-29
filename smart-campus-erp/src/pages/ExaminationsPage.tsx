import { memo, useState, useEffect } from 'react'
import {
  FileText,
  Plus,
  Upload,
  Calendar,
  Clock,
  MapPin,
  CheckCircle2,
  AlertCircle,
  BarChart3,
  Search,
  X,
  Edit3,
  Send,
  Users,
  Check,
} from 'lucide-react'
import { useAuth } from '@/context/authContext'
import { useExamsList, useExamOverview, useExamMarks, useExamAnalytics } from '@/hooks/useExams'
import { examApi } from '@/api/exam'
import { attendanceApi } from '@/api/attendance'
import { useClassrooms } from '@/hooks/useTimetable'
import type {
  ExamDTO,
  ExamStatus,
  ExamType,
  CreateExamRequest,
  ResultStatus,
  ExamImportDTO,
  ExamImportRecordDTO,
  ExamColumnDetectionDTO,
} from '@/types/exam'
import type { Course, AcademicTerm } from '@/types/attendance'

const EXAM_STATUS_COLORS: Record<ExamStatus, { bg: string; text: string; border: string }> = {
  DRAFT: { bg: 'bg-slate-500/10', text: 'text-slate-400', border: 'border-slate-500/20' },
  SCHEDULED: { bg: 'bg-blue-500/10', text: 'text-blue-400', border: 'border-blue-500/20' },
  REGISTRATION_OPEN: { bg: 'bg-emerald-500/10', text: 'text-emerald-400', border: 'border-emerald-500/20' },
  REGISTRATION_CLOSED: { bg: 'bg-amber-500/10', text: 'text-amber-400', border: 'border-amber-500/20' },
  ONGOING: { bg: 'bg-indigo-500/10', text: 'text-indigo-400', border: 'border-indigo-500/20' },
  COMPLETED: { bg: 'bg-purple-500/10', text: 'text-purple-400', border: 'border-purple-500/20' },
  CALCULATED: { bg: 'bg-sky-500/10', text: 'text-sky-400', border: 'border-sky-500/20' },
  SUBMITTED: { bg: 'bg-cyan-500/10', text: 'text-cyan-400', border: 'border-cyan-500/20' },
  UNDER_REVIEW: { bg: 'bg-amber-500/15', text: 'text-amber-400', border: 'border-amber-500/30' },
  APPROVED: { bg: 'bg-teal-500/10', text: 'text-teal-400', border: 'border-teal-500/20' },
  RESULT_PROCESSING: { bg: 'bg-yellow-500/10', text: 'text-yellow-400', border: 'border-yellow-500/20' },
  PUBLISHED: { bg: 'bg-emerald-500/20', text: 'text-emerald-300', border: 'border-emerald-500/40' },
  LOCKED: { bg: 'bg-rose-500/20', text: 'text-rose-300', border: 'border-rose-500/40' },
  CANCELLED: { bg: 'bg-rose-500/10', text: 'text-rose-400', border: 'border-rose-500/20' },
}

export const ExaminationsPage = memo(function ExaminationsPage() {
  const { user } = useAuth()
  const isAdminOrHod = user?.role === 'ADMIN' || user?.role === 'HOD' || user?.role === 'PRINCIPAL'
  const isFaculty = user?.role === 'FACULTY' || isAdminOrHod

  const [searchTerm, setSearchTerm] = useState('')
  const [selectedStatus, setSelectedStatus] = useState<ExamStatus | ''>('')
  const [selectedTermId, setSelectedTermId] = useState<string>('')

  const [terms, setTerms] = useState<AcademicTerm[]>([])
  const [courses, setCourses] = useState<Course[]>([])
  const { classrooms } = useClassrooms()

  // Queries
  const { data, loading, error, refetch } = useExamsList({
    search: searchTerm || undefined,
    academicTermId: selectedTermId || undefined,
    status: (selectedStatus as ExamStatus) || undefined,
  })
  const { overview, refetch: refetchOverview } = useExamOverview()

  // Modals state
  const [isCreateOpen, setIsCreateOpen] = useState(false)
  const [activeMarksExam, setActiveMarksExam] = useState<ExamDTO | null>(null)
  const [activeAnalyticsExamId, setActiveAnalyticsExamId] = useState<string | null>(null)
  const [isImportOpen, setIsImportOpen] = useState(false)

  // Load terms and courses
  useEffect(() => {
    attendanceApi.listTerms().then(setTerms).catch(console.error)
    attendanceApi.listCourses().then((res) => setCourses(res.content)).catch(console.error)
  }, [])

  // Create form state
  const [createForm, setCreateForm] = useState<CreateExamRequest>({
    academicTermId: '',
    courseId: '',
    examType: 'MIDTERM',
    title: '',
    examDate: '',
    startTime: '10:00',
    endTime: '12:00',
    maxMarks: 100,
    passingMarks: 40,
    weightage: 1.0,
    instructions: '',
  })
  const [createSubmitting, setCreateSubmitting] = useState(false)
  const [createError, setCreateError] = useState<string | null>(null)

  const handleCreateSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setCreateSubmitting(true)
    setCreateError(null)
    try {
      await examApi.createExam(createForm)
      setIsCreateOpen(false)
      refetch()
      refetchOverview()
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to create exam'
      setCreateError(msg)
    } finally {
      setCreateSubmitting(false)
    }
  }

  // Lifecycle transition
  const handleTransition = async (examId: string, targetStatus: ExamStatus) => {
    try {
      await examApi.updateExamStatus(examId, targetStatus)
      refetch()
      refetchOverview()
    } catch (err: unknown) {
      alert(err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Transition failed')
    }
  }

  // Publication
  const handlePublish = async (examId: string) => {
    if (!confirm('Are you sure you want to publish the results? This will compute SGPA/CGPA for all students and make them visible.')) return
    try {
      await examApi.publishResults(examId)
      refetch()
      refetchOverview()
    } catch (err: unknown) {
      alert(err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to publish results')
    }
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2">
            <FileText className="w-6 h-6 text-brand-400" />
            Examinations & Assessment Engine
          </h1>
          <p className="text-sm text-slate-400">
            Lifecycle scheduling, fast batch marks entry, XLSX import & official result publication.
          </p>
        </div>

        <div className="flex items-center gap-2">
          {isFaculty && (
            <button
              onClick={() => setIsImportOpen(true)}
              className="inline-flex items-center gap-2 px-3.5 py-2 text-sm font-medium text-slate-200 bg-slate-800 hover:bg-slate-700 border border-slate-700 rounded-lg transition-colors"
            >
              <Upload className="w-4 h-4 text-brand-400" />
              Bulk Marks Import
            </button>
          )}
          {isAdminOrHod && (
            <button
              onClick={() => setIsCreateOpen(true)}
              className="inline-flex items-center gap-2 px-3.5 py-2 text-sm font-medium text-white bg-brand-600 hover:bg-brand-500 rounded-lg transition-colors shadow-sm"
            >
              <Plus className="w-4 h-4" />
              Schedule Exam
            </button>
          )}
        </div>
      </div>

      {/* KPI Counters */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-4">
          <div className="text-xs font-medium text-slate-400 uppercase tracking-wider">Scheduled</div>
          <div className="mt-1 text-2xl font-bold text-blue-400">{overview.totalScheduled || 0}</div>
        </div>
        <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-4">
          <div className="text-xs font-medium text-slate-400 uppercase tracking-wider">Ongoing</div>
          <div className="mt-1 text-2xl font-bold text-indigo-400">{overview.totalOngoing || 0}</div>
        </div>
        <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-4">
          <div className="text-xs font-medium text-slate-400 uppercase tracking-wider">Result Processing</div>
          <div className="mt-1 text-2xl font-bold text-yellow-400">{overview.totalProcessing || 0}</div>
        </div>
        <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-4">
          <div className="text-xs font-medium text-slate-400 uppercase tracking-wider">Results Published</div>
          <div className="mt-1 text-2xl font-bold text-emerald-400">{overview.totalPublished || 0}</div>
        </div>
      </div>

      {/* Filter Bar */}
      <div className="flex flex-col sm:flex-row items-center gap-3 bg-slate-900/40 p-3 rounded-xl border border-slate-800">
        <div className="relative flex-1 w-full">
          <Search className="w-4 h-4 absolute left-3 top-1/2 -translate-y-1/2 text-slate-400" />
          <input
            type="text"
            placeholder="Search exams by title or course code..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="w-full pl-9 pr-4 py-1.5 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 placeholder-slate-500 focus:outline-none focus:border-brand-500"
          />
        </div>

        <select
          value={selectedTermId}
          onChange={(e) => setSelectedTermId(e.target.value)}
          className="w-full sm:w-48 px-3 py-1.5 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:outline-none focus:border-brand-500"
        >
          <option value="">All Academic Terms</option>
          {terms.map((t) => (
            <option key={t.id} value={t.id}>
              {t.termName}
            </option>
          ))}
        </select>

        <select
          value={selectedStatus}
          onChange={(e) => setSelectedStatus(e.target.value as ExamStatus)}
          className="w-full sm:w-48 px-3 py-1.5 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:outline-none focus:border-brand-500"
        >
          <option value="">All Statuses</option>
          <option value="DRAFT">DRAFT</option>
          <option value="SCHEDULED">SCHEDULED</option>
          <option value="REGISTRATION_OPEN">REGISTRATION_OPEN</option>
          <option value="REGISTRATION_CLOSED">REGISTRATION_CLOSED</option>
          <option value="ONGOING">ONGOING</option>
          <option value="COMPLETED">COMPLETED</option>
          <option value="RESULT_PROCESSING">RESULT_PROCESSING</option>
          <option value="PUBLISHED">PUBLISHED</option>
        </select>
      </div>

      {/* Examinations Table */}
      <div className="bg-slate-900/60 border border-slate-800 rounded-xl overflow-hidden shadow-sm">
        {loading ? (
          <div className="p-8 text-center text-slate-400">Loading examinations...</div>
        ) : error ? (
          <div className="p-8 text-center text-rose-400">{error}</div>
        ) : !data?.content || data.content.length === 0 ? (
          <div className="p-8 text-center text-slate-500">No examinations found matching filters.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm text-slate-300">
              <thead className="bg-slate-950/60 text-xs font-semibold text-slate-400 uppercase tracking-wider border-b border-slate-800">
                <tr>
                  <th className="px-4 py-3">Course & Title</th>
                  <th className="px-4 py-3">Type</th>
                  <th className="px-4 py-3">Date & Schedule</th>
                  <th className="px-4 py-3">Room</th>
                  <th className="px-4 py-3">Marks Scale</th>
                  <th className="px-4 py-3">Registrations</th>
                  <th className="px-4 py-3">Status</th>
                  <th className="px-4 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800/60">
                {data.content.map((exam) => {
                  const style = EXAM_STATUS_COLORS[exam.status] || EXAM_STATUS_COLORS.DRAFT
                  return (
                    <tr key={exam.id} className="hover:bg-slate-800/30 transition-colors">
                      <td className="px-4 py-3.5">
                        <div className="font-medium text-slate-200">{exam.title}</div>
                        <div className="text-xs text-brand-400 font-mono mt-0.5">
                          {exam.courseCode} — {exam.courseName}
                        </div>
                      </td>
                      <td className="px-4 py-3.5 font-mono text-xs text-slate-300">
                        {exam.examType}
                      </td>
                      <td className="px-4 py-3.5 text-xs text-slate-300">
                        <div className="flex items-center gap-1.5">
                          <Calendar className="w-3.5 h-3.5 text-slate-500" />
                          {exam.examDate}
                        </div>
                        <div className="flex items-center gap-1.5 text-slate-400 mt-1">
                          <Clock className="w-3.5 h-3.5 text-slate-500" />
                          {exam.startTime} – {exam.endTime}
                        </div>
                      </td>
                      <td className="px-4 py-3.5 text-xs text-slate-300">
                        {exam.roomNumber ? (
                          <div className="flex items-center gap-1">
                            <MapPin className="w-3.5 h-3.5 text-slate-500" />
                            {exam.roomNumber}
                          </div>
                        ) : (
                          <span className="text-slate-500">Unassigned</span>
                        )}
                      </td>
                      <td className="px-4 py-3.5 text-xs text-slate-300">
                        <div>Max: <span className="font-semibold text-slate-200">{exam.maxMarks}</span></div>
                        <div className="text-slate-400">Pass: {exam.passingMarks}</div>
                      </td>
                      <td className="px-4 py-3.5 text-xs">
                        <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-slate-800 text-slate-300 font-mono">
                          <Users className="w-3 h-3 text-slate-400" />
                          {exam.registeredCount}
                        </span>
                      </td>
                      <td className="px-4 py-3.5">
                        <span
                          className={`inline-flex items-center px-2 py-0.5 rounded-full text-xs font-medium border ${style.bg} ${style.text} ${style.border}`}
                        >
                          {exam.status}
                        </span>
                      </td>
                      <td className="px-4 py-3.5 text-right space-x-1.5">
                        {/* State transitions */}
                        {exam.status === 'DRAFT' && isAdminOrHod && (
                          <button
                            onClick={() => handleTransition(exam.id, 'SCHEDULED')}
                            className="px-2.5 py-1 text-xs font-medium text-blue-400 bg-blue-500/10 hover:bg-blue-500/20 border border-blue-500/30 rounded"
                          >
                            Schedule
                          </button>
                        )}
                        {exam.status === 'SCHEDULED' && isAdminOrHod && (
                          <button
                            onClick={() => handleTransition(exam.id, 'REGISTRATION_OPEN')}
                            className="px-2.5 py-1 text-xs font-medium text-emerald-400 bg-emerald-500/10 hover:bg-emerald-500/20 border border-emerald-500/30 rounded"
                          >
                            Open Reg
                          </button>
                        )}
                        {exam.status === 'REGISTRATION_OPEN' && isAdminOrHod && (
                          <button
                            onClick={() => handleTransition(exam.id, 'REGISTRATION_CLOSED')}
                            className="px-2.5 py-1 text-xs font-medium text-amber-400 bg-amber-500/10 hover:bg-amber-500/20 border border-amber-500/30 rounded"
                          >
                            Close Reg
                          </button>
                        )}
                        {exam.status === 'REGISTRATION_CLOSED' && isAdminOrHod && (
                          <button
                            onClick={() => handleTransition(exam.id, 'ONGOING')}
                            className="px-2.5 py-1 text-xs font-medium text-indigo-400 bg-indigo-500/10 hover:bg-indigo-500/20 border border-indigo-500/30 rounded"
                          >
                            Start Exam
                          </button>
                        )}
                        {exam.status === 'ONGOING' && isAdminOrHod && (
                          <button
                            onClick={() => handleTransition(exam.id, 'COMPLETED')}
                            className="px-2.5 py-1 text-xs font-medium text-purple-400 bg-purple-500/10 hover:bg-purple-500/20 border border-purple-500/30 rounded"
                          >
                            Complete
                          </button>
                        )}

                        {/* Marks entry */}
                        {(exam.status === 'COMPLETED' || exam.status === 'RESULT_PROCESSING' || exam.status === 'ONGOING') && isFaculty && (
                          <button
                            onClick={() => setActiveMarksExam(exam)}
                            className="px-2.5 py-1 text-xs font-medium text-brand-400 bg-brand-500/10 hover:bg-brand-500/20 border border-brand-500/30 rounded inline-flex items-center gap-1"
                          >
                            <Edit3 className="w-3 h-3" />
                            Marks Entry
                          </button>
                        )}

                        {/* Publish results */}
                        {exam.status === 'RESULT_PROCESSING' && isAdminOrHod && (
                          <button
                            onClick={() => handlePublish(exam.id)}
                            className="px-2.5 py-1 text-xs font-medium text-emerald-300 bg-emerald-500/20 hover:bg-emerald-500/30 border border-emerald-500/40 rounded inline-flex items-center gap-1"
                          >
                            <Check className="w-3 h-3" />
                            Publish Results
                          </button>
                        )}

                        {/* Analytics view */}
                        {(exam.status === 'PUBLISHED' || exam.status === 'RESULT_PROCESSING') && (
                          <button
                            onClick={() => setActiveAnalyticsExamId(exam.id)}
                            className="px-2.5 py-1 text-xs font-medium text-slate-300 bg-slate-800 hover:bg-slate-700 border border-slate-700 rounded inline-flex items-center gap-1"
                          >
                            <BarChart3 className="w-3 h-3 text-brand-400" />
                            Analytics
                          </button>
                        )}
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Schedule Exam Modal */}
      {isCreateOpen && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4 overflow-y-auto">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-xl w-full p-6 shadow-2xl space-y-4 my-8">
            <div className="flex items-center justify-between pb-3 border-b border-slate-800">
              <h2 className="text-lg font-bold text-white flex items-center gap-2">
                <Calendar className="w-5 h-5 text-brand-400" />
                Schedule New Examination
              </h2>
              <button
                onClick={() => setIsCreateOpen(false)}
                className="text-slate-400 hover:text-white transition-colors"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            {createError && (
              <div className="p-3 bg-rose-500/10 border border-rose-500/20 rounded-lg text-sm text-rose-400 flex items-center gap-2">
                <AlertCircle className="w-4 h-4 shrink-0" />
                {createError}
              </div>
            )}

            <form onSubmit={handleCreateSubmit} className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Academic Term *</label>
                  <select
                    required
                    value={createForm.academicTermId}
                    onChange={(e) => setCreateForm({ ...createForm, academicTermId: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:border-brand-500"
                  >
                    <option value="">Select Term</option>
                    {terms.map((t) => (
                      <option key={t.id} value={t.id}>{t.termName}</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Course *</label>
                  <select
                    required
                    value={createForm.courseId}
                    onChange={(e) => setCreateForm({ ...createForm, courseId: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:border-brand-500"
                  >
                    <option value="">Select Course</option>
                    {courses.map((c) => (
                      <option key={c.id} value={c.id}>{c.code} — {c.name}</option>
                    ))}
                  </select>
                </div>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Exam Type *</label>
                  <select
                    required
                    value={createForm.examType}
                    onChange={(e) => setCreateForm({ ...createForm, examType: e.target.value as ExamType })}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:border-brand-500"
                  >
                    <option value="MIDTERM">MIDTERM</option>
                    <option value="END_SEMESTER">END_SEMESTER</option>
                    <option value="INTERNAL">INTERNAL</option>
                    <option value="PRACTICAL">PRACTICAL</option>
                    <option value="VIVA">VIVA</option>
                    <option value="QUIZ">QUIZ</option>
                  </select>
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Exam Title *</label>
                  <input
                    type="text"
                    required
                    placeholder="e.g. Operating Systems Midterm"
                    value={createForm.title}
                    onChange={(e) => setCreateForm({ ...createForm, title: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:border-brand-500"
                  />
                </div>
              </div>

              <div className="grid grid-cols-3 gap-3">
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Exam Date *</label>
                  <input
                    type="date"
                    required
                    value={createForm.examDate}
                    onChange={(e) => setCreateForm({ ...createForm, examDate: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:border-brand-500"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Start Time *</label>
                  <input
                    type="time"
                    required
                    value={createForm.startTime}
                    onChange={(e) => setCreateForm({ ...createForm, startTime: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:border-brand-500"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">End Time *</label>
                  <input
                    type="time"
                    required
                    value={createForm.endTime}
                    onChange={(e) => setCreateForm({ ...createForm, endTime: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:border-brand-500"
                  />
                </div>
              </div>

              <div className="grid grid-cols-3 gap-3">
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Exam Hall / Room</label>
                  <select
                    value={createForm.classroomId || ''}
                    onChange={(e) => setCreateForm({ ...createForm, classroomId: e.target.value || undefined })}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:border-brand-500"
                  >
                    <option value="">Select Room (Optional)</option>
                    {classrooms.map((r) => (
                      <option key={r.id} value={r.id}>{r.roomNumber} ({r.building})</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Max Marks *</label>
                  <input
                    type="number"
                    required
                    min={1}
                    value={createForm.maxMarks}
                    onChange={(e) => setCreateForm({ ...createForm, maxMarks: Number(e.target.value) })}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:border-brand-500"
                  />
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Passing Marks *</label>
                  <input
                    type="number"
                    required
                    min={1}
                    value={createForm.passingMarks}
                    onChange={(e) => setCreateForm({ ...createForm, passingMarks: Number(e.target.value) })}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:border-brand-500"
                  />
                </div>
              </div>

              <div>
                <label className="block text-xs font-medium text-slate-300 mb-1">Instructions</label>
                <textarea
                  rows={2}
                  placeholder="Exam rules, permitted calculators, etc."
                  value={createForm.instructions || ''}
                  onChange={(e) => setCreateForm({ ...createForm, instructions: e.target.value })}
                  className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:border-brand-500"
                />
              </div>

              <div className="flex justify-end gap-2 pt-3 border-t border-slate-800">
                <button
                  type="button"
                  onClick={() => setIsCreateOpen(false)}
                  className="px-4 py-2 text-sm font-medium text-slate-400 hover:text-white"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={createSubmitting}
                  className="px-4 py-2 text-sm font-medium text-white bg-brand-600 hover:bg-brand-500 rounded-lg disabled:opacity-50"
                >
                  {createSubmitting ? 'Creating...' : 'Schedule Exam'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Fast Interactive Marks Entry Drawer / Modal */}
      {activeMarksExam && (
        <MarksEntryModal
          exam={activeMarksExam}
          onClose={() => {
            setActiveMarksExam(null)
            refetch()
          }}
        />
      )}

      {/* Analytics Modal */}
      {activeAnalyticsExamId && (
        <ExamAnalyticsModal
          examId={activeAnalyticsExamId}
          onClose={() => setActiveAnalyticsExamId(null)}
        />
      )}

      {/* Bulk Excel/CSV Import Modal */}
      {isImportOpen && (
        <ExamImportModal
          exams={data?.content || []}
          onClose={() => {
            setIsImportOpen(false)
            refetch()
          }}
        />
      )}
    </div>
  )
})

// Sub-component: Fast Marks Entry Modal
function MarksEntryModal({ exam, onClose }: { exam: ExamDTO; onClose: () => void }) {
  const { marksGrid, setMarksGrid, loading, saving, error, submitBatch } = useExamMarks(exam.id)
  const [auditReason, setAuditReason] = useState('')
  const [successMsg, setSuccessMsg] = useState<string | null>(null)

  const handleMarksChange = (studentId: string, val: string) => {
    setMarksGrid((prev) =>
      prev.map((row) => {
        if (row.studentId !== studentId) return row
        const num = val === '' ? null : Number(val)
        let status: ResultStatus = row.resultStatus
        if (num !== null) {
          status = num >= exam.passingMarks ? 'PASS' : 'FAIL'
        }
        return { ...row, marksObtained: num, resultStatus: status }
      })
    )
  }

  const handleAbsentToggle = (studentId: string, isAbsent: boolean) => {
    setMarksGrid((prev) =>
      prev.map((row) => {
        if (row.studentId !== studentId) return row
        if (isAbsent) {
          return { ...row, marksObtained: 0, resultStatus: 'ABSENT' }
        } else {
          return { ...row, marksObtained: null, resultStatus: 'PASS' }
        }
      })
    )
  }

  const handleSave = async () => {
    try {
      await submitBatch({
        rows: marksGrid,
        auditReason: auditReason || undefined,
      })
      setSuccessMsg('Marks saved successfully!')
      setTimeout(() => setSuccessMsg(null), 3000)
    } catch (err) {
      console.error(err)
    }
  }

  return (
    <div className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-4xl w-full h-[85vh] flex flex-col shadow-2xl overflow-hidden">
        {/* Header */}
        <div className="px-6 py-4 border-b border-slate-800 flex items-center justify-between bg-slate-950/60">
          <div>
            <h2 className="text-lg font-bold text-white flex items-center gap-2">
              <Edit3 className="w-5 h-5 text-brand-400" />
              Fast Marks Entry — {exam.title}
            </h2>
            <div className="text-xs text-slate-400 mt-0.5">
              Course: <span className="text-brand-400 font-mono">{exam.courseCode}</span> | Max Marks: {exam.maxMarks} | Passing: {exam.passingMarks}
            </div>
          </div>
          <button onClick={onClose} className="text-slate-400 hover:text-white">
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Content */}
        <div className="flex-1 overflow-y-auto p-6 space-y-4">
          {error && (
            <div className="p-3 bg-rose-500/10 border border-rose-500/20 rounded-lg text-sm text-rose-400">
              {error}
            </div>
          )}
          {successMsg && (
            <div className="p-3 bg-emerald-500/10 border border-emerald-500/20 rounded-lg text-sm text-emerald-400 flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4" />
              {successMsg}
            </div>
          )}

          {loading ? (
            <div className="py-12 text-center text-slate-400">Loading registered student roster...</div>
          ) : marksGrid.length === 0 ? (
            <div className="py-12 text-center text-slate-500">No students registered for this examination.</div>
          ) : (
            <div className="border border-slate-800 rounded-xl overflow-hidden">
              <table className="w-full text-left text-sm text-slate-300">
                <thead className="bg-slate-950/80 text-xs font-semibold text-slate-400 uppercase tracking-wider border-b border-slate-800">
                  <tr>
                    <th className="px-4 py-2.5">Roll / Enrollment</th>
                    <th className="px-4 py-2.5">Student Name</th>
                    <th className="px-4 py-2.5 w-32">Marks (/{exam.maxMarks})</th>
                    <th className="px-4 py-2.5 text-center">Absent?</th>
                    <th className="px-4 py-2.5">Status</th>
                    <th className="px-4 py-2.5">Remarks</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800/50">
                  {marksGrid.map((row) => {
                    const isAbsent = row.resultStatus === 'ABSENT'
                    return (
                      <tr key={row.studentId} className="hover:bg-slate-800/30 transition-colors">
                        <td className="px-4 py-2 font-mono text-xs text-brand-300">{row.enrollmentNo}</td>
                        <td className="px-4 py-2 font-medium text-slate-200">{row.studentName}</td>
                        <td className="px-4 py-2">
                          <input
                            type="number"
                            disabled={isAbsent}
                            min={0}
                            max={exam.maxMarks}
                            step="0.5"
                            placeholder="0.0"
                            value={row.marksObtained !== null && row.marksObtained !== undefined ? row.marksObtained : ''}
                            onChange={(e) => handleMarksChange(row.studentId, e.target.value)}
                            className="w-24 px-2.5 py-1 bg-slate-950 border border-slate-800 rounded text-sm text-slate-200 font-mono focus:border-brand-500 disabled:opacity-30 text-right"
                          />
                        </td>
                        <td className="px-4 py-2 text-center">
                          <input
                            type="checkbox"
                            checked={isAbsent}
                            onChange={(e) => handleAbsentToggle(row.studentId, e.target.checked)}
                            className="rounded border-slate-700 bg-slate-900 text-brand-600 focus:ring-brand-500"
                          />
                        </td>
                        <td className="px-4 py-2">
                          <span
                            className={`px-2 py-0.5 rounded text-xs font-semibold ${
                              row.resultStatus === 'PASS'
                                ? 'bg-emerald-500/10 text-emerald-400'
                                : row.resultStatus === 'FAIL'
                                ? 'bg-rose-500/10 text-rose-400'
                                : 'bg-slate-800 text-slate-400'
                            }`}
                          >
                            {row.resultStatus}
                          </span>
                        </td>
                        <td className="px-4 py-2">
                          <input
                            type="text"
                            placeholder="Remarks"
                            value={row.remarks || ''}
                            onChange={(e) => {
                              const v = e.target.value
                              setMarksGrid((prev) =>
                                prev.map((r) => (r.studentId === row.studentId ? { ...r, remarks: v } : r))
                              )
                            }}
                            className="w-full px-2 py-1 bg-slate-950 border border-slate-800 rounded text-xs text-slate-300 focus:border-brand-500"
                          />
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>

        {/* Footer */}
        <div className="px-6 py-4 border-t border-slate-800 bg-slate-950/60 flex items-center justify-between">
          <div className="w-1/2">
            {exam.status === 'PUBLISHED' && (
              <input
                type="text"
                placeholder="Audit justification reason for updating published marks..."
                value={auditReason}
                onChange={(e) => setAuditReason(e.target.value)}
                className="w-full px-3 py-1.5 bg-slate-950 border border-slate-800 rounded-lg text-xs text-slate-200"
              />
            )}
          </div>
          <div className="flex items-center gap-3">
            <button onClick={onClose} className="px-4 py-2 text-sm text-slate-400 hover:text-white">
              Close
            </button>
            <button
              onClick={handleSave}
              disabled={saving || marksGrid.length === 0}
              className="px-5 py-2 text-sm font-medium text-white bg-brand-600 hover:bg-brand-500 rounded-lg disabled:opacity-50 inline-flex items-center gap-2 shadow"
            >
              <Send className="w-4 h-4" />
              {saving ? 'Saving...' : 'Save Marks Grid'}
            </button>
          </div>
        </div>
      </div>
    </div>
  )
}

// Sub-component: Exam Analytics Modal
function ExamAnalyticsModal({ examId, onClose }: { examId: string; onClose: () => void }) {
  const { analytics, loading, error } = useExamAnalytics(examId)

  return (
    <div className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-2xl w-full p-6 shadow-2xl space-y-6">
        <div className="flex items-center justify-between pb-3 border-b border-slate-800">
          <div>
            <h2 className="text-lg font-bold text-white flex items-center gap-2">
              <BarChart3 className="w-5 h-5 text-brand-400" />
              Examination Performance Analytics
            </h2>
            <div className="text-xs text-slate-400 mt-0.5">{analytics?.examTitle} ({analytics?.courseCode})</div>
          </div>
          <button onClick={onClose} className="text-slate-400 hover:text-white">
            <X className="w-5 h-5" />
          </button>
        </div>

        {loading ? (
          <div className="py-12 text-center text-slate-400">Loading performance analytics...</div>
        ) : error ? (
          <div className="p-4 text-center text-rose-400">{error}</div>
        ) : analytics ? (
          <div className="space-y-6">
            {/* KPI Cards */}
            <div className="grid grid-cols-3 gap-3">
              <div className="bg-slate-950 p-3.5 rounded-xl border border-slate-800">
                <div className="text-xs text-slate-400">Class Average</div>
                <div className="text-xl font-bold text-brand-400 mt-1">
                  {analytics.classAverageMarks} / {analytics.maxMarks}
                </div>
                <div className="text-xs text-slate-500 mt-0.5">({analytics.classAveragePercentage}%)</div>
              </div>
              <div className="bg-slate-950 p-3.5 rounded-xl border border-slate-800">
                <div className="text-xs text-slate-400">Pass Percentage</div>
                <div className="text-xl font-bold text-emerald-400 mt-1">{analytics.passPercentage}%</div>
                <div className="text-xs text-slate-500 mt-0.5">{analytics.passedCount} Passed / {analytics.totalAppeared} Appeared</div>
              </div>
              <div className="bg-slate-950 p-3.5 rounded-xl border border-slate-800">
                <div className="text-xs text-slate-400">High / Low Score</div>
                <div className="text-xl font-bold text-slate-200 mt-1">
                  {analytics.highestMarks} / {analytics.lowestMarks}
                </div>
                <div className="text-xs text-slate-500 mt-0.5">{analytics.failedCount} Failed, {analytics.absentCount} Absent</div>
              </div>
            </div>

            {/* Grade Distribution Bar */}
            <div className="space-y-3">
              <h3 className="text-xs font-semibold text-slate-400 uppercase tracking-wider">
                Institutional Grade Distribution
              </h3>
              <div className="space-y-2">
                {analytics.gradeDistribution.map((item) => (
                  <div key={item.grade} className="flex items-center gap-3 text-xs">
                    <span className="w-8 font-mono font-bold text-slate-300 text-right">{item.grade}</span>
                    <div className="flex-1 bg-slate-950 h-5 rounded-full overflow-hidden border border-slate-800/80 p-0.5">
                      <div
                        className={`h-full rounded-full ${
                          item.grade === 'O' || item.grade === 'A+' || item.grade === 'A'
                            ? 'bg-emerald-500'
                            : item.grade === 'B+' || item.grade === 'B'
                            ? 'bg-blue-500'
                            : item.grade === 'C' || item.grade === 'P'
                            ? 'bg-amber-500'
                            : 'bg-rose-500'
                        }`}
                        style={{ width: `${Math.max(item.percentage, 2)}%` }}
                      />
                    </div>
                    <span className="w-16 font-mono text-slate-400 text-right">
                      {item.count} ({item.percentage}%)
                    </span>
                  </div>
                ))}
              </div>
            </div>
          </div>
        ) : null}
      </div>
    </div>
  )
}

// Sub-component: Bulk Excel / CSV Import Modal
function ExamImportModal({
  exams,
  initialExamId,
  onClose,
}: {
  exams: ExamDTO[]
  initialExamId?: string
  onClose: () => void
}) {
  const [selectedExamId, setSelectedExamId] = useState(initialExamId || (exams.length > 0 ? exams[0].id : ''))
  const [file, setFile] = useState<File | null>(null)
  const [detection, setDetection] = useState<ExamColumnDetectionDTO | null>(null)
  const [mapping, setMapping] = useState({
    enrollmentNoColumn: '',
    studentNameColumn: '',
    marksColumn: '',
    maxMarksColumn: '',
  })
  const [importResult, setImportResult] = useState<ExamImportDTO | null>(null)
  const [records, setRecords] = useState<ExamImportRecordDTO[]>([])
  const [step, setStep] = useState<'UPLOAD' | 'MAP' | 'PREVIEW'>('UPLOAD')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const handleFileSelect = async (selectedFile: File) => {
    setFile(selectedFile)
    setLoading(true)
    setError(null)
    try {
      const det = await examApi.detectColumns(selectedFile)
      setDetection(det)

      // Auto assign mapping matches
      const cols = det.columns
      const enroll = cols.find((c) => /enrollment|roll|reg|student\s*id/i.test(c)) || cols[0] || ''
      const name = cols.find((c) => /name|student\s*name/i.test(c)) || ''
      const marks = cols.find((c) => /marks|score|obtained/i.test(c)) || ''
      const maxMarks = cols.find((c) => /max|total/i.test(c)) || ''

      setMapping({
        enrollmentNoColumn: enroll,
        studentNameColumn: name,
        marksColumn: marks,
        maxMarksColumn: maxMarks,
      })
      setStep('MAP')
    } catch (err: unknown) {
      setError(err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to read file')
    } finally {
      setLoading(false)
    }
  }

  const handleValidate = async () => {
    if (!file || !selectedExamId) return
    setLoading(true)
    setError(null)
    try {
      const imp = await examApi.uploadAndValidate(file, {
        examId: selectedExamId,
        ...mapping,
      })
      setImportResult(imp)
      const recs = await examApi.getImportRecords(imp.id)
      setRecords(recs)
      setStep('PREVIEW')
    } catch (err: unknown) {
      setError(err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Validation failed')
    } finally {
      setLoading(false)
    }
  }

  const handleConfirm = async () => {
    if (!importResult) return
    setLoading(true)
    try {
      await examApi.confirmImport(importResult.id)
      onClose()
    } catch (err: unknown) {
      setError(err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to commit marks')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="fixed inset-0 z-50 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-3xl w-full p-6 shadow-2xl space-y-6">
        <div className="flex items-center justify-between pb-3 border-b border-slate-800">
          <h2 className="text-lg font-bold text-white flex items-center gap-2">
            <Upload className="w-5 h-5 text-brand-400" />
            Bulk Examination Marks Import (XLSX / CSV)
          </h2>
          <button onClick={onClose} className="text-slate-400 hover:text-white">
            <X className="w-5 h-5" />
          </button>
        </div>

        {error && (
          <div className="p-3 bg-rose-500/10 border border-rose-500/20 rounded-lg text-sm text-rose-400">
            {error}
          </div>
        )}

        <div className="space-y-4">
          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1">Target Examination *</label>
            <select
              value={selectedExamId}
              onChange={(e) => setSelectedExamId(e.target.value)}
              className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:border-brand-500"
            >
              {exams.map((ex) => (
                <option key={ex.id} value={ex.id}>
                  {ex.title} ({ex.courseCode} — Max: {ex.maxMarks})
                </option>
              ))}
            </select>
          </div>

          {step === 'UPLOAD' && (
            <div className="border-2 border-dashed border-slate-800 hover:border-brand-500/50 rounded-xl p-8 text-center transition-colors">
              <Upload className="w-10 h-10 text-slate-500 mx-auto mb-3" />
              <p className="text-sm font-medium text-slate-200">
                Drag and drop your spreadsheet (.xlsx, .xls, or .csv)
              </p>
              <p className="text-xs text-slate-500 mt-1">Supports Apache POI binary Excel and OpenCSV parser</p>
              <input
                type="file"
                accept=".xlsx,.xls,.csv"
                onChange={(e) => e.target.files?.[0] && handleFileSelect(e.target.files[0])}
                className="hidden"
                id="exam-file-input"
              />
              <label
                htmlFor="exam-file-input"
                className="inline-block mt-4 px-4 py-2 bg-slate-800 hover:bg-slate-700 text-slate-200 text-sm font-medium rounded-lg cursor-pointer transition-colors"
              >
                Browse File
              </label>
            </div>
          )}

          {step === 'MAP' && detection && (
            <div className="space-y-4">
              <div className="text-xs text-slate-400">Detected format: <span className="font-mono text-brand-400">{detection.source}</span></div>
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Enrollment No Column *</label>
                  <select
                    value={mapping.enrollmentNoColumn}
                    onChange={(e) => setMapping({ ...mapping, enrollmentNoColumn: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200"
                  >
                    {detection.columns.map((c) => (
                      <option key={c} value={c}>{c}</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-xs font-medium text-slate-300 mb-1">Marks Column *</label>
                  <select
                    value={mapping.marksColumn}
                    onChange={(e) => setMapping({ ...mapping, marksColumn: e.target.value })}
                    className="w-full px-3 py-2 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200"
                  >
                    {detection.columns.map((c) => (
                      <option key={c} value={c}>{c}</option>
                    ))}
                  </select>
                </div>
              </div>

              <div className="flex justify-end gap-2 pt-3 border-t border-slate-800">
                <button onClick={() => setStep('UPLOAD')} className="px-4 py-2 text-sm text-slate-400">Back</button>
                <button
                  onClick={handleValidate}
                  disabled={loading}
                  className="px-4 py-2 text-sm font-medium text-white bg-brand-600 hover:bg-brand-500 rounded-lg"
                >
                  {loading ? 'Validating...' : 'Validate & Preview'}
                </button>
              </div>
            </div>
          )}

          {step === 'PREVIEW' && importResult && (
            <div className="space-y-4">
              <div className="grid grid-cols-4 gap-2 text-center">
                <div className="bg-slate-950 p-2.5 rounded-lg border border-slate-800">
                  <div className="text-xs text-slate-400">Total Rows</div>
                  <div className="text-lg font-bold text-slate-200">{importResult.totalRows}</div>
                </div>
                <div className="bg-slate-950 p-2.5 rounded-lg border border-slate-800">
                  <div className="text-xs text-slate-400">Valid</div>
                  <div className="text-lg font-bold text-emerald-400">{importResult.validRows}</div>
                </div>
                <div className="bg-slate-950 p-2.5 rounded-lg border border-slate-800">
                  <div className="text-xs text-slate-400">Unknown Students</div>
                  <div className="text-lg font-bold text-amber-400">{importResult.unknownStudents}</div>
                </div>
                <div className="bg-slate-950 p-2.5 rounded-lg border border-slate-800">
                  <div className="text-xs text-slate-400">Invalid / Duplicates</div>
                  <div className="text-lg font-bold text-rose-400">{importResult.invalidRows + importResult.duplicateRows}</div>
                </div>
              </div>

              <div className="max-h-56 overflow-y-auto border border-slate-800 rounded-lg">
                <table className="w-full text-left text-xs text-slate-300">
                  <thead className="bg-slate-950 text-slate-400 uppercase border-b border-slate-800">
                    <tr>
                      <th className="px-3 py-2">Row</th>
                      <th className="px-3 py-2">Enrollment</th>
                      <th className="px-3 py-2">Marks</th>
                      <th className="px-3 py-2">Validation</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-800/50">
                    {records.map((r) => (
                      <tr key={r.id}>
                        <td className="px-3 py-1.5 font-mono">{r.rowNumber}</td>
                        <td className="px-3 py-1.5 font-mono text-slate-200">{r.enrollmentNo}</td>
                        <td className="px-3 py-1.5">{r.marksObtained}</td>
                        <td className="px-3 py-1.5">
                          {r.validationStatus === 'VALID' ? (
                            <span className="text-emerald-400 font-medium">Valid</span>
                          ) : (
                            <span className="text-rose-400">{r.validationError || r.validationStatus}</span>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              <div className="flex justify-end gap-2 pt-3 border-t border-slate-800">
                <button onClick={() => setStep('MAP')} className="px-4 py-2 text-sm text-slate-400">Back</button>
                <button
                  onClick={handleConfirm}
                  disabled={loading || importResult.validRows === 0}
                  className="px-5 py-2 text-sm font-medium text-white bg-emerald-600 hover:bg-emerald-500 rounded-lg disabled:opacity-50"
                >
                  {loading ? 'Committing...' : `Commit ${importResult.validRows} Valid Records`}
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
