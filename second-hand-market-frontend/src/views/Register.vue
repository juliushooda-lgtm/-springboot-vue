<template>
  <div class="auth-scene">
    <div class="scene-bg">
      <div class="orb o1"></div><div class="orb o2"></div><div class="orb o3"></div>
    </div>

    <div class="auth-wrap">
      <div class="auth-brand">
        <div class="brand-icon">🌿</div>
        <h2>加入我们</h2>
        <p>让闲置物品流动起来，让好物找到新主人</p>
        <div class="brand-pills">
          <span>✨ 免费注册</span>
          <span>🔒 安全可靠</span>
          <span>🎯 精准匹配</span>
        </div>
      </div>

      <div class="auth-card">
        <h3>创建账号</h3>
        <p class="auth-sub">已有账号？<span @click="router.push('/login')">立即登录</span></p>

        <el-form ref="formRef" :model="form" :rules="rules" class="auth-form">
          <el-form-item prop="username">
            <div class="field">
              <el-icon><User /></el-icon>
              <el-input v-model="form.username" placeholder="用户名（3-20位）" size="large" />
            </div>
          </el-form-item>
          <el-form-item prop="email">
            <div class="field">
              <el-icon><Message /></el-icon>
              <el-input v-model="form.email" placeholder="邮箱地址" size="large" />
            </div>
          </el-form-item>
          <el-form-item prop="password">
            <div class="field">
              <el-icon><Lock /></el-icon>
              <el-input v-model="form.password" type="password" placeholder="密码（6-20位）" size="large" show-password />
            </div>
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <div class="field">
              <el-icon><Lock /></el-icon>
              <el-input v-model="form.confirmPassword" type="password" placeholder="确认密码"
                size="large" show-password @keyup.enter="handleRegister" />
            </div>
          </el-form-item>
          <button class="submit-btn" :class="{ loading }" @click.prevent="handleRegister">
            <span v-if="!loading">注 册</span>
            <span v-else>注册中...</span>
          </button>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Message, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { register } from '@/api/auth'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', email: '', password: '', confirmPassword: '' })
const rules = {
  username: [{ required: true, min: 3, max: 20, message: '用户名3-20位', trigger: 'blur' }],
  email: [{ required: true, type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
  password: [{ required: true, min: 6, max: 20, message: '密码6-20位', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: (r, v, cb) => v !== form.password ? cb(new Error('两次密码不一致')) : cb(), trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await register(form)
    ElMessage.success('注册成功，请登录')
    setTimeout(() => router.push('/login'), 1000)
  } catch (e) {}
  finally { loading.value = false }
}
</script>

<style scoped lang="scss">
$sage: #B5C4B1; $blue: #A8B5C4; $rose: #C4A8B5; $warm: #C9B8A8; $olive: #B8C4A8;
$bg: #EAE4DC; $text: #3D3530; $muted: #9A9088;

.auth-scene {
  min-height: 100vh; background: $bg;
  display: flex; align-items: center; justify-content: center;
  position: relative; overflow: hidden;
}
.scene-bg { position: fixed; inset: 0; pointer-events: none; z-index: 0; }
.orb {
  position: absolute; border-radius: 50%; filter: blur(70px); opacity: 0.2;
  animation: float 12s ease-in-out infinite;
  &.o1 { width: 450px; height: 450px; background: $olive; top: -100px; right: -100px; }
  &.o2 { width: 380px; height: 380px; background: $warm; bottom: -80px; left: -80px; animation-delay: 4s; }
  &.o3 { width: 280px; height: 280px; background: $rose; top: 30%; right: 20%; animation-delay: 8s; }
}
@keyframes float { 0%,100% { transform: translateY(0); } 50% { transform: translateY(-25px); } }

.auth-wrap {
  position: relative; z-index: 1;
  display: flex;
  background: rgba(255,255,255,0.3);
  backdrop-filter: blur(28px);
  -webkit-backdrop-filter: blur(28px);
  border: 1px solid rgba(255,255,255,0.6);
  border-radius: 28px;
  box-shadow: 0 24px 64px rgba(100,90,80,0.12), inset 0 1px 0 rgba(255,255,255,0.8);
  overflow: hidden; max-width: 820px; width: 100%; margin: 24px;
}

.auth-brand {
  width: 300px; flex-shrink: 0;
  background: linear-gradient(160deg, rgba($olive,0.4), rgba($warm,0.35), rgba($rose,0.25));
  border-right: 1px solid rgba(255,255,255,0.5);
  padding: 52px 36px;
  display: flex; flex-direction: column; justify-content: center;
  .brand-icon { font-size: 48px; margin-bottom: 16px; }
  h2 { margin: 0 0 10px; font-size: 26px; font-weight: 800; color: $text; }
  p { color: $muted; font-size: 14px; line-height: 1.7; margin: 0 0 28px; }
}

.brand-pills {
  display: flex; flex-direction: column; gap: 8px;
  span {
    background: rgba(255,255,255,0.4); backdrop-filter: blur(8px);
    border: 1px solid rgba(255,255,255,0.6);
    padding: 7px 14px; border-radius: 12px; font-size: 13px; color: $text;
  }
}

.auth-card { flex: 1; padding: 52px 40px; }
.auth-card h3 { margin: 0 0 8px; font-size: 24px; font-weight: 700; color: $text; }
.auth-sub {
  margin: 0 0 28px; font-size: 14px; color: $muted;
  span { color: #8FA88A; cursor: pointer; font-weight: 500; &:hover { text-decoration: underline; } }
}

.auth-form { :deep(.el-form-item) { margin-bottom: 14px; } }

.field {
  position: relative; width: 100%;
  .el-icon { position: absolute; left: 14px; top: 50%; transform: translateY(-50%); z-index: 1; color: $muted; font-size: 15px; }
  :deep(.el-input__wrapper) {
    padding-left: 40px; border-radius: 13px;
    background: rgba(255,255,255,0.45); backdrop-filter: blur(8px);
    border: 1px solid rgba(255,255,255,0.65); box-shadow: none;
    &:hover { border-color: rgba($olive,0.5); }
    &.is-focus { border-color: rgba($sage,0.6); box-shadow: 0 0 0 3px rgba($sage,0.12); }
  }
}

.submit-btn {
  width: 100%; height: 48px; margin-top: 8px;
  background: linear-gradient(135deg, rgba($olive,0.65), rgba($sage,0.65));
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.5);
  color: #fff; border-radius: 14px;
  font-size: 16px; font-weight: 600; cursor: pointer;
  box-shadow: 0 6px 20px rgba(100,90,80,0.15);
  transition: all 0.25s;
  &:hover { transform: translateY(-2px); box-shadow: 0 10px 28px rgba(100,90,80,0.2); }
  &.loading { opacity: 0.7; cursor: not-allowed; }
}

@media (max-width: 640px) { .auth-brand { display: none; } }
</style>
