<template>
  <div class="admin-page">
    <div class="page-toolbar">
      <el-input v-model="keyword" placeholder="搜索用户名/昵称" clearable style="width:260px"
        @keyup.enter="fetchList" @clear="fetchList">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" @click="fetchList">搜索</el-button>
      <span class="total-tip">共 <strong>{{ total }}</strong> 位用户</span>
    </div>

    <div class="table-card">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="用户" min-width="160">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :src="row.avatar" :size="32">{{ row.nickname?.[0] }}</el-avatar>
              <div>
                <div class="user-name">{{ row.nickname }}</div>
                <div class="user-sub">@{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="160" show-overflow-tooltip />
        <el-table-column prop="creditScore" label="信誉分" width="90" align="center" />
        <el-table-column prop="role" label="角色" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.role === 1 ? 'danger' : 'info'" size="small">
              {{ row.role === 1 ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="160">
          <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button v-if="row.role !== 1" size="small"
              :type="row.status === 1 ? 'danger' : 'success'"
              @click="toggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <span v-else class="admin-tag">管理员</span>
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
import { getAdminUsers, updateUserStatus } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

const list = ref([])
const loading = ref(false)
const keyword = ref('')
const page = ref(1)
const pageSize = 10
const total = ref(0)

const formatTime = (t) => t ? new Date(t).toLocaleDateString('zh-CN') : '-'

const fetchList = async () => {
  loading.value = true
  try {
    const res = await getAdminUsers({ page: page.value, size: pageSize, keyword: keyword.value })
    list.value = res.data.list
    total.value = res.data.total
  } finally { loading.value = false }
}

const toggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 0 ? '禁用' : '启用'
  await ElMessageBox.confirm(`确定${action}用户 "${row.nickname}" 吗？`, '提示', { type: 'warning' })
  await updateUserStatus(row.id, newStatus)
  row.status = newStatus
  ElMessage.success(`${action}成功`)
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

.user-cell { display: flex; align-items: center; gap: 10px; }
.user-name { font-size: 14px; font-weight: 500; }
.user-sub { font-size: 12px; color: #aaa; }
.admin-tag { font-size: 12px; color: #aaa; }
.pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
