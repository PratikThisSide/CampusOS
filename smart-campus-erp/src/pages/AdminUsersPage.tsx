import { useCallback, useEffect, useState } from 'react'
import { AlertCircle, Check, Copy, Download, KeyRound, LoaderCircle, Plus, RefreshCw, Shield, Upload, UserRoundCog } from 'lucide-react'
import { api, type AdminUserCreatedDTO, type AdminUserDTO, type BulkImportResultDTO } from '@/api/client'
import { useAuth } from '@/context/authContext'

const roles: AdminUserDTO['role'][] = ['STUDENT', 'FACULTY', 'HOD', 'ADMIN', 'PRINCIPAL']
const inputClass = 'h-10 w-full rounded-lg border border-[var(--color-border)] bg-[var(--color-surface)] px-3 text-sm text-[var(--color-text)] outline-none focus:border-[var(--color-accent)]'

export function AdminUsersPage() {
  const { user } = useAuth()
  const [users, setUsers] = useState<AdminUserDTO[]>([])
  const [loading, setLoading] = useState(true)
  const [workingId, setWorkingId] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [created, setCreated] = useState<AdminUserCreatedDTO | null>(null)
  const [resetPassword, setResetPassword] = useState<{ username: string; temporaryPassword: string } | null>(null)
  const [copied, setCopied] = useState(false)
  const [bulkFile, setBulkFile] = useState<File | null>(null)
  const [bulkResult, setBulkResult] = useState<BulkImportResultDTO | null>(null)
  const [bulkWorking, setBulkWorking] = useState(false)
  const [form, setForm] = useState({ username: '', email: '', role: 'STUDENT' as AdminUserDTO['role'], profileId: '' })

  const loadUsers = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      setUsers(await api.listAdminUsers())
    } catch (cause) {
      setError(cause instanceof Error ? cause.message : 'Could not load accounts.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => { void loadUsers() }, [loadUsers])

  const submitCreate = async (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault()
    setWorkingId('create')
    setError(null)
    setCreated(null)
    setResetPassword(null)
    try {
      const payload: { username: string; email: string; role: AdminUserDTO['role']; studentId?: string; facultyId?: string } = {
        username: form.username.trim(), email: form.email.trim(), role: form.role,
      }
      if (form.role === 'STUDENT') payload.studentId = form.profileId.trim()
      if (form.role === 'FACULTY' || form.role === 'HOD') payload.facultyId = form.profileId.trim()
      const result = await api.createAdminUser(payload)
      setCreated(result)
      setForm({ username: '', email: '', role: 'STUDENT', profileId: '' })
      await loadUsers()
    } catch (cause) {
      setError(cause && typeof cause === 'object' && 'message' in cause ? String(cause.message) : 'Could not create account.')
    } finally {
      setWorkingId(null)
    }
  }

  const toggleEnabled = async (account: AdminUserDTO) => {
    setWorkingId(account.id)
    setError(null)
    try {
      await api.setAdminUserEnabled(account.id, !account.enabled)
      await loadUsers()
    } catch (cause) {
      setError(cause && typeof cause === 'object' && 'message' in cause ? String(cause.message) : 'Could not update account.')
    } finally {
      setWorkingId(null)
    }
  }

  const issueReset = async (account: AdminUserDTO) => {
    setWorkingId(account.id)
    setError(null)
    setCreated(null)
    setResetPassword(null)
    try {
      const result = await api.resetAdminUserPassword(account.id)
      setResetPassword({ username: account.username, temporaryPassword: result.temporaryPassword })
      await loadUsers()
    } catch (cause) {
      setError(cause && typeof cause === 'object' && 'message' in cause ? String(cause.message) : 'Could not reset password.')
    } finally {
      setWorkingId(null)
    }
  }

  const changeRole = async (account: AdminUserDTO, role: AdminUserDTO['role']) => {
    if (role === account.role || account.username === user?.username) return
    setWorkingId(account.id)
    setError(null)
    try {
      await api.changeAdminUserRole(account.id, role)
      await loadUsers()
    } catch (cause) {
      setError(cause && typeof cause === 'object' && 'message' in cause ? String(cause.message) : 'Could not change role.')
    } finally {
      setWorkingId(null)
    }
  }

  const copyTemporaryPassword = async (value: string) => {
    try {
      await navigator.clipboard.writeText(value)
      setCopied(true)
      window.setTimeout(() => setCopied(false), 1500)
    } catch {
      setError('Clipboard access is unavailable. Select and copy the temporary password manually.')
    }
  }

  const downloadTemplate = async () => {
    try {
      const blob = await api.downloadAdminUsersTemplate()
      const url = URL.createObjectURL(blob)
      const anchor = document.createElement('a')
      anchor.href = url
      anchor.download = 'campusos-users-template.csv'
      anchor.click()
      URL.revokeObjectURL(url)
    } catch {
      setError('Could not download the account template.')
    }
  }

  const previewBulkImport = async () => {
    if (!bulkFile) return
    setBulkWorking(true)
    setError(null)
    setBulkResult(null)
    try {
      setBulkResult(await api.bulkImportUsers(bulkFile, true))
    } catch (cause) {
      setError(cause && typeof cause === 'object' && 'message' in cause ? String(cause.message) : 'Could not validate the import file.')
    } finally {
      setBulkWorking(false)
    }
  }

  const commitBulkImport = async () => {
    if (!bulkFile || !bulkResult || bulkResult.invalidCount > 0) return
    setBulkWorking(true)
    setError(null)
    try {
      const result = await api.bulkImportUsers(bulkFile, false)
      setBulkResult(result)
      await loadUsers()
    } catch (cause) {
      setError(cause && typeof cause === 'object' && 'message' in cause ? String(cause.message) : 'Import failed; no accounts were created.')
    } finally {
      setBulkWorking(false)
    }
  }

  const profileRole = form.role === 'STUDENT' || form.role === 'FACULTY' || form.role === 'HOD'

  return (
    <div className="animate-fade-in space-y-5">
      <div className="page-hero flex items-start justify-between gap-4 flex-wrap">
        <div>
          <div className="eyebrow">IDENTITY & ACCESS</div>
          <h1>User Management</h1>
          <p>Create institutional accounts and manage access. Temporary passwords appear once and require a change at first sign-in.</p>
        </div>
        <button type="button" onClick={() => void loadUsers()} className="btn btn-secondary" disabled={loading}>
          <RefreshCw size={15} className={loading ? 'animate-spin' : ''} /> Refresh
        </button>
      </div>

      {error && <div role="alert" className="flex items-center gap-2 rounded-lg border border-red-500/30 bg-red-500/10 p-3 text-sm text-red-400"><AlertCircle size={16} />{error}</div>}

      {(created || resetPassword) && (
        <section className="rounded-xl border border-amber-500/30 bg-amber-500/10 p-4" aria-live="polite">
          <div className="flex items-start justify-between gap-3">
            <div>
              <div className="flex items-center gap-2 font-semibold text-amber-300"><KeyRound size={16} />Temporary password — save it now</div>
              <p className="mt-1 text-xs text-[var(--color-muted)]">Share this securely with the account holder. It will not be shown again.</p>
              <code className="mt-3 block select-all rounded-md bg-black/20 px-3 py-2 font-mono text-sm text-[var(--color-text)]">
                {created?.temporaryPassword ?? resetPassword?.temporaryPassword}
              </code>
              <div className="mt-1 text-xs text-[var(--color-muted)]">Account: {created?.username ?? resetPassword?.username}</div>
            </div>
            <button type="button" className="btn btn-secondary shrink-0" onClick={() => void copyTemporaryPassword(created?.temporaryPassword ?? resetPassword!.temporaryPassword)}>
              {copied ? <Check size={15} /> : <Copy size={15} />}{copied ? 'Copied' : 'Copy'}
            </button>
          </div>
        </section>
      )}

      {bulkResult?.createdUsers.length ? (
        <section className="rounded-xl border border-amber-500/30 bg-amber-500/10 p-4" aria-live="polite">
          <div className="font-semibold text-amber-300">Temporary passwords — save these now</div>
          <p className="mt-1 text-xs text-[var(--color-muted)]">Each password is shown once. Share them securely with the account holders.</p>
          <div className="mt-3 space-y-2">{bulkResult.createdUsers.map(account => <div key={account.id} className="grid gap-2 rounded-lg bg-black/20 p-3 md:grid-cols-[1fr_auto]">
            <div><div className="text-xs font-semibold">{account.username} · {account.email}</div><code className="mt-1 block select-all font-mono text-sm">{account.temporaryPassword}</code></div>
            <button type="button" className="btn btn-secondary h-8 self-center text-xs" onClick={() => void copyTemporaryPassword(account.temporaryPassword)}>{copied ? <Check size={14} /> : <Copy size={14} />} Copy</button>
          </div>)}</div>
        </section>
      ) : null}

      <section className="rounded-xl border border-[var(--color-border)] bg-[var(--color-surface)] p-5">
        <div className="mb-4 flex items-center gap-2"><Plus size={17} className="text-[var(--color-accent)]" /><h2 className="text-base font-bold">Create account</h2></div>
        <form onSubmit={submitCreate} className="grid gap-3 md:grid-cols-2 xl:grid-cols-5">
          <label className="space-y-1 text-xs text-[var(--color-muted)]">Username
            <input className={inputClass} required minLength={3} maxLength={50} pattern="[A-Za-z0-9._-]+" value={form.username} onChange={event => setForm({ ...form, username: event.target.value })} />
          </label>
          <label className="space-y-1 text-xs text-[var(--color-muted)]">Email
            <input className={inputClass} type="email" required value={form.email} onChange={event => setForm({ ...form, email: event.target.value })} />
          </label>
          <label className="space-y-1 text-xs text-[var(--color-muted)]">Role
            <select className={inputClass} value={form.role} onChange={event => setForm({ ...form, role: event.target.value as AdminUserDTO['role'], profileId: '' })}>
              {roles.map(role => <option key={role} value={role}>{role.replace('_', ' ')}</option>)}
            </select>
          </label>
          {profileRole && <label className="space-y-1 text-xs text-[var(--color-muted)]">Linked profile UUID
            <input className={inputClass} required value={form.profileId} onChange={event => setForm({ ...form, profileId: event.target.value })} placeholder="Student or faculty record ID" />
          </label>}
          <div className="flex items-end"><button type="submit" className="btn btn-primary w-full" disabled={workingId === 'create'}>
            {workingId === 'create' ? <LoaderCircle size={15} className="animate-spin" /> : <UserRoundCog size={15} />} Create account
          </button></div>
        </form>
      </section>

      <section className="rounded-xl border border-[var(--color-border)] bg-[var(--color-surface)] p-5">
        <div className="flex flex-wrap items-start justify-between gap-3">
          <div><div className="flex items-center gap-2"><Upload size={17} className="text-[var(--color-accent)]" /><h2 className="text-base font-bold">Bulk account import</h2></div>
            <p className="mt-1 text-xs text-[var(--color-muted)]">Preview row validation first. The import commits all rows together or none of them.</p></div>
          <button type="button" onClick={() => void downloadTemplate()} className="btn btn-secondary"><Download size={15} /> CSV template</button>
        </div>
        <div className="mt-4 flex flex-wrap items-center gap-3">
          <input aria-label="Choose account import file" type="file" accept=".csv,.xlsx,text/csv,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" className="max-w-full text-xs text-[var(--color-muted)] file:mr-3 file:rounded-md file:border-0 file:bg-[var(--color-surface-2)] file:px-3 file:py-2 file:text-[var(--color-text)]"
            onChange={event => { setBulkFile(event.target.files?.[0] ?? null); setBulkResult(null) }} />
          <button type="button" className="btn btn-secondary" disabled={!bulkFile || bulkWorking} onClick={() => void previewBulkImport()}>
            {bulkWorking ? <LoaderCircle size={15} className="animate-spin" /> : <Check size={15} />} Validate file
          </button>
          {bulkResult?.dryRun && bulkResult.invalidCount === 0 && <button type="button" className="btn btn-primary" disabled={bulkWorking} onClick={() => void commitBulkImport()}>
            {bulkWorking ? <LoaderCircle size={15} className="animate-spin" /> : <UserRoundCog size={15} />} Create {bulkResult.validCount} accounts
          </button>}
        </div>
        {bulkResult && <div className="mt-4 overflow-x-auto rounded-lg border border-[var(--color-border)]">
          <div className="border-b border-[var(--color-border)] bg-[var(--color-surface-2)] px-3 py-2 text-xs">
            {bulkResult.dryRun ? 'Preview' : `Created ${bulkResult.createdCount} accounts`} · {bulkResult.validCount} valid · {bulkResult.invalidCount} invalid
          </div>
          <table className="w-full min-w-[620px] text-left text-xs"><thead><tr className="text-[var(--color-muted)]"><th className="p-2">Row</th><th className="p-2">Username</th><th className="p-2">Email</th><th className="p-2">Role</th><th className="p-2">Validation</th></tr></thead>
            <tbody>{bulkResult.rows.map(row => <tr key={`${row.rowNumber}-${row.username}`} className="border-t border-[var(--color-border)]"><td className="p-2">{row.rowNumber}</td><td className="p-2">{row.username || '—'}</td><td className="p-2">{row.email || '—'}</td><td className="p-2">{row.role || '—'}</td><td className={`p-2 ${row.valid ? 'text-emerald-400' : 'text-red-400'}`}>{row.valid ? 'Valid' : row.errors.join('; ')}</td></tr>)}</tbody>
          </table>
        </div>}
      </section>

      <section className="overflow-hidden rounded-xl border border-[var(--color-border)] bg-[var(--color-surface)]">
        <div className="flex items-center justify-between border-b border-[var(--color-border)] p-4">
          <div><h2 className="font-bold">Accounts</h2><p className="text-xs text-[var(--color-muted)]">{users.length} account{users.length === 1 ? '' : 's'}</p></div>
          <Shield size={18} className="text-[var(--color-accent)]" />
        </div>
        {loading ? <div className="grid place-items-center p-10"><LoaderCircle className="animate-spin text-[var(--color-accent)]" /></div> : users.length === 0 ? <div className="p-8 text-center text-sm text-[var(--color-muted)]">No accounts found.</div> : (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[760px] text-left text-sm">
              <thead className="bg-[var(--color-surface-2)] text-xs uppercase text-[var(--color-muted)]"><tr><th className="p-3">Account</th><th className="p-3">Role</th><th className="p-3">Status</th><th className="p-3">Password</th><th className="p-3 text-right">Actions</th></tr></thead>
              <tbody>
                {users.map(account => <tr key={account.id} className="border-t border-[var(--color-border)]">
                  <td className="p-3"><div className="font-semibold">{account.username}</div><div className="text-xs text-[var(--color-muted)]">{account.email}</div></td>
                  <td className="p-3"><select className="select-styled h-8" aria-label={`Role for ${account.username}`} value={account.role} disabled={account.username === user?.username || workingId === account.id} onChange={event => void changeRole(account, event.target.value as AdminUserDTO['role'])}>{roles.map(role => <option key={role} value={role}>{role}</option>)}</select></td>
                  <td className="p-3"><span className={`rounded-full px-2 py-1 text-xs ${account.enabled ? 'bg-emerald-500/10 text-emerald-400' : 'bg-red-500/10 text-red-400'}`}>{account.enabled ? 'Enabled' : 'Disabled'}</span></td>
                  <td className="p-3 text-xs">{account.mustChangePassword ? <span className="text-amber-400">Change required</span> : <span className="text-[var(--color-muted)]">Current</span>}</td>
                  <td className="p-3"><div className="flex justify-end gap-2">
                    <button type="button" className="btn btn-secondary h-8 px-2 text-xs" disabled={workingId === account.id || account.username === user?.username} onClick={() => void issueReset(account)}>{workingId === account.id ? <LoaderCircle size={13} className="animate-spin" /> : <KeyRound size={13} />} Reset</button>
                    <button type="button" className="btn btn-secondary h-8 px-2 text-xs" disabled={workingId === account.id || account.username === user?.username} onClick={() => void toggleEnabled(account)}>{account.enabled ? 'Disable' : 'Enable'}</button>
                  </div></td>
                </tr>)}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  )
}
