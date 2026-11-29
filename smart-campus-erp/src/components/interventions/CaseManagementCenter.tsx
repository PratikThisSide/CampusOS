import { useState, useEffect, useCallback } from 'react';
import {
  LifeBuoy,
  Sparkles,
  CheckCircle2,
  AlertTriangle,
  Clock,
  RefreshCw,
  Search,
  Repeat,
  ShieldCheck,
  TrendingDown,
  TrendingUp,
  Minus,
  Send,
  UserCheck,
  BarChart3,
  X,
  AlertOctagon,
  ChevronRight,
} from 'lucide-react';
import type { LucideIcon } from 'lucide-react';
import { caseManagementApi } from '@/api/caseManagement';
import { useAuth } from '@/context/authContext';
import type {
  AcademicCase,
  AcademicCaseDetail,
  FacultyCandidate,
  AiAssignmentRecommendation,
  FacultyWorkload,
  InterventionAnalytics,
  InterventionHealth,
  InterventionPriority,
  InterventionStatus,
  NoteVisibility,
} from '@/types/caseManagement';

const HEALTH_CONFIG: Record<
  InterventionHealth,
  { label: string; bg: string; text: string; border: string; icon: LucideIcon }
> = {
  ON_TRACK: { label: 'On Track', bg: 'bg-emerald-500/10', text: 'text-emerald-400', border: 'border-emerald-500/30', icon: CheckCircle2 },
  AT_RISK: { label: 'At Risk', bg: 'bg-amber-500/10', text: 'text-amber-400', border: 'border-amber-500/30', icon: AlertTriangle },
  OVERDUE: { label: 'Overdue', bg: 'bg-rose-500/10', text: 'text-rose-400', border: 'border-rose-500/30', icon: Clock },
  STALLED: { label: 'Stalled', bg: 'bg-purple-500/10', text: 'text-purple-400', border: 'border-purple-500/30', icon: AlertOctagon },
  ESCALATED: { label: 'Escalated', bg: 'bg-orange-500/10', text: 'text-orange-400', border: 'border-orange-500/30', icon: AlertTriangle },
  COMPLETED: { label: 'Completed', bg: 'bg-blue-500/10', text: 'text-blue-400', border: 'border-blue-500/30', icon: CheckCircle2 },
  RESOLVED: { label: 'Resolved', bg: 'bg-teal-500/10', text: 'text-teal-400', border: 'border-teal-500/30', icon: ShieldCheck },
};

const PRIORITY_CONFIG: Record<
  InterventionPriority,
  { label: string; bg: string; text: string; border: string }
> = {
  LOW: { label: 'Low', bg: 'bg-slate-800', text: 'text-slate-300', border: 'border-slate-700' },
  MEDIUM: { label: 'Medium', bg: 'bg-blue-500/10', text: 'text-blue-400', border: 'border-blue-500/30' },
  HIGH: { label: 'High', bg: 'bg-amber-500/10', text: 'text-amber-400', border: 'border-amber-500/30' },
  CRITICAL: { label: 'Critical', bg: 'bg-rose-500/10', text: 'text-rose-400', border: 'border-rose-500/30' },
};

export function CaseManagementCenter() {
  const { user } = useAuth();
  const isStudent = user?.role === 'STUDENT';
  const isHodOrAdmin = user?.role === 'HOD' || user?.role === 'ADMIN' || user?.role === 'PRINCIPAL';

  // Active View Tab: 'CASES' or 'WORKLOAD'
  const [viewTab, setViewTab] = useState<'CASES' | 'WORKLOAD'>('CASES');

  // Cases List State
  const [cases, setCases] = useState<AcademicCase[]>([]);
  const [totalCases, setTotalCases] = useState<number>(0);
  const [loadingCases, setLoadingCases] = useState<boolean>(false);
  const [analytics, setAnalytics] = useState<InterventionAnalytics | null>(null);

  // Filter Toolbar State
  const [searchQuery, setSearchQuery] = useState<string>('');
  const [selectedHealth, setSelectedHealth] = useState<string>('ALL');
  const [selectedPriority, setSelectedPriority] = useState<string>('ALL');
  const [selectedStatus, setSelectedStatus] = useState<string>('ALL');
  const [recurringOnly, setRecurringOnly] = useState<boolean>(false);
  const [overdueOnly, setOverdueOnly] = useState<boolean>(false);

  // Selected Case for Detail Drawer
  const [selectedCaseId, setSelectedCaseId] = useState<string | null>(null);
  const [caseDetail, setCaseDetail] = useState<AcademicCaseDetail | null>(null);
  const [loadingDetail, setLoadingDetail] = useState<boolean>(false);

  // Faculty Workloads Tab
  const [workloads, setWorkloads] = useState<FacultyWorkload[]>([]);
  const [loadingWorkloads, setLoadingWorkloads] = useState<boolean>(false);

  // Smart Faculty Assignment State
  const [candidates, setCandidates] = useState<FacultyCandidate[]>([]);
  const [aiRecommendation, setAiRecommendation] = useState<AiAssignmentRecommendation | null>(null);
  const [loadingCandidates, setLoadingCandidates] = useState<boolean>(false);

  // Note Submission State
  const [newNote, setNewNote] = useState<string>('');
  const [noteVisibility, setNoteVisibility] = useState<NoteVisibility>('STUDENT_VISIBLE');
  const [submittingNote, setSubmittingNote] = useState<boolean>(false);

  // Reopen Case Modal State
  const [showReopenModal, setShowReopenModal] = useState<boolean>(false);
  const [reopenReason, setReopenReason] = useState<string>('');
  const [reopenDays, setReopenDays] = useState<number>(14);
  const [submittingReopen, setSubmittingReopen] = useState<boolean>(false);

  // Load Institutional Analytics
  const loadAnalytics = useCallback(async () => {
    try {
      const data = await caseManagementApi.getAnalytics();
      setAnalytics(data);
    } catch (err) {
      console.error('Failed to load case analytics', err);
    }
  }, []);

  // Load Cases List
  const loadCases = useCallback(async () => {
    setLoadingCases(true);
    try {
      const res = await caseManagementApi.getCases({
        search: searchQuery || undefined,
        health: selectedHealth !== 'ALL' ? (selectedHealth as InterventionHealth) : undefined,
        priority: selectedPriority !== 'ALL' ? (selectedPriority as InterventionPriority) : undefined,
        status: selectedStatus !== 'ALL' ? (selectedStatus as InterventionStatus) : undefined,
        recurringOnly: recurringOnly || undefined,
        overdueOnly: overdueOnly || undefined,
        size: 50,
      });
      setCases(res.content || []);
      setTotalCases(res.totalElements || 0);
    } catch (err) {
      console.error('Failed to load cases', err);
    } finally {
      setLoadingCases(false);
    }
  }, [searchQuery, selectedHealth, selectedPriority, selectedStatus, recurringOnly, overdueOnly]);

  // Load Faculty Workloads
  const loadWorkloads = useCallback(async () => {
    setLoadingWorkloads(true);
    try {
      const data = await caseManagementApi.getFacultyWorkloads();
      setWorkloads(data);
    } catch (err) {
      console.error('Failed to load workloads', err);
    } finally {
      setLoadingWorkloads(false);
    }
  }, []);

  // Initial Load
  useEffect(() => {
    loadAnalytics();
    loadCases();
  }, [loadAnalytics, loadCases]);

  useEffect(() => {
    if (viewTab === 'WORKLOAD' && isHodOrAdmin) {
      loadWorkloads();
    }
  }, [viewTab, isHodOrAdmin, loadWorkloads]);

  // Load Case Detail Drawer
  const openCaseDetail = async (caseId: string) => {
    setSelectedCaseId(caseId);
    setLoadingDetail(true);
    setCandidates([]);
    setAiRecommendation(null);
    try {
      const detail = await caseManagementApi.getCaseDetail(caseId);
      setCaseDetail(detail);
    } catch (err) {
      console.error('Failed to load case detail', err);
    } finally {
      setLoadingDetail(false);
    }
  };

  // Load Smart Faculty Recommendations
  const loadSmartRecommendations = async () => {
    if (!selectedCaseId) return;
    setLoadingCandidates(true);
    try {
      const [candList, aiRec] = await Promise.all([
        caseManagementApi.getCandidates(selectedCaseId),
        caseManagementApi.recommendAssignment(selectedCaseId),
      ]);
      setCandidates(candList);
      setAiRecommendation(aiRec);
    } catch (err) {
      console.error('Failed to load smart recommendations', err);
    } finally {
      setLoadingCandidates(false);
    }
  };

  // Submit Case Note
  const handleAddNote = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedCaseId || !newNote.trim()) return;
    setSubmittingNote(true);
    try {
      await caseManagementApi.addNote(selectedCaseId, {
        note: newNote.trim(),
        visibility: isStudent ? 'STUDENT_VISIBLE' : noteVisibility,
      });
      setNewNote('');
      // Reload detail
      const updated = await caseManagementApi.getCaseDetail(selectedCaseId);
      setCaseDetail(updated);
    } catch (err) {
      console.error('Failed to add case note', err);
    } finally {
      setSubmittingNote(false);
    }
  };

  // Reopen Case (Recurring Risk Detection)
  const handleReopenCase = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedCaseId || !reopenReason.trim()) return;
    setSubmittingReopen(true);
    try {
      const newDue = new Date(Date.now() + reopenDays * 24 * 60 * 60 * 1000).toISOString();
      await caseManagementApi.reopenCase(selectedCaseId, {
        reason: reopenReason.trim(),
        newDueDate: newDue,
        newTitle: `Follow-up: ${caseDetail?.intervention.title || 'Recovery'}`,
      });
      setShowReopenModal(false);
      setReopenReason('');
      // Refresh cases list & close drawer
      setSelectedCaseId(null);
      setCaseDetail(null);
      loadCases();
      loadAnalytics();
    } catch (err) {
      console.error('Failed to reopen case', err);
    } finally {
      setSubmittingReopen(false);
    }
  };

  return (
    <div className="space-y-6">
      {/* 1. TOP INSTITUTIONAL METRICS / KPI STRIP */}
      {analytics && (
        <div className="grid grid-cols-2 sm:grid-cols-4 lg:grid-cols-7 gap-3">
          <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3.5">
            <div className="text-[11px] font-medium text-slate-400">Total Cases</div>
            <div className="text-xl font-bold font-mono text-white mt-1">{analytics.totalCases}</div>
          </div>
          <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3.5">
            <div className="text-[11px] font-medium text-slate-400">Active Cases</div>
            <div className="text-xl font-bold font-mono text-blue-400 mt-1">{analytics.activeCases}</div>
          </div>
          <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3.5">
            <div className="text-[11px] font-medium text-slate-400">On Track</div>
            <div className="text-xl font-bold font-mono text-emerald-400 mt-1">{analytics.byHealth?.ON_TRACK || 0}</div>
          </div>
          <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3.5">
            <div className="text-[11px] font-medium text-slate-400">At Risk</div>
            <div className="text-xl font-bold font-mono text-amber-400 mt-1">{analytics.byHealth?.AT_RISK || 0}</div>
          </div>
          <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3.5">
            <div className="text-[11px] font-medium text-slate-400">Overdue SLA</div>
            <div className="text-xl font-bold font-mono text-rose-400 mt-1">{analytics.overdueCases}</div>
          </div>
          <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3.5">
            <div className="text-[11px] font-medium text-slate-400">Recurring Cases</div>
            <div className="text-xl font-bold font-mono text-purple-400 mt-1">{analytics.recurringCases}</div>
          </div>
          <div className="bg-slate-900/80 border border-slate-800 rounded-xl p-3.5">
            <div className="text-[11px] font-medium text-slate-400">Resolved</div>
            <div className="text-xl font-bold font-mono text-teal-400 mt-1">{analytics.resolvedCases}</div>
          </div>
        </div>
      )}

      {/* 2. TAB CONTROLS & WORKLOAD TOGGLE */}
      <div className="flex flex-wrap items-center justify-between gap-3 border-b border-slate-800 pb-3">
        <div className="flex items-center gap-2">
          <button
            onClick={() => setViewTab('CASES')}
            className={`px-4 py-2 text-xs font-bold rounded-lg transition-colors flex items-center gap-2 ${
              viewTab === 'CASES' ? 'bg-blue-600 text-white' : 'bg-slate-900/80 text-slate-400 hover:text-white'
            }`}
          >
            <LifeBuoy className="w-3.5 h-3.5" />
            Closed-Loop Cases {totalCases > 0 ? `(${totalCases})` : ''}
          </button>
          {isHodOrAdmin && (
            <button
              onClick={() => setViewTab('WORKLOAD')}
              className={`px-4 py-2 text-xs font-bold rounded-lg transition-colors flex items-center gap-2 ${
                viewTab === 'WORKLOAD' ? 'bg-blue-600 text-white' : 'bg-slate-900/80 text-slate-400 hover:text-white'
              }`}
            >
              <BarChart3 className="w-3.5 h-3.5" />
              Faculty Workload Balancing
            </button>
          )}
        </div>

        <button
          onClick={() => {
            loadCases();
            loadAnalytics();
            if (viewTab === 'WORKLOAD') loadWorkloads();
          }}
          className="px-3 py-1.5 text-xs font-medium text-slate-300 hover:text-white bg-slate-900 border border-slate-800 rounded-lg flex items-center gap-1.5 transition-colors"
        >
          <RefreshCw className={`w-3.5 h-3.5 ${loadingCases || loadingWorkloads ? 'animate-spin' : ''}`} />
          Refresh
        </button>
      </div>

      {/* 3. CASES VIEW */}
      {viewTab === 'CASES' && (
        <div className="space-y-4">
          {/* Search & Filter Bar */}
          <div className="bg-slate-900/70 border border-slate-800 rounded-xl p-3 flex flex-wrap items-center gap-3">
            <div className="relative flex-1 min-w-[200px]">
              <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Search student, enrollment no, or case title..."
                className="w-full pl-9 pr-3 py-1.5 text-xs bg-slate-950 border border-slate-800 rounded-lg text-white placeholder-slate-500 focus:outline-none focus:border-blue-500"
              />
            </div>

            {/* Health Filter */}
            <select
              value={selectedHealth}
              onChange={(e) => setSelectedHealth(e.target.value)}
              className="px-3 py-1.5 text-xs bg-slate-950 border border-slate-800 rounded-lg text-slate-300 focus:outline-none focus:border-blue-500"
            >
              <option value="ALL">All Health States</option>
              <option value="ON_TRACK">On Track</option>
              <option value="AT_RISK">At Risk</option>
              <option value="OVERDUE">Overdue</option>
              <option value="STALLED">Stalled</option>
              <option value="ESCALATED">Escalated</option>
              <option value="COMPLETED">Completed</option>
              <option value="RESOLVED">Resolved</option>
            </select>

            {/* Priority Filter */}
            <select
              value={selectedPriority}
              onChange={(e) => setSelectedPriority(e.target.value)}
              className="px-3 py-1.5 text-xs bg-slate-950 border border-slate-800 rounded-lg text-slate-300 focus:outline-none focus:border-blue-500"
            >
              <option value="ALL">All Priorities</option>
              <option value="CRITICAL">Critical</option>
              <option value="HIGH">High</option>
              <option value="MEDIUM">Medium</option>
              <option value="LOW">Low</option>
            </select>

            {/* Status Filter */}
            <select
              value={selectedStatus}
              onChange={(e) => setSelectedStatus(e.target.value)}
              className="px-3 py-1.5 text-xs bg-slate-950 border border-slate-800 rounded-lg text-slate-300 focus:outline-none focus:border-blue-500"
            >
              <option value="ALL">All Statuses</option>
              <option value="ASSIGNED">Assigned</option>
              <option value="ACKNOWLEDGED">Acknowledged</option>
              <option value="IN_PROGRESS">In Progress</option>
              <option value="COMPLETED">Completed</option>
              <option value="RESOLVED">Resolved</option>
              <option value="CANCELLED">Cancelled</option>
            </select>

            {/* Recurring Toggle */}
            <button
              onClick={() => setRecurringOnly(!recurringOnly)}
              className={`px-3 py-1.5 text-xs font-semibold rounded-lg border transition-colors flex items-center gap-1.5 ${
                recurringOnly
                  ? 'bg-purple-500/20 text-purple-400 border-purple-500/40'
                  : 'bg-slate-950 text-slate-400 border-slate-800 hover:text-slate-300'
              }`}
            >
              <Repeat className="w-3.5 h-3.5" />
              Recurring Only
            </button>

            {/* Overdue Toggle */}
            <button
              onClick={() => setOverdueOnly(!overdueOnly)}
              className={`px-3 py-1.5 text-xs font-semibold rounded-lg border transition-colors flex items-center gap-1.5 ${
                overdueOnly
                  ? 'bg-rose-500/20 text-rose-400 border-rose-500/40'
                  : 'bg-slate-950 text-slate-400 border-slate-800 hover:text-slate-300'
              }`}
            >
              <Clock className="w-3.5 h-3.5" />
              Overdue Only
            </button>
          </div>

          {/* Cases Table */}
          <div className="bg-slate-900/60 border border-slate-800 rounded-xl overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-left text-xs text-slate-300">
                <thead className="bg-slate-950 text-[11px] font-semibold text-slate-400 border-b border-slate-800">
                  <tr>
                    <th className="py-3 px-4">Student & Case</th>
                    <th className="py-3 px-3">Type</th>
                    <th className="py-3 px-3">Priority</th>
                    <th className="py-3 px-3">Health Status</th>
                    <th className="py-3 px-3">Assigned Owner</th>
                    <th className="py-3 px-3">Outcome / Risk Delta</th>
                    <th className="py-3 px-4 text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800/60">
                  {loadingCases ? (
                    <tr>
                      <td colSpan={7} className="py-12 text-center text-slate-400">
                        <RefreshCw className="w-5 h-5 animate-spin mx-auto mb-2 text-blue-400" />
                        Loading academic cases...
                      </td>
                    </tr>
                  ) : cases.length === 0 ? (
                    <tr>
                      <td colSpan={7} className="py-12 text-center text-slate-400">
                        <CheckCircle2 className="w-6 h-6 text-emerald-400 mx-auto mb-2" />
                        No academic intervention cases found matching the criteria.
                      </td>
                    </tr>
                  ) : (
                    cases.map((c) => {
                      const healthBadge = HEALTH_CONFIG[c.health] || HEALTH_CONFIG.ON_TRACK;
                      const priorityBadge = PRIORITY_CONFIG[c.priority] || PRIORITY_CONFIG.MEDIUM;
                      const HealthIcon = healthBadge.icon;

                      return (
                        <tr key={c.id} className="hover:bg-slate-800/40 transition-colors">
                          {/* Student & Case */}
                          <td className="py-3 px-4">
                            <div className="font-semibold text-white flex items-center gap-1.5">
                              {c.studentName || 'Student'}
                              {c.recurring && (
                                <span className="text-[10px] px-1.5 py-0.2 rounded bg-purple-500/20 text-purple-300 border border-purple-500/40 font-mono">
                                  🔁 Recurring
                                </span>
                              )}
                            </div>
                            <div className="text-[11px] text-slate-400">
                              {c.enrollmentNo} • {c.departmentName || 'Dept'}
                            </div>
                            <div className="text-[11px] text-slate-300 mt-0.5 font-medium">{c.title}</div>
                          </td>

                          {/* Intervention Type */}
                          <td className="py-3 px-3">
                            <span className="font-mono text-[11px] text-slate-300">
                              {c.interventionType.replace(/_/g, ' ')}
                            </span>
                          </td>

                          {/* Priority */}
                          <td className="py-3 px-3">
                            <span
                              className={`text-[10px] font-bold px-2 py-0.5 rounded border ${priorityBadge.bg} ${priorityBadge.text} ${priorityBadge.border}`}
                            >
                              {c.priority}
                            </span>
                          </td>

                          {/* Health */}
                          <td className="py-3 px-3">
                            <span
                              className={`inline-flex items-center gap-1 text-[10px] font-bold px-2 py-0.5 rounded border ${healthBadge.bg} ${healthBadge.text} ${healthBadge.border}`}
                            >
                              <HealthIcon className="w-3 h-3" />
                              {healthBadge.label}
                            </span>
                            {c.dueDate && (
                              <div className="text-[10px] text-slate-400 mt-0.5">
                                Due: {new Date(c.dueDate).toLocaleDateString()}
                              </div>
                            )}
                          </td>

                          {/* Owner */}
                          <td className="py-3 px-3">
                            <div className="text-slate-200">{c.assignedFacultyName || 'Unassigned'}</div>
                            <div className="text-[10px] text-slate-500">Status: {c.status}</div>
                          </td>

                          {/* Outcome / Delta */}
                          <td className="py-3 px-3">
                            {c.outcome ? (
                              <div>
                                <span
                                  className={`text-[10px] font-bold px-1.5 py-0.5 rounded ${
                                    c.outcome === 'IMPROVED'
                                      ? 'bg-emerald-500/20 text-emerald-400'
                                      : c.outcome === 'DETERIORATED' || c.outcome === 'FAILED'
                                      ? 'bg-rose-500/20 text-rose-400'
                                      : 'bg-amber-500/20 text-amber-400'
                                  }`}
                                >
                                  {c.outcome}
                                </span>
                                {c.scoreDelta !== undefined && c.scoreDelta !== null && (
                                  <div className="text-[10px] text-slate-400 mt-0.5">
                                    Delta: {c.scoreDelta > 0 ? `+${c.scoreDelta}` : c.scoreDelta} pts
                                  </div>
                                )}
                              </div>
                            ) : (
                              <span className="text-slate-500 text-[11px]">— In Progress —</span>
                            )}
                          </td>

                          {/* Actions */}
                          <td className="py-3 px-4 text-right">
                            <button
                              onClick={() => openCaseDetail(c.id)}
                              className="px-2.5 py-1 text-xs font-semibold rounded-lg bg-blue-600 hover:bg-blue-500 text-white transition-colors"
                            >
                              Manage Case
                            </button>
                          </td>
                        </tr>
                      );
                    })
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}

      {/* 4. FACULTY WORKLOAD BALANCING VIEW */}
      {viewTab === 'WORKLOAD' && (
        <div className="space-y-4">
          <div className="bg-slate-900/70 border border-slate-800 rounded-xl p-4">
            <h3 className="text-sm font-bold text-white flex items-center gap-2 mb-1">
              <BarChart3 className="w-4 h-4 text-blue-400" />
              Faculty Academic Intervention Capacity & Workload
            </h3>
            <p className="text-xs text-slate-400">
              Departmental distribution of active, overdue, and resolved intervention assignments to prevent faculty overload and ensure timely SLA fulfillment.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {loadingWorkloads ? (
              <div className="col-span-full py-12 text-center text-slate-400">
                <RefreshCw className="w-5 h-5 animate-spin mx-auto mb-2 text-blue-400" />
                Calculating faculty workload metrics...
              </div>
            ) : workloads.length === 0 ? (
              <div className="col-span-full py-12 text-center text-slate-400">
                No faculty workload records available.
              </div>
            ) : (
              workloads.map((fw) => (
                <div key={fw.facultyId} className="bg-slate-900/80 border border-slate-800 rounded-xl p-4 space-y-3">
                  <div className="flex items-start justify-between">
                    <div>
                      <div className="font-bold text-white text-sm">{fw.facultyName}</div>
                      <div className="text-xs text-slate-400">{fw.departmentName}</div>
                    </div>
                    <span className="text-[10px] font-bold px-2 py-0.5 rounded bg-blue-500/20 text-blue-300 border border-blue-500/40">
                      Cap: {fw.currentCapacity}
                    </span>
                  </div>

                  <div className="grid grid-cols-3 gap-2 pt-2 border-t border-slate-800/80 text-center">
                    <div className="bg-slate-950/60 rounded-lg p-2">
                      <div className="text-[10px] text-slate-400 font-medium">Active</div>
                      <div className="text-sm font-bold font-mono text-blue-400">{fw.activeCases}</div>
                    </div>
                    <div className="bg-slate-950/60 rounded-lg p-2">
                      <div className="text-[10px] text-slate-400 font-medium">Overdue</div>
                      <div className="text-sm font-bold font-mono text-rose-400">{fw.overdueCases}</div>
                    </div>
                    <div className="bg-slate-950/60 rounded-lg p-2">
                      <div className="text-[10px] text-slate-400 font-medium">Resolved</div>
                      <div className="text-sm font-bold font-mono text-teal-400">{fw.resolvedCases}</div>
                    </div>
                  </div>

                  <div className="text-[11px] text-slate-400 flex items-center justify-between pt-1">
                    <span>Avg Resolution Time:</span>
                    <span className="font-mono text-slate-200">
                      {fw.averageResolutionDays ? `${fw.averageResolutionDays} days` : 'N/A'}
                    </span>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      )}

      {/* 5. CASE DETAIL DRAWER / MODAL */}
      {selectedCaseId && (
        <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-sm flex justify-end">
          <div className="w-full max-w-3xl bg-slate-950 border-l border-slate-800 h-full overflow-y-auto p-6 space-y-6 shadow-2xl">
            {/* Header */}
            <div className="flex items-start justify-between border-b border-slate-800 pb-4">
              <div>
                <div className="flex items-center gap-2">
                  <span className="text-xs font-mono px-2 py-0.5 rounded bg-blue-500/20 text-blue-300 border border-blue-500/40">
                    Case #{caseDetail?.intervention.id.substring(0, 8)}
                  </span>
                  {caseDetail?.intervention.recurring && (
                    <span className="text-xs font-mono px-2 py-0.5 rounded bg-purple-500/20 text-purple-300 border border-purple-500/40 flex items-center gap-1">
                      <Repeat className="w-3 h-3" /> Recurring Follow-Up
                    </span>
                  )}
                </div>
                <h2 className="text-lg font-bold text-white mt-1">{caseDetail?.intervention.title}</h2>
                <p className="text-xs text-slate-400">
                  Student: <strong className="text-slate-200">{caseDetail?.intervention.studentName}</strong> ({caseDetail?.intervention.enrollmentNo})
                </p>
              </div>

              <button
                onClick={() => {
                  setSelectedCaseId(null);
                  setCaseDetail(null);
                }}
                className="p-1.5 rounded-lg bg-slate-900 text-slate-400 hover:text-white border border-slate-800"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            {loadingDetail ? (
              <div className="py-24 text-center text-slate-400">
                <RefreshCw className="w-6 h-6 animate-spin mx-auto mb-2 text-blue-400" />
                Loading case intelligence...
              </div>
            ) : caseDetail ? (
              <>
                {/* Closed-Loop Visual Stepper Flow */}
                <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-4 space-y-3">
                  <div className="text-xs font-bold text-slate-300 flex items-center gap-1.5">
                    <LifeBuoy className="w-4 h-4 text-blue-400" />
                    Closed-Loop Intervention Lifecycle
                  </div>
                  <div className="grid grid-cols-7 gap-1 text-center text-[10px]">
                    {[
                      { step: '1', title: 'Risk Detected', done: true },
                      { step: '2', title: 'Plan Recom.', done: true },
                      { step: '3', title: 'Owner Assigned', done: !!caseDetail.intervention.assignedFacultyId },
                      { step: '4', title: 'In Progress', done: ['IN_PROGRESS', 'COMPLETED', 'REASSESSED', 'RESOLVED'].includes(caseDetail.intervention.status) },
                      { step: '5', title: 'Completed', done: ['COMPLETED', 'REASSESSED', 'RESOLVED'].includes(caseDetail.intervention.status) },
                      { step: '6', title: 'Reassessed', done: ['REASSESSED', 'RESOLVED'].includes(caseDetail.intervention.status) },
                      { step: '7', title: 'Outcome', done: caseDetail.intervention.status === 'RESOLVED' },
                    ].map((st, i) => (
                      <div key={i} className="flex flex-col items-center">
                        <div
                          className={`w-6 h-6 rounded-full flex items-center justify-center font-bold mb-1 border ${
                            st.done
                              ? 'bg-blue-600 text-white border-blue-500'
                              : 'bg-slate-900 text-slate-500 border-slate-800'
                          }`}
                        >
                          {st.done ? <CheckCircle2 className="w-3.5 h-3.5" /> : st.step}
                        </div>
                        <span className={`leading-tight ${st.done ? 'text-slate-300' : 'text-slate-500'}`}>
                          {st.title}
                        </span>
                      </div>
                    ))}
                  </div>
                </div>

                {/* Health & Status Strip */}
                <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
                  <div className="bg-slate-900/70 border border-slate-800 rounded-lg p-3">
                    <div className="text-[10px] text-slate-400">Current Health</div>
                    <div className="text-xs font-bold text-emerald-400 mt-1 flex items-center gap-1">
                      {caseDetail.intervention.health}
                    </div>
                  </div>
                  <div className="bg-slate-900/70 border border-slate-800 rounded-lg p-3">
                    <div className="text-[10px] text-slate-400">Initial Risk</div>
                    <div className="text-xs font-bold text-rose-400 mt-1">
                      {caseDetail.intervention.initialRiskScore.toFixed(1)} ({caseDetail.intervention.initialRiskLevel})
                    </div>
                  </div>
                  <div className="bg-slate-900/70 border border-slate-800 rounded-lg p-3">
                    <div className="text-[10px] text-slate-400">Reassessment Risk</div>
                    <div className="text-xs font-bold text-teal-400 mt-1">
                      {caseDetail.intervention.reassessmentRiskScore !== undefined && caseDetail.intervention.reassessmentRiskScore !== null
                        ? `${caseDetail.intervention.reassessmentRiskScore.toFixed(1)} (${caseDetail.intervention.reassessmentRiskLevel})`
                        : 'Pending'}
                    </div>
                  </div>
                  <div className="bg-slate-900/70 border border-slate-800 rounded-lg p-3">
                    <div className="text-[10px] text-slate-400">Outcome</div>
                    <div className="text-xs font-bold text-blue-400 mt-1">
                      {caseDetail.intervention.outcome || 'IN_PROGRESS'}
                    </div>
                  </div>
                </div>

                {/* Grounded AI Summary Section */}
                {caseDetail.aiSummary && (
                  <div className="bg-slate-900/80 border border-blue-500/20 rounded-xl p-4 space-y-2">
                    <div className="flex items-center justify-between">
                      <span className="text-xs font-bold text-white flex items-center gap-1.5">
                        <Sparkles className="w-3.5 h-3.5 text-blue-400" />
                        AI Case Grounded Synthesis
                      </span>
                      <span className="text-[10px] text-slate-400 font-mono">
                        Model: {caseDetail.aiSummary.model}
                      </span>
                    </div>
                    <p className="text-xs text-slate-300 leading-relaxed bg-slate-950/60 p-3 rounded-lg border border-slate-800">
                      {caseDetail.aiSummary.summary}
                    </p>
                    {caseDetail.aiSummary.actionRecommendations?.length > 0 && (
                      <div className="space-y-1 pt-1">
                        <div className="text-[11px] font-semibold text-slate-400">Suggested Steps:</div>
                        <ul className="text-xs text-slate-300 list-disc list-inside space-y-0.5">
                          {caseDetail.aiSummary.actionRecommendations.map((act, idx) => (
                            <li key={idx}>{act}</li>
                          ))}
                        </ul>
                      </div>
                    )}
                    <div className="text-[10px] text-slate-500 italic pt-1 border-t border-slate-800/60">
                      {caseDetail.aiSummary.advisoryDisclaimer}
                    </div>
                  </div>
                )}

                {/* 6-Factor Before & After Effectiveness Breakdown */}
                {caseDetail.factorEffectiveness?.length > 0 && (
                  <div className="space-y-3">
                    <div className="flex items-center justify-between">
                      <h4 className="text-xs font-bold text-white flex items-center gap-1.5">
                        <BarChart3 className="w-3.5 h-3.5 text-blue-400" />
                        6-Factor Multi-Dimensional Effectiveness Breakdown
                      </h4>
                      <span className="text-[10px] text-slate-400 font-mono">
                        Change: {caseDetail.intervention.effectivenessPercentageChange !== undefined
                          ? `${caseDetail.intervention.effectivenessPercentageChange > 0 ? '+' : ''}${caseDetail.intervention.effectivenessPercentageChange.toFixed(1)}%`
                          : '—'}
                      </span>
                    </div>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                      {caseDetail.factorEffectiveness.map((factor) => (
                        <div
                          key={factor.factorType}
                          className="bg-slate-900/70 border border-slate-800 rounded-lg p-3 space-y-1.5"
                        >
                          <div className="flex items-center justify-between">
                            <span className="text-xs font-semibold text-white">{factor.factorName}</span>
                            <span
                              className={`text-[10px] font-bold px-1.5 py-0.2 rounded flex items-center gap-0.5 ${
                                factor.improved
                                  ? 'bg-emerald-500/20 text-emerald-400'
                                  : factor.deteriorated
                                  ? 'bg-rose-500/20 text-rose-400'
                                  : 'bg-slate-800 text-slate-400'
                              }`}
                            >
                              {factor.improved ? (
                                <>
                                  <TrendingDown className="w-3 h-3" /> Improved
                                </>
                              ) : factor.deteriorated ? (
                                <>
                                  <TrendingUp className="w-3 h-3" /> Worsened
                                </>
                              ) : (
                                <>
                                  <Minus className="w-3 h-3" /> Stable
                                </>
                              )}
                            </span>
                          </div>
                          <div className="flex items-center justify-between text-[11px] text-slate-400 font-mono">
                            <span>Before: {factor.beforePoints.toFixed(1)} pts ({factor.beforeSeverity})</span>
                            <ChevronRight className="w-3 h-3 text-slate-600" />
                            <span>After: {factor.afterPoints.toFixed(1)} pts ({factor.afterSeverity})</span>
                          </div>
                          <p className="text-[10px] text-slate-400 leading-snug">{factor.summary}</p>
                        </div>
                      ))}
                    </div>
                  </div>
                )}

                {/* Smart Faculty Assignment Section (for Staff) */}
                {isHodOrAdmin && !caseDetail.intervention.assignedFacultyId && (
                  <div className="bg-slate-900/60 border border-slate-800 rounded-xl p-4 space-y-3">
                    <div className="flex items-center justify-between">
                      <span className="text-xs font-bold text-white flex items-center gap-1.5">
                        <UserCheck className="w-3.5 h-3.5 text-blue-400" />
                        Smart Faculty Assignment & AI Advisory
                      </span>
                      <button
                        onClick={loadSmartRecommendations}
                        disabled={loadingCandidates}
                        className="px-2.5 py-1 text-xs font-semibold rounded-lg bg-blue-600 hover:bg-blue-500 text-white flex items-center gap-1"
                      >
                        <Sparkles className="w-3 h-3" />
                        {loadingCandidates ? 'Matching...' : 'Evaluate Best Match'}
                      </button>
                    </div>

                    {aiRecommendation && (
                      <div className="p-3 bg-blue-500/10 border border-blue-500/30 rounded-lg text-xs space-y-1">
                        <div className="font-semibold text-blue-300 flex items-center gap-1">
                          <Sparkles className="w-3 h-3" /> AI Recommended Mentor: {aiRecommendation.selectedFacultyName}
                        </div>
                        <p className="text-slate-300 text-[11px]">{aiRecommendation.reason}</p>
                      </div>
                    )}

                    {candidates.length > 0 && (
                      <div className="space-y-2">
                        <div className="text-[11px] font-semibold text-slate-400">Ranked Faculty Candidates:</div>
                        <div className="space-y-1.5">
                          {candidates.slice(0, 3).map((cand, idx) => (
                            <div
                              key={cand.facultyId}
                              className="p-2.5 rounded-lg bg-slate-950 border border-slate-800 flex items-center justify-between text-xs"
                            >
                              <div>
                                <div className="font-semibold text-white">
                                  #{idx + 1} {cand.facultyName} ({cand.departmentName})
                                </div>
                                <div className="text-[10px] text-slate-400">{cand.assignmentRationale}</div>
                              </div>
                              <span className="text-xs font-mono font-bold text-blue-400">
                                Score: {(cand.compositeScore * 100).toFixed(0)}%
                              </span>
                            </div>
                          ))}
                        </div>
                      </div>
                    )}
                  </div>
                )}

                {/* Reopen Action Button for Terminal/Resolved Cases */}
                {['RESOLVED', 'COMPLETED'].includes(caseDetail.intervention.status) && !isStudent && (
                  <div className="bg-slate-900/40 border border-purple-500/30 rounded-xl p-4 flex items-center justify-between">
                    <div>
                      <div className="text-xs font-bold text-purple-300 flex items-center gap-1">
                        <Repeat className="w-3.5 h-3.5" /> Recurring Academic Risk Detected?
                      </div>
                      <div className="text-[11px] text-slate-400">
                        Preserve terminal immutability and launch a linked follow-up recovery case.
                      </div>
                    </div>
                    <button
                      onClick={() => setShowReopenModal(true)}
                      className="px-3 py-1.5 text-xs font-semibold rounded-lg bg-purple-600 hover:bg-purple-500 text-white transition-colors"
                    >
                      Reopen Linked Case
                    </button>
                  </div>
                )}

                {/* Case Notes & Timeline */}
                <div className="space-y-4 pt-2 border-t border-slate-800">
                  <h4 className="text-xs font-bold text-white flex items-center gap-1.5">
                    <Clock className="w-3.5 h-3.5 text-blue-400" />
                    Case Audit Timeline & Visibility-Scoped Notes
                  </h4>

                  {/* Add Note Form */}
                  <form onSubmit={handleAddNote} className="space-y-2 bg-slate-900/60 p-3.5 rounded-xl border border-slate-800">
                    <textarea
                      value={newNote}
                      onChange={(e) => setNewNote(e.target.value)}
                      placeholder={isStudent ? 'Add student question or feedback...' : 'Add clinical/progress observation note...'}
                      rows={2}
                      className="w-full px-3 py-2 text-xs bg-slate-950 border border-slate-800 rounded-lg text-white placeholder-slate-500 focus:outline-none focus:border-blue-500"
                    />

                    <div className="flex items-center justify-between">
                      {!isStudent ? (
                        <div className="flex items-center gap-2 text-xs">
                          <label className="text-slate-400 text-[11px]">Visibility:</label>
                          <button
                            type="button"
                            onClick={() => setNoteVisibility('STUDENT_VISIBLE')}
                            className={`px-2 py-0.5 text-[10px] font-bold rounded border ${
                              noteVisibility === 'STUDENT_VISIBLE'
                                ? 'bg-blue-500/20 text-blue-300 border-blue-500/40'
                                : 'bg-slate-950 text-slate-400 border-slate-800'
                            }`}
                          >
                            👁️ Student Visible
                          </button>
                          <button
                            type="button"
                            onClick={() => setNoteVisibility('INTERNAL')}
                            className={`px-2 py-0.5 text-[10px] font-bold rounded border ${
                              noteVisibility === 'INTERNAL'
                                ? 'bg-amber-500/20 text-amber-300 border-amber-500/40'
                                : 'bg-slate-950 text-slate-400 border-slate-800'
                            }`}
                          >
                            🔒 Internal Staff Only
                          </button>
                        </div>
                      ) : (
                        <div className="text-[10px] text-slate-500">Visible to assigned mentors & faculty</div>
                      )}

                      <button
                        type="submit"
                        disabled={submittingNote || !newNote.trim()}
                        className="px-3 py-1 text-xs font-semibold rounded-lg bg-blue-600 hover:bg-blue-500 disabled:opacity-50 text-white flex items-center gap-1 transition-colors"
                      >
                        <Send className="w-3 h-3" />
                        {submittingNote ? 'Saving...' : 'Add Note'}
                      </button>
                    </div>
                  </form>

                  {/* Timeline Events Listing */}
                  <div className="space-y-2">
                    {caseDetail.timeline?.map((ev) => (
                      <div
                        key={ev.id}
                        className={`p-3 rounded-lg border text-xs space-y-1 ${
                          ev.visibility === 'INTERNAL'
                            ? 'bg-amber-500/5 border-amber-500/20'
                            : 'bg-slate-900/40 border-slate-800/80'
                        }`}
                      >
                        <div className="flex items-center justify-between text-[10px]">
                          <span className="font-semibold text-slate-300">
                            {ev.actorName || 'SYSTEM'} ({ev.actorRole || 'SYSTEM'}) • {ev.action}
                          </span>
                          <span className="text-slate-500 font-mono">
                            {new Date(ev.createdAt).toLocaleString()}
                          </span>
                        </div>
                        {ev.notes && <p className="text-slate-200 leading-relaxed">{ev.notes}</p>}
                        <div className="flex items-center justify-between pt-1">
                          <span
                            className={`text-[9px] font-bold px-1.5 py-0.2 rounded font-mono ${
                              ev.visibility === 'INTERNAL'
                                ? 'bg-amber-500/20 text-amber-300'
                                : 'bg-blue-500/20 text-blue-300'
                            }`}
                          >
                            {ev.visibility === 'INTERNAL' ? '🔒 Internal Only' : '👁️ Student Visible'}
                          </span>
                          {ev.toStatus && (
                            <span className="text-[9px] text-slate-500">Status: {ev.toStatus}</span>
                          )}
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              </>
            ) : null}
          </div>
        </div>
      )}

      {/* 6. REOPEN CASE MODAL */}
      {showReopenModal && (
        <div className="fixed inset-0 z-50 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4">
          <div className="bg-slate-950 border border-slate-800 rounded-2xl max-w-md w-full p-5 space-y-4 shadow-2xl">
            <div className="flex items-center justify-between border-b border-slate-800 pb-3">
              <div className="font-bold text-white text-sm flex items-center gap-1.5">
                <Repeat className="w-4 h-4 text-purple-400" />
                Reopen Linked Academic Case
              </div>
              <button onClick={() => setShowReopenModal(false)} className="text-slate-400 hover:text-white">
                <X className="w-4 h-4" />
              </button>
            </div>

            <p className="text-xs text-slate-300">
              The original terminal case will remain <strong className="text-emerald-400">100% immutable</strong> for audit certification. A new linked follow-up case will be created.
            </p>

            <form onSubmit={handleReopenCase} className="space-y-3 text-xs">
              <div>
                <label className="text-slate-400 block mb-1">Recurrence Reason / Trigger Evidence *</label>
                <textarea
                  required
                  rows={3}
                  value={reopenReason}
                  onChange={(e) => setReopenReason(e.target.value)}
                  placeholder="e.g. Risk score increased again to 72% after 30 days due to missed quiz..."
                  className="w-full px-3 py-2 bg-slate-900 border border-slate-800 rounded-lg text-white placeholder-slate-500 focus:outline-none focus:border-purple-500"
                />
              </div>

              <div>
                <label className="text-slate-400 block mb-1">New SLA Due Window</label>
                <select
                  value={reopenDays}
                  onChange={(e) => setReopenDays(Number(e.target.value))}
                  className="w-full px-3 py-1.5 bg-slate-900 border border-slate-800 rounded-lg text-white"
                >
                  <option value={7}>7 Days (High Urgency)</option>
                  <option value={14}>14 Days (Standard)</option>
                  <option value={30}>30 Days (Extended)</option>
                </select>
              </div>

              <div className="flex justify-end gap-2 pt-2 border-t border-slate-800">
                <button
                  type="button"
                  onClick={() => setShowReopenModal(false)}
                  className="px-3 py-1.5 rounded-lg bg-slate-900 text-slate-400 hover:text-white"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={submittingReopen || !reopenReason.trim()}
                  className="px-4 py-1.5 rounded-lg bg-purple-600 hover:bg-purple-500 disabled:opacity-50 text-white font-semibold"
                >
                  {submittingReopen ? 'Creating Follow-up...' : 'Launch Linked Case'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
