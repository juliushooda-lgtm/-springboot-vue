<template>
  <div class="favorites-page">
    <div class="page-header">
      <div class="header-inner">
        <button class="back-btn" @click="router.back()"><el-icon><ArrowLeft /></el-icon> 返回</button>
        <h2>我的收藏</h2>
      </div>
    </div>

    <div class="page-body">
      <div v-loading="loading" class="product-grid">
        <div v-for="item in list" :key="item.id" class="product-item" @click="router.push(`/product/${item.id}`)">
          <div class="item-image">
            <el-image :src="item.images?.[0]" fit="cover" lazy>
              <template #error><div class="img-err"><el-icon><Picture /></el-icon></div></template>
            </el-image>
          </div>
          <div class="item-info">
            <p class="item-title">{{ item.title }}</p>
            <div class="item-price-row">
              <span class="price">¥{{ item.price }}</span>
              <span v-if="item.originalPrice" class="original">¥{{ item.originalPrice }}</span>
            </div>
            <div class="item-seller">
              <el-avatar :src="item.seller?.avatar" :size="18">{{ item.seller?.nickname?.[0] }}</el-avatar>
              <span>{{ item.seller?.nickname }}</span>
            </div>
          </div>
          <button class="unfav-btn" @click.stop="handleUnfavorite(item.id)">
            <el-icon><StarFilled /></el-icon>
          </button>
        </div>
      </div>

      <el-empty v-if="!loading && list.length === 0" description="还没有收藏任何商品">
        <el-button type="primary" @click="router.push('/')">去逛逛</el-button>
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
import { getMyFavorites, unfavoriteProduct } from '@/api/product'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Picture, StarFilled } from '@element-plus/icons-vue'

const router = useRouter()
const list = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = 12
const total = ref(0)

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getMyFavorites({ page: page.value, size: pageSize })
    list.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

const handleUnfavorite = async (id) => {
  await unfavoriteProduct(id)
  list.value = list.value.filter(i => i.id !== id)
  total.value--
  ElMessage.success('已取消收藏')
}

onMounted(fetchList)
</script>

<style scoped lang="scss">
.favorites-page { min-height: 100vh; background: #f7f8fc; }

.page-header {
  background: rgba(255,255,255,0.85); backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(0,0,0,0.06); position: sticky; top: 0; z-index: 10;
  .header-inner {
    max-width: 1200px; margin: 0 auto; padding: 0 24px;
    height: 60px; display: flex; align-items: center; gap: 16px;
    h2 { margin: 0; font-size: 18px; font-weight: 600; }
  }
}

.back-btn {
  display: flex; align-items: center; gap: 6px; border: none;
  background: #f4f5f7; padding: 8px 14px; border-radius: 10px;
  cursor: pointer; font-size: 14px; color: #555;
  &:hover { background: #eee; }
}

.page-body { max-width: 1200px; margin: 24px auto; padding: 0 24px; }

.product-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 16px;
}

.product-item {
  background: #fff; border-radius: 16px; overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); cursor: pointer; position: relative;
  transition: transform 0.2s;
  &:hover { transform: translateY(-3px); }
}

.item-image {
  height: 180px;
  .el-image { width: 100%; height: 100%; }
  .img-err { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; background: #f5f5f5; color: #ccc; font-size: 32px; }
}

.item-info { padding: 12px 14px; }
.item-title { margin: 0 0 8px; font-size: 13px; color: #333; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.item-price-row { display: flex; align-items: baseline; gap: 8px; margin-bottom: 8px; }
.price { font-size: 18px; font-weight: 700; color: #ff4757; }
.original { font-size: 12px; color: #ccc; text-decoration: line-through; }
.item-seller { display: flex; align-items: center; gap: 6px; font-size: 12px; color: #aaa; }

.unfav-btn {
  position: absolute; top: 10px; right: 10px;
  width: 32px; height: 32px; border-radius: 50%; border: none;
  background: rgba(255,255,255,0.9); color: #ff4757;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer; font-size: 16px;
  &:hover { background: #fff; transform: scale(1.1); }
}

.pagination { display: flex; justify-content: center; padding: 24px 0; }
</style>
