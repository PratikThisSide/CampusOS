import { memo, useState, useEffect } from 'react'
import {
  GraduationCap,
  Sparkles,
  CheckCircle2,
  Layers,
  ChevronDown,
  ChevronUp,
  ShieldAlert,
  FileCheck2,
  AlertTriangle,
  History,
  QrCode,
  Lock,
  Send,
  Search,
  ExternalLink,
  LifeBuoy,
} from 'lucide-react'
import { useAuth } from '@/context/authContext'
import { useStudentTranscript, useAcademicRiskStudents } from '@/hooks/useExams'
import { api, type StudentDTO } from '@/api/client'
import { attendanceApi } from '@/api/attendance'
import { examApi } from '@/api/exam'
import { assessmentApi } from '@/api/assessment'
import { academicRiskApi } from '@/api/academicRisk'
import { CaseManagementCenter } from '@/components/interventions/CaseManagementCenter'
import type { AcademicStanding, ExamDTO } from '@/types/exam'
import type { AcademicTerm } from '@/types/attendance'
import type {
  AcademicProgressionDTO,
  TranscriptVersionDTO,
  AcademicAnomalyDTO,
  StudentAcademicInsightDTO,
  PublicTranscriptVerificationDTO,
} from '@/types/assessment'
import type {
  AcademicRiskAssessmentDTO,
  AcademicRiskSummaryDTO,
  RiskLevel,
} from '@/types/academicRisk'

const RISK_LEVEL_BADGES: Record<
  RiskLevel,
  { label: string; bg: string; text: string; border: string; meterColor: string }
> = {
  LOW: {
    label: 'Low Academic Risk',
    bg: 'bg-emerald-500/10',
    text: 'text-emerald-400',
    border: 'border-emerald-500/30',
    meterColor: 'bg-emerald-500',
  },
  MODERATE: {
    label: 'Moderate Academic Risk',
    bg: 'bg-amber-500/10',
    text: 'text-amber-400',
    border: 'border-amber-500/30',
    meterColor: 'bg-amber-500',
  },
  HIGH: {
    label: 'High Academic Risk',
    bg: 'bg-orange-500/10',
    text: 'text-orange-400',
    border: 'border-orange-500/30',
    meterColor: 'bg-orange-500',
  },
  CRITICAL: {
    label: 'Critical Academic Risk',
    bg: 'bg-rose-500/10',
    text: 'text-rose-400',
    border: 'border-rose-500/30',
    meterColor: 'bg-rose-500',
  },
}

const STANDING_BADGES: Record<
  AcademicStanding,
  { label: string; bg: string; text: string; border: string }
> = {
  EXEMPLARY: {
    label: 'Exemplary (Distinction)',
    bg: 'bg-emerald-500/10',
    text: 'text-emerald-400',
    border: 'border-emerald-500/30',
  },
  GOOD: {
    label: 'First Class (Good)',
    bg: 'bg-blue-500/10',
    text: 'text-blue-400',
    border: 'border-blue-500/30',
  },
  SATISFACTORY: {
    label: 'Satisfactory',
    bg: 'bg-slate-500/10',
    text: 'text-slate-400',
    border: 'border-slate-500/30',
  },
  ACADEMIC_PROBATION: {
    label: 'Academic Probation',
    bg: 'bg-amber-500/10',
    text: 'text-amber-400',
    border: 'border-amber-500/30',
  },
  CRITICAL_RISK: {
    label: 'Critical Academic Risk',
    bg: 'bg-rose-500/10',
    text: 'text-rose-400',
    border: 'border-rose-500/30',
  },
}

const PROGRESSION_BADGES: Record<
  string,
  { label: string; bg: string; text: string; border: string }
> = {
  ELIGIBLE: {
    label: 'Eligible to Advance',
    bg: 'bg-emerald-500/10',
    text: 'text-emerald-400',
    border: 'border-emerald-500/30',
  },
  CONDITIONALLY_ELIGIBLE: {
    label: 'Conditionally Eligible (Backlogs Pending)',
    bg: 'bg-amber-500/10',
    text: 'text-amber-400',
    border: 'border-amber-500/30',
  },
  AT_RISK: {
    label: 'Academic Standing At Risk',
    bg: 'bg-orange-500/10',
    text: 'text-orange-400',
    border: 'border-orange-500/30',
  },
  NOT_ELIGIBLE: {
    label: 'Not Eligible (Credit Deficit)',
    bg: 'bg-rose-500/10',
    text: 'text-rose-400',
    border: 'border-rose-500/30',
  },
}

export const ResultsPage = memo(function ResultsPage() {
  const { user } = useAuth()
  const isStudent = user?.role === 'STUDENT'
  const isFacultyOrAbove = user?.role === 'FACULTY' || user?.role === 'HOD' || user?.role === 'ADMIN' || user?.role === 'PRINCIPAL'
  const isHodOrAdmin = user?.role === 'HOD' || user?.role === 'ADMIN' || user?.role === 'PRINCIPAL'

  const [activeTab, setActiveTab] = useState<'TRANSCRIPT' | 'PROGRESSION' | 'ANOMALIES' | 'MARKS_WORKFLOW' | 'RISK_DASHBOARD' | 'INTERVENTIONS'>('TRANSCRIPT')

  // Student selector for faculty/admins
  const [selectedStudentId, setSelectedStudentId] = useState<string>('')
  const [studentList, setStudentList] = useState<StudentDTO[]>([])
  const [terms, setTerms] = useState<AcademicTerm[]>([])
  const [selectedTermId, setSelectedTermId] = useState<string>('')
  const [riskThreshold, setRiskThreshold] = useState<number>(5.5)

  // Phase 10.4 state
  const [progressionList, setProgressionList] = useState<AcademicProgressionDTO[]>([])
  const [transcriptVersions, setTranscriptVersions] = useState<TranscriptVersionDTO[]>([])
  const [anomalies, setAnomalies] = useState<AcademicAnomalyDTO[]>([])
  const [aiInsights, setAiInsights] = useState<StudentAcademicInsightDTO | null>(null)

  // Public verification modal state
  const [verifyCodeInput, setVerifyCodeInput] = useState<string>('')
  const [verificationResult, setVerificationResult] = useState<PublicTranscriptVerificationDTO | null>(null)
  const [verifying, setVerifying] = useState<boolean>(false)
  const [showVerifyModal, setShowVerifyModal] = useState<boolean>(false)

  // Workflow / Marks Entry state
  const [exams, setExams] = useState<ExamDTO[]>([])
  const [selectedExamId, setSelectedExamId] = useState<string>('')
  const [workflowActionLoading, setWorkflowActionLoading] = useState<boolean>(false)
  const [workflowMessage, setWorkflowMessage] = useState<string>('')

  // Phase 10.5.1 Risk Intelligence Foundation state
  const [currentRiskAssessment, setCurrentRiskAssessment] = useState<AcademicRiskAssessmentDTO | null>(null)
  const [riskSummary, setRiskSummary] = useState<AcademicRiskSummaryDTO | null>(null)
  const [evaluatingRisk, setEvaluatingRisk] = useState<boolean>(false)

  // Fetch transcript hook
  const targetStudentId = isStudent ? undefined : (selectedStudentId || undefined)
  const { transcript, loading: transcriptLoading, error: transcriptError, refetch: refetchTranscript } = useStudentTranscript(targetStudentId)

  // Fetch risk students hook
  const {
    riskStudents,
    loading: riskLoading,
    error: riskError,
  } = useAcademicRiskStudents(selectedTermId || undefined, riskThreshold)

  // Load initial dropdowns
  useEffect(() => {
    if (isFacultyOrAbove) {
      api.getStudents({ size: 100 }).then((res) => {
        setStudentList(res.content)
        if (res.content.length > 0) {
          setSelectedStudentId((current) => current ?? res.content[0].id)
        }
      }).catch(console.error)
      attendanceApi.listTerms().then(setTerms).catch(console.error)
      examApi.listExams({ size: 50 }).then((res) => {
        setExams(res.content)
        if (res.content.length > 0) setSelectedExamId(res.content[0].id)
      }).catch(console.error)
      academicRiskApi.getRiskSummary().then(setRiskSummary).catch(console.error)
    }
  }, [isFacultyOrAbove])

  // Load progression, versions, AI insights & risk assessment when target student changes
  useEffect(() => {
    if (targetStudentId) {
      assessmentApi.getProgression(targetStudentId).then(setProgressionList).catch(console.error)
      assessmentApi.getTranscriptVersions(targetStudentId).then(setTranscriptVersions).catch(console.error)

      assessmentApi.getStudentAcademicInsights(targetStudentId)
        .then(setAiInsights)
        .catch(console.error)

      academicRiskApi.getLatestStudentRisk(targetStudentId)
        .then(setCurrentRiskAssessment)
        .catch(console.error)
    }
  }, [targetStudentId])

  const handleCalculateRisk = async () => {
    if (!targetStudentId) return
    setEvaluatingRisk(true)
    try {
      const res = await academicRiskApi.calculateRisk(targetStudentId, selectedTermId || undefined)
      setCurrentRiskAssessment(res)
      if (isFacultyOrAbove) {
        academicRiskApi.getRiskSummary().then(setRiskSummary).catch(console.error)
      }
    } catch (err) {
      console.error('Error calculating risk:', err)
    } finally {
      setEvaluatingRisk(false)
    }
  }

  // Load anomalies when switching to anomalies tab
  useEffect(() => {
    if (activeTab === 'ANOMALIES' && isFacultyOrAbove) {
      assessmentApi.getAnomalies().then(setAnomalies).catch(console.error)
    }
  }, [activeTab, isFacultyOrAbove])

  // Expanded semester cards
  const [expandedSemesters, setExpandedSemesters] = useState<Record<string, boolean>>({})

  const toggleSemester = (termId: string) => {
    setExpandedSemesters((prev) => ({ ...prev, [termId]: !prev[termId] }))
  }

  const handleVerifyLookup = async (codeToVerify?: string) => {
    const code = codeToVerify || verifyCodeInput
    if (!code.trim()) return
    setVerifying(true)
    try {
      const res = await assessmentApi.verifyTranscriptPublic(code.trim())
      setVerificationResult(res)
      setShowVerifyModal(true)
    } catch (err) {
      console.error(err)
    } finally {
      setVerifying(false)
    }
  }

  const handleWorkflowAction = async (action: 'CALCULATE' | 'SUBMIT' | 'APPROVE' | 'REJECT' | 'REQUEST_CORRECTION' | 'PUBLISH' | 'LOCK') => {
    if (!selectedExamId) return
    setWorkflowActionLoading(true)
    setWorkflowMessage('')
    try {
      const updated = await assessmentApi.executeWorkflowAction({
        examId: selectedExamId,
        action,
        reason: `Manual execution of ${action} from Results Workflow Portal`,
      })
      setWorkflowMessage(`Action ${action} succeeded. Exam status is now: ${updated.status}`)
      // Refresh exams list
      examApi.listExams({ size: 50 }).then((res) => setExams(res.content)).catch(console.error)
      if (action === 'PUBLISH') refetchTranscript()
    } catch (err: unknown) {
      const message = err instanceof Error ? err.message : 'Error occurred'
      setWorkflowMessage(`Action failed: ${message}`)
    } finally {
      setWorkflowActionLoading(false)
    }
  }

  const handleGenerateTranscript = async () => {
    if (!targetStudentId) return
    try {
      await assessmentApi.generateTranscript(targetStudentId, 'Generated new official version from Results Portal')
      const updatedVersions = await assessmentApi.getTranscriptVersions(targetStudentId)
      setTranscriptVersions(updatedVersions)
      refetchTranscript()
    } catch (err: unknown) {
      const message = err instanceof Error ? err.message : 'Unknown error'
      alert(`Could not generate transcript: ${message}`)
    }
  }

  const standingInfo = transcript?.overallStanding
    ? STANDING_BADGES[transcript.overallStanding] || STANDING_BADGES.SATISFACTORY
    : STANDING_BADGES.SATISFACTORY

  const selectedExam = exams.find((e) => e.id === selectedExamId)

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2">
            <GraduationCap className="w-6 h-6 text-brand-400" />
            Autonomous Academic Results & Transcripts
          </h1>
          <p className="text-sm text-slate-400">
            Phase 10.4: Deterministic GPA calculation, progression tracking, versioned transcripts & anomaly detection.
          </p>
        </div>

        {/* Global Navigation Tabs */}
        <div className="flex flex-wrap items-center gap-1.5 bg-slate-900/60 p-1.5 rounded-xl border border-slate-800">
          <button
            onClick={() => setActiveTab('TRANSCRIPT')}
            className={`px-3 py-1.5 text-xs font-semibold rounded-lg transition-colors flex items-center gap-1.5 ${
              activeTab === 'TRANSCRIPT'
                ? 'bg-brand-600 text-white shadow'
                : 'text-slate-400 hover:text-slate-200'
            }`}
          >
            <FileCheck2 className="w-3.5 h-3.5" />
            Transcript
          </button>
          <button
            onClick={() => setActiveTab('PROGRESSION')}
            className={`px-3 py-1.5 text-xs font-semibold rounded-lg transition-colors flex items-center gap-1.5 ${
              activeTab === 'PROGRESSION'
                ? 'bg-brand-600 text-white shadow'
                : 'text-slate-400 hover:text-slate-200'
            }`}
          >
            <Layers className="w-3.5 h-3.5" />
            Progression Timeline
          </button>
          {isFacultyOrAbove && (
            <>
              <button
                onClick={() => setActiveTab('MARKS_WORKFLOW')}
                className={`px-3 py-1.5 text-xs font-semibold rounded-lg transition-colors flex items-center gap-1.5 ${
                  activeTab === 'MARKS_WORKFLOW'
                    ? 'bg-brand-600 text-white shadow'
                    : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                <Send className="w-3.5 h-3.5" />
                Workflow & Marks
              </button>
              <button
                onClick={() => setActiveTab('ANOMALIES')}
                className={`px-3 py-1.5 text-xs font-semibold rounded-lg transition-colors flex items-center gap-1.5 ${
                  activeTab === 'ANOMALIES'
                    ? 'bg-amber-600 text-white shadow'
                    : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                <AlertTriangle className="w-3.5 h-3.5" />
                Anomalies Queue
              </button>
              <button
                onClick={() => setActiveTab('RISK_DASHBOARD')}
                className={`px-3 py-1.5 text-xs font-semibold rounded-lg transition-colors flex items-center gap-1.5 ${
                  activeTab === 'RISK_DASHBOARD'
                    ? 'bg-rose-600 text-white shadow'
                    : 'text-slate-400 hover:text-slate-200'
                }`}
              >
                <ShieldAlert className="w-3.5 h-3.5" />
                Risk Intelligence
              </button>
            </>
          )}
          <button
            onClick={() => setActiveTab('INTERVENTIONS')}
            className={`px-3 py-1.5 text-xs font-semibold rounded-lg transition-colors flex items-center gap-1.5 ${
              activeTab === 'INTERVENTIONS'
                ? 'bg-blue-600 text-white shadow'
                : 'text-slate-400 hover:text-slate-200'
            }`}
          >
            <LifeBuoy className="w-3.5 h-3.5" />
            Interventions
          </button>
        </div>
      </div>

      {/* Verification Quick Bar */}
      <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3 flex flex-col sm:flex-row items-center justify-between gap-3">
        <div className="flex items-center gap-2 text-xs text-slate-300">
          <QrCode className="w-4 h-4 text-brand-400" />
          <span>Public Transcript Verification:</span>
          <span className="text-slate-500 hidden sm:inline">Cryptographic non-predictable token authenticity lookup</span>
        </div>
        <div className="flex items-center gap-2 w-full sm:w-auto">
          <input
            type="text"
            placeholder="e.g. TR-73DD16AB8D4FB9..."
            value={verifyCodeInput}
            onChange={(e) => setVerifyCodeInput(e.target.value)}
            className="px-3 py-1.5 bg-slate-950 border border-slate-800 rounded-lg text-xs font-mono text-slate-200 focus:border-brand-500 w-full sm:w-64"
          />
          <button
            onClick={() => handleVerifyLookup()}
            disabled={verifying || !verifyCodeInput}
            className="px-3 py-1.5 bg-brand-600 hover:bg-brand-500 disabled:opacity-50 text-white text-xs font-semibold rounded-lg flex items-center gap-1"
          >
            <Search className="w-3.5 h-3.5" />
            Verify
          </button>
        </div>
      </div>

      {/* Student Selector Toolbar for Faculty / Admin */}
      {isFacultyOrAbove && activeTab !== 'MARKS_WORKFLOW' && activeTab !== 'ANOMALIES' && (
        <div className="flex items-center gap-3 bg-slate-900/60 p-3 rounded-xl border border-slate-800">
          <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Select Student:</span>
          <select
            value={selectedStudentId}
            onChange={(e) => setSelectedStudentId(e.target.value)}
            className="flex-1 max-w-md px-3 py-1.5 bg-slate-950 border border-slate-800 rounded-lg text-sm text-slate-200 focus:border-brand-500"
          >
            {studentList.map((s) => (
              <option key={s.id} value={s.id}>
                {s.enrollmentNo} — {s.firstName} {s.lastName} (Sem {s.semester})
              </option>
            ))}
          </select>
        </div>
      )}

      {/* TAB 1: TRANSCRIPT */}
      {activeTab === 'TRANSCRIPT' && (
        <div className="space-y-6">
          {transcriptLoading ? (
            <div className="py-16 text-center text-slate-400">Loading academic transcript records...</div>
          ) : transcriptError ? (
            <div className="p-6 bg-rose-500/10 border border-rose-500/20 rounded-xl text-center text-rose-400">
              {transcriptError}
            </div>
          ) : !transcript ? (
            <div className="py-16 text-center text-slate-500">No transcript available.</div>
          ) : (
            <>
              {/* Student Summary Profile Banner */}
              <div className="bg-gradient-to-r from-slate-900 via-slate-900/90 to-brand-950/40 border border-slate-800 rounded-2xl p-6 shadow-xl">
                <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
                  <div>
                    <div className="flex items-center gap-3">
                      <h2 className="text-xl font-bold text-white">{transcript.studentName}</h2>
                      <span className="font-mono text-xs px-2.5 py-0.5 rounded-full bg-slate-800 text-brand-300 border border-slate-700">
                        {transcript.enrollmentNo}
                      </span>
                      <span
                        className={`text-xs px-2.5 py-0.5 rounded-full font-medium border ${standingInfo.bg} ${standingInfo.text} ${standingInfo.border}`}
                      >
                        {standingInfo.label}
                      </span>
                    </div>
                    <div className="text-sm text-slate-400 mt-1">
                      Department: <span className="text-slate-200 font-medium">{transcript.departmentName || 'Computer Science'}</span> | Current Semester: {transcript.currentSemester}
                    </div>
                  </div>

                  {/* High Level Metrics */}
                  <div className="flex flex-wrap items-center gap-4">
                    <div className="bg-slate-950/80 px-4 py-2 rounded-xl border border-slate-800 text-center">
                      <div className="text-xs text-slate-400 font-medium uppercase">Current SGPA</div>
                      <div className="text-xl font-bold text-brand-400 font-mono mt-0.5">
                        {transcript.currentSemesterGpa.toFixed(2)}
                      </div>
                    </div>
                    <div className="bg-slate-950/80 px-4 py-2 rounded-xl border border-slate-800 text-center">
                      <div className="text-xs text-slate-400 font-medium uppercase">Cumulative CGPA</div>
                      <div className="text-xl font-bold text-emerald-400 font-mono mt-0.5">
                        {transcript.cumulativeGpa.toFixed(2)}
                      </div>
                    </div>
                    <div className="bg-slate-950/80 px-4 py-2 rounded-xl border border-slate-800 text-center">
                      <div className="text-xs text-slate-400 font-medium uppercase">Total Credits</div>
                      <div className="text-xl font-bold text-slate-200 font-mono mt-0.5">
                        {transcript.totalCompletedCredits}
                      </div>
                    </div>
                    <button
                      onClick={async () => {
                        try {
                          const blob = await api.downloadTranscriptPdf(targetStudentId)
                          const url = window.URL.createObjectURL(blob)
                          const a = document.createElement('a')
                          a.href = url
                          a.download = `transcript-${transcript.enrollmentNo}.pdf`
                          document.body.appendChild(a)
                          a.click()
                          document.body.removeChild(a)
                          window.URL.revokeObjectURL(url)
                        } catch (err) {
                          console.error(err)
                        }
                      }}
                      className="px-3.5 py-2 bg-indigo-600 hover:bg-indigo-500 text-white text-xs font-bold rounded-xl flex items-center gap-1.5 transition shadow-lg shadow-indigo-600/30"
                      title="Download Official Digitally Signed PDF Transcript"
                    >
                      <span>Download PDF</span>
                    </button>
                    {isHodOrAdmin && (
                      <button
                        onClick={handleGenerateTranscript}
                        className="px-3.5 py-2 bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-bold rounded-xl flex items-center gap-1.5 transition shadow-lg shadow-emerald-600/30"
                        title="Issue new official version of transcript"
                      >
                        <History className="w-3.5 h-3.5" />
                        <span>Issue Version</span>
                      </button>
                    )}
                  </div>
                </div>

                {/* AI Academic Performance Insights Grounding */}
                {aiInsights && (
                  <div className="mt-5 pt-4 border-t border-slate-800/80 bg-brand-950/10 p-3 rounded-xl">
                    <div className="text-xs font-semibold text-brand-400 flex items-center justify-between mb-2">
                      <span className="flex items-center gap-1.5">
                        <Sparkles className="w-3.5 h-3.5" />
                        AI Academic Standing Analysis & Grounded Factors: {aiInsights.performanceLevel}
                      </span>
                      <span className="font-mono text-[11px] text-slate-400">Confidence: {(aiInsights.confidence * 100).toFixed(0)}%</span>
                    </div>
                    <p className="text-xs text-slate-300 italic mb-2">{aiInsights.summary}</p>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-3 mt-2">
                      <div className="space-y-1">
                        <span className="text-[11px] font-semibold text-slate-400 uppercase">Authoritative Factors:</span>
                        {aiInsights.factors.map((f, idx) => (
                          <div key={idx} className="text-xs text-slate-300 flex items-start gap-1.5">
                            <span className="text-brand-400 font-bold">•</span>
                            {f}
                          </div>
                        ))}
                      </div>
                      <div className="space-y-1">
                        <span className="text-[11px] font-semibold text-slate-400 uppercase">Advisory Recommendations:</span>
                        {aiInsights.recommendations.map((r, idx) => (
                          <div key={idx} className="text-xs text-slate-300 flex items-start gap-1.5">
                            <span className="text-emerald-400 font-bold">✓</span>
                            {r}
                          </div>
                        ))}
                      </div>
                    </div>
                  </div>
                )}
              </div>

              {/* Version History Table */}
              {transcriptVersions.length > 0 && (
                <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-4 shadow-sm">
                  <h3 className="text-xs font-bold text-slate-400 uppercase tracking-wider flex items-center gap-2 mb-3">
                    <History className="w-4 h-4 text-brand-400" />
                    Official Transcript Version History & Cryptographic Verification Codes
                  </h3>
                  <div className="overflow-x-auto">
                    <table className="w-full text-left text-xs text-slate-300">
                      <thead className="bg-slate-950 text-slate-400 border-b border-slate-800">
                        <tr>
                          <th className="px-3 py-2">Version</th>
                          <th className="px-3 py-2">Verification Code</th>
                          <th className="px-3 py-2">SHA-256 Hash</th>
                          <th className="px-3 py-2">Credits Earned</th>
                          <th className="px-3 py-2">CGPA</th>
                          <th className="px-3 py-2">Standing</th>
                          <th className="px-3 py-2">Status</th>
                          <th className="px-3 py-2">Issued At</th>
                          <th className="px-3 py-2 text-right">Action</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-800/40">
                        {transcriptVersions.map((v) => (
                          <tr key={v.id} className="hover:bg-slate-800/20">
                            <td className="px-3 py-2 font-bold font-mono">v{v.versionNumber}</td>
                            <td className="px-3 py-2 font-mono text-brand-400 font-medium">{v.verificationCode}</td>
                            <td className="px-3 py-2 font-mono text-[10px] text-slate-400" title={v.sha256Hash || 'N/A'}>
                              {v.sha256Hash ? `${v.sha256Hash.slice(0, 8)}...${v.sha256Hash.slice(-8)}` : '—'}
                            </td>
                            <td className="px-3 py-2 font-mono">{v.totalCreditsEarned} / {v.totalCreditsAttempted}</td>
                            <td className="px-3 py-2 font-mono font-bold text-emerald-400">{v.cgpa.toFixed(2)}</td>
                            <td className="px-3 py-2">{v.overallStanding}</td>
                            <td className="px-3 py-2">
                              {v.isOfficial && !v.isInvalidated ? (
                                <span className="px-2 py-0.5 rounded bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 font-semibold">
                                  Current Official
                                </span>
                              ) : (
                                <span className="px-2 py-0.5 rounded bg-rose-500/10 text-rose-400 border border-rose-500/20 font-semibold" title={v.invalidationReason || 'Revoked'}>
                                  Superseded / Revoked
                                </span>
                              )}
                            </td>
                            <td className="px-3 py-2 text-slate-400">
                              {new Date(v.generatedAt).toLocaleString()}
                            </td>
                            <td className="px-3 py-2 text-right">
                              <button
                                onClick={() => handleVerifyLookup(v.verificationCode)}
                                className="text-brand-400 hover:text-brand-300 font-medium underline flex items-center gap-1 ml-auto"
                              >
                                <span>Verify</span>
                                <ExternalLink className="w-3 h-3" />
                              </button>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              )}

              {/* Semesters Accordions */}
              <div className="space-y-4">
                <h3 className="text-sm font-semibold text-slate-400 uppercase tracking-wider flex items-center gap-2">
                  <Layers className="w-4 h-4 text-brand-400" />
                  Semester-Wise Academic Performance Record
                </h3>

                {transcript.semesters.length === 0 ? (
                  <div className="bg-slate-900/40 border border-slate-800 rounded-xl p-8 text-center text-slate-500">
                    No official semester results published yet.
                  </div>
                ) : (
                  transcript.semesters.map((sem) => {
                    const isExpanded = expandedSemesters[sem.academicTermId] !== false
                    const semStanding = STANDING_BADGES[sem.standing] || STANDING_BADGES.SATISFACTORY

                    return (
                      <div
                        key={sem.academicTermId}
                        className="bg-slate-900/60 border border-slate-800 rounded-xl overflow-hidden shadow-sm transition-all"
                      >
                        <div
                          onClick={() => toggleSemester(sem.academicTermId)}
                          className="px-5 py-3.5 bg-slate-950/60 flex items-center justify-between cursor-pointer hover:bg-slate-950 transition-colors border-b border-slate-800/60"
                        >
                          <div className="flex items-center gap-3">
                            <div className="w-8 h-8 rounded-lg bg-brand-500/10 border border-brand-500/20 flex items-center justify-center font-bold text-brand-400 text-sm">
                              S{sem.semester}
                            </div>
                            <div>
                              <div className="font-semibold text-white">{sem.termName}</div>
                              <div className="text-xs text-slate-400">
                                {sem.courseResults.length} courses | Earned: {sem.earnedCredits} / {sem.totalCredits} credits
                              </div>
                            </div>
                          </div>

                          <div className="flex items-center gap-6">
                            <div className="text-right">
                              <div className="text-xs text-slate-400">Term SGPA</div>
                              <div className="text-base font-bold font-mono text-brand-400">{sem.sgpa.toFixed(2)}</div>
                            </div>

                            <span
                              className={`text-xs px-2.5 py-0.5 rounded-full font-medium border ${semStanding.bg} ${semStanding.text} ${semStanding.border}`}
                            >
                              {sem.standing}
                            </span>

                            {isExpanded ? (
                              <ChevronUp className="w-4 h-4 text-slate-400" />
                            ) : (
                              <ChevronDown className="w-4 h-4 text-slate-400" />
                            )}
                          </div>
                        </div>

                        {isExpanded && (
                          <div className="overflow-x-auto">
                            <table className="w-full text-left text-sm text-slate-300">
                              <thead className="bg-slate-950/40 text-xs font-semibold text-slate-400 uppercase tracking-wider border-b border-slate-800/60">
                                <tr>
                                  <th className="px-4 py-2.5">Course</th>
                                  <th className="px-4 py-2.5 text-center">Credits</th>
                                  <th className="px-4 py-2.5 text-right">Marks Obtained</th>
                                  <th className="px-4 py-2.5 text-right">Percentage</th>
                                  <th className="px-4 py-2.5 text-center">Grade</th>
                                  <th className="px-4 py-2.5 text-center">Grade Point</th>
                                  <th className="px-4 py-2.5 text-center">Status</th>
                                </tr>
                              </thead>
                              <tbody className="divide-y divide-slate-800/40">
                                {sem.courseResults.map((c, idx) => (
                                  <tr key={idx} className="hover:bg-slate-800/20 transition-colors">
                                    <td className="px-4 py-3">
                                      <div className="font-medium text-slate-200">{c.courseName}</div>
                                      <div className="text-xs font-mono text-brand-400">{c.courseCode}</div>
                                    </td>
                                    <td className="px-4 py-3 text-center font-mono text-slate-300">{c.credits}</td>
                                    <td className="px-4 py-3 text-right font-mono text-slate-200">
                                      {c.marksObtained !== null && c.marksObtained !== undefined
                                        ? `${c.marksObtained} / ${c.maxMarks}`
                                        : '—'}
                                    </td>
                                    <td className="px-4 py-3 text-right font-mono text-slate-300">
                                      {c.percentage !== null && c.percentage !== undefined
                                        ? `${c.percentage.toFixed(1)}%`
                                        : '—'}
                                    </td>
                                    <td className="px-4 py-3 text-center font-bold font-mono text-slate-200">
                                      {c.grade || '—'}
                                    </td>
                                    <td className="px-4 py-3 text-center font-mono text-slate-300">
                                      {c.gradePoint !== null && c.gradePoint !== undefined
                                        ? c.gradePoint.toFixed(1)
                                        : '—'}
                                    </td>
                                    <td className="px-4 py-3 text-center">
                                      <span
                                        className={`px-2 py-0.5 rounded text-xs font-semibold ${
                                          c.resultStatus === 'PASS'
                                            ? 'bg-emerald-500/10 text-emerald-400'
                                            : c.resultStatus === 'FAIL'
                                            ? 'bg-rose-500/10 text-rose-400'
                                            : 'bg-slate-800 text-slate-400'
                                        }`}
                                      >
                                        {c.resultStatus}
                                      </span>
                                    </td>
                                  </tr>
                                ))}
                              </tbody>
                            </table>
                          </div>
                        )}
                      </div>
                    )
                  })
                )}
              </div>
            </>
          )}
        </div>
      )}

      {/* TAB 2: PROGRESSION TIMELINE */}
      {activeTab === 'PROGRESSION' && (
        <div className="space-y-6">
          <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-6">
            <h2 className="text-lg font-bold text-white flex items-center gap-2 mb-2">
              <Layers className="w-5 h-5 text-brand-400" />
              Academic Progression & Credit Advancement Standing
            </h2>
            <p className="text-xs text-slate-400 mb-6">
              Deterministic academic rule evaluation based on cumulative credits earned, active backlog courses, and required progression prerequisites.
            </p>

            {progressionList.length === 0 ? (
              <div className="py-12 text-center text-slate-500">
                No evaluated progression records found for this student.
              </div>
            ) : (
              <div className="space-y-4">
                {progressionList.map((p) => {
                  const badge = PROGRESSION_BADGES[p.progressionStatus] || PROGRESSION_BADGES.ELIGIBLE
                  const progressPct = Math.min(100, Math.round((p.totalEarnedCredits / (p.requiredCredits || 1)) * 100))

                  return (
                    <div key={p.id} className="bg-slate-950/80 border border-slate-800 rounded-xl p-5 shadow-sm">
                      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-slate-800/80 pb-4">
                        <div>
                          <div className="flex items-center gap-2">
                            <span className="text-base font-bold text-white">Semester {p.currentSemester}</span>
                            <span className="text-xs text-slate-400">({p.academicTermName || 'Academic Term'})</span>
                            <span className={`text-xs px-2.5 py-0.5 rounded-full font-semibold border ${badge.bg} ${badge.text} ${badge.border}`}>
                              {badge.label}
                            </span>
                          </div>
                          <div className="text-xs text-slate-400 mt-1">{p.remarks}</div>
                        </div>

                        <div className="flex items-center gap-4">
                          <div className="text-right">
                            <div className="text-[11px] text-slate-500 uppercase">CGPA</div>
                            <div className="text-lg font-bold font-mono text-emerald-400">{p.cumulativeCgpa.toFixed(2)}</div>
                          </div>
                          <div className="text-right">
                            <div className="text-[11px] text-slate-500 uppercase">Active Backlogs</div>
                            <div className={`text-lg font-bold font-mono ${p.activeBacklogsCount > 0 ? 'text-rose-400' : 'text-slate-300'}`}>
                              {p.activeBacklogsCount}
                            </div>
                          </div>
                        </div>
                      </div>

                      {/* Credit Meter */}
                      <div className="mt-4">
                        <div className="flex items-center justify-between text-xs text-slate-400 mb-1.5">
                          <span>Earned Credits: <strong className="text-slate-200">{p.totalEarnedCredits}</strong> / {p.requiredCredits}</span>
                          <span className="font-mono">{progressPct}%</span>
                        </div>
                        <div className="w-full h-2.5 bg-slate-900 rounded-full overflow-hidden border border-slate-800">
                          <div
                            className={`h-full rounded-full transition-all ${progressPct >= 100 ? 'bg-emerald-500' : progressPct >= 75 ? 'bg-brand-500' : 'bg-amber-500'}`}
                            style={{ width: `${progressPct}%` }}
                          />
                        </div>
                      </div>
                    </div>
                  )
                })}
              </div>
            )}
          </div>
        </div>
      )}

      {/* TAB 3: MARKS & RESULT WORKFLOW PORTAL */}
      {activeTab === 'MARKS_WORKFLOW' && isFacultyOrAbove && (
        <div className="space-y-6">
          <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-6">
            <h2 className="text-lg font-bold text-white flex items-center gap-2 mb-2">
              <Send className="w-5 h-5 text-brand-400" />
              Examination Results Lifecycle & Governance Workflow
            </h2>
            <p className="text-xs text-slate-400 mb-6">
              Workflow state machine: DRAFT → CALCULATED → SUBMITTED → UNDER_REVIEW → APPROVED → PUBLISHED → LOCKED.
            </p>

            {/* Exam Selector */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4 bg-slate-950 p-4 rounded-xl border border-slate-800 mb-6">
              <div>
                <label className="text-xs font-semibold text-slate-400 uppercase tracking-wider block mb-1">Target Exam:</label>
                <select
                  value={selectedExamId}
                  onChange={(e) => setSelectedExamId(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-900 border border-slate-800 rounded-lg text-sm text-slate-200 focus:border-brand-500"
                >
                  {exams.map((e) => (
                    <option key={e.id} value={e.id}>
                      {e.courseCode} — {e.title} ({e.status})
                    </option>
                  ))}
                </select>
              </div>

              {selectedExam && (
                <div className="flex items-center justify-between border border-slate-800/80 bg-slate-900/50 p-3 rounded-lg">
                  <div>
                    <div className="text-xs text-slate-400">Current Lifecycle Status</div>
                    <div className="text-base font-bold font-mono text-brand-400">{selectedExam.status}</div>
                    <div className="text-xs text-slate-500">Max Marks: {selectedExam.maxMarks} | Pass: {selectedExam.passingMarks}</div>
                  </div>
                  {selectedExam.status === 'LOCKED' && (
                    <div className="flex items-center gap-1.5 px-3 py-1 bg-rose-500/10 text-rose-400 border border-rose-500/30 rounded-lg text-xs font-bold">
                      <Lock className="w-4 h-4" />
                      LOCKED (Immutable)
                    </div>
                  )}
                </div>
              )}
            </div>

            {/* Action Buttons */}
            {selectedExam && (
              <div className="space-y-4">
                <div className="flex flex-wrap items-center gap-3">
                  <button
                    onClick={() => handleWorkflowAction('CALCULATE')}
                    disabled={
                      workflowActionLoading ||
                      selectedExam.status === 'LOCKED' ||
                      selectedExam.status === 'APPROVED' ||
                      selectedExam.status === 'PUBLISHED'
                    }
                    className="px-4 py-2 bg-slate-800 hover:bg-slate-700 disabled:opacity-40 disabled:cursor-not-allowed text-white text-xs font-semibold rounded-lg border border-slate-700 flex items-center gap-1.5"
                  >
                    1. Calculate Deterministic Results
                  </button>
                  <button
                    onClick={() => handleWorkflowAction('SUBMIT')}
                    disabled={workflowActionLoading || selectedExam.status !== 'CALCULATED'}
                    className="px-4 py-2 bg-brand-600 hover:bg-brand-500 disabled:opacity-40 disabled:cursor-not-allowed text-white text-xs font-semibold rounded-lg flex items-center gap-1.5"
                  >
                    2. Submit for HOD Review
                  </button>
                  {isHodOrAdmin && (
                    <>
                      <button
                        onClick={() => handleWorkflowAction('APPROVE')}
                        disabled={
                          workflowActionLoading ||
                          (selectedExam.status !== 'SUBMITTED' && selectedExam.status !== 'UNDER_REVIEW')
                        }
                        className="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 disabled:opacity-40 disabled:cursor-not-allowed text-white text-xs font-semibold rounded-lg flex items-center gap-1.5"
                      >
                        3. Approve Results
                      </button>
                      <button
                        onClick={() => handleWorkflowAction('PUBLISH')}
                        disabled={workflowActionLoading || selectedExam.status !== 'APPROVED'}
                        className="px-4 py-2 bg-emerald-600 hover:bg-emerald-500 disabled:opacity-40 disabled:cursor-not-allowed text-white text-xs font-semibold rounded-lg flex items-center gap-1.5"
                      >
                        4. Publish & Broadcast
                      </button>
                      <button
                        onClick={() => handleWorkflowAction('LOCK')}
                        disabled={workflowActionLoading || selectedExam.status !== 'PUBLISHED'}
                        className="px-4 py-2 bg-rose-700 hover:bg-rose-600 disabled:opacity-40 disabled:cursor-not-allowed text-white text-xs font-semibold rounded-lg flex items-center gap-1.5"
                      >
                        <Lock className="w-3.5 h-3.5" />
                        5. Permanently Lock
                      </button>
                    </>
                  )}
                </div>

                {workflowMessage && (
                  <div className="p-3 bg-slate-950 border border-slate-800 rounded-lg text-xs font-mono text-brand-300">
                    {workflowMessage}
                  </div>
                )}
              </div>
            )}
          </div>
        </div>
      )}

      {/* TAB 4: ACADEMIC ANOMALIES QUEUE */}
      {activeTab === 'ANOMALIES' && isFacultyOrAbove && (
        <div className="space-y-6">
          <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-6">
            <h2 className="text-lg font-bold text-white flex items-center gap-2 mb-2">
              <AlertTriangle className="w-5 h-5 text-amber-400" />
              Academic Results Anomaly & Quality Audit Queue
            </h2>
            <p className="text-xs text-slate-400 mb-6">
              Deterministic pattern checks (&gt;40% failure, &gt;85% average, score concentration) paired with neutral AI confidence scoring.
            </p>

            {anomalies.length === 0 ? (
              <div className="py-12 text-center text-slate-500">
                <CheckCircle2 className="w-8 h-8 text-emerald-400 mx-auto mb-2" />
                No statistical academic anomalies currently detected.
              </div>
            ) : (
              <div className="space-y-4">
                {anomalies.map((a) => (
                  <div key={a.id} className="bg-slate-950 border border-slate-800 rounded-xl p-5 shadow-sm">
                    <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 border-b border-slate-800/60 pb-3 mb-3">
                      <div>
                        <div className="flex items-center gap-2">
                          <span className="font-mono text-xs px-2 py-0.5 rounded bg-amber-500/10 text-amber-400 border border-amber-500/20 font-bold">
                            {a.anomalyType}
                          </span>
                          <span className="text-sm font-semibold text-white">{a.courseCode} — {a.courseName}</span>
                          <span className="text-xs text-slate-400">({a.affectedCount} students affected)</span>
                        </div>
                      </div>
                      <div className="flex items-center gap-3">
                        <span className="text-xs font-mono text-brand-400">Confidence: {(a.confidenceScore * 100).toFixed(0)}%</span>
                        <span className="text-xs px-2 py-0.5 rounded bg-slate-800 text-slate-300 font-semibold">{a.status}</span>
                        {isHodOrAdmin && a.status !== 'RESOLVED' && (
                          <button
                            onClick={async () => {
                              const notes = prompt('Enter resolution verification notes:')
                              if (notes !== null) {
                                await assessmentApi.resolveAnomaly(a.id, notes)
                                const updated = await assessmentApi.getAnomalies()
                                setAnomalies(updated)
                              }
                            }}
                            className="px-3 py-1 bg-emerald-600 hover:bg-emerald-500 text-white text-xs font-semibold rounded-lg"
                          >
                            Resolve
                          </button>
                        )}
                      </div>
                    </div>

                    <div className="text-xs text-slate-300 space-y-1.5">
                      <div><strong className="text-slate-400">AI Explanation:</strong> {a.aiExplanation || 'Statistical pattern detected during cohort calculation.'}</div>
                      <div><strong className="text-slate-400">Advisory Recommendation:</strong> {a.aiRecommendation || 'Administrative review recommended prior to result publication.'}</div>
                      {a.resolutionNotes && (
                        <div className="pt-2 text-emerald-400 font-mono text-[11px]">
                          <strong>Resolution Notes:</strong> {a.resolutionNotes} (by {a.resolvedByName || 'Admin'})
                        </div>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* TAB 5: RISK DASHBOARD (Phase 10.5.1 Foundation) */}
      {activeTab === 'RISK_DASHBOARD' && (
        <div className="space-y-6">
          {/* Institutional Risk Summary (Faculty / HOD / Admin) */}
          {isFacultyOrAbove && riskSummary && (
            <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-3">
              <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-4">
                <div className="text-xs text-slate-400 font-medium">Total Evaluated</div>
                <div className="text-xl font-bold text-white mt-1">{riskSummary.totalAssessedStudents}</div>
                <div className="text-[11px] text-slate-500 mt-0.5">Policy {riskSummary.activePolicyVersion}</div>
              </div>
              <div className="bg-emerald-500/10 border border-emerald-500/20 rounded-xl p-4">
                <div className="text-xs text-emerald-400 font-medium">Low Risk</div>
                <div className="text-xl font-bold text-emerald-300 mt-1">{riskSummary.lowRiskCount}</div>
                <div className="text-[11px] text-emerald-500/70 mt-0.5">&lt; 25 pts</div>
              </div>
              <div className="bg-amber-500/10 border border-amber-500/20 rounded-xl p-4">
                <div className="text-xs text-amber-400 font-medium">Moderate Risk</div>
                <div className="text-xl font-bold text-amber-300 mt-1">{riskSummary.moderateRiskCount}</div>
                <div className="text-[11px] text-amber-500/70 mt-0.5">25–50 pts</div>
              </div>
              <div className="bg-orange-500/10 border border-orange-500/20 rounded-xl p-4">
                <div className="text-xs text-orange-400 font-medium">High Risk</div>
                <div className="text-xl font-bold text-orange-300 mt-1">{riskSummary.highRiskCount}</div>
                <div className="text-[11px] text-orange-500/70 mt-0.5">50–75 pts</div>
              </div>
              <div className="bg-rose-500/10 border border-rose-500/20 rounded-xl p-4">
                <div className="text-xs text-rose-400 font-medium">Critical Risk</div>
                <div className="text-xl font-bold text-rose-300 mt-1">{riskSummary.criticalRiskCount}</div>
                <div className="text-[11px] text-rose-500/70 mt-0.5">&ge; 75 pts</div>
              </div>
              <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-4">
                <div className="text-xs text-slate-400 font-medium">Cohort Average</div>
                <div className="text-xl font-bold text-slate-200 mt-1">{riskSummary.averageRiskScore.toFixed(1)}</div>
                <div className="text-[11px] text-slate-500 mt-0.5">Scale 0–100</div>
              </div>
            </div>
          )}

          {/* Student Risk Intelligence Foundation Card */}
          <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-6 space-y-6">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-b border-slate-800/80 pb-4">
              <div>
                <div className="flex items-center gap-2">
                  <ShieldAlert className="w-5 h-5 text-brand-400" />
                  <h3 className="text-base font-bold text-white">
                    Deterministic Academic Risk Assessment
                  </h3>
                  {currentRiskAssessment && (
                    <span className="text-xs font-mono px-2 py-0.5 rounded bg-slate-800 text-slate-300">
                      Policy {currentRiskAssessment.policyVersion}
                    </span>
                  )}
                </div>
                <p className="text-xs text-slate-400 mt-1">
                  100% deterministic, explainable, and versioned risk calculation based on authoritative Phase 10.4 records.
                </p>
              </div>

              {isFacultyOrAbove && targetStudentId && (
                <button
                  onClick={handleCalculateRisk}
                  disabled={evaluatingRisk}
                  className="px-4 py-2 bg-brand-600 hover:bg-brand-500 disabled:opacity-50 text-white text-xs font-semibold rounded-lg flex items-center gap-2 transition"
                >
                  {evaluatingRisk ? 'Calculating Risk...' : 'Recalculate Deterministic Risk'}
                </button>
              )}
            </div>

            {currentRiskAssessment ? (
              <div className="space-y-6">
                {/* Score & Level Banner */}
                <div className="grid grid-cols-1 md:grid-cols-3 gap-4 bg-slate-950/80 border border-slate-800 rounded-xl p-5">
                  <div>
                    <div className="text-xs text-slate-400 font-medium">Risk Standing</div>
                    <div className="mt-1 flex items-center gap-2">
                      <span
                        className={`px-3 py-1 rounded-full text-xs font-bold border ${
                          RISK_LEVEL_BADGES[currentRiskAssessment.riskLevel]?.bg || 'bg-slate-800'
                        } ${
                          RISK_LEVEL_BADGES[currentRiskAssessment.riskLevel]?.text || 'text-slate-200'
                        } ${
                          RISK_LEVEL_BADGES[currentRiskAssessment.riskLevel]?.border || 'border-slate-700'
                        }`}
                      >
                        {RISK_LEVEL_BADGES[currentRiskAssessment.riskLevel]?.label || currentRiskAssessment.riskLevel}
                      </span>
                    </div>
                  </div>

                  <div>
                    <div className="text-xs text-slate-400 font-medium">Deterministic Risk Score</div>
                    <div className="mt-1 flex items-baseline gap-2">
                      <span className="text-2xl font-bold font-mono text-white">
                        {currentRiskAssessment.riskScore.toFixed(1)}
                      </span>
                      <span className="text-xs text-slate-500 font-mono">/ 100.0</span>
                    </div>
                    <div className="w-full bg-slate-800 h-2 rounded-full mt-2 overflow-hidden">
                      <div
                        className={`h-full ${
                          RISK_LEVEL_BADGES[currentRiskAssessment.riskLevel]?.meterColor || 'bg-brand-500'
                        }`}
                        style={{ width: `${Math.min(100, Math.max(5, currentRiskAssessment.riskScore))}%` }}
                      />
                    </div>
                  </div>

                  <div>
                    <div className="text-xs text-slate-400 font-medium">Historical Trajectory</div>
                    <div className="mt-1 flex items-center gap-2">
                      <span className="text-xs font-semibold px-2 py-0.5 rounded bg-slate-800 text-slate-300">
                        {currentRiskAssessment.trend}
                      </span>
                      {currentRiskAssessment.previousScore !== undefined && currentRiskAssessment.previousScore !== null && (
                        <span className="text-xs font-mono text-slate-400">
                          (Prev: {currentRiskAssessment.previousScore.toFixed(1)}
                          {currentRiskAssessment.scoreDelta !== undefined && currentRiskAssessment.scoreDelta !== null && (
                            <span className={currentRiskAssessment.scoreDelta < 0 ? ' text-emerald-400' : ' text-rose-400'}>
                              {' '}{currentRiskAssessment.scoreDelta > 0 ? `+${currentRiskAssessment.scoreDelta.toFixed(1)}` : currentRiskAssessment.scoreDelta.toFixed(1)}
                            </span>
                          )})
                        </span>
                      )}
                    </div>
                    <div className="text-[11px] text-slate-500 mt-1">
                      Assessed: {new Date(currentRiskAssessment.assessedAt).toLocaleDateString()}
                    </div>
                  </div>
                </div>

                {/* Factor Evidence Breakdown */}
                <div>
                  <h4 className="text-xs font-semibold text-slate-300 uppercase tracking-wider mb-3">
                    Explainable Risk Factor Evidence (Contributing Points)
                  </h4>
                  <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3">
                    {currentRiskAssessment.factorEvidences.map((ev) => (
                      <div
                        key={ev.id || ev.factorType}
                        className="bg-slate-950/60 border border-slate-800 rounded-xl p-4 space-y-2 flex flex-col justify-between"
                      >
                        <div>
                          <div className="flex items-center justify-between gap-2">
                            <span className="text-xs font-semibold text-white">{ev.factorName}</span>
                            <span
                              className={`text-[10px] font-bold px-1.5 py-0.5 rounded ${
                                ev.severity === 'CRITICAL'
                                  ? 'bg-rose-500/10 text-rose-400 border border-rose-500/20'
                                  : ev.severity === 'HIGH'
                                  ? 'bg-orange-500/10 text-orange-400 border border-orange-500/20'
                                  : ev.severity === 'MODERATE'
                                  ? 'bg-amber-500/10 text-amber-400 border border-amber-500/20'
                                  : 'bg-slate-800 text-slate-400'
                              }`}
                            >
                              {ev.severity}
                            </span>
                          </div>
                          <div className="text-xs text-slate-400 font-mono mt-1">
                            Observed: <span className="text-slate-200">{ev.observedValue}</span>
                          </div>
                          <p className="text-xs text-slate-400 mt-2 leading-relaxed">{ev.reason}</p>
                        </div>
                        <div className="pt-2 border-t border-slate-800/60 flex items-center justify-between text-xs">
                          <span className="text-slate-500">Contribution:</span>
                          <span className="font-mono font-bold text-brand-300">
                            +{ev.pointsContributed.toFixed(1)} / {ev.maxPossiblePoints.toFixed(1)} pts
                          </span>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            ) : (
              <div className="bg-slate-950 border border-slate-800 rounded-xl p-8 text-center text-slate-400">
                <p className="text-sm">No authoritative risk assessment snapshot recorded for this student yet.</p>
                {isFacultyOrAbove && (
                  <button
                    onClick={handleCalculateRisk}
                    disabled={evaluatingRisk}
                    className="mt-3 px-4 py-2 bg-brand-600 hover:bg-brand-500 text-white text-xs font-semibold rounded-lg inline-flex items-center gap-2"
                  >
                    Run Initial Deterministic Assessment
                  </button>
                )}
              </div>
            )}
          </div>

          {/* Cohort Threshold Inspection (Faculty / HOD / Admin) */}
          <div className="flex flex-col sm:flex-row items-center gap-3 bg-slate-900/60 p-3 rounded-xl border border-slate-800">
            <div className="flex-1 text-sm font-semibold text-slate-300 flex items-center gap-2">
              <ShieldAlert className="w-4 h-4 text-rose-400" />
              Institutional Cohort Filter & Academic Standing Overview
            </div>

            <div className="flex items-center gap-2">
              <label className="text-xs text-slate-400">CGPA Threshold:</label>
              <select
                value={riskThreshold}
                onChange={(e) => setRiskThreshold(Number(e.target.value))}
                className="px-3 py-1.5 bg-slate-950 border border-slate-800 rounded-lg text-xs text-slate-200"
              >
                <option value={6.0}>&lt; 6.0 (At Risk)</option>
                <option value={5.5}>&lt; 5.5 (High Risk)</option>
                <option value={5.0}>&lt; 5.0 (Probation)</option>
                <option value={4.0}>&lt; 4.0 (Critical)</option>
              </select>
            </div>

            <select
              value={selectedTermId}
              onChange={(e) => setSelectedTermId(e.target.value)}
              className="w-48 px-3 py-1.5 bg-slate-950 border border-slate-800 rounded-lg text-xs text-slate-200"
            >
              <option value="">All Academic Terms</option>
              {terms.map((t) => (
                <option key={t.id} value={t.id}>
                  {t.termName}
                </option>
              ))}
            </select>
          </div>

          {riskLoading ? (
            <div className="py-16 text-center text-slate-400">Running academic risk detection...</div>
          ) : riskError ? (
            <div className="p-6 bg-rose-500/10 border border-rose-500/20 rounded-xl text-center text-rose-400">
              {riskError}
            </div>
          ) : riskStudents.length === 0 ? (
            <div className="bg-slate-900/40 border border-slate-800 rounded-xl p-12 text-center text-slate-400">
              <CheckCircle2 className="w-8 h-8 text-emerald-400 mx-auto mb-2" />
              No students found at academic risk below CGPA {riskThreshold}.
            </div>
          ) : (
            <div className="bg-slate-900/60 border border-slate-800 rounded-xl overflow-hidden shadow-sm">
              <table className="w-full text-left text-sm text-slate-300">
                <thead className="bg-slate-950 text-xs font-semibold text-slate-400 uppercase tracking-wider border-b border-slate-800">
                  <tr>
                    <th className="px-4 py-3">Student Name</th>
                    <th className="px-4 py-3">Enrollment No</th>
                    <th className="px-4 py-3">Dept & Sem</th>
                    <th className="px-4 py-3 text-right">CGPA</th>
                    <th className="px-4 py-3 text-center">Backlogs</th>
                    <th className="px-4 py-3 text-right">Attendance</th>
                    <th className="px-4 py-3">Academic Standing</th>
                    <th className="px-4 py-3">Risk Diagnostic Reasons</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800/50">
                  {riskStudents.map((s) => (
                    <tr key={s.studentId} className="hover:bg-slate-800/20">
                      <td className="px-4 py-3 font-medium text-white">{s.studentName}</td>
                      <td className="px-4 py-3 font-mono text-xs text-brand-300">{s.enrollmentNo}</td>
                      <td className="px-4 py-3 text-xs">{s.departmentName} (Sem {s.semester})</td>
                      <td className="px-4 py-3 text-right font-mono font-bold text-rose-400">{s.cumulativeGpa.toFixed(2)}</td>
                      <td className="px-4 py-3 text-center font-mono">{s.failedCoursesCount}</td>
                      <td className="px-4 py-3 text-right font-mono">{s.attendancePercentage !== undefined && s.attendancePercentage !== null ? `${s.attendancePercentage.toFixed(1)}%` : '—'}</td>
                      <td className="px-4 py-3">
                        <span className="px-2 py-0.5 rounded text-xs font-semibold bg-rose-500/10 text-rose-400 border border-rose-500/20">
                          {s.standing}
                        </span>
                      </td>
                      <td className="px-4 py-3 text-xs text-slate-400">
                        {s.riskFactors?.join(', ') || 'Low CGPA threshold breach'}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {/* TAB 5: CLOSED-LOOP ACADEMIC INTERVENTIONS & CASE MANAGEMENT */}
      {activeTab === 'INTERVENTIONS' && (
        <CaseManagementCenter />
      )}



      {/* Public Transcript Verification Modal */}
      {showVerifyModal && verificationResult && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-slate-900 border border-slate-800 rounded-2xl max-w-lg w-full p-6 shadow-2xl space-y-4">
            <div className="flex items-center justify-between border-b border-slate-800 pb-3">
              <div className="flex items-center gap-2">
                <QrCode className="w-5 h-5 text-brand-400" />
                <h3 className="text-base font-bold text-white">University Official Transcript Verification</h3>
              </div>
              <button
                onClick={() => setShowVerifyModal(false)}
                className="text-slate-400 hover:text-white text-sm font-semibold"
              >
                ✕
              </button>
            </div>

            <div className="p-4 rounded-xl border text-center font-mono">
              <div className="text-xs text-slate-400 mb-1">Verification Code Token:</div>
              <div className="text-base font-bold text-brand-400">{verificationResult.verificationCode}</div>
              <div className="mt-2">
                {verificationResult.verificationStatus === 'VERIFIED_VALID' ? (
                  <span className="px-3 py-1 rounded-full text-xs font-bold bg-emerald-500/20 text-emerald-300 border border-emerald-500/30">
                    ✓ AUTHENTIC & VALID OFFICIAL RECORD
                  </span>
                ) : verificationResult.verificationStatus === 'REVOKED_INVALIDATED' ? (
                  <span className="px-3 py-1 rounded-full text-xs font-bold bg-amber-500/20 text-amber-300 border border-amber-500/30">
                    ⚠ SUPERSEDED / REVOKED VERSION
                  </span>
                ) : (
                  <span className="px-3 py-1 rounded-full text-xs font-bold bg-rose-500/20 text-rose-300 border border-rose-500/30">
                    ✕ UNRECOGNIZED / INVALID TOKEN
                  </span>
                )}
              </div>
            </div>

            {verificationResult.verificationStatus !== 'NOT_FOUND' && (
              <div className="space-y-2 text-xs text-slate-300 bg-slate-950 p-4 rounded-xl border border-slate-800">
                <div className="flex justify-between">
                  <span className="text-slate-400">Student Name:</span>
                  <span className="font-semibold text-white">{verificationResult.studentName}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-400">Enrollment No:</span>
                  <span className="font-mono">{verificationResult.enrollmentNo}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-400">Academic Program:</span>
                  <span>{verificationResult.programName}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-400">Total Credits Earned:</span>
                  <span className="font-mono">{verificationResult.totalCreditsEarned}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-400">Cumulative CGPA:</span>
                  <span className="font-mono font-bold text-emerald-400">{verificationResult.cgpa?.toFixed(2)}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-400">Overall Standing:</span>
                  <span>{verificationResult.overallStanding}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-slate-400">Transcript Version:</span>
                  <span className="font-mono">v{verificationResult.versionNumber}</span>
                </div>
                {verificationResult.sha256Hash && (
                  <div className="flex flex-col gap-1 pt-1 border-t border-slate-800">
                    <span className="text-slate-400">SHA-256 Digest:</span>
                    <span className="font-mono text-[10px] text-brand-300 break-all bg-slate-900 p-1.5 rounded border border-slate-800">
                      {verificationResult.sha256Hash}
                    </span>
                  </div>
                )}
                {verificationResult.invalidationReason && (
                  <div className="pt-2 text-amber-400">
                    <strong>Revocation Rationale:</strong> {verificationResult.invalidationReason}
                  </div>
                )}
              </div>
            )}

            <button
              onClick={() => setShowVerifyModal(false)}
              className="w-full py-2 bg-slate-800 hover:bg-slate-700 text-white text-xs font-bold rounded-xl"
            >
              Close Verification
            </button>
          </div>
        </div>
      )}
    </div>
  )
})
