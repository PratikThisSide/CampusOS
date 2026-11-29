import { useState, useEffect, useCallback } from 'react';
import { documentApi, type PageResponse } from '../api/document';
import type {
  StudentDocument,
  DocumentCompleteness,
  DocumentDashboard,
} from '../types/document';

export function useMyDocuments() {
  const [data, setData] = useState<StudentDocument[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchDocs = useCallback(async () => {
    try {
      setIsLoading(true);
      setError(null);
      const res = await documentApi.getMyDocuments();
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch your documents');
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchDocs();
  }, [fetchDocs]);

  return { data, isLoading, error, refetch: fetchDocs };
}

export function useMyDocumentCompleteness() {
  const [data, setData] = useState<DocumentCompleteness | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchCompleteness = useCallback(async () => {
    try {
      setIsLoading(true);
      setError(null);
      const res = await documentApi.getMyCompleteness();
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch document completeness');
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchCompleteness();
  }, [fetchCompleteness]);

  return { data, isLoading, error, refetch: fetchCompleteness };
}

export function useDocumentDashboard() {
  const [data, setData] = useState<DocumentDashboard | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchDashboard = useCallback(async () => {
    try {
      setIsLoading(true);
      setError(null);
      const res = await documentApi.getDocumentDashboard();
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch document dashboard');
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchDashboard();
  }, [fetchDashboard]);

  return { data, isLoading, error, refetch: fetchDashboard };
}

export function usePendingDocuments(page = 0, size = 20) {
  const [data, setData] = useState<PageResponse<StudentDocument> | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchPending = useCallback(async () => {
    try {
      setIsLoading(true);
      setError(null);
      const res = await documentApi.getPendingRequests(page, size);
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch pending document requests');
    } finally {
      setIsLoading(false);
    }
  }, [page, size]);

  useEffect(() => {
    fetchPending();
  }, [fetchPending]);

  return { data, isLoading, error, refetch: fetchPending };
}

export function useStudentDocuments(studentId?: string) {
  const [docs, setDocs] = useState<StudentDocument[]>([]);
  const [completeness, setCompleteness] = useState<DocumentCompleteness | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchStudentData = useCallback(async () => {
    if (!studentId) return;
    try {
      setIsLoading(true);
      setError(null);
      const [d, c] = await Promise.all([
        documentApi.getStudentDocuments(studentId),
        documentApi.getStudentCompleteness(studentId),
      ]);
      setDocs(d);
      setCompleteness(c);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch student document profile');
    } finally {
      setIsLoading(false);
    }
  }, [studentId]);

  useEffect(() => {
    fetchStudentData();
  }, [fetchStudentData]);

  return { docs, completeness, isLoading, error, refetch: fetchStudentData };
}
