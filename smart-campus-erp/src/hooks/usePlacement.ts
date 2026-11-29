import { useState, useEffect, useCallback } from 'react';
import { placementApi, type PageResponse } from '../api/placement';
import type {
  PlacementDashboardDTO,
  StudentPlacementSummaryDTO,
  CompanyDTO,
  PlacementDriveDTO,
  PlacementApplicationDTO,
  PlacementOfferDTO,
  StudentSkillProfileDTO,
  PlacementAuditLogDTO,
  CompanyTier,
  DriveStatus,
  ApplicationStage,
  OfferStatus,
} from '../types/placement';

export function usePlacementDashboard(enabled = true) {
  const [data, setData] = useState<PlacementDashboardDTO | null>(null);
  const [isLoading, setIsLoading] = useState(enabled);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    if (!enabled) {
      setIsLoading(false);
      setError(null);
      setData(null);
      return;
    }
    setIsLoading(true);
    setError(null);
    try {
      const res = await placementApi.getDashboard();
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch placement dashboard');
    } finally {
      setIsLoading(false);
    }
  }, [enabled]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useMyPlacementSummary() {
  const [data, setData] = useState<StudentPlacementSummaryDTO | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await placementApi.getMySummary();
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch student placement summary');
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function usePlacementDrives(status?: DriveStatus, page = 0, size = 20) {
  const [data, setData] = useState<PageResponse<PlacementDriveDTO> | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await placementApi.listDrives(status, page, size);
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch placement drives');
    } finally {
      setIsLoading(false);
    }
  }, [status, page, size]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useCompanies(tier?: CompanyTier, page = 0, size = 20) {
  const [data, setData] = useState<PageResponse<CompanyDTO> | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await placementApi.listCompanies(tier, page, size);
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch company directory');
    } finally {
      setIsLoading(false);
    }
  }, [tier, page, size]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function usePlacementApplications(driveId?: string, stage?: ApplicationStage, page = 0, size = 20) {
  const [data, setData] = useState<PageResponse<PlacementApplicationDTO> | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await placementApi.listApplications(driveId, stage, page, size);
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch placement applications');
    } finally {
      setIsLoading(false);
    }
  }, [driveId, stage, page, size]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function usePlacementOffers(status?: OfferStatus, page = 0, size = 20) {
  const [data, setData] = useState<PageResponse<PlacementOfferDTO> | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await placementApi.listOffers(status, page, size);
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch placement offers');
    } finally {
      setIsLoading(false);
    }
  }, [status, page, size]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function useMySkillProfile() {
  const [data, setData] = useState<StudentSkillProfileDTO | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await placementApi.getMySkillProfile();
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch student skill profile');
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}

export function usePlacementAuditLogs(page = 0, size = 20) {
  const [data, setData] = useState<PageResponse<PlacementAuditLogDTO> | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const refetch = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const res = await placementApi.getAuditLogs(page, size);
      setData(res);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Failed to fetch placement audit logs');
    } finally {
      setIsLoading(false);
    }
  }, [page, size]);

  useEffect(() => {
    refetch();
  }, [refetch]);

  return { data, isLoading, error, refetch };
}
