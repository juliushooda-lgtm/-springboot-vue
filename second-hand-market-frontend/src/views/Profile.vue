<template>
  <div class="profile-page">
    <div class="page-header">
      <div class="header-inner">
        <button class="back-btn" @click="router.push('/')">
          <el-icon><ArrowLeft /></el-icon> 返回首页
        </button>
        <h2>个人中心</h2>
      </div>
    </div>

    <div class="profile-body">
      <!-- 左侧卡片 -->
      <div class="profile-left">
        <div class="avatar-card">
          <div class="avatar-wrap">
            <el-avatar :src="form.avatar" :size="90">{{ form.nickname?.[0] }}</el-avatar>
            <div class="avatar-edit" @click="triggerAvatarInput">
              <el-icon><Camera /></el-icon>
            </div>
            <input ref="avatarInput" type="file" accept="image/*" hidden @change="handleAvatarChange" />
          </div>
          <h3>{{ form.nickname }}</h3>
          <p class="username">@{{ form.username }}</p>
          <div class="credit-badge">
            <el-icon><Medal /></el-icon>
            信誉分 {{ form.creditScore }}
          </div>
        </div>

        <div class="stats-card">
          <div class="stat-item" @click="router.push('/my-products')">
            <strong>{{ stats.products }}</strong>
            <span>发布</span>
          </div>
          <div class="stat-item" @click="router.push('/favorites')">
            <strong>{{ stats.favorites }}</strong>
            <span>收藏</span>
          </div>
          <div class="stat-item" @click="router.push('/orders')">
            <strong>{{ stats.orders }}</strong>
            <span>订单</span>
          </div>
        </div>
      </div>

      <!-- 右侧编辑 -->
      <div class="profile-right">
        <div class="edit-card">
          <h3 class="card-title">编辑资料</h3>
          <el-form :model="form" label-width="80px" class="edit-form">
            <el-form-item label="昵称">
              <el-input v-model="form.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio :label="0">保密</el-radio>
                <el-radio :label="1">男</el-radio>
                <el-radio :label="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="form.email" disabled />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="handleSave" style="width:100%">
                保存修改
              </el-button>
            </el-form-item>
          </el-form>
        </div>

        <div class="quick-links">
          <div class="link-item" @click="router.push('/my-products')">
            <el-icon><Goods /></el-icon>
            <span>我的发布</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="link-item" @click="router.push('/favorites')">
            <el-icon><Star /></el-icon>
            <span>我的收藏</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="link-item" @click="router.push('/orders')">
            <el-icon><List /></el-icon>
            <span>我的订单</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
          <div class="link-item danger" @click="handleLogout">
            <el-icon><SwitchButton /></el-icon>
            <span>退出登录</span>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getUserInfo, updateUserInfo } from '@/api/auth'
import { getMyProducts, getMyFavorites } from '@/api/product'
import { getMyOrders } from '@/api/order'
import { ElMessage } from 'element-plus'
import { ArrowLeft, ArrowRight, Camera, Medal, Goods, Star, List, SwitchButton } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const saving = ref(false)
const avatarInput = ref(null)

const form = reactive({
  username: '', nickname: '', avatar: '', email: '', phone: '', gender: 0, creditScore: 100
})

const stats = reactive({ products: 0, favorites: 0, orders: 0 })

onMounted(async () => {
  try {
    const res = await getUserInfo()
    Object.assign(form, res.data)
    userStore.updateUserInfo(res.data)
  } catch (e) {}

  try {
    const [p, f, o] = await Promise.all([
      getMyProducts({ page: 1, size: 1 }),
      getMyFavorites({ page: 1, size: 1 }),
      getMyOrders({ page: 1, size: 1 })
    ])
    stats.products = p.data.total
    stats.favorites = f.data.total
    stats.orders = o.data.total
  } catch (e) {}
})

const handleSave = async () => {
  saving.value = true
  try {
    await updateUserInfo({ nickname: form.nickname, phone: form.phone, gender: form.gender, avatar: form.avatar })
    userStore.updateUserInfo({ nickname: form.nickname, avatar: form.avatar })
    ElMessage.success('保存成功')
  } catch (e) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

const triggerAvatarInput = () => avatarInput.value?.click()

const handleAvatarChange = (e) => {
  const file = e.target.files[0]
  if (!file) return
  const reader = new FileReader()
  reader.onload = (ev) => { form.avatar = ev.target.result }
  reader.readAsDataURL(file)
}

const handleLogout = () => {
  userStore.logout()
  router.push('/')
}
</script>

<style scoped lang="scss">
.profile-page { min-height: 100vh; background: #f7f8fc; }

.page-header {
  background: rgba(255,255,255,0.85);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(0,0,0,0.06);
  position: sticky; top: 0; z-index: 10;
  .header-inner {
    max-width: 1000px; margin: 0 auto; padding: 0 24px;
    height: 60px; display: flex; align-items: center; gap: 16px;
    h2 { margin: 0; font-size: 18px; font-weight: 600; }
  }
}

.back-btn {
  display: flex; align-items: center; gap: 6px;
  border: none; background: #f4f5f7; padding: 8px 14px;
  border-radius: 10px; cursor: pointer; font-size: 14px; color: #555;
  &:hover { background: #eee; }
}

.profile-body {
  max-width: 1000px; margin: 32px auto; padding: 0 24px;
  display: flex; gap: 24px; align-items: flex-start;
}

.profile-left { width: 260px; flex-shrink: 0; display: flex; flex-direction: column; gap: 16px; }

.avatar-card {
  background: #fff; border-radius: 20px; padding: 32px 24px;
  text-align: center; box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  h3 { margin: 12px 0 4px; font-size: 18px; }
  .username { color: #aaa; font-size: 13px; margin: 0 0 12px; }
}

.avatar-wrap {
  position: relative; display: inline-block;
  .avatar-edit {
    position: absolute; bottom: 0; right: 0;
    width: 28px; height: 28px; background: #667eea; border-radius: 50%;
    display: flex; align-items: center; justify-content: center;
    color: #fff; cursor: pointer; font-size: 14px;
    &:hover { background: #764ba2; }
  }
}

.credit-badge {
  display: inline-flex; align-items: center; gap: 4px;
  background: linear-gradient(135deg, #f093fb20, #f5576c20);
  color: #f5576c; padding: 4px 14px; border-radius: 20px;
  font-size: 13px; font-weight: 600;
}

.stats-card {
  background: #fff; border-radius: 16px; padding: 20px;
  display: flex; box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  .stat-item {
    flex: 1; text-align: center; cursor: pointer;
    strong { display: block; font-size: 22px; font-weight: 700; color: #667eea; }
    span { font-size: 12px; color: #aaa; }
    &:hover strong { color: #764ba2; }
  }
}

.profile-right { flex: 1; display: flex; flex-direction: column; gap: 16px; }

.edit-card {
  background: #fff; border-radius: 20px; padding: 28px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  .card-title { margin: 0 0 24px; font-size: 16px; font-weight: 600; }
}

.quick-links {
  background: #fff; border-radius: 20px; overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  .link-item {
    display: flex; align-items: center; gap: 12px;
    padding: 16px 20px; cursor: pointer; transition: background 0.2s;
    font-size: 14px; color: #333; border-bottom: 1px solid #f5f5f5;
    &:last-child { border-bottom: none; }
    &:hover { background: #f9f9f9; }
    &.danger { color: #f56c6c; }
    .arrow { margin-left: auto; color: #ccc; }
    .el-icon:first-child { font-size: 18px; color: #667eea; }
    &.danger .el-icon:first-child { color: #f56c6c; }
  }
}
</style>
