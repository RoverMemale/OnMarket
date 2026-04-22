<template>
  <div class="home">
    <el-carousel :interval="5000" arrow="always" class="banner">
      <el-carousel-item v-for="item in banners" :key="item.id" @click="handleBannerClick(item)">
        <div class="banner-item" :style="{ background: item.color }">
          <h1>{{ item.title }}</h1>
          <p>{{ item.subtitle }}</p>
          <div class="banner-link">
            <el-button type="primary" size="large">立即查看 →</el-button>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <div class="section">
      <h2 class="section-title">热门分类</h2>
      <div class="category-list">
        <el-card 
          v-for="category in categories" 
          :key="category.id"
          class="category-card"
          shadow="hover"
          @click="$router.push({ name: 'products', query: { categoryId: category.id } })"
        >
          <div class="category-icon">
            <el-icon :size="40"><ShoppingBag /></el-icon>
          </div>
          <h3>{{ category.name }}</h3>
        </el-card>
      </div>
    </div>

    <div class="section">
      <h2 class="section-title">热门商品</h2>
      <el-skeleton :loading="loading" :count="6" :rows="3">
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
      </el-skeleton>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { productAPI, categoryAPI } from '@/api'
import { ShoppingBag } from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(true)
const products = ref([])
const categories = ref([])

const banners = ref([
  { 
    id: 1,
    title: '春季特惠', 
    subtitle: '全场商品5折起', 
    color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    link: '/products',
    linkType: 'all'
  },
  { 
    id: 2,
    title: '新品上市', 
    subtitle: '最新款手机火热销售中', 
    color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    link: '/products',
    linkType: 'category',
    categoryId: 1
  },
  { 
    id: 3,
    title: '限时抢购', 
    subtitle: '每日精选 限时特惠', 
    color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    link: '/products',
    linkType: 'all'
  }
])

const handleBannerClick = (item) => {
  if (item.linkType === 'category' && item.categoryId) {
    router.push({ name: 'products', query: { categoryId: item.categoryId } })
  } else {
    router.push(item.link)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const [productRes, categoryRes] = await Promise.all([
      productAPI.getProducts({ page: 0, size: 6 }),
      categoryAPI.getCategories()
    ])
    
    if (productRes.success) {
      products.value = productRes.data.content || []
    }
    if (categoryRes.success) {
      categories.value = categoryRes.data || []
    }
  } catch (error) {
    console.error('加载数据失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home {
  padding: 0;
}

.banner {
  height: 400px;
  margin-bottom: 40px;
}

.banner-item {
  height: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: white;
  cursor: pointer;
  transition: all 0.3s;
}

.banner-item:hover {
  filter: brightness(1.05);
}

.banner-item h1 {
  font-size: 48px;
  margin-bottom: 10px;
}

.banner-item p {
  font-size: 24px;
  margin-bottom: 20px;
}

.banner-link {
  margin-top: 10px;
}

.section {
  margin-bottom: 50px;
}

.section-title {
  font-size: 28px;
  color: #303133;
  margin-bottom: 20px;
  text-align: center;
}

.category-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 20px;
}

.category-card {
  text-align: center;
  cursor: pointer;
  transition: transform 0.3s;
}

.category-card:hover {
  transform: translateY(-5px);
}

.category-icon {
  color: #409eff;
  margin-bottom: 10px;
}

.category-card h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 20px;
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
</style>
