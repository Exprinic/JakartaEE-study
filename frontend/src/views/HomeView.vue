<script setup>
import {storeToRefs} from "pinia";
import {userStore} from "../stores/userStore.js";
import LoginView from "./LoginView.vue";

const useUserStore = userStore()
const {currentUser: user, isLogin} = storeToRefs(useUserStore)
import {authStore} from "../stores/authStore.js";
const useAuthStore = authStore()
const handleLogout = async () => {
  await useAuthStore.logout(user)
}
</script>

<template>
  <div>
    <div class="left-container">
      <div class="login-container">
        <div v-if="isLogin">
          <span>{{ user.username }}</span>
          <button @click="handleLogout">logout</button>
        </div>
        <div v-else>
          <router-link to="/login" class="login-link">Login</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>

</style>