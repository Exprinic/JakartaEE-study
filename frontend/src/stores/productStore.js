import {defineStore} from "pinia";
import {ref,computed} from "vue";
import {productAPI} from "../api/product.js";
import {notificationStore} from "./notificationStore.js";

const productStore = defineStore(
    'product',()=>{
        const products = ref([])

        async function getProducts(){
            try {
                const response = await productAPI.getProducts()
                console.log(response)
                products.value = response.products;
            } catch (error) {
                console.log(error)
                const useNotificationStore = notificationStore()
                useNotificationStore.addNotification(
                    {
                        type: 'error',
                        message: 'Error loading products'
                    }
                )
            }
        }


        return{
            products,
            getProducts
        }
    }
)
export {productStore}