import { memo, useState, useCallback, useEffect } from 'react'
import {
  Sparkles, ArrowUpRight, AlertCircle, BookOpen, Activity,
  Shield, Cpu, RefreshCw, ChevronDown, ChevronRight,
  Layers, Zap
} from 'lucide-react'
import { useApp } from '@/context/appContext'
import { aiChat } from '@/api/ai'
import { api, type AiEventDTO, type AiSystemStatusDTO } from '@/api/client'

const recentConversations = [
  'Students at academic risk',
  'Attendance intervention',
  'Examination deadlines',
  'Classroom utilization',
]

interface Message {
  role: 'user' | 'ai'
  content: string
  meta?: { provider: string; model: string; success: boolean; error?: string | null }
  sources?: Array<{ title: string; section: string; page: string; chunkId: string }>
}

export const CopilotPage = memo(function CopilotPage() {
  const { page } = useApp()
  const [activeTab, setActiveTab] = useState<'CHAT' | 'EVENTS'>('CHAT')

  // Chat State
  const [query, setQuery] = useState('Which students are at risk of failing?')
  const [messages, setMessages] = useState<Message[]>([])
  const [isThinking, setIsThinking] = useState(false)
  const [aiError, setAiError] = useState<string | null>(null)

  // Events & Activity Center State
  const [events, setEvents] = useState<AiEventDTO[]>([])
  const [systemStatus, setSystemStatus] = useState<AiSystemStatusDTO | null>(null)
  const [eventsLoading, setEventsLoading] = useState(false)
  const [expandedEventIds, setExpandedEventIds] = useState<Record<string, boolean>>({})

  const fetchEventsAndStatus = useCallback(async () => {
    setEventsLoading(true)
    try {
      const [eventsRes, statusRes] = await Promise.all([
        api.getAiEvents({ size: 30 }),
        api.getAiSystemStatus().catch(() => null),
      ])
      setEvents(eventsRes.content || [])
      setSystemStatus(statusRes)
    } catch (err) {
      console.error('Failed to load AI event activity:', err)
    } finally {
      setEventsLoading(false)
    }
  }, [])

  useEffect(() => {
    if (activeTab === 'EVENTS') {
      fetchEventsAndStatus()
    }
  }, [activeTab, fetchEventsAndStatus])

  const toggleEventExpand = (id: string) => {
    setExpandedEventIds(prev => ({ ...prev, [id]: !prev[id] }))
  }

  const handleSend = useCallback(async () => {
    const q = query.trim()
    if (!q) return
    setAiError(null)
    setMessages(prev => [...prev, { role: 'user', content: q }])
    setQuery('')
    setIsThinking(true)
    try {
      const res = await aiChat({ message: q, pageContext: page })
      setMessages(prev => [
        ...prev,
        {
          role: 'ai',
          content: res.answer,
          meta: {
            provider: res.metadata.provider,
            model: res.metadata.model,
            success: res.metadata.success,
            error: res.metadata.error,
          },
          sources: res.sources,
        },
      ])
      if (!res.metadata.success && res.metadata.error) {
        setAiError(res.answer)
      }
    } catch (err: unknown) {
      const apiErr = err as { status?: number; message?: string }
      if (apiErr?.status === 401) {
        setAiError('Session expired — please log in again.')
        setMessages(prev => [
          ...prev,
          {
            role: 'ai',
            content: 'AI service unavailable — please log in again.',
            meta: { provider: 'none', model: '', success: false, error: 'unauthorized' },
          },
        ])
      } else if (apiErr?.status === 400) {
        const msg = apiErr.message || 'Invalid request — please shorten your message.'
        setAiError(msg)
        setMessages(prev => [
          ...prev,
          {
            role: 'ai',
            content: msg,
            meta: { provider: 'none', model: '', success: false, error: 'bad_request' },
          },
        ])
      } else {
        setAiError('AI service is currently unavailable. The campus ERP is fully operational — please try again.')
        setMessages(prev => [
          ...prev,
          {
            role: 'ai',
            content: 'AI service is currently unavailable. The campus ERP is fully operational — please try again in a moment.',
            meta: { provider: 'offline', model: '', success: false, error: 'unavailable' },
          },
        ])
      }
    } finally {
      setIsThinking(false)
    }
  }, [query, page])

  const getSeverityBadge = (severity: string) => {
    switch (severity) {
      case 'CRITICAL':
        return 'bg-rose-500/10 text-rose-400 border-rose-500/20'
      case 'HIGH':
        return 'bg-amber-500/10 text-amber-400 border-amber-500/20'
      case 'MEDIUM':
        return 'bg-blue-500/10 text-blue-400 border-blue-500/20'
      default:
        return 'bg-slate-800 text-slate-400 border-slate-700'
    }
  }

  const getStatusBadge = (status: string) => {
    switch (status) {
      case 'PROCESSED':
        return 'bg-emerald-500/10 text-emerald-400 border-emerald-500/20'
      case 'PROCESSING':
        return 'bg-indigo-500/10 text-indigo-400 border-indigo-500/20'
      case 'FAILED':
        return 'bg-rose-500/10 text-rose-400 border-rose-500/20'
      case 'DUPLICATE':
        return 'bg-slate-800 text-slate-400 border-slate-700'
      default:
        return 'bg-amber-500/10 text-amber-400 border-amber-500/20'
    }
  }

  return (
    <div className="space-y-6 animate-fade-in">
      {/* Header */}
      <div className="page-hero flex items-start justify-between flex-wrap gap-4">
        <div>
          <div className="eyebrow">CAMPUS INTELLIGENCE & AUTONOMOUS AI</div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2">
            <Sparkles className="w-6 h-6 text-brand-400" />
            AI Copilot & Event Activity
          </h1>
          <p className="text-sm text-slate-400">
            Natural language institutional intelligence & autonomous ERP event orchestration.
          </p>
        </div>

        <div className="flex items-center gap-3">
          <div className="flex items-center bg-slate-900/80 p-1 rounded-xl border border-slate-800">
            <button
              onClick={() => setActiveTab('CHAT')}
              className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold flex items-center gap-1.5 transition ${
                activeTab === 'CHAT' ? 'bg-indigo-600 text-white shadow-sm' : 'text-slate-400 hover:text-white'
              }`}
            >
              <Sparkles size={14} />
              <span>Chat Copilot</span>
            </button>
            <button
              onClick={() => setActiveTab('EVENTS')}
              className={`px-3.5 py-1.5 rounded-lg text-xs font-semibold flex items-center gap-1.5 transition ${
                activeTab === 'EVENTS' ? 'bg-indigo-600 text-white shadow-sm' : 'text-slate-400 hover:text-white'
              }`}
            >
              <Activity size={14} />
              <span>Autonomous AI Events</span>
            </button>
          </div>
        </div>
      </div>

      {activeTab === 'CHAT' ? (
        <div className="copilot-layout">
          <div className="panel" style={{ height: 'fit-content' }}>
            <div className="panel-body">
              <div className="eyebrow mb-3">RECENT</div>
              {recentConversations.map(conv => (
                <button
                  key={conv}
                  className="w-full text-left p-2.5 rounded-lg text-[13px] text-[var(--color-muted)] hover:bg-[var(--color-surface-2)] hover:text-[var(--color-text)] transition-colors border-none bg-transparent cursor-pointer"
                  onClick={() => setQuery(conv)}
                >
                  {conv}
                </button>
              ))}
            </div>
          </div>

          <div className="panel" style={{ display: 'flex', flexDirection: 'column' }}>
            <div className="flex-1 p-5 overflow-y-auto" style={{ minHeight: 400 }}>
              <div className="chat-bubble">
                <div className="bubble-icon"><Sparkles size={16} /></div>
                <div className="bubble-content">
                  <b>Campus Copilot</b>
                  <p>I can search ERP records, institutional documents and connected portals. I'll show the evidence behind every prediction.</p>
                </div>
              </div>

              {messages.map((msg, i) => (
                msg.role === 'user' ? (
                  <div key={i} className="user-bubble"><span>{msg.content}</span></div>
                ) : (
                  <div key={i} className="chat-bubble">
                    <div className="bubble-icon"><Sparkles size={16} /></div>
                    <div className="bubble-content" style={{ flex: 1 }}>
                      <b>Campus Copilot {msg.meta && !msg.meta.success ? '— unavailable' : ''}</b>
                      <p style={{ whiteSpace: 'pre-wrap' }}>{msg.content}</p>
                      {msg.sources && msg.sources.length > 0 && (
                        <div className="flex flex-wrap gap-1.5 mt-2">
                          {msg.sources.map((s, idx) => {
                            const isErpData = s.section === 'ERP_DATA'
                            const isErpPolicy = s.section === 'ERP_POLICY'
                            const label = isErpData ? 'ERP Data' : isErpPolicy ? 'ERP Policy' : 'Institutional Knowledge'
                            const pageInfo = !isErpData && !isErpPolicy && s.page && s.page !== '1' ? ` · p. ${s.page}` : ''
                            return (
                              <span key={idx} className="inline-flex items-center gap-1 text-[10px] font-semibold px-2.5 py-1 rounded-full bg-[var(--color-accent-soft)] text-[var(--color-accent)] border border-[var(--color-accent)]/20 shadow-xs">
                                <BookOpen size={10} className="shrink-0" />
                                <span>{label}</span> · <span className="font-medium">{s.title}{pageInfo}</span>
                              </span>
                            )
                          })}
                        </div>
                      )}
                      {msg.meta && (
                        <div className="flex items-center gap-2 mt-2 text-[11px] text-[var(--color-muted)]">
                          <span className={`px-2 py-0.5 rounded-full font-semibold ${msg.meta.success ? 'bg-emerald-500/10 text-emerald-600' : 'bg-amber-500/10 text-amber-600'}`}>
                            {msg.meta.success ? 'LIVE' : 'OFFLINE'}
                          </span>
                          {msg.meta.provider && <span>{msg.meta.provider}{msg.meta.model ? ` · ${msg.meta.model}` : ''}</span>}
                        </div>
                      )}
                    </div>
                  </div>
                )
              ))}

              {isThinking && (
                <div className="mt-4 flex items-center gap-2 text-[13px] text-[var(--color-muted)]">
                  <div className="w-4 h-4 rounded-full border-2 border-[var(--color-accent)] border-t-transparent animate-spin" />
                  Thinking — contacting local AI...
                </div>
              )}
              {aiError && !isThinking && (
                <div className="mt-3 flex items-start gap-2 p-3 rounded-xl border border-amber-200 bg-amber-50 dark:bg-amber-500/10 dark:border-amber-500/20 text-[12px] text-amber-800 dark:text-amber-200">
                  <AlertCircle size={14} className="shrink-0 mt-0.5" />
                  <span className="flex-1">{aiError}</span>
                  <button className="btn btn-ghost text-[11px] shrink-0" onClick={() => setAiError(null)}>Dismiss</button>
                </div>
              )}
            </div>

            <div className="chat-input-bar">
              <input
                value={query}
                onChange={e => setQuery(e.target.value)}
                onKeyDown={e => e.key === 'Enter' && handleSend()}
                placeholder="Ask about attendance, fees, placements..."
              />
              <button className="btn btn-primary" onClick={handleSend}>
                Ask <ArrowUpRight size={15} />
              </button>
            </div>
          </div>
        </div>
      ) : (
        /* AUTONOMOUS AI EVENT STREAM & ACTIVITY CENTER */
        <div className="space-y-6">
          {/* Status & Policy KPI Overview */}
          {systemStatus && (
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
              <div className="stat-card">
                <div className="flex items-center justify-between">
                  <span className="stat-label">AI ENGINE STATUS</span>
                  <span className={`w-2 h-2 rounded-full ${systemStatus.providerAvailable ? 'bg-emerald-400' : 'bg-amber-400'}`} />
                </div>
                <div className="stat-value text-base mt-1 text-white flex items-center gap-2">
                  <Cpu size={16} className="text-indigo-400" />
                  <span>{systemStatus.activeProvider.toUpperCase()}</span>
                </div>
                <span className="stat-sub">{systemStatus.providerStatusMessage || 'Rule Engine Active'}</span>
              </div>

              <div className="stat-card">
                <span className="stat-label">PROCESSED EVENTS</span>
                <div className="stat-value text-emerald-400">{systemStatus.totalEventsProcessed}</div>
                <span className="stat-sub">Audited & verified</span>
              </div>

              <div className="stat-card">
                <span className="stat-label">REGISTERED HANDLERS</span>
                <div className="stat-value text-indigo-400">{systemStatus.registeredHandlers.length}</div>
                <span className="stat-sub">Domain automation handlers</span>
              </div>

              <div className="stat-card">
                <span className="stat-label">AUTONOMY POLICY</span>
                <div className="stat-value text-white flex items-center gap-1 text-base mt-1">
                  <Shield size={16} className="text-emerald-400" />
                  <span>RECOMMEND</span>
                </div>
                <span className="stat-sub">Human approval required</span>
              </div>
            </div>
          )}

          {/* Events Roster */}
          <div className="surface-card">
            <div className="flex items-center justify-between pb-4 border-b border-slate-800">
              <div className="flex items-center gap-2">
                <Activity size={18} className="text-indigo-400" />
                <h3 className="text-base font-bold text-white">Live AI Event Audit Journal</h3>
              </div>
              <button
                onClick={fetchEventsAndStatus}
                disabled={eventsLoading}
                className="px-3 py-1.5 bg-slate-800 hover:bg-slate-700 text-xs font-semibold text-slate-300 rounded-lg flex items-center gap-1.5 transition"
              >
                <RefreshCw size={13} className={eventsLoading ? 'animate-spin' : ''} />
                <span>Refresh</span>
              </button>
            </div>

            {eventsLoading ? (
              <div className="py-12 text-center text-slate-400">Loading AI orchestrator event stream...</div>
            ) : events.length === 0 ? (
              <div className="py-12 text-center text-slate-400">
                No AI events recorded yet. ERP events will appear here in real time.
              </div>
            ) : (
              <div className="divide-y divide-slate-800/60">
                {events.map((evt) => {
                  const isExpanded = !!expandedEventIds[evt.id]
                  return (
                    <div key={evt.id} className="py-3.5 space-y-2">
                      <div
                        onClick={() => toggleEventExpand(evt.id)}
                        className="flex items-start justify-between gap-4 cursor-pointer hover:bg-slate-800/30 p-2 rounded-xl transition"
                      >
                        <div className="flex items-start gap-3">
                          <button className="mt-1 text-slate-500 hover:text-white">
                            {isExpanded ? <ChevronDown size={16} /> : <ChevronRight size={16} />}
                          </button>
                          <div>
                            <div className="flex items-center gap-2 flex-wrap">
                              <span className="font-bold text-sm text-white">{evt.eventType}</span>
                              <span className={`text-[10px] font-mono font-bold px-2 py-0.5 rounded-full border ${getSeverityBadge(evt.severity)}`}>
                                {evt.severity}
                              </span>
                              <span className={`text-[10px] font-mono font-bold px-2 py-0.5 rounded-full border ${getStatusBadge(evt.status)}`}>
                                {evt.status}
                              </span>
                            </div>
                            <div className="text-xs text-slate-400 mt-1 flex items-center gap-3">
                              <span>Source: <strong className="text-slate-300">{evt.sourceModule}</strong></span>
                              {evt.targetEntityType && (
                                <span>Target: <strong className="text-slate-300">{evt.targetEntityType} ({evt.targetEntityId ? evt.targetEntityId.substring(0, 8) + '...' : '-'})</strong></span>
                              )}
                              <span>Actor: <strong className="text-slate-300">{evt.actorUsername || 'SYSTEM'}</strong></span>
                            </div>
                          </div>
                        </div>
                        <div className="text-right text-[11px] text-slate-500 shrink-0">
                          {new Date(evt.createdAt).toLocaleTimeString()}
                        </div>
                      </div>

                      {/* Expandable Decision & Proposed Actions Details */}
                      {isExpanded && (
                        <div className="ml-8 mr-2 p-4 bg-slate-950/60 rounded-xl border border-slate-800 space-y-4 animate-fade-in text-xs">
                          {evt.decisions && evt.decisions.length > 0 ? (
                            <div className="space-y-2">
                              <div className="font-semibold text-indigo-400 uppercase tracking-wider text-[11px] flex items-center gap-1.5">
                                <Zap size={13} />
                                <span>AI Orchestrator Decision</span>
                              </div>
                              {evt.decisions.map((dec) => (
                                <div key={dec.id} className="p-3 bg-slate-900/60 rounded-lg border border-slate-800 space-y-1">
                                  <div className="flex items-center justify-between">
                                    <span className="font-bold text-slate-200">{dec.decisionType} · {dec.handlerName}</span>
                                    <span className="text-[10px] font-mono px-2 py-0.5 rounded bg-indigo-500/10 text-indigo-300 border border-indigo-500/20">
                                      POLICY: {dec.autonomyLevel}
                                    </span>
                                  </div>
                                  <p className="text-slate-300">{dec.summary}</p>
                                  {dec.reasoning && (
                                    <p className="text-slate-400 text-[11px] mt-1 italic">{dec.reasoning}</p>
                                  )}
                                  <div className="text-[10px] text-slate-500 mt-2">
                                    Provider: {dec.aiProviderUsed || 'rule_engine'} · Model: {dec.aiModelUsed || 'deterministic'}
                                  </div>
                                </div>
                              ))}
                            </div>
                          ) : (
                            <div className="text-slate-500 italic">No decisions recorded for this event.</div>
                          )}

                          {evt.actions && evt.actions.length > 0 && (
                            <div className="space-y-2 pt-2 border-t border-slate-800/80">
                              <div className="font-semibold text-emerald-400 uppercase tracking-wider text-[11px] flex items-center gap-1.5">
                                <Layers size={13} />
                                <span>Proposed Actions ({evt.actions.length})</span>
                              </div>
                              <div className="grid grid-cols-1 md:grid-cols-2 gap-2">
                                {evt.actions.map((act) => (
                                  <div key={act.id} className="p-2.5 bg-slate-900/40 rounded-lg border border-slate-800/80 space-y-1">
                                    <div className="flex items-center justify-between">
                                      <span className="font-semibold text-slate-200">{act.actionType}</span>
                                      <span className="text-[10px] font-mono px-1.5 py-0.5 rounded bg-slate-800 text-slate-300">
                                        {act.actionStatus}
                                      </span>
                                    </div>
                                    {act.actionPayload && (
                                      <div className="font-mono text-[10px] text-slate-400 bg-slate-950 p-1.5 rounded border border-slate-800/60 overflow-x-auto">
                                        {act.actionPayload}
                                      </div>
                                    )}
                                  </div>
                                ))}
                              </div>
                            </div>
                          )}
                        </div>
                      )}
                    </div>
                  )
                })}
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  )
})
