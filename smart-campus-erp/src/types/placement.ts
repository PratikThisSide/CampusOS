export type CompanyTier = 'TIER_1_DREAM' | 'TIER_2_CORE' | 'TIER_3_MASS';
export type DriveStatus = 'UPCOMING' | 'ONGOING' | 'COMPLETED' | 'CANCELLED';
export type ApplicationStage = 'APPLIED' | 'OA_CLEARED' | 'TECHNICAL_ROUND' | 'HR_ROUND' | 'OFFERED' | 'REJECTED';
export type OfferStatus = 'PENDING' | 'ACCEPTED' | 'DECLINED';
export type SkillCategory = 'DSA' | 'CORE_CS' | 'APTITUDE' | 'SOFT_SKILLS' | 'SYSTEM_DESIGN';

export interface CompanyDTO {
  id: string;
  name: string;
  code: string;
  tier: CompanyTier;
  industry?: string;
  website?: string;
  contactEmail?: string;
  contactPhone?: string;
  logoUrl?: string;
  description?: string;
  activeDrivesCount?: number;
  totalHiredCount?: number;
}

export interface CreateCompanyRequest {
  name: string;
  code: string;
  tier: CompanyTier;
  industry?: string;
  website?: string;
  contactEmail?: string;
  contactPhone?: string;
  logoUrl?: string;
  description?: string;
}

export interface PlacementDriveDTO {
  id: string;
  companyId: string;
  companyName: string;
  companyTier: CompanyTier;
  academicYear: string;
  jobRole: string;
  jobDescription?: string;
  ctcLpa: number;
  minCgpa: number;
  minAttendancePct: number;
  maxBacklogs: number;
  eligibleDepartments: string;
  driveDate: string;
  registrationDeadline: string;
  status: DriveStatus;
  totalApplicants: number;
}

export interface CreateDriveRequest {
  companyId: string;
  academicYear: string;
  jobRole: string;
  jobDescription?: string;
  ctcLpa: number;
  minCgpa: number;
  minAttendancePct: number;
  maxBacklogs: number;
  eligibleDepartments: string;
  driveDate: string;
  registrationDeadline: string;
}

export interface PlacementApplicationDTO {
  id: string;
  driveId: string;
  companyName: string;
  jobRole: string;
  ctcLpa: number;
  studentId: string;
  studentName: string;
  enrollmentNo: string;
  departmentCode?: string;
  departmentName?: string;
  currentStage: ApplicationStage;
  appliedAt: string;
  remarks?: string;
  offerId?: string;
}

export interface ApplyDriveRequest {
  driveId?: string;
  studentId?: string;
  resumeUrl?: string;
}

export interface UpdateApplicationStageRequest {
  stage: ApplicationStage;
  reason?: string;
}

export interface PlacementOfferDTO {
  id: string;
  applicationId: string;
  studentId: string;
  studentName: string;
  enrollmentNo: string;
  departmentName?: string;
  companyId: string;
  companyName: string;
  jobRole: string;
  ctcLpa: number;
  baseSalaryLpa?: number;
  joiningDate?: string;
  status: OfferStatus;
  offerLetterUrl?: string;
  verifiedBy?: string;
  verifiedAt?: string;
  createdAt: string;
}

export interface CreateOfferRequest {
  applicationId: string;
  ctcLpa: number;
  baseSalaryLpa?: number;
  joiningDate?: string;
  offerLetterUrl?: string;
  notes?: string;
}

export interface RespondOfferRequest {
  status: OfferStatus;
  rejectionReason?: string;
}

export interface StudentSkillProfileDTO {
  id?: string;
  studentId?: string;
  studentName?: string;
  enrollmentNo?: string;
  departmentName?: string;
  primarySkills: string;
  dsaScore: number;
  coreCsScore: number;
  aptitudeScore: number;
  softSkillsScore: number;
  mockInterviewScore: number;
  compositeReadiness: number;
  targetRole?: string;
  lastAssessedAt?: string;
}

export interface UpdateSkillProfileRequest {
  primarySkills?: string;
  dsaScore?: number;
  coreCsScore?: number;
  aptitudeScore?: number;
  softSkillsScore?: number;
  mockInterviewScore?: number;
  targetRole?: string;
}

export interface PlacementEligibilityDTO {
  eligible: boolean;
  driveId: string;
  companyName: string;
  jobRole: string;
  studentId: string;
  studentName: string;
  currentCgpa: number;
  requiredCgpa: number;
  currentAttendancePct: number;
  requiredAttendancePct: number;
  activeBacklogs: number;
  maxAllowedBacklogs: number;
  departmentEligible: boolean;
  feeClearance: boolean;
  reasons: string[];
}

export interface DepartmentPlacementDTO {
  departmentId: string;
  departmentName: string;
  departmentCode: string;
  totalStudents: number;
  placedStudents: number;
  placementPercentage: number | null;
  averageCtcLpa: number | null;
}

export interface TopPlacedStudentDTO {
  studentId: string;
  studentName: string;
  enrollmentNo: string;
  departmentName: string;
  companyName: string;
  jobRole: string;
  ctcLpa: number;
}

export interface TierPlacementDTO {
  tier: CompanyTier;
  tierLabel: string;
  totalDrives: number;
  totalOffers: number;
  averageCtcLpa: number | null;
}

export interface SkillReadinessBreakdownDTO {
  skill: string;
  score: number | null;
  benchmark: string | null;
}

export interface PlacementDashboardDTO {
  totalStudents: number;
  totalPlacedStudents: number;
  placementRatePercentage: number | null;
  averageCtcLpa: number | null;
  highestCtcLpa: number | null;
  medianCtcLpa: number | null;
  totalDrivesConducted: number;
  upcomingDrivesCount: number;
  totalOffersReleased: number;
  averageReadinessScore: number | null;
  departmentPlacements: DepartmentPlacementDTO[];
  tierPlacements: TierPlacementDTO[];
  topPlacedStudents: TopPlacedStudentDTO[];
  skillBreakdown: SkillReadinessBreakdownDTO[];
  aiPlacementInsights: string[];
}

export interface StudentPlacementSummaryDTO {
  studentId: string;
  studentName: string;
  enrollmentNo: string;
  departmentName: string;
  skillProfile?: StudentSkillProfileDTO;
  activeOffers: PlacementOfferDTO[];
  placed: boolean;
  highestOfferedCtc: number;
  activeApplications: PlacementApplicationDTO[];
  eligibleDrives: PlacementDriveDTO[];
  aiCareerRecommendations: string[];
}

export interface PlacementAuditLogDTO {
  id: string;
  actorId?: string;
  actorUsername?: string;
  entityType: string;
  entityId: string;
  action: string;
  oldValue?: string;
  newValue?: string;
  reason?: string;
  createdAt: string;
}
