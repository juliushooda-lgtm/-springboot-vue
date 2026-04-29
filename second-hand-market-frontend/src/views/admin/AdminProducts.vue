<template>
  <div class="admin-page">
    <div class="page-toolbar">
      <el-input v-model="keyword" placeholder="搜索商品名称" clearable style="width:260px"
        @keyup.enter="fetchList" @clear="fetchList">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width:130px" @change="fetchList">
        <el-option label="在售" :value="1" />
        <el-option label="已下架" :value="0" />
        <el-option label="已售出" :value="2" />
      </el-select>
      <el-button type="primary" @click="fetchList">搜索</el-button>
      <span class="total-tip">共 <strong>{{ total }}</strong> 件商品</span>
    </div>

    <div class="table-card">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="商品" min-width="220">
          <template #default="{ row }">
            <div class="product-cell">
              <el-image :src="row.mainImage" fit="cover" style="width:48px;height:48px;border-radius:8px;flex-shrink:0">
                <template #error><div class="img-err"><el-icon><Picture /></el-icon></div></template>
              </el-image>
              <div>
                <div class="product-title">{{ row.title }}</div>
                <div class="product-sub">分类ID: {{ row.categoryId }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">¥{{ row.price }}</template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="发布时间" width="120">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <el-button size="small" @click="viewProduct(row.id)">查看</el-button>
            <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'"
              @click="toggleStatus(row)">
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination v-model:current-page="page" :page-size="pageSize" :total="total"
          layout="total, prev, pager, next" @current-change="fetchList" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAdminProducts, updateProductStatus, adminDeleteProduct } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Picture } from '@element-plus/icons-vue'

const router = useRouter()
const list = ref([])
const loading = ref(false)
const keyword = ref('')
const statusFilter = ref(null)
const page = ref(1)
const pageSize = 10
const total = ref(0)

const statusText = (s) => ({ 0: '已下架', 1: '在售', 2: '已售出' }[s] || '-')
const statusTagType = (s) => ({ 0: 'info', 1: 'success', 2: 'warning' }[s] || '')
const formatTime = (t) => t ? new Date(t).toLocaleDateString('zh-CN') : '-'

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getAdminProducts({ page: page.value, size: pageSize, keyword: keyword.value, status: statusFilter.value })
    list.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

const viewProduct = (id) => window.open(`/product/${id}`, '_blank')

const toggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  await updateProductStatus(row.id, newStatus)
  row.status = newStatus
  ElMessage.success('操作成功')
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定删除这件商品吗？此操作不可恢复', '警告', { type: 'error' })
  await adminDeleteProduct(id)
  ElMessage.success('删除成功')
  fetchList()
}

onMounted(fetchList)
</script>

<style scoped lang="scss">
.admin-page { display: flex; flex-direction: column; gap: 16px; }

.page-toolbar {
  display: flex; align-items: center; gap: 12px; flex-wrap: wrap;
  background: #fff; padding: 16px 20px; border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  .total-tip { margin-left: auto; font-size: 13px; color: #aaa; strong { color: #667eea; } }
}

.table-card {
  background: #fff; border-radius: 12px; padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.product-cell { display: flex; align-items: center; gap: 10px; }
.product-title { font-size: 13px; font-weight: 500; max-width: 160px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.product-sub { font-size: 12px; color: #aaa; }
.img-err { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; background: #f5f5f5; color: #ccc; }
.pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
