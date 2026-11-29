import { memo, useState, useMemo } from 'react'
import { Sparkles, ArrowUpRight, Loader2, AlertCircle } from 'lucide-react'
import { useFaculty } from '@/hooks/useFaculty'
import { useDepartments } from '@/hooks/useDepartments'


export const FacultyPage = memo(function FacultyPage() {
  const [searchQuery, setSearchQuery] = useState('')
  const [currentPage, setCurrentPage] = useState(0)
  const [selectedDepartment, setSelectedDepartment] = useState<string | undefined>(undefined)
  const pageSize = 20

  const { data, loading, error, refetch } = useFaculty({
    search: searchQuery || undefined,
    departmentId: selectedDepartment,
    page: currentPage,
    size: pageSize,
  })

  const { data: departments } = useDepartments()

  const useLiveData = data !== null && !error
  const liveFaculty = useMemo(() => data?.content ?? [], [data?.content])
  const totalElements = data?.totalElements ?? 0
  const totalPages = data?.totalPages ?? 0

  const displayFaculty = liveFaculty

  const stats = useMemo(() => {
    if (liveFaculty.length > 0) {
      const avgWorkload = Math.round(liveFaculty.reduce((a, f) => a + f.workload, 0) / liveFaculty.length)
      return {
        total: totalElements,
        avgWorkload,
        imbalance: liveFaculty.some(f => f.workload > 100) ? 'High' : 'Normal',
        actions: liveFaculty.filter(f => f.workload > 100).length,
      }
    }
    return {
      total: 0,
      avgWorkload: 0,
      imbalance: 'N/A',
      actions: 0,
    }
  }, [liveFaculty, totalElements])

  return (
    <div className="animate-fade-in">
      <div className="page-hero flex items-start justify-between flex-wrap gap-4">
        <div>
          <div className="eyebrow">FACULTY INTELLIGENCE</div>
          <h1>Faculty</h1>
          <p>Workload imbalance detected across faculty members.</p>
          {error && (
            <div className="flex items-center gap-3 mt-2 text-[12px] text-red-500 bg-red-500/10 px-3 py-2 rounded-lg">
              <AlertCircle size={14} />
              <span>{error}</span>
              <button onClick={refetch} className="underline font-semibold hover:text-red-400">Retry</button>
            </div>
          )}
          {useLiveData && (
            <div className="flex items-center gap-2 mt-2 text-[11px] text-emerald-500 bg-emerald-500/10 px-3 py-1.5 rounded-full">
              <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse" />
              Live data from API
            </div>
          )}
        </div>
        <div className="flex gap-2 flex-wrap">
          <input
            className="h-9 px-3 rounded-lg border border-[var(--color-border)] bg-[var(--color-surface)] text-[13px] text-[var(--color-text)] outline-none focus:border-[var(--color-accent)] w-48"
            placeholder="Search faculty..."
            value={searchQuery}
            onChange={e => { setSearchQuery(e.target.value); setCurrentPage(0) }}
          />
          {useLiveData && departments.length > 0 && (
            <select
              className="select-styled h-9 text-[12px]"
              value={selectedDepartment ?? ''}
              onChange={e => { setSelectedDepartment(e.target.value || undefined); setCurrentPage(0) }}
            >
              <option value="">All departments</option>
              {departments.map(d => <option key={d.id} value={d.id}>{d.code}</option>)}
            </select>
          )}
          <button className="btn btn-secondary"><Sparkles size={16} /> Generate insight</button>
        </div>
      </div>

      <div className="stat-grid">
        <div className="stat-card">
          <div className="label">Faculty members</div>
          <div className="value">{loading ? <Loader2 size={20} className="animate-spin" /> : stats.total.toLocaleString()}</div>
        </div>
        <div className="stat-card">
          <div className="label">Avg workload</div>
          <div className="value">{loading ? <Loader2 size={20} className="animate-spin" /> : `${stats.avgWorkload}%`}</div>
        </div>
        <div className="stat-card">
          <div className="label">Workload imbalance</div>
          <div className="value text-[var(--color-red)]">{stats.imbalance}</div>
          {stats.actions > 0 && <div className="trend down">{stats.actions} over 100%</div>}
        </div>
        <div className="stat-card">
          <div className="label">Recommended actions</div>
          <div className="value">{stats.actions}</div>
          {stats.actions > 0 && <div className="trend up">2 new</div>}
        </div>
      </div>

      <div className="panel mb-4">
        <div className="panel-head">
          <div>
            <div className="eyebrow">AI RECOMMENDATION</div>
            <h3>Workload redistribution</h3>
          </div>
        </div>
        <div className="panel-body flex items-start gap-4">
          <div className="w-10 h-10 rounded-[10px] bg-[var(--color-accent-soft)] text-[var(--color-accent)] grid place-items-center flex-shrink-0">
            <Sparkles size={18} />
          </div>
          <div className="flex-1">
            <h3 className="text-[15px] font-bold" style={{ fontFamily: 'Manrope, system-ui, sans-serif' }}>
              Redistribute 4 weekly teaching hours from overloaded to available faculty.
            </h3>
            <p className="text-[13px] text-[var(--color-muted)] mt-1">
              Recommendation is based on recent records, historical patterns and current constraints.
            </p>
            <div className="flex gap-2 mt-3">
              <button className="btn btn-primary text-[12px]">Review recommendation <ArrowUpRight size={13} /></button>
              <button className="btn btn-secondary text-[12px]">Apply</button>
            </div>
          </div>
        </div>
      </div>

      <div className="panel">
        <div className="panel-head">
          <div>
            <div className="eyebrow">FACULTY ROSTER</div>
            <h3>Workload distribution</h3>
          </div>
        </div>

        {loading && (
          <div className="flex items-center justify-center py-12">
            <Loader2 size={24} className="animate-spin text-[var(--color-accent)]" />
            <span className="ml-3 text-[13px] text-[var(--color-muted)]">Loading faculty...</span>
          </div>
        )}

        {!loading && displayFaculty.length === 0 && (
          <div className="flex flex-col items-center justify-center py-12 text-[13px] text-[var(--color-muted)]">
            <div className="text-[32px] mb-2">📋</div>
            No faculty found matching your criteria.
          </div>
        )}

        {!loading && displayFaculty.length > 0 && (
          <>
            <div style={{ overflowX: 'auto' }}>
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Faculty</th>
                    <th>Department</th>
                    <th>Workload</th>
                    <th>Teaching Hours</th>
                    <th>Courses</th>
                    <th>Designation</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {displayFaculty.map((f) => {
                    const workload = f.workload
                    const statusLabel = f.status?.replace('_', ' ')
                    return (
                      <tr key={f.id}>
                        <td>
                          <div className="flex items-center gap-3">
                            <div className="avatar sm">
                              {`${f.firstName[0]}${f.lastName[0]}`}
                            </div>
                            <span className="font-semibold">{f.fullName}</span>
                          </div>
                        </td>
                        <td>{f.departmentName}</td>
                        <td>
                          <span className="font-bold" style={{
                            color: workload > 100 ? 'var(--color-red)' : workload > 85 ? 'var(--color-amber)' : 'var(--color-green)'
                          }}>
                            {workload}%
                          </span>
                        </td>
                        <td>{`${f.teachingHours}h/week`}</td>
                        <td>{f.coursesCount}</td>
                        <td>{f.designation}</td>
                        <td>
                          <span className={`text-[11px] font-semibold px-2 py-1 rounded-full ${
                            statusLabel?.includes('IN_CLASS') ? 'bg-blue-500/10 text-blue-500' :
                            statusLabel?.includes('ON_LEAVE') ? 'bg-amber-500/10 text-amber-500' :
                            'bg-emerald-500/10 text-emerald-500'
                          }`}>{statusLabel}</span>
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>

            {useLiveData && totalPages > 1 && (
              <div className="flex items-center justify-between px-4 py-3 border-t border-[var(--color-border)]">
                <span className="text-[12px] text-[var(--color-muted)]">
                  Showing {currentPage * pageSize + 1}–{Math.min((currentPage + 1) * pageSize, totalElements)} of {totalElements.toLocaleString()}
                </span>
                <div className="flex gap-1">
                  <button
                    className="btn btn-ghost text-[12px] px-2"
                    disabled={currentPage === 0}
                    onClick={() => setCurrentPage(p => Math.max(0, p - 1))}
                  >← Prev</button>
                  {Array.from({ length: Math.min(5, totalPages) }, (_, i) => {
                    const startPage = Math.max(0, Math.min(currentPage - 2, totalPages - 5))
                    const page = startPage + i
                    return (
                      <button
                        key={page}
                        className={`btn text-[12px] px-2.5 ${page === currentPage ? 'btn-primary' : 'btn-ghost'}`}
                        onClick={() => setCurrentPage(page)}
                      >{page + 1}</button>
                    )
                  })}
                  <button
                    className="btn btn-ghost text-[12px] px-2"
                    disabled={currentPage >= totalPages - 1}
                    onClick={() => setCurrentPage(p => Math.min(totalPages - 1, p + 1))}
                  >Next →</button>
                </div>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  )
})
