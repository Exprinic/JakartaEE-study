<script setup>
// 遮盖层
import {backgroundStore} from "../../stores/backgroundStore.js";
import {storeToRefs} from "pinia";
import {userStore} from "../../stores/userStore.js";
const useBackgroundStore = backgroundStore()
const lockView = () => {
  useBackgroundStore.setActive()
}
const useUserStore = userStore()
const {currentUser: user,isLogin} = storeToRefs(useUserStore)
import {authStore} from "../../stores/authStore.js";
import {onMounted, onUnmounted} from "vue";
import {onlineUserStore} from "../../stores/onlineUserStore.js";

//logout
const useAuthStore = authStore()
const handleLogout = async () => {
  await useAuthStore.logout(user.value)
}

// 在线用户
const useOnlineUserStore = onlineUserStore();
const { onlineUserCount } = storeToRefs(useOnlineUserStore);

onMounted(() => {
  // 初始化时获取一次在线用户数据
  useOnlineUserStore.updateOnce();
  // 开始定时更新
  useOnlineUserStore.startUpdateInterval();
});

onUnmounted(() => {
  // 组件卸载时停止更新
  useOnlineUserStore.stopUpdateInterval();
});
</script>

<template>
  <div class="header-container">
    <div class="login-container">
      <div class="lock-container">
        <button @click="lockView">Lock</button>
      </div>
      <div class="nav-container">
        <router-link to="/cart" class="cart-link">购物车</router-link>
      </div>
      <div class="online-users-container" title="活跃会话：{{ activeSessionCount }}
      (已登录:{{loggedInSessionCount}}，访客:{{guestSessionCount}})">
        <span class="online-users-text">在线: {{ onlineUserCount }} 人</span>
      </div>
      <div v-if="!isLogin" class="no-login-container">
        <router-link to="/login" class="login-link">Login</router-link>
      </div>
      <div v-else class="have-login-container">
          <span>{{ user.username }}</span>
          <button @click="handleLogout">logout</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.header-container {
  width: 100%;
}
.login-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-direction: row;
  padding: 20px 0;
}

.lock-container {
  flex: 1;
  text-align: left;
  margin-left: 20px;
}

.nav-container {
  flex: 1;
  text-align: center;
}

.cart-link,
.login-link {
  text-decoration: none;
  color: #a88b8b;
  font-size: 16px;
  margin: 0 10px;
}

.online-users-container {
  flex: 1;
  text-align: center;
}

.no-login-container, .have-login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  flex: 2;
}

.have-login-container {
  justify-content: space-evenly;
  min-width: 200px; /* 减小最小宽度 */
}

.lock-container,
.no-login-container,
.have-login-container {
  display: flex;
  align-items: center;
}
</style>