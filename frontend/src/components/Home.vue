<script setup>
import HelloWorld from './HelloWorld.vue'
import AiAssistant from './ai/AiAssistant.vue'
</script>

<template>
  <div class="home-container">
    <HelloWorld msg="欢迎使用雨林电商平台" />
    <AiAssistant />
  </div>
</template>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 2rem 0;
}
</style>
