import { api, API_BASE } from './client';
import type {
  StudentDocument,
  DocumentCompleteness,
  RequestDocumentRequest,
  VerifyDocumentResponse,
  DocumentDashboard,
  DocumentStatus,
  DocumentType,
} from '../types/document';

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export const documentApi = {
  getMyDocuments: async (): Promise<StudentDocument[]> => {
    return api.request<StudentDocument[]>('/documents/me');
  },

  getMyCompleteness: async (): Promise<DocumentCompleteness> => {
    return api.request<DocumentCompleteness>('/documents/me/completeness');
  },

  getDocumentById: async (id: string): Promise<StudentDocument> => {
    return api.request<StudentDocument>(`/documents/${id}`);
  },

  downloadDocument: async (id: string, fileName: string): Promise<void> => {
    const token = api.getAccessToken() || localStorage.getItem('campus_access_token') || localStorage.getItem('token');
    const headers: Record<string, string> = {};
    if (token) headers['Authorization'] = `Bearer ${token}`;

    const res = await fetch(`${api.getBaseUrl() || API_BASE}/documents/${id}/download`, {
      method: 'GET',
      headers,
    });

    if (!res.ok) {
      throw new Error('Failed to download document');
    }

    const blob = await res.blob();
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = fileName || 'document.pdf';
    document.body.appendChild(a);
    a.click();
    window.URL.revokeObjectURL(url);
    document.body.removeChild(a);
  },

  requestDocument: async (req: RequestDocumentRequest): Promise<StudentDocument> => {
    return api.request<StudentDocument>('/documents/request', {
      method: 'POST',
      body: JSON.stringify(req),
    });
  },

  uploadDocument: async (formData: FormData): Promise<StudentDocument> => {
    const token = api.getAccessToken() || localStorage.getItem('campus_access_token') || localStorage.getItem('token');
    const headers: Record<string, string> = {};
    if (token) headers['Authorization'] = `Bearer ${token}`;

    const res = await fetch(`${api.getBaseUrl() || API_BASE}/documents/upload`, {
      method: 'POST',
      headers,
      body: formData,
    });

    if (!res.ok) {
      const errJson = await res.json().catch(() => ({}));
      throw new Error(errJson.message || 'Failed to upload document');
    }

    return res.json();
  },

  approveDocument: async (id: string, notes?: string): Promise<StudentDocument> => {
    return api.request<StudentDocument>(`/documents/${id}/approve`, {
      method: 'PATCH',
      body: JSON.stringify({ documentId: id, notes }),
    });
  },

  rejectDocument: async (id: string, rejectionReason: string): Promise<StudentDocument> => {
    return api.request<StudentDocument>(`/documents/${id}/reject`, {
      method: 'PATCH',
      body: JSON.stringify({ documentId: id, rejectionReason }),
    });
  },

  revokeDocument: async (id: string, revocationReason: string): Promise<StudentDocument> => {
    return api.request<StudentDocument>(`/documents/${id}/revoke`, {
      method: 'PATCH',
      body: JSON.stringify({ documentId: id, revocationReason }),
    });
  },

  getStudentDocuments: async (studentId: string): Promise<StudentDocument[]> => {
    return api.request<StudentDocument[]>(`/documents/students/${studentId}`);
  },

  getStudentCompleteness: async (studentId: string): Promise<DocumentCompleteness> => {
    return api.request<DocumentCompleteness>(`/documents/students/${studentId}/completeness`);
  },

  getPendingRequests: async (page = 0, size = 20): Promise<PageResponse<StudentDocument>> => {
    return api.request<PageResponse<StudentDocument>>(`/documents/admin/pending?page=${page}&size=${size}`);
  },

  searchDocuments: async (params: {
    status?: DocumentStatus;
    documentType?: DocumentType;
    query?: string;
    page?: number;
    size?: number;
  }): Promise<PageResponse<StudentDocument>> => {
    const q = new URLSearchParams();
    if (params.status) q.append('status', params.status);
    if (params.documentType) q.append('documentType', params.documentType);
    if (params.query) q.append('query', params.query);
    q.append('page', String(params.page || 0));
    q.append('size', String(params.size || 20));
    return api.request<PageResponse<StudentDocument>>(`/documents/admin/search?${q.toString()}`);
  },

  getDocumentDashboard: async (): Promise<DocumentDashboard> => {
    return api.request<DocumentDashboard>('/documents/admin/dashboard');
  },

  verifyDocument: async (verificationCode: string): Promise<VerifyDocumentResponse> => {
    return api.request<VerifyDocumentResponse>(`/documents/verify/${encodeURIComponent(verificationCode)}`);
  },
};
