<script setup>
import Notification from "./components/layout/Notification.vue";
import Overlay from "./components/layout/overlay.vue";
import Header from "./components/layout/Header.vue";
</script>

<template>
  <Overlay/>
  <Header/>
  <Notification/>
  <RouterView/>
</template>

<style scoped>

</style>
