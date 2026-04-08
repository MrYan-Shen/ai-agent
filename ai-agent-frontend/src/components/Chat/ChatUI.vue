<template>
  <div class="page chat-page">
    <div class="chat-header">
      <h1 class="chat-title">{{ title }}</h1>
      <div v-if="needsChatId" class="meta">chatId: {{ chatId }}</div>
    </div>

    <div class="chat-window" ref="chatWindowRef">
      <div
        v-for="m in messages"
        :key="m.id"
        class="chat-row"
        :class="m.role"
      >
        <template v-if="m.role === 'ai'">
          <div class="avatar ai">{{ aiAvatarText }}</div>
          <div class="bubble" :class="m.role">{{ m.text }}</div>
        </template>
        <template v-else>
          <div class="bubble" :class="m.role">{{ m.text }}</div>
          <div class="avatar user">{{ userAvatarText }}</div>
        </template>
      </div>
    </div>

    <div class="chat-composer">
      <textarea
        v-model="input"
        class="composer-input"
        :disabled="isStreaming"
        :placeholder="inputPlaceholder"
        @keydown="onKeyDown"
      ></textarea>
      <button
        class="btn primary"
        :disabled="isStreaming || !input.trim()"
        @click="sendMessage"
      >
        发送
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'

import type { ChatMessage, ChatRole } from '../../types/chat'
import { streamSseText } from '../../utils/sse'

const props = defineProps<{
  title: string
  needsChatId?: boolean
  inputPlaceholder?: string
  buildUrl: (message: string, chatId?: string) => string
  renderMode?: 'love' | 'manus'
  aiAvatarText?: string
  userAvatarText?: string
}>()

const needsChatId = computed(() => props.needsChatId === true)
const renderMode = computed(() => props.renderMode ?? 'love')
const aiAvatarText = computed(() => props.aiAvatarText ?? 'AI')
const userAvatarText = computed(() => props.userAvatarText ?? '你')

const chatWindowRef = ref<HTMLDivElement | null>(null)
const input = ref('')
const isStreaming = ref(false)
const messages = ref<ChatMessage[]>([])
const chatId = ref('')

let abortController: AbortController | null = null

const inputPlaceholder = computed(() => props.inputPlaceholder ?? '请输入内容，然后按回车发送')

const scrollToBottom = async () => {
  await nextTick()
  const el = chatWindowRef.value
  if (!el) return
  el.scrollTop = el.scrollHeight
}

watch(
  () => messages.value.length,
  () => {
    void scrollToBottom()
  }
)

const createChatId = () => {
  // Use crypto.randomUUID when available.
  // eslint-disable-next-line @typescript-eslint/no-unnecessary-condition
  if (typeof crypto !== 'undefined' && 'randomUUID' in crypto) return (crypto as any).randomUUID()
  return `chat_${Date.now()}_${Math.random().toString(16).slice(2)}`
}

if (needsChatId.value) {
  chatId.value = createChatId()
}

onMounted(() => {
  // no-op: chatId is generated eagerly above
})

onBeforeUnmount(() => {
  abortController?.abort()
})

const appendAiChunk = (chunk: string) => {
  const last = messages.value[messages.value.length - 1]
  if (!last) return
  if (last.role !== 'ai') return
  last.text += chunk
}

let currentStepNumber: string | null = null

const appendManusChunk = (chunk: string) => {
  const last = messages.value[messages.value.length - 1]
  const safeChunk = chunk.replace(/\r/g, '')
  const trimmed = safeChunk.trimStart()
  if (!trimmed) return

  const stepMatch = trimmed.match(/^Step(\d+):\s*(.*)$/)
  if (stepMatch) {
    const stepNum = stepMatch[1]
    currentStepNumber = stepNum

    // If we still have the initial placeholder AI bubble, reuse it.
    if (last?.role === 'ai' && last.text.trim() === '') {
      last.text = safeChunk
      return
    }

    // Otherwise, start a new bubble for each step.
    messages.value.push({
      id: `ai_${Date.now()}_${Math.random().toString(16).slice(2)}`,
      role: 'ai' as ChatRole,
      text: safeChunk
    })
    return
  }

  // Continuation lines for the current step.
  if (last?.role === 'ai') {
    if (last.text.length > 0 && !last.text.endsWith('\n')) last.text += '\n'
    last.text += safeChunk
    return
  }

  // In case we receive continuation content before any StepN bubble (unexpected).
  messages.value.push({
    id: `ai_${Date.now()}_${Math.random().toString(16).slice(2)}`,
    role: 'ai' as ChatRole,
    text: safeChunk
  })
}

const sendMessage = async () => {
  const content = input.value.trim()
  if (!content || isStreaming.value) return

  if (needsChatId.value && !chatId.value) chatId.value = createChatId()

  // Cancel any inflight stream.
  abortController?.abort()
  abortController = new AbortController()

  const userMsg: ChatMessage = {
    id: `user_${Date.now()}_${Math.random().toString(16).slice(2)}`,
    role: 'user' as ChatRole,
    text: content
  }

  messages.value.push(userMsg)
  // Manus mode: wait for the first `StepN:` before creating AI bubbles.
  if (renderMode.value !== 'manus') {
    const aiMsg: ChatMessage = {
      id: `ai_${Date.now()}_${Math.random().toString(16).slice(2)}`,
      role: 'ai' as ChatRole,
      text: ''
    }
    messages.value.push(aiMsg)
  }
  input.value = ''
  isStreaming.value = true
  currentStepNumber = null

  const url = props.buildUrl(content, needsChatId.value ? chatId.value : undefined)

  try {
    await streamSseText(url, {
      signal: abortController.signal,
      onData: (chunk) => {
        if (renderMode.value === 'manus') {
          appendManusChunk(chunk)
        } else {
          // LoveApp: keep the original behavior: append to a single AI bubble.
          appendAiChunk(chunk)
        }
      },
      onError: () => {
        // handled by catch below
      }
    })
  } catch (err) {
    if (renderMode.value === 'manus') {
      messages.value.push({
        id: `ai_${Date.now()}_${Math.random().toString(16).slice(2)}`,
        role: 'ai' as ChatRole,
        text: `[stream error: ${String((err as any)?.message ?? err)}]`
      })
    } else {
      appendAiChunk(`\n[stream error: ${String((err as any)?.message ?? err)}]`)
    }
  } finally {
    isStreaming.value = false
  }
}

const onKeyDown = (e: KeyboardEvent) => {
  // Press Enter (without Shift) to send.
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    void sendMessage()
  }
}
</script>

