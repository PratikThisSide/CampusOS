import { useState, type FormEvent } from 'react'
import { AlertCircle, Eye, EyeOff, GraduationCap } from 'lucide-react'
import { useAuth } from '@/context/authContext'

const fieldClass =
  'mt-2 w-full rounded-xl border border-slate-700 bg-slate-950 px-4 py-3 text-sm text-white focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-indigo-400'

export function LoginPage() {
  const { login, error, clearError } = useAuth()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [mfaCode, setMfaCode] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [submitting, setSubmitting] = useState(false)

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault()
    clearError()
    setSubmitting(true)
    try {
      await login(username, password, mfaCode.trim() || undefined)
    } catch {
      // The auth provider supplies the error message.
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <main className="grid min-h-screen place-items-center bg-slate-950 px-5 py-8 text-slate-100 sm:px-8">
      <div className="grid w-full max-w-5xl overflow-hidden rounded-3xl border border-slate-800 bg-slate-900 shadow-2xl lg:grid-cols-[0.9fr_1fr]">
        <section aria-label="About CampusOS" className="flex flex-col justify-between gap-8 bg-indigo-950 px-7 py-8 sm:px-10 lg:p-12">
          <div className="flex items-center gap-3">
            <div className="grid size-11 place-items-center rounded-2xl bg-indigo-500 text-white">
              <GraduationCap aria-hidden="true" size={24} />
            </div>
            <span className="text-xl font-bold tracking-tight">CampusOS</span>
          </div>
          <div className="hidden max-w-sm lg:block">
            <p className="text-4xl font-semibold leading-tight tracking-tight text-white">Your campus, in one place.</p>
            <p className="mt-4 text-base leading-7 text-indigo-200">
              Access attendance, results, timetables, and campus services with your college account.
            </p>
          </div>
        </section>

        <section aria-labelledby="sign-in-heading" className="px-7 py-8 sm:p-10 lg:p-12">
          <h1 id="sign-in-heading" className="text-3xl font-semibold tracking-tight text-white">Sign in</h1>
          <p className="mt-2 text-sm leading-6 text-slate-300">Use the account provided by your college.</p>

          {error && (
            <div role="alert" className="mt-6 flex items-start gap-2 rounded-xl border border-rose-400/40 bg-rose-950/60 p-3 text-sm text-rose-200">
              <AlertCircle aria-hidden="true" className="mt-0.5 size-4 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          <form onSubmit={handleSubmit} className="mt-7 space-y-5">
            <div>
              <label htmlFor="username" className="text-sm font-medium">Username / Enrollment ID</label>
              <input id="username" value={username} onChange={event => setUsername(event.target.value)}
                required autoComplete="username" autoCapitalize="none" className={fieldClass} />
            </div>

            <div>
              <label htmlFor="password" className="text-sm font-medium">Password</label>
              <div className="relative">
                <input id="password" type={showPassword ? 'text' : 'password'} value={password}
                  onChange={event => setPassword(event.target.value)} required autoComplete="current-password"
                  className={fieldClass + ' pr-12'} />
                <button type="button" onClick={() => setShowPassword(value => !value)}
                  aria-label={showPassword ? 'Hide password' : 'Show password'}
                  className="absolute bottom-1 right-1 grid size-10 place-items-center rounded-lg text-slate-300 hover:bg-slate-800 focus-visible:outline-2 focus-visible:outline-indigo-400">
                  {showPassword ? <EyeOff aria-hidden="true" size={18} /> : <Eye aria-hidden="true" size={18} />}
                </button>
              </div>
            </div>

            <div>
              <label htmlFor="mfaCode" className="text-sm font-medium">Authenticator or recovery code</label>
              <input id="mfaCode" value={mfaCode} onChange={event => setMfaCode(event.target.value)}
                autoComplete="one-time-code" autoCapitalize="none" maxLength={32}
                aria-describedby="mfa-hint" className={fieldClass} />
              <p id="mfa-hint" className="mt-2 text-xs text-slate-400">Enter a code if your account requires MFA.</p>
            </div>

            <button type="submit" disabled={submitting}
              className="w-full rounded-xl bg-indigo-500 px-4 py-3 text-sm font-semibold text-white hover:bg-indigo-600 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-indigo-400 disabled:opacity-60">
              {submitting ? 'Signing in…' : 'Sign in'}
            </button>
          </form>

          <p className="mt-6 text-sm text-slate-400">Need help signing in? Contact your campus administrator.</p>
        </section>
      </div>
    </main>
  )
}
