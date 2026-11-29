import { useState, useEffect, useCallback, useRef } from 'react'
import { api, type ApiPage, type StudentDTO, type StudentSummaryDTO } from '@/api/client'

interface UseStudentsParams {
  search?: string
  departmentId?: string
  semester?: number
  section?: string
  status?: string
  page?: number
  size?: number
  sort?: string
}

interface UseStudentsResult {
  data: ApiPage<StudentDTO> | null
  summary: StudentSummaryDTO | null
  loading: boolean
  error: string | null
  refetch: () => void
}

export function useStudents(params: UseStudentsParams = {}): UseStudentsResult {
  const [data, setData] = useState<ApiPage<StudentDTO> | null>(null)
  const [summary, setSummary] = useState<StudentSummaryDTO | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const abortRef = useRef<AbortController | null>(null)
  const { search, departmentId, semester, section, status, page, size, sort } = params

  const fetchData = useCallback(async () => {
    abortRef.current?.abort()
    const controller = new AbortController()
    abortRef.current = controller

    setLoading(true)
    setError(null)

    try {
      const [students, summaryData] = await Promise.all([
        api.getStudents({ search, departmentId, semester, section, status, page, size, sort }),
        api.getStudentSummary().catch(() => null),
      ])

      if (!controller.signal.aborted) {
        setData(students)
        if (summaryData) setSummary(summaryData)
      }
    } catch (err: unknown) {
      if (!controller.signal.aborted) {
        if (err && typeof err === 'object' && 'status' in err) {
          const apiErr = err as { status: number; message: string }
          setError(`API Error ${apiErr.status}: ${apiErr.message}`)
        } else {
          setError('Unable to connect to backend. Using offline mode.')
        }
      }
    } finally {
      if (!controller.signal.aborted) {
        setLoading(false)
      }
    }
  }, [search, departmentId, semester, section, status, page, size, sort])

  useEffect(() => {
    const timeout = setTimeout(fetchData, 300)
    return () => {
      clearTimeout(timeout)
      abortRef.current?.abort()
    }
  }, [fetchData])

  return { data, summary, loading, error, refetch: fetchData }
}
