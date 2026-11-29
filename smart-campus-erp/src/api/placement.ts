import { api } from './client';
import type {
  CompanyDTO,
  CreateCompanyRequest,
  PlacementDriveDTO,
  CreateDriveRequest,
  PlacementApplicationDTO,
  ApplyDriveRequest,
  UpdateApplicationStageRequest,
  PlacementOfferDTO,
  CreateOfferRequest,
  RespondOfferRequest,
  StudentSkillProfileDTO,
  UpdateSkillProfileRequest,
  PlacementEligibilityDTO,
  PlacementDashboardDTO,
  StudentPlacementSummaryDTO,
  PlacementAuditLogDTO,
  DriveStatus,
  CompanyTier,
  ApplicationStage,
  OfferStatus,
} from '../types/placement';

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

class PlacementApi {
  // Institutional Dashboard
  async getDashboard(): Promise<PlacementDashboardDTO> {
    return api.request<PlacementDashboardDTO>('/placement/dashboard');
  }

  // Student Placement Summaries
  async getMySummary(): Promise<StudentPlacementSummaryDTO> {
    return api.request<StudentPlacementSummaryDTO>('/placement/me');
  }

  async getStudentSummary(studentId: string): Promise<StudentPlacementSummaryDTO> {
    return api.request<StudentPlacementSummaryDTO>(`/placement/students/${encodeURIComponent(studentId)}`);
  }

  // Companies
  async listCompanies(tier?: CompanyTier, page = 0, size = 20): Promise<PageResponse<CompanyDTO>> {
    const params = new URLSearchParams();
    if (tier) params.set('tier', tier);
    params.set('page', page.toString());
    params.set('size', size.toString());
    return api.request<PageResponse<CompanyDTO>>(`/placement/companies?${params.toString()}`);
  }

  async getCompany(id: string): Promise<CompanyDTO> {
    return api.request<CompanyDTO>(`/placement/companies/${encodeURIComponent(id)}`);
  }

  async createCompany(req: CreateCompanyRequest): Promise<CompanyDTO> {
    return api.request<CompanyDTO>('/placement/companies', {
      method: 'POST',
      body: JSON.stringify(req),
    });
  }

  // Drives
  async listDrives(status?: DriveStatus, page = 0, size = 20): Promise<PageResponse<PlacementDriveDTO>> {
    const params = new URLSearchParams();
    if (status) params.set('status', status);
    params.set('page', page.toString());
    params.set('size', size.toString());
    return api.request<PageResponse<PlacementDriveDTO>>(`/placement/drives?${params.toString()}`);
  }

  async getDrive(id: string): Promise<PlacementDriveDTO> {
    return api.request<PlacementDriveDTO>(`/placement/drives/${encodeURIComponent(id)}`);
  }

  async createDrive(req: CreateDriveRequest): Promise<PlacementDriveDTO> {
    return api.request<PlacementDriveDTO>('/placement/drives', {
      method: 'POST',
      body: JSON.stringify(req),
    });
  }

  async checkEligibility(driveId: string, studentId?: string): Promise<PlacementEligibilityDTO> {
    const q = studentId ? `?studentId=${encodeURIComponent(studentId)}` : '';
    return api.request<PlacementEligibilityDTO>(`/placement/drives/${encodeURIComponent(driveId)}/eligibility${q}`);
  }

  async applyForDrive(driveId: string, req?: ApplyDriveRequest): Promise<PlacementApplicationDTO> {
    return api.request<PlacementApplicationDTO>(`/placement/drives/${encodeURIComponent(driveId)}/apply`, {
      method: 'POST',
      body: JSON.stringify(req || {}),
    });
  }

  // Applications
  async listApplications(driveId?: string, stage?: ApplicationStage, page = 0, size = 20): Promise<PageResponse<PlacementApplicationDTO>> {
    const params = new URLSearchParams();
    if (driveId) params.set('driveId', driveId);
    if (stage) params.set('stage', stage);
    params.set('page', page.toString());
    params.set('size', size.toString());
    return api.request<PageResponse<PlacementApplicationDTO>>(`/placement/applications?${params.toString()}`);
  }

  async getMyApplications(): Promise<PlacementApplicationDTO[]> {
    return api.request<PlacementApplicationDTO[]>('/placement/applications/me');
  }

  async updateApplicationStage(id: string, req: UpdateApplicationStageRequest): Promise<PlacementApplicationDTO> {
    return api.request<PlacementApplicationDTO>(`/placement/applications/${encodeURIComponent(id)}/stage`, {
      method: 'PUT',
      body: JSON.stringify(req),
    });
  }

  // Offers
  async listOffers(status?: OfferStatus, page = 0, size = 20): Promise<PageResponse<PlacementOfferDTO>> {
    const params = new URLSearchParams();
    if (status) params.set('status', status);
    params.set('page', page.toString());
    params.set('size', size.toString());
    return api.request<PageResponse<PlacementOfferDTO>>(`/placement/offers?${params.toString()}`);
  }

  async getMyOffers(): Promise<PlacementOfferDTO[]> {
    return api.request<PlacementOfferDTO[]>('/placement/offers/me');
  }

  async createOffer(req: CreateOfferRequest): Promise<PlacementOfferDTO> {
    return api.request<PlacementOfferDTO>('/placement/offers', {
      method: 'POST',
      body: JSON.stringify(req),
    });
  }

  async respondOffer(id: string, req: RespondOfferRequest): Promise<PlacementOfferDTO> {
    return api.request<PlacementOfferDTO>(`/placement/offers/${encodeURIComponent(id)}/respond`, {
      method: 'PUT',
      body: JSON.stringify(req),
    });
  }

  async verifyOffer(id: string): Promise<PlacementOfferDTO> {
    return api.request<PlacementOfferDTO>(`/placement/offers/${encodeURIComponent(id)}/verify`, {
      method: 'PUT',
    });
  }

  // Skill Profiles & Readiness
  async getMySkillProfile(): Promise<StudentSkillProfileDTO> {
    return api.request<StudentSkillProfileDTO>('/placement/skills/me');
  }

  async updateMySkillProfile(req: UpdateSkillProfileRequest): Promise<StudentSkillProfileDTO> {
    return api.request<StudentSkillProfileDTO>('/placement/skills/me', {
      method: 'PUT',
      body: JSON.stringify(req),
    });
  }

  async getStudentSkillProfile(studentId: string): Promise<StudentSkillProfileDTO> {
    return api.request<StudentSkillProfileDTO>(`/placement/skills/${encodeURIComponent(studentId)}`);
  }

  async updateStudentSkillProfile(studentId: string, req: UpdateSkillProfileRequest): Promise<StudentSkillProfileDTO> {
    return api.request<StudentSkillProfileDTO>(`/placement/skills/${encodeURIComponent(studentId)}`, {
      method: 'PUT',
      body: JSON.stringify(req),
    });
  }

  // Audit Logs
  async getAuditLogs(page = 0, size = 20): Promise<PageResponse<PlacementAuditLogDTO>> {
    return api.request<PageResponse<PlacementAuditLogDTO>>(`/placement/audit-log?page=${page}&size=${size}`);
  }
}

export const placementApi = new PlacementApi();
