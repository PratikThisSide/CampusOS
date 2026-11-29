export type RiskLevel = 'LOW' | 'MODERATE' | 'HIGH' | 'CRITICAL'
export type RiskTrend = 'IMPROVING' | 'STABLE' | 'DETERIORATING' | 'NEW_ASSESSMENT'
export type RiskFactorSeverity = 'NONE' | 'LOW' | 'MODERATE' | 'HIGH' | 'CRITICAL'
export type RiskFactorType =
  | 'CGPA_PERFORMANCE'
  | 'SGPA_TRAJECTORY'
  | 'ACTIVE_BACKLOGS'
  | 'CREDIT_PROGRESS'
  | 'PROGRESSION_STATUS'
  | 'PERFORMANCE_DETERIORATION'

export interface RiskFactorEvidenceDTO {
  id: string
  factorType: RiskFactorType
  factorName: string
  observedValue: string
  pointsContributed: number
  maxPossiblePoints: number
  severity: RiskFactorSeverity
  reason: string
  metadataJson?: string
  createdAt?: string
}

export interface AcademicRiskAssessmentDTO {
  id: string
  studentId: string
  studentName?: string
  enrollmentNo?: string
  departmentCode?: string
  departmentName?: string
  academicTermId?: string
  academicTermName?: string
  riskScore: number
  riskLevel: RiskLevel
  policyVersion: string
  engineVersion: string
  assessedAt: string
  previousScore?: number
  previousLevel?: RiskLevel
  scoreDelta?: number
  trend: RiskTrend
  summaryNotes?: string
  factorEvidences: RiskFactorEvidenceDTO[]
}

export interface AcademicRiskSummaryDTO {
  totalAssessedStudents: number
  lowRiskCount: number
  moderateRiskCount: number
  highRiskCount: number
  criticalRiskCount: number
  averageRiskScore: number
  activePolicyVersion: string
}

export interface RiskPolicyDTO {
  id: string
  policyVersion: string
  name: string
  description?: string
  active: boolean
  effectiveDate: string
  cgpaWeight: number
  sgpaTrajectoryWeight: number
  backlogWeight: number
  creditProgressWeight: number
  progressionStatusWeight: number
  deteriorationWeight: number
  cgpaCriticalThreshold: number
  cgpaWarningThreshold: number
  sgpaCriticalDrop: number
  sgpaWarningDrop: number
  backlogCriticalCount: number
  backlogWarningCount: number
  creditCriticalRatio: number
  creditWarningRatio: number
  lowRiskMax: number
  moderateRiskMax: number
  highRiskMax: number
  criticalRiskMin: number
}
