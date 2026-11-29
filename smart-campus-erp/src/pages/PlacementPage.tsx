import React, { useState } from 'react';
import {
  Briefcase,
  TrendingUp,
  Award,
  Building,
  CheckCircle2,
  Clock,
  Sparkles,
  Plus,
  BarChart3,
  FileCheck,
  ShieldAlert,
  ArrowUpRight
} from 'lucide-react';
import { useAuth } from '../context/authContext';
import {
  usePlacementDashboard,
  useMyPlacementSummary,
  usePlacementDrives,
  useCompanies,
  usePlacementApplications,
  usePlacementOffers,
  usePlacementAuditLogs,
} from '../hooks/usePlacement';
import { placementApi } from '../api/placement';
import type {
  CompanyTier,
  ApplicationStage,
  OfferStatus,
  CreateDriveRequest,
  CreateCompanyRequest,
  CreateOfferRequest
} from '../types/placement';

export const PlacementPage: React.FC = () => {
  const { user } = useAuth();
  const isStudent = user?.role === 'STUDENT';

  const [activeTab, setActiveTab] = useState<'overview' | 'drives' | 'applications' | 'offers' | 'companies' | 'audit'>(
    'overview'
  );

  // Modals
  const [showCreateDriveModal, setShowCreateDriveModal] = useState(false);
  const [showCreateCompanyModal, setShowCreateCompanyModal] = useState(false);
  const [showCreateOfferModal, setShowCreateOfferModal] = useState(false);
  const [statusActionMessage, setStatusActionMessage] = useState<string | null>(null);

  // Hook Data
  const { data: dashboard, isLoading: dashboardLoading, error: dashboardError, refetch: refetchDashboard } = usePlacementDashboard(!isStudent);
  const { data: studentSummary, isLoading: studentSummaryLoading, error: studentSummaryError, refetch: refetchStudentSummary } = useMyPlacementSummary();
  const { data: drivesPage, refetch: refetchDrives } = usePlacementDrives();
  const { data: companiesPage, refetch: refetchCompanies } = useCompanies();
  const { data: applicationsPage, refetch: refetchApps } = usePlacementApplications();
  const { data: offersPage, refetch: refetchOffers } = usePlacementOffers();
  const { data: auditLogsPage } = usePlacementAuditLogs();

  // Form States
  const [newCompany, setNewCompany] = useState<CreateCompanyRequest>({
    name: '',
    code: '',
    tier: 'TIER_2_CORE',
    industry: 'Information Technology',
    website: '',
    contactEmail: '',
    description: ''
  });

  const [newDrive, setNewDrive] = useState<CreateDriveRequest>(() => ({
    companyId: '',
    academicYear: '2025-2026',
    jobRole: '',
    jobDescription: '',
    ctcLpa: 12.0,
    minCgpa: 7.5,
    minAttendancePct: 75.0,
    maxBacklogs: 0,
    eligibleDepartments: 'CSE, ECE, IT',
    driveDate: new Date(Date.now() + 86400000 * 14).toISOString().split('T')[0],
    registrationDeadline: new Date(Date.now() + 86400000 * 7).toISOString(),
  }));

  const [newOffer, setNewOffer] = useState<CreateOfferRequest>(() => ({
    applicationId: '',
    ctcLpa: 14.5,
    baseSalaryLpa: 12.0,
    joiningDate: new Date(Date.now() + 86400000 * 90).toISOString().split('T')[0],
    notes: 'Standard Tier-1 campus placement offer'
  }));

  // Action handlers
  const handleApplyDrive = async (driveId: string) => {
    try {
      await placementApi.applyForDrive(driveId);
      setStatusActionMessage('Successfully registered and applied for campus placement drive!');
      refetchStudentSummary();
      refetchDrives();
      setTimeout(() => setStatusActionMessage(null), 4000);
    } catch (err: unknown) {
      alert(err instanceof Error ? err.message : 'Application submission failed');
    }
  };

  const handleRespondOffer = async (offerId: string, status: OfferStatus) => {
    try {
      await placementApi.respondOffer(offerId, { status });
      setStatusActionMessage(`Offer successfully ${status.toLowerCase()}!`);
      refetchStudentSummary();
      refetchOffers();
      setTimeout(() => setStatusActionMessage(null), 4000);
    } catch (err: unknown) {
      alert(err instanceof Error ? err.message : 'Failed to respond to offer');
    }
  };

  const handleVerifyOffer = async (offerId: string) => {
    try {
      await placementApi.verifyOffer(offerId);
      setStatusActionMessage('Placement offer officially verified by TPO desk.');
      refetchOffers();
      refetchDashboard();
      setTimeout(() => setStatusActionMessage(null), 4000);
    } catch (err: unknown) {
      alert(err instanceof Error ? err.message : 'Verification failed');
    }
  };

  const handleStageChange = async (appId: string, stage: ApplicationStage) => {
    try {
      await placementApi.updateApplicationStage(appId, { stage, reason: 'Evaluator stage update' });
      setStatusActionMessage(`Candidate promoted to ${stage} stage.`);
      refetchApps();
      setTimeout(() => setStatusActionMessage(null), 4000);
    } catch (err: unknown) {
      alert(err instanceof Error ? err.message : 'Failed to update candidate stage');
    }
  };

  const handleCreateCompanySubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await placementApi.createCompany(newCompany);
      setShowCreateCompanyModal(false);
      setStatusActionMessage(`Company profile for "${newCompany.name}" onboarded successfully.`);
      refetchCompanies();
      setTimeout(() => setStatusActionMessage(null), 4000);
    } catch (err: unknown) {
      alert(err instanceof Error ? err.message : 'Failed to create company');
    }
  };

  const handleCreateDriveSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await placementApi.createDrive(newDrive);
      setShowCreateDriveModal(false);
      setStatusActionMessage(`Recruitment drive for "${newDrive.jobRole}" created & opened for registrations.`);
      refetchDrives();
      refetchDashboard();
      setTimeout(() => setStatusActionMessage(null), 4000);
    } catch (err: unknown) {
      alert(err instanceof Error ? err.message : 'Failed to create drive');
    }
  };

  const handleCreateOfferSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      await placementApi.createOffer(newOffer);
      setShowCreateOfferModal(false);
      setStatusActionMessage('Formal placement offer released to candidate.');
      refetchOffers();
      refetchDashboard();
      setTimeout(() => setStatusActionMessage(null), 4000);
    } catch (err: unknown) {
      alert(err instanceof Error ? err.message : 'Failed to release offer');
    }
  };

  const getTierBadge = (tier: CompanyTier) => {
    switch (tier) {
      case 'TIER_1_DREAM':
        return <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-purple-100 text-purple-800 dark:bg-purple-900/40 dark:text-purple-300">Tier-1 Dream (₹20+ LPA)</span>;
      case 'TIER_2_CORE':
        return <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-blue-100 text-blue-800 dark:bg-blue-900/40 dark:text-blue-300">Tier-2 Core (₹10–20 LPA)</span>;
      case 'TIER_3_MASS':
        return <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-gray-100 text-gray-800 dark:bg-gray-800 dark:text-gray-300">Tier-3 Mass</span>;
      default:
        return null;
    }
  };

  const getStageBadge = (stage: ApplicationStage) => {
    switch (stage) {
      case 'OFFERED':
        return <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-green-100 text-green-800 dark:bg-green-900/40 dark:text-green-300">Offered</span>;
      case 'HR_ROUND':
        return <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-amber-100 text-amber-800 dark:bg-amber-900/40 dark:text-amber-300">HR Round</span>;
      case 'TECHNICAL_ROUND':
        return <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-indigo-100 text-indigo-800 dark:bg-indigo-900/40 dark:text-indigo-300">Technical Interview</span>;
      case 'OA_CLEARED':
        return <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-cyan-100 text-cyan-800 dark:bg-cyan-900/40 dark:text-cyan-300">OA Cleared</span>;
      case 'REJECTED':
        return <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-rose-100 text-rose-800 dark:bg-rose-900/40 dark:text-rose-300">Rejected</span>;
      case 'APPLIED':
      default:
        return <span className="px-2.5 py-0.5 rounded-full text-xs font-semibold bg-slate-100 text-slate-800 dark:bg-slate-800 dark:text-slate-300">Applied</span>;
    }
  };

  return (
    <div className="space-y-6 pb-12">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 bg-white dark:bg-slate-900 p-6 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
        <div>
          <div className="flex items-center gap-2">
            <Briefcase className="w-8 h-8 text-indigo-600 dark:text-indigo-400" />
            <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Training, Placements & Career Hub</h1>
          </div>
          <p className="text-slate-500 dark:text-slate-400 text-sm mt-1">
            {isStudent
              ? 'Track campus recruitment drives, AI skill readiness score, applications, and job offers.'
              : 'Institutional Training & Placement Office (TPO) command centre for corporate partnerships, campus drives & talent realization.'}
          </p>
        </div>

        {/* Global Action Buttons */}
        {!isStudent && (
          <div className="flex flex-wrap items-center gap-2">
            <button
              onClick={() => setShowCreateCompanyModal(true)}
              className="inline-flex items-center gap-2 px-4 py-2 bg-white dark:bg-slate-800 text-slate-700 dark:text-slate-200 border border-slate-300 dark:border-slate-700 text-sm font-medium rounded-xl hover:bg-slate-50 dark:hover:bg-slate-700 transition"
            >
              <Building className="w-4 h-4" />
              Onboard Company
            </button>
            <button
              onClick={() => setShowCreateDriveModal(true)}
              className="inline-flex items-center gap-2 px-4 py-2 bg-indigo-600 text-white text-sm font-medium rounded-xl hover:bg-indigo-700 transition shadow-sm"
            >
              <Plus className="w-4 h-4" />
              Schedule Drive
            </button>
          </div>
        )}
      </div>

      {/* Action Notification Alert */}
      {statusActionMessage && (
        <div className="p-4 bg-emerald-50 dark:bg-emerald-950/40 border border-emerald-200 dark:border-emerald-800 rounded-xl text-emerald-800 dark:text-emerald-300 text-sm flex items-center gap-3 animate-fade-in">
          <CheckCircle2 className="w-5 h-5 flex-shrink-0" />
          <span>{statusActionMessage}</span>
        </div>
      )}

      {(isStudent ? studentSummaryError : dashboardError) && (
        <div role="alert" className="p-4 bg-rose-50 dark:bg-rose-950/40 border border-rose-200 dark:border-rose-800 rounded-xl text-rose-800 dark:text-rose-300 text-sm flex items-center justify-between gap-3">
          <span>{isStudent ? studentSummaryError : dashboardError}</span>
          <button type="button" className="underline font-semibold" onClick={() => isStudent ? refetchStudentSummary() : refetchDashboard()}>Retry</button>
        </div>
      )}

      {/* Navigation Tabs */}
      <div className="flex border-b border-slate-200 dark:border-slate-800 gap-2 overflow-x-auto pb-1">
        <button
          onClick={() => setActiveTab('overview')}
          className={`px-4 py-2 text-sm font-medium rounded-lg transition whitespace-nowrap flex items-center gap-2 ${
            activeTab === 'overview'
              ? 'bg-indigo-50 dark:bg-indigo-950/50 text-indigo-600 dark:text-indigo-400 border border-indigo-200 dark:border-indigo-800'
              : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 hover:bg-slate-100 dark:hover:bg-slate-800'
          }`}
        >
          <BarChart3 className="w-4 h-4" />
          {isStudent ? 'My Career Profile' : 'Executive Overview'}
        </button>

        <button
          onClick={() => setActiveTab('drives')}
          className={`px-4 py-2 text-sm font-medium rounded-lg transition whitespace-nowrap flex items-center gap-2 ${
            activeTab === 'drives'
              ? 'bg-indigo-50 dark:bg-indigo-950/50 text-indigo-600 dark:text-indigo-400 border border-indigo-200 dark:border-indigo-800'
              : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 hover:bg-slate-100 dark:hover:bg-slate-800'
          }`}
        >
          <Briefcase className="w-4 h-4" />
          Placement Drives ({drivesPage ? drivesPage.totalElements : '—'})
        </button>

        <button
          onClick={() => setActiveTab('applications')}
          className={`px-4 py-2 text-sm font-medium rounded-lg transition whitespace-nowrap flex items-center gap-2 ${
            activeTab === 'applications'
              ? 'bg-indigo-50 dark:bg-indigo-950/50 text-indigo-600 dark:text-indigo-400 border border-indigo-200 dark:border-indigo-800'
              : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 hover:bg-slate-100 dark:hover:bg-slate-800'
          }`}
        >
          <FileCheck className="w-4 h-4" />
          Applications {isStudent ? `(${studentSummary ? studentSummary.activeApplications.length : '—'})` : `(${applicationsPage ? applicationsPage.totalElements : '—'})`}
        </button>

        <button
          onClick={() => setActiveTab('offers')}
          className={`px-4 py-2 text-sm font-medium rounded-lg transition whitespace-nowrap flex items-center gap-2 ${
            activeTab === 'offers'
              ? 'bg-indigo-50 dark:bg-indigo-950/50 text-indigo-600 dark:text-indigo-400 border border-indigo-200 dark:border-indigo-800'
              : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 hover:bg-slate-100 dark:hover:bg-slate-800'
          }`}
        >
          <Award className="w-4 h-4" />
          Offers Released ({offersPage ? offersPage.totalElements : '—'})
        </button>

        {!isStudent && (
          <>
            <button
              onClick={() => setActiveTab('companies')}
              className={`px-4 py-2 text-sm font-medium rounded-lg transition whitespace-nowrap flex items-center gap-2 ${
                activeTab === 'companies'
                  ? 'bg-indigo-50 dark:bg-indigo-950/50 text-indigo-600 dark:text-indigo-400 border border-indigo-200 dark:border-indigo-800'
                  : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 hover:bg-slate-100 dark:hover:bg-slate-800'
              }`}
            >
              <Building className="w-4 h-4" />
              Company Directory ({companiesPage ? companiesPage.totalElements : '—'})
            </button>
            <button
              onClick={() => setActiveTab('audit')}
              className={`px-4 py-2 text-sm font-medium rounded-lg transition whitespace-nowrap flex items-center gap-2 ${
                activeTab === 'audit'
                  ? 'bg-indigo-50 dark:bg-indigo-950/50 text-indigo-600 dark:text-indigo-400 border border-indigo-200 dark:border-indigo-800'
                  : 'text-slate-600 dark:text-slate-400 hover:text-slate-900 hover:bg-slate-100 dark:hover:bg-slate-800'
              }`}
            >
              <ShieldAlert className="w-4 h-4" />
              TPO Audit Log
            </button>
          </>
        )}
      </div>

      {/* TAB 1: OVERVIEW */}
      {activeTab === 'overview' && (
        <div className="space-y-6">
          {/* STUDENT OVERVIEW */}
          {isStudent ? (
            <div className="space-y-6">
              {/* Placement Status Ribbon */}
              <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                <div className="p-5 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
                  <span className="text-xs text-slate-500 font-medium">Placement Status</span>
                  <div className="mt-2 flex items-center gap-2">
                    {studentSummaryLoading ? (
                      <span className="text-sm text-slate-500">Loading...</span>
                    ) : studentSummaryError ? (
                      <span className="text-sm text-slate-500">Unavailable</span>
                    ) : studentSummary?.placed ? (
                      <span className="inline-flex items-center gap-1.5 px-3 py-1 bg-emerald-100 text-emerald-800 dark:bg-emerald-900/40 dark:text-emerald-300 font-bold rounded-lg text-sm">
                        <CheckCircle2 className="w-4 h-4" /> PLACED
                      </span>
                    ) : studentSummary ? (
                      <span className="inline-flex items-center gap-1.5 px-3 py-1 bg-amber-100 text-amber-800 dark:bg-amber-900/40 dark:text-amber-300 font-bold rounded-lg text-sm">
                        <Clock className="w-4 h-4" /> NOT PLACED
                      </span>
                    ) : <span className="text-sm text-slate-500">Unavailable</span>}
                  </div>
                </div>

                <div className="p-5 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
                  <span className="text-xs text-slate-500 font-medium">Highest Offered CTC</span>
                  <div className="mt-2 text-2xl font-black text-slate-900 dark:text-white">
                    {studentSummary ? `₹${studentSummary.highestOfferedCtc.toFixed(2)}` : studentSummaryLoading ? 'Loading...' : 'Unavailable'} <span className="text-xs font-normal text-slate-500">{studentSummary ? 'LPA' : ''}</span>
                  </div>
                </div>

                <div className="p-5 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
                  <span className="text-xs text-slate-500 font-medium">Active Applications</span>
                  <div className="mt-2 text-2xl font-black text-slate-900 dark:text-white">
                    {studentSummary ? studentSummary.activeApplications.length : studentSummaryLoading ? 'Loading...' : 'Unavailable'}
                  </div>
                </div>

                <div className="p-5 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
                  <span className="text-xs text-slate-500 font-medium">AI Readiness Index</span>
                  <div className="mt-2 text-2xl font-black text-indigo-600 dark:text-indigo-400">
                    {studentSummary?.skillProfile ? `${studentSummary.skillProfile.compositeReadiness.toFixed(1)}%` : studentSummaryLoading ? 'Loading...' : 'Unavailable'}
                  </div>
                </div>
              </div>

              {/* AI Skill Gap & Readiness Radar */}
              <div className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm">
                <div className="flex items-center justify-between mb-4">
                  <div className="flex items-center gap-2">
                    <Sparkles className="w-5 h-5 text-indigo-600 dark:text-indigo-400" />
                    <h2 className="text-lg font-bold text-slate-900 dark:text-white">AI Placement Readiness & Skill Assessment</h2>
                  </div>
                  <span className="text-xs text-slate-500 font-medium">Target Role: {studentSummary?.skillProfile?.targetRole || 'Not set'}</span>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-5 gap-4 my-6">
                  <div className="p-4 rounded-xl bg-slate-50 dark:bg-slate-800/60 border border-slate-200 dark:border-slate-700/60">
                    <div className="flex justify-between text-xs text-slate-500 font-medium mb-1">
                      <span>DSA & Algorithms</span>
                      <span className="font-bold text-slate-900 dark:text-white">{studentSummary?.skillProfile ? `${studentSummary.skillProfile.dsaScore}%` : 'Unavailable'}</span>
                    </div>
                    <div className="w-full bg-slate-200 dark:bg-slate-700 h-2 rounded-full overflow-hidden">
                      {studentSummary?.skillProfile && <div className="bg-indigo-600 h-2 rounded-full" style={{ width: `${studentSummary.skillProfile.dsaScore}%` }} />}
                    </div>
                    <span className="text-[10px] text-slate-400 mt-2 block">Weight: 30%</span>
                  </div>

                  <div className="p-4 rounded-xl bg-slate-50 dark:bg-slate-800/60 border border-slate-200 dark:border-slate-700/60">
                    <div className="flex justify-between text-xs text-slate-500 font-medium mb-1">
                      <span>Core CS & OS/DBMS</span>
                      <span className="font-bold text-slate-900 dark:text-white">{studentSummary?.skillProfile ? `${studentSummary.skillProfile.coreCsScore}%` : 'Unavailable'}</span>
                    </div>
                    <div className="w-full bg-slate-200 dark:bg-slate-700 h-2 rounded-full overflow-hidden">
                      {studentSummary?.skillProfile && <div className="bg-blue-600 h-2 rounded-full" style={{ width: `${studentSummary.skillProfile.coreCsScore}%` }} />}
                    </div>
                    <span className="text-[10px] text-slate-400 mt-2 block">Weight: 25%</span>
                  </div>

                  <div className="p-4 rounded-xl bg-slate-50 dark:bg-slate-800/60 border border-slate-200 dark:border-slate-700/60">
                    <div className="flex justify-between text-xs text-slate-500 font-medium mb-1">
                      <span>Quantitative Aptitude</span>
                      <span className="font-bold text-slate-900 dark:text-white">{studentSummary?.skillProfile ? `${studentSummary.skillProfile.aptitudeScore}%` : 'Unavailable'}</span>
                    </div>
                    <div className="w-full bg-slate-200 dark:bg-slate-700 h-2 rounded-full overflow-hidden">
                      {studentSummary?.skillProfile && <div className="bg-emerald-600 h-2 rounded-full" style={{ width: `${studentSummary.skillProfile.aptitudeScore}%` }} />}
                    </div>
                    <span className="text-[10px] text-slate-400 mt-2 block">Weight: 20%</span>
                  </div>

                  <div className="p-4 rounded-xl bg-slate-50 dark:bg-slate-800/60 border border-slate-200 dark:border-slate-700/60">
                    <div className="flex justify-between text-xs text-slate-500 font-medium mb-1">
                      <span>Mock Interview</span>
                      <span className="font-bold text-slate-900 dark:text-white">{studentSummary?.skillProfile ? `${studentSummary.skillProfile.mockInterviewScore}%` : 'Unavailable'}</span>
                    </div>
                    <div className="w-full bg-slate-200 dark:bg-slate-700 h-2 rounded-full overflow-hidden">
                      {studentSummary?.skillProfile && <div className="bg-amber-600 h-2 rounded-full" style={{ width: `${studentSummary.skillProfile.mockInterviewScore}%` }} />}
                    </div>
                    <span className="text-[10px] text-slate-400 mt-2 block">Weight: 15%</span>
                  </div>

                  <div className="p-4 rounded-xl bg-slate-50 dark:bg-slate-800/60 border border-slate-200 dark:border-slate-700/60">
                    <div className="flex justify-between text-xs text-slate-500 font-medium mb-1">
                      <span>Soft Skills & Verbal</span>
                      <span className="font-bold text-slate-900 dark:text-white">{studentSummary?.skillProfile ? `${studentSummary.skillProfile.softSkillsScore}%` : 'Unavailable'}</span>
                    </div>
                    <div className="w-full bg-slate-200 dark:bg-slate-700 h-2 rounded-full overflow-hidden">
                      {studentSummary?.skillProfile && <div className="bg-purple-600 h-2 rounded-full" style={{ width: `${studentSummary.skillProfile.softSkillsScore}%` }} />}
                    </div>
                    <span className="text-[10px] text-slate-400 mt-2 block">Weight: 10%</span>
                  </div>
                </div>

                {/* AI Recommendations */}
                <div className="mt-4 p-4 rounded-xl bg-indigo-50/50 dark:bg-indigo-950/30 border border-indigo-100 dark:border-indigo-900/50">
                  <span className="text-xs font-bold text-indigo-900 dark:text-indigo-300 flex items-center gap-1.5 mb-2">
                    <Sparkles className="w-4 h-4 text-indigo-600 dark:text-indigo-400" />
                    AI Career Guidance & Gap Analysis
                  </span>
                  <div className="space-y-1.5">
                    {studentSummary?.aiCareerRecommendations && studentSummary.aiCareerRecommendations.length > 0 ? (
                      studentSummary.aiCareerRecommendations.map((rec, idx) => (
                        <p key={idx} className="text-xs text-slate-700 dark:text-slate-300 flex items-start gap-2">
                          <span className="text-indigo-500 font-bold">•</span>
                          {rec}
                        </p>
                      ))
                    ) : (
                      <p className="text-xs text-slate-500">No career recommendations are available for this profile.</p>
                    )}
                  </div>
                </div>
              </div>
            </div>
          ) : (
            /* INSTITUTIONAL TPO DASHBOARD */
            <div className="space-y-6">
              {/* Metric Cards */}
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
                <div className="p-5 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
                  <div className="flex items-center justify-between">
                    <span className="text-xs text-slate-500 font-medium">Placement Rate</span>
                    <TrendingUp className="w-4 h-4 text-emerald-500" />
                  </div>
                  <div className="mt-2 flex items-baseline gap-2">
                    <span className="text-3xl font-black text-slate-900 dark:text-white">
                      {dashboard?.placementRatePercentage != null ? `${dashboard.placementRatePercentage}%` : dashboardLoading ? 'Loading...' : 'Unavailable'}
                    </span>
                    <span className="text-xs text-slate-500">
                      {dashboard ? `(${dashboard.totalPlacedStudents}/${dashboard.totalStudents} students)` : ''}
                    </span>
                  </div>
                </div>

                <div className="p-5 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
                  <div className="flex items-center justify-between">
                    <span className="text-xs text-slate-500 font-medium">Average CTC</span>
                    <Award className="w-4 h-4 text-indigo-500" />
                  </div>
                  <div className="mt-2 text-3xl font-black text-slate-900 dark:text-white">
                    {dashboard?.averageCtcLpa != null ? `₹${dashboard.averageCtcLpa.toFixed(2)}` : dashboardLoading ? 'Loading...' : 'Unavailable'} <span className="text-sm font-normal text-slate-500">{dashboard?.averageCtcLpa != null ? 'LPA' : ''}</span>
                  </div>
                </div>

                <div className="p-5 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
                  <div className="flex items-center justify-between">
                    <span className="text-xs text-slate-500 font-medium">Highest Package</span>
                    <Sparkles className="w-4 h-4 text-amber-500" />
                  </div>
                  <div className="mt-2 text-3xl font-black text-slate-900 dark:text-white">
                    {dashboard?.highestCtcLpa != null ? `₹${dashboard.highestCtcLpa.toFixed(2)}` : dashboardLoading ? 'Loading...' : 'Unavailable'} <span className="text-sm font-normal text-slate-500">{dashboard?.highestCtcLpa != null ? 'LPA' : ''}</span>
                  </div>
                </div>

                <div className="p-5 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
                  <div className="flex items-center justify-between">
                    <span className="text-xs text-slate-500 font-medium">Recruitment Drives</span>
                    <Briefcase className="w-4 h-4 text-purple-500" />
                  </div>
                  <div className="mt-2 flex items-baseline gap-2">
                    <span className="text-3xl font-black text-slate-900 dark:text-white">
                      {dashboard ? dashboard.totalDrivesConducted : dashboardLoading ? 'Loading...' : 'Unavailable'}
                    </span>
                    <span className="text-xs text-emerald-600 dark:text-emerald-400 font-semibold">
                      {dashboard ? `(${dashboard.upcomingDrivesCount} upcoming)` : ''}
                    </span>
                  </div>
                </div>
              </div>

              {/* Department & Tier Analytics */}
              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                {/* Department Placements */}
                <div className="p-6 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
                  <h3 className="text-base font-bold text-slate-900 dark:text-white mb-4">Department-wise Placement Realization</h3>
                  <div className="space-y-4">
                    {dashboard?.departmentPlacements && dashboard.departmentPlacements.length > 0 ? (
                      dashboard.departmentPlacements.map((dept) => (
                        <div key={dept.departmentId} className="space-y-1.5">
                          <div className="flex justify-between text-xs font-semibold text-slate-700 dark:text-slate-300">
                            <span>{dept.departmentName} ({dept.departmentCode})</span>
                            <span>{dept.placedStudents}/{dept.totalStudents} placed ({dept.placementPercentage == null ? '—' : `${dept.placementPercentage}%`}) • Avg {dept.averageCtcLpa == null ? 'Unavailable' : `₹${dept.averageCtcLpa} LPA`}</span>
                          </div>
                          <div className="w-full bg-slate-100 dark:bg-slate-800 h-2.5 rounded-full overflow-hidden">
                            <div
                              className="bg-indigo-600 h-2.5 rounded-full transition-all duration-500"
                              style={{ width: `${Math.min(100, dept.placementPercentage ?? 0)}%` }}
                            />
                          </div>
                        </div>
                      ))
                    ) : (
                      <p className="text-xs text-slate-500">No departmental statistics available.</p>
                    )}
                  </div>
                </div>

                {/* Tier-wise Placements */}
                <div className="p-6 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
                  <h3 className="text-base font-bold text-slate-900 dark:text-white mb-4">Hiring Distribution by Tier</h3>
                  <div className="space-y-4">
                    {dashboard?.tierPlacements && dashboard.tierPlacements.length > 0 ? (
                      dashboard.tierPlacements.map((tp, idx) => (
                        <div key={idx} className="p-4 rounded-xl bg-slate-50 dark:bg-slate-800/60 border border-slate-200 dark:border-slate-700/60 flex items-center justify-between">
                          <div>
                            <span className="font-bold text-sm text-slate-900 dark:text-white">{tp.tierLabel}</span>
                            <div className="text-xs text-slate-500 mt-0.5">{tp.totalDrives} drives • {tp.totalOffers} offers accepted</div>
                          </div>
                          <div className="text-right">
                            <span className="font-black text-base text-indigo-600 dark:text-indigo-400">{tp.averageCtcLpa == null ? 'Unavailable' : `₹${tp.averageCtcLpa} LPA`}</span>
                            <span className="text-[10px] text-slate-400 block">Average accepted offer</span>
                          </div>
                        </div>
                      ))
                    ) : (
                      <p className="text-xs text-slate-500">No tier distribution data available.</p>
                    )}
                  </div>
                </div>
              </div>

              {/* AI Strategic Placement Insights */}
              <div className="p-6 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 shadow-sm">
                <div className="flex items-center gap-2 mb-4">
                  <Sparkles className="w-5 h-5 text-indigo-600 dark:text-indigo-400" />
                  <h3 className="text-base font-bold text-slate-900 dark:text-white">Placement insights</h3>
                </div>
                <div className="space-y-2.5">
                  {dashboard?.aiPlacementInsights?.map((insight, idx) => (
                    <div key={idx} className="p-3.5 rounded-xl bg-indigo-50/60 dark:bg-indigo-950/30 border border-indigo-100 dark:border-indigo-900/50 text-xs text-slate-700 dark:text-slate-300 flex items-start gap-2.5">
                      <CheckCircle2 className="w-4 h-4 text-indigo-600 dark:text-indigo-400 flex-shrink-0 mt-0.5" />
                      <span>{insight}</span>
                    </div>
                  ))}
                  {!dashboardLoading && dashboard?.aiPlacementInsights?.length === 0 && (
                    <p className="text-xs text-slate-500">AI placement insights are not configured. The metrics above reflect stored placement records.</p>
                  )}
                </div>
              </div>
            </div>
          )}
        </div>
      )}

      {/* TAB 2: PLACEMENT DRIVES */}
      {activeTab === 'drives' && (
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-bold text-slate-900 dark:text-white">Active Recruitment Drives</h2>
            <span className="text-xs text-slate-500 font-medium">All drives require eligibility validation</span>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
            {drivesPage?.content && drivesPage.content.length > 0 ? (
              drivesPage.content.map((drive) => (
                <div
                  key={drive.id}
                  className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-5 shadow-sm hover:border-indigo-300 dark:hover:border-indigo-700 transition flex flex-col justify-between"
                >
                  <div>
                    <div className="flex items-start justify-between gap-2">
                      <div>
                        <span className="font-bold text-base text-slate-900 dark:text-white">{drive.companyName}</span>
                        <p className="text-xs font-medium text-indigo-600 dark:text-indigo-400 mt-0.5">{drive.jobRole}</p>
                      </div>
                      {getTierBadge(drive.companyTier)}
                    </div>

                    <div className="mt-4 p-3 bg-slate-50 dark:bg-slate-800/60 rounded-xl space-y-1.5 text-xs text-slate-600 dark:text-slate-300">
                      <div className="flex justify-between">
                        <span className="text-slate-500">Package (CTC):</span>
                        <span className="font-black text-slate-900 dark:text-white">₹{drive.ctcLpa.toFixed(2)} LPA</span>
                      </div>
                      <div className="flex justify-between">
                        <span className="text-slate-500">Min CGPA:</span>
                        <span className="font-semibold text-slate-900 dark:text-white">{drive.minCgpa.toFixed(2)}</span>
                      </div>
                      <div className="flex justify-between">
                        <span className="text-slate-500">Min Attendance:</span>
                        <span className="font-semibold text-slate-900 dark:text-white">{drive.minAttendancePct.toFixed(1)}%</span>
                      </div>
                      <div className="flex justify-between">
                        <span className="text-slate-500">Eligible Branches:</span>
                        <span className="font-semibold text-slate-900 dark:text-white">{drive.eligibleDepartments}</span>
                      </div>
                    </div>

                    <div className="mt-3 flex items-center justify-between text-[11px] text-slate-500">
                      <span>Drive Date: {drive.driveDate}</span>
                      <span>{drive.totalApplicants} Applied</span>
                    </div>
                  </div>

                  <div className="mt-4 pt-3 border-t border-slate-100 dark:border-slate-800 flex items-center gap-2">
                    {isStudent ? (
                      <button
                        onClick={() => handleApplyDrive(drive.id)}
                        className="w-full py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-medium text-xs rounded-xl transition flex items-center justify-center gap-1.5 shadow-sm"
                      >
                        Apply for Drive <ArrowUpRight className="w-3.5 h-3.5" />
                      </button>
                    ) : (
                      <button
                        onClick={() => {
                          setActiveTab('applications');
                        }}
                        className="w-full py-2 bg-slate-100 dark:bg-slate-800 hover:bg-slate-200 dark:hover:bg-slate-700 text-slate-700 dark:text-slate-200 font-medium text-xs rounded-xl transition flex items-center justify-center gap-1.5"
                      >
                        View Applicants ({drive.totalApplicants})
                      </button>
                    )}
                  </div>
                </div>
              ))
            ) : (
              <div className="col-span-3 p-8 text-center bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800">
                <Briefcase className="w-8 h-8 text-slate-400 mx-auto mb-2" />
                <p className="text-sm font-medium text-slate-600 dark:text-slate-400">No recruitment drives scheduled currently.</p>
              </div>
            )}
          </div>
        </div>
      )}

      {/* TAB 3: APPLICATIONS */}
      {activeTab === 'applications' && (
        <div className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden shadow-sm">
          <div className="p-5 border-b border-slate-200 dark:border-slate-800 flex items-center justify-between">
            <h2 className="text-lg font-bold text-slate-900 dark:text-white">
              {isStudent ? 'My Drive Applications' : 'Candidate Pipeline Management'}
            </h2>
            <span className="text-xs text-slate-500">Live multi-stage recruitment pipeline</span>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="bg-slate-50 dark:bg-slate-800/75 text-slate-600 dark:text-slate-400 font-bold border-b border-slate-200 dark:border-slate-800">
                <tr>
                  <th className="p-4">Candidate</th>
                  <th className="p-4">Company & Role</th>
                  <th className="p-4">Package</th>
                  <th className="p-4">Stage</th>
                  <th className="p-4">Applied Date</th>
                  {!isStudent && <th className="p-4 text-right">Pipeline Action</th>}
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800 text-slate-700 dark:text-slate-300">
                {(isStudent ? studentSummary?.activeApplications : applicationsPage?.content)?.map((app) => (
                  <tr key={app.id} className="hover:bg-slate-50 dark:hover:bg-slate-800/40 transition">
                    <td className="p-4">
                      <div className="font-bold text-slate-900 dark:text-white">{app.studentName}</div>
                      <div className="text-[11px] text-slate-500">{app.enrollmentNo} • {app.departmentCode || 'CSE'}</div>
                    </td>
                    <td className="p-4">
                      <div className="font-bold text-slate-900 dark:text-white">{app.companyName}</div>
                      <div className="text-[11px] text-slate-500">{app.jobRole}</div>
                    </td>
                    <td className="p-4 font-bold text-slate-900 dark:text-white">
                      ₹{app.ctcLpa.toFixed(2)} LPA
                    </td>
                    <td className="p-4">
                      {getStageBadge(app.currentStage)}
                    </td>
                    <td className="p-4 text-slate-500">
                      {new Date(app.appliedAt).toLocaleDateString()}
                    </td>
                    {!isStudent && (
                      <td className="p-4 text-right">
                        <select
                          value={app.currentStage}
                          onChange={(e) => handleStageChange(app.id, e.target.value as ApplicationStage)}
                          className="px-2.5 py-1 text-xs rounded-lg border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-800 dark:text-slate-200 focus:outline-none"
                        >
                          <option value="APPLIED">Applied</option>
                          <option value="OA_CLEARED">OA Cleared</option>
                          <option value="TECHNICAL_ROUND">Technical</option>
                          <option value="HR_ROUND">HR Round</option>
                          <option value="OFFERED">Offered</option>
                          <option value="REJECTED">Rejected</option>
                        </select>
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* TAB 4: OFFERS */}
      {activeTab === 'offers' && (
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-bold text-slate-900 dark:text-white">Placement Offers</h2>
            {!isStudent && (
              <button
                onClick={() => setShowCreateOfferModal(true)}
                className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-indigo-600 text-white text-xs font-semibold rounded-lg hover:bg-indigo-700 transition"
              >
                <Plus className="w-3.5 h-3.5" /> Release Offer
              </button>
            )}
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
            {(isStudent ? studentSummary?.activeOffers : offersPage?.content)?.map((offer) => (
              <div
                key={offer.id}
                className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-5 shadow-sm flex flex-col justify-between"
              >
                <div>
                  <div className="flex items-start justify-between">
                    <div>
                      <span className="font-bold text-base text-slate-900 dark:text-white">{offer.companyName}</span>
                      <p className="text-xs text-indigo-600 dark:text-indigo-400 font-medium">{offer.jobRole}</p>
                    </div>
                    <span
                      className={`px-2.5 py-0.5 rounded-full text-xs font-semibold ${
                        offer.status === 'ACCEPTED'
                          ? 'bg-emerald-100 text-emerald-800 dark:bg-emerald-900/40 dark:text-emerald-300'
                          : offer.status === 'DECLINED'
                          ? 'bg-rose-100 text-rose-800 dark:bg-rose-900/40 dark:text-rose-300'
                          : 'bg-amber-100 text-amber-800 dark:bg-amber-900/40 dark:text-amber-300'
                      }`}
                    >
                      {offer.status}
                    </span>
                  </div>

                  <div className="mt-4 p-3 bg-slate-50 dark:bg-slate-800/60 rounded-xl space-y-1.5 text-xs text-slate-600 dark:text-slate-300">
                    <div className="flex justify-between">
                      <span className="text-slate-500">Student:</span>
                      <span className="font-bold text-slate-900 dark:text-white">{offer.studentName} ({offer.enrollmentNo})</span>
                    </div>
                    <div className="flex justify-between">
                      <span className="text-slate-500">Offered CTC:</span>
                      <span className="font-black text-slate-900 dark:text-white">₹{offer.ctcLpa.toFixed(2)} LPA</span>
                    </div>
                    <div className="flex justify-between">
                      <span className="text-slate-500">Joining Date:</span>
                      <span className="font-semibold text-slate-900 dark:text-white">{offer.joiningDate || 'TBD'}</span>
                    </div>
                    <div className="flex justify-between">
                      <span className="text-slate-500">TPO Verification:</span>
                      <span className="font-semibold text-slate-900 dark:text-white">
                        {offer.verifiedBy ? `Verified (${offer.verifiedBy})` : 'Pending TPO Desk'}
                      </span>
                    </div>
                  </div>
                </div>

                <div className="mt-4 pt-3 border-t border-slate-100 dark:border-slate-800 flex items-center gap-2">
                  {isStudent && offer.status === 'PENDING' && (
                    <>
                      <button
                        onClick={() => handleRespondOffer(offer.id, 'ACCEPTED')}
                        className="flex-1 py-1.5 bg-emerald-600 hover:bg-emerald-700 text-white font-semibold text-xs rounded-lg transition"
                      >
                        Accept Offer
                      </button>
                      <button
                        onClick={() => handleRespondOffer(offer.id, 'DECLINED')}
                        className="flex-1 py-1.5 bg-rose-600 hover:bg-rose-700 text-white font-semibold text-xs rounded-lg transition"
                      >
                        Decline
                      </button>
                    </>
                  )}
                  {!isStudent && !offer.verifiedBy && (
                    <button
                      onClick={() => handleVerifyOffer(offer.id)}
                      className="w-full py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold text-xs rounded-lg transition"
                    >
                      Verify & Seal Offer
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* TAB 5: COMPANIES (TPO / Admin) */}
      {!isStudent && activeTab === 'companies' && (
        <div className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden shadow-sm">
          <div className="p-5 border-b border-slate-200 dark:border-slate-800 flex items-center justify-between">
            <h2 className="text-lg font-bold text-slate-900 dark:text-white">Corporate Recruiting Partners</h2>
            <button
              onClick={() => setShowCreateCompanyModal(true)}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 bg-indigo-600 text-white text-xs font-semibold rounded-lg hover:bg-indigo-700 transition"
            >
              <Plus className="w-3.5 h-3.5" /> Onboard Company
            </button>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="bg-slate-50 dark:bg-slate-800/75 text-slate-600 dark:text-slate-400 font-bold border-b border-slate-200 dark:border-slate-800">
                <tr>
                  <th className="p-4">Company Name</th>
                  <th className="p-4">Tier Category</th>
                  <th className="p-4">Industry Domain</th>
                  <th className="p-4">Contact</th>
                  <th className="p-4">Active Drives</th>
                  <th className="p-4">Total Hired</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800 text-slate-700 dark:text-slate-300">
                {companiesPage?.content?.map((comp) => (
                  <tr key={comp.id} className="hover:bg-slate-50 dark:hover:bg-slate-800/40 transition">
                    <td className="p-4 font-bold text-slate-900 dark:text-white">
                      {comp.name} <span className="text-[10px] text-slate-400">({comp.code})</span>
                    </td>
                    <td className="p-4">
                      {getTierBadge(comp.tier)}
                    </td>
                    <td className="p-4 text-slate-500">
                      {comp.industry || 'Information Technology'}
                    </td>
                    <td className="p-4 text-slate-500">
                      {comp.contactEmail || 'hr@campus.com'}
                    </td>
                    <td className="p-4 font-bold text-slate-900 dark:text-white">
                      {comp.activeDrivesCount || 1}
                    </td>
                    <td className="p-4 font-bold text-indigo-600 dark:text-indigo-400">
                      {comp.totalHiredCount || 0}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* TAB 6: AUDIT LOG (TPO / Admin) */}
      {!isStudent && activeTab === 'audit' && (
        <div className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden shadow-sm">
          <div className="p-5 border-b border-slate-200 dark:border-slate-800 flex items-center justify-between">
            <h2 className="text-lg font-bold text-slate-900 dark:text-white">Placement Audit Trail</h2>
            <span className="text-xs text-slate-500">Immutable ledger of placement actions</span>
          </div>

          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="bg-slate-50 dark:bg-slate-800/75 text-slate-600 dark:text-slate-400 font-bold border-b border-slate-200 dark:border-slate-800">
                <tr>
                  <th className="p-4">Timestamp</th>
                  <th className="p-4">Actor</th>
                  <th className="p-4">Action</th>
                  <th className="p-4">Entity</th>
                  <th className="p-4">Remarks</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800 text-slate-700 dark:text-slate-300">
                {auditLogsPage?.content?.map((log) => (
                  <tr key={log.id} className="hover:bg-slate-50 dark:hover:bg-slate-800/40 transition">
                    <td className="p-4 text-slate-500">
                      {new Date(log.createdAt).toLocaleString()}
                    </td>
                    <td className="p-4 font-semibold text-slate-900 dark:text-white">
                      {log.actorUsername || 'System'}
                    </td>
                    <td className="p-4">
                      <span className="px-2 py-0.5 rounded bg-slate-100 dark:bg-slate-800 font-mono text-[11px] text-indigo-600 dark:text-indigo-400">
                        {log.action}
                      </span>
                    </td>
                    <td className="p-4 text-slate-500">
                      {log.entityType}
                    </td>
                    <td className="p-4 text-slate-600 dark:text-slate-300">
                      {log.reason || log.newValue || 'N/A'}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* MODAL: ONBOARD COMPANY */}
      {showCreateCompanyModal && (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 max-w-lg w-full p-6 shadow-2xl">
            <h3 className="text-lg font-bold text-slate-900 dark:text-white mb-4">Onboard Corporate Partner</h3>
            <form onSubmit={handleCreateCompanySubmit} className="space-y-4 text-xs">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Company Name</label>
                  <input
                    type="text"
                    required
                    value={newCompany.name}
                    onChange={(e) => setNewCompany({ ...newCompany, name: e.target.value })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                  />
                </div>
                <div>
                  <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Company Code</label>
                  <input
                    type="text"
                    required
                    value={newCompany.code}
                    onChange={(e) => setNewCompany({ ...newCompany, code: e.target.value.toUpperCase() })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                  />
                </div>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Tier Category</label>
                  <select
                    value={newCompany.tier}
                    onChange={(e) => setNewCompany({ ...newCompany, tier: e.target.value as CompanyTier })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                  >
                    <option value="TIER_1_DREAM">Tier-1 Dream (₹20+ LPA)</option>
                    <option value="TIER_2_CORE">Tier-2 Core (₹10–20 LPA)</option>
                    <option value="TIER_3_MASS">Tier-3 Mass</option>
                  </select>
                </div>
                <div>
                  <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Industry Domain</label>
                  <input
                    type="text"
                    value={newCompany.industry}
                    onChange={(e) => setNewCompany({ ...newCompany, industry: e.target.value })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                  />
                </div>
              </div>

              <div>
                <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Contact Email</label>
                <input
                  type="email"
                  value={newCompany.contactEmail}
                  onChange={(e) => setNewCompany({ ...newCompany, contactEmail: e.target.value })}
                  className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                />
              </div>

              <div className="flex justify-end gap-2 pt-4">
                <button
                  type="button"
                  onClick={() => setShowCreateCompanyModal(false)}
                  className="px-4 py-2 rounded-xl border border-slate-300 dark:border-slate-700 text-slate-700 dark:text-slate-300"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 rounded-xl bg-indigo-600 hover:bg-indigo-700 text-white font-medium shadow-sm"
                >
                  Save Company
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL: CREATE DRIVE */}
      {showCreateDriveModal && (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 max-w-lg w-full p-6 shadow-2xl">
            <h3 className="text-lg font-bold text-slate-900 dark:text-white mb-4">Schedule Campus Recruitment Drive</h3>
            <form onSubmit={handleCreateDriveSubmit} className="space-y-4 text-xs">
              <div>
                <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Recruiting Company</label>
                <select
                  required
                  value={newDrive.companyId}
                  onChange={(e) => setNewDrive({ ...newDrive, companyId: e.target.value })}
                  className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                >
                  <option value="">-- Select Company --</option>
                  {companiesPage?.content?.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.name} ({c.tier})
                    </option>
                  ))}
                </select>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Job Role</label>
                  <input
                    type="text"
                    required
                    placeholder="e.g. Software Engineer"
                    value={newDrive.jobRole}
                    onChange={(e) => setNewDrive({ ...newDrive, jobRole: e.target.value })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                  />
                </div>
                <div>
                  <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Package CTC (₹ LPA)</label>
                  <input
                    type="number"
                    step="0.1"
                    required
                    value={newDrive.ctcLpa}
                    onChange={(e) => setNewDrive({ ...newDrive, ctcLpa: parseFloat(e.target.value) })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                  />
                </div>
              </div>

              <div className="grid grid-cols-3 gap-4">
                <div>
                  <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Min CGPA</label>
                  <input
                    type="number"
                    step="0.01"
                    required
                    value={newDrive.minCgpa}
                    onChange={(e) => setNewDrive({ ...newDrive, minCgpa: parseFloat(e.target.value) })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                  />
                </div>
                <div>
                  <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Min Attendance (%)</label>
                  <input
                    type="number"
                    step="0.1"
                    required
                    value={newDrive.minAttendancePct}
                    onChange={(e) => setNewDrive({ ...newDrive, minAttendancePct: parseFloat(e.target.value) })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                  />
                </div>
                <div>
                  <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Max Backlogs</label>
                  <input
                    type="number"
                    required
                    value={newDrive.maxBacklogs}
                    onChange={(e) => setNewDrive({ ...newDrive, maxBacklogs: parseInt(e.target.value) })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                  />
                </div>
              </div>

              <div>
                <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Eligible Branches (comma-separated)</label>
                <input
                  type="text"
                  value={newDrive.eligibleDepartments}
                  onChange={(e) => setNewDrive({ ...newDrive, eligibleDepartments: e.target.value })}
                  className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                />
              </div>

              <div className="flex justify-end gap-2 pt-4">
                <button
                  type="button"
                  onClick={() => setShowCreateDriveModal(false)}
                  className="px-4 py-2 rounded-xl border border-slate-300 dark:border-slate-700 text-slate-700 dark:text-slate-300"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 rounded-xl bg-indigo-600 hover:bg-indigo-700 text-white font-medium shadow-sm"
                >
                  Publish Drive
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL: RELEASE OFFER */}
      {showCreateOfferModal && (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 max-w-lg w-full p-6 shadow-2xl">
            <h3 className="text-lg font-bold text-slate-900 dark:text-white mb-4">Release Placement Offer</h3>
            <form onSubmit={handleCreateOfferSubmit} className="space-y-4 text-xs">
              <div>
                <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Application Reference</label>
                <select
                  required
                  value={newOffer.applicationId}
                  onChange={(e) => setNewOffer({ ...newOffer, applicationId: e.target.value })}
                  className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                >
                  <option value="">-- Select Application --</option>
                  {applicationsPage?.content?.map((app) => (
                    <option key={app.id} value={app.id}>
                      {app.studentName} ({app.enrollmentNo}) - {app.companyName} ({app.jobRole})
                    </option>
                  ))}
                </select>
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Offered CTC (₹ LPA)</label>
                  <input
                    type="number"
                    step="0.1"
                    required
                    value={newOffer.ctcLpa}
                    onChange={(e) => setNewOffer({ ...newOffer, ctcLpa: parseFloat(e.target.value) })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                  />
                </div>
                <div>
                  <label className="block text-slate-600 dark:text-slate-400 font-medium mb-1">Joining Date</label>
                  <input
                    type="date"
                    value={newOffer.joiningDate}
                    onChange={(e) => setNewOffer({ ...newOffer, joiningDate: e.target.value })}
                    className="w-full px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white"
                  />
                </div>
              </div>

              <div className="flex justify-end gap-2 pt-4">
                <button
                  type="button"
                  onClick={() => setShowCreateOfferModal(false)}
                  className="px-4 py-2 rounded-xl border border-slate-300 dark:border-slate-700 text-slate-700 dark:text-slate-300"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 rounded-xl bg-indigo-600 hover:bg-indigo-700 text-white font-medium shadow-sm"
                >
                  Issue Offer
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
