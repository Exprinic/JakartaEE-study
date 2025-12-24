<script setup>
import {backgroundStore} from "../../stores/backgroundStore.js";
import {storeToRefs} from "pinia";
import {computed, onMounted, ref} from "vue";
const useBackgroundStore = backgroundStore()
const { isOverlayActive, isWallpaperActive }  = storeToRefs(useBackgroundStore)

const formattedTime = computed(()=>{
  const now = new Date()
  return now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
})

const formattedDate = computed(() => {
  const now = new Date()
  const weekday = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][now.getDay()]
  return `${now.getMonth() + 1}月${now.getDate()}日 ${weekday}`
})
</script>

<template>
  <div class="lock-screen-overlay" v-if="isOverlayActive"
       @click="useBackgroundStore.setActive()">
    <div class="time-container">
      <div class="time">{{ formattedTime }}</div>
      <div class="date">{{ formattedDate }}</div>
    </div>
  </div>
</template>

<style scoped>
.lock-screen-overlay{
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 999;
  display: flex;
  justify-content: center;
  align-items: center;
  backdrop-filter: blur(10px);
}
.time-container {
  text-align: center;
  color: white;
}

.time {
  font-size: 3rem;
  font-weight: 300;
  margin-bottom: 10px;
  letter-spacing: 2px;
}

.date {
  font-size: 1.5rem;
  font-weight: 300;
  margin-bottom: 5px;
}
</style>