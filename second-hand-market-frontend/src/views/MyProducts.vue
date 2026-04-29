<template>
  <div class="my-products-page">
    <div class="page-header">
      <div class="header-inner">
        <button class="back-btn" @click="router.back()"><el-icon><ArrowLeft /></el-icon> 返回</button>
        <h2>我的发布</h2>
        <button class="publish-btn" @click="router.push('/publish')">
          <el-icon><Plus /></el-icon> 发布新品
        </button>
      </div>
    </div>

    <div class="page-body">
      <div v-loading="loading" class="product-grid">
        <div v-for="item in list" :key="item.id" class="product-item">
          <div class="item-image" @click="router.push(`/product/${item.id}`)">
            <el-image :src="item.images?.[0]" fit="cover" lazy>
              <template #error><div class="img-err"><el-icon><Picture /></el-icon></div></template>
            </el-image>
            <span class="status-tag" :class="`status-${item.status}`">{{ statusText(item.status) }}</span>
          </div>
          <div class="item-info">
            <p class="item-title">{{ item.title }}</p>
            <p class="item-price">¥{{ item.price }}</p>
            <div class="item-meta">
              <span><el-icon><View /></el-icon> {{ item.viewCount }}</span>
              <span><el-icon><Star /></el-icon> {{ item.favoriteCount }}</span>
            </div>
          </div>
          <div class="item-actions">
            <el-button size="small" @click="router.push(`/product/${item.id}`)">查看</el-button>
            <el-button size="small" type="danger" @click="handleDelete(item.id)">删除</el-button>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && list.length === 0" description="还没有发布任何商品">
        <el-button type="primary" @click="router.push('/publish')">立即发布</el-button>
      </el-empty>

      <div v-if="total > pageSize" class="pagination">
        <el-pagination v-model:current-page="page" :page-size="pageSize" :total="total"
          layout="prev, pager, next" @current-change="fetchList" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMyProducts, deleteProduct } from '@/api/product'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Plus, Picture, View, Star } from '@element-plus/icons-vue'

const router = useRouter()
const list = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = 12
const total = ref(0)

const statusText = (s) => ({ 1: '在售', 2: '已售出', 0: '已下架' }[s] || '未知')

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getMyProducts({ page: page.value, size: pageSize })
    list.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定删除这件商品吗？', '提示', { type: 'warning' })
  await deleteProduct(id)
  ElMessage.success('删除成功')
  fetchList()
}

onMounted(fetchList)
</script>

<style scoped lang="scss">
.my-products-page { min-height: 100vh; background: #f7f8fc; }

.page-header {
  background: rgba(255,255,255,0.85); backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(0,0,0,0.06); position: sticky; top: 0; z-index: 10;
  .header-inner {
    max-width: 1200px; margin: 0 auto; padding: 0 24px;
    height: 60px; display: flex; align-items: center; gap: 16px;
    h2 { margin: 0; font-size: 18px; font-weight: 600; flex: 1; }
  }
}

.back-btn {
  display: flex; align-items: center; gap: 6px; border: none;
  background: #f4f5f7; padding: 8px 14px; border-radius: 10px;
  cursor: pointer; font-size: 14px; color: #555;
  &:hover { background: #eee; }
}

.publish-btn {
  display: flex; align-items: center; gap: 6px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff; border: none; padding: 8px 16px; border-radius: 10px;
  cursor: pointer; font-size: 14px;
  &:hover { opacity: 0.9; }
}

.page-body { max-width: 1200px; margin: 24px auto; padding: 0 24px; }

.product-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 16px;
}

.product-item {
  background: #fff; border-radius: 16px; overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  transition: transform 0.2s;
  &:hover { transform: translateY(-3px); }
}

.item-image {
  position: relative; height: 180px; cursor: pointer;
  .el-image { width: 100%; height: 100%; }
  .img-err { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; background: #f5f5f5; color: #ccc; font-size: 32px; }
}

.status-tag {
  position: absolute; top: 8px; right: 8px; padding: 2px 10px;
  border-radius: 12px; font-size: 11px; font-weight: 600;
  &.status-1 { background: #67c23a; color: #fff; }
  &.status-2 { background: #909399; color: #fff; }
  &.status-0 { background: #f56c6c; color: #fff; }
}

.item-info { padding: 12px 14px 8px; }
.item-title { margin: 0 0 6px; font-size: 13px; color: #333; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.item-price { margin: 0 0 8px; font-size: 18px; font-weight: 700; color: #ff4757; }
.item-meta { display: flex; gap: 12px; font-size: 12px; color: #aaa; span { display: flex; align-items: center; gap: 3px; } }
.item-actions { padding: 8px 14px 14px; display: flex; gap: 8px; }

.pagination { display: flex; justify-content: center; padding: 24px 0; }
</style>
