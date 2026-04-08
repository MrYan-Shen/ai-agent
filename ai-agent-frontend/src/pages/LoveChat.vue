<template>
  <ChatUI
    title="AI 恋爱大师应用"
    :needs-chat-id="true"
    ai-avatar-text="恋"
    user-avatar-text="你"
    :build-url="buildLoveUrl"
    input-placeholder="输入你的恋爱问题，然后按回车发送"
  />
</template>

<script setup lang="ts">
import { onMounted } from 'vue'

import ChatUI from '../components/Chat/ChatUI.vue'
import { buildLoveAppChatSseUrl } from '../utils/api'
import { setSeo } from '../utils/seo'

const buildLoveUrl = (message: string, chatId?: string) => {
  // `ChatUI` 在进入页面会自动生成 chatId，所以这里尽量保证不为空。
  if (!chatId) throw new Error('chatId is required')
  return buildLoveAppChatSseUrl(message, chatId)
}

onMounted(() => {
  setSeo({
    title: 'AI 恋爱大师 - SSE 实时聊天',
    description: 'AI 恋爱大师应用：聊天室风格界面，通过 SSE 实时展示恋爱咨询对话内容。',
    keywords: 'AI 恋爱大师, SSE 聊天, Vue3, 流式对话'
  })
})
</script>

