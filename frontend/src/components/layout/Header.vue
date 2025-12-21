<script setup>
// 遮盖层
import {backgroundStore} from "../../stores/backgroundStore.js";
const useBackgroundStore = backgroundStore()
const lockView = () => {
  useBackgroundStore.setActive()
}
</script>

<template>

  <button @click="lockView">Lock</button>
</template>

<style scoped>

</style>