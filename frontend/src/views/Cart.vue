<template>
  <div class="cart">
    <h2>我的购物车</h2>
    <el-skeleton :loading="loading" :count="3" :rows="3">
      <template v-if="cartItems.length > 0">
        <el-table :data="cartItems" style="width: 100%; margin-bottom: 20px;">
          <el-table-column label="商品" width="400">
            <template #default="{ row }">
              <div class="product-info">
                <img :src="(row.product && row.product.imageUrl) || 'https://via.placeholder.com/80x80?text=商品'" class="product-thumbnail" />
                <span class="product-name">{{ (row.product && row.product.name) || '商品' }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="150">
            <template #default="{ row }">
              <span class="price">¥{{ (row.product && row.product.price) || 0 }}</span>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="200">
            <template #default="{ row }">
              <el-input-number 
                v-model="row.quantity" 
                :min="1" 
                :max="(row.product && row.product.stock) || 1"
                @change="updateQuantity(row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="150">
            <template #default="{ row }">
              <span class="price">¥{{ row.product ? (row.product.price * row.quantity).toFixed(2) : '0.00' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button type="danger" link @click="removeItem(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="cart-footer">
          <div class="total-amount">
            总计：<span class="price">¥{{ totalAmount.toFixed(2) }}</span>
          </div>
          <div class="actions">
            <el-button @click="clearCart">清空购物车</el-button>
            <el-button type="primary" @click="checkout">去结算</el-button>
          </div>
        </div>
      </template>
      <el-empty v-else description="购物车为空" />
    </el-skeleton>

    <el-dialog v-model="checkoutDialogVisible" title="确认订单" width="500px">
      <el-form :model="orderForm" label-width="80px">
        <el-form-item label="收货地址" required>
          <el-input v-model="orderForm.shippingAddress" type="textarea" :rows="2" placeholder="请输入收货地址" />
        </el-form-item>
        <el-form-item label="联系电话" required>
          <el-input v-model="orderForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="checkoutDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitOrder" :loading="submitLoading">提交订单</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { cartAPI, orderAPI } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const loading = ref(true)
const cartItems = ref([])
const checkoutDialogVisible = ref(false)
const submitLoading = ref(false)

const orderForm = ref({
  shippingAddress: '',
  phone: ''
})

const totalAmount = computed(() => {
  return cartItems.value.reduce((sum, item) => {
    if (item && item.product) {
      return sum + (item.product.price * item.quantity)
    }
    return sum
  }, 0)
})

const loadCart = async () => {
  loading.value = true
  try {
    const response = await cartAPI.getCart()
    if (response.success) {
      cartItems.value = response.data || []
    }
  } catch (error) {
    ElMessage.error('加载购物车失败')
  } finally {
    loading.value = false
  }
}

const updateQuantity = async (item) => {
  try {
    await cartAPI.updateCartItem(item.id, item.quantity)
  } catch (error) {
    ElMessage.error('更新失败')
  }
}

const removeItem = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cartAPI.removeFromCart(id)
    ElMessage.success('删除成功')
    loadCart()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const clearCart = async () => {
  try {
    await ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cartAPI.clearCart()
    ElMessage.success('清空成功')
    loadCart()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清空失败')
    }
  }
}

const checkout = () => {
  checkoutDialogVisible.value = true
}

const submitOrder = async () => {
  if (!orderForm.value.shippingAddress || !orderForm.value.phone) {
    ElMessage.warning('请填写完整的收货信息')
    return
  }

  submitLoading.value = true
  try {
    const response = await orderAPI.createOrder(orderForm.value)
    if (response.success) {
      ElMessage.success('订单提交成功')
      checkoutDialogVisible.value = false
      router.push('/orders')
    } else {
      ElMessage.error(response.message || '订单提交失败')
    }
  } catch (error) {
    ElMessage.error('订单提交失败')
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadCart()
})
</script>

<style scoped>
.cart h2 {
  margin-bottom: 20px;
  color: #303133;
}

.product-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.product-thumbnail {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
}

.product-name {
  color: #303133;
}

.price {
  color: #f56c6c;
  font-weight: bold;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.total-amount {
  font-size: 18px;
}

.total-amount .price {
  font-size: 24px;
}

.actions {
  display: flex;
  gap: 15px;
}
</style>
