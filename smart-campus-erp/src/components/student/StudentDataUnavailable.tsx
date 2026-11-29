export function StudentDataUnavailable({ section }: { section: string }) {
  return (
    <div role="alert" className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)]">
      <h1 className="text-xl font-bold text-[var(--color-text)]">{section} unavailable</h1>
      <p className="text-sm text-[var(--color-muted)] mt-2">
        We could not load this information from your student record. No sample values are being shown.
      </p>
      <button
        type="button"
        onClick={() => window.location.reload()}
        className="mt-4 px-4 py-2 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] text-sm font-semibold"
      >
        Reload portal
      </button>
    </div>
  )
}
