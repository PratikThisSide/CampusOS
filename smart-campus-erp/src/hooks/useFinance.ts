import { useState, useEffect, useCallback } from 'react';
import { financeApi, type PageResponse } from '../api/finance';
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
  ScholarshipDTO,
  CreateScholarshipRequest,
  FeeWaiverDTO,
  ApplyWaiverRequest,
  FinanceAuditLogDTO,
} from '../types/finance';

export function useFinanceDashboard(deptId?: string) {
  const [data, setData] = useState<FinanceDashboardDTO | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await financeApi.getDashboard(deptId);
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch dashboard');
    } finally {
      setIsLoading(false);
    }
  }, [deptId]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useMyFinanceSummary() {
  const [data, setData] = useState<StudentFinanceSummaryDTO | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await financeApi.getMySummary();
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch my finance summary');
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useOverdueStudents(deptId?: string, minAmount?: number) {
  const [data, setData] = useState<OverdueStudentDTO[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await financeApi.getOverdueStudents(deptId, minAmount);
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch overdue students');
    } finally {
      setIsLoading(false);
    }
  }, [deptId, minAmount]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useFeeStructures(params?: { termId?: string; deptId?: string; feeType?: string; active?: boolean; page?: number; size?: number }) {
  const { termId, deptId, feeType, active, page, size } = params ?? {};
  const [data, setData] = useState<PageResponse<FeeStructureDTO> | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await financeApi.getFeeStructures({ termId, deptId, feeType, active, page, size });
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch fee structures');
    } finally {
      setIsLoading(false);
    }
  }, [termId, deptId, feeType, active, page, size]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useInvoices(params?: { studentId?: string; status?: string; deptId?: string; page?: number; size?: number }) {
  const { studentId, status, deptId, page, size } = params ?? {};
  const [data, setData] = useState<PageResponse<InvoiceDTO> | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await financeApi.getInvoices({ studentId, status, deptId, page, size });
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch invoices');
    } finally {
      setIsLoading(false);
    }
  }, [studentId, status, deptId, page, size]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function usePayments(params?: { studentId?: string; method?: string; status?: string; page?: number; size?: number }) {
  const { studentId, method, status, page, size } = params ?? {};
  const [data, setData] = useState<PageResponse<PaymentDTO> | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await financeApi.getPayments({ studentId, method, status, page, size });
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch payments');
    } finally {
      setIsLoading(false);
    }
  }, [studentId, method, status, page, size]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useFinanceAuditLogs(page = 0, size = 20) {
  const [data, setData] = useState<PageResponse<FinanceAuditLogDTO> | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await financeApi.getAuditLogs(page, size);
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch audit logs');
    } finally {
      setIsLoading(false);
    }
  }, [page, size]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

// Mutation Hook Wrappers
export function useRecordPayment() {
  const [isPending, setIsPending] = useState(false);
  const mutateAsync = async (req: RecordPaymentRequest): Promise<PaymentDTO> => {
    setIsPending(true);
    try {
      return await financeApi.recordPayment(req);
    } finally {
      setIsPending(false);
    }
  };
  return { mutateAsync, isPending };
}

export function useCreateFeeStructure() {
  const [isPending, setIsPending] = useState(false);
  const mutateAsync = async (req: CreateFeeStructureRequest): Promise<FeeStructureDTO> => {
    setIsPending(true);
    try {
      return await financeApi.createFeeStructure(req);
    } finally {
      setIsPending(false);
    }
  };
  return { mutateAsync, isPending };
}

export function useAssignFee() {
  const [isPending, setIsPending] = useState(false);
  const mutateAsync = async (req: AssignFeeRequest): Promise<StudentFeeAssignmentDTO> => {
    setIsPending(true);
    try {
      return await financeApi.assignFee(req);
    } finally {
      setIsPending(false);
    }
  };
  return { mutateAsync, isPending };
}

export function useBulkAssignFee() {
  const [isPending, setIsPending] = useState(false);
  const mutateAsync = async (req: BulkAssignFeeRequest): Promise<StudentFeeAssignmentDTO[]> => {
    setIsPending(true);
    try {
      return await financeApi.bulkAssignFee(req);
    } finally {
      setIsPending(false);
    }
  };
  return { mutateAsync, isPending };
}

export function useGrantScholarship() {
  const [isPending, setIsPending] = useState(false);
  const mutateAsync = async (req: CreateScholarshipRequest): Promise<ScholarshipDTO> => {
    setIsPending(true);
    try {
      return await financeApi.grantScholarship(req);
    } finally {
      setIsPending(false);
    }
  };
  return { mutateAsync, isPending };
}

export function useApplyWaiver() {
  const [isPending, setIsPending] = useState(false);
  const mutateAsync = async (req: ApplyWaiverRequest): Promise<FeeWaiverDTO> => {
    setIsPending(true);
    try {
      return await financeApi.applyWaiver(req);
    } finally {
      setIsPending(false);
    }
  };
  return { mutateAsync, isPending };
}
