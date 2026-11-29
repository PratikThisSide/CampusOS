import { api } from '@/api/client'
import type {
  AcademicRiskAssessmentDTO,
  AcademicRiskSummaryDTO,
  RiskPolicyDTO,
  RiskLevel,
} from '@/types/academicRisk'

class AcademicRiskApi {
  private base = '/academic-risk'

  async calculateRisk(studentId: string, termId?: string): Promise<AcademicRiskAssessmentDTO> {
    const query = termId ? `?studentId=${studentId}&termId=${termId}` : `?studentId=${studentId}`
    return api.request<AcademicRiskAssessmentDTO>(`${this.base}/calculate${query}`, {
      method: 'POST',
    })
  }

  async getLatestStudentRisk(studentId: string): Promise<AcademicRiskAssessmentDTO | null> {
    try {
      return await api.request<AcademicRiskAssessmentDTO>(`${this.base}/student/${studentId}/latest`)
    } catch {
      return null
    }
  }

  async getStudentRiskHistory(
    studentId: string,
    page = 0,
    size = 10
  ): Promise<{ content: AcademicRiskAssessmentDTO[]; totalElements: number }> {
    return api.request<{ content: AcademicRiskAssessmentDTO[]; totalElements: number }>(
      `${this.base}/student/${studentId}/history?page=${page}&size=${size}`
    )
  }

  async getAssessmentById(assessmentId: string): Promise<AcademicRiskAssessmentDTO> {
    return api.request<AcademicRiskAssessmentDTO>(`${this.base}/assessments/${assessmentId}`)
  }

  async getRiskSummary(): Promise<AcademicRiskSummaryDTO> {
    return api.request<AcademicRiskSummaryDTO>(`${this.base}/summary`)
  }

  async getScopedStudents(
    riskLevel?: RiskLevel,
    departmentId?: string,
    page = 0,
    size = 20
  ): Promise<{ content: AcademicRiskAssessmentDTO[]; totalElements: number }> {
    const params = new URLSearchParams()
    if (riskLevel) params.append('riskLevel', riskLevel)
    if (departmentId) params.append('departmentId', departmentId)
    params.append('page', page.toString())
    params.append('size', size.toString())
    return api.request<{ content: AcademicRiskAssessmentDTO[]; totalElements: number }>(
      `${this.base}/students?${params.toString()}`
    )
  }

  async getActivePolicy(): Promise<RiskPolicyDTO> {
    return api.request<RiskPolicyDTO>(`${this.base}/policy/active`)
  }
}

export const academicRiskApi = new AcademicRiskApi()
