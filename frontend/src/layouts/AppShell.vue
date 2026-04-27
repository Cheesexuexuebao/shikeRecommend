<template>
  <div class="app-shell">
    <div class="app-shell__glow app-shell__glow--left"></div>
    <div class="app-shell__glow app-shell__glow--right"></div>
    <AppHeader v-if="showHeader" />
    <main class="app-shell__main">
      <slot />
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'

const route = useRoute()
const showHeader = computed(() => !route.meta.hideHeader)
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  position: relative;
  overflow: hidden;
}

.app-shell__main {
  position: relative;
  z-index: 1;
  padding: 22px 0 56px;
}

.app-shell__glow {
  position: fixed;
  inset: auto;
  width: 320px;
  height: 320px;
  border-radius: 50%;
  filter: blur(18px);
  opacity: 0.45;
  pointer-events: none;
  z-index: 0;
}

.app-shell__glow--left {
  top: 92px;
  left: -120px;
  background: radial-gradient(circle, rgba(255, 201, 108, 0.9) 0%, rgba(255, 201, 108, 0) 70%);
}

.app-shell__glow--right {
  top: 220px;
  right: -140px;
  background: radial-gradient(circle, rgba(255, 122, 69, 0.65) 0%, rgba(255, 122, 69, 0) 70%);
}
</style>
