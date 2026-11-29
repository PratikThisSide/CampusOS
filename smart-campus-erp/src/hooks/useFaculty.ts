import { useState, useEffect, useCallback, useRef } from 'react'
import { api, type ApiPage, type FacultyDTO } from '@/api/client'

interface UseFacultyParams {
  search?: string
  departmentId?: string
  status?: string
  page?: number
  size?: number
}

export function useFaculty(params: UseFacultyParams = {}) {
  const [data, setData] = useState<ApiPage<FacultyDTO> | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const abortRef = useRef<AbortController | null>(null)
  const { search, departmentId, status, page, size } = params

  const fetchData = useCallback(async () => {
    abortRef.current?.abort()
    const controller = new AbortController()
    abortRef.current = controller

    setLoading(true)
    setError(null)

    try {
      const result = await api.getFaculty({ search, departmentId, status, page, size })
      if (!controller.signal.aborted) {
        setData(result)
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
  }, [search, departmentId, status, page, size])

  useEffect(() => {
    const timeout = setTimeout(fetchData, 300)
    return () => {
      clearTimeout(timeout)
      abortRef.current?.abort()
    }
  }, [fetchData])

  return { data, loading, error, refetch: fetchData }
}
