import { useState } from 'react'
import { Bot, Send, Sparkles } from 'lucide-react'
import { studentPortalApi } from '@/api/studentPortal'

interface ChatMessage {
  sender: 'user' | 'ai'
  text: string
  citations?: string[]
  isGrounded?: boolean
}

export function StudentAiAssistantView() {
  const [messages, setMessages] = useState<ChatMessage[]>([])
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)

  const handleSend = async (questionText?: string) => {
    const q = questionText || input.trim()
    if (!q || loading) return

    setMessages((prev) => [...prev, { sender: 'user', text: q }])
    if (!questionText) setInput('')
    setLoading(true)

    try {
      const res = await studentPortalApi.askAiAssistant(q)
      setMessages((prev) => [
        ...prev,
        {
          sender: 'ai',
          text: res.answer,
          citations: res.citations,
          isGrounded: res.isGrounded,
        },
      ])
    } catch {
      setMessages((prev) => [
        ...prev,
        {
          sender: 'ai',
          text: 'Sorry, I encountered an issue retrieving authoritative information. Please consult your academic advisor.',
          isGrounded: false,
        },
      ])
    } finally {
      setLoading(false)
    }
  }

  const quickPrompts = [
    'What is my current CGPA and credit completion?',
    'What is the university minimum attendance requirement?',
    'What does my attendance margin say?',
    'What is my weekly focus plan?',
  ]

  return (
    <div className="space-y-6 animate-fade-in pb-12 max-w-4xl mx-auto">
      {/* Header */}
      <div className="p-6 rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] flex items-center justify-between">
        <div className="flex items-center gap-3">
          <div className="w-10 h-10 rounded-xl bg-[var(--color-accent)]/15 text-[var(--color-accent)] flex items-center justify-center">
            <Bot size={22} />
          </div>
          <div>
            <h1 className="text-xl font-bold text-[var(--color-text)]">My Academic Assistant</h1>
            <p className="text-xs text-[var(--color-muted)]">
              Personal answers use your authorized student record. Policy answers require available indexed sources; all advice is non-authoritative.
            </p>
          </div>
        </div>
        <span className="px-3 py-1 rounded-full text-xs font-semibold bg-emerald-500/15 text-emerald-400 border border-emerald-500/30">
          Advisory only
        </span>
      </div>

      {/* Suggested Prompts */}
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
        {quickPrompts.map((p) => (
          <button
            key={p}
            onClick={() => handleSend(p)}
            className="p-3 rounded-xl bg-[var(--color-surface-2)] border border-[var(--color-border)] text-left text-xs font-medium text-[var(--color-text)] hover:border-[var(--color-accent)]/40 hover:bg-[var(--color-surface-3)] transition-colors flex items-center justify-between"
          >
            <span>{p}</span>
            <Sparkles size={13} className="text-[var(--color-accent)]" />
          </button>
        ))}
      </div>

      {/* Chat Area */}
      <div className="rounded-2xl bg-[var(--color-surface)] border border-[var(--color-border)] overflow-hidden flex flex-col h-[480px]">
        <div className="flex-1 overflow-y-auto p-5 space-y-4">
          {messages.length === 0 && !loading && (
            <p className="text-sm text-[var(--color-muted)]">
              Ask about your academic records or an indexed institutional policy. The assistant will say when the required data or source is unavailable.
            </p>
          )}
          {messages.map((m, idx) => (
            <div
              key={idx}
              className={`flex flex-col ${m.sender === 'user' ? 'items-end' : 'items-start'}`}
            >
              <div
                className={`max-w-[85%] p-4 rounded-2xl text-xs leading-relaxed ${
                  m.sender === 'user'
                    ? 'bg-[var(--color-accent)] text-white rounded-br-none'
                    : 'bg-[var(--color-surface-2)] border border-[var(--color-border)] text-[var(--color-text)] rounded-bl-none'
                }`}
              >
                <div className="whitespace-pre-line">{m.text}</div>

                {m.citations && m.citations.length > 0 && (
                  <div className="mt-3 pt-2.5 border-t border-[var(--color-border)] space-y-1">
                    <div className="text-[10px] font-bold text-[var(--color-muted)] uppercase tracking-wider">
                      Authoritative Sources:
                    </div>
                    <div className="flex flex-wrap gap-1">
                      {m.citations.map((c, i) => (
                        <span
                          key={i}
                          className="inline-block px-2 py-0.5 rounded bg-[var(--color-surface-3)] font-mono text-[10px] text-[var(--color-text)]"
                        >
                          {c}
                        </span>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            </div>
          ))}
          {loading && (
            <div className="flex items-center gap-2 p-3 text-xs text-[var(--color-muted)]">
              <div className="w-4 h-4 rounded-full border-2 border-[var(--color-accent)] border-t-transparent animate-spin" />
              <span>Grounded Copilot is analyzing your personal facts...</span>
            </div>
          )}
        </div>

        {/* Input Bar */}
        <div className="p-3 border-t border-[var(--color-border)] bg-[var(--color-surface-2)] flex items-center gap-2">
          <input
            type="text"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && handleSend()}
            placeholder="Ask anything about your courses, grades, attendance or policies..."
            className="flex-1 bg-[var(--color-surface)] border border-[var(--color-border)] rounded-xl px-4 py-2.5 text-xs text-[var(--color-text)] focus:border-[var(--color-accent)] outline-none"
          />
          <button
            onClick={() => handleSend()}
            disabled={!input.trim() || loading}
            className="p-2.5 rounded-xl bg-[var(--color-accent)] text-white hover:opacity-95 disabled:opacity-40 transition-opacity"
          >
            <Send size={16} />
          </button>
        </div>
      </div>
    </div>
  )
}
