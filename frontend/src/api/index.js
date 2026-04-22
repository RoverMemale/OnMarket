import axios from 'axios'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    if (error.response?.status === 401) {
      const userStore = useUserStore()
      userStore.logout()
      ElMessage.error('登录已过期，请重新登录')
    }
    return Promise.reject(error)
  }
)

export const authAPI = {
  login(data) {
    return request.post('/auth/login', data)
  },
  register(data) {
    return request.post('/auth/register', data)
  }
}

export const productAPI = {
  getProducts(params) {
    return request.get('/products', { params })
  },
  getProduct(id) {
    return request.get(`/products/${id}`)
  },
  searchProducts(keyword, params) {
    return request.get('/products/search', { params: { keyword, ...params } })
  },
  getProductsByCategory(categoryId, params) {
    return request.get(`/products/category/${categoryId}`, { params })
  }
}

export const categoryAPI = {
  getCategories() {
    return request.get('/categories')
  },
  getCategory(id) {
    return request.get(`/categories/${id}`)
  }
}

export const cartAPI = {
  getCart() {
    return request.get('/cart')
  },
  addToCart(productId, quantity = 1) {
    return request.post('/cart', null, { params: { productId, quantity } })
  },
  updateCartItem(id, quantity) {
    return request.put(`/cart/${id}`, null, { params: { quantity } })
  },
  removeFromCart(id) {
    return request.delete(`/cart/${id}`)
  },
  clearCart() {
    return request.delete('/cart')
  }
}

export const orderAPI = {
  createOrder(data) {
    return request.post('/orders', null, { params: data })
  },
  getMyOrders(params) {
    return request.get('/orders', { params })
  },
  getOrder(id) {
    return request.get(`/orders/${id}`)
  },
  cancelOrder(id) {
    return request.put(`/orders/${id}/cancel`)
  }
}

// 默认导出 request 实例，供管理员页面使用
export default request
