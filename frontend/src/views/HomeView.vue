<script setup>
import {storeToRefs} from "pinia";
import {userStore} from "../stores/userStore.js";
import {productStore} from "../stores/productStore.js";
import {onMounted} from "vue";
import {cartStore} from "../stores/cartStore.js"; // 添加导入

const useProductStore = productStore()
//show products
const {products} = storeToRefs(useProductStore)
const {isLogin} = storeToRefs(userStore())

onMounted(() => {
    useProductStore.getProducts()
})

// 修改 handleClick 函数，接收 product 参数
const handleClick = (product) => {
  console.log('add to cart')
  const useCartStore = cartStore();
  useCartStore.addToCart({
    id: product.id,
    name: product.name,
    price: product.price,
    imageUrl: product.imageUrl
  });
}
</script>

<template>
  <div class="content-container">
    <div class="products-container">
      <div v-for="product in products" :key="product.id" class="product-container">
        <div class="product-image-container">
          <img :src="product.imageUrl" alt="product image" class="product-image">
        </div>
        <div class="product-info">
          <div class="product-name">商品名称：{{ product.name }}</div>
          <div class="product-price">价格： {{ product.price }}</div>
          <p class="product-description">{{ product.description }}</p>
          <!-- 传递 product 参数 -->
          <div class="button-container">
            <button class="add-to-cart" @click="handleClick(product)">添加进入购物车</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>


<style scoped>
.content-container {
  width: 80%;
  padding: 20px;
  margin: 0 auto;
  box-sizing: border-box;
  overflow-x: hidden;
}

.products-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.product-container {
  display: flex;
  flex-direction: row;
  border: 2px solid #4ac3be;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  background-color: white;
}

.product-container:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.15);
}

.product-image-container {
  width: 300px;
  height: 200px;
  flex-shrink: 0;
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.product-container:hover .product-image {
  transform: scale(1.05);
}

.product-info {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.product-name {
  border-radius: 10px;
  padding: 8px;
  margin-bottom: 10px;
  font-weight: bold;
  background-color: #f8f9fa;
}

.product-price {
  margin-bottom: 10px;
  font-size: 1.2em;
  color: #e74c3c;
  font-weight: bold;
}

.product-description {
  margin-bottom: 15px;
  line-height: 1.4;
  color: #555;
  flex-grow: 1;
  display: -webkit-box;
  -webkit-line-clamp: 4;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.button-container {
  margin-top: 20px;
}

.add-to-cart {
  align-self: flex-start;
  padding: 10px 20px;
  background-color: #4ac3be;
  color: white;
  border-radius: 5px;
  cursor: pointer;
  font-size: 1em;
  transition: background-color 0.3s ease;
  border: 1px solid #3aa8a4;
}

.add-to-cart:hover {
  background-color: #3aa8a4;
  transform: translateY(-1px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .product-container {
    flex-direction: column;
  }

  .product-image-container {
    width: 100%;
    height: 200px;
  }

  .product-info {
    padding: 15px;
  }
}
</style>