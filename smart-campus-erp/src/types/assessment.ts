export type ComponentType = 'INTERNAL' | 'MIDTERM' | 'PRACTICAL' | 'END_SEMESTER' | 'PROJECT' | 'VIVA';

export type SchemeStatus = 'ACTIVE' | 'INACTIVE' | 'ARCHIVED';

export type ProgressionStatus = 'ELIGIBLE' | 'CONDITIONALLY_ELIGIBLE' | 'AT_RISK' | 'NOT_ELIGIBLE';

export type AnomalyStatus = 'DETECTED' | 'UNDER_REVIEW' | 'RESOLVED' | 'DISMISSED';

export interface AssessmentComponentDTO {
  id?: string;
  schemeId?: string;
  name: string;
  componentType: ComponentType;
  weightage: number;
  maxMarks: number;
  passingMarks?: number;
  sequenceOrder?: number;
  mandatory?: boolean;
}

export interface AssessmentSchemeDTO {
  id?: string;
  name: string;
  courseId?: string;
  courseCode?: string;
  courseName?: string;
  academicTermId?: string;
  academicTermName?: string;
  programId?: string;
  programName?: string;
  totalWeight: number;
  status: SchemeStatus;
  components: AssessmentComponentDTO[];
}

export interface StudentAssessmentMarkDTO {
  id?: string;
  componentId: string;
  componentName?: string;
  componentType?: ComponentType;
  weightage?: number;
  studentId: string;
  studentName?: string;
  enrollmentNo?: string;
  marksObtained: number;
  maxMarks?: number;
  isDraft: boolean;
  isLocked: boolean;
  remarks?: string;
  enteredByName?: string;
  enteredAt?: string;
}

export interface BulkMarksEntryRequest {
  componentId: string;
  courseId: string;
  sectionId?: string;
  isDraft: boolean;
  marks: {
    studentId: string;
    marksObtained: number;
    remarks?: string;
  }[];
}

export interface AcademicProgressionDTO {
  id: string;
  studentId: string;
  studentName?: string;
  enrollmentNo?: string;
  academicTermId: string;
  academicTermName?: string;
  currentSemester: number;
  totalEarnedCredits: number;
  requiredCredits: number;
  cumulativeCgpa: number;
  activeBacklogsCount: number;
  progressionStatus: ProgressionStatus;
  remarks?: string;
  calculatedAt: string;
}

export interface TranscriptVersionDTO {
  id: string;
  studentId: string;
  studentName?: string;
  enrollmentNo?: string;
  versionNumber: number;
  verificationCode: string;
  totalCreditsAttempted: number;
  totalCreditsEarned: number;
  cgpa: number;
  overallStanding: string;
  isOfficial: boolean;
  isInvalidated: boolean;
  invalidationReason?: string;
  sha256Hash?: string;
  generatedByName?: string;
  generatedAt: string;
}

export interface AcademicAnomalyDTO {
  id: string;
  examId?: string;
  examTitle?: string;
  courseId?: string;
  courseCode?: string;
  courseName?: string;
  anomalyType: string;
  severity: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  status: AnomalyStatus;
  affectedCount: number;
  confidenceScore: number;
  aiExplanation?: string;
  aiRecommendation?: string;
  resolutionNotes?: string;
  resolvedByName?: string;
  createdAt: string;
}

export interface StudentAcademicInsightDTO {
  performanceLevel: string;
  factors: string[];
  recommendations: string[];
  confidence: number;
  summary: string;
}

export interface PublicTranscriptVerificationDTO {
  verificationCode: string;
  studentName?: string;
  enrollmentNo?: string;
  programName?: string;
  departmentName?: string;
  admissionYear?: number;
  totalCreditsEarned?: number;
  cgpa?: number;
  overallStanding?: string;
  versionNumber?: number;
  sha256Hash?: string;
  isOfficial?: boolean;
  isInvalidated?: boolean;
  invalidationReason?: string;
  issuedAt?: string;
  verificationStatus: string;
}

export interface ResultWorkflowActionRequest {
  examId: string;
  action: 'CALCULATE' | 'SUBMIT' | 'APPROVE' | 'REJECT' | 'REQUEST_CORRECTION' | 'PUBLISH' | 'LOCK';
  reason?: string;
}
