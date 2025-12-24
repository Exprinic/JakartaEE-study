<script setup>
import Notification from "./components/layout/Notification.vue";
import Overlay from "./components/layout/overlay.vue";
import Header from "./components/layout/Header.vue";
import { onlineUserStore } from "./stores/onlineUserStore.js";
import { onMounted, onUnmounted } from "vue";

const useOnlineUserStore = onlineUserStore();

onMounted(() => {
  // 应用启动时获取一次在线用户数据
  useOnlineUserStore.updateOnce();
  useOnlineUserStore.startUpdateInterval();
});

onUnmounted(() => {
  // 应用卸载时停止更新
  useOnlineUserStore.stopUpdateInterval();
});
</script>

<template>
  <div class="app-container">
    <Overlay/>
    <Header/>
    <Notification/>
    <RouterView/>
  </div>
</template>

<style scoped>
.app-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  width: 100vw;
  position: relative;
}
</style>
