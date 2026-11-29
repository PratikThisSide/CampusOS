import { useEffect, useMemo, useState } from 'react'
import { Clock, MapPin } from 'lucide-react'
import { studentPortalApi, type StudentTimetableEntry } from '@/api/studentPortal'
import { StudentDataUnavailable } from '../StudentDataUnavailable'

const dayOrder = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']

function displayDay(day: string) {
  return day.charAt(0) + day.slice(1).toLowerCase()
}

function displayTime(time: string) {
  return time.slice(0, 5)
}

export function StudentTimetableView() {
  const [entries, setEntries] = useState<StudentTimetableEntry[]>([])
  const [selectedDay, setSelectedDay] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)
  const [failed, setFailed] = useState(false)

  useEffect(() => {
    let active = true
    studentPortalApi.getTimetable()
      .then((items) => { if (active) setEntries(items) })
      .catch(() => { if (active) setFailed(true) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [])

  const days = useMemo(() => [...new Set(entries.map((entry) => entry.dayOfWeek))]
    .sort((a, b) => dayOrder.indexOf(a) - dayOrder.indexOf(b)), [entries])
  const activeDay = selectedDay && days.includes(selectedDay) ? selectedDay : days[0]
  const dayEntries = entries.filter((entry) => entry.dayOfWeek === activeDay)

  if (loading) return <div className="p-6 text-sm text-[var(--color-muted)]">Loading published timetable…</div>
  if (failed) return <StudentDataUnavailable section="Student timetable" />

  const currentTerm = entries[0]?.termName
  const currentSection = entries[0]?.sectionName

  return (
    <div className="space-y-6 animate-fade-in pb-12">
      <div className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] flex flex-col md:flex-row md:items-center md:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-black tracking-tight text-[var(--color-text)]">My Academic Timetable</h1>
          <p className="text-xs md:text-sm text-[var(--color-muted)] mt-1">
            {currentTerm ? `${currentTerm}${currentSection ? ` · Section ${currentSection}` : ''}` : 'Published classes for your active enrollments'}
          </p>
        </div>
        {days.length > 0 && (
          <div className="flex flex-wrap gap-1.5 p-1 bg-[var(--color-surface-2)] border border-[var(--color-border)] rounded-xl self-start md:self-auto">
            {days.map((day) => (
              <button key={day} type="button" onClick={() => setSelectedDay(day)}
                className={`px-3 py-1.5 rounded-lg text-xs font-semibold transition-all ${activeDay === day ? 'bg-[var(--color-accent)] text-white' : 'text-[var(--color-muted)] hover:text-[var(--color-text)]'}`}>
                {displayDay(day)}
              </button>
            ))}
          </div>
        )}
      </div>

      {entries.length === 0 ? (
        <div className="p-8 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] text-center">
          <Clock className="mx-auto mb-3 text-[var(--color-muted)]" size={22} />
          <p className="text-sm font-semibold text-[var(--color-text)]">No timetable entries published</p>
          <p className="text-xs text-[var(--color-muted)] mt-1">Classes will appear here when a timetable is published for your enrolled section.</p>
        </div>
      ) : (
        <div className="space-y-3">
          {dayEntries.map((entry) => (
            <div key={entry.id} className="p-4 rounded-2xl border bg-[var(--color-surface)] border-[var(--color-border)] flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
              <div className="flex items-start gap-4">
                <div className="min-w-28 flex items-center gap-1.5 text-xs font-mono font-bold text-[var(--color-muted)]">
                  <Clock size={14} className="text-[var(--color-accent)]" />
                  <span>{displayTime(entry.startTime)} – {displayTime(entry.endTime)}</span>
                </div>
                <div>
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="font-mono font-bold text-xs text-[var(--color-accent)]">{entry.courseCode ?? 'Course code unavailable'}</span>
                    <span className="text-xs font-bold text-[var(--color-text)]">{entry.courseName ?? 'Course title unavailable'}</span>
                  </div>
                  {entry.facultyName && <div className="text-[11px] text-[var(--color-muted)] mt-1">{entry.facultyName}</div>}
                </div>
              </div>
              {(entry.roomNumber || entry.building) && (
                <div className="flex items-center gap-1.5 text-[11px] text-[var(--color-muted)] sm:pl-3">
                  <MapPin size={12} />
                  <span>{[entry.roomNumber, entry.building].filter(Boolean).join(' · ')}</span>
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
