export type Page =
  | 'Home'
  | 'Campus Intelligence'
  | 'Students'
  | 'Courses'
  | 'Attendance'
  | 'Examinations'
  | 'Timetable'
  | 'Results'
  | 'Faculty'
  | 'Fees'
  | 'Library'
  | 'Hostel'
  | 'Documents'
  | 'Placement'
  | 'Internships'
  | 'Skills'
  | 'AI Copilot'
  | 'Predictions'
  | 'What-If Simulator'
  | 'Anomalies'
  | 'Campus Hub'
  | 'AI Agents'
  | 'Notifications'
  | 'Audit Log'
  | 'User Management'
  | 'Settings'
  | 'Knowledge Center'
  // Scoped Student Portal Pages (12 strictly scoped items)
  | 'My Dashboard'
  | 'My Attendance'
  | 'My Timetable'
  | 'My Courses'
  | 'My Results'
  | 'My Progress'
  | 'My Risk'
  | 'My Interventions'
  | 'My Career'
  | 'My Documents'
  | 'My AI Assistant'
  | 'My Profile'

export type Role = 'Student' | 'Faculty' | 'HOD' | 'Administrator' | 'Principal / Director'

export type UserRole = 'STUDENT' | 'FACULTY' | 'HOD' | 'ADMIN' | 'PRINCIPAL'

export interface AuthUser {
  username: string
  role: UserRole
  enabled: boolean
}

export interface AuthTokens {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  role: UserRole
  username: string
}

export type Theme = 'light' | 'dark' | 'system'

export interface Student {
  id: string
  name: string
  section: string
  semester: number
  department: string
  attendance: number
  internalMarks: number
  trend: 'Up' | 'Down' | 'Flat'
  riskScore: number
  placementReadiness: number
  feeRisk: number
  gpa: number
  avatar: string
}

export interface Faculty {
  id: string
  name: string
  department: string
  workload: number
  teachingHours: number
  courses: number
  utilization: number
  status: 'Available' | 'In Class' | 'On Leave'
  avatar: string
}

export interface Insight {
  id: string
  title: string
  text: string
  severity: 'critical' | 'warning' | 'info' | 'success'
  category: string
  timestamp: string
  actionLabel?: string
  actionPage?: Page
}

export interface PriorityItem {
  id: string
  type: 'Attention' | 'Recommendation' | 'Upcoming' | 'Opportunity'
  text: string
  metric: string
  actionPage: Page
}

export interface Portal {
  name: string
  description: string
  status: 'Available' | 'Maintenance' | 'Offline'
  pendingAction?: string
  lastAccessed?: string
  icon: string
}

export interface KnowledgeDocument {
  id: string
  title: string
  category: string
  version: string
  pages: number
  uploadDate: string
  status: 'Indexed' | 'Processing' | 'Error'
  citations: number
}

export interface Prediction {
  id: string
  category: string
  prediction: string
  confidence: number
  trend: 'increasing' | 'decreasing' | 'stable'
  factors: string[]
  recommendedAction: string
}

export interface Anomaly {
  id: string
  category: string
  title: string
  description: string
  severity: 'high' | 'medium' | 'low'
  confidence: number
  detectedAt: string
}

export interface AuditEntry {
  id: string
  user: string
  action: string
  timestamp: string
  aiInvolved: boolean
  dataAccessed: string
  status: 'completed' | 'pending' | 'approved'
}

export interface Agent {
  id: string
  name: string
  status: 'Active' | 'Idle' | 'Error'
  tasks: number
  capabilities: string[]
  lastActivity: string
  permissions: string
}

export interface Notification {
  id: string
  title: string
  message: string
  type: 'critical' | 'attention' | 'info' | 'recommendation'
  read: boolean
  timestamp: string
}
