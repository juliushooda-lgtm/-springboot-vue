<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <div class="stat-cards">
      <div v-for="card in statCards" :key="card.key" class="stat-card" :style="{ '--color': card.color }">
        <div class="card-icon"><el-icon :size="24"><component :is="card.icon" /></el-icon></div>
        <div class="card-info">
          <div class="card-value">{{ stats[card.key] ?? '-' }}</div>
          <div class="card-label">{{ card.label }}</div>
        </div>
        <div class="card-bg"></div>
      </div>
    </div>

    <!-- 最新商品 + 最新订单 -->
    <div class="tables-row">
      <div class="table-card">
        <div class="table-header">
          <h3>最新商品</h3>
          <router-link to="/admin/products" class="view-all">查看全部 →</router-link>
        </div>
        <el-table :data="latestProducts" size="small" :show-header="true">
          <el-table-column prop="title" label="商品名称" show-overflow-tooltip />
          <el-table-column prop="price" label="价格" width="90">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '在售' : '下架' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="table-card">
        <div class="table-header">
          <h3>最新订单</h3>
          <router-link to="/admin/orders" class="view-all">查看全部 →</router-link>
        </div>
        <el-table :data="latestOrders" size="small">
          <el-table-column prop="orderNo" label="订单号" width="160" show-overflow-tooltip />
          <el-table-column prop="totalAmount" label="金额" width="90">
            <template #default="{ row }">¥{{ row.totalAmount }}</template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="orderTagType(row.status)" size="small">{{ orderStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getStats, getAdminProducts, getAdminOrders } from '@/api/admin'
import { User, Goods, List, ShoppingCart } from '@element-plus/icons-vue'

const stats = ref({})
const latestProducts = ref([])
const latestOrders = ref([])

const statCards = [
  { key: 'totalUsers',      label: '注册用户',   icon: 'User',         color: '#667eea' },
  { key: 'totalProducts',   label: '商品总数',   icon: 'Goods',        color: '#f093fb' },
  { key: 'onSaleProducts',  label: '在售商品',   icon: 'ShoppingCart', color: '#4facfe' },
  { key: 'totalOrders',     label: '订单总数',   icon: 'List',         color: '#43e97b' },
  { key: 'pendingOrders',   label: '待支付订单', icon: 'List',         color: '#fa709a' },
  { key: 'completedOrders', label: '已完成订单', icon: 'List',         color: '#a18cd1' },
]

const orderStatusText = (s) => ({ 1: '待支付', 2: '待发货', 3: '待收货', 4: '已完成', 5: '已取消' }[s] || '-')
const orderTagType = (s) => ({ 1: 'warning', 2: 'primary', 3: '', 4: 'success', 5: 'info' }[s] || '')

onMounted(async () => {
  const [s, p, o] = await Promise.all([
    getStats(),
    getAdminProducts({ page: 1, size: 5 }),
    getAdminOrders({ page: 1, size: 5 })
  ])
  stats.value = s.data
  latestProducts.value = p.data.list
  latestOrders.value = o.data.list
})
</script>

<style scoped lang="scss">
.stat-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  position: relative;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);

  .card-icon {
    width: 52px; height: 52px;
    background: linear-gradient(135deg, var(--color), color-mix(in srgb, var(--color) 70%, #fff));
    border-radius: 14px;
    display: flex; align-items: center; justify-content: center;
    color: #fff;
    flex-shrink: 0;
  }

  .card-value { font-size: 28px; font-weight: 700; color: #1a1a1a; line-height: 1; }
  .card-label { font-size: 13px; color: #aaa; margin-top: 4px; }

  .card-bg {
    position: absolute; right: -20px; bottom: -20px;
    width: 80px; height: 80px; border-radius: 50%;
    background: var(--color);
    opacity: 0.06;
  }
}

.tables-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.table-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;

  h3 { margin: 0; font-size: 15px; font-weight: 600; }

  .view-all {
    font-size: 13px;
    color: #667eea;
    text-decoration: none;
    &:hover { text-decoration: underline; }
  }
}

@media (max-width: 1024px) {
  .tables-row { grid-template-columns: 1fr; }
}
</style>
