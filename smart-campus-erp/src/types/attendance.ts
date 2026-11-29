export type AttendanceStatus = 'PRESENT' | 'ABSENT' | 'EXCUSED'
export type SessionStatus = 'SCHEDULED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED'
export type ImportStatus = 'UPLOADED' | 'PROCESSING' | 'VALIDATED' | 'COMPLETED' | 'FAILED'
export type ImportRecordStatus = 'VALID' | 'INVALID' | 'DUPLICATE' | 'CONFLICT' | 'UNKNOWN_STUDENT' | 'UNKNOWN_COURSE'
export type ConflictResolution = 'USE_EXISTING' | 'USE_IMPORTED' | 'USE_LATEST'

export interface AttendanceSession {
  id: string
  courseId: string
  courseCode: string
  courseName: string
  sectionId: string
  sectionName: string
  facultyId: string
  facultyName: string
  academicTermId: string
  termName: string
  sessionDate: string
  startTime: string | null
  endTime: string | null
  topic: string | null
  status: string
  totalStudents: number
  presentCount: number
  absentCount: number
  excusedCount: number
  createdAt: string
}

export interface AttendanceRecord {
  id: string
  sessionId: string
  studentId: string
  enrollmentNo: string
  studentName: string
  status: AttendanceStatus
  notes: string | null
  markedBy: string | null
  createdAt: string
}

export interface AttendanceRosterItem {
  studentId: string
  enrollmentNo: string
  studentName: string
  status: AttendanceStatus | null
  notes: string | null
  recordId: string | null
}

export interface AttendanceSummary {
  studentId: string
  enrollmentNo: string | null
  studentName: string | null
  departmentName: string | null
  totalSessions: number
  presentCount: number
  absentCount: number
  excusedCount: number
  attendancePercentage: number
  belowThreshold: boolean
}

export interface AttendanceImport {
  id: string
  filename: string
  source: string
  uploadedBy: string
  status: string
  totalRows: number
  validRows: number
  invalidRows: number
  duplicateRows: number
  conflictRows: number
  unknownStudents: number
  unknownCourses: number
  errorMessage: string | null
  createdAt: string
}

export interface AttendanceImportRecord {
  id: string
  rowNumber: number
  enrollmentNo: string | null
  studentName: string | null
  courseCode: string | null
  sectionName: string | null
  sessionDate: string | null
  status: string | null
  normalizedStatus: string | null
  validationStatus: string
  validationErrors: string | null
  matchedStudentId: string | null
  matchedSessionId: string | null
}

export interface AttendanceConflict {
  id: string
  importRecordId: string
  existingRecordId: string | null
  sessionId: string
  studentId: string
  studentName: string
  enrollmentNo: string
  existingStatus: string
  importedStatus: string
  resolution: string | null
  resolvedBy: string | null
  resolvedAt: string | null
  reason: string | null
  createdAt: string
}

export interface Section {
  id: string
  courseName: string
  sectionName: string
  facultyId: string | null
  facultyName: string | null
  maxCapacity: number
  currentEnrollment: number
  academicTermId: string
}

export interface AcademicTerm {
  id: string
  termName: string
  academicYear: string
  semesterNumber: number
  startDate: string
  endDate: string
  active: boolean
}

export interface Course {
  id: string
  code: string
  name: string
  credits: number
  departmentId: string
  departmentName: string
  semester: number
}

export interface AttendanceMark {
  studentId: string
  status: AttendanceStatus
  notes?: string
}

export interface DashboardStats {
  averageAttendance: number
  totalSessions: number
  totalRecords: number
  presentCount: number
  absentCount: number
  excusedCount: number
  atRiskCount: number
  threshold: number
  departmentBreakdown: DepartmentAttendance[]
  recentSessions: AttendanceSession[]
}

export interface DepartmentAttendance {
  departmentCode: string
  departmentName: string
  averageAttendance: number
  totalRecords: number
  presentCount: number
}
