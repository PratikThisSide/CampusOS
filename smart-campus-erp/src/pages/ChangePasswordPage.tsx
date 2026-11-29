import { useState, type FormEvent } from 'react'
import { KeyRound, ShieldCheck } from 'lucide-react'
import { useAuth } from '@/context/authContext'

export function ChangePasswordPage() {
  const { user, changePassword, logout } = useAuth()
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [saving, setSaving] = useState(false)

  const submit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setError(null)
    if (newPassword !== confirmPassword) {
      setError('The new passwords do not match.')
      return
    }
    setSaving(true)
    try {
      await changePassword(currentPassword, newPassword)
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Unable to change password.')
    } finally {
      setSaving(false)
    }
  }

  return (
    <main className="min-h-screen flex items-center justify-center bg-[var(--color-bg)] px-4 py-10">
      <section className="w-full max-w-md rounded-2xl border border-[var(--color-border)] bg-[var(--color-surface)] p-7 shadow-xl">
        <div className="mb-6 flex h-12 w-12 items-center justify-center rounded-xl bg-[var(--color-accent-soft)] text-[var(--color-accent)]">
          <KeyRound aria-hidden="true" />
        </div>
        <h1 className="text-2xl font-bold text-[var(--color-text)]">Set a new password</h1>
        <p className="mt-2 text-sm text-[var(--color-muted)]">
          Welcome, {user?.username}. Your temporary password must be replaced before you can continue.
        </p>
        <p className="mt-4 flex gap-2 text-xs text-[var(--color-muted)]">
          <ShieldCheck className="h-4 w-4 shrink-0 text-[var(--color-green)]" aria-hidden="true" />
          Use at least 12 characters with uppercase, lowercase, a number, and a symbol.
        </p>
        {error && <p role="alert" className="mt-4 rounded-lg bg-red-500/10 p-3 text-sm text-red-600">{error}</p>}
        <form onSubmit={submit} className="mt-6 space-y-4">
          <label className="block text-sm font-medium text-[var(--color-text)]">
            Temporary password
            <input required autoComplete="current-password" type="password" value={currentPassword} onChange={event => setCurrentPassword(event.target.value)} className="mt-1 w-full rounded-lg border border-[var(--color-border)] bg-[var(--color-bg)] px-3 py-2.5" />
          </label>
          <label className="block text-sm font-medium text-[var(--color-text)]">
            New password
            <input required minLength={12} autoComplete="new-password" type="password" value={newPassword} onChange={event => setNewPassword(event.target.value)} className="mt-1 w-full rounded-lg border border-[var(--color-border)] bg-[var(--color-bg)] px-3 py-2.5" />
          </label>
          <label className="block text-sm font-medium text-[var(--color-text)]">
            Confirm new password
            <input required minLength={12} autoComplete="new-password" type="password" value={confirmPassword} onChange={event => setConfirmPassword(event.target.value)} className="mt-1 w-full rounded-lg border border-[var(--color-border)] bg-[var(--color-bg)] px-3 py-2.5" />
          </label>
          <button type="submit" disabled={saving} className="w-full rounded-lg bg-[var(--color-accent)] px-4 py-3 font-semibold text-white disabled:opacity-60">
            {saving ? 'Updating…' : 'Update password'}
          </button>
        </form>
        <button type="button" onClick={logout} className="mt-4 w-full py-2 text-sm text-[var(--color-muted)] hover:text-[var(--color-text)]">
          Sign out
        </button>
      </section>
    </main>
  )
}
