export const API_BASE_URL = 'http://localhost:8127/api'

export function buildLoveAppChatSseUrl(message: string, chatId: string) {
  const base = API_BASE_URL
  return `${base}/ai/love_app/chat/sse?message=${encodeURIComponent(message)}&chatId=${encodeURIComponent(chatId)}`
}

export function buildManusChatSseUrl(message: string) {
  const base = API_BASE_URL
  return `${base}/ai/manus/chat?message=${encodeURIComponent(message)}`
}

