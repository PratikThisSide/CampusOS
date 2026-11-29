import { api, type AiActionDTO } from '@/api/client'
import type {
  Classroom,
  TimeSlot,
  TimetableEntry,
  TimetableGrid,
  TimetableConflict,
  ClashDetectionSummary,
  CreateTimetableEntryPayload,
  UpdateTimetableEntryPayload,
  ResolveConflictPayload,
  ConflictStatus,
  ResolutionOption,
} from '@/types/timetable'

class TimetableApi {
  private base = '/timetable'

  async getSectionGrid(sectionId: string, termId?: string): Promise<TimetableGrid> {
    const params = new URLSearchParams()
    params.set('sectionId', sectionId)
    if (termId) params.set('termId', termId)
    return api.request<TimetableGrid>(`${this.base}/grid?${params.toString()}`)
  }

  async getFacultyGrid(facultyId: string, termId?: string): Promise<TimetableGrid> {
    const params = new URLSearchParams()
    if (termId) params.set('termId', termId)
    const q = params.toString() ? `?${params.toString()}` : ''
    return api.request<TimetableGrid>(`${this.base}/faculty/${facultyId}${q}`)
  }

  async getClassroomGrid(roomId: string, termId?: string): Promise<TimetableGrid> {
    const params = new URLSearchParams()
    if (termId) params.set('termId', termId)
    const q = params.toString() ? `?${params.toString()}` : ''
    return api.request<TimetableGrid>(`${this.base}/room/${roomId}${q}`)
  }

  async createEntry(payload: CreateTimetableEntryPayload): Promise<TimetableEntry> {
    return api.request<TimetableEntry>(`${this.base}/entries`, {
      method: 'POST',
      body: JSON.stringify(payload),
    })
  }

  async updateEntry(id: string, payload: UpdateTimetableEntryPayload): Promise<TimetableEntry> {
    return api.request<TimetableEntry>(`${this.base}/entries/${id}`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    })
  }

  async deleteEntry(id: string): Promise<void> {
    return api.request<void>(`${this.base}/entries/${id}`, {
      method: 'DELETE',
    })
  }

  async getConflicts(termId?: string, status?: ConflictStatus): Promise<TimetableConflict[]> {
    const params = new URLSearchParams()
    if (termId) params.set('termId', termId)
    if (status) params.set('status', status)
    const q = params.toString() ? `?${params.toString()}` : ''
    return api.request<TimetableConflict[]>(`${this.base}/conflicts${q}`)
  }

  async detectConflicts(termId?: string): Promise<ClashDetectionSummary> {
    const params = new URLSearchParams()
    if (termId) params.set('termId', termId)
    const q = params.toString() ? `?${params.toString()}` : ''
    return api.request<ClashDetectionSummary>(`${this.base}/conflicts/detect${q}`, {
      method: 'POST',
    })
  }

  async getResolutionSuggestions(conflictId: string): Promise<{
    conflictId: string
    conflictType: string
    severity: string
    description: string
    suggestionsCount: number
    suggestions: ResolutionOption[]
  }> {
    return api.request(`${this.base}/conflicts/${conflictId}/suggestions`)
  }

  async resolveConflict(conflictId: string, payload: ResolveConflictPayload): Promise<TimetableConflict> {
    return api.request<TimetableConflict>(`${this.base}/conflicts/${conflictId}/resolve`, {
      method: 'POST',
      body: JSON.stringify(payload),
    })
  }

  async getClassrooms(): Promise<Classroom[]> {
    return api.request<Classroom[]>(`${this.base}/classrooms`)
  }

  async getTimeSlots(): Promise<TimeSlot[]> {
    return api.request<TimeSlot[]>(`${this.base}/time-slots`)
  }

  // ---- Phase 10.2 Autonomous AI Endpoints ----

  async getAiConfig(): Promise<import('@/types/timetable').TimetableAiConfig> {
    return api.request(`${this.base}/ai/config`)
  }

  async updateAiConfig(payload: import('@/types/timetable').TimetableAiConfig): Promise<import('@/types/timetable').TimetableAiConfig> {
    return api.request(`${this.base}/ai/config`, {
      method: 'PUT',
      body: JSON.stringify(payload),
    })
  }

  async runAiAudit(termId?: string): Promise<import('@/types/timetable').TimetableAiAuditResult> {
    const params = new URLSearchParams()
    if (termId) params.set('termId', termId)
    const q = params.toString() ? `?${params.toString()}` : ''
    return api.request(`${this.base}/ai/audit${q}`, {
      method: 'POST',
    })
  }

  async triggerFacultyAbsence(facultyId: string, reason?: string): Promise<{
    id: string
    eventType: string
    status: string
  }> {
    const params = new URLSearchParams({ facultyId })
    if (reason) params.set('reason', reason)
    return api.request(`${this.base}/ai/vacancies/trigger?${params.toString()}`, {
      method: 'POST',
    })
  }

  async applySubstitution(entryId: string, substituteFacultyId: string, notes?: string): Promise<{
    success: boolean
    message: string
    previousFaculty: string
    newFaculty: string
  }> {
    const params = new URLSearchParams({ entryId, substituteFacultyId })
    if (notes) params.set('notes', notes)
    return api.request(`${this.base}/ai/resolve-clash?${params.toString()}`, {
      method: 'POST',
    })
  }

  async revertSubstitution(actionId: string, reason?: string): Promise<AiActionDTO> {
    const params = new URLSearchParams()
    if (reason) params.set('reason', reason)
    const q = params.toString() ? `?${params.toString()}` : ''
    return api.request<AiActionDTO>(`${this.base}/ai/revert/${actionId}${q}`, {
      method: 'POST',
    })
  }
}

export const timetableApi = new TimetableApi()

