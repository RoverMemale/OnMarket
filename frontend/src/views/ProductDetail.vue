<template>
  <div class="product-detail" v-loading="loading">
    <el-page-header @back="() => $router.back()" content="返回" />
    <el-row :gutter="40" v-if="product">
      <el-col :span="12">
        <div class="product-image-wrapper">
          <img :src="product.imageUrl || 'https://via.placeholder.com/500x500?text=商品图片'" :alt="product.name" />
        </div>
      </el-col>
      <el-col :span="12">
        <h1 class="product-name">{{ product.name }}</h1>
        <p class="product-price">¥{{ product.price }}</p>
        <p class="product-stock">库存：{{ product.stock }}件</p>
        <div class="product-description">
          <h3>商品描述</h3>
          <p>{{ product.description || '暂无描述' }}</p>
        </div>
        <div class="product-actions">
          <el-input-number v-model="quantity" :min="1" :max="product.stock" :step="1" />
          <el-button type="primary" size="large" @click="addToCart" :disabled="product.stock === 0">
            <el-icon><ShoppingCart /></el-icon>
            加入购物车
          </el-button>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { productAPI, cartAPI } from '@/api'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { ShoppingCart } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(true)
const product = ref(null)
const quantity = ref(1)

const loadProduct = async () => {
  loading.value = true
  try {
    const response = await productAPI.getProduct(route.params.id)
    if (response.success) {
      product.value = response.data
    } else {
      ElMessage.error(response.message || '加载商品失败')
    }
  } catch (error) {
    ElMessage.error('加载商品失败')
  } finally {
    loading.value = false
  }
}

const addToCart = async () => {
  if (!userStore.user) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    const response = await cartAPI.addToCart(product.value.id, quantity.value)
    if (response.success) {
      ElMessage.success('已加入购物车')
    } else {
      ElMessage.error(response.message || '添加失败')
    }
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

onMounted(() => {
  loadProduct()
})
</script>

<style scoped>
.product-detail {
  padding: 20px 0;
}

.product-image-wrapper {
  width: 100%;
  border-radius: 8px;
  overflow: hidden;
}

.product-image-wrapper img {
  width: 100%;
  height: 400px;
  object-fit: cover;
}

.product-name {
  font-size: 28px;
  color: #303133;
  margin-bottom: 20px;
}

.product-price {
  font-size: 32px;
  color: #f56c6c;
  margin-bottom: 15px;
  font-weight: bold;
}

.product-stock {
  font-size: 14px;
  color: #909399;
  margin-bottom: 20px;
}

.product-description {
  margin-bottom: 30px;
}

.product-description h3 {
  font-size: 18px;
  color: #303133;
  margin-bottom: 10px;
}

.product-description p {
  color: #606266;
  line-height: 1.8;
}

.product-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}
</style>
