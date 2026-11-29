import { useState, useEffect, useCallback } from 'react'
import { examApi } from '@/api/exam'
import type {
  ExamDTO,
  ExamStatus,
  MarksEntryRowDTO,
  BatchMarksEntryRequest,
  ExamResultDTO,
  StudentTranscriptDTO,
  ExamAnalyticsDTO,
  AcademicRiskStudentDTO,
} from '@/types/exam'

export function useExamsList(params?: {
  search?: string
  academicTermId?: string
  status?: ExamStatus
  page?: number
  size?: number
}) {
  const { search, academicTermId, status, page, size } = params ?? {}
  const [data, setData] = useState<{ content: ExamDTO[]; totalElements: number; totalPages: number } | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const fetchExams = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const res = await examApi.listExams({ search, academicTermId, status, page, size })
      setData(res)
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to fetch exams'
      setError(msg)
    } finally {
      setLoading(false)
    }
  }, [search, academicTermId, status, page, size])

  useEffect(() => {
    fetchExams()
  }, [fetchExams])

  return { data, loading, error, refetch: fetchExams }
}

export function useExamOverview() {
  const [overview, setOverview] = useState<Record<string, number>>({})
  const [loading, setLoading] = useState(true)

  const fetch = useCallback(async () => {
    setLoading(true)
    try {
      const res = await examApi.getOverview()
      setOverview(res)
    } catch (err) {
      console.error(err)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetch()
  }, [fetch])

  return { overview, loading, refetch: fetch }
}

export function useExamMarks(examId?: string) {
  const [marksGrid, setMarksGrid] = useState<MarksEntryRowDTO[]>([])
  const [loading, setLoading] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const fetchGrid = useCallback(async () => {
    if (!examId) return
    setLoading(true)
    setError(null)
    try {
      const grid = await examApi.getMarksGrid(examId)
      setMarksGrid(grid)
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to load marks grid'
      setError(msg)
    } finally {
      setLoading(false)
    }
  }, [examId])

  useEffect(() => {
    fetchGrid()
  }, [fetchGrid])

  const submitBatch = async (payload: BatchMarksEntryRequest): Promise<ExamResultDTO[]> => {
    if (!examId) throw new Error('Exam ID required')
    setSaving(true)
    setError(null)
    try {
      const res = await examApi.submitBatchMarks(examId, payload)
      await fetchGrid()
      return res
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to submit marks'
      setError(msg)
      throw err
    } finally {
      setSaving(false)
    }
  }

  return { marksGrid, setMarksGrid, loading, saving, error, refetch: fetchGrid, submitBatch }
}

export function useStudentTranscript(studentId?: string) {
  const [transcript, setTranscript] = useState<StudentTranscriptDTO | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const fetch = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const res = studentId ? await examApi.getStudentTranscript(studentId) : await examApi.getMyTranscript()
      setTranscript(res)
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to fetch transcript'
      setError(msg)
    } finally {
      setLoading(false)
    }
  }, [studentId])

  useEffect(() => {
    fetch()
  }, [fetch])

  return { transcript, loading, error, refetch: fetch }
}

export function useAcademicRiskStudents(termId?: string, threshold?: number) {
  const [riskStudents, setRiskStudents] = useState<AcademicRiskStudentDTO[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const fetch = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const list = await examApi.getAcademicRiskStudents(termId, threshold)
      setRiskStudents(list)
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to load risk students'
      setError(msg)
    } finally {
      setLoading(false)
    }
  }, [termId, threshold])

  useEffect(() => {
    fetch()
  }, [fetch])

  return { riskStudents, loading, error, refetch: fetch }
}

export function useExamAnalytics(examId?: string) {
  const [analytics, setAnalytics] = useState<ExamAnalyticsDTO | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const fetch = useCallback(async () => {
    if (!examId) return
    setLoading(true)
    setError(null)
    try {
      const res = await examApi.getExamAnalytics(examId)
      setAnalytics(res)
    } catch (err: unknown) {
      const msg = err && typeof err === 'object' && 'message' in err ? String((err as { message: unknown }).message) : 'Failed to load exam analytics'
      setError(msg)
    } finally {
      setLoading(false)
    }
  }, [examId])

  useEffect(() => {
    fetch()
  }, [fetch])

  return { analytics, loading, error, refetch: fetch }
}
