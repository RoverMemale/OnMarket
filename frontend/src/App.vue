<template>
  <div id="app">
    <el-container>
      <el-header>
        <div class="header-content">
          <div class="logo" @click="$router.push('/')">
            <el-icon :size="30"><ShoppingCart /></el-icon>
            <span>OnMarket</span>
          </div>
          <div class="search-bar">
            <el-input 
              v-model="searchKeyword" 
              placeholder="搜索商品" 
              @keyup.enter="handleSearch"
              clearable
            >
              <template #append>
                <el-button :icon="Search" @click="handleSearch" />
              </template>
            </el-input>
          </div>
          <div class="header-actions">
            <template v-if="isLoggedIn">
              <el-button type="primary" @click="$router.push('/cart')">
                <el-icon><ShoppingCart /></el-icon>
                购物车
              </el-button>
              <el-button @click="$router.push('/orders')">我的订单</el-button>
              <el-dropdown @command="handleCommand">
                <span class="user-name">
                  <el-avatar :size="32">{{ userStore.user?.username?.charAt(0)?.toUpperCase() }}</el-avatar>
                  {{ userStore.user?.username }}
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="admin">管理后台</el-dropdown-item>
                    <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <template v-else>
              <el-button @click="$router.push('/login')">登录</el-button>
              <el-button type="primary" @click="$router.push('/register')">注册</el-button>
            </template>
          </div>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
      <el-footer>
        <div class="footer-content">
          <p>&copy; 2024 OnMarket - 网络购物平台</p>
        </div>
      </el-footer>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Search, ShoppingCart } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const searchKeyword = ref('')

const isLoggedIn = computed(() => !!userStore.user)

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ name: 'products', query: { keyword: searchKeyword.value } })
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/')
  } else if (command === 'admin') {
    router.push('/admin/products')
  }
}
</script>

<style scoped>
#app {
  min-height: 100vh;
}

.el-header {
  background-color: #409eff;
  color: white;
  padding: 0;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 24px;
  font-weight: bold;
  cursor: pointer;
}

.search-bar {
  flex: 1;
  max-width: 500px;
  margin: 0 40px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-name {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.el-main {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  width: 100%;
}

.el-footer {
  background-color: #f5f7fa;
  text-align: center;
  line-height: 60px;
  color: #909399;
}
</style>
