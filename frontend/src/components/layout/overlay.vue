<script setup>
import {backgroundStore} from "../../stores/backgroundStore.js";
import {storeToRefs} from "pinia";
const useBackgroundStore = backgroundStore()
const { isOverlayActive, isWallpaperActive }  = storeToRefs(useBackgroundStore)
</script>

<template>
  <div class="overlay-layer" v-if="isOverlayActive"
       @click="useBackgroundStore.setActive()"></div>
</template>

<style scoped>
.overlay-layer{
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 999;
}
</style>