import { RiskLevel } from './academicRisk';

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

export type InterventionOutcome = 'IMPROVED' | 'STABLE' | 'DETERIORATED' | 'UNRESOLVED';

export interface AcademicIntervention {
  id: string;
  studentId: string;
  studentName?: string;
  enrollmentNo?: string;
  departmentName?: string;

  sourceAssessmentId: string;
  initialRiskScore: number;
  initialRiskLevel: RiskLevel;

  interventionType: InterventionType;
  priority: InterventionPriority;
  status: InterventionStatus;

  title: string;
  description?: string;

  assignedFacultyId?: string;
  assignedFacultyName?: string;
  assignedById?: string;
  assignedByName?: string;
  assignedAt?: string;
  dueDate?: string;
  overdue: boolean;

  acknowledgedAt?: string;
  acknowledgedById?: string;
  acknowledgedByName?: string;

  startedAt?: string;

  completedAt?: string;
  completedById?: string;
  completedByName?: string;
  resolutionNotes?: string;

  escalatedAt?: string;
  escalatedById?: string;
  escalatedByName?: string;
  escalationReason?: string;

  cancelledAt?: string;
  cancelledById?: string;
  cancelledByName?: string;
  cancellationReason?: string;

  reassessmentId?: string;
  reassessmentRiskScore?: number;
  reassessmentRiskLevel?: RiskLevel;
  scoreDelta?: number;
  outcome?: InterventionOutcome;

  version: number;
  createdAt: string;
  updatedAt: string;
}

export interface InterventionEvent {
  id: string;
  interventionId: string;
  actorId?: string;
  actorRole?: string;
  actorName?: string;
  fromStatus?: InterventionStatus;
  toStatus: InterventionStatus;
  action: string;
  notes?: string;
  createdAt: string;
}

export interface InterventionRecommendation {
  interventionType: InterventionType;
  priority: InterventionPriority;
  title: string;
  reason: string;
  mandatory: boolean;
  alreadyActive: boolean;
  existingInterventionId?: string;
}

export interface InterventionSummary {
  totalInterventions: number;
  totalActive: number;
  totalOverdue: number;
  byStatus: Record<InterventionStatus, number>;
  byPriority: Record<InterventionPriority, number>;
}

export interface CreateInterventionRequest {
  studentId: string;
  sourceAssessmentId?: string;
  interventionType: InterventionType;
  title: string;
  description?: string;
  assignedFacultyId?: string;
  dueDate?: string;
}

export interface AssignInterventionRequest {
  facultyId: string;
  dueDate?: string;
  notes?: string;
}

export interface InterventionActionRequest {
  notes?: string;
  reason?: string;
  reassessmentId?: string;
}
