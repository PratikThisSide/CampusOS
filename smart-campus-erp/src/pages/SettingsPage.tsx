import { memo, useState, useEffect } from 'react'
import {
  Sun, Moon, Monitor, Shield, Bell, Palette, Globe, Database, Bot,
  UserCheck, CheckCircle2, ArrowRight, Save, Loader2
} from 'lucide-react'
import { useApp } from '@/context/appContext'
import { api, type StudentDTO } from '@/api/client'
import type { Theme } from '@/types'

const settingsSections = [
  { id: 'appearance', label: 'Appearance', icon: Palette },
  { id: 'studentsync', label: 'Student Profile Sync', icon: UserCheck },
  { id: 'ai', label: 'AI Preferences', icon: Bot },
  { id: 'notifications', label: 'Notifications', icon: Bell },
  { id: 'security', label: 'Security', icon: Shield },
  { id: 'data', label: 'Data & Privacy', icon: Database },
  { id: 'accessibility', label: 'Accessibility', icon: Globe },
]

export const SettingsPage = memo(function SettingsPage() {
  const { theme, setTheme, navigate } = useApp()
  const [activeSection, setActiveSection] = useState('appearance')
  const [aiLevel, setAiLevel] = useState('balanced')
  const [confirmActions, setConfirmActions] = useState(true)
  const [reduceMotion, setReduceMotion] = useState(false)

  // Admin -> Student Live Synchronization State
  const [syncStudents, setSyncStudents] = useState<StudentDTO[]>([])
  const [selectedStudentId, setSelectedStudentId] = useState<string>('')
  const [syncForm, setSyncForm] = useState({
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    attendancePercentage: 85,
    semester: 1,
    section: 'A',
  })
  const [syncLoading, setSyncLoading] = useState(false)
  const [syncSaving, setSyncSaving] = useState(false)
  const [syncSuccessMsg, setSyncSuccessMsg] = useState('')

  useEffect(() => {
    if (activeSection === 'studentsync' && syncStudents.length === 0) {
      setSyncLoading(true)
      api.getStudents({ size: 50 })
        .then(res => {
          const list = res.content || []
          setSyncStudents(list)
          if (list.length > 0) {
            setSelectedStudentId(list[0].id)
            setSyncForm({
              firstName: list[0].firstName,
              lastName: list[0].lastName,
              email: list[0].email,
              phone: list[0].phone || '',
              attendancePercentage: list[0].attendancePercentage ?? 85,
              semester: list[0].semester ?? 1,
              section: list[0].section ?? 'A',
            })
          }
        })
        .catch(console.error)
        .finally(() => setSyncLoading(false))
    }
  }, [activeSection, syncStudents.length])

  const handleSelectStudent = (id: string) => {
    setSelectedStudentId(id)
    setSyncSuccessMsg('')
    const found = syncStudents.find(s => s.id === id)
    if (found) {
      setSyncForm({
        firstName: found.firstName,
        lastName: found.lastName,
        email: found.email,
        phone: found.phone || '',
        attendancePercentage: found.attendancePercentage ?? 85,
        semester: found.semester ?? 1,
        section: found.section ?? 'A',
      })
    }
  }

  const handleSaveSync = async () => {
    if (!selectedStudentId) return
    setSyncSaving(true)
    setSyncSuccessMsg('')
    try {
      const updated = await api.updateStudent(selectedStudentId, {
        firstName: syncForm.firstName,
        lastName: syncForm.lastName,
        email: syncForm.email,
        phone: syncForm.phone,
        attendancePercentage: Number(syncForm.attendancePercentage),
        semester: Number(syncForm.semester),
        section: syncForm.section,
      })
      setSyncStudents(prev => prev.map(s => s.id === updated.id ? updated : s))
      setSyncSuccessMsg(`Synchronized! ${updated.fullName}'s profile now displays ${updated.attendancePercentage}% attendance in the Student Portal.`)
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Sync failed'
      alert(msg)
    } finally {
      setSyncSaving(false)
    }
  }

  return (
    <div className="animate-fade-in">
      <div className="page-hero">
        <div className="eyebrow">SYSTEM</div>
        <h1>Settings</h1>
        <p>Configure your CampusOS experience and manage connected institution settings.</p>
      </div>

      <div className="settings-grid">
        <div className="settings-nav">
          {settingsSections.map(s => {
            const Icon = s.icon
            return (
              <button
                key={s.id}
                className={activeSection === s.id ? 'active' : ''}
                onClick={() => setActiveSection(s.id)}
              >
                <span className="flex items-center gap-2"><Icon size={15} /> {s.label}</span>
              </button>
            )
          })}
        </div>

        <div className="settings-section">
          {activeSection === 'appearance' && (
            <>
              <h3>Appearance</h3>
              <div className="setting-row">
                <div className="setting-label">
                  <b>Theme</b>
                  <span>Select your preferred color scheme</span>
                </div>
                <div className="flex gap-2">
                  {([
                    { value: 'light' as Theme, icon: Sun, label: 'Light' },
                    { value: 'dark' as Theme, icon: Moon, label: 'Dark' },
                    { value: 'system' as Theme, icon: Monitor, label: 'System' },
                  ]).map(opt => {
                    const Icon = opt.icon
                    return (
                      <button
                        key={opt.value}
                        className={`flex items-center gap-1.5 px-3 py-2 rounded-lg text-[12px] font-semibold border transition-colors ${
                          theme === opt.value
                            ? 'border-[var(--color-accent)] bg-[var(--color-accent-soft)] text-[var(--color-accent)]'
                            : 'border-[var(--color-border)] bg-transparent text-[var(--color-muted)] hover:bg-[var(--color-surface-2)]'
                        }`}
                        onClick={() => setTheme(opt.value)}
                      >
                        <Icon size={14} /> {opt.label}
                      </button>
                    )
                  })}
                </div>
              </div>
              <div className="setting-row">
                <div className="setting-label">
                  <b>Reduce motion</b>
                  <span>Minimize animations for accessibility</span>
                </div>
                <button
                  className={`toggle ${reduceMotion ? 'active' : ''}`}
                  onClick={() => setReduceMotion(!reduceMotion)}
                />
              </div>
            </>
          )}

          {activeSection === 'studentsync' && (
            <div className="space-y-6">
              <div>
                <h3 className="text-lg font-bold text-white flex items-center gap-2">
                  <UserCheck className="text-emerald-400" size={20} />
                  <span>Admin Student Settings & Live Profile Sync</span>
                </h3>
                <p className="text-xs text-[var(--color-muted)] mt-1">
                  Connected enterprise feature: any modification made here to a student's attributes immediately updates the authoritative record and displays in that student's profile.
                </p>
              </div>

              {syncSuccessMsg && (
                <div className="p-3.5 rounded-xl bg-emerald-500/15 border border-emerald-500/30 flex items-center justify-between text-xs text-emerald-300 animate-fade-in">
                  <div className="flex items-center gap-2">
                    <CheckCircle2 size={16} className="text-emerald-400 shrink-0" />
                    <span>{syncSuccessMsg}</span>
                  </div>
                  <button
                    onClick={() => navigate('My Profile')}
                    className="px-3 py-1 bg-emerald-600 hover:bg-emerald-500 text-white font-semibold rounded-lg text-xs flex items-center gap-1.5 transition"
                  >
                    <span>View in My Profile</span>
                    <ArrowRight size={13} />
                  </button>
                </div>
              )}

              {syncLoading ? (
                <div className="p-8 text-center text-slate-400 flex items-center justify-center gap-2">
                  <Loader2 className="w-5 h-5 animate-spin text-indigo-500" />
                  <span>Loading enrolled university students...</span>
                </div>
              ) : (
                <div className="space-y-4">
                  {/* Student Selector */}
                  <div className="setting-row">
                    <div className="setting-label">
                      <b>Select Enrolled Student</b>
                      <span>Choose student record to inspect or adjust</span>
                    </div>
                    <select
                      className="select-styled max-w-xs text-xs font-medium"
                      value={selectedStudentId}
                      onChange={e => handleSelectStudent(e.target.value)}
                    >
                      {syncStudents.map(st => (
                        <option key={st.id} value={st.id}>
                          {st.fullName} ({st.enrollmentNo}) - {st.departmentCode}
                        </option>
                      ))}
                    </select>
                  </div>

                  {/* Edit Form */}
                  <div className="p-4 rounded-xl bg-[var(--color-surface)] border border-[var(--color-border)] space-y-3">
                    <div className="text-xs font-bold text-indigo-400 uppercase tracking-wider mb-2">
                      Academic & Identity Parameters
                    </div>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
                      <div>
                        <label className="text-slate-400 block mb-1">First Name</label>
                        <input
                          className="w-full px-3 py-1.5 rounded-lg bg-[var(--color-surface-2)] border border-[var(--color-border)] text-white outline-none focus:border-indigo-500"
                          value={syncForm.firstName}
                          onChange={e => setSyncForm(prev => ({ ...prev, firstName: e.target.value }))}
                        />
                      </div>
                      <div>
                        <label className="text-slate-400 block mb-1">Last Name</label>
                        <input
                          className="w-full px-3 py-1.5 rounded-lg bg-[var(--color-surface-2)] border border-[var(--color-border)] text-white outline-none focus:border-indigo-500"
                          value={syncForm.lastName}
                          onChange={e => setSyncForm(prev => ({ ...prev, lastName: e.target.value }))}
                        />
                      </div>
                    </div>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
                      <div>
                        <label className="text-slate-400 block mb-1">Campus Email</label>
                        <input
                          className="w-full px-3 py-1.5 rounded-lg bg-[var(--color-surface-2)] border border-[var(--color-border)] text-white outline-none focus:border-indigo-500 font-mono"
                          value={syncForm.email}
                          onChange={e => setSyncForm(prev => ({ ...prev, email: e.target.value }))}
                        />
                      </div>
                      <div>
                        <label className="text-slate-400 block mb-1">Phone Number</label>
                        <input
                          className="w-full px-3 py-1.5 rounded-lg bg-[var(--color-surface-2)] border border-[var(--color-border)] text-white outline-none focus:border-indigo-500"
                          placeholder="+91 98765 43210"
                          value={syncForm.phone}
                          onChange={e => setSyncForm(prev => ({ ...prev, phone: e.target.value }))}
                        />
                      </div>
                    </div>

                    <div className="grid grid-cols-3 gap-3 text-xs pt-1">
                      <div>
                        <label className="text-slate-400 block mb-1">Attendance %</label>
                        <input
                          type="number"
                          step="0.5"
                          min="0"
                          max="100"
                          className="w-full px-3 py-1.5 rounded-lg bg-[var(--color-surface-2)] border border-[var(--color-border)] text-emerald-400 font-bold outline-none focus:border-indigo-500"
                          value={syncForm.attendancePercentage}
                          onChange={e => setSyncForm(prev => ({ ...prev, attendancePercentage: parseFloat(e.target.value) || 0 }))}
                        />
                      </div>
                      <div>
                        <label className="text-slate-400 block mb-1">Semester</label>
                        <select
                          className="w-full px-3 py-1.5 rounded-lg bg-[var(--color-surface-2)] border border-[var(--color-border)] text-white outline-none focus:border-indigo-500"
                          value={syncForm.semester}
                          onChange={e => setSyncForm(prev => ({ ...prev, semester: parseInt(e.target.value) || 1 }))}
                        >
                          {[1,2,3,4,5,6,7,8].map(s => <option key={s} value={s}>Semester {s}</option>)}
                        </select>
                      </div>
                      <div>
                        <label className="text-slate-400 block mb-1">Section</label>
                        <select
                          className="w-full px-3 py-1.5 rounded-lg bg-[var(--color-surface-2)] border border-[var(--color-border)] text-white outline-none focus:border-indigo-500"
                          value={syncForm.section}
                          onChange={e => setSyncForm(prev => ({ ...prev, section: e.target.value }))}
                        >
                          {['A', 'B', 'C', 'D'].map(sec => <option key={sec} value={sec}>Section {sec}</option>)}
                        </select>
                      </div>
                    </div>

                    <div className="pt-2 flex items-center justify-between">
                      <span className="text-[11px] text-slate-400">
                        ⚡ Writes to database table <code>students</code> & updates live session.
                      </span>
                      <button
                        onClick={handleSaveSync}
                        disabled={syncSaving}
                        className="px-4 py-2 bg-indigo-600 hover:bg-indigo-500 text-white text-xs font-bold rounded-lg flex items-center gap-1.5 transition shadow-md shadow-indigo-600/25 disabled:opacity-50"
                      >
                        {syncSaving ? <Loader2 size={14} className="animate-spin" /> : <Save size={14} />}
                        <span>Save & Push to Student Profile</span>
                      </button>
                    </div>
                  </div>

                  {/* Live Student Portal Preview Card */}
                  {selectedStudentId && (
                    <div className="p-5 rounded-2xl bg-slate-950/80 border border-slate-800 space-y-4">
                      <div className="flex items-center justify-between border-b border-slate-800 pb-3">
                        <div className="flex items-center gap-2">
                          <div className="w-2.5 h-2.5 rounded-full bg-emerald-400 animate-pulse" />
                          <span className="text-xs font-bold text-white uppercase tracking-wider">Live Student Profile View Preview</span>
                        </div>
                        <button
                          onClick={() => navigate('My Profile')}
                          className="text-xs text-indigo-400 hover:text-indigo-300 font-semibold flex items-center gap-1 transition"
                        >
                          <span>Open Full Student Portal</span>
                          <ArrowRight size={13} />
                        </button>
                      </div>

                      <div className="flex items-center justify-between">
                        <div>
                          <div className="text-base font-bold text-white">{syncForm.firstName} {syncForm.lastName}</div>
                          <div className="text-xs font-mono text-slate-400">
                            {syncStudents.find(s => s.id === selectedStudentId)?.enrollmentNo} · Semester {syncForm.semester} ({syncForm.section})
                          </div>
                        </div>
                        <div className="text-right">
                          <div className="text-xs text-slate-400">Official Attendance</div>
                          <div className={`text-xl font-bold font-mono ${syncForm.attendancePercentage < 75 ? 'text-rose-400' : 'text-emerald-400'}`}>
                            {syncForm.attendancePercentage}%
                          </div>
                        </div>
                      </div>
                    </div>
                  )}
                </div>
              )}
            </div>
          )}

          {activeSection === 'ai' && (
            <>
              <h3>AI Preferences</h3>
              <div className="setting-row">
                <div className="setting-label">
                  <b>AI assistance level</b>
                  <span>Control how proactive the AI is</span>
                </div>
                <select className="select-styled" value={aiLevel} onChange={e => setAiLevel(e.target.value)}>
                  <option value="minimal">Minimal</option>
                  <option value="balanced">Balanced</option>
                  <option value="proactive">Proactive</option>
                </select>
              </div>
              <div className="setting-row">
                <div className="setting-label">
                  <b>Confirm before AI actions</b>
                  <span>Require approval before sensitive AI operations</span>
                </div>
                <button
                  className={`toggle ${confirmActions ? 'active' : ''}`}
                  onClick={() => setConfirmActions(!confirmActions)}
                />
              </div>
              <div className="setting-row">
                <div className="setting-label">
                  <b>Source citations</b>
                  <span>Show document sources for AI responses</span>
                </div>
                <button className="toggle active" />
              </div>
              <div className="setting-row">
                <div className="setting-label">
                  <b>Response detail</b>
                  <span>How detailed AI explanations should be</span>
                </div>
                <select className="select-styled" defaultValue="detailed">
                  <option value="brief">Brief</option>
                  <option value="detailed">Detailed</option>
                  <option value="comprehensive">Comprehensive</option>
                </select>
              </div>
            </>
          )}

          {activeSection === 'accessibility' && (
            <>
              <h3>Accessibility</h3>
              <div className="setting-row">
                <div className="setting-label">
                  <b>Reduce motion</b>
                  <span>Minimize animations throughout the interface</span>
                </div>
                <button
                  className={`toggle ${reduceMotion ? 'active' : ''}`}
                  onClick={() => setReduceMotion(!reduceMotion)}
                />
              </div>
              <div className="setting-row">
                <div className="setting-label">
                  <b>High contrast</b>
                  <span>Increase contrast for better readability</span>
                </div>
                <button className="toggle" />
              </div>
              <div className="setting-row">
                <div className="setting-label">
                  <b>Keyboard navigation</b>
                  <span>Full keyboard support for all interactions</span>
                </div>
                <button className="toggle active" />
              </div>
            </>
          )}

          {activeSection === 'notifications' && (
            <>
              <h3>Notifications</h3>
              <div className="setting-row">
                <div className="setting-label">
                  <b>Critical alerts</b>
                  <span>Attendance, fee, and academic risk alerts</span>
                </div>
                <button className="toggle active" />
              </div>
              <div className="setting-row">
                <div className="setting-label">
                  <b>AI recommendations</b>
                  <span>Proactive suggestions from the AI system</span>
                </div>
                <button className="toggle active" />
              </div>
              <div className="setting-row">
                <div className="setting-label">
                  <b>System updates</b>
                  <span>Portal status, maintenance, and sync events</span>
                </div>
                <button className="toggle" />
              </div>
            </>
          )}

          {activeSection === 'security' && (
            <>
              <h3>Security</h3>
              <div className="setting-row">
                <div className="setting-label">
                  <b>Two-factor authentication</b>
                  <span>Add an extra layer of security</span>
                </div>
                <button className="toggle active" />
              </div>
              <div className="setting-row">
                <div className="setting-label">
                  <b>Session timeout</b>
                  <span>Auto-logout after inactivity</span>
                </div>
                <select className="select-styled" defaultValue="30">
                  <option value="15">15 minutes</option>
                  <option value="30">30 minutes</option>
                  <option value="60">1 hour</option>
                </select>
              </div>
            </>
          )}

          {activeSection === 'data' && (
            <>
              <h3>Data & Privacy</h3>
              <div className="setting-row">
                <div className="setting-label">
                  <b>Data export</b>
                  <span>Download your data in standard formats</span>
                </div>
                <button className="btn btn-secondary text-[12px]">Export data</button>
              </div>
              <div className="setting-row">
                <div className="setting-label">
                  <b>Usage analytics</b>
                  <span>Help improve CampusOS with anonymous usage data</span>
                </div>
                <button className="toggle active" />
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  )
})
