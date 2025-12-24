import apiClient  from "./apiClient.js";

export const cartAPI = {
    async getCart(){
        return await apiClient.get('/cart')
    },
    async addCart(credentials){
        return await apiClient.post('/cart',credentials)
    },
    async removeCart(credentials){
        return await apiClient.delete(`/cart/${credentials.productId}`)
    },
    async updateCart(credentials){
        return await apiClient.put(`/cart/${credentials.productId}`,{
            quantity: credentials.quantity
        })
    },
    async clearCart(){
        return await apiClient.delete('/cart/clear',)
    }
}
