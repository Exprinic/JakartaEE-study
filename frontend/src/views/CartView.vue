<template>
  <div class="cart-container">
    <h2>购物车</h2>
    <div v-if="cartItems.length > 0">
      <div v-for="item in cartItems" :key="item.productId || item.id" class="cart-item">
        <div class="item-info">
          <span class="item-name">{{ getProductName(item.productId || item.id) }}</span>
          <span class="item-price">¥{{ getProductPrice(item.productId || item.id) }}</span>
        </div>
        <div class="quantity-control">
          <input
            v-model.number="item.quantity"
            type="number"
            min="1"
            @change="updateItemQuantity(item.productId || item.id, item.quantity)">
        </div>
        <button @click="removeFromCart(item.productId || item.id)" class="remove-btn">删除</button>
      </div>
      <div class="cart-summary">
        <div class="total-price">总价: ¥{{ totalPrice }}</div>
        <div class="action-buttons">
          <button @click="clearCart" class="clear-btn">清空购物车</button>
          <button @click="checkout" class="checkout-btn">结算</button>
        </div>
      </div>
    </div>
    <div v-else>
      <p>购物车为空</p>
    </div>
  </div>
</template>

<script setup>
import {computed, onMounted, onUnmounted, watch} from 'vue';
import { cartStore } from '../stores/cartStore';
import { userStore } from '../stores/userStore';
import { notificationStore } from '../stores/notificationStore';
import { router } from '../router';
import { productStore } from '../stores/productStore';

const useProductStore = productStore();
const useCartStore = cartStore();
const useUserStore = userStore();
const cartItems = computed(() => useCartStore.cart);
const totalPrice = computed(() => useCartStore.totalPrice);

// 从 store 中解构方法
const {
  removeFromCart,
  updateItemQuantity,
  clearCart,
  startSyncInterval,
  stopSyncInterval,
  syncCart
} = useCartStore;


const getProductName = (productId) => {
  const product = useProductStore.products.find(p => p.id === productId);
  return product ? product.name : `商品${productId}`;
};

const getProductPrice = (productId) => {
  const product = useProductStore.products.find(p => p.id === productId);
  return product ? product.price : 0;
};

const checkout = async () => {
  if (!useUserStore.isLogin) {
    const useNotificationStore = notificationStore();
    useNotificationStore.addNotification({
      type: 'error',
      message: '请先登录再结算'
    });
    await router.push('/login');
    return;
  }

  try {
    // 调用结算API
    const response = await fetch('/api/checkout', {
      method: 'POST',
      credentials: 'include',
      headers: {
        'Content-Type': 'application/json'
      }
    });

    const result = await response.json();

    if (response.ok && result.code === 200) {
      const useNotificationStore = notificationStore();
      useNotificationStore.addNotification({
        type: 'success',
        message: '结算成功'
      });

      // 清空本地购物车
      useCartStore.clearCart();

      // 可以重定向到订单确认页面
      // await router.push('/order-confirmation');
    } else {
      throw new Error(result.message || '结算失败');
    }
  } catch (error) {
    console.error('Checkout error:', error);
    const useNotificationStore = notificationStore();
    useNotificationStore.addNotification({
      type: 'error',
      message: error.message || '结算失败'
    });
  }
};

// 监听登录状态变化
watch(() => useUserStore.isLogin, (isLogin) => {
  if (isLogin) {
    syncCart();
    startSyncInterval();
  } else {
    stopSyncInterval();
  }
}, { immediate: true });

// 页面加载时同步购物车数据并启动同步定时器
onMounted(() => {
  // 只有在用户登录时才同步购物车
  if (useUserStore.isLogin) {
    syncCart();
    startSyncInterval();
  }
});

// 组件卸载时停止同步定时器
onUnmounted(() => {
  stopSyncInterval();
});
</script>

<style scoped>
.cart-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.cart-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border: 1px solid #ddd;
  border-radius: 8px;
  margin-bottom: 10px;
  background-color: #f9f9f9;
}

.item-info {
  flex: 1;
}

.item-name {
  display: block;
  font-weight: bold;
  margin-bottom: 5px;
}

.item-price {
  color: #e74c3c;
  font-weight: bold;
}

.quantity-control {
  flex: 0 0 100px;
  margin: 0 20px;
}

.quantity-control input {
  width: 60px;
  padding: 5px;
  text-align: center;
}

.remove-btn {
  background-color: #e74c3c;
  color: white;
  border: none;
  padding: 8px 15px;
  border-radius: 4px;
  cursor: pointer;
}

.remove-btn:hover {
  background-color: #c0392b;
}

.cart-summary {
  margin-top: 20px;
  padding: 20px;
  border: 2px solid #4ac3be;
  border-radius: 8px;
  background-color: #f8f9fa;
}

.total-price {
  font-size: 1.2em;
  font-weight: bold;
  color: #e74c3c;
  margin-bottom: 15px;
}

.action-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.clear-btn, .checkout-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 1em;
}

.clear-btn {
  background-color: #95a5a6;
  color: white;
}

.clear-btn:hover {
  background-color: #7f8c8d;
}

.checkout-btn {
  background-color: #2ecc71;
  color: white;
}

.checkout-btn:hover {
  background-color: #27ae60;
}
</style>

