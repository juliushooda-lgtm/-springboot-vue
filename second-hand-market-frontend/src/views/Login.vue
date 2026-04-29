<template>
  <div class="auth-scene">
    <!-- 背景装饰 -->
    <div class="scene-bg">
      <div class="orb o1"></div>
      <div class="orb o2"></div>
      <div class="orb o3"></div>
      <div class="fountain-deco">
        <div class="fd-pool"></div>
        <div class="fd-base"></div>
        <div class="fd-tier"></div>
        <div class="fd-top"></div>
        <div class="fd-jet fj1"></div>
        <div class="fd-jet fj2"></div>
        <div class="fd-jet fj3"></div>
      </div>
    </div>

    <div class="auth-wrap">
      <!-- 左侧品牌 -->
      <div class="auth-brand">
        <div class="brand-icon">⛲</div>
        <h2>闲置市集</h2>
        <p>每一件闲置，都有它的故事与归宿</p>
        <div class="brand-pills">
          <span>🌿 品质保证</span>
          <span>💫 安心交易</span>
          <span>🎁 好物流转</span>
        </div>
      </div>

      <!-- 右侧表单 -->
      <div class="auth-card">
        <h3>欢迎回来</h3>
        <p class="auth-sub">还没有账号？<span @click="router.push('/register')">立即注册</span></p>

        <el-form ref="formRef" :model="form" :rules="rules" class="auth-form">
          <el-form-item prop="username">
            <div class="field">
              <el-icon><User /></el-icon>
              <el-input v-model="form.username" placeholder="用户名" size="large" />
            </div>
          </el-form-item>
          <el-form-item prop="password">
            <div class="field">
              <el-icon><Lock /></el-icon>
              <el-input v-model="form.password" type="password" placeholder="密码"
                size="large" show-password @keyup.enter="handleLogin" />
            </div>
          </el-form-item>
          <button class="submit-btn" :class="{ loading }" @click.prevent="handleLogin">
            <span v-if="!loading">登 录</span>
            <span v-else>登录中...</span>
          </button>
        </el-form>

        <div class="demo-tip">
          <el-icon><InfoFilled /></el-icon>
          测试账号：demo / 123456 &nbsp;|&nbsp; 管理员：admin / 123456
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { User, Lock, InfoFilled } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login(form)
    router.push(route.query.redirect || '/')
  } catch (e) {}
  finally { loading.value = false }
}
</script>

<style scoped lang="scss">
$sage: #B5C4B1; $blue: #A8B5C4; $rose: #C4A8B5; $warm: #C9B8A8;
$bg: #EAE4DC; $text: #3D3530; $muted: #9A9088;

.auth-scene {
  min-height: 100vh; background: $bg;
  display: flex; align-items: center; justify-content: center;
  position: relative; overflow: hidden;
}

.scene-bg {
  position: fixed; inset: 0; pointer-events: none; z-index: 0;
}

.orb {
  position: absolute; border-radius: 50%; filter: blur(70px); opacity: 0.2;
  animation: float 12s ease-in-out infinite;
  &.o1 { width: 500px; height: 500px; background: $sage; top: -150px; left: -150px; }
  &.o2 { width: 400px; height: 400px; background: $blue; bottom: -100px; right: -100px; animation-delay: 4s; }
  &.o3 { width: 300px; height: 300px; background: $rose; top: 40%; left: 40%; animation-delay: 8s; }
}

@keyframes float {
  0%,100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-25px) scale(1.04); }
}

.fountain-deco {
  position: absolute; bottom: 0; left: 50%; transform: translateX(-50%);
  opacity: 0.35;
}

.fd-pool {
  position: absolute; bottom: -30px; left: 50%; transform: translateX(-50%);
  width: 300px; height: 60px;
  background: radial-gradient(ellipse, rgba($blue,0.3), transparent 70%);
  border-radius: 50%;
}
.fd-base {
  position: absolute; bottom: 10px; left: 50%; transform: translateX(-50%);
  width: 100px; height: 20px;
  background: linear-gradient(180deg, rgba($warm,0.4), rgba($sage,0.2));
  border-radius: 50% 50% 0 0 / 10px 10px 0 0;
  border: 1px solid rgba(255,255,255,0.4);
}
.fd-tier {
  position: absolute; bottom: 26px; left: 50%; transform: translateX(-50%);
  width: 60px; height: 16px;
  background: linear-gradient(180deg, rgba($warm,0.35), rgba($sage,0.2));
  border-radius: 50% 50% 0 0 / 8px 8px 0 0;
  border: 1px solid rgba(255,255,255,0.4);
}
.fd-top {
  position: absolute; bottom: 40px; left: 50%; transform: translateX(-50%);
  width: 10px; height: 10px; border-radius: 50%;
  background: rgba($blue,0.5);
}
.fd-jet {
  position: absolute; bottom: 45px; left: 50%;
  width: 2px; background: linear-gradient(180deg, rgba($blue,0.6), transparent);
  border-radius: 1px; transform-origin: bottom center;
  animation: jet 3s ease-in-out infinite;
  &.fj1 { height: 80px; transform: translateX(-50%) rotate(-20deg); }
  &.fj2 { height: 100px; transform: translateX(-50%) rotate(0deg); animation-delay: 0.2s; }
  &.fj3 { height: 80px; transform: translateX(-50%) rotate(20deg); }
}
@keyframes jet {
  0%,100% { opacity: 0.5; }
  50% { opacity: 0.8; }
}

.auth-wrap {
  position: relative; z-index: 1;
  display: flex; gap: 0;
  background: rgba(255,255,255,0.3);
  backdrop-filter: blur(28px);
  -webkit-backdrop-filter: blur(28px);
  border: 1px solid rgba(255,255,255,0.6);
  border-radius: 28px;
  box-shadow: 0 24px 64px rgba(100,90,80,0.12), inset 0 1px 0 rgba(255,255,255,0.8);
  overflow: hidden;
  max-width: 820px; width: 100%;
  margin: 24px;
}

.auth-brand {
  width: 320px; flex-shrink: 0;
  background: linear-gradient(160deg, rgba($sage,0.45), rgba($blue,0.35), rgba($rose,0.3));
  backdrop-filter: blur(16px);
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
    background: rgba(255,255,255,0.4);
    backdrop-filter: blur(8px);
    border: 1px solid rgba(255,255,255,0.6);
    padding: 7px 14px; border-radius: 12px;
    font-size: 13px; color: $text;
  }
}

.auth-card {
  flex: 1; padding: 52px 40px;
  h3 { margin: 0 0 8px; font-size: 24px; font-weight: 700; color: $text; }
}

.auth-sub {
  margin: 0 0 32px; font-size: 14px; color: $muted;
  span { color: #7A96AA; cursor: pointer; font-weight: 500;
    &:hover { text-decoration: underline; } }
}

.auth-form { :deep(.el-form-item) { margin-bottom: 16px; } }

.field {
  position: relative; width: 100%;
  .el-icon {
    position: absolute; left: 14px; top: 50%; transform: translateY(-50%);
    z-index: 1; color: $muted; font-size: 15px;
  }
  :deep(.el-input__wrapper) {
    padding-left: 40px; border-radius: 13px;
    background: rgba(255,255,255,0.45);
    backdrop-filter: blur(8px);
    border: 1px solid rgba(255,255,255,0.65);
    box-shadow: none;
    &:hover { border-color: rgba($sage,0.5); }
    &.is-focus { border-color: rgba($blue,0.6); box-shadow: 0 0 0 3px rgba($blue,0.12); }
  }
}

.submit-btn {
  width: 100%; height: 48px; margin-top: 8px;
  background: linear-gradient(135deg, rgba($sage,0.7), rgba($blue,0.7));
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.5);
  color: #fff; border-radius: 14px;
  font-size: 16px; font-weight: 600; cursor: pointer;
  box-shadow: 0 6px 20px rgba(100,90,80,0.15);
  transition:
    transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1),
    box-shadow 0.3s ease;
  &:hover:not(.loading)  { transform: translateY(-3px) scale(1.02); box-shadow: 0 12px 32px rgba(100,90,80,0.22); }
  &:active:not(.loading) { transform: translateY(1px) scale(0.97); transition-duration: 0.1s; }
  &.loading { opacity: 0.7; cursor: not-allowed; }
}

.demo-tip {
  display: flex; align-items: center; gap: 6px; margin-top: 20px;
  padding: 10px 14px;
  background: rgba(255,255,255,0.35);
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255,255,255,0.55);
  border-radius: 12px; font-size: 12px; color: $muted;
}

@media (max-width: 640px) { .auth-brand { display: none; } }
</style>
