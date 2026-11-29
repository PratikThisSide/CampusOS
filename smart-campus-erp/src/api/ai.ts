import { api } from '@/api/client'

export interface AiChatRequest {
  message: string
  conversationId?: string
  pageContext?: string
}

export interface AiChatResponse {
  answer: string
  sources: Array<{ title: string; section: string; page: string; chunkId: string }>
  actions: Array<{ type: string; description: string; status: string }>
  metadata: { provider: string; model: string; latencyMs: number; success: boolean; error: string | null }
}

export async function aiChat(req: AiChatRequest): Promise<AiChatResponse> {
  return api.request<AiChatResponse>('/ai/chat', {
    method: 'POST',
    body: JSON.stringify(req),
  })
}
