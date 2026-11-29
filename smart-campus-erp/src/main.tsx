/* eslint-disable react-refresh/only-export-components */
import { lazy, Suspense } from 'react'
import { createRoot } from 'react-dom/client'
import { AnimatePresence, motion } from 'framer-motion'
import { AppProvider } from '@/context/AppProvider'
import { useApp } from '@/context/appContext'
import { AuthProvider, NoLoginDemoProvider } from '@/context/AuthProvider'
import { useAuth } from '@/context/authContext'
import { Sidebar } from '@/components/layout/Sidebar'
import { Header } from '@/components/layout/Header'
import { CommandPalette } from '@/components/CommandPalette'
import { IntelligenceDrawer } from '@/components/IntelligenceDrawer'
import { LoginPage } from '@/pages/LoginPage'
import { ChangePasswordPage } from '@/pages/ChangePasswordPage'
import { MfaSetupPage } from '@/pages/MfaSetupPage'

import '@/styles.css'

const DashboardPage = lazy(() => import('@/pages/Dashboard').then(m => ({ default: m.DashboardPage })))
const StudentsPage = lazy(() => import('@/pages/StudentsPage').then(m => ({ default: m.StudentsPage })))
const CopilotPage = lazy(() => import('@/pages/CopilotPage').then(m => ({ default: m.CopilotPage })))
const SimulatorPage = lazy(() => import('@/pages/SimulatorPage').then(m => ({ default: m.SimulatorPage })))
const CampusHubPage = lazy(() => import('@/pages/CampusHubPage').then(m => ({ default: m.CampusHubPage })))
const KnowledgePage = lazy(() => import('@/pages/KnowledgePage').then(m => ({ default: m.KnowledgePage })))
const PredictionsPage = lazy(() => import('@/pages/PredictionsPage').then(m => ({ default: m.PredictionsPage })))
const AnomaliesPage = lazy(() => import('@/pages/PredictionsPage').then(m => ({ default: m.AnomaliesPage })))
const FacultyPage = lazy(() => import('@/pages/FacultyPage').then(m => ({ default: m.FacultyPage })))
const FeesPage = lazy(() => import('@/pages/FeesPage').then(m => ({ default: m.FeesPage })))
const PlacementPage = lazy(() => import('@/pages/PlacementPage').then(m => ({ default: m.PlacementPage })))
const AgentsPage = lazy(() => import('@/pages/OtherPages').then(m => ({ default: m.AgentsPage })))
const AuditLogPage = lazy(() => import('@/pages/OtherPages').then(m => ({ default: m.AuditLogPage })))
const NotificationsPage = lazy(() => import('@/pages/OtherPages').then(m => ({ default: m.NotificationsPage })))
const TimetablePage = lazy(() => import('@/pages/TimetablePage').then(m => ({ default: m.TimetablePage })))
const ExaminationsPage = lazy(() => import('@/pages/ExaminationsPage').then(m => ({ default: m.ExaminationsPage })))
const ResultsPage = lazy(() => import('@/pages/ResultsPage').then(m => ({ default: m.ResultsPage })))
const GenericPage = lazy(() => import('@/pages/OtherPages').then(m => ({ default: m.GenericPage })))
const SettingsPage = lazy(() => import('@/pages/SettingsPage').then(m => ({ default: m.SettingsPage })))
const AttendancePage = lazy(() => import('@/pages/AttendancePage').then(m => ({ default: m.AttendancePage })))
const DocumentsPage = lazy(() => import('@/pages/DocumentsPage').then(m => ({ default: m.DocumentsPage })))
const AdminUsersPage = lazy(() => import('@/pages/AdminUsersPage').then(m => ({ default: m.AdminUsersPage })))

// Scoped Personal Student Portal Views
const StudentDashboard = lazy(() => import('@/components/student/StudentDashboard').then(m => ({ default: m.StudentDashboard })))
const StudentAttendanceView = lazy(() => import('@/components/student/views/StudentAttendanceView').then(m => ({ default: m.StudentAttendanceView })))
const StudentTimetableView = lazy(() => import('@/components/student/views/StudentTimetableView').then(m => ({ default: m.StudentTimetableView })))
const StudentCoursesView = lazy(() => import('@/components/student/views/StudentCoursesView').then(m => ({ default: m.StudentCoursesView })))
const StudentResultsView = lazy(() => import('@/components/student/views/StudentResultsView').then(m => ({ default: m.StudentResultsView })))
const StudentProgressView = lazy(() => import('@/components/student/views/StudentProgressView').then(m => ({ default: m.StudentProgressView })))
const StudentRiskView = lazy(() => import('@/components/student/views/StudentRiskView').then(m => ({ default: m.StudentRiskView })))
const StudentInterventionsView = lazy(() => import('@/components/student/views/StudentInterventionsView').then(m => ({ default: m.StudentInterventionsView })))
const StudentCareerView = lazy(() => import('@/components/student/views/StudentCareerView').then(m => ({ default: m.StudentCareerView })))
const StudentDocumentsView = lazy(() => import('@/components/student/views/StudentDocumentsView').then(m => ({ default: m.StudentDocumentsView })))
const StudentAiAssistantView = lazy(() => import('@/components/student/views/StudentAiAssistantView').then(m => ({ default: m.StudentAiAssistantView })))
const StudentProfileView = lazy(() => import('@/components/student/views/StudentProfileView').then(m => ({ default: m.StudentProfileView })))

function PageLoader() {
  return (
    <div className="flex items-center justify-center h-40">
      <div className="w-5 h-5 rounded-full border-2 border-[var(--color-accent)] border-t-transparent animate-spin" />
    </div>
  )
}

function StudentAccessDenied({ page }: { page: string }) {
  const { navigate } = useApp()
  return (
    <div className="flex flex-col items-center justify-center min-h-[450px] p-6 text-center animate-fade-in">
      <div className="w-16 h-16 rounded-2xl bg-rose-500/10 border border-rose-500/25 flex items-center justify-center text-rose-400 mb-4 shadow-lg shadow-rose-500/10">
        <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
          <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10"/>
          <path d="m14.5 9-5 5"/>
          <path d="m9.5 9 5 5"/>
        </svg>
      </div>
      <h2 className="text-xl font-black text-[var(--color-text)]">Access Restricted: Enterprise RBAC Policy</h2>
      <p className="text-sm text-[var(--color-muted)] max-w-md mt-2 leading-relaxed">
        You are authenticated with the <strong className="text-amber-400">STUDENT</strong> role. Page 
        <span className="font-mono text-rose-400 font-semibold mx-1">"{page}"</span> is reserved for institution-wide administrative or faculty personnel.
      </p>
      <div className="mt-6 flex items-center gap-3">
        <button
          onClick={() => navigate('My Dashboard')}
          className="px-5 py-2.5 rounded-xl bg-[var(--color-accent)] text-white font-semibold text-xs shadow-md shadow-[var(--color-accent)]/20 hover:opacity-95 transition-all"
        >
          Return to My Dashboard
        </button>
      </div>
    </div>
  )
}

function PageRouter() {
  const { page } = useApp()
  const { user } = useAuth()
  const isStudent = user?.role === 'STUDENT'

  if (isStudent) {
    return (
      <Suspense fallback={<PageLoader />}>
        <AnimatePresence mode="wait">
          <motion.div
            key={page}
            initial={{ opacity: 0, y: 6 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: -4 }}
            transition={{ duration: 0.18 }}
          >
            {(page === 'Home' || page === 'My Dashboard') && <StudentDashboard />}
            {page === 'My Attendance' && <StudentAttendanceView />}
            {page === 'My Timetable' && <StudentTimetableView />}
            {page === 'My Courses' && <StudentCoursesView />}
            {page === 'My Results' && <StudentResultsView />}
            {page === 'My Progress' && <StudentProgressView />}
            {page === 'My Risk' && <StudentRiskView />}
            {page === 'My Interventions' && <StudentInterventionsView />}
            {page === 'My Career' && <StudentCareerView />}
            {page === 'My Documents' && <StudentDocumentsView />}
            {page === 'My AI Assistant' && <StudentAiAssistantView />}
            {page === 'My Profile' && <StudentProfileView />}
            {page === 'Settings' && <SettingsPage />}

            {/* Strict Student Security Boundary */}
            {![
              'Home', 'My Dashboard', 'My Attendance', 'My Timetable', 'My Courses',
              'My Results', 'My Progress', 'My Risk', 'My Interventions',
              'My Career', 'My Documents', 'My AI Assistant', 'My Profile', 'Settings'
            ].includes(page) && (
              <StudentAccessDenied page={page} />
            )}
          </motion.div>
        </AnimatePresence>
      </Suspense>
    )
  }

  return (
    <Suspense fallback={<PageLoader />}>
      <AnimatePresence mode="wait">
        <motion.div
          key={page}
          initial={{ opacity: 0, y: 6 }}
          animate={{ opacity: 1, y: 0 }}
          exit={{ opacity: 0, y: -4 }}
          transition={{ duration: 0.18 }}
        >
          {page === 'Home' && <DashboardPage />}
          {page === 'Campus Intelligence' && <DashboardPage />}
          {page === 'Students' && <StudentsPage page="Students" />}
          {page === 'Attendance' && <AttendancePage />}
          {page === 'AI Copilot' && <CopilotPage />}
          {page === 'What-If Simulator' && <SimulatorPage />}
          {page === 'Campus Hub' && <CampusHubPage />}
          {page === 'Knowledge Center' && <KnowledgePage />}
          {page === 'Predictions' && <PredictionsPage />}
          {page === 'Anomalies' && <AnomaliesPage />}
          {page === 'Faculty' && <FacultyPage />}
          {page === 'Fees' && <FeesPage />}
          {page === 'Documents' && <DocumentsPage />}
          {page === 'Placement' && <PlacementPage />}
          {page === 'AI Agents' && <AgentsPage />}
          {page === 'Audit Log' && <AuditLogPage />}
          {page === 'User Management' && <AdminUsersPage />}
          {page === 'Notifications' && <NotificationsPage />}
          {page === 'Timetable' && <TimetablePage />}
          {page === 'Examinations' && <ExaminationsPage />}
          {page === 'Results' && <ResultsPage />}
          {page === 'Settings' && <SettingsPage />}
          {/* Also support student portal views if viewed by authorized staff */}
          {page === 'My Dashboard' && <StudentDashboard />}
          {page === 'My Attendance' && <StudentAttendanceView />}
          {page === 'My Timetable' && <StudentTimetableView />}
          {page === 'My Courses' && <StudentCoursesView />}
          {page === 'My Results' && <StudentResultsView />}
          {page === 'My Progress' && <StudentProgressView />}
          {page === 'My Risk' && <StudentRiskView />}
          {page === 'My Interventions' && <StudentInterventionsView />}
          {page === 'My Career' && <StudentCareerView />}
          {page === 'My Documents' && <StudentDocumentsView />}
          {page === 'My AI Assistant' && <StudentAiAssistantView />}
          {page === 'My Profile' && <StudentProfileView />}
          {!['Home','Campus Intelligence','Students','Attendance','AI Copilot','What-If Simulator','Campus Hub','Knowledge Center','Predictions','Anomalies','Faculty','Fees','Documents','Placement','AI Agents','Audit Log','Notifications','Timetable','Examinations','Results','Settings',
            'User Management', 'My Dashboard', 'My Attendance', 'My Timetable', 'My Courses', 'My Results', 'My Progress', 'My Risk', 'My Interventions', 'My Career', 'My Documents', 'My AI Assistant', 'My Profile'
          ].includes(page) && <GenericPage title={page} />}
        </motion.div>
      </AnimatePresence>
    </Suspense>
  )
}

function AppShell() {
  const { sidebarCollapsed } = useApp()

  return (
    <div className="app-layout">
      <Sidebar />
      <div className={`app-main ${sidebarCollapsed ? 'sidebar-collapsed' : ''}`}>
        <Header />
        <div className="app-content">
          <PageRouter />
        </div>
      </div>
      <IntelligenceDrawer />
      <CommandPalette />
    </div>
  )
}

function AuthenticatedApp() {
  return (
    <AppProvider>
      <AppShell />
    </AppProvider>
  )
}

function App() {
  if (import.meta.env.VITE_NO_LOGIN_DEMO === 'true') {
    return (
      <NoLoginDemoProvider>
        <AuthenticatedApp />
      </NoLoginDemoProvider>
    )
  }

  return (
    <AuthProvider>
      <AuthGate />
    </AuthProvider>
  )
}

function AuthGate() {
  const { isAuthenticated, isLoading, mustChangePassword, requiresMfaSetup } = useAuth()

  if (isLoading) {
    return (
      <div className="login-page">
        <div className="w-8 h-8 rounded-full border-2 border-[var(--color-accent)] border-t-transparent animate-spin" />
      </div>
    )
  }

  if (!isAuthenticated) {
    return <LoginPage />
  }

  if (mustChangePassword) {
    return <ChangePasswordPage />
  }

  if (requiresMfaSetup) {
    return <MfaSetupPage />
  }

  return <AuthenticatedApp />
}

createRoot(document.getElementById('root')!).render(<App />)
