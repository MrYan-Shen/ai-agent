<template>
  <div class="app-shell">
    <TopNav />
    <div class="app-content">
      <router-view />
    </div>
  </div>
</template>

<script setup lang="ts">
import TopNav from './components/layout/TopNav.vue'
</script>

