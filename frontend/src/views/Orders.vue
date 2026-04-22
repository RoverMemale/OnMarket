<template>
  <div class="orders">
    <h2>我的订单</h2>
    <el-skeleton :loading="loading" :count="3" :rows="3">
      <template v-if="orders.length > 0">
        <el-timeline>
          <el-timeline-item
            v-for="order in orders"
            :key="order.id"
            :timestamp="formatDate(order.createdAt)"
            placement="top"
          >
            <el-card class="order-card">
              <template #header>
                <div class="card-header">
                  <span>订单号：{{ order.orderNumber }}</span>
                  <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
                </div>
              </template>
              <div class="order-content">
                <div class="order-items">
                  <div v-for="item in order.orderItems" :key="item.id" class="order-item">
                    <span class="item-name">{{ item.productName }}</span>
                    <span class="item-quantity">x{{ item.quantity }}</span>
                    <span class="item-price">¥{{ item.price }}</span>
                  </div>
                </div>
                <div class="order-summary">
                  <div class="shipping-info">
                    <p><strong>收货地址：</strong>{{ order.shippingAddress }}</p>
                    <p><strong>联系电话：</strong>{{ order.phone }}</p>
                  </div>
                  <div class="total-amount">
                    订单总额：<span class="price">¥{{ order.totalAmount }}</span>
                  </div>
                </div>
                <div class="order-actions" v-if="order.status === 'PENDING'">
                  <el-button type="danger" @click="cancelOrder(order.id)">取消订单</el-button>
                </div>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadOrders"
          style="justify-content: center; margin-top: 30px;"
        />
      </template>
      <el-empty v-else description="暂无订单" />
    </el-skeleton>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { orderAPI } from '@/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(true)
const orders = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const statusMap = {
  PENDING: { text: '待付款', type: 'warning' },
  PAID: { text: '已付款', type: 'primary' },
  SHIPPED: { text: '已发货', type: 'info' },
  DELIVERED: { text: '已收货', type: 'success' },
  CANCELLED: { text: '已取消', type: 'danger' }
}

const formatDate = (dateStr) => {
  return new Date(dateStr).toLocaleString('zh-CN')
}

const getStatusText = (status) => {
  return statusMap[status]?.text || status
}

const getStatusType = (status) => {
  return statusMap[status]?.type || 'info'
}

const loadOrders = async () => {
  loading.value = true
  try {
    const response = await orderAPI.getMyOrders({
      page: currentPage.value - 1,
      size: pageSize.value
    })
    if (response.success) {
      orders.value = response.data.content || []
      total.value = response.data.totalElements || 0
    }
  } catch (error) {
    ElMessage.error('加载订单失败')
  } finally {
    loading.value = false
  }
}

const cancelOrder = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const response = await orderAPI.cancelOrder(id)
    if (response.success) {
      ElMessage.success('订单已取消')
      loadOrders()
    } else {
      ElMessage.error(response.message || '取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
    }
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.orders h2 {
  margin-bottom: 20px;
  color: #303133;
}

.order-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-content {
  padding: 10px 0;
}

.order-items {
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 15px;
  margin-bottom: 15px;
}

.order-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
}

.item-name {
  flex: 1;
  color: #606266;
}

.item-quantity {
  color: #909399;
  margin: 0 20px;
}

.item-price {
  color: #f56c6c;
  font-weight: bold;
}

.order-summary {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
}

.shipping-info p {
  margin: 5px 0;
  color: #606266;
}

.total-amount {
  font-size: 18px;
}

.price {
  color: #f56c6c;
  font-size: 24px;
  font-weight: bold;
}

.order-actions {
  margin-top: 15px;
  text-align: right;
}
</style>
