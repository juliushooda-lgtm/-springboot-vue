<template>
  <div class="admin-layout">
    <!-- 侧边栏 -->
    <aside class="admin-sidebar">
      <div class="sidebar-logo">
        <div class="logo-icon"><el-icon :size="20"><Setting /></el-icon></div>
        <span>管理后台</span>
      </div>

      <nav class="sidebar-nav">
        <router-link v-for="item in navItems" :key="item.path"
          :to="item.path" class="nav-item" active-class="active">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <router-link to="/" class="nav-item">
          <el-icon><House /></el-icon>
          <span>返回前台</span>
        </router-link>
        <div class="nav-item" @click="handleLogout">
          <el-icon><SwitchButton /></el-icon>
          <span>退出登录</span>
        </div>
      </div>
    </aside>

    <!-- 主内容 -->
    <div class="admin-main">
      <header class="admin-header">
        <div class="header-title">{{ currentTitle }}</div>
        <div class="header-user">
          <el-avatar :src="userStore.avatar" :size="32">{{ userStore.nickname?.[0] }}</el-avatar>
          <span>{{ userStore.nickname }}</span>
          <el-tag type="danger" size="small">管理员</el-tag>
        </div>
      </header>
      <div class="admin-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { Setting, DataAnalysis, User, Goods, List, House, SwitchButton } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const navItems = [
  { path: '/admin', label: '数据概览', icon: 'DataAnalysis' },
  { path: '/admin/users', label: '用户管理', icon: 'User' },
  { path: '/admin/products', label: '商品管理', icon: 'Goods' },
  { path: '/admin/orders', label: '订单管理', icon: 'List' },
]

const currentTitle = computed(() => navItems.find(i => i.path === route.path)?.label || '管理后台')

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped lang="scss">
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #f0f2f5;
}

.admin-sidebar {
  width: 220px;
  flex-shrink: 0;
  background: #1a1d2e;
  display: flex;
  flex-direction: column;
  position: fixed;
  top: 0; left: 0; bottom: 0;
}

.sidebar-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 24px 20px;
  color: #fff;
  font-size: 16px;
  font-weight: 700;
  border-bottom: 1px solid rgba(255,255,255,0.08);

  .logo-icon {
    width: 36px; height: 36px;
    background: linear-gradient(135deg, #667eea, #764ba2);
    border-radius: 10px;
    display: flex; align-items: center; justify-content: center;
  }
}

.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 14px;
  border-radius: 10px;
  color: rgba(255,255,255,0.6);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  text-decoration: none;

  &:hover { background: rgba(255,255,255,0.08); color: #fff; }

  &.active {
    background: linear-gradient(135deg, rgba(102,126,234,0.3), rgba(118,75,162,0.3));
    color: #fff;
    font-weight: 500;
  }

  .el-icon { font-size: 16px; }
}

.sidebar-footer {
  padding: 12px;
  border-top: 1px solid rgba(255,255,255,0.08);
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.admin-main {
  margin-left: 220px;
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.admin-header {
  background: #fff;
  padding: 0 24px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  position: sticky;
  top: 0;
  z-index: 10;

  .header-title { font-size: 16px; font-weight: 600; color: #1a1a1a; }

  .header-user {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 14px;
    color: #555;
  }
}

.admin-content {
  padding: 24px;
  flex: 1;
}
</style>
