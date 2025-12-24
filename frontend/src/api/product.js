import apiClient from "./apiClient.js";

export const productAPI = {
    async getProducts(){
        return await apiClient.get('/products')
    },
    async getProductsByPageID(id){
        return await apiClient.get(`/products/${id}`)
    },
    async getProductByproductID(id){
        return await apiClient.get(`/products/product/${id}`)
    },
    async addCart(credentials){
        return await apiClient.post('/products/cart',credentials)
    }
}