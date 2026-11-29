import { useState, type FormEvent } from 'react'
import { useAuth } from '@/context/authContext'
import {
  ShieldCheck,
  Lock,
  User as UserIcon,
  Eye,
  EyeOff,
  Sparkles,
  ArrowRight,
  Database,
  Cpu,
  GraduationCap,
  AlertCircle,
} from 'lucide-react'

export function LoginPage() {
  const { login, error, clearError } = useAuth()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [mfaCode, setMfaCode] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [submitting, setSubmitting] = useState(false)

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    clearError()
    setSubmitting(true)
    try {
      await login(username, password, mfaCode.trim() || undefined)
    } catch {
      // error is handled in context
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="min-h-screen w-full flex flex-col md:flex-row bg-slate-950 text-slate-100 font-sans selection:bg-indigo-500 selection:text-white">
      {/* LEFT SHOWCASE PANEL (Desktop / Tablet) */}
      <div className="relative hidden md:flex md:w-1/2 lg:w-3/5 flex-col justify-between p-12 bg-gradient-to-br from-slate-950 via-indigo-950/80 to-slate-900 border-r border-slate-800/80 overflow-hidden">
        {/* Ambient Glows */}
        <div className="absolute -top-24 -left-24 w-96 h-96 bg-indigo-600/20 rounded-full blur-3xl pointer-events-none" />
        <div className="absolute -bottom-24 -right-24 w-96 h-96 bg-indigo-500/15 rounded-full blur-3xl pointer-events-none" />

        {/* Top Brand Mark */}
        <div className="relative z-10 flex items-center gap-3">
          <div className="relative flex items-center justify-center w-11 h-11 rounded-2xl bg-gradient-to-tr from-indigo-600 to-indigo-400 shadow-lg shadow-indigo-500/30">
            <GraduationCap className="w-6 h-6 text-white" />
            <div className="absolute inset-0 rounded-2xl border border-white/30 animate-pulse" />
          </div>
          <div>
            <span className="text-xl font-black tracking-tight text-white font-display">CampusOS</span>
            <span className="block text-[11px] font-semibold uppercase tracking-widest text-indigo-300">
              Enterprise University Platform
            </span>
          </div>
        </div>

        {/* Central Vision & Orbit Graphic */}
        <div className="relative z-10 max-w-xl space-y-8 my-auto py-12">
          <div className="space-y-4">
            <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-indigo-500/10 border border-indigo-400/20 text-indigo-300 text-xs font-semibold">
              <Sparkles className="w-3.5 h-3.5 text-indigo-400" />
              <span>Next-Generation Intelligent Campus</span>
            </div>
            <h1 className="text-3xl lg:text-4xl xl:text-5xl font-extrabold tracking-tight text-white font-display leading-tight">
              One unified OS for academics, operations, and student success.
            </h1>
            <p className="text-sm lg:text-base text-slate-300 leading-relaxed">
              Seamlessly orchestrate attendance tracking, examination grading, fee finance, document verification, placement drives, and real-time AI assistant workflows.
            </p>
          </div>

          {/* Micro Telemetry Pills */}
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 pt-2">
            <div className="p-3.5 rounded-xl bg-slate-900/80 border border-slate-800/80 backdrop-blur-xs flex items-center gap-2.5">
              <Database className="w-4 h-4 text-emerald-400 shrink-0" />
              <div>
                <span className="block text-[11px] font-bold text-white">Institutional records</span>
                <span className="text-[10px] text-slate-400">Managed by the campus API</span>
              </div>
            </div>

            <div className="p-3.5 rounded-xl bg-slate-900/80 border border-slate-800/80 backdrop-blur-xs flex items-center gap-2.5">
              <ShieldCheck className="w-4 h-4 text-indigo-400 shrink-0" />
              <div>
                <span className="block text-[11px] font-bold text-white">Role-aware access</span>
                <span className="text-[10px] text-slate-400">Sign in with your campus account</span>
              </div>
            </div>

            <div className="p-3.5 rounded-xl bg-slate-900/80 border border-slate-800/80 backdrop-blur-xs flex items-center gap-2.5">
              <Cpu className="w-4 h-4 text-amber-400 shrink-0" />
              <div>
                <span className="block text-[11px] font-bold text-white">Academic workflows</span>
                <span className="text-[10px] text-slate-400">Attendance, results, and placements</span>
              </div>
            </div>
          </div>
        </div>

        {/* Footer info */}
        <div className="relative z-10 flex items-center justify-between text-xs text-slate-400 border-t border-slate-800/60 pt-6">
          <span>CampusOS | University operations</span>
          <span>Institution-provisioned accounts</span>
        </div>
      </div>

      {/* RIGHT AUTH FORM */}
      <div className="flex-1 flex flex-col justify-center items-center p-6 sm:p-12 lg:p-16 relative">
        <div className="w-full max-w-md space-y-8 animate-fade-in">
          {/* Mobile Header */}
          <div className="md:hidden flex items-center gap-3 pb-2">
            <div className="flex items-center justify-center w-10 h-10 rounded-xl bg-indigo-600 shadow-md">
              <GraduationCap className="w-5 h-5 text-white" />
            </div>
            <div>
              <span className="text-xl font-bold text-white">CampusOS</span>
              <span className="block text-[11px] text-indigo-400">University Management</span>
            </div>
          </div>

          <div className="space-y-2">
            <h2 className="text-2xl sm:text-3xl font-extrabold tracking-tight text-white font-display">
              Sign in to your account
            </h2>
            <p className="text-xs sm:text-sm text-slate-400">
              Sign in with the account provided by your campus administrator.
            </p>
          </div>

          {/* Error Banner */}
          {error && (
            <div className="p-3.5 rounded-xl bg-rose-500/10 border border-rose-500/30 flex items-center gap-2.5 text-rose-300 text-xs animate-shake">
              <AlertCircle className="w-4 h-4 text-rose-400 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          {/* Login Form */}
          <form onSubmit={handleSubmit} className="space-y-5">
            <div className="space-y-1.5">
              <label htmlFor="username" className="text-xs font-semibold text-slate-300 block">
                Username / Enrollment ID
              </label>
              <div className="relative">
                <UserIcon className="w-4 h-4 text-slate-500 absolute left-3.5 top-3.5" />
                <input
                  id="username"
                  type="text"
                  value={username}
                  onChange={e => setUsername(e.target.value)}
                  placeholder="e.g. admin or STU-0001"
                  required
                  autoComplete="username"
                  className="w-full pl-10 pr-4 py-2.5 text-sm bg-slate-900/90 border border-slate-800 rounded-xl text-white placeholder-slate-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-500 focus:border-transparent transition"
                />
              </div>
            </div>

            <div className="space-y-1.5">
              <label htmlFor="mfaCode" className="text-xs font-semibold text-slate-300 block">Authenticator code <span className="font-normal text-slate-500">(administrators)</span></label>
              <input id="mfaCode" type="text" inputMode="numeric" autoComplete="one-time-code" maxLength={32} value={mfaCode} onChange={event => setMfaCode(event.target.value)} placeholder="6-digit code or recovery code" className="w-full px-4 py-2.5 text-sm bg-slate-900/90 border border-slate-800 rounded-xl text-white placeholder-slate-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-500 focus:border-transparent transition" />
            </div>

            <div className="space-y-1.5">
              <div className="flex items-center justify-between">
                <label htmlFor="password" className="text-xs font-semibold text-slate-300 block">
                  Password
                </label>
              </div>
              <div className="relative">
                <Lock className="w-4 h-4 text-slate-500 absolute left-3.5 top-3.5" />
                <input
                  id="password"
                  type={showPassword ? 'text' : 'password'}
                  value={password}
                  onChange={e => setPassword(e.target.value)}
                  placeholder="••••••••"
                  required
                  autoComplete="current-password"
                  className="w-full pl-10 pr-11 py-2.5 text-sm bg-slate-900/90 border border-slate-800 rounded-xl text-white placeholder-slate-500 focus:outline-hidden focus:ring-2 focus:ring-indigo-500 focus:border-transparent transition"
                />
                <button
                  type="button"
                  onClick={() => setShowPassword(!showPassword)}
                  className="absolute right-3.5 top-3 text-slate-500 hover:text-slate-300 transition"
                  title={showPassword ? 'Hide password' : 'Show password'}
                >
                  {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                </button>
              </div>
            </div>

            <button
              type="submit"
              disabled={submitting}
              className="w-full py-3 bg-gradient-to-r from-indigo-600 to-indigo-500 hover:from-indigo-500 hover:to-indigo-600 text-white font-bold text-sm rounded-xl transition shadow-lg shadow-indigo-600/30 flex items-center justify-center gap-2 group disabled:opacity-50"
            >
              {submitting ? (
                <div className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />
              ) : (
                <>
                  <span>Sign In to Workspace</span>
                  <ArrowRight className="w-4 h-4 group-hover:translate-x-0.5 transition" />
                </>
              )}
            </button>
          </form>

          <p className="text-center text-[11px] text-slate-500">
            Need a password reset? Contact your campus administrator.
          </p>

          {/* Secure Institutional Security Notice */}
          <div className="pt-4 border-t border-slate-800/80 text-center">
            <p className="text-[11px] text-slate-500">
              Contact campus IT for account provisioning or sign-in issues.
            </p>
          </div>
        </div>
      </div>
    </div>
  )
}
