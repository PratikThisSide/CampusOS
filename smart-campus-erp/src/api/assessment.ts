import { api } from '@/api/client'
import type {
  AssessmentSchemeDTO,
  AssessmentComponentDTO,
  StudentAssessmentMarkDTO,
  BulkMarksEntryRequest,
  AcademicProgressionDTO,
  TranscriptVersionDTO,
  AcademicAnomalyDTO,
  StudentAcademicInsightDTO,
  PublicTranscriptVerificationDTO,
  ResultWorkflowActionRequest,
} from '@/types/assessment'
import type { ExamDTO } from '@/types/exam'

class AssessmentApi {
  private baseAssessment = '/assessment'
  private baseWorkflow = '/results/workflow'
  private baseVerification = '/verification/transcript'

  async getSchemesByCourse(courseId: string): Promise<AssessmentSchemeDTO[]> {
    return api.request<AssessmentSchemeDTO[]>(`${this.baseAssessment}/schemes?courseId=${courseId}`)
  }

  async getSchemeById(id: string): Promise<AssessmentSchemeDTO> {
    return api.request<AssessmentSchemeDTO>(`${this.baseAssessment}/schemes/${id}`)
  }

  async createScheme(data: Partial<AssessmentSchemeDTO>): Promise<AssessmentSchemeDTO> {
    return api.request<AssessmentSchemeDTO>(`${this.baseAssessment}/schemes`, {
      method: 'POST',
      body: JSON.stringify(data),
    })
  }

  async addComponent(schemeId: string, data: Partial<AssessmentComponentDTO>): Promise<AssessmentSchemeDTO> {
    return api.request<AssessmentSchemeDTO>(`${this.baseAssessment}/schemes/${schemeId}/components`, {
      method: 'POST',
      body: JSON.stringify(data),
    })
  }

  async getMarksByComponent(componentId: string): Promise<StudentAssessmentMarkDTO[]> {
    return api.request<StudentAssessmentMarkDTO[]>(`${this.baseAssessment}/marks?componentId=${componentId}`)
  }

  async getStudentCourseMarks(studentId: string, courseId: string, termId: string): Promise<StudentAssessmentMarkDTO[]> {
    return api.request<StudentAssessmentMarkDTO[]>(
      `${this.baseAssessment}/marks/student?studentId=${studentId}&courseId=${courseId}&termId=${termId}`
    )
  }

  async recordBulkMarks(data: BulkMarksEntryRequest): Promise<StudentAssessmentMarkDTO[]> {
    return api.request<StudentAssessmentMarkDTO[]>(`${this.baseAssessment}/marks/bulk`, {
      method: 'POST',
      body: JSON.stringify(data),
    })
  }

  // Workflow Actions
  async executeWorkflowAction(data: ResultWorkflowActionRequest): Promise<ExamDTO> {
    return api.request<ExamDTO>(`${this.baseWorkflow}/action`, {
      method: 'POST',
      body: JSON.stringify(data),
    })
  }

  // Anomalies
  async getAnomalies(params?: { examId?: string; courseId?: string; status?: string }): Promise<AcademicAnomalyDTO[]> {
    const q = new URLSearchParams()
    if (params?.examId) q.set('examId', params.examId)
    if (params?.courseId) q.set('courseId', params.courseId)
    if (params?.status) q.set('status', params.status)
    const query = q.toString() ? `?${q.toString()}` : ''
    return api.request<AcademicAnomalyDTO[]>(`${this.baseWorkflow}/anomalies${query}`)
  }

  async resolveAnomaly(id: string, notes?: string): Promise<AcademicAnomalyDTO> {
    const query = notes ? `?notes=${encodeURIComponent(notes)}` : ''
    return api.request<AcademicAnomalyDTO>(`${this.baseWorkflow}/anomalies/${id}/resolve${query}`, {
      method: 'POST',
    })
  }

  // Progression
  async getProgression(studentId: string): Promise<AcademicProgressionDTO[]> {
    return api.request<AcademicProgressionDTO[]>(`${this.baseWorkflow}/progression/${studentId}`)
  }

  async evaluateProgression(studentId: string, academicTermId: string): Promise<AcademicProgressionDTO> {
    return api.request<AcademicProgressionDTO>(
      `${this.baseWorkflow}/progression/evaluate?studentId=${studentId}&academicTermId=${academicTermId}`,
      { method: 'POST' }
    )
  }

  // Transcripts
  async getTranscriptVersions(studentId: string): Promise<TranscriptVersionDTO[]> {
    return api.request<TranscriptVersionDTO[]>(`${this.baseWorkflow}/transcripts/versions/${studentId}`)
  }

  async generateTranscript(studentId: string, reason?: string): Promise<TranscriptVersionDTO> {
    const query = reason ? `&reason=${encodeURIComponent(reason)}` : ''
    return api.request<TranscriptVersionDTO>(`${this.baseWorkflow}/transcripts/generate?studentId=${studentId}${query}`, {
      method: 'POST',
    })
  }

  // AI Insights
  async getStudentAcademicInsights(studentId: string): Promise<StudentAcademicInsightDTO> {
    return api.request<StudentAcademicInsightDTO>(`${this.baseWorkflow}/student/${studentId}/insights`)
  }

  // Public Verification
  async verifyTranscriptPublic(verificationCode: string): Promise<PublicTranscriptVerificationDTO> {
    return api.request<PublicTranscriptVerificationDTO>(`${this.baseVerification}/${verificationCode}`)
  }
}

export const assessmentApi = new AssessmentApi()
