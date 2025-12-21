<script setup>
import {reactive} from "vue";
import {authStore} from "../stores/authStore.js";
import {notificationStore} from "../stores/notificationStore.js";

const form = reactive({
  username:'',
  password:''
})

const useAuthStore = authStore()
const handleSubmit = async() => {
  if(!form.username || !form.password){
    const useNotificationStore = notificationStore()
    useNotificationStore.addNotification({
      message:'Username and password are required',
      type:'error'
    })
    return
  }
  console.log(form)
  await useAuthStore.login(form)
}
</script>
<template>
  <div class="login-container">
    <form @submit.prevent="handleSubmit">
      <div class="form-group">
        <label for="username">Username</label>
        <input type="text" id="username" v-model="form.username" autocomplete="username"></input>
      </div>
      <div class="form-group">
        <label for="password">Password</label>
        <input type="password" id="password" v-model="form.password" autocomplete="current-password"></input>
      </div>
      <button type="submit">Login</button>
    </form>
  </div>
</template>

<style scoped>

</style>