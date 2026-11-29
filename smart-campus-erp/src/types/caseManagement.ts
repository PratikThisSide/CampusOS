import type { AcademicRiskAssessmentDTO, RiskLevel } from './academicRisk';

export type InterventionHealth =
  | 'ON_TRACK'
  | 'AT_RISK'
  | 'OVERDUE'
  | 'STALLED'
  | 'ESCALATED'
  | 'COMPLETED'
  | 'RESOLVED';

export type NoteVisibility = 'STUDENT_VISIBLE' | 'INTERNAL';

export type InterventionType =
  | 'FACULTY_MENTORING'
  | 'REMEDIAL_CLASS'
  | 'ATTENDANCE_INTERVENTION'
  | 'BACKLOG_RECOVERY'
  | 'ACADEMIC_COUNSELLING'
  | 'ASSIGNMENT_SUPPORT'
  | 'HOD_ESCALATION';

export type InterventionStatus =
  | 'RECOMMENDED'
  | 'ASSIGNED'
  | 'ACKNOWLEDGED'
  | 'IN_PROGRESS'
  | 'COMPLETED'
  | 'REASSESSED'
  | 'RESOLVED'
  | 'ESCALATED'
  | 'CANCELLED';

export type InterventionPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';

export type InterventionOutcome =
  | 'IMPROVED'
  | 'STABLE'
  | 'DETERIORATED'
  | 'UNRESOLVED'
  | 'FAILED'
  | 'INSUFFICIENT_DATA';

export interface FactorEffectiveness {
  factorType: string;
  factorName: string;
  beforeSeverity: string;
  afterSeverity: string;
  beforePoints: number;
  afterPoints: number;
  pointsDelta: number;
  improved: boolean;
  deteriorated: boolean;
  unchanged: boolean;
  summary: string;
}

export interface FacultyCandidate {
  facultyId: string;
  facultyName: string;
  departmentName: string;
  departmentMatch: boolean;
  courseMatch: boolean;
  activeInterventionCount: number;
  workloadRatio: number;
  compositeScore: number;
  assignmentRationale: string;
}

export interface AiAssignmentRecommendation {
  selectedFacultyId?: string;
  selectedFacultyName?: string;
  reason: string;
  confidence: number;
  aiAssisted: boolean;
  provider: string;
}

export interface AcademicCase {
  id: string;
  studentId: string;
  studentName?: string;
  enrollmentNo?: string;
  departmentName?: string;
  interventionType: InterventionType;
  priority: InterventionPriority;
  status: InterventionStatus;
  health: InterventionHealth;
  title: string;
  assignedFacultyId?: string;
  assignedFacultyName?: string;
  assignedAt?: string;
  dueDate?: string;
  overdue: boolean;
  recurring: boolean;
  previousInterventionId?: string;
  recurrenceReason?: string;
  recurrenceIntervalDays?: number;
  initialRiskScore: number;
  initialRiskLevel: RiskLevel;
  reassessmentRiskScore?: number;
  reassessmentRiskLevel?: RiskLevel;
  scoreDelta?: number;
  effectivenessPercentageChange?: number;
  outcome?: InterventionOutcome;
  ackSlaDueAt?: string;
  startSlaDueAt?: string;
  completionSlaDueAt?: string;
  createdAt: string;
  updatedAt: string;
}

export interface CaseTimelineEvent {
  id: string;
  interventionId: string;
  actorId?: string;
  actorRole?: string;
  actorName?: string;
  fromStatus?: InterventionStatus;
  toStatus: InterventionStatus;
  action: string;
  notes?: string;
  visibility: NoteVisibility;
  createdAt: string;
}

export interface AiCaseSummary {
  caseId: string;
  summary: string;
  keyFactors: string[];
  actionRecommendations: string[];
  nextMilestone: string;
  recommendedOwnerRole: string;
  generatedAt: string;
  model: string;
  advisoryDisclaimer: string;
}

export interface AcademicCaseDetail {
  intervention: AcademicCase;
  sourceAssessment?: AcademicRiskAssessmentDTO;
  reassessment?: AcademicRiskAssessmentDTO;
  factorEffectiveness: FactorEffectiveness[];
  timeline: CaseTimelineEvent[];
  aiSummary?: AiCaseSummary;
  studentView: boolean;
}

export interface FacultyWorkload {
  facultyId: string;
  facultyName: string;
  departmentName: string;
  activeCases: number;
  overdueCases: number;
  resolvedCases: number;
  averageResolutionDays: number;
  currentCapacity: string;
}

export interface InterventionAnalytics {
  totalCases: number;
  activeCases: number;
  resolvedCases: number;
  recurringCases: number;
  overdueCases: number;
  averageDaysToResolution: number;
  effectiveInterventionsPercentage: number;
  byHealth: Record<InterventionHealth, number>;
  byType: Record<string, number>;
  byDepartment: Record<string, number>;
  byOutcome: Record<string, number>;
}

export interface ReopenInterventionRequest {
  reason: string;
  newDueDate?: string;
  assignedFacultyId?: string;
  newTitle?: string;
}

export interface CaseNoteRequest {
  note: string;
  visibility?: NoteVisibility;
}
