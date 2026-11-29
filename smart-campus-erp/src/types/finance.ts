export type FeeType =
  | 'TUITION'
  | 'EXAMINATION'
  | 'LIBRARY'
  | 'HOSTEL'
  | 'TRANSPORT'
  | 'LABORATORY'
  | 'DEVELOPMENT'
  | 'SPORTS'
  | 'OTHER';

export type InvoiceStatus =
  | 'DRAFT'
  | 'ISSUED'
  | 'PARTIALLY_PAID'
  | 'PAID'
  | 'OVERDUE'
  | 'CANCELLED'
  | 'WAIVED';

export type PaymentMethod =
  | 'CREDIT_CARD'
  | 'DEBIT_CARD'
  | 'NET_BANKING'
  | 'UPI'
  | 'DEMAND_DRAFT'
  | 'CASH'
  | 'SCHOLARSHIP'
  | 'BANK_TRANSFER';

export type PaymentStatus =
  | 'INITIATED'
  | 'PENDING'
  | 'SUCCESS'
  | 'FAILED'
  | 'REFUNDED';

export type ScholarshipType =
  | 'MERIT'
  | 'NEED_BASED'
  | 'SPORTS'
  | 'STAFF_WARD'
  | 'GOVERNMENT'
  | 'ALUMNI';

export type FinancialRiskLevel = 'LOW' | 'MEDIUM' | 'HIGH';

export interface FeeStructureDTO {
  id: string;
  name: string;
  academicTermId: string;
  termName?: string;
  departmentId?: string;
  departmentName?: string;
  feeType: FeeType;
  amount: number;
  dueDate: string;
  description?: string;
  active: boolean;
  createdAt: string;
}

export interface CreateFeeStructureRequest {
  name: string;
  academicTermId: string;
  departmentId?: string;
  feeType: FeeType;
  amount: number;
  dueDate: string;
  description?: string;
  active?: boolean;
}

export interface StudentFeeAssignmentDTO {
  id: string;
  studentId: string;
  enrollmentNo: string;
  studentName: string;
  feeStructureId: string;
  feeStructureName: string;
  feeType: FeeType;
  originalAmount: number;
  scholarshipAmount: number;
  waiverAmount: number;
  lateFee: number;
  finalAmount: number;
  paidAmount: number;
  outstandingBalance: number;
  status: InvoiceStatus;
  dueDate: string;
  assignedAt: string;
}

export interface AssignFeeRequest {
  studentId: string;
  feeStructureId: string;
  customOriginalAmount?: number;
  customDueDate?: string;
}

export interface BulkAssignFeeRequest {
  feeStructureId: string;
  departmentId?: string;
  semester?: number;
  studentIds?: string[];
  customDueDate?: string;
}

export interface InvoiceDTO {
  id: string;
  invoiceNumber: string;
  studentId: string;
  enrollmentNo: string;
  studentName: string;
  departmentName?: string;
  assignmentId?: string;
  feeStructureName?: string;
  feeType?: FeeType;
  amount: number;
  paidAmount: number;
  outstandingBalance: number;
  dueDate: string;
  status: InvoiceStatus;
  issuedAt: string;
  paidAt?: string;
  notes?: string;
}

export interface PaymentDTO {
  id: string;
  invoiceId: string;
  invoiceNumber: string;
  studentId: string;
  enrollmentNo: string;
  studentName: string;
  amount: number;
  paymentMethod: PaymentMethod;
  transactionReference: string;
  paymentStatus: PaymentStatus;
  paidAt: string;
  recordedByUsername?: string;
  remarks?: string;
  receiptNumber?: string;
}

export interface RecordPaymentRequest {
  invoiceId?: string;
  studentId?: string;
  amount: number;
  paymentMethod: PaymentMethod;
  transactionReference?: string;
  remarks?: string;
}

export interface ReceiptDTO {
  id: string;
  receiptNumber: string;
  paymentId: string;
  invoiceNumber?: string;
  studentId?: string;
  enrollmentNo?: string;
  studentName?: string;
  departmentName?: string;
  amountPaid: number;
  paymentMethod: PaymentMethod;
  transactionReference?: string;
  remainingBalance: number;
  generatedAt: string;
  notes?: string;
  recordedByUsername?: string;
}

export interface ScholarshipDTO {
  id: string;
  studentId: string;
  enrollmentNo: string;
  studentName: string;
  departmentName?: string;
  name: string;
  type: ScholarshipType;
  amount?: number;
  percentage?: number;
  validFrom: string;
  validUntil?: string;
  status: string;
  approvedByUsername?: string;
  createdAt: string;
}

export interface CreateScholarshipRequest {
  studentId: string;
  name: string;
  type: ScholarshipType;
  amount?: number;
  percentage?: number;
  validFrom: string;
  validUntil?: string;
}

export interface FeeWaiverDTO {
  id: string;
  assignmentId: string;
  studentId: string;
  enrollmentNo: string;
  studentName: string;
  amount: number;
  reason: string;
  approvedByUsername?: string;
  approvedAt: string;
}

export interface ApplyWaiverRequest {
  assignmentId: string;
  amount: number;
  reason: string;
}

export interface CollectionTrendDTO {
  period: string;
  billedAmount: number;
  collectedAmount: number;
  projectedAmount: number;
}

export interface FeeCategoryBreakdownDTO {
  feeType: FeeType;
  categoryName: string;
  billedAmount: number;
  collectedAmount: number;
  outstandingAmount: number;
  collectionPercentage: number;
}

export interface DepartmentCollectionDTO {
  departmentId: string;
  departmentName: string;
  departmentCode: string;
  totalStudents: number;
  billedAmount: number;
  collectedAmount: number;
  outstandingAmount: number;
  collectionPercentage: number;
}

export interface OverdueStudentDTO {
  studentId: string;
  enrollmentNo: string;
  studentName: string;
  departmentName: string;
  semester: number;
  invoiceNumber: string;
  feeStructureName: string;
  overdueAmount: number;
  dueDate: string;
  daysOverdue: number;
  riskLevel: FinancialRiskLevel;
  riskFactors: string[];
}

export interface FinanceDashboardDTO {
  totalBilled: number;
  totalCollected: number;
  totalOutstanding: number;
  totalOverdue: number;
  collectionRate: number;
  totalInvoices: number;
  paidInvoicesCount: number;
  pendingInvoicesCount: number;
  overdueInvoicesCount: number;
  totalTransactionsCount: number;
  monthlyTrend: CollectionTrendDTO[];
  categoryBreakdown: FeeCategoryBreakdownDTO[];
  departmentCollections: DepartmentCollectionDTO[];
  topOverdueStudents: OverdueStudentDTO[];
  aiFinancialInsights: string[];
}

export interface StudentFinanceSummaryDTO {
  studentId: string;
  enrollmentNo: string;
  studentName: string;
  departmentName: string;
  semester: number;
  totalBilled: number;
  totalPaid: number;
  outstandingBalance: number;
  overdueBalance: number;
  nextDueDate?: string;
  riskLevel: FinancialRiskLevel;
  activeInvoices: InvoiceDTO[];
  recentPayments: PaymentDTO[];
  activeScholarships: ScholarshipDTO[];
  activeWaivers: FeeWaiverDTO[];
  aiFinancialInsights: string[];
}

export interface FinanceAuditLogDTO {
  id: string;
  actorUsername: string;
  entityType: string;
  entityId: string;
  action: string;
  oldValue?: string;
  newValue?: string;
  reason?: string;
  createdAt: string;
}
