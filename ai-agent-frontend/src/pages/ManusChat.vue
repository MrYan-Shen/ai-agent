<template>
  <ChatUI
    title="AI 超级智能体应用"
    render-mode="manus"
    ai-avatar-text="智"
    user-avatar-text="你"
    :build-url="buildManusUrl"
    input-placeholder="输入你的问题，然后按回车发送"
  />
</template>

<script setup lang="ts">
import { onMounted } from 'vue'

import ChatUI from '../components/Chat/ChatUI.vue'
import { buildManusChatSseUrl } from '../utils/api'
import { setSeo } from '../utils/seo'

const buildManusUrl = (message: string) => buildManusChatSseUrl(message)

onMounted(() => {
  setSeo({
    title: 'AI 超级智能体 - 分步骤 SSE 聊天',
    description: 'AI 超级智能体应用：按步骤输出（StepN）并使用 SSE 实时显示每一步结果。',
    keywords: 'AI 超级智能体, SSE 聊天, Vue3, 流式对话'
  })
})
</script>

