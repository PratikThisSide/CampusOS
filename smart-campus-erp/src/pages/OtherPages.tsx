import { memo, useCallback, useEffect, useState } from 'react'
import { Bell, CheckCheck, CircleAlert, Loader2, RefreshCw, X } from 'lucide-react'
import { notificationApi } from '@/api/notification'
import type { Notification } from '@/types/notification'

function errorMessage(error: unknown, fallback: string): string {
  return error instanceof Error ? error.message : fallback
}

function formatTimestamp(timestamp: string): string {
  const date = new Date(timestamp)
  return Number.isNaN(date.getTime()) ? timestamp : date.toLocaleString()
}

function DataUnavailable({ title, description }: { title: string; description: string }) {
  return (
    <div className="animate-fade-in">
      <div className="page-hero">
        <div className="eyebrow">CAMPUSOS</div>
        <h1>{title}</h1>
      </div>
      <div role="status" className="panel panel-body flex items-start gap-3">
        <CircleAlert size={18} className="mt-0.5 shrink-0 text-amber-500" />
        <p className="text-[13px] text-[var(--color-muted)]">{description}</p>
      </div>
    </div>
  )
}

export const AgentsPage = memo(function AgentsPage() {
  return (
    <DataUnavailable
      title="AI Agents"
      description="Live agent registry, execution history, and permission details are not connected to this page. No agent activity is reported here."
    />
  )
})

export const AuditLogPage = memo(function AuditLogPage() {
  return (
    <DataUnavailable
      title="Audit Log"
      description="A global audit-event API is not connected to this page. This view cannot display or export a verified audit trail yet."
    />
  )
})

export const NotificationsPage = memo(function NotificationsPage() {
  const [items, setItems] = useState<Notification[]>([])
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [unreadCount, setUnreadCount] = useState<number | null>(null)
  const [loading, setLoading] = useState(true)
  const [actionId, setActionId] = useState<string | null>(null)
  const [markingAll, setMarkingAll] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [actionError, setActionError] = useState<string | null>(null)

  const loadNotifications = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const [result, unread] = await Promise.all([
        notificationApi.getMyNotifications(page, 10),
        notificationApi.getUnreadCount(),
      ])
      setItems(result.content ?? [])
      setTotalPages(result.totalPages ?? 0)
      setUnreadCount(unread.unreadCount)
    } catch (loadError: unknown) {
      setError(errorMessage(loadError, 'Could not load notifications.'))
      setItems([])
      setUnreadCount(null)
    } finally {
      setLoading(false)
    }
  }, [page])

  useEffect(() => {
    void loadNotifications()
  }, [loadNotifications])

  const handleMarkRead = async (id: string) => {
    setActionId(id)
    setActionError(null)
    try {
      await notificationApi.markAsRead(id)
      await loadNotifications()
    } catch (actionFailure: unknown) {
      setActionError(errorMessage(actionFailure, 'Could not update this notification.'))
    } finally {
      setActionId(null)
    }
  }

  const handleDismiss = async (id: string) => {
    setActionId(id)
    setActionError(null)
    try {
      await notificationApi.markAsDismissed(id)
      await loadNotifications()
    } catch (actionFailure: unknown) {
      setActionError(errorMessage(actionFailure, 'Could not dismiss this notification.'))
    } finally {
      setActionId(null)
    }
  }

  const handleMarkAllRead = async () => {
    setMarkingAll(true)
    setActionError(null)
    try {
      await notificationApi.markAllAsRead()
      await loadNotifications()
    } catch (actionFailure: unknown) {
      setActionError(errorMessage(actionFailure, 'Could not mark notifications as read.'))
    } finally {
      setMarkingAll(false)
    }
  }

  return (
    <div className="animate-fade-in">
      <div className="page-hero flex flex-wrap items-end justify-between gap-3">
        <div>
          <div className="eyebrow">CAMPUS MESSAGES</div>
          <h1>Notifications</h1>
          <p>Notifications addressed to your signed-in account.</p>
        </div>
        <div className="flex items-center gap-2">
          <span className="text-[12px] text-[var(--color-muted)]" aria-live="polite">
            {unreadCount === null ? 'Unread count unavailable' : `${unreadCount} unread`}
          </span>
          <button
            type="button"
            className="btn btn-secondary text-[12px]"
            onClick={() => void loadNotifications()}
            disabled={loading}
          >
            <RefreshCw size={14} className={loading ? 'animate-spin' : ''} /> Refresh
          </button>
          <button
            type="button"
            className="btn btn-primary text-[12px]"
            onClick={() => void handleMarkAllRead()}
            disabled={markingAll || loading || unreadCount === 0}
          >
            {markingAll ? <Loader2 size={14} className="animate-spin" /> : <CheckCheck size={14} />}
            Mark all read
          </button>
        </div>
      </div>

      {error && (
        <div role="alert" className="mb-4 flex items-center gap-3 rounded-xl border border-red-200 bg-red-50 p-3 text-[13px] text-red-700 dark:border-red-500/20 dark:bg-red-500/10 dark:text-red-300">
          <CircleAlert size={16} className="shrink-0" />
          <span className="flex-1">{error}</span>
          <button type="button" className="btn btn-secondary text-[12px]" onClick={() => void loadNotifications()} disabled={loading}>Retry</button>
        </div>
      )}
      {actionError && (
        <div role="alert" className="mb-4 flex items-center gap-3 rounded-xl border border-red-200 bg-red-50 p-3 text-[13px] text-red-700 dark:border-red-500/20 dark:bg-red-500/10 dark:text-red-300">
          <CircleAlert size={16} className="shrink-0" />
          <span className="flex-1">{actionError}</span>
          <button type="button" className="icon-btn" aria-label="Dismiss error" onClick={() => setActionError(null)}><X size={14} /></button>
        </div>
      )}

      <div className="panel">
        {loading ? (
          <div className="panel-body flex items-center justify-center gap-2 py-10 text-[13px] text-[var(--color-muted)]" role="status">
            <Loader2 size={16} className="animate-spin" /> Loading notifications…
          </div>
        ) : items.length === 0 && !error ? (
          <div className="panel-body flex flex-col items-center gap-2 py-10 text-center text-[var(--color-muted)]">
            <Bell size={22} />
            <p className="text-[13px]">No notifications to show.</p>
          </div>
        ) : (
          items.map(item => (
            <article key={item.id} className={`flex flex-wrap items-start gap-4 border-b border-[var(--color-border)] p-4 last:border-b-0 ${item.status === 'UNREAD' ? 'bg-[var(--color-surface-2)]' : ''}`}>
              <div className={`mt-1.5 h-2 w-2 shrink-0 rounded-full ${item.priority === 'CRITICAL' || item.priority === 'HIGH' ? 'bg-red-500' : item.priority === 'MEDIUM' ? 'bg-amber-500' : 'bg-blue-500'}`} aria-hidden="true" />
              <div className="min-w-0 flex-1">
                <div className="mb-1 flex flex-wrap items-center gap-2">
                  <h2 className="text-[13px] font-bold">{item.title}</h2>
                  <span className="rounded-full bg-[var(--color-surface-3)] px-2 py-0.5 text-[10px] font-semibold">{item.priority}</span>
                  <span className="text-[10px] text-[var(--color-muted)]">{item.status.replace('_', ' ')}</span>
                </div>
                <p className="text-[12px] text-[var(--color-muted)]">{item.message}</p>
                <time className="mt-1 block text-[11px] text-[var(--color-muted)]" dateTime={item.createdAt}>{formatTimestamp(item.createdAt)}</time>
              </div>
              <div className="flex gap-2">
                {item.status === 'UNREAD' && (
                  <button type="button" className="btn btn-ghost text-[11px]" onClick={() => void handleMarkRead(item.id)} disabled={actionId !== null || markingAll}>
                    {actionId === item.id ? <Loader2 size={13} className="animate-spin" /> : <CheckCheck size={13} />} Mark read
                  </button>
                )}
                {item.status !== 'DISMISSED' && (
                  <button type="button" className="btn btn-ghost text-[11px]" onClick={() => void handleDismiss(item.id)} disabled={actionId !== null || markingAll}>
                    Dismiss
                  </button>
                )}
              </div>
            </article>
          ))
        )}
      </div>

      {totalPages > 1 && (
        <nav className="mt-4 flex items-center justify-between" aria-label="Notification pages">
          <button type="button" className="btn btn-secondary text-[12px]" onClick={() => setPage(current => Math.max(0, current - 1))} disabled={page === 0 || loading}>Previous</button>
          <span className="text-[12px] text-[var(--color-muted)]">Page {page + 1} of {totalPages}</span>
          <button type="button" className="btn btn-secondary text-[12px]" onClick={() => setPage(current => Math.min(totalPages - 1, current + 1))} disabled={page + 1 >= totalPages || loading}>Next</button>
        </nav>
      )}
    </div>
  )
})

export const GenericPage = memo(function GenericPage({ title }: { title: string }) {
  return (
    <DataUnavailable
      title={title}
      description={`The ${title} module does not have a live data integration in this application view yet. No sample metrics or recommendations are shown.`}
    />
  )
})

