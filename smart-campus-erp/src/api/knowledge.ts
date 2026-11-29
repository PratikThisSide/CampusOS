import { api, type ApiPage } from '@/api/client'

export type DocumentType =
  | 'ACADEMIC_REGULATION'
  | 'ATTENDANCE_POLICY'
  | 'EXAMINATION_POLICY'
  | 'ADMINISTRATIVE_NOTICE'
  | 'SCHOLARSHIP_POLICY'
  | 'RESEARCH_POLICY'
  | 'ACADEMIC_CALENDAR'
  | 'OTHER'

export type DocumentStatus = 'READY' | 'PROCESSING' | 'FAILED'

export type EmbeddingStatus = 'NOT_EMBEDDED' | 'PROCESSING' | 'PARTIAL' | 'READY' | 'FAILED'

export interface KnowledgeDocument {
  id: string
  title: string
  documentType: string
  source: string | null
  version: string | null
  fileName: string
  mimeType: string
  fileSize: number
  checksum: string
  status: string
  uploadedBy: string | null
  errorMessage: string | null
  createdAt: string
  updatedAt: string
  chunkCount: number
  embeddedChunkCount: number
  embeddingStatus: EmbeddingStatus
}

export interface EmbedResult {
  documentId: string
  status: string
  embeddedChunks: number
  totalChunks: number
  dimension: number
  provider: string
  model: string
}

export interface KnowledgeChunk {
  id: string
  documentId: string
  chunkIndex: number
  content: string
  pageNumber: number | null
  section: string | null
  tokenCount: number
  createdAt: string
}

export type KnowledgePage = ApiPage<KnowledgeDocument>

class KnowledgeApi {
  private base = '/knowledge/documents'

  async listDocuments(page = 0, size = 20, sort = 'createdAt,desc'): Promise<KnowledgePage> {
    const sp = new URLSearchParams()
    sp.set('page', page.toString())
    sp.set('size', size.toString())
    if (sort) sp.set('sort', sort)
    return api.request<KnowledgePage>(`${this.base}?${sp.toString()}`)
  }

  async getDocument(id: string): Promise<KnowledgeDocument> {
    return api.request<KnowledgeDocument>(`${this.base}/${id}`)
  }

  async getChunks(id: string): Promise<KnowledgeChunk[]> {
    return api.request<KnowledgeChunk[]>(`${this.base}/${id}/chunks`)
  }

  async uploadDocument(
    file: File,
    title: string,
    documentType: string,
    source?: string,
    version?: string,
  ): Promise<KnowledgeDocument> {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('title', title)
    formData.append('documentType', documentType)
    if (source) formData.append('source', source)
    if (version) formData.append('version', version)

    const url = `${api['baseUrl']}${this.base}`
    const headers: Record<string, string> = {}
    const token = api['accessToken']
    if (token) headers['Authorization'] = `Bearer ${token}`

    const response = await fetch(url, {
      method: 'POST',
      headers,
      body: formData,
    })

    if (!response.ok) {
      const err = await response.json().catch(() => ({
        timestamp: new Date().toISOString(),
        status: response.status,
        code:
          response.status === 409
            ? 'DUPLICATE_RESOURCE'
            : response.status === 403
              ? 'FORBIDDEN'
              : response.status === 400
                ? 'BAD_REQUEST'
                : 'UNKNOWN',
        message: response.statusText,
        path: url,
        details: [],
      }))
      throw err
    }
    return response.json() as Promise<KnowledgeDocument>
  }

  async embedDocument(id: string): Promise<EmbedResult> {
    const url = `${api['baseUrl']}${this.base}/${id}/embed`
    const headers: Record<string, string> = {}
    const token = api['accessToken']
    if (token) headers['Authorization'] = `Bearer ${token}`

    const response = await fetch(url, {
      method: 'POST',
      headers,
    })

    if (!response.ok) {
      const err = await response.json().catch(() => ({
        timestamp: new Date().toISOString(),
        status: response.status,
        code:
          response.status === 403
            ? 'FORBIDDEN'
            : response.status === 400
              ? 'BAD_REQUEST'
              : response.status === 404
                ? 'NOT_FOUND'
                : response.status === 500
                  ? 'EMBEDDING_UNAVAILABLE'
                  : 'UNKNOWN',
        message:
          response.status === 500
            ? 'Local embedding service unavailable'
            : response.statusText,
        path: url,
        details: [],
      }))
      // Normalize 500 to friendly message if backend message is generic
      if (response.status === 500) {
        const msg = (err as { message?: string }).message ?? ''
        if (!msg || msg === response.statusText) {
          ;(err as { message: string }).message = 'Local embedding service unavailable'
        } else if (
          !msg.toLowerCase().includes('unavailable') &&
          !msg.toLowerCase().includes('gemini') &&
          !msg.toLowerCase().includes('embedding')
        ) {
          // keep original but ensure prefix indicates local service issue when appropriate
          // fallback to friendly if not already descriptive
        }
      }
      throw err
    }
    return response.json() as Promise<EmbedResult>
  }

  async searchKnowledge(
    query: string,
    topK = 3,
    minSimilarity = 0.6,
    documentId?: string,
  ): Promise<
    Array<{
      chunkId: string
      documentId: string
      documentTitle: string
      documentType: string
      content: string
      pageNumber: number | null
      section: string | null
      similarity: number
    }>
  > {
    return api.request(`${this.base}/search`, {
      method: 'POST',
      body: JSON.stringify({ query, topK, minSimilarity, documentId }),
    })
  }
}

export const knowledgeApi = new KnowledgeApi()

export const listDocuments = (page = 0, size = 20, sort = 'createdAt,desc'): Promise<KnowledgePage> =>
  knowledgeApi.listDocuments(page, size, sort)

export const getDocument = (id: string): Promise<KnowledgeDocument> => knowledgeApi.getDocument(id)

export const getChunks = (id: string): Promise<KnowledgeChunk[]> => knowledgeApi.getChunks(id)

export const uploadDocument = (
  file: File,
  title: string,
  documentType: string,
  source?: string,
  version?: string,
): Promise<KnowledgeDocument> => knowledgeApi.uploadDocument(file, title, documentType, source, version)

export const embedDocument = (id: string): Promise<EmbedResult> => knowledgeApi.embedDocument(id)

export const searchKnowledge = (
  query: string,
  topK = 3,
  minSimilarity = 0.6,
  documentId?: string,
) => knowledgeApi.searchKnowledge(query, topK, minSimilarity, documentId)

