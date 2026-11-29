// Student Document Center TypeScript Types

export type DocumentType =
  | 'CLASS_10_MARKSHEET'
  | 'CLASS_12_MARKSHEET'
  | 'SEMESTER_1_MARKSHEET'
  | 'SEMESTER_2_MARKSHEET'
  | 'SEMESTER_3_MARKSHEET'
  | 'SEMESTER_4_MARKSHEET'
  | 'SEMESTER_5_MARKSHEET'
  | 'SEMESTER_6_MARKSHEET'
  | 'SEMESTER_7_MARKSHEET'
  | 'SEMESTER_8_MARKSHEET'
  | 'BONAFIDE'
  | 'ID_CARD'
  | 'FEE_RECEIPT'
  | 'TRANSCRIPT'
  | 'NO_DUES'
  | 'CERTIFICATE'
  | 'OTHER';

export type DocumentStatus =
  | 'REQUESTED'
  | 'PROCESSING'
  | 'APPROVED'
  | 'ISSUED'
  | 'REVOKED'
  | 'REJECTED';

export interface StudentDocument {
  id: string;
  studentId: string;
  studentName: string;
  enrollmentNo: string;
  departmentCode?: string;
  departmentName?: string;
  documentType: DocumentType;
  documentTypeDisplayName: string;
  documentNumber: string;
  title: string;
  description?: string;
  fileName: string;
  mimeType: string;
  fileSize: number;
  academicYear?: string;
  semester?: number;
  issueDate?: string;
  status: DocumentStatus;
  verificationCode: string;
  uploadedBy?: string;
  uploadedAt?: string;
  approvedBy?: string;
  approvedAt?: string;
  verifiedAt?: string;
  revokedAt?: string;
  rejectionReason?: string;
  createdAt: string;
}

export interface MissingDocumentItem {
  documentType: DocumentType;
  title: string;
  mandatory: boolean;
  semester: number;
  description?: string;
}

export interface DocumentCompleteness {
  studentId: string;
  studentName: string;
  enrollmentNo: string;
  currentSemester: number;
  departmentName?: string;
  totalRequiredDocuments: number;
  uploadedDocumentsCount: number;
  verifiedDocumentsCount: number;
  missingDocumentsCount: number;
  missingMandatoryCount: number;
  completionPercentage: number;
  profileStatus: 'COMPLETE' | 'ALMOST_COMPLETE' | 'MISSING_MANDATORY';
  uploadedDocuments: StudentDocument[];
  missingDocuments: MissingDocumentItem[];
  allRequiredDocuments: MissingDocumentItem[];
}

export interface RequestDocumentRequest {
  studentId?: string;
  documentType: DocumentType;
  title?: string;
  description?: string;
  purpose?: string;
}

export interface ApproveDocumentRequest {
  documentId: string;
  notes?: string;
}

export interface RejectDocumentRequest {
  documentId: string;
  rejectionReason: string;
}

export interface RevokeDocumentRequest {
  documentId: string;
  revocationReason: string;
}

export interface VerifyDocumentResponse {
  valid: boolean;
  documentType?: DocumentType;
  documentTypeDisplayName?: string;
  documentNumber?: string;
  title?: string;
  issueDate?: string;
  institution: string;
  status?: DocumentStatus;
  studentNameMasked?: string;
  verificationCode?: string;
  message: string;
}

export interface DocumentDashboard {
  totalDocuments: number;
  totalStudents: number;
  fullyCompleteStudents: number;
  incompleteStudents: number;
  overallCompletionPercentage: number;
  pendingRequestsCount: number;
  issuedCount: number;
  revokedCount: number;
  documentTypeCounts: Record<string, number>;
  recentDocuments: StudentDocument[];
}
