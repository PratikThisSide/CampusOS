import { clsx, type ClassValue } from 'clsx'

export function cn(...inputs: ClassValue[]) {
  return clsx(inputs)
}

export function formatCurrency(amount: number): string {
  if (amount >= 100000) {
    return `₹${(amount / 100000).toFixed(2)}L`
  }
  return `₹${amount.toLocaleString('en-IN')}`
}

export function getRiskColor(score: number): string {
  if (score >= 80) return 'text-red-500'
  if (score >= 60) return 'text-amber-500'
  if (score >= 40) return 'text-yellow-500'
  return 'text-emerald-500'
}

export function getRiskBg(score: number): string {
  if (score >= 80) return 'bg-red-500/10'
  if (score >= 60) return 'bg-amber-500/10'
  if (score >= 40) return 'bg-yellow-500/10'
  return 'bg-emerald-500/10'
}

export function getSeverityColor(severity: string): string {
  switch (severity) {
    case 'critical': case 'high': return 'text-red-500'
    case 'warning': case 'medium': return 'text-amber-500'
    case 'info': case 'low': return 'text-blue-500'
    case 'success': return 'text-emerald-500'
    default: return 'text-zinc-500'
  }
}

export function getSeverityBg(severity: string): string {
  switch (severity) {
    case 'critical': case 'high': return 'bg-red-500/10 text-red-600 dark:text-red-400'
    case 'warning': case 'medium': return 'bg-amber-500/10 text-amber-600 dark:text-amber-400'
    case 'info': case 'low': return 'bg-blue-500/10 text-blue-600 dark:text-blue-400'
    case 'success': return 'bg-emerald-500/10 text-emerald-600 dark:text-emerald-400'
    default: return 'bg-zinc-500/10 text-zinc-600 dark:text-zinc-400'
  }
}

export function getTimeGreeting(): string {
  const hour = new Date().getHours()
  if (hour < 12) return 'Good morning'
  if (hour < 17) return 'Good afternoon'
  return 'Good evening'
}
