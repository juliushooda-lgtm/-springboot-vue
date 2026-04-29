<template>
  <div class="orders-page">
    <div class="page-header">
      <div class="header-inner">
        <button class="back-btn" @click="router.back()"><el-icon><ArrowLeft /></el-icon> 返回</button>
        <h2>我的订单</h2>
      </div>
    </div>

    <div class="page-body">
      <!-- 状态筛选 -->
      <div class="status-tabs">
        <button v-for="tab in tabs" :key="tab.value" class="tab-btn"
          :class="{ active: activeStatus === tab.value }"
          @click="activeStatus = tab.value; page = 1; fetchList()">
          {{ tab.label }}
        </button>
      </div>

      <div v-loading="loading" class="order-list">
        <div v-for="order in list" :key="order.id" class="order-card">
          <div class="order-header">
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <span class="order-status" :class="`s${order.status}`">{{ statusText(order.status) }}</span>
          </div>

          <div class="order-product" @click="router.push(`/product/${order.productId}`)">
            <el-image :src="order.productImage" fit="cover" class="product-img">
              <template #error><div class="img-err"><el-icon><Picture /></el-icon></div></template>
            </el-image>
            <div class="product-info">
              <p class="product-title">{{ order.productTitle }}</p>
              <p class="product-price">¥{{ order.totalAmount }}</p>
            </div>
          </div>

          <div class="order-footer">
            <span class="order-time">{{ formatTime(order.createdAt) }}</span>
            <div class="order-actions">
              <el-button v-if="order.status === 1" size="small" type="primary" @click="handlePay(order.orderNo)">
                立即支付
              </el-button>
              <el-button v-if="order.status === 1" size="small" @click="handleCancel(order.orderNo)">
                取消订单
              </el-button>
              <el-button v-if="order.status === 2" size="small" type="success" @click="handleConfirm(order.orderNo)">
                确认收货
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && list.length === 0" description="暂无订单记录">
        <el-button type="primary" @click="router.push('/')">去购物</el-button>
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
import { getMyOrders, payOrder, cancelOrder } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Picture } from '@element-plus/icons-vue'

const router = useRouter()
const list = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = 10
const total = ref(0)
const activeStatus = ref(0)

const tabs = [
  { label: '全部', value: 0 },
  { label: '待支付', value: 1 },
  { label: '待发货', value: 2 },
  { label: '待收货', value: 3 },
  { label: '已完成', value: 4 },
  { label: '已取消', value: 5 },
]

const statusText = (s) => ({ 1: '待支付', 2: '待发货', 3: '待收货', 4: '已完成', 5: '已取消' }[s] || '未知')

const formatTime = (t) => t ? new Date(t).toLocaleString('zh-CN') : ''

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getMyOrders({ status: activeStatus.value, page: page.value, size: pageSize })
    list.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

const handlePay = async (orderNo) => {
  await payOrder(orderNo)
  ElMessage.success('支付成功')
  fetchList()
}

const handleCancel = async (orderNo) => {
  await ElMessageBox.confirm('确定取消这个订单吗？', '提示', { type: 'warning' })
  await cancelOrder(orderNo)
  ElMessage.success('订单已取消')
  fetchList()
}

const handleConfirm = async (orderNo) => {
  await ElMessageBox.confirm('确认已收到商品？', '确认收货', { type: 'info' })
  ElMessage.success('确认收货成功')
  fetchList()
}

onMounted(fetchList)
</script>

<style scoped lang="scss">
.orders-page { min-height: 100vh; background: #f7f8fc; }

.page-header {
  background: rgba(255,255,255,0.85); backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(0,0,0,0.06); position: sticky; top: 0; z-index: 10;
  .header-inner {
    max-width: 900px; margin: 0 auto; padding: 0 24px;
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

.page-body { max-width: 900px; margin: 24px auto; padding: 0 24px; }

.status-tabs {
  display: flex; gap: 8px; margin-bottom: 20px; overflow-x: auto;
  scrollbar-width: none; &::-webkit-scrollbar { display: none; }
}

.tab-btn {
  padding: 8px 18px; border-radius: 20px; border: none;
  background: #fff; color: #666; font-size: 13px; cursor: pointer;
  white-space: nowrap; transition: all 0.2s;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  &:hover { background: #f0f0f0; }
  &.active { background: linear-gradient(135deg, #667eea, #764ba2); color: #fff; box-shadow: 0 4px 12px rgba(102,126,234,0.3); }
}

.order-list { display: flex; flex-direction: column; gap: 16px; }

.order-card {
  background: #fff; border-radius: 16px; overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.order-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 14px 20px; border-bottom: 1px solid #f5f5f5;
  .order-no { font-size: 12px; color: #aaa; }
  .order-status { font-size: 13px; font-weight: 600; }
  .s1 { color: #e6a23c; } .s2 { color: #409eff; }
  .s3 { color: #67c23a; } .s4 { color: #909399; } .s5 { color: #f56c6c; }
}

.order-product {
  display: flex; gap: 14px; padding: 16px 20px; cursor: pointer;
  &:hover { background: #fafafa; }
}

.product-img {
  width: 80px; height: 80px; border-radius: 10px; flex-shrink: 0;
  .img-err { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; background: #f5f5f5; color: #ccc; }
}

.product-info { flex: 1; }
.product-title { margin: 0 0 8px; font-size: 14px; color: #333; }
.product-price { margin: 0; font-size: 18px; font-weight: 700; color: #ff4757; }

.order-footer {
  display: flex; justify-content: space-between; align-items: center;
  padding: 12px 20px; border-top: 1px solid #f5f5f5;
  .order-time { font-size: 12px; color: #aaa; }
  .order-actions { display: flex; gap: 8px; }
}

.pagination { display: flex; justify-content: center; padding: 24px 0; }
</style>
