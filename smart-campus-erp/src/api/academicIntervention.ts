import { api } from './client';
import type {
  AcademicIntervention,
  InterventionEvent,
  InterventionRecommendation,
  InterventionSummary,
  CreateInterventionRequest,
  AssignInterventionRequest,
  InterventionActionRequest,
  InterventionStatus,
  InterventionPriority,
  InterventionType,
} from '../types/academicIntervention';

export const academicInterventionApi = {
  getRecommendations: (studentId: string) =>
    api.request<InterventionRecommendation[]>(`/academic-interventions/recommend/${studentId}`),

  createIntervention: (data: CreateInterventionRequest) =>
    api.request<AcademicIntervention>('/academic-interventions/create', {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  getInterventionById: (id: string) =>
    api.request<AcademicIntervention>(`/academic-interventions/${id}`),

  getStudentInterventions: (studentId: string) =>
    api.request<AcademicIntervention[]>(`/academic-interventions/student/${studentId}`),

  getFilteredInterventions: (params: {
    studentId?: string;
    departmentId?: string;
    status?: InterventionStatus;
    priority?: InterventionPriority;
    type?: InterventionType;
    facultyId?: string;
    overdueOnly?: boolean;
    page?: number;
    size?: number;
  }) => {
    const sp = new URLSearchParams();
    if (params.studentId) sp.set('studentId', params.studentId);
    if (params.departmentId) sp.set('departmentId', params.departmentId);
    if (params.status) sp.set('status', params.status);
    if (params.priority) sp.set('priority', params.priority);
    if (params.type) sp.set('type', params.type);
    if (params.facultyId) sp.set('facultyId', params.facultyId);
    if (params.overdueOnly !== undefined) sp.set('overdueOnly', String(params.overdueOnly));
    if (params.page !== undefined) sp.set('page', String(params.page));
    if (params.size !== undefined) sp.set('size', String(params.size));
    const qs = sp.toString();
    return api.request<{ content: AcademicIntervention[]; totalElements: number; totalPages: number }>(
      `/academic-interventions${qs ? `?${qs}` : ''}`
    );
  },

  getSummary: () =>
    api.request<InterventionSummary>('/academic-interventions/summary'),

  getEvents: (id: string) =>
    api.request<InterventionEvent[]>(`/academic-interventions/${id}/events`),

  assign: (id: string, data: AssignInterventionRequest) =>
    api.request<AcademicIntervention>(`/academic-interventions/${id}/assign`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  acknowledge: (id: string, data?: InterventionActionRequest) =>
    api.request<AcademicIntervention>(`/academic-interventions/${id}/acknowledge`, {
      method: 'POST',
      body: JSON.stringify(data || {}),
    }),

  start: (id: string, data?: InterventionActionRequest) =>
    api.request<AcademicIntervention>(`/academic-interventions/${id}/start`, {
      method: 'POST',
      body: JSON.stringify(data || {}),
    }),

  addProgress: (id: string, data: InterventionActionRequest) =>
    api.request<AcademicIntervention>(`/academic-interventions/${id}/progress`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  complete: (id: string, data?: InterventionActionRequest) =>
    api.request<AcademicIntervention>(`/academic-interventions/${id}/complete`, {
      method: 'POST',
      body: JSON.stringify(data || {}),
    }),

  escalate: (id: string, data: InterventionActionRequest) =>
    api.request<AcademicIntervention>(`/academic-interventions/${id}/escalate`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  reassess: (id: string, data?: InterventionActionRequest) =>
    api.request<AcademicIntervention>(`/academic-interventions/${id}/reassess`, {
      method: 'POST',
      body: JSON.stringify(data || {}),
    }),

  resolve: (id: string, data?: InterventionActionRequest) =>
    api.request<AcademicIntervention>(`/academic-interventions/${id}/resolve`, {
      method: 'POST',
      body: JSON.stringify(data || {}),
    }),

  cancel: (id: string, data?: InterventionActionRequest) =>
    api.request<AcademicIntervention>(`/academic-interventions/${id}/cancel`, {
      method: 'POST',
      body: JSON.stringify(data || {}),
    }),
};
