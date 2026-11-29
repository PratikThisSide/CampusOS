import React, { useState } from 'react';
import {
  FileText,
  CheckCircle2,
  AlertTriangle,
  Clock,
  Download,
  Eye,
  Search,
  Plus,
  ShieldCheck,
  GraduationCap,
  Sparkles,
  Upload,
  RefreshCw,
  X,
  XCircle,
  FileCheck2,
  Layers,
  ChevronRight,
} from 'lucide-react';
import { useAuth } from '../context/authContext';
import {
  useMyDocuments,
  useMyDocumentCompleteness,
  useDocumentDashboard,
  usePendingDocuments,
} from '../hooks/useDocuments';
import { documentApi } from '../api/document';
import type {
  DocumentType,
  DocumentStatus,
  StudentDocument,
  RequestDocumentRequest,
} from '../types/document';

export const DocumentsPage: React.FC = () => {
  const { user } = useAuth();
  const isStudent = user?.role === 'STUDENT';

  const [activeTab, setActiveTab] = useState<'overview' | 'all-documents' | 'timeline' | 'pending' | 'verify' | 'admin-search'>(
    'overview'
  );

  // Modals & Drawers
  const [showRequestModal, setShowRequestModal] = useState(false);
  const [showUploadModal, setShowUploadModal] = useState(false);
  const [selectedDoc, setSelectedDoc] = useState<StudentDocument | null>(null);
  const [verificationCodeInput, setVerificationCodeInput] = useState('');
  const [verificationResult, setVerificationResult] = useState<{
    valid: boolean;
    documentTypeDisplayName?: string;
    documentNumber?: string;
    studentNameMasked?: string;
    institution?: string;
    status?: string;
    message: string;
  } | null>(null);
  const [verifying, setVerifying] = useState(false);
  const [actionMessage, setActionMessage] = useState<string | null>(null);
  const [selectedCategoryFilter, setSelectedCategoryFilter] = useState<string>('ALL');
  const [searchQuery, setSearchQuery] = useState('');

  // Hooks
  const { data: myDocs, refetch: refetchDocs } = useMyDocuments();
  const { data: completeness, refetch: refetchComp } = useMyDocumentCompleteness();
  const { data: dashboard, refetch: refetchDashboard } = useDocumentDashboard();
  const { data: pendingPage, refetch: refetchPending } = usePendingDocuments();

  // Form State for Request Document
  const [requestForm, setRequestForm] = useState<RequestDocumentRequest>({
    documentType: 'BONAFIDE',
    title: '',
    purpose: '',
  });

  // Form State for Upload Document (Admin)
  const [uploadStudentId, setUploadStudentId] = useState('');
  const [uploadDocType, setUploadDocType] = useState<DocumentType>('CLASS_10_MARKSHEET');
  const [uploadTitle, setUploadTitle] = useState('');
  const [uploadFile, setUploadFile] = useState<File | null>(null);
  const [uploading, setUploading] = useState(false);

  // Handlers
  const handleRequestDocument = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await documentApi.requestDocument(requestForm);
      setShowRequestModal(false);
      setActionMessage('Document requested successfully! Registrar will review and issue your certificate.');
      refetchDocs();
      refetchComp();
      setTimeout(() => setActionMessage(null), 5000);
    } catch (err: unknown) {
      setActionMessage(err instanceof Error ? err.message : 'Failed to submit document request');
    }
  };

  const handleUploadDocument = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!uploadFile || !uploadStudentId) {
      setActionMessage('Please specify student ID and select a PDF file.');
      return;
    }
    try {
      setUploading(true);
      const formData = new FormData();
      formData.append('studentId', uploadStudentId);
      formData.append('documentType', uploadDocType);
      formData.append('title', uploadTitle || uploadDocType);
      formData.append('file', uploadFile);

      await documentApi.uploadDocument(formData);
      setShowUploadModal(false);
      setActionMessage('Document uploaded and issued successfully!');
      refetchDashboard();
      setTimeout(() => setActionMessage(null), 5000);
    } catch (err: unknown) {
      setActionMessage(err instanceof Error ? err.message : 'Failed to upload document');
    } finally {
      setUploading(false);
    }
  };

  const handleApprove = async (docId: string) => {
    try {
      await documentApi.approveDocument(docId, 'Approved and digitally sealed by Registrar Desk');
      setActionMessage('Document request approved and issued!');
      refetchPending();
      refetchDashboard();
      setTimeout(() => setActionMessage(null), 4000);
    } catch (err: unknown) {
      setActionMessage(err instanceof Error ? err.message : 'Approval failed');
    }
  };

  const handleReject = async (docId: string) => {
    const reason = prompt('Please enter rejection reason:');
    if (!reason) return;
    try {
      await documentApi.rejectDocument(docId, reason);
      setActionMessage('Document request rejected.');
      refetchPending();
      refetchDashboard();
      setTimeout(() => setActionMessage(null), 4000);
    } catch (err: unknown) {
      setActionMessage(err instanceof Error ? err.message : 'Rejection failed');
    }
  };

  const handleRevoke = async (docId: string) => {
    const reason = prompt('Please enter revocation reason:');
    if (!reason) return;
    try {
      await documentApi.revokeDocument(docId, reason);
      setActionMessage('Document has been revoked.');
      if (selectedDoc) setSelectedDoc(null);
      refetchDocs();
      refetchDashboard();
      setTimeout(() => setActionMessage(null), 4000);
    } catch (err: unknown) {
      setActionMessage(err instanceof Error ? err.message : 'Revocation failed');
    }
  };

  const handleVerifySearch = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!verificationCodeInput.trim()) return;
    try {
      setVerifying(true);
      const res = await documentApi.verifyDocument(verificationCodeInput.trim());
      setVerificationResult(res);
    } catch {
      setVerificationResult({
        valid: false,
        message: 'Could not verify document. Verification service returned an error.',
      });
    } finally {
      setVerifying(false);
    }
  };

  const filteredDocs = myDocs.filter(d => {
    const matchCategory =
      selectedCategoryFilter === 'ALL'
        ? true
        : selectedCategoryFilter === 'ACADEMIC'
        ? d.documentType.includes('MARKSHEET')
        : !d.documentType.includes('MARKSHEET');

    const matchQuery =
      searchQuery === ''
        ? true
        : d.title.toLowerCase().includes(searchQuery.toLowerCase()) ||
          d.documentNumber.toLowerCase().includes(searchQuery.toLowerCase()) ||
          d.verificationCode.toLowerCase().includes(searchQuery.toLowerCase());

    return matchCategory && matchQuery;
  });

  const getStatusBadge = (status: DocumentStatus) => {
    switch (status) {
      case 'ISSUED':
      case 'APPROVED':
        return (
          <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-emerald-50 text-emerald-700 dark:bg-emerald-950/40 dark:text-emerald-300 border border-emerald-200 dark:border-emerald-800">
            <CheckCircle2 className="w-3 h-3 text-emerald-600 dark:text-emerald-400" />
            Verified & Issued
          </span>
        );
      case 'REQUESTED':
      case 'PROCESSING':
        return (
          <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-amber-50 text-amber-700 dark:bg-amber-950/40 dark:text-amber-300 border border-amber-200 dark:border-amber-800">
            <Clock className="w-3 h-3 text-amber-600 dark:text-amber-400" />
            Pending Approval
          </span>
        );
      case 'REVOKED':
        return (
          <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-rose-50 text-rose-700 dark:bg-rose-950/40 dark:text-rose-300 border border-rose-200 dark:border-rose-800">
            <XCircle className="w-3 h-3 text-rose-600 dark:text-rose-400" />
            Revoked
          </span>
        );
      case 'REJECTED':
        return (
          <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-semibold bg-slate-100 text-slate-700 dark:bg-slate-800 dark:text-slate-300">
            Rejected
          </span>
        );
      default:
        return null;
    }
  };

  return (
    <div className="p-6 max-w-7xl mx-auto space-y-6 animate-fade-in font-sans">
      {/* Toast Alert */}
      {actionMessage && (
        <div className="p-4 rounded-xl bg-indigo-50 dark:bg-indigo-950/50 border border-indigo-200 dark:border-indigo-800 flex items-center justify-between text-indigo-900 dark:text-indigo-200 shadow-sm animate-slide-in">
          <div className="flex items-center gap-2 text-sm font-medium">
            <Sparkles className="w-4 h-4 text-indigo-600 dark:text-indigo-400 shrink-0" />
            {actionMessage}
          </div>
          <button onClick={() => setActionMessage(null)} className="text-indigo-600 hover:text-indigo-800">
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* Header Banner */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 bg-gradient-to-r from-slate-900 via-indigo-950 to-slate-900 text-white p-6 rounded-2xl shadow-xl border border-indigo-900/40 relative overflow-hidden">
        <div className="absolute right-0 top-0 w-96 h-96 bg-indigo-500/10 rounded-full blur-3xl pointer-events-none" />
        <div className="relative z-10 space-y-1.5">
          <div className="flex items-center gap-2">
            <span className="px-2.5 py-0.5 rounded-full text-xs font-bold uppercase tracking-wider bg-indigo-500/20 text-indigo-300 border border-indigo-400/30 flex items-center gap-1">
              <ShieldCheck className="w-3.5 h-3.5 text-indigo-400" />
              Verified Institutional Vault
            </span>
          </div>
          <h1 className="text-2xl md:text-3xl font-extrabold tracking-tight font-display">
            Student Documents & Certificates
          </h1>
          <p className="text-slate-300 text-sm max-w-2xl">
            Cryptographically sealed academic marksheets, degree credentials, bonafide certificates, and public verification ledger.
          </p>
        </div>

        <div className="relative z-10 flex items-center gap-3">
          {isStudent ? (
            <button
              onClick={() => setShowRequestModal(true)}
              className="px-4 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-semibold rounded-xl transition shadow-md shadow-indigo-900/30 flex items-center gap-2"
            >
              <Plus className="w-4 h-4" /> Request Certificate
            </button>
          ) : (
            <button
              onClick={() => setShowUploadModal(true)}
              className="px-4 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white text-sm font-semibold rounded-xl transition shadow-md shadow-indigo-900/30 flex items-center gap-2"
            >
              <Upload className="w-4 h-4" /> Upload Document
            </button>
          )}
          <button
            onClick={() => {
              refetchDocs();
              refetchComp();
              refetchDashboard();
              refetchPending();
            }}
            className="p-2.5 bg-white/10 hover:bg-white/20 text-white rounded-xl transition border border-white/10"
            title="Refresh"
          >
            <RefreshCw className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* Navigation Tabs */}
      <div className="flex items-center gap-2 border-b border-slate-200 dark:border-slate-800 pb-2 overflow-x-auto text-sm">
        <button
          onClick={() => setActiveTab('overview')}
          className={`px-4 py-2 rounded-xl font-medium transition flex items-center gap-2 ${
            activeTab === 'overview'
              ? 'bg-indigo-600 text-white shadow-sm font-semibold'
              : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800'
          }`}
        >
          <Layers className="w-4 h-4" /> {isStudent ? 'Your Document Profile' : 'Registrar Overview'}
        </button>

        {isStudent && (
          <>
            <button
              onClick={() => setActiveTab('all-documents')}
              className={`px-4 py-2 rounded-xl font-medium transition flex items-center gap-2 ${
                activeTab === 'all-documents'
                  ? 'bg-indigo-600 text-white shadow-sm font-semibold'
                  : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800'
              }`}
            >
              <FileText className="w-4 h-4" /> Vault & Certificates ({myDocs.length})
            </button>
            <button
              onClick={() => setActiveTab('timeline')}
              className={`px-4 py-2 rounded-xl font-medium transition flex items-center gap-2 ${
                activeTab === 'timeline'
                  ? 'bg-indigo-600 text-white shadow-sm font-semibold'
                  : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800'
              }`}
            >
              <GraduationCap className="w-4 h-4" /> Academic Timeline
            </button>
          </>
        )}

        {!isStudent && (
          <>
            <button
              onClick={() => setActiveTab('pending')}
              className={`px-4 py-2 rounded-xl font-medium transition flex items-center gap-2 ${
                activeTab === 'pending'
                  ? 'bg-indigo-600 text-white shadow-sm font-semibold'
                  : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800'
              }`}
            >
              <Clock className="w-4 h-4" /> Pending Requests ({pendingPage?.totalElements || 0})
            </button>
            <button
              onClick={() => setActiveTab('admin-search')}
              className={`px-4 py-2 rounded-xl font-medium transition flex items-center gap-2 ${
                activeTab === 'admin-search'
                  ? 'bg-indigo-600 text-white shadow-sm font-semibold'
                  : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800'
              }`}
            >
              <Search className="w-4 h-4" /> Student Document Roster
            </button>
          </>
        )}

        <button
          onClick={() => setActiveTab('verify')}
          className={`px-4 py-2 rounded-xl font-medium transition flex items-center gap-2 ${
            activeTab === 'verify'
              ? 'bg-indigo-600 text-white shadow-sm font-semibold'
              : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800'
          }`}
        >
          <ShieldCheck className="w-4 h-4" /> Public Verification Desk
        </button>
      </div>

      {/* STUDENT VIEW: Overview Profile Completeness Banner */}
      {isStudent && activeTab === 'overview' && (
        <div className="space-y-6">
          {/* Completeness Card */}
          <div className="bg-white dark:bg-slate-900 p-6 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm relative overflow-hidden">
            <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
              <div className="space-y-2 flex-1">
                <div className="flex items-center gap-2">
                  <span className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-slate-400">
                    Mandatory Document Audit
                  </span>
                  {completeness?.profileStatus === 'COMPLETE' ? (
                    <span className="px-2 py-0.5 rounded-full text-xs font-semibold bg-emerald-50 text-emerald-700 dark:bg-emerald-950/50 dark:text-emerald-300 border border-emerald-200 dark:border-emerald-800 flex items-center gap-1">
                      <CheckCircle2 className="w-3 h-3" /> 100% Compliant
                    </span>
                  ) : (
                    <span className="px-2 py-0.5 rounded-full text-xs font-semibold bg-amber-50 text-amber-700 dark:bg-amber-950/50 dark:text-amber-300 border border-amber-200 dark:border-amber-800 flex items-center gap-1">
                      <AlertTriangle className="w-3 h-3" /> Action Required
                    </span>
                  )}
                </div>

                <h2 className="text-2xl font-bold text-slate-900 dark:text-white">
                  {completeness ? `${completeness.completionPercentage}% Document Profile Complete` : 'Calculating...'}
                </h2>
                <p className="text-sm text-slate-600 dark:text-slate-400">
                  {completeness?.uploadedDocumentsCount} of {completeness?.totalRequiredDocuments} required academic credentials registered.
                  {completeness && completeness.missingMandatoryCount > 0 && (
                    <span className="text-rose-600 dark:text-rose-400 font-medium ml-1">
                      ({completeness.missingMandatoryCount} mandatory document missing)
                    </span>
                  )}
                </p>

                {/* Progress Bar */}
                <div className="w-full bg-slate-100 dark:bg-slate-800 h-3 rounded-full overflow-hidden mt-3">
                  <div
                    className={`h-full transition-all duration-500 rounded-full ${
                      (completeness?.completionPercentage || 0) >= 100
                        ? 'bg-emerald-500'
                        : (completeness?.completionPercentage || 0) >= 75
                        ? 'bg-indigo-600'
                        : 'bg-amber-500'
                    }`}
                    style={{ width: `${completeness?.completionPercentage || 0}%` }}
                  />
                </div>
              </div>

              {/* Stat Counters */}
              <div className="flex items-center gap-4 border-t md:border-t-0 md:border-l border-slate-200 dark:border-slate-800 pt-4 md:pt-0 md:pl-6">
                <div className="text-center px-4">
                  <p className="text-2xl font-extrabold text-slate-900 dark:text-white">
                    {completeness?.uploadedDocumentsCount || 0}
                  </p>
                  <p className="text-xs text-slate-500 dark:text-slate-400 font-medium">Uploaded</p>
                </div>
                <div className="text-center px-4">
                  <p className="text-2xl font-extrabold text-slate-900 dark:text-white">
                    {completeness?.missingDocumentsCount || 0}
                  </p>
                  <p className="text-xs text-slate-500 dark:text-slate-400 font-medium">Missing</p>
                </div>
                <div className="text-center px-4">
                  <p className="text-2xl font-extrabold text-emerald-600 dark:text-emerald-400">
                    {completeness?.verifiedDocumentsCount || 0}
                  </p>
                  <p className="text-xs text-slate-500 dark:text-slate-400 font-medium">Verified</p>
                </div>
              </div>
            </div>
          </div>

          {/* Missing Documents Callout if Any */}
          {completeness && completeness.missingDocuments.length > 0 && (
            <div className="p-5 rounded-2xl bg-amber-50/70 dark:bg-amber-950/30 border border-amber-200 dark:border-amber-900/50 space-y-3">
              <div className="flex items-center gap-2 text-amber-900 dark:text-amber-300 font-bold text-sm">
                <AlertTriangle className="w-4 h-4 text-amber-600 dark:text-amber-400" />
                Missing Required Documents for Graduation / Placement Clearance:
              </div>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                {completeness.missingDocuments.map((m, idx) => (
                  <div
                    key={idx}
                    className="p-3 bg-white dark:bg-slate-900 rounded-xl border border-amber-200 dark:border-amber-900/60 flex items-center justify-between shadow-xs"
                  >
                    <div>
                      <h4 className="text-xs font-bold text-slate-900 dark:text-white">{m.title}</h4>
                      <p className="text-[11px] text-slate-500 dark:text-slate-400">{m.description}</p>
                    </div>
                    <span className="text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded bg-rose-50 text-rose-700 dark:bg-rose-950 dark:text-rose-300 border border-rose-200 dark:border-rose-900">
                      Required
                    </span>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Quick Access Document Grid */}
          <div className="space-y-3">
            <div className="flex items-center justify-between">
              <h3 className="text-base font-bold text-slate-900 dark:text-white flex items-center gap-2">
                <FileText className="w-4 h-4 text-indigo-600" /> Registered Documents ({myDocs.length})
              </h3>
              <button
                onClick={() => setActiveTab('all-documents')}
                className="text-xs font-semibold text-indigo-600 dark:text-indigo-400 hover:underline flex items-center gap-1"
              >
                View Full Vault <ChevronRight className="w-3.5 h-3.5" />
              </button>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
              {myDocs.slice(0, 6).map(doc => (
                <div
                  key={doc.id}
                  className="p-5 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-xs hover:shadow-md transition flex flex-col justify-between space-y-4 group"
                >
                  <div className="space-y-2">
                    <div className="flex items-center justify-between">
                      {getStatusBadge(doc.status)}
                      <span className="text-[11px] font-mono text-slate-400">{doc.documentNumber}</span>
                    </div>
                    <h4 className="text-sm font-bold text-slate-900 dark:text-white group-hover:text-indigo-600 transition">
                      {doc.title}
                    </h4>
                    <p className="text-xs text-slate-500 dark:text-slate-400 line-clamp-1">
                      {doc.description || doc.documentTypeDisplayName}
                    </p>
                  </div>

                  <div className="pt-3 border-t border-slate-100 dark:border-slate-800 flex items-center justify-between text-xs">
                    <span className="text-slate-500 text-[11px]">
                      Issued: {doc.issueDate || 'Pending'}
                    </span>
                    <div className="flex items-center gap-2">
                      <button
                        onClick={() => setSelectedDoc(doc)}
                        className="p-1.5 hover:bg-slate-100 dark:hover:bg-slate-800 rounded-lg text-slate-600 dark:text-slate-300 transition"
                        title="View Metadata"
                      >
                        <Eye className="w-3.5 h-3.5" />
                      </button>
                      <button
                        onClick={() => documentApi.downloadDocument(doc.id, doc.fileName)}
                        className="p-1.5 bg-indigo-50 dark:bg-indigo-950/50 hover:bg-indigo-100 dark:hover:bg-indigo-900/60 text-indigo-600 dark:text-indigo-400 rounded-lg transition"
                        title="Download PDF"
                      >
                        <Download className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* ALL DOCUMENTS VAULT */}
      {isStudent && activeTab === 'all-documents' && (
        <div className="space-y-4">
          <div className="flex flex-col md:flex-row md:items-center justify-between gap-3 bg-white dark:bg-slate-900 p-4 rounded-xl border border-slate-200 dark:border-slate-800">
            <div className="flex items-center gap-2">
              <button
                onClick={() => setSelectedCategoryFilter('ALL')}
                className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition ${
                  selectedCategoryFilter === 'ALL'
                    ? 'bg-slate-900 text-white dark:bg-white dark:text-slate-900'
                    : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800'
                }`}
              >
                All Documents
              </button>
              <button
                onClick={() => setSelectedCategoryFilter('ACADEMIC')}
                className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition ${
                  selectedCategoryFilter === 'ACADEMIC'
                    ? 'bg-slate-900 text-white dark:bg-white dark:text-slate-900'
                    : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800'
                }`}
              >
                Academic Marksheets
              </button>
              <button
                onClick={() => setSelectedCategoryFilter('INSTITUTIONAL')}
                className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition ${
                  selectedCategoryFilter === 'INSTITUTIONAL'
                    ? 'bg-slate-900 text-white dark:bg-white dark:text-slate-900'
                    : 'text-slate-600 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800'
                }`}
              >
                Institutional Certificates
              </button>
            </div>

            <div className="relative">
              <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
              <input
                type="text"
                placeholder="Search by title, number, code..."
                value={searchQuery}
                onChange={e => setSearchQuery(e.target.value)}
                className="pl-9 pr-3 py-1.5 text-xs bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 rounded-lg w-full md:w-64 focus:outline-hidden focus:ring-2 focus:ring-indigo-500"
              />
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {filteredDocs.map(doc => (
              <div
                key={doc.id}
                className="p-5 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-xs hover:shadow-md transition flex flex-col justify-between space-y-4"
              >
                <div className="space-y-2">
                  <div className="flex items-center justify-between">
                    {getStatusBadge(doc.status)}
                    <span className="text-[11px] font-mono text-slate-400">{doc.documentNumber}</span>
                  </div>
                  <h4 className="text-sm font-bold text-slate-900 dark:text-white">{doc.title}</h4>
                  <p className="text-xs text-slate-500 dark:text-slate-400">{doc.description || doc.documentTypeDisplayName}</p>
                </div>

                <div className="space-y-2 pt-2 border-t border-slate-100 dark:border-slate-800">
                  <div className="flex items-center justify-between text-[11px] text-slate-500 font-mono">
                    <span>Token: {doc.verificationCode}</span>
                    <span>{(doc.fileSize / 1024).toFixed(1)} KB</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <button
                      onClick={() => setSelectedDoc(doc)}
                      className="flex-1 py-1.5 bg-slate-100 dark:bg-slate-800 hover:bg-slate-200 dark:hover:bg-slate-700 text-slate-700 dark:text-slate-200 text-xs font-semibold rounded-lg transition flex items-center justify-center gap-1.5"
                    >
                      <Eye className="w-3.5 h-3.5" /> Details
                    </button>
                    <button
                      onClick={() => documentApi.downloadDocument(doc.id, doc.fileName)}
                      className="flex-1 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-lg transition flex items-center justify-center gap-1.5 shadow-xs"
                    >
                      <Download className="w-3.5 h-3.5" /> PDF
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* ACADEMIC TIMELINE */}
      {isStudent && activeTab === 'timeline' && completeness && (
        <div className="bg-white dark:bg-slate-900 p-6 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm space-y-6">
          <div className="space-y-1">
            <h3 className="text-lg font-bold text-slate-900 dark:text-white flex items-center gap-2">
              <GraduationCap className="w-5 h-5 text-indigo-600" /> Academic Credentials Progression
            </h3>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              Interactive timeline from secondary school credentials through current university semester.
            </p>
          </div>

          <div className="relative pl-6 space-y-6 before:absolute before:left-2 before:top-2 before:bottom-2 before:w-0.5 before:bg-slate-200 dark:before:bg-slate-800">
            {completeness.allRequiredDocuments.map((req, idx) => {
              const matchedDoc = completeness.uploadedDocuments.find(d => d.documentType === req.documentType);
              const isPresent = !!matchedDoc;

              return (
                <div key={idx} className="relative flex items-start gap-4">
                  <div
                    className={`absolute -left-6 top-1 w-4 h-4 rounded-full border-2 bg-white dark:bg-slate-900 ${
                      isPresent
                        ? 'border-emerald-500 text-emerald-500'
                        : 'border-amber-500 text-amber-500'
                    }`}
                  />

                  <div
                    onClick={() => matchedDoc && setSelectedDoc(matchedDoc)}
                    className={`flex-1 p-4 rounded-xl border transition ${
                      isPresent
                        ? 'bg-emerald-50/40 dark:bg-emerald-950/20 border-emerald-200 dark:border-emerald-900/40 cursor-pointer hover:border-emerald-400'
                        : 'bg-amber-50/40 dark:bg-amber-950/20 border-amber-200 dark:border-amber-900/40'
                    }`}
                  >
                    <div className="flex items-center justify-between">
                      <div className="space-y-1">
                        <div className="flex items-center gap-2">
                          <h4 className="text-sm font-bold text-slate-900 dark:text-white">{req.title}</h4>
                          {isPresent ? (
                            <span className="text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded bg-emerald-100 text-emerald-800 dark:bg-emerald-900 dark:text-emerald-200">
                              Registered
                            </span>
                          ) : (
                            <span className="text-[10px] font-bold uppercase tracking-wider px-2 py-0.5 rounded bg-amber-100 text-amber-800 dark:bg-amber-900 dark:text-amber-200">
                              Missing
                            </span>
                          )}
                        </div>
                        <p className="text-xs text-slate-600 dark:text-slate-400">{req.description}</p>
                      </div>

                      {matchedDoc && (
                        <button
                          onClick={e => {
                            e.stopPropagation();
                            documentApi.downloadDocument(matchedDoc.id, matchedDoc.fileName);
                          }}
                          className="p-2 hover:bg-emerald-100 dark:hover:bg-emerald-900/60 rounded-lg text-emerald-700 dark:text-emerald-300 transition"
                          title="Download PDF"
                        >
                          <Download className="w-4 h-4" />
                        </button>
                      )}
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      )}

      {/* ADMIN VIEW: Dashboard & Pending Requests */}
      {!isStudent && activeTab === 'overview' && (
        <div className="space-y-6">
          {/* Executive Stats */}
          <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
            <div className="p-5 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-xs">
              <div className="flex items-center justify-between text-slate-500">
                <span className="text-xs font-semibold uppercase">Total Documents</span>
                <FileText className="w-4 h-4 text-indigo-600" />
              </div>
              <p className="text-2xl font-black text-slate-900 dark:text-white mt-2">
                {dashboard?.totalDocuments || 0}
              </p>
              <span className="text-[11px] text-emerald-600 font-medium">Across all university batches</span>
            </div>

            <div className="p-5 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-xs">
              <div className="flex items-center justify-between text-slate-500">
                <span className="text-xs font-semibold uppercase">Overall Completion</span>
                <CheckCircle2 className="w-4 h-4 text-emerald-600" />
              </div>
              <p className="text-2xl font-black text-slate-900 dark:text-white mt-2">
                {dashboard?.overallCompletionPercentage || 0}%
              </p>
              <span className="text-[11px] text-slate-500">
                {dashboard?.fullyCompleteStudents} fully complete students
              </span>
            </div>

            <div className="p-5 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-xs">
              <div className="flex items-center justify-between text-slate-500">
                <span className="text-xs font-semibold uppercase">Pending Requests</span>
                <Clock className="w-4 h-4 text-amber-600" />
              </div>
              <p className="text-2xl font-black text-amber-600 dark:text-amber-400 mt-2">
                {dashboard?.pendingRequestsCount || 0}
              </p>
              <span className="text-[11px] text-amber-600 font-medium">Awaiting registrar approval</span>
            </div>

            <div className="p-5 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-xs">
              <div className="flex items-center justify-between text-slate-500">
                <span className="text-xs font-semibold uppercase">Revoked Tokens</span>
                <XCircle className="w-4 h-4 text-rose-600" />
              </div>
              <p className="text-2xl font-black text-rose-600 dark:text-rose-400 mt-2">
                {dashboard?.revokedCount || 0}
              </p>
              <span className="text-[11px] text-slate-500">Invalidated certificates</span>
            </div>
          </div>

          {/* Pending Approval Roster */}
          <div className="bg-white dark:bg-slate-900 p-6 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm space-y-4">
            <div className="flex items-center justify-between">
              <h3 className="text-base font-bold text-slate-900 dark:text-white flex items-center gap-2">
                <Clock className="w-4 h-4 text-amber-600" /> Pending Certificate Requests ({pendingPage?.totalElements || 0})
              </h3>
              <button
                onClick={() => setActiveTab('pending')}
                className="text-xs font-semibold text-indigo-600 dark:text-indigo-400 hover:underline"
              >
                View All Pending
              </button>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs">
                <thead>
                  <tr className="border-b border-slate-200 dark:border-slate-800 text-slate-500 uppercase tracking-wider">
                    <th className="pb-3 font-semibold">Student</th>
                    <th className="pb-3 font-semibold">Document Type</th>
                    <th className="pb-3 font-semibold">Document No.</th>
                    <th className="pb-3 font-semibold">Requested At</th>
                    <th className="pb-3 font-semibold text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 dark:divide-slate-800 text-slate-700 dark:text-slate-300">
                  {pendingPage?.content.slice(0, 5).map(doc => (
                    <tr key={doc.id} className="hover:bg-slate-50 dark:hover:bg-slate-800/50 transition">
                      <td className="py-3 font-medium text-slate-900 dark:text-white">
                        {doc.studentName} <span className="text-slate-400 font-mono text-[11px]">({doc.enrollmentNo})</span>
                      </td>
                      <td className="py-3 font-semibold">{doc.documentTypeDisplayName}</td>
                      <td className="py-3 font-mono text-slate-500">{doc.documentNumber}</td>
                      <td className="py-3 text-slate-500">{doc.uploadedAt ? new Date(doc.uploadedAt).toLocaleDateString() : 'N/A'}</td>
                      <td className="py-3 text-right">
                        <div className="flex items-center justify-end gap-2">
                          <button
                            onClick={() => handleApprove(doc.id)}
                            className="px-2.5 py-1 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg font-medium transition"
                          >
                            Approve
                          </button>
                          <button
                            onClick={() => handleReject(doc.id)}
                            className="px-2.5 py-1 bg-slate-100 dark:bg-slate-800 hover:bg-slate-200 text-slate-700 dark:text-slate-300 rounded-lg font-medium transition"
                          >
                            Reject
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* PUBLIC VERIFICATION SEARCH WIDGET */}
      {activeTab === 'verify' && (
        <div className="max-w-2xl mx-auto bg-white dark:bg-slate-900 p-8 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm space-y-6">
          <div className="text-center space-y-2">
            <div className="w-12 h-12 rounded-2xl bg-indigo-50 dark:bg-indigo-950/60 border border-indigo-200 dark:border-indigo-800 flex items-center justify-center mx-auto text-indigo-600">
              <ShieldCheck className="w-6 h-6" />
            </div>
            <h2 className="text-xl font-bold text-slate-900 dark:text-white font-display">
              Public Document Verification Desk
            </h2>
            <p className="text-xs text-slate-500 dark:text-slate-400">
              Enter any document verification token to validate authentic institutional registration.
            </p>
          </div>

          <form onSubmit={handleVerifySearch} className="flex gap-2">
            <input
              type="text"
              placeholder="e.g. VER-XXXXXXXXXXXX or DOC-10TH-STU0001..."
              value={verificationCodeInput}
              onChange={e => setVerificationCodeInput(e.target.value)}
              className="flex-1 px-4 py-2.5 text-sm bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 rounded-xl focus:outline-hidden focus:ring-2 focus:ring-indigo-500 font-mono"
            />
            <button
              type="submit"
              disabled={verifying}
              className="px-5 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold text-sm rounded-xl transition shadow-sm"
            >
              {verifying ? 'Verifying...' : 'Verify'}
            </button>
          </form>

          {verificationResult && (
            <div
              className={`p-6 rounded-2xl border ${
                verificationResult.valid
                  ? 'bg-emerald-50/50 dark:bg-emerald-950/20 border-emerald-200 dark:border-emerald-800'
                  : 'bg-rose-50/50 dark:bg-rose-950/20 border-rose-200 dark:border-rose-800'
              } space-y-4 animate-scale-in`}
            >
              <div className="flex items-center gap-2">
                {verificationResult.valid ? (
                  <CheckCircle2 className="w-5 h-5 text-emerald-600 dark:text-emerald-400 shrink-0" />
                ) : (
                  <XCircle className="w-5 h-5 text-rose-600 dark:text-rose-400 shrink-0" />
                )}
                <h4
                  className={`text-sm font-bold ${
                    verificationResult.valid ? 'text-emerald-900 dark:text-emerald-200' : 'text-rose-900 dark:text-rose-200'
                  }`}
                >
                  {verificationResult.message}
                </h4>
              </div>

              {verificationResult.valid && (
                <div className="grid grid-cols-2 gap-3 text-xs pt-2 border-t border-emerald-200/60 dark:border-emerald-800/60">
                  <div>
                    <span className="text-slate-500 block">Document Type:</span>
                    <span className="font-bold text-slate-900 dark:text-white">
                      {verificationResult.documentTypeDisplayName}
                    </span>
                  </div>
                  <div>
                    <span className="text-slate-500 block">Document Number:</span>
                    <span className="font-mono text-slate-900 dark:text-white">
                      {verificationResult.documentNumber}
                    </span>
                  </div>
                  <div>
                    <span className="text-slate-500 block">Student Identity:</span>
                    <span className="font-semibold text-slate-900 dark:text-white">
                      {verificationResult.studentNameMasked}
                    </span>
                  </div>
                  <div>
                    <span className="text-slate-500 block">Issuing Authority:</span>
                    <span className="font-medium text-slate-900 dark:text-white">
                      {verificationResult.institution}
                    </span>
                  </div>
                </div>
              )}
            </div>
          )}
        </div>
      )}

      {/* DOCUMENT DETAIL DRAWER / MODAL */}
      {selectedDoc && (
        <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4 animate-fade-in">
          <div className="bg-white dark:bg-slate-900 max-w-lg w-full rounded-2xl border border-slate-200 dark:border-slate-800 shadow-2xl overflow-hidden space-y-4 p-6 animate-scale-in">
            <div className="flex items-center justify-between border-b border-slate-100 dark:border-slate-800 pb-3">
              <div className="flex items-center gap-2">
                <FileCheck2 className="w-5 h-5 text-indigo-600" />
                <h3 className="text-base font-bold text-slate-900 dark:text-white">Document Record</h3>
              </div>
              <button onClick={() => setSelectedDoc(null)} className="text-slate-400 hover:text-slate-600">
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="space-y-3 text-xs">
              <div className="flex items-center justify-between">
                <span className="text-slate-500 font-medium">Document Number</span>
                <span className="font-mono font-bold text-slate-900 dark:text-white">{selectedDoc.documentNumber}</span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-slate-500 font-medium">Document Title</span>
                <span className="font-semibold text-slate-900 dark:text-white">{selectedDoc.title}</span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-slate-500 font-medium">Student Name</span>
                <span className="text-slate-900 dark:text-white">{selectedDoc.studentName} ({selectedDoc.enrollmentNo})</span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-slate-500 font-medium">Verification Code</span>
                <span className="font-mono text-indigo-600 dark:text-indigo-400 font-semibold">{selectedDoc.verificationCode}</span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-slate-500 font-medium">Current Status</span>
                <div>{getStatusBadge(selectedDoc.status)}</div>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-slate-500 font-medium">Issue Date</span>
                <span className="text-slate-900 dark:text-white">{selectedDoc.issueDate || 'Pending'}</span>
              </div>
            </div>

            <div className="pt-4 border-t border-slate-100 dark:border-slate-800 flex items-center gap-2">
              <button
                onClick={() => documentApi.downloadDocument(selectedDoc.id, selectedDoc.fileName)}
                className="flex-1 py-2 bg-indigo-600 hover:bg-indigo-700 text-white text-xs font-semibold rounded-xl transition flex items-center justify-center gap-1.5 shadow-sm"
              >
                <Download className="w-4 h-4" /> Download Official PDF
              </button>
              {!isStudent && selectedDoc.status === 'ISSUED' && (
                <button
                  onClick={() => handleRevoke(selectedDoc.id)}
                  className="px-3 py-2 bg-rose-50 hover:bg-rose-100 text-rose-700 text-xs font-semibold rounded-xl transition"
                >
                  Revoke
                </button>
              )}
            </div>
          </div>
        </div>
      )}

      {/* REQUEST CERTIFICATE MODAL */}
      {showRequestModal && (
        <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white dark:bg-slate-900 max-w-md w-full rounded-2xl border border-slate-200 dark:border-slate-800 shadow-2xl p-6 space-y-4">
            <div className="flex items-center justify-between border-b border-slate-100 dark:border-slate-800 pb-3">
              <h3 className="text-base font-bold text-slate-900 dark:text-white">Request Institutional Certificate</h3>
              <button onClick={() => setShowRequestModal(false)} className="text-slate-400 hover:text-slate-600">
                <X className="w-5 h-5" />
              </button>
            </div>

            <form onSubmit={handleRequestDocument} className="space-y-3 text-xs">
              <div>
                <label className="font-semibold text-slate-700 dark:text-slate-300 block mb-1">Document Type</label>
                <select
                  value={requestForm.documentType}
                  onChange={e => setRequestForm({ ...requestForm, documentType: e.target.value as DocumentType })}
                  className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 rounded-xl"
                >
                  <option value="BONAFIDE">Bonafide Certificate</option>
                  <option value="ID_CARD">Student ID Card Re-issue</option>
                  <option value="TRANSCRIPT">Official Academic Transcript</option>
                  <option value="FEE_RECEIPT">Fee Clearance Receipt</option>
                  <option value="NO_DUES">Institutional No Dues Certificate</option>
                  <option value="CERTIFICATE">Merit / Special Certificate</option>
                </select>
              </div>

              <div>
                <label className="font-semibold text-slate-700 dark:text-slate-300 block mb-1">Purpose / Reason</label>
                <textarea
                  required
                  rows={3}
                  placeholder="e.g. Required for passport verification / educational loan application"
                  value={requestForm.purpose}
                  onChange={e => setRequestForm({ ...requestForm, purpose: e.target.value })}
                  className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 rounded-xl"
                />
              </div>

              <div className="pt-3 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowRequestModal(false)}
                  className="px-4 py-2 rounded-xl text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl shadow-sm"
                >
                  Submit Request
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* UPLOAD DOCUMENT MODAL (ADMIN) */}
      {showUploadModal && (
        <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white dark:bg-slate-900 max-w-md w-full rounded-2xl border border-slate-200 dark:border-slate-800 shadow-2xl p-6 space-y-4">
            <div className="flex items-center justify-between border-b border-slate-100 dark:border-slate-800 pb-3">
              <h3 className="text-base font-bold text-slate-900 dark:text-white">Upload Student Document (PDF)</h3>
              <button onClick={() => setShowUploadModal(false)} className="text-slate-400 hover:text-slate-600">
                <X className="w-5 h-5" />
              </button>
            </div>

            <form onSubmit={handleUploadDocument} className="space-y-3 text-xs">
              <div>
                <label className="font-semibold text-slate-700 dark:text-slate-300 block mb-1">Student UUID</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. 550e8400-e29b-41d4-a716-446655440000"
                  value={uploadStudentId}
                  onChange={e => setUploadStudentId(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 rounded-xl font-mono"
                />
              </div>

              <div>
                <label className="font-semibold text-slate-700 dark:text-slate-300 block mb-1">Document Type</label>
                <select
                  value={uploadDocType}
                  onChange={e => setUploadDocType(e.target.value as DocumentType)}
                  className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 rounded-xl"
                >
                  <option value="CLASS_10_MARKSHEET">Class 10 Marksheet</option>
                  <option value="CLASS_12_MARKSHEET">Class 12 Marksheet</option>
                  <option value="SEMESTER_1_MARKSHEET">Semester 1 Marksheet</option>
                  <option value="SEMESTER_2_MARKSHEET">Semester 2 Marksheet</option>
                  <option value="SEMESTER_3_MARKSHEET">Semester 3 Marksheet</option>
                  <option value="SEMESTER_4_MARKSHEET">Semester 4 Marksheet</option>
                  <option value="SEMESTER_5_MARKSHEET">Semester 5 Marksheet</option>
                  <option value="SEMESTER_6_MARKSHEET">Semester 6 Marksheet</option>
                  <option value="SEMESTER_7_MARKSHEET">Semester 7 Marksheet</option>
                  <option value="SEMESTER_8_MARKSHEET">Semester 8 Marksheet</option>
                  <option value="BONAFIDE">Bonafide Certificate</option>
                  <option value="TRANSCRIPT">Transcript</option>
                </select>
              </div>

              <div>
                <label className="font-semibold text-slate-700 dark:text-slate-300 block mb-1">Document Title</label>
                <input
                  type="text"
                  placeholder="Official Grade Sheet"
                  value={uploadTitle}
                  onChange={e => setUploadTitle(e.target.value)}
                  className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 rounded-xl"
                />
              </div>

              <div>
                <label className="font-semibold text-slate-700 dark:text-slate-300 block mb-1">Select PDF File</label>
                <input
                  type="file"
                  required
                  accept="application/pdf"
                  onChange={e => setUploadFile(e.target.files ? e.target.files[0] : null)}
                  className="w-full px-3 py-2 bg-slate-50 dark:bg-slate-800 border border-slate-200 dark:border-slate-700 rounded-xl"
                />
              </div>

              <div className="pt-3 flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setShowUploadModal(false)}
                  className="px-4 py-2 rounded-xl text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={uploading}
                  className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl shadow-sm"
                >
                  {uploading ? 'Uploading...' : 'Upload & Issue'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
