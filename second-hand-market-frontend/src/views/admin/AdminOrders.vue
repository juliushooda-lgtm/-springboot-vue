<template>
  <div class="admin-page">
    <div class="page-toolbar">
      <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width:140px" @change="fetchList">
        <el-option label="待支付" :value="1" />
        <el-option label="待发货" :value="2" />
        <el-option label="待收货" :value="3" />
        <el-option label="已完成" :value="4" />
        <el-option label="已取消" :value="5" />
      </el-select>
      <el-button type="primary" @click="fetchList">筛选</el-button>
      <span class="total-tip">共 <strong>{{ total }}</strong> 笔订单</span>
    </div>

    <div class="table-card">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="200" show-overflow-tooltip />
        <el-table-column prop="productTitle" label="商品" min-width="180" show-overflow-tooltip />
        <el-table-column prop="totalAmount" label="金额" width="100">
          <template #default="{ row }">
            <span class="price">¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="buyerId" label="买家ID" width="90" align="center" />
        <el-table-column prop="sellerId" label="卖家ID" width="90" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="orderTagType(row.status)" size="small">{{ orderStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="下单时间" width="160">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column prop="paymentTime" label="支付时间" width="160">
          <template #default="{ row }">{{ formatTime(row.paymentTime) }}</template>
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
import { getAdminOrders } from '@/api/admin'

const list = ref([])
const loading = ref(false)
const statusFilter = ref(null)
const page = ref(1)
const pageSize = 10
const total = ref(0)

const orderStatusText = (s) => ({ 1: '待支付', 2: '待发货', 3: '待收货', 4: '已完成', 5: '已取消' }[s] || '-')
const orderTagType = (s) => ({ 1: 'warning', 2: 'primary', 3: '', 4: 'success', 5: 'info' }[s] || '')
const formatTime = (t) => t ? new Date(t).toLocaleString('zh-CN') : '-'

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getAdminOrders({ page: page.value, size: pageSize, status: statusFilter.value })
    list.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

onMounted(fetchList)
</script>

<style scoped lang="scss">
.admin-page { display: flex; flex-direction: column; gap: 16px; }

.page-toolbar {
  display: flex; align-items: center; gap: 12px;
  background: #fff; padding: 16px 20px; border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  .total-tip { margin-left: auto; font-size: 13px; color: #aaa; strong { color: #667eea; } }
}

.table-card {
  background: #fff; border-radius: 12px; padding: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.price { font-weight: 600; color: #ff4757; }
.pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
