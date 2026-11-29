export type RoomType = 'LECTURE_HALL' | 'LAB' | 'SEMINAR_ROOM' | 'AUDITORIUM'
export type DayOfWeek = 'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY' | 'FRIDAY' | 'SATURDAY' | 'SUNDAY'
export type RecurrenceType = 'WEEKLY' | 'BIWEEKLY'
export type TimetableEntryStatus = 'ACTIVE' | 'CANCELLED' | 'RESCHEDULED'
export type ConflictType = 'FACULTY_CLASH' | 'ROOM_CLASH' | 'SECTION_CLASH' | 'CAPACITY_OVERFLOW'
export type ConflictSeverity = 'HIGH' | 'MEDIUM' | 'LOW'
export type ConflictStatus = 'DETECTED' | 'RESOLVED' | 'IGNORED'

export interface Classroom {
  id: string
  roomNumber: string
  building: string
  floor: number
  capacity: number
  roomType: RoomType
  facilities?: string
  isActive: boolean
}

export interface TimeSlot {
  id: string
  dayOfWeek: DayOfWeek
  startTime: string
  endTime: string
  slotLabel: string
  slotOrder: number
  isActive: boolean
}

export interface TimetableEntry {
  id: string
  academicTermId: string
  termName?: string
  sectionId: string
  sectionName?: string
  courseId: string
  courseCode?: string
  courseName?: string
  credits?: number
  facultyId: string
  facultyName?: string
  facultyEmail?: string
  classroomId: string
  roomNumber?: string
  building?: string
  roomCapacity?: number
  roomType?: RoomType
  timeSlotId: string
  dayOfWeek?: DayOfWeek
  startTime?: string
  endTime?: string
  slotLabel?: string
  recurrenceType: RecurrenceType
  status: TimetableEntryStatus
  notes?: string
}

export interface TimetableGrid {
  gridType: 'SECTION' | 'FACULTY' | 'CLASSROOM'
  targetId: string
  targetTitle: string
  targetSubtitle?: string
  termId?: string
  termName?: string
  timeSlots: TimeSlot[]
  days: DayOfWeek[]
  schedule: Record<string, TimetableEntry[]>
  totalWeeklyClasses: number
  activeConflictsCount: number
}

export interface TimetableConflict {
  id: string
  academicTermId?: string
  termName?: string
  entry1: TimetableEntry
  entry2?: TimetableEntry
  conflictType: ConflictType
  severity: ConflictSeverity
  description: string
  status: ConflictStatus
  resolutionDetails?: string
  detectedAt: string
  resolvedAt?: string
}

export interface ClashDetectionSummary {
  totalEntriesAudited: number
  conflictsDetected: number
  facultyClashes: number
  roomClashes: number
  sectionClashes: number
  capacityViolations: number
  conflicts: TimetableConflict[]
}

export interface CreateTimetableEntryPayload {
  academicTermId: string
  sectionId: string
  courseId: string
  facultyId: string
  classroomId: string
  timeSlotId: string
  recurrenceType?: RecurrenceType
  notes?: string
}

export interface UpdateTimetableEntryPayload {
  facultyId?: string
  classroomId?: string
  timeSlotId?: string
  recurrenceType?: RecurrenceType
  status?: TimetableEntryStatus
  notes?: string
}

export interface ResolveConflictPayload {
  action: 'MOVE_SLOT' | 'CHANGE_ROOM' | 'CHANGE_FACULTY' | 'IGNORE' | 'CANCEL_ENTRY'
  targetEntryId?: string
  targetTimeSlotId?: string
  targetClassroomId?: string
  targetFacultyId?: string
  resolutionNotes?: string
}

export interface ResolutionOption {
  action: 'MOVE_SLOT' | 'CHANGE_ROOM' | 'CHANGE_FACULTY' | 'IGNORE' | 'CANCEL_ENTRY'
  targetEntryId?: string
  targetTimeSlotId?: string
  targetClassroomId?: string
  targetFacultyId?: string
  title: string
  rationale: string
  roomNumber?: string
  building?: string
  capacity?: number
  dayOfWeek?: DayOfWeek
  slotLabel?: string
}

export interface CandidateFaculty {
  facultyId: string
  employeeId: string
  fullName: string
  email: string
  departmentId?: string
  departmentName: string
  subjectCompatibility: number
  currentWeeklySlots: number
  maxWeeklySlots: number
  workloadRatio: number
  compositeScore: number
  clashFree: boolean
  matchRationale: string
}

export interface TimetableAiSuggestion {
  targetEntryId: string
  courseCode: string
  sectionName: string
  roomNumber: string
  timeSlotLabel: string
  issueType: string
  recommendedFacultyId?: string
  recommendedFacultyName?: string
  reason: string
  confidence?: number
  validationPassed: boolean
  validationChecks: string[]
  validationViolations: string[]
  autoResolved: boolean
  actionId?: string
  allCandidates: CandidateFaculty[]
}

export interface TimetableAiAuditResult {
  totalEntriesChecked: number
  totalClashesDetected: number
  totalVacanciesDetected: number
  detectedClashes: TimetableConflict[]
  aiResolutions: TimetableAiSuggestion[]
}

export interface TimetableAiConfig {
  automationEnabled: boolean
  autonomyLevel: 'OBSERVE' | 'RECOMMEND' | 'AUTO_EXECUTE_LOW_RISK' | 'AUTONOMOUS'
  minConfidenceThreshold: number
  requireApprovalFor: string
  updatedBy?: string
}

