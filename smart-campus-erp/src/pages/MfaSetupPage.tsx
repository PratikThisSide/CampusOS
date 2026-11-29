import { useEffect, useState } from 'react'
import { AlertCircle, Check, Copy, KeyRound, LoaderCircle, ShieldCheck } from 'lucide-react'
import { api } from '@/api/client'
import { useAuth } from '@/context/authContext'

export function MfaSetupPage() {
  const { user, completeMfaSetup, logout } = useAuth()
  const [secret, setSecret] = useState('')
  const [otpauthUrl, setOtpauthUrl] = useState('')
  const [code, setCode] = useState('')
  const [recoveryCodes, setRecoveryCodes] = useState<string[]>([])
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [copied, setCopied] = useState(false)

  useEffect(() => {
    let active = true
    api.setupAdminMfa().then(result => {
      if (active) { setSecret(result.secret); setOtpauthUrl(result.otpauthUrl) }
    }).catch(cause => {
      if (active) setError(cause instanceof Error ? cause.message : 'Could not begin MFA setup.')
    }).finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [])

  const confirm = async (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setSaving(true)
    setError(null)
    try {
      const result = await api.confirmAdminMfa(code.trim())
      setRecoveryCodes(result.recoveryCodes)
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Authenticator code was not accepted.')
    } finally {
      setSaving(false)
    }
  }

  const copyRecoveryCodes = async () => {
    try {
      await navigator.clipboard.writeText(recoveryCodes.join('\n'))
      setCopied(true)
      window.setTimeout(() => setCopied(false), 1500)
    } catch { setError('Clipboard access is unavailable. Select and copy the codes manually.') }
  }

  return (
    <main className="login-page grid min-h-screen place-items-center p-5">
      <section className="w-full max-w-xl rounded-2xl border border-[var(--color-border)] bg-[var(--color-surface)] p-6 shadow-xl sm:p-8">
        <div className="mb-5 flex h-12 w-12 items-center justify-center rounded-xl bg-[var(--color-accent-soft)] text-[var(--color-accent)]"><ShieldCheck aria-hidden="true" /></div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Secure your administrator account</h1>
        <p className="mt-2 text-sm text-[var(--color-muted)]">Welcome, {user?.username}. Set up an authenticator app to continue to the workspace.</p>
        {error && <p role="alert" className="mt-4 flex items-center gap-2 rounded-lg bg-red-500/10 p-3 text-sm text-red-600"><AlertCircle size={16} />{error}</p>}

        {recoveryCodes.length === 0 ? (
          <>
            <div className="mt-6 rounded-xl border border-[var(--color-border)] bg-[var(--color-surface-2)] p-4">
              <h2 className="font-semibold text-[var(--color-text)]">1. Add the authenticator</h2>
              <p className="mt-1 text-sm text-[var(--color-muted)]">Use an authenticator app to scan the setup link or enter this key manually.</p>
              {loading ? <LoaderCircle className="mt-4 animate-spin text-[var(--color-accent)]" /> : <>
                {otpauthUrl && <a href={otpauthUrl} className="mt-3 inline-flex items-center gap-2 text-sm font-semibold text-[var(--color-accent)]"><KeyRound size={15} />Open authenticator app</a>}
                <code className="mt-3 block break-all rounded-lg bg-black/10 p-3 font-mono text-sm text-[var(--color-text)]">{secret || 'MFA setup unavailable'}</code>
              </>}
            </div>
            <form onSubmit={confirm} className="mt-5 space-y-3">
              <label className="block text-sm font-medium text-[var(--color-text)]">2. Enter the 6-digit code from your app
                <input required inputMode="numeric" autoComplete="one-time-code" pattern="[0-9]{6}" maxLength={6} value={code} onChange={event => setCode(event.target.value)} className="mt-1 w-full rounded-lg border border-[var(--color-border)] bg-[var(--color-bg)] px-3 py-2.5 font-mono tracking-[0.3em]" />
              </label>
              <button type="submit" disabled={loading || saving || !secret} className="w-full rounded-lg bg-[var(--color-accent)] px-4 py-3 font-semibold text-white disabled:opacity-60">{saving ? 'Verifying…' : 'Verify and enable MFA'}</button>
            </form>
          </>
        ) : (
          <div className="mt-6 space-y-4">
            <div className="rounded-xl border border-emerald-500/30 bg-emerald-500/10 p-4 text-sm text-emerald-700">Authenticator MFA is enabled. Save these one-time recovery codes somewhere secure; each code works once.</div>
            <div className="grid grid-cols-2 gap-2 rounded-xl bg-[var(--color-surface-2)] p-4 font-mono text-sm">{recoveryCodes.map(recovery => <code key={recovery}>{recovery}</code>)}</div>
            <div className="flex flex-wrap gap-3">
              <button type="button" onClick={() => void copyRecoveryCodes()} className="btn btn-secondary">{copied ? <Check size={15} /> : <Copy size={15} />}{copied ? 'Copied' : 'Copy recovery codes'}</button>
              <button type="button" onClick={completeMfaSetup} className="btn btn-primary">I saved the codes</button>
            </div>
          </div>
        )}
        <button type="button" onClick={() => void logout()} className="mt-6 w-full py-2 text-sm text-[var(--color-muted)] hover:text-[var(--color-text)]">Sign out</button>
      </section>
    </main>
  )
}
