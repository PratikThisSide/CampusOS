import { api } from './client';
import type {
  AcademicCase,
  AcademicCaseDetail,
  FacultyCandidate,
  AiAssignmentRecommendation,
  FactorEffectiveness,
  AiCaseSummary,
  FacultyWorkload,
  InterventionAnalytics,
  ReopenInterventionRequest,
  CaseNoteRequest,
  InterventionHealth,
  InterventionStatus,
  InterventionPriority,
  InterventionType,
} from '../types/caseManagement';

export const caseManagementApi = {
  getCases: (params?: {
    studentId?: string;
    departmentId?: string;
    status?: InterventionStatus;
    priority?: InterventionPriority;
    type?: InterventionType;
    health?: InterventionHealth;
    facultyId?: string;
    overdueOnly?: boolean;
    recurringOnly?: boolean;
    search?: string;
    page?: number;
    size?: number;
  }) => {
    const sp = new URLSearchParams();
    if (params?.studentId) sp.set('studentId', params.studentId);
    if (params?.departmentId) sp.set('departmentId', params.departmentId);
    if (params?.status) sp.set('status', params.status);
    if (params?.priority) sp.set('priority', params.priority);
    if (params?.type) sp.set('type', params.type);
    if (params?.health) sp.set('health', params.health);
    if (params?.facultyId) sp.set('facultyId', params.facultyId);
    if (params?.overdueOnly !== undefined) sp.set('overdueOnly', String(params.overdueOnly));
    if (params?.recurringOnly !== undefined) sp.set('recurringOnly', String(params.recurringOnly));
    if (params?.search) sp.set('search', params.search);
    if (params?.page !== undefined) sp.set('page', String(params.page));
    if (params?.size !== undefined) sp.set('size', String(params.size));
    const qs = sp.toString();
    return api.request<{ content: AcademicCase[]; totalElements: number; totalPages: number }>(
      `/academic-cases${qs ? `?${qs}` : ''}`
    );
  },

  getCaseDetail: (id: string) =>
    api.request<AcademicCaseDetail>(`/academic-cases/${id}`),

  getCandidates: (id: string) =>
    api.request<FacultyCandidate[]>(`/academic-cases/${id}/candidates`),

  recommendAssignment: (id: string) =>
    api.request<AiAssignmentRecommendation>(`/academic-cases/${id}/recommend-assign`),

  reopenCase: (id: string, data: ReopenInterventionRequest) =>
    api.request<AcademicCase>(`/academic-cases/${id}/reopen`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  getEffectiveness: (id: string) =>
    api.request<FactorEffectiveness[]>(`/academic-cases/${id}/effectiveness`),

  getAiSummary: (id: string) =>
    api.request<AiCaseSummary>(`/academic-cases/${id}/ai-summary`),

  addNote: (id: string, data: CaseNoteRequest) =>
    api.request<AcademicCase>(`/academic-cases/${id}/notes`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  getAnalytics: () =>
    api.request<InterventionAnalytics>('/academic-cases/analytics'),

  getFacultyWorkloads: () =>
    api.request<FacultyWorkload[]>('/academic-cases/workload'),
};
