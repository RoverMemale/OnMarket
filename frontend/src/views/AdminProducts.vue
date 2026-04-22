<template>
  <div class="admin-products">
    <h2>商品管理</h2>
    
    <div class="toolbar">
      <el-button type="primary" @click="showProductDialog()">添加商品</el-button>
    </div>

    <el-table :data="products" style="width: 100%; margin-top: 20px;">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="图片" width="100">
        <template #default="{ row }">
          <img :src="row.imageUrl || 'https://via.placeholder.com/60x60?text=暂无'" style="width: 60px; height: 60px; object-fit: cover;" />
        </template>
      </el-table-column>
      <el-table-column prop="name" label="商品名称" width="200" />
      <el-table-column label="分类" width="120">
        <template #default="{ row }">
          {{ row.category ? row.category.name : '无分类' }}
        </template>
      </el-table-column>
      <el-table-column prop="price" label="价格" width="120">
        <template #default="{ row }">
          ¥{{ row.price }}
        </template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="100" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.active ? 'success' : 'danger'">
            {{ row.active ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="showProductDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteProduct(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 商品编辑/添加对话框 -->
    <el-dialog 
      :title="editingProduct ? '编辑商品' : '添加商品'" 
      v-model="productDialogVisible" 
      width="600px"
    >
      <el-form :model="productForm" label-width="80px">
        <el-form-item label="商品名称">
          <el-input v-model="productForm.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="productForm.description" type="textarea" :rows="3" placeholder="请输入商品描述" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="productForm.price" :min="0" :precision="2" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="productForm.stock" :min="0" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="productForm.categoryId" placeholder="请选择分类" style="width: 100%;">
            <el-option 
              v-for="cat in categories" 
              :key="cat.id" 
              :label="cat.name" 
              :value="cat.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="图片URL">
          <el-input v-model="productForm.imageUrl" placeholder="请输入图片URL" />
          <div style="margin-top: 10px;">
            <small>推荐图片网站：</small>
            <ul style="font-size: 12px; color: #666;">
              <li>https://picsum.photos/400/300 - 随机图片</li>
              <li>https://via.placeholder.com/400x300?text=商品名 - 占位图</li>
            </ul>
          </div>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="productForm.active" active-text="上架" inactive-text="下架" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="productDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveProduct">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../api'

const products = ref([])
const categories = ref([])
const productDialogVisible = ref(false)
const editingProduct = ref(null)
const productForm = ref({
  id: null,
  name: '',
  description: '',
  price: 0,
  stock: 0,
  categoryId: null,
  imageUrl: '',
  active: true
})

const loadProducts = async () => {
  try {
    const res = await request.get('/admin/products')
    products.value = res.data
  } catch (err) {
    console.error('加载商品失败', err)
    ElMessage.error('加载商品失败')
  }
}

const loadCategories = async () => {
  try {
    const res = await request.get('/categories')
    categories.value = res.data
  } catch (err) {
    console.error('加载分类失败', err)
    ElMessage.error('加载分类失败')
  }
}

const showProductDialog = (product = null) => {
  editingProduct.value = product
  if (product) {
    productForm.value = {
      id: product.id,
      name: product.name,
      description: product.description || '',
      price: product.price,
      stock: product.stock,
      categoryId: product.category ? product.category.id : null,
      imageUrl: product.imageUrl || '',
      active: product.active !== false
    }
  } else {
    productForm.value = {
      id: null,
      name: '',
      description: '',
      price: 0,
      stock: 0,
      categoryId: null,
      imageUrl: '',
      active: true
    }
  }
  productDialogVisible.value = true
}

const saveProduct = async () => {
  try {
    const productData = {
      ...productForm.value,
      category: productForm.value.categoryId 
        ? { id: productForm.value.categoryId } 
        : null
    }
    
    if (editingProduct.value) {
      await request.put(`/admin/products/${productForm.value.id}`, productData)
      ElMessage.success('商品更新成功')
    } else {
      await request.post('/admin/products', productData)
      ElMessage.success('商品创建成功')
    }
    productDialogVisible.value = false
    loadProducts()
  } catch (err) {
    console.error('保存失败', err)
    ElMessage.error('保存失败')
  }
}

const deleteProduct = async (product) => {
  try {
    await ElMessageBox.confirm(`确定要删除商品 "${product.name}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/admin/products/${product.id}`)
    ElMessage.success('商品删除成功')
    loadProducts()
  } catch (err) {
    if (err !== 'cancel') {
      console.error('删除失败', err)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadProducts()
  loadCategories()
})
</script>

<style scoped>
.admin-products {
  padding: 20px;
}
.toolbar {
  margin-bottom: 20px;
}
</style>
