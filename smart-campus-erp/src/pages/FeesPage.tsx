import { memo, useState, useMemo } from 'react'
import {
  CreditCard,
  Receipt as ReceiptIcon,
  ShieldCheck,
  AlertTriangle,
  CheckCircle2,
  Clock,
  Plus,
  Search,
  Printer,
  TrendingUp,
  Award,
  FileText,
  Sparkles,
  RefreshCw,
  DollarSign,
  Layers,
  X,
  ChevronRight,
  Building,
} from 'lucide-react'
import { useAuth } from '@/context/authContext'
import {
  useFinanceDashboard,
  useMyFinanceSummary,
  useInvoices,
  useOverdueStudents,
  useFeeStructures,
  useFinanceAuditLogs,
  useRecordPayment,
  useCreateFeeStructure,
  useBulkAssignFee,
  useGrantScholarship,
  useApplyWaiver,
} from '@/hooks/useFinance'
import { useDepartments } from '@/hooks/useDepartments'
import type {
  InvoiceDTO,
  ReceiptDTO,
  FeeType,
  PaymentMethod,
  ScholarshipType,
  FeeCategoryBreakdownDTO,
  DepartmentCollectionDTO,
  OverdueStudentDTO,
  FeeStructureDTO,
  FinanceAuditLogDTO,
  ScholarshipDTO,
  FeeWaiverDTO,
  PaymentDTO,
} from '@/types/finance'
import { AreaChart, Area, XAxis, YAxis, Tooltip, ResponsiveContainer } from 'recharts'

export const FeesPage = memo(function FeesPage() {
  const { user } = useAuth()
  const isStudent = user?.role === 'STUDENT'
  const isPrivileged = user?.role === 'ADMIN' || user?.role === 'PRINCIPAL' || user?.role === 'HOD'

  // Tab State
  const [activeTab, setActiveTab] = useState<string>(isStudent ? 'my-dues' : 'analytics')

  // Modals & Drawers State
  const [selectedInvoice, setSelectedInvoice] = useState<InvoiceDTO | null>(null)
  const [paymentModalOpen, setPaymentModalOpen] = useState(false)
  const [receiptModalOpen, setReceiptModalOpen] = useState(false)
  const [viewingReceipt, setViewingReceipt] = useState<ReceiptDTO | null>(null)
  const [createStructureOpen, setCreateStructureOpen] = useState(false)
  const [bulkAssignOpen, setBulkAssignOpen] = useState(false)
  const [grantScholarshipOpen, setGrantScholarshipOpen] = useState(false)
  const [applyWaiverOpen, setApplyWaiverOpen] = useState(false)

  // Payment Form State
  const [payAmount, setPayAmount] = useState<string>('')
  const [payMethod, setPayMethod] = useState<PaymentMethod>('UPI')
  const [txnRef, setTxnRef] = useState<string>('')
  const [payRemarks, setPayRemarks] = useState<string>('')

  // Filter States
  const [searchQuery, setSearchQuery] = useState('')
  const [invoiceStatusFilter, setInvoiceStatusFilter] = useState<string>('')
  const [deptFilter] = useState<string>('')

  // Queries
  const { data: dashboard, refetch: refetchDash } = useFinanceDashboard(deptFilter || undefined)
  const { data: mySummary, refetch: refetchMy } = useMyFinanceSummary()
  const { data: overdueList } = useOverdueStudents(deptFilter || undefined)
  const { data: feeStructures, refetch: refetchStructures } = useFeeStructures({ deptId: deptFilter || undefined })
  const { data: allInvoices, refetch: refetchInvoices } = useInvoices({ status: invoiceStatusFilter || undefined, deptId: deptFilter || undefined })
  const { data: auditLogs } = useFinanceAuditLogs(0, 20)
  const { data: departments } = useDepartments()

  // Mutations
  const recordPaymentMutation = useRecordPayment()
  const createStructureMutation = useCreateFeeStructure()
  const bulkAssignMutation = useBulkAssignFee()
  const grantScholarshipMutation = useGrantScholarship()
  const applyWaiverMutation = useApplyWaiver()

  // Structure Form
  const [structName, setStructName] = useState('')
  const [structDeptId, setStructDeptId] = useState('')
  const [structType, setStructType] = useState<FeeType>('TUITION')
  const [structAmount, setStructAmount] = useState('')
  const [structDueDate, setStructDueDate] = useState('')
  const [structDesc, setStructDesc] = useState('')

  // Bulk Assign Form
  const [bulkStructId, setBulkStructId] = useState('')
  const [bulkDeptId, setBulkDeptId] = useState('')
  const [bulkSemester, setBulkSemester] = useState('')

  // Scholarship Form
  const [schStudentId, setSchStudentId] = useState('')
  const [schName, setSchName] = useState('')
  const [schType, setSchType] = useState<ScholarshipType>('MERIT')
  const [schAmount, setSchAmount] = useState('')
  const [schPercentage, setSchPercentage] = useState('')

  // Waiver Form
  const [waiverAsgId, setWaiverAsgId] = useState('')
  const [waiverAmount, setWaiverAmount] = useState('')
  const [waiverReason, setWaiverReason] = useState('')

  // Handle Pay Click
  const handleOpenPayment = (inv: InvoiceDTO) => {
    setSelectedInvoice(inv)
    setPayAmount(inv.outstandingBalance.toString())
    setTxnRef(`TXN-${Math.random().toString(36).substring(2, 9).toUpperCase()}`)
    setPaymentModalOpen(true)
  }

  const handleSubmitPayment = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!selectedInvoice) return
    const amt = parseFloat(payAmount)
    if (isNaN(amt) || amt <= 0) {
      alert('Please enter a valid amount')
      return
    }

    try {
      const res = await recordPaymentMutation.mutateAsync({
        invoiceId: selectedInvoice.id,
        amount: amt,
        paymentMethod: payMethod,
        transactionReference: txnRef,
        remarks: payRemarks || 'Online Portal Settlement',
      })

      setPaymentModalOpen(false)
      if (res.receiptNumber) {
        setViewingReceipt({
          id: res.id,
          receiptNumber: res.receiptNumber,
          paymentId: res.id,
          invoiceNumber: res.invoiceNumber,
          enrollmentNo: res.enrollmentNo,
          studentName: res.studentName,
          amountPaid: res.amount,
          paymentMethod: res.paymentMethod,
          transactionReference: res.transactionReference,
          remainingBalance: Math.max(0, selectedInvoice.outstandingBalance - amt),
          generatedAt: new Date().toISOString(),
          notes: 'Official University Fee Receipt',
        })
        setReceiptModalOpen(true)
      }
      refetchMy()
      refetchDash()
      refetchInvoices()
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Payment failed'
      alert(`Payment recording failed: ${msg}`)
    }
  }

  const handleCreateStructure = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      await createStructureMutation.mutateAsync({
        name: structName,
        academicTermId: '423d4ddd-93cd-4fe2-b8f9-92674ce019bb',
        departmentId: structDeptId || undefined,
        feeType: structType,
        amount: parseFloat(structAmount),
        dueDate: structDueDate || new Date(Date.now() + 30 * 86400000).toISOString().split('T')[0],
        description: structDesc,
      })
      setCreateStructureOpen(false)
      setStructName('')
      setStructAmount('')
      refetchStructures()
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Creation failed'
      alert(`Failed to create fee structure: ${msg}`)
    }
  }

  const handleBulkAssign = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      await bulkAssignMutation.mutateAsync({
        feeStructureId: bulkStructId,
        departmentId: bulkDeptId || undefined,
        semester: bulkSemester ? parseInt(bulkSemester) : undefined,
      })
      setBulkAssignOpen(false)
      alert('Bulk fee assignment executed successfully!')
      refetchDash()
      refetchInvoices()
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Bulk assign failed'
      alert(`Bulk assignment failed: ${msg}`)
    }
  }

  const handleGrantScholarship = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      await grantScholarshipMutation.mutateAsync({
        studentId: schStudentId,
        name: schName,
        type: schType,
        amount: schAmount ? parseFloat(schAmount) : undefined,
        percentage: schPercentage ? parseFloat(schPercentage) : undefined,
        validFrom: new Date().toISOString().split('T')[0],
      })
      setGrantScholarshipOpen(false)
      alert('Scholarship successfully granted and invoices updated!')
      refetchDash()
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Failed to grant scholarship'
      alert(`Scholarship grant failed: ${msg}`)
    }
  }

  const handleApplyWaiver = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      await applyWaiverMutation.mutateAsync({
        assignmentId: waiverAsgId,
        amount: parseFloat(waiverAmount),
        reason: waiverReason,
      })
      setApplyWaiverOpen(false)
      alert('Fee waiver applied and audit logged!')
      refetchDash()
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Failed to apply waiver'
      alert(`Waiver application failed: ${msg}`)
    }
  }

  // Filtered Lists
  const studentInvoices = useMemo(() => {
    if (!mySummary?.activeInvoices) return []
    return mySummary.activeInvoices.filter((i: InvoiceDTO) =>
      !searchQuery ||
      i.invoiceNumber.toLowerCase().includes(searchQuery.toLowerCase()) ||
      (i.feeStructureName && i.feeStructureName.toLowerCase().includes(searchQuery.toLowerCase()))
    )
  }, [mySummary, searchQuery])

  const adminInvoices = useMemo(() => {
    if (!allInvoices?.content) return []
    return allInvoices.content.filter((i: InvoiceDTO) =>
      !searchQuery ||
      i.invoiceNumber.toLowerCase().includes(searchQuery.toLowerCase()) ||
      i.studentName.toLowerCase().includes(searchQuery.toLowerCase()) ||
      i.enrollmentNo.toLowerCase().includes(searchQuery.toLowerCase())
    )
  }, [allInvoices, searchQuery])

  const formatINR = (val?: number) => {
    if (val === undefined || val === null) return '₹0.00'
    return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(val)
  }

  return (
    <div className="animate-fade-in space-y-6 pb-12">
      {/* Page Header */}
      <div className="page-hero flex flex-col md:flex-row md:items-center md:justify-between gap-4">
        <div>
          <div className="eyebrow flex items-center gap-1.5 text-[var(--color-accent)] font-semibold tracking-wider">
            <DollarSign size={14} /> FINANCIAL INTELLIGENCE & REVENUE OPERATIONS
          </div>
          <h1 className="text-2xl md:text-3xl font-bold tracking-tight mt-1">
            {isStudent ? 'Student Finance Portal' : 'Smart Fees & Revenue Management'}
          </h1>
          <p className="text-sm text-[var(--color-muted)] mt-1">
            {isStudent
              ? 'View billed tuition, settle outstanding dues, verify scholarships, and download official receipts.'
              : 'Institutional fee structures, automated invoicing, real-time collection telemetry, and AI financial risk radar.'}
          </p>
        </div>

        {/* Global Action Bar */}
        <div className="flex items-center gap-2 flex-wrap">
          {isPrivileged && (
            <>
              <button
                onClick={() => setCreateStructureOpen(true)}
                className="btn btn-secondary text-xs flex items-center gap-1.5 px-3 py-2 border rounded-lg hover:bg-neutral-800 transition"
              >
                <Plus size={14} /> Create Fee Structure
              </button>
              <button
                onClick={() => setBulkAssignOpen(true)}
                className="btn btn-secondary text-xs flex items-center gap-1.5 px-3 py-2 border rounded-lg hover:bg-neutral-800 transition"
              >
                <Layers size={14} /> Bulk Assign Fees
              </button>
              <button
                onClick={() => setGrantScholarshipOpen(true)}
                className="btn btn-primary text-xs flex items-center gap-1.5 px-3 py-2 rounded-lg bg-[var(--color-accent)] text-black font-semibold hover:opacity-90 transition"
              >
                <Award size={14} /> Grant Scholarship
              </button>
            </>
          )}
          <button
            onClick={() => {
              if (isStudent) refetchMy()
              else refetchDash()
            }}
            className="p-2 border rounded-lg hover:bg-neutral-800 text-[var(--color-muted)] hover:text-white transition"
            title="Refresh Financial Telemetry"
          >
            <RefreshCw size={15} />
          </button>
        </div>
      </div>

      {/* ======================= STUDENT VIEW ======================= */}
      {isStudent && (
        <div className="space-y-6">
          {/* Student KPI Stats */}
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            <div className="stat-card p-4 rounded-xl border bg-neutral-900/50 flex flex-col justify-between">
              <div>
                <div className="text-xs uppercase font-semibold text-[var(--color-muted)]">Total Billed</div>
                <div className="text-2xl font-bold mt-1">{formatINR(mySummary?.totalBilled)}</div>
              </div>
              <div className="text-xs text-[var(--color-muted)] mt-2 flex items-center gap-1">
                <FileText size={12} /> {mySummary?.activeInvoices.length || 0} Invoices Generated
              </div>
            </div>

            <div className="stat-card p-4 rounded-xl border bg-neutral-900/50 flex flex-col justify-between">
              <div>
                <div className="text-xs uppercase font-semibold text-[var(--color-muted)]">Total Paid</div>
                <div className="text-2xl font-bold text-emerald-400 mt-1">{formatINR(mySummary?.totalPaid)}</div>
              </div>
              <div className="text-xs text-emerald-400 mt-2 flex items-center gap-1">
                <CheckCircle2 size={12} /> {mySummary?.recentPayments.length || 0} Successful Transactions
              </div>
            </div>

            <div className="stat-card p-4 rounded-xl border bg-neutral-900/50 flex flex-col justify-between">
              <div>
                <div className="text-xs uppercase font-semibold text-[var(--color-muted)]">Outstanding Balance</div>
                <div className={`text-2xl font-bold mt-1 ${mySummary?.outstandingBalance ? 'text-amber-400' : 'text-emerald-400'}`}>
                  {formatINR(mySummary?.outstandingBalance)}
                </div>
              </div>
              <div className="text-xs text-[var(--color-muted)] mt-2 flex items-center gap-1">
                <Clock size={12} /> Next Due:{' '}
                {mySummary?.nextDueDate ? new Date(mySummary.nextDueDate).toLocaleDateString() : 'No Pending Dues'}
              </div>
            </div>

            <div className="stat-card p-4 rounded-xl border bg-neutral-900/50 flex flex-col justify-between">
              <div>
                <div className="text-xs uppercase font-semibold text-[var(--color-muted)]">Standing & Risk Level</div>
                <div className="mt-1 flex items-center gap-2">
                  <span
                    className={`px-2.5 py-0.5 rounded-full text-xs font-bold uppercase tracking-wider ${
                      mySummary?.riskLevel === 'HIGH'
                        ? 'bg-rose-500/20 text-rose-400 border border-rose-500/30'
                        : mySummary?.riskLevel === 'MEDIUM'
                        ? 'bg-amber-500/20 text-amber-400 border border-amber-500/30'
                        : 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30'
                    }`}
                  >
                    {mySummary?.riskLevel || 'LOW'} RISK
                  </span>
                </div>
              </div>
              <div className="text-xs text-[var(--color-muted)] mt-2">
                {mySummary?.overdueBalance ? `₹${mySummary.overdueBalance} Overdue` : 'Zero overdue arrears'}
              </div>
            </div>
          </div>

          {/* AI Financial Insights Banner */}
          {mySummary?.aiFinancialInsights && mySummary.aiFinancialInsights.length > 0 && (
            <div className="p-4 rounded-xl border border-indigo-500/20 bg-indigo-950/20 space-y-2">
              <div className="flex items-center gap-2 text-xs font-bold text-indigo-400 tracking-wide uppercase">
                <Sparkles size={14} /> CampusOS AI Financial Insights
              </div>
              <div className="space-y-1.5">
                {mySummary.aiFinancialInsights.map((insight: string, idx: number) => (
                  <div key={idx} className="text-xs text-neutral-300 flex items-start gap-2">
                    <span className="text-indigo-400 mt-0.5">•</span>
                    <span>{insight}</span>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Student Tabs */}
          <div className="flex border-b border-neutral-800 gap-6 text-sm font-medium">
            <button
              onClick={() => setActiveTab('my-dues')}
              className={`pb-3 transition relative flex items-center gap-2 ${
                activeTab === 'my-dues' ? 'text-[var(--color-accent)] font-semibold' : 'text-neutral-400 hover:text-white'
              }`}
            >
              <FileText size={16} /> Invoices & Dues
              {activeTab === 'my-dues' && (
                <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-[var(--color-accent)]" />
              )}
            </button>
            <button
              onClick={() => setActiveTab('my-payments')}
              className={`pb-3 transition relative flex items-center gap-2 ${
                activeTab === 'my-payments' ? 'text-[var(--color-accent)] font-semibold' : 'text-neutral-400 hover:text-white'
              }`}
            >
              <ReceiptIcon size={16} /> Payment History & Receipts
              {activeTab === 'my-payments' && (
                <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-[var(--color-accent)]" />
              )}
            </button>
            <button
              onClick={() => setActiveTab('my-scholarships')}
              className={`pb-3 transition relative flex items-center gap-2 ${
                activeTab === 'my-scholarships' ? 'text-[var(--color-accent)] font-semibold' : 'text-neutral-400 hover:text-white'
              }`}
            >
              <Award size={16} /> Scholarships & Waivers
              {activeTab === 'my-scholarships' && (
                <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-[var(--color-accent)]" />
              )}
            </button>
          </div>

          {/* Student Tab 1: Invoices */}
          {activeTab === 'my-dues' && (
            <div className="panel p-5 rounded-xl border bg-neutral-900/40 space-y-4">
              <div className="flex items-center justify-between gap-4 flex-wrap">
                <h3 className="text-base font-semibold">Active Invoices & Fee Demands</h3>
                <div className="relative w-64">
                  <Search size={14} className="absolute left-3 top-3 text-neutral-500" />
                  <input
                    type="text"
                    placeholder="Search invoices..."
                    value={searchQuery}
                    onChange={e => setSearchQuery(e.target.value)}
                    className="w-full pl-9 pr-3 py-1.5 text-xs bg-neutral-800 border border-neutral-700 rounded-lg focus:outline-none focus:border-[var(--color-accent)]"
                  />
                </div>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs border-collapse">
                  <thead>
                    <tr className="border-b border-neutral-800 text-neutral-400 uppercase tracking-wider text-[11px]">
                      <th className="py-2.5 px-3">Invoice #</th>
                      <th className="py-2.5 px-3">Fee Item</th>
                      <th className="py-2.5 px-3">Type</th>
                      <th className="py-2.5 px-3">Total Amount</th>
                      <th className="py-2.5 px-3">Paid</th>
                      <th className="py-2.5 px-3">Outstanding</th>
                      <th className="py-2.5 px-3">Due Date</th>
                      <th className="py-2.5 px-3">Status</th>
                      <th className="py-2.5 px-3 text-right">Action</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-neutral-800/60">
                    {studentInvoices.length === 0 ? (
                      <tr>
                        <td colSpan={9} className="py-8 text-center text-neutral-500">
                          No invoices found matching the current query.
                        </td>
                      </tr>
                    ) : (
                      studentInvoices.map((inv: InvoiceDTO) => (
                        <tr key={inv.id} className="hover:bg-neutral-800/30 transition">
                          <td className="py-3 px-3 font-mono font-medium text-white">{inv.invoiceNumber}</td>
                          <td className="py-3 px-3 font-medium text-neutral-200">{inv.feeStructureName || 'Semester Tuition'}</td>
                          <td className="py-3 px-3">
                            <span className="px-2 py-0.5 rounded bg-neutral-800 border text-neutral-300 text-[10px]">
                              {inv.feeType || 'TUITION'}
                            </span>
                          </td>
                          <td className="py-3 px-3 font-mono">{formatINR(inv.amount)}</td>
                          <td className="py-3 px-3 font-mono text-emerald-400">{formatINR(inv.paidAmount)}</td>
                          <td className="py-3 px-3 font-mono font-bold text-amber-400">{formatINR(inv.outstandingBalance)}</td>
                          <td className="py-3 px-3 text-neutral-400">{new Date(inv.dueDate).toLocaleDateString()}</td>
                          <td className="py-3 px-3">
                            <span
                              className={`px-2 py-0.5 rounded text-[10px] font-semibold uppercase ${
                                inv.status === 'PAID'
                                  ? 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30'
                                  : inv.status === 'PARTIALLY_PAID'
                                  ? 'bg-blue-500/20 text-blue-400 border border-blue-500/30'
                                  : inv.status === 'OVERDUE'
                                  ? 'bg-rose-500/20 text-rose-400 border border-rose-500/30'
                                  : 'bg-amber-500/20 text-amber-400 border border-amber-500/30'
                              }`}
                            >
                              {inv.status}
                            </span>
                          </td>
                          <td className="py-3 px-3 text-right">
                            {inv.outstandingBalance > 0 ? (
                              <button
                                onClick={() => handleOpenPayment(inv)}
                                className="px-3 py-1 bg-[var(--color-accent)] text-black font-semibold rounded text-[11px] hover:opacity-90 transition inline-flex items-center gap-1"
                              >
                                Pay Now <ChevronRight size={12} />
                              </button>
                            ) : (
                              <span className="text-[11px] text-emerald-400 font-medium flex items-center justify-end gap-1">
                                <ShieldCheck size={13} /> Settled
                              </span>
                            )}
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {/* Student Tab 2: Payments */}
          {activeTab === 'my-payments' && (
            <div className="panel p-5 rounded-xl border bg-neutral-900/40 space-y-4">
              <h3 className="text-base font-semibold">Payment History & Verified Receipts</h3>
              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs border-collapse">
                  <thead>
                    <tr className="border-b border-neutral-800 text-neutral-400 uppercase tracking-wider text-[11px]">
                      <th className="py-2.5 px-3">Transaction Date</th>
                      <th className="py-2.5 px-3">Invoice Ref</th>
                      <th className="py-2.5 px-3">Amount Paid</th>
                      <th className="py-2.5 px-3">Payment Method</th>
                      <th className="py-2.5 px-3">Transaction Ref</th>
                      <th className="py-2.5 px-3">Receipt Number</th>
                      <th className="py-2.5 px-3">Status</th>
                      <th className="py-2.5 px-3 text-right">Receipt</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-neutral-800/60">
                    {mySummary?.recentPayments.length === 0 ? (
                      <tr>
                        <td colSpan={8} className="py-8 text-center text-neutral-500">
                          No payment transactions recorded yet.
                        </td>
                      </tr>
                    ) : (
                      mySummary?.recentPayments.map((p: PaymentDTO) => (
                        <tr key={p.id} className="hover:bg-neutral-800/30 transition">
                          <td className="py-3 px-3 text-neutral-300">{new Date(p.paidAt).toLocaleString()}</td>
                          <td className="py-3 px-3 font-mono">{p.invoiceNumber}</td>
                          <td className="py-3 px-3 font-mono font-bold text-emerald-400">{formatINR(p.amount)}</td>
                          <td className="py-3 px-3 text-neutral-300 font-medium">{p.paymentMethod}</td>
                          <td className="py-3 px-3 font-mono text-neutral-400">{p.transactionReference}</td>
                          <td className="py-3 px-3 font-mono text-indigo-400 font-semibold">{p.receiptNumber || 'N/A'}</td>
                          <td className="py-3 px-3">
                            <span className="px-2 py-0.5 rounded text-[10px] font-semibold bg-emerald-500/20 text-emerald-400 border border-emerald-500/30">
                              {p.paymentStatus}
                            </span>
                          </td>
                          <td className="py-3 px-3 text-right">
                            {p.receiptNumber && (
                              <button
                                onClick={() => {
                                  setViewingReceipt({
                                    id: p.id,
                                    receiptNumber: p.receiptNumber || '',
                                    paymentId: p.id,
                                    invoiceNumber: p.invoiceNumber,
                                    enrollmentNo: mySummary.enrollmentNo,
                                    studentName: mySummary.studentName,
                                    departmentName: mySummary.departmentName,
                                    amountPaid: p.amount,
                                    paymentMethod: p.paymentMethod,
                                    transactionReference: p.transactionReference,
                                    remainingBalance: 0,
                                    generatedAt: p.paidAt,
                                    notes: 'Verified Official Transaction Receipt',
                                  })
                                  setReceiptModalOpen(true)
                                }}
                                className="px-2.5 py-1 bg-neutral-800 border hover:bg-neutral-700 rounded text-[11px] inline-flex items-center gap-1.5 transition"
                              >
                                <Printer size={12} /> View
                              </button>
                            )}
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {/* Student Tab 3: Scholarships */}
          {activeTab === 'my-scholarships' && (
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div className="panel p-5 rounded-xl border bg-neutral-900/40 space-y-4">
                <div className="flex items-center justify-between">
                  <h3 className="text-base font-semibold flex items-center gap-2">
                    <Award size={18} className="text-amber-400" /> Active Scholarships
                  </h3>
                  <span className="text-xs text-neutral-400">{mySummary?.activeScholarships.length || 0} Active</span>
                </div>
                {mySummary?.activeScholarships.length === 0 ? (
                  <div className="py-8 text-center text-xs text-neutral-500">No active scholarships applied.</div>
                ) : (
                  <div className="space-y-3">
                    {mySummary?.activeScholarships.map((s: ScholarshipDTO) => (
                      <div key={s.id} className="p-3.5 rounded-lg border bg-neutral-800/40 space-y-1.5">
                        <div className="flex items-center justify-between">
                          <span className="font-semibold text-sm text-white">{s.name}</span>
                          <span className="px-2 py-0.5 rounded text-[10px] font-semibold bg-emerald-500/20 text-emerald-400 border border-emerald-500/30">
                            {s.type}
                          </span>
                        </div>
                        <div className="text-xs text-neutral-300">
                          Benefit:{' '}
                          <span className="font-mono font-bold text-amber-400">
                            {s.amount ? formatINR(s.amount) : `${s.percentage}% Tuition Reduction`}
                          </span>
                        </div>
                        <div className="text-[11px] text-neutral-500">
                          Valid From: {new Date(s.validFrom).toLocaleDateString()}
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              <div className="panel p-5 rounded-xl border bg-neutral-900/40 space-y-4">
                <div className="flex items-center justify-between">
                  <h3 className="text-base font-semibold flex items-center gap-2">
                    <ShieldCheck size={18} className="text-indigo-400" /> Authorized Fee Waivers
                  </h3>
                  <span className="text-xs text-neutral-400">{mySummary?.activeWaivers.length || 0} Granted</span>
                </div>
                {mySummary?.activeWaivers.length === 0 ? (
                  <div className="py-8 text-center text-xs text-neutral-500">No fee waivers granted.</div>
                ) : (
                  <div className="space-y-3">
                    {mySummary?.activeWaivers.map((w: FeeWaiverDTO) => (
                      <div key={w.id} className="p-3.5 rounded-lg border bg-neutral-800/40 space-y-1.5">
                        <div className="flex items-center justify-between">
                          <span className="font-mono font-bold text-sm text-emerald-400">{formatINR(w.amount)} Waived</span>
                          <span className="text-[10px] text-neutral-400">
                            {new Date(w.approvedAt).toLocaleDateString()}
                          </span>
                        </div>
                        <div className="text-xs text-neutral-300">Reason: {w.reason}</div>
                        <div className="text-[11px] text-neutral-500">Approved by: {w.approvedByUsername || 'ADMIN'}</div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          )}
        </div>
      )}

      {/* ======================= PRIVILEGED VIEW (ADMIN / PRINCIPAL / HOD) ======================= */}
      {isPrivileged && (
        <div className="space-y-6">
          {/* Institutional KPI Cards */}
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4">
            <div className="stat-card p-4 rounded-xl border bg-neutral-900/50 flex flex-col justify-between">
              <div>
                <div className="text-xs uppercase font-semibold text-[var(--color-muted)]">Total Billed</div>
                <div className="text-2xl font-bold mt-1">{formatINR(dashboard?.totalBilled)}</div>
              </div>
              <div className="text-xs text-[var(--color-muted)] mt-2">{dashboard?.totalInvoices || 0} Total Invoices</div>
            </div>

            <div className="stat-card p-4 rounded-xl border bg-neutral-900/50 flex flex-col justify-between">
              <div>
                <div className="text-xs uppercase font-semibold text-[var(--color-muted)]">Total Realized</div>
                <div className="text-2xl font-bold text-emerald-400 mt-1">{formatINR(dashboard?.totalCollected)}</div>
              </div>
              <div className="text-xs text-emerald-400 mt-2 flex items-center gap-1">
                <TrendingUp size={12} /> {dashboard?.paidInvoicesCount || 0} Invoices Fully Settled
              </div>
            </div>

            <div className="stat-card p-4 rounded-xl border bg-neutral-900/50 flex flex-col justify-between">
              <div>
                <div className="text-xs uppercase font-semibold text-[var(--color-muted)]">Collection Rate</div>
                <div className="text-2xl font-bold text-[var(--color-accent)] mt-1">{dashboard?.collectionRate || 0}%</div>
              </div>
              <div className="w-full bg-neutral-800 h-1.5 rounded-full mt-2 overflow-hidden">
                <div
                  className="bg-[var(--color-accent)] h-full rounded-full transition-all duration-500"
                  style={{ width: `${Math.min(100, dashboard?.collectionRate || 0)}%` }}
                />
              </div>
            </div>

            <div className="stat-card p-4 rounded-xl border bg-neutral-900/50 flex flex-col justify-between">
              <div>
                <div className="text-xs uppercase font-semibold text-[var(--color-muted)]">Outstanding Dues</div>
                <div className="text-2xl font-bold text-amber-400 mt-1">{formatINR(dashboard?.totalOutstanding)}</div>
              </div>
              <div className="text-xs text-amber-400 mt-2">{dashboard?.pendingInvoicesCount || 0} Invoices Pending</div>
            </div>

            <div className="stat-card p-4 rounded-xl border bg-neutral-900/50 flex flex-col justify-between">
              <div>
                <div className="text-xs uppercase font-semibold text-[var(--color-muted)]">Overdue Arrears</div>
                <div className="text-2xl font-bold text-rose-400 mt-1">{formatINR(dashboard?.totalOverdue)}</div>
              </div>
              <div className="text-xs text-rose-400 mt-2 flex items-center gap-1">
                <AlertTriangle size={12} /> {dashboard?.overdueInvoicesCount || 0} Invoices Past Due Date
              </div>
            </div>
          </div>

          {/* AI Financial Intelligence Callout */}
          {dashboard?.aiFinancialInsights && dashboard.aiFinancialInsights.length > 0 && (
            <div className="p-4 rounded-xl border border-indigo-500/20 bg-indigo-950/20 flex items-start gap-3">
              <Sparkles size={18} className="text-indigo-400 flex-shrink-0 mt-0.5" />
              <div className="space-y-1 text-xs">
                <div className="font-bold text-indigo-300 uppercase tracking-wider text-[11px]">
                  CampusOS AI Executive Financial Intelligence
                </div>
                {dashboard.aiFinancialInsights.map((insight: string, idx: number) => (
                  <p key={idx} className="text-neutral-300">
                    {insight}
                  </p>
                ))}
              </div>
            </div>
          )}

          {/* Privileged Tabs */}
          <div className="flex border-b border-neutral-800 gap-6 text-sm font-medium overflow-x-auto">
            <button
              onClick={() => setActiveTab('analytics')}
              className={`pb-3 transition relative flex items-center gap-2 whitespace-nowrap ${
                activeTab === 'analytics' ? 'text-[var(--color-accent)] font-semibold' : 'text-neutral-400 hover:text-white'
              }`}
            >
              <TrendingUp size={16} /> Revenue & Category Telemetry
              {activeTab === 'analytics' && (
                <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-[var(--color-accent)]" />
              )}
            </button>
            <button
              onClick={() => setActiveTab('overdue-radar')}
              className={`pb-3 transition relative flex items-center gap-2 whitespace-nowrap ${
                activeTab === 'overdue-radar' ? 'text-[var(--color-accent)] font-semibold' : 'text-neutral-400 hover:text-white'
              }`}
            >
              <AlertTriangle size={16} /> Overdue Risk Radar ({overdueList?.length || 0})
              {activeTab === 'overdue-radar' && (
                <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-[var(--color-accent)]" />
              )}
            </button>
            <button
              onClick={() => setActiveTab('structures')}
              className={`pb-3 transition relative flex items-center gap-2 whitespace-nowrap ${
                activeTab === 'structures' ? 'text-[var(--color-accent)] font-semibold' : 'text-neutral-400 hover:text-white'
              }`}
            >
              <Layers size={16} /> Fee Catalog & Structures
              {activeTab === 'structures' && (
                <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-[var(--color-accent)]" />
              )}
            </button>
            <button
              onClick={() => setActiveTab('invoices')}
              className={`pb-3 transition relative flex items-center gap-2 whitespace-nowrap ${
                activeTab === 'invoices' ? 'text-[var(--color-accent)] font-semibold' : 'text-neutral-400 hover:text-white'
              }`}
            >
              <FileText size={16} /> Invoices & Ledger
              {activeTab === 'invoices' && (
                <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-[var(--color-accent)]" />
              )}
            </button>
            <button
              onClick={() => setActiveTab('audit')}
              className={`pb-3 transition relative flex items-center gap-2 whitespace-nowrap ${
                activeTab === 'audit' ? 'text-[var(--color-accent)] font-semibold' : 'text-neutral-400 hover:text-white'
              }`}
            >
              <ShieldCheck size={16} /> Financial Audit Log
              {activeTab === 'audit' && (
                <div className="absolute bottom-0 left-0 right-0 h-0.5 bg-[var(--color-accent)]" />
              )}
            </button>
          </div>

          {/* Privileged Tab 1: Analytics */}
          {activeTab === 'analytics' && (
            <div className="space-y-6">
              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                {/* Monthly Collection Trajectory Chart */}
                <div className="panel p-5 rounded-xl border bg-neutral-900/40 space-y-4">
                  <div>
                    <div className="eyebrow text-xs text-[var(--color-muted)]">REVENUE TELEMETRY</div>
                    <h3 className="text-base font-semibold">Monthly Collection Trajectory (Actual vs Projected)</h3>
                  </div>
                  <div style={{ height: 240, width: '100%' }}>
                    <ResponsiveContainer width="100%" height="100%">
                      <AreaChart data={dashboard?.monthlyTrend || []}>
                        <defs>
                          <linearGradient id="actualGrad" x1="0" y1="0" x2="0" y2="1">
                            <stop offset="0%" stopColor="#10b981" stopOpacity={0.3} />
                            <stop offset="100%" stopColor="#10b981" stopOpacity={0} />
                          </linearGradient>
                        </defs>
                        <XAxis dataKey="period" stroke="#525252" fontSize={11} tickLine={false} />
                        <YAxis stroke="#525252" fontSize={11} tickLine={false} tickFormatter={v => `₹${v / 1000}k`} />
                        <Tooltip
                          contentStyle={{
                            backgroundColor: '#171717',
                            borderColor: '#262626',
                            borderRadius: '8px',
                            fontSize: '12px',
                          }}
                          formatter={(v: unknown) => [formatINR(Number(v)), '']}
                        />
                        <Area
                          type="monotone"
                          dataKey="projectedAmount"
                          stroke="#a855f7"
                          strokeDasharray="4 4"
                          fill="none"
                          strokeWidth={1.5}
                          name="Target Projection"
                        />
                        <Area
                          type="monotone"
                          dataKey="collectedAmount"
                          stroke="#10b981"
                          fill="url(#actualGrad)"
                          strokeWidth={2}
                          name="Actual Realized"
                        />
                      </AreaChart>
                    </ResponsiveContainer>
                  </div>
                </div>

                {/* Category Breakdown */}
                <div className="panel p-5 rounded-xl border bg-neutral-900/40 space-y-4">
                  <div>
                    <div className="eyebrow text-xs text-[var(--color-muted)]">CATEGORY ANALYSIS</div>
                    <h3 className="text-base font-semibold">Fee Category Realization Rates</h3>
                  </div>
                  <div className="space-y-3.5">
                    {dashboard?.categoryBreakdown.map((cat: FeeCategoryBreakdownDTO) => (
                      <div key={cat.feeType} className="space-y-1.5">
                        <div className="flex items-center justify-between text-xs">
                          <span className="font-semibold text-neutral-200">{cat.categoryName}</span>
                          <div className="space-x-2">
                            <span className="font-mono text-emerald-400 font-medium">{formatINR(cat.collectedAmount)}</span>
                            <span className="text-neutral-500">/</span>
                            <span className="font-mono text-neutral-400">{formatINR(cat.billedAmount)}</span>
                            <span className="font-bold text-[var(--color-accent)] ml-1">({cat.collectionPercentage}%)</span>
                          </div>
                        </div>
                        <div className="w-full bg-neutral-800 h-2 rounded-full overflow-hidden">
                          <div
                            className="bg-emerald-500 h-full rounded-full transition-all duration-500"
                            style={{ width: `${Math.min(100, cat.collectionPercentage)}%` }}
                          />
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              </div>

              {/* Departmental Collection Table */}
              <div className="panel p-5 rounded-xl border bg-neutral-900/40 space-y-4">
                <div className="flex items-center justify-between">
                  <h3 className="text-base font-semibold flex items-center gap-2">
                    <Building size={16} /> Departmental Fee Recovery Standing
                  </h3>
                </div>
                <div className="overflow-x-auto">
                  <table className="w-full text-left text-xs border-collapse">
                    <thead>
                      <tr className="border-b border-neutral-800 text-neutral-400 uppercase tracking-wider text-[11px]">
                        <th className="py-2.5 px-3">Department</th>
                        <th className="py-2.5 px-3">Enrolled Students</th>
                        <th className="py-2.5 px-3">Billed Demand</th>
                        <th className="py-2.5 px-3">Realized Collection</th>
                        <th className="py-2.5 px-3">Outstanding Arrears</th>
                        <th className="py-2.5 px-3">Recovery Progress</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-neutral-800/60">
                      {dashboard?.departmentCollections.map((dept: DepartmentCollectionDTO) => (
                        <tr key={dept.departmentId} className="hover:bg-neutral-800/30 transition">
                          <td className="py-3 px-3 font-semibold text-white">
                            {dept.departmentName} <span className="text-neutral-500 font-normal">({dept.departmentCode})</span>
                          </td>
                          <td className="py-3 px-3 text-neutral-300">{dept.totalStudents}</td>
                          <td className="py-3 px-3 font-mono">{formatINR(dept.billedAmount)}</td>
                          <td className="py-3 px-3 font-mono text-emerald-400 font-medium">{formatINR(dept.collectedAmount)}</td>
                          <td className="py-3 px-3 font-mono text-amber-400">{formatINR(dept.outstandingAmount)}</td>
                          <td className="py-3 px-3">
                            <div className="flex items-center gap-2">
                              <div className="w-28 bg-neutral-800 h-2 rounded-full overflow-hidden">
                                <div
                                  className="bg-emerald-500 h-full rounded-full"
                                  style={{ width: `${Math.min(100, dept.collectionPercentage)}%` }}
                                />
                              </div>
                              <span className="font-bold text-[11px]">{dept.collectionPercentage}%</span>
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

          {/* Privileged Tab 2: Overdue Risk Radar */}
          {activeTab === 'overdue-radar' && (
            <div className="panel p-5 rounded-xl border bg-neutral-900/40 space-y-4">
              <div>
                <h3 className="text-base font-semibold flex items-center gap-2">
                  <AlertTriangle size={18} className="text-rose-400" /> Overdue Arrears & Defaulters Radar
                </h3>
                <p className="text-xs text-[var(--color-muted)] mt-0.5">
                  Real-time detection of high-risk overdue student balances with days past due and escalation factors.
                </p>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs border-collapse">
                  <thead>
                    <tr className="border-b border-neutral-800 text-neutral-400 uppercase tracking-wider text-[11px]">
                      <th className="py-2.5 px-3">Student</th>
                      <th className="py-2.5 px-3">Department & Sem</th>
                      <th className="py-2.5 px-3">Overdue Balance</th>
                      <th className="py-2.5 px-3">Original Due Date</th>
                      <th className="py-2.5 px-3">Days Overdue</th>
                      <th className="py-2.5 px-3">Risk Tier</th>
                      <th className="py-2.5 px-3">Diagnostic Escalation Factors</th>
                      <th className="py-2.5 px-3 text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-neutral-800/60">
                    {overdueList?.length === 0 ? (
                      <tr>
                        <td colSpan={8} className="py-8 text-center text-neutral-500">
                          Zero overdue arrears detected across the active term.
                        </td>
                      </tr>
                    ) : (
                      overdueList?.map((s: OverdueStudentDTO) => (
                        <tr key={s.studentId} className="hover:bg-neutral-800/30 transition">
                          <td className="py-3 px-3">
                            <div className="font-semibold text-white">{s.studentName}</div>
                            <div className="font-mono text-neutral-500 text-[10px]">{s.enrollmentNo}</div>
                          </td>
                          <td className="py-3 px-3 text-neutral-300">
                            {s.departmentName} (Sem {s.semester})
                          </td>
                          <td className="py-3 px-3 font-mono font-bold text-rose-400">{formatINR(s.overdueAmount)}</td>
                          <td className="py-3 px-3 text-neutral-400">{new Date(s.dueDate).toLocaleDateString()}</td>
                          <td className="py-3 px-3 font-semibold text-amber-400">{s.daysOverdue} days</td>
                          <td className="py-3 px-3">
                            <span
                              className={`px-2.5 py-0.5 rounded-full text-[10px] font-bold uppercase ${
                                s.riskLevel === 'HIGH'
                                  ? 'bg-rose-500/20 text-rose-400 border border-rose-500/30'
                                  : s.riskLevel === 'MEDIUM'
                                  ? 'bg-amber-500/20 text-amber-400 border border-amber-500/30'
                                  : 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30'
                              }`}
                            >
                              {s.riskLevel}
                            </span>
                          </td>
                          <td className="py-3 px-3 text-[11px] text-neutral-400">
                            {s.riskFactors.map((rf: string, i: number) => (
                              <div key={i}>• {rf}</div>
                            ))}
                          </td>
                          <td className="py-3 px-3 text-right space-x-2">
                            <button
                              onClick={() => {
                                setWaiverAsgId(s.studentId)
                                setApplyWaiverOpen(true)
                              }}
                              className="px-2 py-1 bg-neutral-800 hover:bg-neutral-700 rounded text-[10px] text-neutral-200 border transition"
                            >
                              Apply Waiver
                            </button>
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {/* Privileged Tab 3: Fee Catalog & Structures */}
          {activeTab === 'structures' && (
            <div className="panel p-5 rounded-xl border bg-neutral-900/40 space-y-4">
              <div className="flex items-center justify-between">
                <h3 className="text-base font-semibold">Configured Institutional Fee Structures</h3>
                <button
                  onClick={() => setCreateStructureOpen(true)}
                  className="px-3 py-1.5 bg-[var(--color-accent)] text-black font-semibold rounded text-xs hover:opacity-90 transition flex items-center gap-1"
                >
                  <Plus size={14} /> New Structure
                </button>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs border-collapse">
                  <thead>
                    <tr className="border-b border-neutral-800 text-neutral-400 uppercase tracking-wider text-[11px]">
                      <th className="py-2.5 px-3">Structure Name</th>
                      <th className="py-2.5 px-3">Fee Type</th>
                      <th className="py-2.5 px-3">Academic Term</th>
                      <th className="py-2.5 px-3">Department Target</th>
                      <th className="py-2.5 px-3">Amount</th>
                      <th className="py-2.5 px-3">Standard Due Date</th>
                      <th className="py-2.5 px-3">Status</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-neutral-800/60">
                    {feeStructures?.content.map((fs: FeeStructureDTO) => (
                      <tr key={fs.id} className="hover:bg-neutral-800/30 transition">
                        <td className="py-3 px-3 font-semibold text-white">{fs.name}</td>
                        <td className="py-3 px-3">
                          <span className="px-2 py-0.5 rounded bg-neutral-800 border text-neutral-300 text-[10px]">
                            {fs.feeType}
                          </span>
                        </td>
                        <td className="py-3 px-3 text-neutral-300">{fs.termName || 'All Terms'}</td>
                        <td className="py-3 px-3 text-neutral-300">{fs.departmentName || 'All Departments'}</td>
                        <td className="py-3 px-3 font-mono font-bold text-emerald-400">{formatINR(fs.amount)}</td>
                        <td className="py-3 px-3 text-neutral-400">{new Date(fs.dueDate).toLocaleDateString()}</td>
                        <td className="py-3 px-3">
                          <span className="px-2 py-0.5 rounded text-[10px] font-semibold bg-emerald-500/20 text-emerald-400 border border-emerald-500/30">
                            {fs.active ? 'ACTIVE' : 'INACTIVE'}
                          </span>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {/* Privileged Tab 4: Invoices */}
          {activeTab === 'invoices' && (
            <div className="panel p-5 rounded-xl border bg-neutral-900/40 space-y-4">
              <div className="flex items-center justify-between gap-4 flex-wrap">
                <h3 className="text-base font-semibold">Institutional Invoices & Student Accounts</h3>
                <div className="flex items-center gap-3">
                  <select
                    value={invoiceStatusFilter}
                    onChange={e => setInvoiceStatusFilter(e.target.value)}
                    className="px-3 py-1.5 text-xs bg-neutral-800 border border-neutral-700 rounded-lg text-neutral-300 focus:outline-none"
                  >
                    <option value="">All Statuses</option>
                    <option value="ISSUED">ISSUED</option>
                    <option value="PARTIALLY_PAID">PARTIALLY_PAID</option>
                    <option value="PAID">PAID</option>
                    <option value="OVERDUE">OVERDUE</option>
                  </select>
                  <div className="relative w-64">
                    <Search size={14} className="absolute left-3 top-3 text-neutral-500" />
                    <input
                      type="text"
                      placeholder="Search student or invoice..."
                      value={searchQuery}
                      onChange={e => setSearchQuery(e.target.value)}
                      className="w-full pl-9 pr-3 py-1.5 text-xs bg-neutral-800 border border-neutral-700 rounded-lg focus:outline-none"
                    />
                  </div>
                </div>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs border-collapse">
                  <thead>
                    <tr className="border-b border-neutral-800 text-neutral-400 uppercase tracking-wider text-[11px]">
                      <th className="py-2.5 px-3">Invoice #</th>
                      <th className="py-2.5 px-3">Student</th>
                      <th className="py-2.5 px-3">Department</th>
                      <th className="py-2.5 px-3">Total Amount</th>
                      <th className="py-2.5 px-3">Paid</th>
                      <th className="py-2.5 px-3">Outstanding</th>
                      <th className="py-2.5 px-3">Due Date</th>
                      <th className="py-2.5 px-3">Status</th>
                      <th className="py-2.5 px-3 text-right">Record Payment</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-neutral-800/60">
                    {adminInvoices.map((inv: InvoiceDTO) => (
                      <tr key={inv.id} className="hover:bg-neutral-800/30 transition">
                        <td className="py-3 px-3 font-mono font-medium text-white">{inv.invoiceNumber}</td>
                        <td className="py-3 px-3">
                          <div className="font-semibold text-white">{inv.studentName}</div>
                          <div className="font-mono text-neutral-500 text-[10px]">{inv.enrollmentNo}</div>
                        </td>
                        <td className="py-3 px-3 text-neutral-300">{inv.departmentName || 'General'}</td>
                        <td className="py-3 px-3 font-mono">{formatINR(inv.amount)}</td>
                        <td className="py-3 px-3 font-mono text-emerald-400">{formatINR(inv.paidAmount)}</td>
                        <td className="py-3 px-3 font-mono font-bold text-amber-400">{formatINR(inv.outstandingBalance)}</td>
                        <td className="py-3 px-3 text-neutral-400">{new Date(inv.dueDate).toLocaleDateString()}</td>
                        <td className="py-3 px-3">
                          <span
                            className={`px-2 py-0.5 rounded text-[10px] font-semibold uppercase ${
                              inv.status === 'PAID'
                                ? 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30'
                                : inv.status === 'PARTIALLY_PAID'
                                ? 'bg-blue-500/20 text-blue-400 border border-blue-500/30'
                                : inv.status === 'OVERDUE'
                                ? 'bg-rose-500/20 text-rose-400 border border-rose-500/30'
                                : 'bg-amber-500/20 text-amber-400 border border-amber-500/30'
                            }`}
                          >
                            {inv.status}
                          </span>
                        </td>
                        <td className="py-3 px-3 text-right">
                          {inv.outstandingBalance > 0 && (
                            <button
                              onClick={() => handleOpenPayment(inv)}
                              className="px-2.5 py-1 bg-neutral-800 hover:bg-neutral-700 text-white rounded text-[11px] border transition"
                            >
                              Collect Fee
                            </button>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {/* Privileged Tab 5: Audit Log */}
          {activeTab === 'audit' && (
            <div className="panel p-5 rounded-xl border bg-neutral-900/40 space-y-4">
              <div className="flex items-center justify-between">
                <h3 className="text-base font-semibold flex items-center gap-2">
                  <ShieldCheck size={18} className="text-emerald-400" /> Immutable Financial Audit Ledger
                </h3>
                <span className="text-xs text-neutral-500">Append-Only Cryptographic Audit Trail</span>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full text-left text-xs border-collapse">
                  <thead>
                    <tr className="border-b border-neutral-800 text-neutral-400 uppercase tracking-wider text-[11px]">
                      <th className="py-2.5 px-3">Timestamp</th>
                      <th className="py-2.5 px-3">Actor</th>
                      <th className="py-2.5 px-3">Entity Type</th>
                      <th className="py-2.5 px-3">Action</th>
                      <th className="py-2.5 px-3">Audit Details & Value Diff</th>
                      <th className="py-2.5 px-3">Reason</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-neutral-800/60 font-mono text-[11px]">
                    {auditLogs?.content.map((log: FinanceAuditLogDTO) => (
                      <tr key={log.id} className="hover:bg-neutral-800/30 transition">
                        <td className="py-3 px-3 text-neutral-400 font-sans">{new Date(log.createdAt).toLocaleString()}</td>
                        <td className="py-3 px-3 font-semibold text-indigo-400 font-sans">{log.actorUsername}</td>
                        <td className="py-3 px-3 text-neutral-300">{log.entityType}</td>
                        <td className="py-3 px-3">
                          <span className="px-2 py-0.5 rounded bg-neutral-800 text-emerald-400 border border-neutral-700 text-[10px]">
                            {log.action}
                          </span>
                        </td>
                        <td className="py-3 px-3 text-neutral-300 font-sans">{log.newValue || log.oldValue || 'State Modified'}</td>
                        <td className="py-3 px-3 text-neutral-500 font-sans">{log.reason || 'Standard Transaction'}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </div>
      )}

      {/* ======================= MODALS & DRAWERS ======================= */}

      {/* 1. Payment Settlement Modal */}
      {paymentModalOpen && selectedInvoice && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4 z-50 animate-fade-in">
          <div className="bg-neutral-900 border border-neutral-800 rounded-xl max-w-md w-full p-6 space-y-5 shadow-2xl">
            <div className="flex items-center justify-between border-b border-neutral-800 pb-3">
              <h3 className="text-base font-bold flex items-center gap-2 text-white">
                <CreditCard size={18} className="text-[var(--color-accent)]" /> Settle Fee Payment
              </h3>
              <button onClick={() => setPaymentModalOpen(false)} className="text-neutral-400 hover:text-white">
                <X size={18} />
              </button>
            </div>

            <div className="p-3 rounded-lg bg-neutral-800/60 border border-neutral-700 space-y-1 text-xs">
              <div className="flex justify-between">
                <span className="text-neutral-400">Invoice:</span>
                <span className="font-mono font-bold text-white">{selectedInvoice.invoiceNumber}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-neutral-400">Student:</span>
                <span className="text-white">{selectedInvoice.studentName} ({selectedInvoice.enrollmentNo})</span>
              </div>
              <div className="flex justify-between">
                <span className="text-neutral-400">Outstanding:</span>
                <span className="font-mono font-bold text-amber-400">{formatINR(selectedInvoice.outstandingBalance)}</span>
              </div>
            </div>

            <form onSubmit={handleSubmitPayment} className="space-y-4">
              <div>
                <label className="text-xs font-semibold text-neutral-300 block mb-1">Amount to Pay (INR)</label>
                <input
                  type="number"
                  step="0.01"
                  max={selectedInvoice.outstandingBalance}
                  value={payAmount}
                  onChange={e => setPayAmount(e.target.value)}
                  className="w-full px-3 py-2 text-sm bg-neutral-800 border border-neutral-700 rounded-lg text-white font-mono focus:outline-none focus:border-[var(--color-accent)]"
                  required
                />
              </div>

              <div>
                <label className="text-xs font-semibold text-neutral-300 block mb-1">Payment Method</label>
                <select
                  value={payMethod}
                  onChange={e => setPayMethod(e.target.value as PaymentMethod)}
                  className="w-full px-3 py-2 text-xs bg-neutral-800 border border-neutral-700 rounded-lg text-white focus:outline-none"
                >
                  <option value="UPI">UPI (Google Pay / PhonePe / Paytm)</option>
                  <option value="CREDIT_CARD">Credit Card</option>
                  <option value="DEBIT_CARD">Debit Card</option>
                  <option value="NET_BANKING">Net Banking</option>
                  <option value="BANK_TRANSFER">Bank Transfer (NEFT/RTGS)</option>
                  <option value="DEMAND_DRAFT">Demand Draft</option>
                  <option value="CASH">Cash (Counter Deposit)</option>
                </select>
              </div>

              <div>
                <label className="text-xs font-semibold text-neutral-300 block mb-1">Transaction Reference</label>
                <input
                  type="text"
                  value={txnRef}
                  onChange={e => setTxnRef(e.target.value)}
                  placeholder="e.g. UPI-99882211"
                  className="w-full px-3 py-2 text-xs bg-neutral-800 border border-neutral-700 rounded-lg text-white font-mono focus:outline-none"
                  required
                />
              </div>

              <div>
                <label className="text-xs font-semibold text-neutral-300 block mb-1">Remarks (Optional)</label>
                <input
                  type="text"
                  value={payRemarks}
                  onChange={e => setPayRemarks(e.target.value)}
                  placeholder="Semester tuition fee payment"
                  className="w-full px-3 py-2 text-xs bg-neutral-800 border border-neutral-700 rounded-lg text-white focus:outline-none"
                />
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setPaymentModalOpen(false)}
                  className="px-4 py-2 border border-neutral-700 text-neutral-300 rounded-lg text-xs hover:bg-neutral-800 transition"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={recordPaymentMutation.isPending}
                  className="px-4 py-2 bg-[var(--color-accent)] text-black font-semibold rounded-lg text-xs hover:opacity-90 transition disabled:opacity-50"
                >
                  {recordPaymentMutation.isPending ? 'Processing...' : 'Confirm Payment'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* 2. Official Printable Receipt Modal */}
      {receiptModalOpen && viewingReceipt && (
        <div className="fixed inset-0 bg-black/80 backdrop-blur-sm flex items-center justify-center p-4 z-50 animate-fade-in">
          <div className="bg-neutral-900 border border-neutral-700 rounded-2xl max-w-lg w-full p-8 space-y-6 shadow-2xl text-white relative">
            <button
              onClick={() => setReceiptModalOpen(false)}
              className="absolute top-4 right-4 text-neutral-400 hover:text-white"
            >
              <X size={20} />
            </button>

            {/* Receipt Header */}
            <div className="text-center border-b border-neutral-800 pb-5 space-y-1">
              <div className="eyebrow text-xs tracking-widest text-[var(--color-accent)] font-bold uppercase">
                CAMPUSOS UNIVERSITY ERP
              </div>
              <h2 className="text-xl font-black tracking-tight">OFFICIAL PAYMENT RECEIPT</h2>
              <div className="font-mono text-xs text-indigo-400 font-bold tracking-wider">{viewingReceipt.receiptNumber}</div>
            </div>

            {/* Receipt Body */}
            <div className="space-y-4 text-xs">
              <div className="grid grid-cols-2 gap-3 p-3.5 rounded-xl bg-neutral-800/50 border border-neutral-700/60">
                <div>
                  <div className="text-neutral-400">Student Name</div>
                  <div className="font-bold text-white text-sm mt-0.5">{viewingReceipt.studentName}</div>
                  <div className="font-mono text-neutral-400">{viewingReceipt.enrollmentNo}</div>
                </div>
                <div className="text-right">
                  <div className="text-neutral-400">Payment Date</div>
                  <div className="font-medium text-white mt-0.5">{new Date(viewingReceipt.generatedAt).toLocaleString()}</div>
                  <div className="text-neutral-400">{viewingReceipt.departmentName || 'Engineering'}</div>
                </div>
              </div>

              <div className="border border-neutral-800 rounded-xl overflow-hidden">
                <table className="w-full text-left">
                  <thead className="bg-neutral-800/80 text-neutral-400">
                    <tr>
                      <th className="p-3">Description</th>
                      <th className="p-3">Invoice Ref</th>
                      <th className="p-3 text-right">Amount Paid</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr className="border-t border-neutral-800">
                      <td className="p-3 font-medium">Institutional Fee Settlement</td>
                      <td className="p-3 font-mono">{viewingReceipt.invoiceNumber}</td>
                      <td className="p-3 font-mono font-bold text-emerald-400 text-right">{formatINR(viewingReceipt.amountPaid)}</td>
                    </tr>
                  </tbody>
                </table>
              </div>

              <div className="space-y-1.5 p-3 rounded-lg bg-neutral-800/30 border border-neutral-800 text-[11px]">
                <div className="flex justify-between">
                  <span className="text-neutral-400">Payment Mode:</span>
                  <span className="font-semibold text-white">{viewingReceipt.paymentMethod}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-neutral-400">Transaction Reference:</span>
                  <span className="font-mono text-neutral-300">{viewingReceipt.transactionReference}</span>
                </div>
                <div className="flex justify-between">
                  <span className="text-neutral-400">Remaining Balance:</span>
                  <span className="font-mono font-bold text-amber-400">{formatINR(viewingReceipt.remainingBalance)}</span>
                </div>
              </div>
            </div>

            {/* Receipt Footer */}
            <div className="pt-3 border-t border-neutral-800 flex items-center justify-between">
              <div className="text-[10px] text-neutral-500 flex items-center gap-1">
                <ShieldCheck size={14} className="text-emerald-400" /> Digitally Verified By CampusOS Finance Subsystem
              </div>
              <button
                onClick={() => window.print()}
                className="px-4 py-2 bg-neutral-800 border border-neutral-700 hover:bg-neutral-700 rounded-lg text-xs font-semibold flex items-center gap-1.5 transition"
              >
                <Printer size={14} /> Print Receipt
              </button>
            </div>
          </div>
        </div>
      )}

      {/* 3. Create Fee Structure Drawer */}
      {createStructureOpen && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4 z-50 animate-fade-in">
          <div className="bg-neutral-900 border border-neutral-800 rounded-xl max-w-md w-full p-6 space-y-4 shadow-2xl">
            <div className="flex items-center justify-between border-b border-neutral-800 pb-3">
              <h3 className="text-base font-bold text-white flex items-center gap-2">
                <Plus size={18} className="text-[var(--color-accent)]" /> Create Fee Structure
              </h3>
              <button onClick={() => setCreateStructureOpen(false)} className="text-neutral-400 hover:text-white">
                <X size={18} />
              </button>
            </div>

            <form onSubmit={handleCreateStructure} className="space-y-3.5 text-xs">
              <div>
                <label className="font-semibold text-neutral-300 block mb-1">Structure Name</label>
                <input
                  type="text"
                  placeholder="e.g. Fall 2026 Tuition Fee"
                  value={structName}
                  onChange={e => setStructName(e.target.value)}
                  className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white focus:outline-none"
                  required
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="font-semibold text-neutral-300 block mb-1">Fee Category</label>
                  <select
                    value={structType}
                    onChange={e => setStructType(e.target.value as FeeType)}
                    className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white focus:outline-none"
                  >
                    <option value="TUITION">Tuition</option>
                    <option value="EXAMINATION">Examination</option>
                    <option value="HOSTEL">Hostel</option>
                    <option value="LABORATORY">Laboratory</option>
                    <option value="TRANSPORT">Transport</option>
                    <option value="LIBRARY">Library</option>
                    <option value="DEVELOPMENT">Development</option>
                  </select>
                </div>
                <div>
                  <label className="font-semibold text-neutral-300 block mb-1">Amount (INR)</label>
                  <input
                    type="number"
                    step="0.01"
                    placeholder="75000"
                    value={structAmount}
                    onChange={e => setStructAmount(e.target.value)}
                    className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white font-mono focus:outline-none"
                    required
                  />
                </div>
              </div>

              <div>
                <label className="font-semibold text-neutral-300 block mb-1">Department (Optional)</label>
                <select
                  value={structDeptId}
                  onChange={e => setStructDeptId(e.target.value)}
                  className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white focus:outline-none"
                >
                  <option value="">All Departments</option>
                  {departments?.map(d => (
                    <option key={d.id} value={d.id}>{d.name}</option>
                  ))}
                </select>
              </div>

              <div>
                <label className="font-semibold text-neutral-300 block mb-1">Due Date</label>
                <input
                  type="date"
                  value={structDueDate}
                  onChange={e => setStructDueDate(e.target.value)}
                  className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white focus:outline-none"
                  required
                />
              </div>

              <div>
                <label className="font-semibold text-neutral-300 block mb-1">Description</label>
                <textarea
                  rows={2}
                  value={structDesc}
                  onChange={e => setStructDesc(e.target.value)}
                  className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white focus:outline-none"
                />
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setCreateStructureOpen(false)}
                  className="px-4 py-2 border border-neutral-700 text-neutral-300 rounded-lg hover:bg-neutral-800 transition"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={createStructureMutation.isPending}
                  className="px-4 py-2 bg-[var(--color-accent)] text-black font-semibold rounded-lg hover:opacity-90 transition disabled:opacity-50"
                >
                  {createStructureMutation.isPending ? 'Saving...' : 'Save Structure'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* 4. Bulk Assign Drawer */}
      {bulkAssignOpen && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4 z-50 animate-fade-in">
          <div className="bg-neutral-900 border border-neutral-800 rounded-xl max-w-md w-full p-6 space-y-4 shadow-2xl">
            <div className="flex items-center justify-between border-b border-neutral-800 pb-3">
              <h3 className="text-base font-bold text-white flex items-center gap-2">
                <Layers size={18} className="text-[var(--color-accent)]" /> Bulk Fee Assignment & Invoicing
              </h3>
              <button onClick={() => setBulkAssignOpen(false)} className="text-neutral-400 hover:text-white">
                <X size={18} />
              </button>
            </div>

            <form onSubmit={handleBulkAssign} className="space-y-3.5 text-xs">
              <div>
                <label className="font-semibold text-neutral-300 block mb-1">Select Fee Structure</label>
                <select
                  value={bulkStructId}
                  onChange={e => setBulkStructId(e.target.value)}
                  className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white focus:outline-none"
                  required
                >
                  <option value="">Choose Structure...</option>
                  {feeStructures?.content.map((fs: FeeStructureDTO) => (
                    <option key={fs.id} value={fs.id}>
                      {fs.name} ({formatINR(fs.amount)})
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="font-semibold text-neutral-300 block mb-1">Target Department (Optional)</label>
                <select
                  value={bulkDeptId}
                  onChange={e => setBulkDeptId(e.target.value)}
                  className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white focus:outline-none"
                >
                  <option value="">All Departments</option>
                  {departments?.map(d => (
                    <option key={d.id} value={d.id}>{d.name}</option>
                  ))}
                </select>
              </div>

              <div>
                <label className="font-semibold text-neutral-300 block mb-1">Target Semester (Optional)</label>
                <input
                  type="number"
                  placeholder="e.g. 1"
                  value={bulkSemester}
                  onChange={e => setBulkSemester(e.target.value)}
                  className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white focus:outline-none"
                />
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setBulkAssignOpen(false)}
                  className="px-4 py-2 border border-neutral-700 text-neutral-300 rounded-lg hover:bg-neutral-800 transition"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={bulkAssignMutation.isPending}
                  className="px-4 py-2 bg-[var(--color-accent)] text-black font-semibold rounded-lg hover:opacity-90 transition disabled:opacity-50"
                >
                  {bulkAssignMutation.isPending ? 'Generating Invoices...' : 'Execute Bulk Assignment'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* 5. Grant Scholarship Modal */}
      {grantScholarshipOpen && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4 z-50 animate-fade-in">
          <div className="bg-neutral-900 border border-neutral-800 rounded-xl max-w-md w-full p-6 space-y-4 shadow-2xl">
            <div className="flex items-center justify-between border-b border-neutral-800 pb-3">
              <h3 className="text-base font-bold text-white flex items-center gap-2">
                <Award size={18} className="text-amber-400" /> Award Student Scholarship
              </h3>
              <button onClick={() => setGrantScholarshipOpen(false)} className="text-neutral-400 hover:text-white">
                <X size={18} />
              </button>
            </div>

            <form onSubmit={handleGrantScholarship} className="space-y-3.5 text-xs">
              <div>
                <label className="font-semibold text-neutral-300 block mb-1">Student ID / Enrollment</label>
                <input
                  type="text"
                  placeholder="UUID or Enrollment ID"
                  value={schStudentId}
                  onChange={e => setSchStudentId(e.target.value)}
                  className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white font-mono focus:outline-none"
                  required
                />
              </div>

              <div>
                <label className="font-semibold text-neutral-300 block mb-1">Scholarship Title</label>
                <input
                  type="text"
                  placeholder="e.g. Merit Academic Excellence Grant"
                  value={schName}
                  onChange={e => setSchName(e.target.value)}
                  className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white focus:outline-none"
                  required
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="font-semibold text-neutral-300 block mb-1">Type</label>
                  <select
                    value={schType}
                    onChange={e => setSchType(e.target.value as ScholarshipType)}
                    className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white focus:outline-none"
                  >
                    <option value="MERIT">Merit Based</option>
                    <option value="NEED_BASED">Need Based</option>
                    <option value="SPORTS">Sports</option>
                    <option value="STAFF_WARD">Staff Ward</option>
                    <option value="GOVERNMENT">Government</option>
                  </select>
                </div>
                <div>
                  <label className="font-semibold text-neutral-300 block mb-1">Fixed Amount (INR)</label>
                  <input
                    type="number"
                    step="0.01"
                    placeholder="25000"
                    value={schAmount}
                    onChange={e => setSchAmount(e.target.value)}
                    className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white font-mono focus:outline-none"
                  />
                </div>
              </div>

              <div>
                <label className="font-semibold text-neutral-300 block mb-1">Percentage Concession (%)</label>
                <input
                  type="number"
                  placeholder="e.g. 50 (if no fixed amount)"
                  value={schPercentage}
                  onChange={e => setSchPercentage(e.target.value)}
                  className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white font-mono focus:outline-none"
                />
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setGrantScholarshipOpen(false)}
                  className="px-4 py-2 border border-neutral-700 text-neutral-300 rounded-lg hover:bg-neutral-800 transition"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={grantScholarshipMutation.isPending}
                  className="px-4 py-2 bg-[var(--color-accent)] text-black font-semibold rounded-lg hover:opacity-90 transition disabled:opacity-50"
                >
                  {grantScholarshipMutation.isPending ? 'Granting...' : 'Award Scholarship'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* 6. Apply Waiver Modal */}
      {applyWaiverOpen && (
        <div className="fixed inset-0 bg-black/70 backdrop-blur-sm flex items-center justify-center p-4 z-50 animate-fade-in">
          <div className="bg-neutral-900 border border-neutral-800 rounded-xl max-w-md w-full p-6 space-y-4 shadow-2xl">
            <div className="flex items-center justify-between border-b border-neutral-800 pb-3">
              <h3 className="text-base font-bold text-white flex items-center gap-2">
                <ShieldCheck size={18} className="text-indigo-400" /> Apply Authorized Fee Waiver
              </h3>
              <button onClick={() => setApplyWaiverOpen(false)} className="text-neutral-400 hover:text-white">
                <X size={18} />
              </button>
            </div>

            <form onSubmit={handleApplyWaiver} className="space-y-3.5 text-xs">
              <div>
                <label className="font-semibold text-neutral-300 block mb-1">Fee Assignment ID</label>
                <input
                  type="text"
                  value={waiverAsgId}
                  onChange={e => setWaiverAsgId(e.target.value)}
                  className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white font-mono focus:outline-none"
                  required
                />
              </div>

              <div>
                <label className="font-semibold text-neutral-300 block mb-1">Waiver Amount (INR)</label>
                <input
                  type="number"
                  step="0.01"
                  placeholder="5000"
                  value={waiverAmount}
                  onChange={e => setWaiverAmount(e.target.value)}
                  className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white font-mono focus:outline-none"
                  required
                />
              </div>

              <div>
                <label className="font-semibold text-neutral-300 block mb-1">Justification Reason</label>
                <textarea
                  rows={3}
                  placeholder="Principal approved financial hardship concession"
                  value={waiverReason}
                  onChange={e => setWaiverReason(e.target.value)}
                  className="w-full px-3 py-2 bg-neutral-800 border border-neutral-700 rounded-lg text-white focus:outline-none"
                  required
                />
              </div>

              <div className="flex justify-end gap-3 pt-2">
                <button
                  type="button"
                  onClick={() => setApplyWaiverOpen(false)}
                  className="px-4 py-2 border border-neutral-700 text-neutral-300 rounded-lg hover:bg-neutral-800 transition"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={applyWaiverMutation.isPending}
                  className="px-4 py-2 bg-[var(--color-accent)] text-black font-semibold rounded-lg hover:opacity-90 transition disabled:opacity-50"
                >
                  {applyWaiverMutation.isPending ? 'Applying...' : 'Apply Waiver'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  )
})
