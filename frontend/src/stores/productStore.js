import {defineStore} from "pinia";
import {ref, computed} from "vue";
import {productAPI} from "../api/product.js";
import {notificationStore} from "./notificationStore.js";

const productStore = defineStore(
    'product', () => {
        const products = ref([] || JSON.parse(localStorage.getItem('products')))
        const lastFetchTime = ref(0)
        const CACHE_DURATION = 5 * 60 * 1000

        async function getProducts() {
            try {
                // 从缓存加载商品数据
                const now = Date.now()
                const cachedProducts = localStorage.getItem('products')
                const cachedTime = localStorage.getItem('productsLastFetchTime')

                if (cachedProducts && cachedTime &&
                    (now - parseInt(cachedTime)) < CACHE_DURATION) {
                    // 使用缓存数据
                    products.value = JSON.parse(cachedProducts)
                    console.log('从缓存加载商品数据')
                    return
                }
                //调用api获取数据
                const response = await productAPI.getProducts()
                console.log(response)
                products.value = response.products;

                localStorage.setItem('products', JSON.stringify(products.value))
                localStorage.setItem('productsLastFetchTime', now.toString())
            } catch (error) {
                console.log(error)
                const useNotificationStore = notificationStore()
                useNotificationStore.addNotification(
                    {
                        type: 'error',
                        message: 'Error loading products'
                    }
                )

                // 如果API请求失败，尝试从缓存加载
                const cachedProducts = localStorage.getItem('products')
                if (cachedProducts) {
                    products.value = JSON.parse(cachedProducts)
                    console.log('API请求失败，从缓存加载商品数据')
                }
            }
        }


        return {
            products,
            getProducts
        }
    }
)
export {productStore}