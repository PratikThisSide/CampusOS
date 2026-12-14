import { api, type ApiPage } from '@/api/client'
import type {
  AttendanceSession,
  AttendanceRecord,
  AttendanceRosterItem,
  AttendanceSummary,
  AttendanceImport,
  AttendanceImportRecord,
  AttendanceConflict,
  AttendanceMark,
  Section,
  AcademicTerm,
  Course,
  DashboardStats,
} from '@/types/attendance'

export interface ColumnMapping {
  enrollmentNoColumn: number
  studentNameColumn: number
  courseCodeColumn: number
  sectionNameColumn: number
  dateColumn: number
  statusColumn: number
}

export interface ColumnDetection {
  source: string
  columns: string[]
}

class AttendanceApi {
  private base = '/attendance'

  // --- Sessions ---
  async listSessions(params: {
    courseId?: string
    sectionId?: string
    facultyId?: string
    termId?: string
    dateFrom?: string
    dateTo?: string
    status?: string
    page?: number
    size?: number
  } = {}): Promise<ApiPage<AttendanceSession>> {
    const sp = new URLSearchParams()
    if (params.courseId) sp.set('courseId', params.courseId)
    if (params.sectionId) sp.set('sectionId', params.sectionId)
    if (params.facultyId) sp.set('facultyId', params.facultyId)
    if (params.termId) sp.set('termId', params.termId)
    if (params.dateFrom) sp.set('dateFrom', params.dateFrom)
    if (params.dateTo) sp.set('dateTo', params.dateTo)
    if (params.status) sp.set('status', params.status)
    sp.set('page', (params.page ?? 0).toString())
    sp.set('size', (params.size ?? 20).toString())
    return api.request(`${this.base}/sessions?${sp}`)
  }

  async getSession(id: string): Promise<AttendanceSession> {
    return api.request(`${this.base}/sessions/${id}`)
  }

  async createSession(data: {
    courseId: string
    sectionId: string
    facultyId: string
    academicTermId: string
    sessionDate: string
    startTime?: string
    endTime?: string
    topic?: string
  }): Promise<AttendanceSession> {
    return api.request(`${this.base}/sessions`, {
      method: 'POST',
      body: JSON.stringify(data),
    })
  }

  async updateSessionStatus(id: string, status: string): Promise<AttendanceSession> {
    return api.request(`${this.base}/sessions/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    })
  }

  async deleteSession(id: string): Promise<void> {
    return api.request(`${this.base}/sessions/${id}`, { method: 'DELETE' })
  }

  // --- Records ---
  async getSessionRecords(sessionId: string, page = 0, size = 200): Promise<ApiPage<AttendanceRecord>> {
    return api.request(`${this.base}/sessions/${sessionId}/records?page=${page}&size=${size}`)
  }

  async getSessionRoster(sessionId: string): Promise<AttendanceRosterItem[]> {
    return api.request(`${this.base}/sessions/${sessionId}/roster`)
  }

  async submitBatchAttendance(sessionId: string, records: AttendanceMark[]): Promise<void> {
    return api.request(`${this.base}/sessions/${sessionId}/records`, {
      method: 'POST',
      body: JSON.stringify({ records }),
    })
  }

  async updateRecord(recordId: string, status: string, notes?: string): Promise<void> {
    return api.request(`${this.base}/records/${recordId}`, {
      method: 'PATCH',
      body: JSON.stringify({ status, notes }),
    })
  }

  async deleteRecord(recordId: string): Promise<void> {
    return api.request(`${this.base}/records/${recordId}`, { method: 'DELETE' })
  }

  // --- Student attendance ---
  async getStudentAttendance(studentId: string, page = 0, size = 50): Promise<ApiPage<AttendanceRecord>> {
    return api.request(`${this.base}/student/${studentId}?page=${page}&size=${size}`)
  }

  async getStudentSummary(studentId: string, termId: string): Promise<AttendanceSummary> {
    return api.request(`${this.base}/student/${studentId}/summary?termId=${termId}`)
  }

  // --- Summaries ---
  async getSectionSummary(sectionId: string, termId: string): Promise<AttendanceSummary[]> {
    return api.request(`${this.base}/section/${sectionId}/summary?termId=${termId}`)
  }

  async getCourseSummary(courseId: string, termId: string): Promise<AttendanceSummary[]> {
    return api.request(`${this.base}/course/${courseId}/summary?termId=${termId}`)
  }

  // --- Policy ---
  async getThreshold(): Promise<{ minimumAttendancePercentage: number }> {
    return api.request(`${this.base}/policy/threshold`)
  }

  async updateThreshold(value: string): Promise<void> {
    return api.request(`${this.base}/policy/threshold`, {
      method: 'PUT',
      body: JSON.stringify({ policyValue: value }),
    })
  }

  // --- Import ---
  async detectColumns(file: File): Promise<ColumnDetection> {
    const formData = new FormData()
    formData.append('file', file)

    const url = `${api['baseUrl']}/attendance/import/columns`
    const headers: Record<string, string> = {}
    const token = api['accessToken']
    if (token) headers['Authorization'] = `Bearer ${token}`

    const response = await fetch(url, {
      method: 'POST',
      headers,
      body: formData,
    })

    if (!response.ok) {
      const err = await response.json().catch(() => ({ message: 'Failed to detect columns' }))
      throw err
    }
    return response.json()
  }

  async uploadImport(file: File, mapping: ColumnMapping): Promise<AttendanceImport> {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('enrollmentNoColumn', mapping.enrollmentNoColumn.toString())
    formData.append('studentNameColumn', mapping.studentNameColumn.toString())
    formData.append('courseCodeColumn', mapping.courseCodeColumn.toString())
    formData.append('sectionNameColumn', mapping.sectionNameColumn.toString())
    formData.append('dateColumn', mapping.dateColumn.toString())
    formData.append('statusColumn', mapping.statusColumn.toString())

    const url = `${api['baseUrl']}/attendance/import`
    const headers: Record<string, string> = {}
    const token = api['accessToken']
    if (token) headers['Authorization'] = `Bearer ${token}`

    const response = await fetch(url, {
      method: 'POST',
      headers,
      body: formData,
    })

    if (!response.ok) {
      const err = await response.json().catch(() => ({ message: 'Upload failed' }))
      throw err
    }
    return response.json()
  }

  async getImport(id: string): Promise<AttendanceImport> {
    return api.request(`${this.base}/import/${id}`)
  }

  async listImports(status?: string, page = 0, size = 20): Promise<ApiPage<AttendanceImport>> {
    const sp = new URLSearchParams()
    if (status) sp.set('status', status)
    sp.set('page', page.toString())
    sp.set('size', size.toString())
    return api.request(`${this.base}/import?${sp}`)
  }

  async getImportRecords(id: string, validationStatus?: string): Promise<AttendanceImportRecord[]> {
    const sp = new URLSearchParams()
    if (validationStatus) sp.set('validationStatus', validationStatus)
    return api.request(`${this.base}/import/${id}/records?${sp}`)
  }

  async confirmImport(id: string): Promise<AttendanceImport> {
    return api.request(`${this.base}/import/${id}/confirm`, { method: 'POST' })
  }

  async getImportConflicts(id: string): Promise<AttendanceConflict[]> {
    const conflicts: AttendanceConflict[] = []
    const size = 100
    let page = 0
    let totalPages = 1

    while (page < totalPages) {
      const sp = new URLSearchParams({ page: page.toString(), size: size.toString() })
      const result: ApiPage<AttendanceConflict> = await api.request(
        `${this.base}/import/${id}/conflicts?${sp}`,
      )
      conflicts.push(...result.content)
      totalPages = result.totalPages
      page += 1
      if (result.empty) break
    }

    return conflicts
  }

  // --- Conflicts ---
  async resolveConflict(id: string, resolution: string, reason?: string): Promise<AttendanceConflict> {
    return api.request(`${this.base}/conflicts/${id}/resolve`, {
      method: 'POST',
      body: JSON.stringify({ resolution, reason }),
    })
  }

  // --- Reference data (sections, terms, courses) ---
  async listSections(courseId?: string, termId?: string, page = 0, size = 100): Promise<ApiPage<Section>> {
    const sp = new URLSearchParams()
    if (courseId) sp.set('courseId', courseId)
    if (termId) sp.set('academicTermId', termId)
    sp.set('page', page.toString())
    sp.set('size', size.toString())
    return api.request(`/sections?${sp}`)
  }

  async listTerms(active = true): Promise<AcademicTerm[]> {
    return api.request(`/academic-terms?active=${active}`)
  }

  async listCourses(departmentId?: string, page = 0, size = 100): Promise<ApiPage<Course>> {
    const sp = new URLSearchParams()
    if (departmentId) sp.set('departmentId', departmentId)
    sp.set('page', page.toString())
    sp.set('size', size.toString())
    return api.request(`/courses?${sp}`)
  }

  // --- Dashboard ---
  async getDashboardStats(): Promise<DashboardStats> {
    return api.request(`${this.base}/dashboard/stats`)
  }

  async getDashboardTrend(): Promise<{ points: Array<{ month: string; averageAttendance: number; totalRecords: number; presentCount: number }> }> {
    return api.request(`${this.base}/dashboard/trend`)
  }

  async getPersonalDashboard(): Promise<import('@/types/attendance').AttendanceSummary | null> {
    try {
      return await api.request(`${this.base}/dashboard/me`)
    } catch {
      return null
    }
  }
}

export const attendanceApi = new AttendanceApi()
