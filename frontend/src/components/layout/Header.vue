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
const {currentUser: user,isLogin,loginTime} = storeToRefs(useUserStore)
import {authStore} from "../../stores/authStore.js";
import {onMounted, onUnmounted} from "vue";
import {onlineUserStore} from "../../stores/onlineUserStore.js";
import {cartStore} from "../../stores/cartStore.js";
const useCartStore = cartStore();
const { totalItems } = storeToRefs(useCartStore);
//logout
const useAuthStore = authStore()
const handleLogout = async () => {
  await useAuthStore.logout(user.value)
}

// 在线用户
const useOnlineUserStore = onlineUserStore();
const {
  onlineUserCount,
    activeSessionCount,
    loggedInSessionCount,
    guestSessionCount
} = storeToRefs(useOnlineUserStore);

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
        <router-link to="/cart" class="cart-link">
          购物车
          <span v-if="totalItems > 0" class="cart-item-count">{{ totalItems }}</span>
        </router-link>
      </div>
      <div class="online-users-container" title="活跃会话：{{ activeSessionCount }}
      (已登录:{{loggedInSessionCount}}，访客:{{guestSessionCount}})">
        <span class="online-users-text">在线: {{ onlineUserCount }} 人</span>
      </div>
      <div v-if="!isLogin" class="no-login-container">
        <router-link to="/login" class="login-link">Login</router-link>
      </div>
      <div v-else class="have-login-container">
        <div class="user-info">
          <span class="username">{{ user.username }}</span>
          <!-- 修改：添加登录时间显示 -->
          <span v-if="user.loginTime" class="login-time">{{ user.loginTime }}</span>
        </div>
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

.cart-link {
  position: relative;
}

.cart-item-count {
  position: absolute;
  top: -8px;
  right: -8px;
  background-color: #e74c3c;
  color: white;
  border-radius: 50%;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.7em;
  font-weight: bold;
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
  min-width: 200px;
}

.lock-container,
.no-login-container,
.have-login-container {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-right: 10px;
}

.username {
  font-weight: bold;
}

.login-time {
  font-size: 0.8em;
  color: #666;
}
</style>