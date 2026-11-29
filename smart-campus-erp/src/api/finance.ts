import { api } from './client';
import type {
  FinanceDashboardDTO,
  StudentFinanceSummaryDTO,
  OverdueStudentDTO,
  FeeStructureDTO,
  CreateFeeStructureRequest,
  StudentFeeAssignmentDTO,
  AssignFeeRequest,
  BulkAssignFeeRequest,
  InvoiceDTO,
  PaymentDTO,
  RecordPaymentRequest,
  ReceiptDTO,
  ScholarshipDTO,
  CreateScholarshipRequest,
  FeeWaiverDTO,
  ApplyWaiverRequest,
  FinanceAuditLogDTO,
} from '../types/finance';

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

class FinanceApi {
  // Institutional Dashboard
  async getDashboard(deptId?: string): Promise<FinanceDashboardDTO> {
    const q = deptId ? `?deptId=${encodeURIComponent(deptId)}` : '';
    return api.request<FinanceDashboardDTO>(`/finance/dashboard${q}`);
  }

  // Student Finance Summaries
  async getMySummary(): Promise<StudentFinanceSummaryDTO> {
    return api.request<StudentFinanceSummaryDTO>('/finance/me');
  }

  async getStudentSummary(studentId: string): Promise<StudentFinanceSummaryDTO> {
    return api.request<StudentFinanceSummaryDTO>(`/finance/students/${encodeURIComponent(studentId)}`);
  }

  async getOverdueStudents(deptId?: string, minAmount?: number): Promise<OverdueStudentDTO[]> {
    const q = new URLSearchParams();
    if (deptId) q.set('deptId', deptId);
    if (minAmount !== undefined) q.set('minAmount', minAmount.toString());
    const query = q.toString() ? `?${q.toString()}` : '';
    return api.request<OverdueStudentDTO[]>(`/finance/overdue${query}`);
  }

  async getAuditLogs(page = 0, size = 20): Promise<PageResponse<FinanceAuditLogDTO>> {
    return api.request<PageResponse<FinanceAuditLogDTO>>(`/finance/audit-log?page=${page}&size=${size}`);
  }

  // Fee Structures
  async getFeeStructures(params?: { termId?: string; deptId?: string; feeType?: string; active?: boolean; page?: number; size?: number }): Promise<PageResponse<FeeStructureDTO>> {
    const q = new URLSearchParams();
    if (params?.termId) q.set('termId', params.termId);
    if (params?.deptId) q.set('deptId', params.deptId);
    if (params?.feeType) q.set('feeType', params.feeType);
    if (params?.active !== undefined) q.set('active', params.active.toString());
    if (params?.page !== undefined) q.set('page', params.page.toString());
    if (params?.size !== undefined) q.set('size', params.size.toString());
    const query = q.toString() ? `?${q.toString()}` : '';
    return api.request<PageResponse<FeeStructureDTO>>(`/fees/structures${query}`);
  }

  async getFeeStructure(id: string): Promise<FeeStructureDTO> {
    return api.request<FeeStructureDTO>(`/fees/structures/${encodeURIComponent(id)}`);
  }

  async createFeeStructure(req: CreateFeeStructureRequest): Promise<FeeStructureDTO> {
    return api.request<FeeStructureDTO>('/fees/structures', {
      method: 'POST',
      body: JSON.stringify(req),
    });
  }

  async updateFeeStructure(id: string, req: CreateFeeStructureRequest): Promise<FeeStructureDTO> {
    return api.request<FeeStructureDTO>(`/fees/structures/${encodeURIComponent(id)}`, {
      method: 'PUT',
      body: JSON.stringify(req),
    });
  }

  async deleteFeeStructure(id: string): Promise<void> {
    return api.request<void>(`/fees/structures/${encodeURIComponent(id)}`, {
      method: 'DELETE',
    });
  }

  // Assignments
  async assignFee(req: AssignFeeRequest): Promise<StudentFeeAssignmentDTO> {
    return api.request<StudentFeeAssignmentDTO>('/fees/assignments', {
      method: 'POST',
      body: JSON.stringify(req),
    });
  }

  async bulkAssignFee(req: BulkAssignFeeRequest): Promise<StudentFeeAssignmentDTO[]> {
    return api.request<StudentFeeAssignmentDTO[]>('/fees/assignments/bulk', {
      method: 'POST',
      body: JSON.stringify(req),
    });
  }

  // Invoices
  async getInvoices(params?: { studentId?: string; status?: string; deptId?: string; page?: number; size?: number }): Promise<PageResponse<InvoiceDTO>> {
    const q = new URLSearchParams();
    if (params?.studentId) q.set('studentId', params.studentId);
    if (params?.status) q.set('status', params.status);
    if (params?.deptId) q.set('deptId', params.deptId);
    if (params?.page !== undefined) q.set('page', params.page.toString());
    if (params?.size !== undefined) q.set('size', params.size.toString());
    const query = q.toString() ? `?${q.toString()}` : '';
    return api.request<PageResponse<InvoiceDTO>>(`/invoices${query}`);
  }

  async getMyInvoices(): Promise<InvoiceDTO[]> {
    return api.request<InvoiceDTO[]>('/invoices/me');
  }

  async getInvoice(id: string): Promise<InvoiceDTO> {
    return api.request<InvoiceDTO>(`/invoices/${encodeURIComponent(id)}`);
  }

  async getStudentInvoices(studentId: string): Promise<InvoiceDTO[]> {
    return api.request<InvoiceDTO[]>(`/invoices/student/${encodeURIComponent(studentId)}`);
  }

  // Payments & Receipts
  async recordPayment(req: RecordPaymentRequest): Promise<PaymentDTO> {
    return api.request<PaymentDTO>('/payments', {
      method: 'POST',
      body: JSON.stringify(req),
    });
  }

  async getPayments(params?: { studentId?: string; method?: string; status?: string; page?: number; size?: number }): Promise<PageResponse<PaymentDTO>> {
    const q = new URLSearchParams();
    if (params?.studentId) q.set('studentId', params.studentId);
    if (params?.method) q.set('method', params.method);
    if (params?.status) q.set('status', params.status);
    if (params?.page !== undefined) q.set('page', params.page.toString());
    if (params?.size !== undefined) q.set('size', params.size.toString());
    const query = q.toString() ? `?${q.toString()}` : '';
    return api.request<PageResponse<PaymentDTO>>(`/payments${query}`);
  }

  async getMyPayments(): Promise<PaymentDTO[]> {
    return api.request<PaymentDTO[]>('/payments/me');
  }

  async getPayment(id: string): Promise<PaymentDTO> {
    return api.request<PaymentDTO>(`/payments/${encodeURIComponent(id)}`);
  }

  async getReceipt(id: string): Promise<ReceiptDTO> {
    return api.request<ReceiptDTO>(`/receipts/${encodeURIComponent(id)}`);
  }

  async getReceiptByNumber(receiptNumber: string): Promise<ReceiptDTO> {
    return api.request<ReceiptDTO>(`/receipts/number/${encodeURIComponent(receiptNumber)}`);
  }

  // Scholarships & Waivers
  async grantScholarship(req: CreateScholarshipRequest): Promise<ScholarshipDTO> {
    return api.request<ScholarshipDTO>('/scholarships', {
      method: 'POST',
      body: JSON.stringify(req),
    });
  }

  async applyWaiver(req: ApplyWaiverRequest): Promise<FeeWaiverDTO> {
    return api.request<FeeWaiverDTO>('/scholarships/waivers', {
      method: 'POST',
      body: JSON.stringify(req),
    });
  }

  async getScholarships(status?: string): Promise<ScholarshipDTO[]> {
    const q = status ? `?status=${encodeURIComponent(status)}` : '';
    return api.request<ScholarshipDTO[]>(`/scholarships${q}`);
  }

  async getStudentScholarships(studentId: string): Promise<ScholarshipDTO[]> {
    return api.request<ScholarshipDTO[]>(`/scholarships/student/${encodeURIComponent(studentId)}`);
  }

  async getStudentWaivers(studentId: string): Promise<FeeWaiverDTO[]> {
    return api.request<FeeWaiverDTO[]>(`/scholarships/waivers/student/${encodeURIComponent(studentId)}`);
  }
}

export const financeApi = new FinanceApi();
