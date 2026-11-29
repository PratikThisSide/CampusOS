import { useState, useEffect, useCallback } from 'react'
import { timetableApi } from '@/api/timetable'
import type {
  Classroom,
  TimeSlot,
  TimetableGrid,
  TimetableConflict,
  ClashDetectionSummary,
  ResolveConflictPayload,
} from '@/types/timetable'

export function useTimetableGrid(params: {
  viewMode: 'SECTION' | 'FACULTY' | 'CLASSROOM'
  targetId: string
  termId?: string
}) {
  const [grid, setGrid] = useState<TimetableGrid | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const fetchGrid = useCallback(async () => {
    if (!params.targetId) {
      setGrid(null)
      return
    }

    setLoading(true)
    setError(null)
    try {
      let data: TimetableGrid
      if (params.viewMode === 'FACULTY') {
        data = await timetableApi.getFacultyGrid(params.targetId, params.termId)
      } else if (params.viewMode === 'CLASSROOM') {
        data = await timetableApi.getClassroomGrid(params.targetId, params.termId)
      } else {
        data = await timetableApi.getSectionGrid(params.targetId, params.termId)
      }
      setGrid(data)
    } catch (err: unknown) {
      const message = err instanceof Error ? err.message : 'Failed to fetch timetable'
      setError(message)
    } finally {
      setLoading(false)
    }
  }, [params.viewMode, params.targetId, params.termId])

  useEffect(() => {
    fetchGrid()
  }, [fetchGrid])

  return { grid, loading, error, refetch: fetchGrid }
}

export function useClassrooms() {
  const [classrooms, setClassrooms] = useState<Classroom[]>([])
  const [loading, setLoading] = useState(false)

  const fetchClassrooms = useCallback(async () => {
    setLoading(true)
    try {
      const data = await timetableApi.getClassrooms()
      setClassrooms(data)
    } catch (err) {
      console.error('Failed to load classrooms', err)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchClassrooms()
  }, [fetchClassrooms])

  return { classrooms, loading, refetch: fetchClassrooms }
}

export function useTimeSlots() {
  const [timeSlots, setTimeSlots] = useState<TimeSlot[]>([])
  const [loading, setLoading] = useState(false)

  const fetchSlots = useCallback(async () => {
    setLoading(true)
    try {
      const data = await timetableApi.getTimeSlots()
      setTimeSlots(data)
    } catch (err) {
      console.error('Failed to load time slots', err)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchSlots()
  }, [fetchSlots])

  return { timeSlots, loading, refetch: fetchSlots }
}

export function useTimetableConflicts(termId?: string) {
  const [conflicts, setConflicts] = useState<TimetableConflict[]>([])
  const [loading, setLoading] = useState(false)
  const [detecting, setDetecting] = useState(false)

  const fetchConflicts = useCallback(async () => {
    setLoading(true)
    try {
      const data = await timetableApi.getConflicts(termId, 'DETECTED')
      setConflicts(data)
    } catch (err) {
      console.error('Failed to load conflicts', err)
    } finally {
      setLoading(false)
    }
  }, [termId])

  const runAudit = useCallback(async (): Promise<ClashDetectionSummary | null> => {
    setDetecting(true)
    try {
      const summary = await timetableApi.detectConflicts(termId)
      setConflicts(summary.conflicts || [])
      return summary
    } catch (err) {
      console.error('Failed to run clash audit', err)
      return null
    } finally {
      setDetecting(false)
    }
  }, [termId])

  const resolveConflict = useCallback(
    async (conflictId: string, payload: ResolveConflictPayload) => {
      const result = await timetableApi.resolveConflict(conflictId, payload)
      await fetchConflicts()
      return result
    },
    [fetchConflicts]
  )

  useEffect(() => {
    fetchConflicts()
  }, [fetchConflicts])

  return {
    conflicts,
    loading,
    detecting,
    refetch: fetchConflicts,
    runAudit,
    resolveConflict,
  }
}
