export type ExamType = 'MIDTERM' | 'INTERNAL' | 'END_SEMESTER' | 'PRACTICAL' | 'VIVA' | 'QUIZ';

export type ExamStatus =
  | 'DRAFT'
  | 'SCHEDULED'
  | 'REGISTRATION_OPEN'
  | 'REGISTRATION_CLOSED'
  | 'ONGOING'
  | 'COMPLETED'
  | 'CALCULATED'
  | 'SUBMITTED'
  | 'UNDER_REVIEW'
  | 'APPROVED'
  | 'RESULT_PROCESSING'
  | 'PUBLISHED'
  | 'LOCKED'
  | 'CANCELLED';

export type ResultStatus = 'PASS' | 'FAIL' | 'ABSENT' | 'WITHHELD' | 'MALPRACTICE' | 'INCOMPLETE' | 'REAPPEAR';

export type AcademicStanding = 'EXEMPLARY' | 'GOOD' | 'SATISFACTORY' | 'ACADEMIC_PROBATION' | 'CRITICAL_RISK';

export type RegistrationStatus = 'REGISTERED' | 'APPROVED' | 'BLOCKED' | 'CANCELLED';

export type EligibilityStatus = 'ELIGIBLE' | 'LOW_ATTENDANCE_DETENTION' | 'DUES_PENDING' | 'DISQUALIFIED';

export type ImportRecordStatus = 'PENDING' | 'VALID' | 'INVALID' | 'DUPLICATE' | 'CONFLICT' | 'UNKNOWN_STUDENT' | 'UNKNOWN_COURSE';

export interface ExamDTO {
  id: string;
  academicTermId: string;
  termName?: string;
  courseId: string;
  courseCode: string;
  courseName: string;
  courseCredits: number;
  sectionId?: string;
  sectionName?: string;
  examType: ExamType;
  title: string;
  examDate: string;
  startTime: string;
  endTime: string;
  classroomId?: string;
  roomNumber?: string;
  building?: string;
  maxMarks: number;
  passingMarks: number;
  weightage: number;
  status: ExamStatus;
  instructions?: string;
  registeredCount: number;
  createdAt: string;
}

export interface CreateExamRequest {
  academicTermId: string;
  courseId: string;
  sectionId?: string;
  examType: ExamType;
  title: string;
  examDate: string;
  startTime: string;
  endTime: string;
  classroomId?: string;
  maxMarks: number;
  passingMarks: number;
  weightage?: number;
  instructions?: string;
}

export interface ExamRegistrationDTO {
  id: string;
  examId: string;
  examTitle: string;
  studentId: string;
  studentEnrollmentNo: string;
  studentName: string;
  departmentName?: string;
  semester?: number;
  registrationStatus: RegistrationStatus;
  eligibilityStatus: EligibilityStatus;
  hallTicketNumber?: string;
  registeredAt: string;
}

export interface MarksEntryRowDTO {
  studentId: string;
  enrollmentNo: string;
  studentName: string;
  marksObtained?: number | null;
  maxMarks?: number;
  resultStatus: ResultStatus;
  remarks?: string;
}

export interface BatchMarksEntryRequest {
  rows: MarksEntryRowDTO[];
  auditReason?: string;
}

export interface ExamResultDTO {
  id: string;
  examId: string;
  examTitle: string;
  courseCode: string;
  courseName: string;
  courseCredits: number;
  studentId: string;
  studentEnrollmentNo: string;
  studentName: string;
  marksObtained?: number;
  maxMarks: number;
  percentage?: number;
  grade?: string;
  gradePoint?: number;
  resultStatus: ResultStatus;
  remarks?: string;
  publishedAt?: string;
}

export interface CourseResultSummaryDTO {
  examId: string;
  examTitle: string;
  examType: ExamType;
  courseId: string;
  courseCode: string;
  courseName: string;
  credits: number;
  marksObtained?: number;
  maxMarks: number;
  percentage?: number;
  grade?: string;
  gradePoint?: number;
  resultStatus: ResultStatus;
  remarks?: string;
}

export interface SemesterResultDTO {
  academicTermId: string;
  termName: string;
  semester: number;
  totalCredits: number;
  earnedCredits: number;
  sgpa: number;
  cgpa: number;
  totalCourses: number;
  passedCourses: number;
  failedCourses: number;
  standing: AcademicStanding;
  courseResults: CourseResultSummaryDTO[];
}

export interface StudentTranscriptDTO {
  studentId: string;
  enrollmentNo: string;
  studentName: string;
  departmentName?: string;
  currentSemester: number;
  currentSemesterGpa: number;
  cumulativeGpa: number;
  totalCompletedCredits: number;
  totalCompletedCourses: number;
  totalFailedCourses: number;
  overallStanding: AcademicStanding;
  semesters: SemesterResultDTO[];
  aiPerformanceInsights: string[];
}

export interface GradeDistributionDTO {
  grade: string;
  count: number;
  percentage: number;
}

export interface ExamAnalyticsDTO {
  examId: string;
  examTitle: string;
  courseCode: string;
  courseName: string;
  maxMarks: number;
  classAverageMarks: number;
  classAveragePercentage: number;
  highestMarks: number;
  lowestMarks: number;
  totalAppeared: number;
  passedCount: number;
  failedCount: number;
  absentCount: number;
  passPercentage: number;
  gradeDistribution: GradeDistributionDTO[];
}

export interface AcademicRiskStudentDTO {
  studentId: string;
  enrollmentNo: string;
  studentName: string;
  departmentName: string;
  semester: number;
  currentSemesterGpa: number;
  cumulativeGpa: number;
  failedCoursesCount: number;
  attendancePercentage?: number;
  standing: AcademicStanding;
  riskFactors: string[];
}

export interface ExamImportDTO {
  id: string;
  filename: string;
  source: 'EXCEL' | 'CSV';
  examId?: string;
  examTitle?: string;
  status: string;
  totalRows: number;
  validRows: number;
  invalidRows: number;
  duplicateRows: number;
  unknownStudents: number;
  errorMessage?: string;
  createdAt: string;
}

export interface ExamImportRecordDTO {
  id: string;
  rowNumber: number;
  enrollmentNo: string;
  studentName: string;
  courseCode?: string;
  marksObtained?: number;
  maxMarks?: number;
  validationStatus: ImportRecordStatus;
  validationError?: string;
}

export interface ExamColumnDetectionDTO {
  source: string;
  columns: string[];
  sampleRows: string[][];
}

export interface ExamColumnMappingDTO {
  examId: string;
  enrollmentNoColumn?: string;
  studentNameColumn?: string;
  marksColumn?: string;
  maxMarksColumn?: string;
}
