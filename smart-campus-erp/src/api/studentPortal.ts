import { api, type StudentDTO } from './client'

export interface FocusItem {
  id: string
  title: string
  category: 'ATTENDANCE' | 'ACADEMIC' | 'FINANCE' | 'DOCUMENT' | 'CAREER'
  urgency: 'HIGH' | 'MEDIUM' | 'LOW'
  actionPrompt: string
}

export interface StudySlotSuggestion {
  dayOfWeek: string
  timeRange: string
  rationale: string
  recommendedFocus: string
}

export interface StudentDashboardOverview {
  studentName: string
  enrollmentNo: string
  department: string
  currentSemester: number | null
  cgpa: number | null
  latestSgpa: number | null
  attendancePercentage: number | null
  completedCredits: number | null
  requiredCredits: number | null
  activeBacklogs: number
  feeDueAmount: number | null
  daysUntilFeeDue: number | null
  expiringDocumentsCount: number
  focusItems: string[]
  studySlotSuggestions: StudySlotSuggestion[]
}

interface StudentDashboardBackendResponse {
  student: {
    fullName: string
    enrollmentNo: string
    departmentName: string
    semester: number | null
  }
  currentCgpa: number | null
  latestSgpa: number | null
  overallAttendancePercentage: number | null
  activeBacklogsCount: number
  creditProgress: {
    completedCredits: number
    graduationRequirementCredits: number | null
  } | null
  upcomingStudySlots: Array<{
    dayOfWeek: string
    timeWindow: string
    recommendedCourseName: string
    reason: string
  }>
  documentsNeedingAttention: unknown[]
  feeStatus: { amountDue: number; daysUntilDue: number | null } | null
  focusItems: string[]
}

export interface CourseAttendanceMargin {
  courseCode: string
  courseName: string
  totalSessions?: number | null
  conductedClasses?: number | null
  attendedSessions?: number | null
  attendedClasses?: number | null
  attendancePercentage: number | null
  marginClassesCanMiss?: number | null
  absencesAllowedBeforeIneligible?: number | null
  recoveryClassesNeeded?: number
  isBelowThreshold?: boolean | null
  status?: 'SAFE' | 'BORDERLINE' | 'CRITICAL' | 'UNAVAILABLE'
  message?: string
}

export interface AttendanceBreakdown {
  overallAttendance: number | null
  minimumThreshold: number
  status: 'SAFE' | 'BORDERLINE' | 'CRITICAL' | 'UNAVAILABLE'
  courseMargins: CourseAttendanceMargin[]
}

export interface AnonymousAttendanceBenchmark {
  studentAttendance: number | null
  cohortAverageAttendance: number | null
  differencePercentagePoints: number | null
  cohortSize: number
  isCohortSufficient: boolean
  benchmarkLabel: string
}

export interface AnonymousCgpaBenchmark {
  studentCgpa: number
  cohortPercentileRank: number | null
  cohortSize: number
  isCohortSufficient: boolean
  benchmarkLabel: string
}

export interface CreditCompletionProgress {
  completedCredits: number
  registeredCredits: number
  graduationRequirementCredits: number | null
  remainingCredits: number | null
  completionPercentage: number | null
  projectedGraduationSemester: string
  status: string
}

export interface ExamResultItem {
  courseCode: string
  courseName: string
  credits: number
  marksObtained: number
  maxMarks: number
  percentage: number
  grade: string
  gradePoint: number
  resultStatus: string
  attemptNumber: number
  attemptType: string
  attemptFlag: string | null
  isClearedBacklog: boolean
  isGradeImprovement: boolean
}

export interface SemesterResultsGroup {
  semesterNumber: number
  termName: string
  sgpa: number
  totalCredits: number
  results: ExamResultItem[]
}

export interface StudentResultsSummary {
  studentName: string
  enrollmentNo: string
  cumulativeGpa: number
  completedCredits: number
  activeBacklogs: number
  clearedBacklogs: number
  improvementAttempts: number
  resultsBySemester: SemesterResultsGroup[]
}

export interface CourseSimulationOption {
  courseCode: string
  courseName: string
  officialCredits: number
}

export interface StudentCourse {
  id: string
  code: string
  name: string
  description: string | null
  credits: number | null
  semesterOffered: number | null
}

export interface StudentTimetableEntry {
  id: string
  termName: string | null
  sectionName: string | null
  courseCode: string | null
  courseName: string | null
  facultyName: string | null
  roomNumber: string | null
  building: string | null
  dayOfWeek: string
  startTime: string
  endTime: string
}

export interface CourseSimulationInput {
  courseCode: string
  expectedMarks: number
}

export interface CourseSimulationBreakdown {
  courseCode: string
  courseName: string
  officialCredits: number
  appliedCredits: number
  expectedMarks: number
  projectedGrade: string
  isPassing: boolean
  gradePoint: number
  weightedPoints: number
}

export interface GpaSimulationResponse {
  currentCgpa: number
  projectedSgpa: number
  projectedCgpa: number
  cgpaDelta: number
  previousCredits: number
  projectedSemesterCredits: number
  totalProjectedCredits: number
  subjectBreakdown: CourseSimulationBreakdown[]
}

export interface ExplainableRisk {
  riskScore: number | null
  riskLevel: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL' | 'UNASSESSED'
  trajectory: string
  factorExplanations: string[]
  disclaimer: string
}

export interface StudentCareerReadiness {
  studentName: string
  enrollmentNo: string
  cumulativeGpa: number
  attendancePercentage: number
  completedCredits: number
  activeBacklogs: number
  placementReadinessScore: number
  cohortPercentileRank: number | null
  isCohortSufficient: boolean
  readinessCategory: string
  eligibleDrivesCount: number
  activeApplicationsCount: number
}

export interface StudentDocumentItem {
  id: string
  documentType: string
  title: string
  verificationStatus: string
  expiryDate: string | null
  daysUntilExpiry: number | null
  expiryStatus: 'VALID' | 'EXPIRING_SOON' | 'EXPIRED' | 'NOT_APPLICABLE'
  createdAt: string
}

export interface StudentInterventionRecord {
  id: string
  title: string | null
  interventionType: string
  notes: string | null
  facultyName: string | null
  status: string | null
  dueDate: string | null
}

export interface StudentInterventionOutcomeStats {
  interventionType: string
  improvementRatePercentage: number | null
  averageScoreDeltaPercentage: number | null
  sampleSize: number
  status: string
  message: string
}

export interface StudentAiResponse {
  answer: string
  citations: string[]
  isGrounded: boolean
}

export const studentPortalApi = {
  getDashboardOverview: async () => {
    const response = await api.get<StudentDashboardBackendResponse>('/student/dashboard')
    return {
      studentName: response.student?.fullName ?? '',
      enrollmentNo: response.student?.enrollmentNo ?? '',
      department: response.student?.departmentName ?? '',
      currentSemester: response.student?.semester ?? null,
      cgpa: response.currentCgpa,
      latestSgpa: response.latestSgpa,
      attendancePercentage: response.overallAttendancePercentage,
      completedCredits: response.creditProgress?.completedCredits ?? null,
      requiredCredits: response.creditProgress?.graduationRequirementCredits ?? null,
      activeBacklogs: response.activeBacklogsCount,
      feeDueAmount: response.feeStatus?.amountDue ?? null,
      daysUntilFeeDue: response.feeStatus?.daysUntilDue ?? null,
      expiringDocumentsCount: response.documentsNeedingAttention?.length ?? 0,
      focusItems: response.focusItems ?? [],
      studySlotSuggestions: (response.upcomingStudySlots ?? []).map((slot) => ({
        dayOfWeek: slot.dayOfWeek,
        timeRange: slot.timeWindow,
        rationale: slot.reason,
        recommendedFocus: slot.recommendedCourseName,
      })),
    } satisfies StudentDashboardOverview
  },

  getResultsSummary: () =>
    api.get<StudentResultsSummary>('/student/results'),

  getCreditProgress: () =>
    api.get<CreditCompletionProgress>('/student/progress'),

  getExplainableRisk: () =>
    api.get<ExplainableRisk>('/student/risk'),

  getAttendanceBreakdown: () =>
    api.get<AttendanceBreakdown>('/student/attendance'),

  getAttendanceMargins: () =>
    api.get<CourseAttendanceMargin[]>('/student/attendance/margins'),

  getAttendanceBenchmarks: async () => {
    const response = await api.get<{
      studentAttendancePercentage: number | null
      sectionAveragePercentage: number | null
      differencePercentagePoints: number | null
      cohortSize: number
      status: string
      message: string
    }>('/student/attendance/benchmarks')
    return {
      studentAttendance: response.studentAttendancePercentage,
      cohortAverageAttendance: response.sectionAveragePercentage,
      differencePercentagePoints: response.differencePercentagePoints,
      cohortSize: response.cohortSize,
      isCohortSufficient: response.status === 'AVAILABLE',
      benchmarkLabel: response.message,
    } satisfies AnonymousAttendanceBenchmark
  },

  getCgpaBenchmarks: () =>
    api.get<AnonymousCgpaBenchmark>('/student/results/benchmarks'),

  getTimetable: () =>
    api.get<StudentTimetableEntry[]>('/student/timetable'),

  getCourses: () =>
    api.get<StudentCourse[]>('/student/courses'),

  getInterventions: () =>
    api.get<StudentInterventionRecord[]>('/student/interventions'),

  getInterventionOutcomeStats: () =>
    api.get<StudentInterventionOutcomeStats>('/student/interventions/outcomes'),

  getCareerReadiness: () =>
    api.get<StudentCareerReadiness>('/student/career'),

  getDocuments: () =>
    api.get<StudentDocumentItem[]>('/student/documents'),

  getProfile: () =>
    api.get<StudentDTO>('/student/profile'),

  getSimulationOptions: () =>
    api.get<CourseSimulationOption[]>('/student/cgpa-simulation/options'),

  simulateGpa: (courses: CourseSimulationInput[]) =>
    api.post<GpaSimulationResponse>('/student/cgpa-simulation/simulate', { courses }),

  askAiAssistant: (question: string) =>
    api.post<StudentAiResponse>('/student/ai/chat', { question }),

  getWeeklyFocusPlan: () =>
    api.get<{ focusItems: string[]; totalItemsCount: number; planRationale: string }>('/student/ai/focus-plan'),
}
