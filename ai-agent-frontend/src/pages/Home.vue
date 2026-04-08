<template>
  <div class="page home">
    <h1 class="title">AI 应用主页</h1>

    <div class="card-row">
      <router-link class="card" to="/love">
        <div class="card-title">AI 恋爱大师</div>
        <div class="card-subtitle">聊天室风格 · SSE 实时对话</div>
      </router-link>

      <router-link class="card" to="/manus">
        <div class="card-title">AI 超级智能体</div>
        <div class="card-subtitle">聊天室风格 · SSE 实时对话</div>
      </router-link>
    </div>

    <GeekFooter />
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'

import GeekFooter from '../components/layout/GeekFooter.vue'
import { setSeo } from '../utils/seo'

onMounted(() => {
  setSeo({
    title: 'AI 应用主页 - 极客风格',
    description: 'AI 恋爱大师与 AI 超级智能体：SSE 实时聊天界面，极客风格统一设计。',
    keywords: 'AI 应用主页, SSE 聊天, Vue3, 极客风格'
  })
})
</script>

