import { api } from '@/api/client'
import type {
  ExamDTO,
  CreateExamRequest,
  ExamStatus,
  ExamType,
  ExamRegistrationDTO,
  MarksEntryRowDTO,
  BatchMarksEntryRequest,
  ExamResultDTO,
  StudentTranscriptDTO,
  ExamAnalyticsDTO,
  AcademicRiskStudentDTO,
  ExamImportDTO,
  ExamImportRecordDTO,
  ExamColumnDetectionDTO,
  ExamColumnMappingDTO,
} from '@/types/exam'

class ExamApi {
  private baseExams = '/exams'
  private baseResults = '/results'

  async listExams(params?: {
    search?: string
    academicTermId?: string
    status?: ExamStatus
    page?: number
    size?: number
  }): Promise<{ content: ExamDTO[]; totalElements: number; totalPages: number }> {
    const q = new URLSearchParams()
    if (params?.search) q.set('search', params.search)
    if (params?.academicTermId) q.set('academicTermId', params.academicTermId)
    if (params?.status) q.set('status', params.status)
    if (params?.page !== undefined) q.set('page', params.page.toString())
    if (params?.size !== undefined) q.set('size', params.size.toString())
    const query = q.toString() ? `?${q.toString()}` : ''
    return api.request<{ content: ExamDTO[]; totalElements: number; totalPages: number }>(
      `${this.baseExams}${query}`
    )
  }

  async listExamsFiltered(params?: {
    termId?: string
    courseId?: string
    status?: ExamStatus
    examType?: ExamType
  }): Promise<ExamDTO[]> {
    const q = new URLSearchParams()
    if (params?.termId) q.set('termId', params.termId)
    if (params?.courseId) q.set('courseId', params.courseId)
    if (params?.status) q.set('status', params.status)
    if (params?.examType) q.set('examType', params.examType)
    const query = q.toString() ? `?${q.toString()}` : ''
    return api.request<ExamDTO[]>(`${this.baseExams}/filter${query}`)
  }

  async getExamById(id: string): Promise<ExamDTO> {
    return api.request<ExamDTO>(`${this.baseExams}/${id}`)
  }

  async createExam(payload: CreateExamRequest): Promise<ExamDTO> {
    return api.request<ExamDTO>(this.baseExams, {
      method: 'POST',
      body: JSON.stringify(payload),
    })
  }

  async updateExamStatus(id: string, status: ExamStatus, reason?: string): Promise<ExamDTO> {
    return api.request<ExamDTO>(`${this.baseExams}/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status, reason }),
    })
  }

  async getRegistrations(examId: string): Promise<ExamRegistrationDTO[]> {
    return api.request<ExamRegistrationDTO[]>(`${this.baseExams}/${examId}/registrations`)
  }

  async registerStudents(
    examId: string,
    payload: { sectionId?: string; studentIds?: string[] }
  ): Promise<ExamRegistrationDTO[]> {
    return api.request<ExamRegistrationDTO[]>(`${this.baseExams}/${examId}/registrations`, {
      method: 'POST',
      body: JSON.stringify(payload),
    })
  }

  async getExamAnalytics(examId: string): Promise<ExamAnalyticsDTO> {
    return api.request<ExamAnalyticsDTO>(`${this.baseExams}/${examId}/analytics`)
  }

  async getOverview(): Promise<Record<string, number>> {
    return api.request<Record<string, number>>(`${this.baseExams}/analytics/overview`)
  }

  // Marks Entry
  async getMarksGrid(examId: string): Promise<MarksEntryRowDTO[]> {
    return api.request<MarksEntryRowDTO[]>(`${this.baseExams}/${examId}/marks`)
  }

  async submitBatchMarks(examId: string, payload: BatchMarksEntryRequest): Promise<ExamResultDTO[]> {
    return api.request<ExamResultDTO[]>(`${this.baseExams}/${examId}/marks/batch`, {
      method: 'POST',
      body: JSON.stringify(payload),
    })
  }

  // Results & Transcript
  async getMyTranscript(): Promise<StudentTranscriptDTO> {
    return api.request<StudentTranscriptDTO>(`${this.baseResults}/me`)
  }

  async getStudentTranscript(studentId: string): Promise<StudentTranscriptDTO> {
    return api.request<StudentTranscriptDTO>(`${this.baseResults}/student/${studentId}`)
  }

  async processResults(examId: string): Promise<ExamDTO> {
    return api.request<ExamDTO>(`${this.baseResults}/${examId}/process`, {
      method: 'POST',
    })
  }

  async publishResults(examId: string): Promise<ExamDTO> {
    return api.request<ExamDTO>(`${this.baseResults}/${examId}/publish`, {
      method: 'POST',
    })
  }

  async getAcademicRiskStudents(termId?: string, threshold?: number): Promise<AcademicRiskStudentDTO[]> {
    const q = new URLSearchParams()
    if (termId) q.set('termId', termId)
    if (threshold !== undefined) q.set('threshold', threshold.toString())
    const query = q.toString() ? `?${q.toString()}` : ''
    return api.request<AcademicRiskStudentDTO[]>(`${this.baseResults}/analytics/risk-students${query}`)
  }

  // Import
  async detectColumns(file: File): Promise<ExamColumnDetectionDTO> {
    const formData = new FormData()
    formData.append('file', file)
    return api.request<ExamColumnDetectionDTO>(`${this.baseResults}/import/detect-columns`, {
      method: 'POST',
      body: formData,
    })
  }

  async uploadAndValidate(file: File, mapping: ExamColumnMappingDTO): Promise<ExamImportDTO> {
    const formData = new FormData()
    formData.append('file', file)
    formData.append(
      'mapping',
      new Blob([JSON.stringify(mapping)], { type: 'application/json' })
    )
    return api.request<ExamImportDTO>(`${this.baseResults}/import/upload`, {
      method: 'POST',
      body: formData,
    })
  }

  async getImportRecords(importId: string): Promise<ExamImportRecordDTO[]> {
    return api.request<ExamImportRecordDTO[]>(`${this.baseResults}/import/${importId}/records`)
  }

  async confirmImport(importId: string): Promise<ExamImportDTO> {
    return api.request<ExamImportDTO>(`${this.baseResults}/import/${importId}/confirm`, {
      method: 'POST',
    })
  }
}

export const examApi = new ExamApi()
