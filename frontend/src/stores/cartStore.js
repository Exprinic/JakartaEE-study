import {computed, ref} from "vue";
import {defineStore, storeToRefs} from "pinia";
import {userStore} from "./userStore.js";
import apiClient from "../api/apiClient.js";
import {cartAPI} from "../api/cart.js";
import {notificationStore} from "./notificationStore.js";

export const cartStore = defineStore(
    'cart', () => {
        const cart = ref(JSON.parse(localStorage.getItem('cart')) || [])
        const useUserStore = userStore()
        let syncInterval = null

        function startSyncInterval() {
            if (syncInterval) {
                clearInterval(syncInterval);
            }
            // 每30秒同步一次购物车数据
            syncInterval = setInterval(() => {
                if (useUserStore.isLogin) {
                    syncCart().then(r => console.log(r));
                }
            }, 60000);
        }

        function stopSyncInterval() {
            if (syncInterval) {
                clearInterval(syncInterval);
                syncInterval = null;
            }
        }


        async function loadCart() {
            try {
                const response = await cartAPI.getCart()
                cart.value = response.cartItemList || [];
                localStorage.setItem('cart', JSON.stringify(cart.value));
                console.log("Cart loaded:", cart.value);
            } catch (error) {
                console.error('Failed to load cart from server:', error);
                // 不在登录检查失败时显示错误
                if (error.message !== 'Unauthorized' &&
                    error.message !== '请先登录' &&
                    !error.message.includes('401')) {
                    const useNotificationStore = notificationStore();
                    useNotificationStore.addNotification({
                        type: 'error',
                        message: '加载购物车失败: ' + error.message
                    });
                }
            }
        }

        // 定期同步购物车数据（可选：可以设置定时器定期同步）
        async function syncCart() {
            await loadCart();
            localStorage.setItem('cart', JSON.stringify(cart.value));
        }

        async function addToCart(product) {
            console.log('Adding to cart:', product);
            if (useUserStore.isLogin) {
                try {
                    const response = await cartAPI.addCart({
                        productId: product.id
                    });

                    // 同步服务器返回的最新购物车数据
                    cart.value = response.cartItemList || [];
                    localStorage.setItem('cart', JSON.stringify(cart.value));

                    // 显示成功消息
                    const useNotificationStore = notificationStore();
                    useNotificationStore.addNotification({
                        type: 'success',
                        message: '商品已添加到购物车'
                    });
                } catch (error) {
                    console.error('Failed to add to cart:', error);
                    const useNotificationStore = notificationStore();
                    useNotificationStore.addNotification({
                        type: 'error',
                        message: '添加到购物车失败: ' + error.message || '未知错误'
                    });
                }
            } else {
                // 未登录时的本地处理
                const existingItem = cart.value.find(item => item.id === product.id);
                if (existingItem) {
                    existingItem.quantity++;
                } else {
                    cart.value.push({
                        id: product.id,
                        name: product.name,
                        price: product.price,
                        imageUrl: product.imageUrl,
                        quantity: 1
                    });
                }
                localStorage.setItem('cart', JSON.stringify(cart.value));

                const useNotificationStore = notificationStore();
                useNotificationStore.addNotification({
                    type: 'success',
                    message: '商品已添加到本地购物车'
                });
            }
        }

        async function removeFromCart(productId) {
            if (useUserStore.isLogin) {
                try {
                    const response = await cartAPI.removeCart({
                        productId: productId
                    });
                    // 同步服务器返回的最新购物车数据
                    cart.value = response.cartItemList || [];
                    localStorage.setItem('cart', JSON.stringify(cart.value));
                } catch (error) {
                    console.error('Failed to remove from cart:', error);
                    const useNotificationStore = notificationStore();
                    useNotificationStore.addNotification({
                        type: 'error',
                        message: '从购物车移除失败: ' + error.message
                    });
                }
            } else {
                // 未登录时的本地处理
                cart.value = cart.value.filter(item => item.id !== productId);
                localStorage.setItem('cart', JSON.stringify(cart.value));
            }
        }

        // 清空购物车
        async function clearCart() {
            if (useUserStore.isLogin) {
                try {
                    await cartAPI.clearCart();
                    cart.value = [];
                    localStorage.setItem('cart', JSON.stringify(cart.value));
                } catch (error) {
                    console.error('Failed to clear cart:', error);
                    const useNotificationStore = notificationStore();
                    useNotificationStore.addNotification({
                        type: 'error',
                        message: '清空购物车失败: ' + error.message
                    });
                }
            } else {
                cart.value = [];
                localStorage.setItem('cart', JSON.stringify(cart.value));
            }
        }

        const totalPrice = computed(() => {
            return cart.value.reduce((sum, item) => sum + (item.price * item.quantity), 0);
        });

        // 修改：添加商品数量计算
        const totalItems = computed(() => {
            return cart.value.reduce((sum, item) => sum + item.quantity, 0);
        });

        // 更新商品数量
        async function updateItemQuantity(productId, quantity) {
            if (useUserStore.isLogin) {
                try {
                    // 发送更新请求到服务器（需要后端支持更新数量的API）
                    const response = await cartAPI.updateCart({
                        productId: productId,
                        quantity: quantity
                    });
                    // 同步服务器返回的最新购物车数据
                    cart.value = response.cartItemList || [];
                    localStorage.setItem('cart', JSON.stringify(cart.value));
                } catch (error) {
                    console.error('Failed to update item quantity:', error);
                    const useNotificationStore = notificationStore();
                    useNotificationStore.addNotification({
                        type: 'error',
                        message: 'Error updating item quantity: ' + error.message
                    });
                }
            } else {
                // 未登录时的本地处理
                const item = cart.value.find(item => item.id === productId);
                if (item && quantity > 0) {
                    item.quantity = quantity;
                    localStorage.setItem('cart', JSON.stringify(cart.value));
                }
            }
        }

        // 添加缺失的 getCart 方法
        async function getCart() {
            return cart.value;
        }


        return {
            cart,
            addToCart,
            removeFromCart,
            totalPrice,
            totalItems,
            getCart,
            updateItemQuantity,
            clearCart,
            syncCart,
            startSyncInterval,
            stopSyncInterval
        };
    }
)
