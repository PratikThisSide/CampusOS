import { useState, useEffect, useCallback } from 'react'
import { api, type DepartmentDTO } from '@/api/client'

export function useDepartments() {
  const [data, setData] = useState<DepartmentDTO[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const fetchData = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const result = await api.getDepartments()
      setData(result.content)
    } catch (err: unknown) {
      if (err && typeof err === 'object' && 'status' in err) {
        const apiErr = err as { status: number; message: string }
        setError(`API Error ${apiErr.status}: ${apiErr.message}`)
      } else {
        setError('Unable to connect to backend.')
      }
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchData()
  }, [fetchData])

  return { data, loading, error, refetch: fetchData }
}
