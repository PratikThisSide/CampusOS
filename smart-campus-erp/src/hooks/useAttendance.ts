import { useState, useEffect, useCallback, useRef } from 'react'
import { attendanceApi } from '@/api/attendance'
import type { AttendanceSession, AttendanceRecord, AttendanceRosterItem, AttendanceSummary, AttendanceImport, AttendanceImportRecord, AttendanceConflict, Section, AcademicTerm, Course } from '@/types/attendance'

interface ApiPage<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  empty: boolean
}

export function useAttendanceSessions(params: {
  courseId?: string
  sectionId?: string
  facultyId?: string
  termId?: string
  status?: string
  page?: number
  size?: number
} = {}) {
  const { courseId, sectionId, facultyId, termId, status, page, size } = params
  const [data, setData] = useState<ApiPage<AttendanceSession> | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const abortRef = useRef<AbortController | null>(null)

  const fetch = useCallback(async () => {
    abortRef.current?.abort()
    const c = new AbortController()
    abortRef.current = c
    setLoading(true)
    setError(null)
    try {
      const result = await attendanceApi.listSessions({ courseId, sectionId, facultyId, termId, status, page, size })
      if (!c.signal.aborted) setData(result)
    } catch (err: unknown) {
      if (!c.signal.aborted) {
        const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to load sessions'
        setError(msg)
      }
    } finally {
      if (!c.signal.aborted) setLoading(false)
    }
  }, [courseId, sectionId, facultyId, termId, status, page, size])

  useEffect(() => {
    const t = setTimeout(fetch, 100)
    return () => {
      clearTimeout(t)
      abortRef.current?.abort()
    }
  }, [fetch])

  return { data, loading, error, refetch: fetch }
}

export function useAttendanceRecords(sessionId: string | null) {
  const [records, setRecords] = useState<AttendanceRecord[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const fetch = useCallback(async () => {
    if (!sessionId) return
    setLoading(true)
    setError(null)
    try {
      const result = await attendanceApi.getSessionRecords(sessionId, 0, 500)
      setRecords(result.content)
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to load records'
      setError(msg)
    } finally {
      setLoading(false)
    }
  }, [sessionId])

  useEffect(() => { fetch() }, [fetch])

  return { records, loading, error, refetch: fetch, setRecords }
}

export function useSessionRoster(sessionId: string | null) {
  const [records, setRecords] = useState<AttendanceRosterItem[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const fetch = useCallback(async () => {
    if (!sessionId) return
    setLoading(true)
    setError(null)
    try {
      const result = await attendanceApi.getSessionRoster(sessionId)
      setRecords(result)
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to load students'
      setError(msg)
    } finally {
      setLoading(false)
    }
  }, [sessionId])

  useEffect(() => { fetch() }, [fetch])

  return { records, loading, error, refetch: fetch, setRecords }
}

export function useSections(courseId?: string, termId?: string) {
  const [data, setData] = useState<Section[]>([])
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    if (!courseId && !termId) { setData([]); return }
    setLoading(true)
    attendanceApi.listSections(courseId, termId, 0, 100)
      .then(r => setData(r.content))
      .catch(() => setData([]))
      .finally(() => setLoading(false))
  }, [courseId, termId])

  return { data, loading }
}

export function useTerms() {
  const [data, setData] = useState<AcademicTerm[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    attendanceApi.listTerms(true)
      .then(setData)
      .catch(() => setData([]))
      .finally(() => setLoading(false))
  }, [])

  return { data, loading }
}

export function useCourses(departmentId?: string) {
  const [data, setData] = useState<Course[]>([])
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    setLoading(true)
    attendanceApi.listCourses(departmentId, 0, 100)
      .then(r => setData(r.content))
      .catch(() => setData([]))
      .finally(() => setLoading(false))
  }, [departmentId])

  return { data, loading }
}

export function useStudentAttendance(studentId: string | null) {
  const [records, setRecords] = useState<AttendanceRecord[]>([])
  const [summary, setSummary] = useState<AttendanceSummary | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const fetch = useCallback(async () => {
    if (!studentId) return
    setLoading(true)
    setError(null)
    try {
      const [recResult] = await Promise.all([
        attendanceApi.getStudentAttendance(studentId, 0, 200),
      ])
      setRecords(recResult.content)
      setSummary(null)
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to load attendance'
      setError(msg)
    } finally {
      setLoading(false)
    }
  }, [studentId])

  useEffect(() => { fetch() }, [fetch])

  return { records, summary, loading, error, refetch: fetch }
}

export function useImportDetail(importId: string | null) {
  const [importData, setImportData] = useState<AttendanceImport | null>(null)
  const [records, setRecords] = useState<AttendanceImportRecord[]>([])
  const [conflicts, setConflicts] = useState<AttendanceConflict[]>([])
  const [loading, setLoading] = useState(false)

  const fetch = useCallback(async () => {
    if (!importId) return
    setLoading(true)
    try {
      const [imp, recs, confs] = await Promise.all([
        attendanceApi.getImport(importId),
        attendanceApi.getImportRecords(importId),
        attendanceApi.getImportConflicts(importId),
      ])
      setImportData(imp)
      setRecords(recs)
      setConflicts(confs)
    } catch { /* noop */ }
    finally { setLoading(false) }
  }, [importId])

  useEffect(() => { fetch() }, [fetch])

  return { importData, records, conflicts, loading, refetch: fetch }
}
