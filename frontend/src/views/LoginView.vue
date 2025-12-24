<script setup>
import {onMounted, reactive} from "vue";
import {authStore} from "../stores/authStore.js";
import {notificationStore} from "../stores/notificationStore.js";
import {userStore} from "../stores/userStore.js";
import {storeToRefs} from "pinia";
import {router} from "../router/index.js";
const useUserStore = userStore()
const {isLogin} = storeToRefs(useUserStore)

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

onMounted(async () => {
  if(isLogin.value){
    await router.push({name:'home'})
  }
})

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