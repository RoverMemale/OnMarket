<template>
  <div class="products">
    <h2>商品列表</h2>
    <el-skeleton :loading="loading" :count="8" :rows="3">
      <div class="product-grid">
        <el-card 
          v-for="product in products" 
          :key="product.id"
          class="product-card"
          shadow="hover"
          @click="$router.push(`/product/${product.id}`)"
        >
          <div class="product-image">
            <img :src="product.imageUrl || 'https://via.placeholder.com/300x300?text=商品图片'" :alt="product.name" />
          </div>
          <div class="product-info">
            <h3 class="product-name">{{ product.name }}</h3>
            <p class="product-price">¥{{ product.price }}</p>
          </div>
        </el-card>
      </div>
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadProducts"
        @current-change="loadProducts"
      />
    </el-skeleton>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { productAPI } from '@/api'

const route = useRoute()
const loading = ref(true)
const products = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadProducts = async () => {
  loading.value = true
  try {
    let response
    if (route.query.keyword) {
      response = await productAPI.searchProducts(route.query.keyword, {
        page: currentPage.value - 1,
        size: pageSize.value
      })
    } else if (route.query.categoryId) {
      response = await productAPI.getProductsByCategory(route.query.categoryId, {
        page: currentPage.value - 1,
        size: pageSize.value
      })
    } else {
      response = await productAPI.getProducts({
        page: currentPage.value - 1,
        size: pageSize.value
      })
    }
    
    if (response.success) {
      products.value = response.data.content || []
      total.value = response.data.totalElements || 0
    }
  } catch (error) {
    console.error('加载商品失败', error)
  } finally {
    loading.value = false
  }
}

watch(() => route.query, () => {
  currentPage.value = 1
  loadProducts()
}, { deep: true })

onMounted(() => {
  loadProducts()
})
</script>

<style scoped>
.products h2 {
  margin-bottom: 20px;
  color: #303133;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.product-card {
  cursor: pointer;
}

.product-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.product-card:hover .product-image img {
  transform: scale(1.1);
}

.product-info {
  padding: 10px 0;
}

.product-name {
  font-size: 16px;
  color: #303133;
  margin: 0 0 10px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  font-size: 20px;
  color: #f56c6c;
  margin: 0;
  font-weight: bold;
}

.el-pagination {
  display: flex;
  justify-content: center;
}
</style>
