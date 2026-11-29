export const API_BASE = import.meta.env.VITE_API_BASE || '/api/v1'

export interface ApiPage<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  empty: boolean
}

export interface ApiError {
  timestamp: string
  status: number
  code: string
  message: string
  path: string
  details: Array<{ field: string; message: string }>
}

export interface AuthResponse {
  accessToken: string | null
  refreshToken: string | null
  tokenType: string
  expiresIn: number
  role: string
  username: string
  requiresPasswordChange: boolean
  requiresMfaSetup: boolean
}

export interface AdminUserDTO {
  id: string
  username: string
  email: string
  role: 'STUDENT' | 'FACULTY' | 'HOD' | 'ADMIN' | 'PRINCIPAL'
  enabled: boolean
  mustChangePassword: boolean
  createdAt: string
  updatedAt: string
}

export interface AdminUserCreatedDTO {
  id: string
  username: string
  email: string
  role: AdminUserDTO['role']
  temporaryPassword: string
  createdAt: string
  requiresPasswordChange: boolean
}

export interface BulkImportResultDTO {
  dryRun: boolean
  validCount: number
  invalidCount: number
  createdCount: number
  rows: Array<{
    rowNumber: number
    username: string
    email: string
    role: AdminUserDTO['role'] | null
    valid: boolean
    errors: string[]
  }>
  createdUsers: AdminUserCreatedDTO[]
}

export interface StudentDTO {
  id: string
  enrollmentNo: string
  firstName: string
  lastName: string
  fullName: string
  email: string
  phone: string | null
  departmentId: string | null
  departmentName: string
  departmentCode: string
  semester: number
  section: string
  currentSemesterGpa: number | null
  cumulativeGpa: number | null
  attendancePercentage: number | null
  status: string
  createdAt: string
  updatedAt: string
}

export interface FacultyDTO {
  id: string
  employeeId: string
  firstName: string
  lastName: string
  fullName: string
  email: string
  phone: string | null
  departmentId: string | null
  departmentName: string
  designation: string
  teachingHours: number
  coursesCount: number
  workload: number
  status: string
  createdAt: string
  updatedAt: string
}

export interface DepartmentDTO {
  id: string
  code: string
  name: string
  description: string | null
  createdAt: string
  updatedAt: string
}

export interface StudentSummaryDTO {
  totalStudents: number
  averageAttendance: number
  atRiskCount: number
}

export interface SectionHierarchyDTO {
  section: string
  totalStudents: number
  students: StudentDTO[]
}

export interface SemesterHierarchyDTO {
  semester: number
  totalStudents: number
  sections: SectionHierarchyDTO[]
}

export interface DepartmentHierarchyDTO {
  departmentId: string
  departmentName: string
  departmentCode: string
  totalStudents: number
  semesters: SemesterHierarchyDTO[]
}

export interface AiDecisionDTO {
  id: string
  eventId: string
  decisionType: string
  summary: string
  reasoning: string | null
  confidence: number | null
  autonomyLevel: string
  handlerName: string
  aiProviderUsed: string | null
  aiModelUsed: string | null
  createdAt: string
}

export interface AiActionDTO {
  id: string
  eventId: string
  decisionId: string | null
  actionType: string
  actionStatus: string
  targetEntityType: string | null
  targetEntityId: string | null
  actionPayload: string | null
  executionResult: string | null
  errorMessage: string | null
  actorId: string | null
  createdAt: string
  executedAt: string | null
}

export interface AiEventDTO {
  id: string
  eventType: string
  sourceModule: string
  severity: 'INFO' | 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL'
  status: 'PENDING' | 'PROCESSING' | 'PROCESSED' | 'IGNORED' | 'FAILED' | 'DUPLICATE'
  actorId: string | null
  actorUsername: string | null
  actorRole: string | null
  targetEntityType: string | null
  targetEntityId: string | null
  idempotencyKey: string
  metadata: string | null
  errorMessage: string | null
  createdAt: string
  processedAt: string | null
  decisions: AiDecisionDTO[]
  actions: AiActionDTO[]
}

export interface AiSystemStatusDTO {
  enabled: boolean
  activeProvider: string
  providerAvailable: boolean
  providerStatusMessage: string
  totalEventsProcessed: number
  pendingEventsCount: number
  failedEventsCount: number
  configuredAutonomyPolicies: Record<string, string>
  registeredHandlers: string[]
}

class ApiClient {
  private baseUrl: string
  private candidateBases: string[]
  private accessToken: string | null = null
  private refreshInFlight: Promise<boolean> | null = null
  private onUnauthorized: (() => void) | null = null

  constructor(baseUrl: string) {
    this.baseUrl = baseUrl
    this.candidateBases = Array.from(new Set([
      baseUrl,
      '/api/v1',
      'http://localhost:8088/api/v1',
      'http://127.0.0.1:8088/api/v1',
    ])).filter(Boolean)
    this.loadTokens()
  }

  getBaseUrl(): string {
    return this.baseUrl
  }

  getAccessToken(): string | null {
    return this.accessToken
  }

  setOnUnauthorized(cb: () => void) {
    this.onUnauthorized = cb
  }

  setTokens(_accessToken: string | null, _refreshToken?: string | null) {
    this.accessToken = null
    try {
      localStorage.removeItem('campus_access_token')
      localStorage.removeItem('campus_refresh_token')
    } catch { /* noop */ }
  }

  clearTokens() {
    this.accessToken = null
    try {
      localStorage.removeItem('campus_access_token')
      localStorage.removeItem('campus_refresh_token')
    } catch { /* noop */ }
  }

  private loadTokens() {
    try {
      localStorage.removeItem('campus_access_token')
      localStorage.removeItem('campus_refresh_token')
      this.accessToken = null
    } catch { /* noop */ }
  }

  private async executeFetch(path: string, options?: RequestInit): Promise<Response> {
    const bases = [
      this.baseUrl,
      ...this.candidateBases.filter(b => b !== this.baseUrl),
    ]

    let lastError: unknown = null
    for (const base of bases) {
      const url = `${base}${path.startsWith('/') ? path : `/${path}`}`
      try {
        const response = await fetch(url, options)
        if (base !== this.baseUrl) {
          this.baseUrl = base
        }
        return response
      } catch (err: unknown) {
        lastError = err
      }
    }

    throw lastError || new TypeError('Unable to reach backend')
  }

  async request<T>(path: string, options?: RequestInit, allowRefresh = true): Promise<T> {
    const controller = new AbortController()
    const isAi = path.startsWith('/ai') || path.includes('/ai/')
    const timeout = setTimeout(() => controller.abort(), isAi ? 60000 : 25000)

    const headers: Record<string, string> = { ...options?.headers as Record<string, string> }
    if (!(options?.body instanceof FormData) && !headers['Content-Type']) headers['Content-Type'] = 'application/json'
    if (options?.body instanceof FormData) delete headers['Content-Type']
    if (this.accessToken) {
      headers['Authorization'] = `Bearer ${this.accessToken}`
    }

    try {
      const response = await this.executeFetch(path, {
        headers,
        signal: controller.signal,
        credentials: 'include',
        ...options,
      })

      clearTimeout(timeout)

      if (response.status === 401) {
        if (allowRefresh && !path.endsWith('/auth/refresh') && !path.endsWith('/auth/login')
            && await this.refreshAccessToken()) {
          return this.request<T>(path, options, false)
        }
        this.clearTokens()
        this.onUnauthorized?.()
        throw { status: 401, code: 'UNAUTHORIZED', message: 'Session expired', timestamp: new Date().toISOString(), path, details: [] }
      }

      if (!response.ok) {
        const error: ApiError = await response.json().catch(() => ({
          timestamp: new Date().toISOString(),
          status: response.status,
          code: 'UNKNOWN',
          message: response.statusText,
          path,
          details: [],
        }))
        throw error
      }

      if (response.status === 204) return undefined as T
      const text = await response.text()
      if (!text || text.trim().length === 0) return undefined as T
      try {
        return JSON.parse(text)
      } catch {
        return text as unknown as T
      }
    } catch (err: unknown) {
      clearTimeout(timeout)
      if (err instanceof Error && err.name === 'AbortError') {
        throw { status: 408, code: 'TIMEOUT', message: 'Request timed out', timestamp: new Date().toISOString(), path, details: [] }
      }
      throw err
    }
  }

  get<T>(path: string, options?: RequestInit): Promise<T> {
    return this.request<T>(path, { ...options, method: 'GET' })
  }

  post<T>(path: string, body?: unknown, options?: RequestInit): Promise<T> {
    return this.request<T>(path, {
      ...options,
      method: 'POST',
      body: body !== undefined ? JSON.stringify(body) : undefined,
    })
  }

  put<T>(path: string, body?: unknown, options?: RequestInit): Promise<T> {
    return this.request<T>(path, {
      ...options,
      method: 'PUT',
      body: body !== undefined ? JSON.stringify(body) : undefined,
    })
  }

  delete<T>(path: string, options?: RequestInit): Promise<T> {
    return this.request<T>(path, { ...options, method: 'DELETE' })
  }

  // Auth
  async login(username: string, password: string, mfaCode?: string): Promise<AuthResponse> {
    try {
      const response = await this.executeFetch('/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify({ username, password, mfaCode }),
      })
      if (!response.ok) {
        const error: ApiError = await response.json().catch(() => ({
          timestamp: new Date().toISOString(),
          status: response.status,
          code: 'AUTH_FAILED',
          message: 'Invalid username or password',
          path: '/auth/login',
          details: [],
        }))
        throw error
      }
      return response.json()
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'status' in err) {
        throw err
      }
      throw {
        status: 503,
        code: 'SERVICE_UNAVAILABLE',
        message: 'Unable to reach backend server. Please verify backend is online.',
        timestamp: new Date().toISOString(),
        path: '/auth/login',
        details: [],
      }
    }
  }

  async getMe(): Promise<{ username: string; role: string; enabled: boolean; mustChangePassword: boolean; requiresMfaSetup: boolean }> {
    return this.request('/auth/me')
  }

  setupAdminMfa(): Promise<{ secret: string; otpauthUrl: string }> {
    return this.post('/auth/mfa/setup', {})
  }

  confirmAdminMfa(code: string): Promise<{ recoveryCodes: string[] }> {
    return this.post('/auth/mfa/confirm', { code })
  }

  async logout(): Promise<void> {
    try {
      await this.post('/auth/logout', {})
    } finally {
      this.clearTokens()
    }
  }

  private async refreshAccessToken(): Promise<boolean> {
    if (this.refreshInFlight) return this.refreshInFlight

    this.refreshInFlight = (async () => {
      try {
        const response = await this.executeFetch('/auth/refresh', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          credentials: 'include',
        })
        if (!response.ok) return false
        const auth = await response.json() as AuthResponse
        this.setTokens(auth.accessToken, auth.refreshToken)
        return true
      } catch {
        return false
      } finally {
        this.refreshInFlight = null
      }
    })()
    return this.refreshInFlight
  }

  async changePassword(currentPassword: string, newPassword: string): Promise<void> {
    await this.post('/auth/change-password', { currentPassword, newPassword })
  }

  listAdminUsers(): Promise<AdminUserDTO[]> {
    return this.get('/admin/users')
  }

  createAdminUser(user: { username: string; email: string; role: AdminUserDTO['role'] }): Promise<AdminUserCreatedDTO> {
    return this.post('/admin/users', user)
  }

  setAdminUserEnabled(userId: string, enabled: boolean): Promise<AdminUserDTO> {
    return this.request(`/admin/users/${userId}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ enabled }),
    })
  }

  resetAdminUserPassword(userId: string): Promise<{ userId: string; temporaryPassword: string; requiresPasswordChange: boolean }> {
    return this.post(`/admin/users/${userId}/reset-password`)
  }

  changeAdminUserRole(userId: string, role: AdminUserDTO['role']): Promise<AdminUserDTO> {
    return this.request(`/admin/users/${userId}/role`, {
      method: 'PATCH',
      body: JSON.stringify({ role }),
    })
  }

  async downloadAdminUsersTemplate(): Promise<Blob> {
    const response = await this.executeFetch('/admin/users/bulk-import/template', { credentials: 'include' })
    if (!response.ok) throw new Error('Could not download the account template.')
    return response.blob()
  }

  bulkImportUsers(file: File, dryRun: boolean): Promise<BulkImportResultDTO> {
    const form = new FormData()
    form.append('file', file)
    return this.request(`/admin/users/bulk-import?dryRun=${dryRun}`, { method: 'POST', body: form })
  }

  // Students
  async getStudents(params: {
    search?: string
    departmentId?: string
    semester?: number
    section?: string
    status?: string
    page?: number
    size?: number
    sort?: string
  } = {}): Promise<ApiPage<StudentDTO>> {
    const searchParams = new URLSearchParams()
    if (params.search) searchParams.set('search', params.search)
    if (params.departmentId) searchParams.set('departmentId', params.departmentId)
    if (params.semester) searchParams.set('semester', params.semester.toString())
    if (params.section) searchParams.set('section', params.section)
    if (params.status) searchParams.set('status', params.status)
    searchParams.set('page', (params.page ?? 0).toString())
    searchParams.set('size', (params.size ?? 20).toString())
    if (params.sort) searchParams.set('sort', params.sort)
    return this.request(`/students?${searchParams.toString()}`)
  }

  async getStudent(id: string): Promise<StudentDTO> {
    return this.request(`/students/${id}`)
  }

  async updateStudent(id: string, data: {
    firstName?: string
    lastName?: string
    email?: string
    phone?: string
    dateOfBirth?: string
    gender?: string
    departmentId?: string
    semester?: number
    section?: string
    attendancePercentage?: number
  }): Promise<StudentDTO> {
    return this.request(`/students/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    })
  }

  async getStudentSummary(): Promise<StudentSummaryDTO> {
    return this.request('/students/summary')
  }

  async getStudentHierarchy(): Promise<DepartmentHierarchyDTO[]> {
    return this.request('/students/hierarchy')
  }

  async getMyStudentProfile(): Promise<StudentDTO> {
    return this.request('/students/me')
  }

  async updateMyStudentProfile(data: {
    phone?: string
    address?: string
    emergencyContact?: string
    dateOfBirth?: string
    gender?: string
    profilePhotoUrl?: string
  }): Promise<StudentDTO> {
    return this.request('/students/me', {
      method: 'PATCH',
      body: JSON.stringify(data),
    })
  }

  // Faculty
  async getFaculty(params: {
    search?: string
    departmentId?: string
    status?: string
    page?: number
    size?: number
    sort?: string
  } = {}): Promise<ApiPage<FacultyDTO>> {
    const searchParams = new URLSearchParams()
    if (params.search) searchParams.set('search', params.search)
    if (params.departmentId) searchParams.set('departmentId', params.departmentId)
    if (params.status) searchParams.set('status', params.status)
    searchParams.set('page', (params.page ?? 0).toString())
    searchParams.set('size', (params.size ?? 20).toString())
    if (params.sort) searchParams.set('sort', params.sort)
    return this.request(`/faculty?${searchParams.toString()}`)
  }

  // Departments
  async getDepartments(): Promise<ApiPage<DepartmentDTO>> {
    return this.request('/departments?size=100')
  }

  async downloadTranscriptPdf(studentId?: string): Promise<Blob> {
    const path = studentId ? `/results/student/${studentId}/transcript-pdf` : '/results/me/transcript-pdf'
    const headers: Record<string, string> = {}
    if (this.accessToken) {
      headers['Authorization'] = `Bearer ${this.accessToken}`
    }
    const res = await this.executeFetch(path, { headers })
    if (!res.ok) {
      throw new Error(`Failed to download transcript: ${res.statusText}`)
    }
    return res.blob()
  }

  // AI Events & Activity Foundation
  async getAiEvents(params: {
    eventType?: string
    status?: string
    severity?: string
    page?: number
    size?: number
  } = {}): Promise<ApiPage<AiEventDTO>> {
    const searchParams = new URLSearchParams()
    if (params.eventType) searchParams.set('eventType', params.eventType)
    if (params.status) searchParams.set('status', params.status)
    if (params.severity) searchParams.set('severity', params.severity)
    searchParams.set('page', (params.page ?? 0).toString())
    searchParams.set('size', (params.size ?? 20).toString())
    return this.request(`/ai/events?${searchParams.toString()}`)
  }

  async getAiEvent(id: string): Promise<AiEventDTO> {
    return this.request(`/ai/events/${id}`)
  }

  async getAiActions(params: {
    status?: string
    actionType?: string
    page?: number
    size?: number
  } = {}): Promise<ApiPage<AiActionDTO>> {
    const searchParams = new URLSearchParams()
    if (params.status) searchParams.set('status', params.status)
    if (params.actionType) searchParams.set('actionType', params.actionType)
    searchParams.set('page', (params.page ?? 0).toString())
    searchParams.set('size', (params.size ?? 20).toString())
    return this.request(`/ai/actions?${searchParams.toString()}`)
  }

  async getAiSystemStatus(): Promise<AiSystemStatusDTO> {
    return this.request('/ai/system-status')
  }

  async publishAiEvent(data: {
    eventType: string
    sourceModule?: string
    severity?: string
    targetEntityType?: string
    targetEntityId?: string
    idempotencyKey?: string
    metadata?: string
  }): Promise<AiEventDTO> {
    return this.request('/ai/events', {
      method: 'POST',
      body: JSON.stringify(data),
    })
  }
}

export const api = new ApiClient(API_BASE)
