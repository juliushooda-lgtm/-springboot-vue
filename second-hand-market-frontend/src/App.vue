<template>
  <div id="app">
    <router-view v-slot="{ Component, route }">
      <transition name="page" mode="out-in">
        <component :is="Component" :key="route.path" />
      </transition>
    </router-view>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

onMounted(() => {
  if (userStore.isLogin) {
    userStore.fetchUserInfo().catch(() => userStore.logout())
  }
})
</script>

<style lang="scss">
/* ===== 弹簧曲线变量 ===== */
:root {
  --spring:      cubic-bezier(0.34, 1.56, 0.64, 1);
  --spring-soft: cubic-bezier(0.25, 1.4,  0.5,  1);
  --spring-hard: cubic-bezier(0.34, 1.8,  0.64, 1);
  --spring-damp: cubic-bezier(0.22, 1.2,  0.36, 1);
}

* { margin: 0; padding: 0; box-sizing: border-box; }

body {
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Segoe UI', sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

#app { min-height: 100vh; }

/* ===== 页面切换弹簧动画 ===== */
.page-enter-active {
  animation: pageSpringIn 0.42s var(--spring-damp) both;
}
.page-leave-active {
  animation: pageOut 0.2s ease both;
}
@keyframes pageSpringIn {
  from { opacity: 0; transform: translateY(20px) scale(0.97); }
  to   { opacity: 1; transform: translateY(0)    scale(1); }
}
@keyframes pageOut {
  from { opacity: 1; transform: scale(1); }
  to   { opacity: 0; transform: scale(0.98) translateY(-8px); }
}

/* ===== Element Plus 弹簧覆盖 ===== */

/* 按钮弹簧 */
.el-button {
  font-weight: 500;
  transition: transform 0.35s var(--spring), box-shadow 0.25s ease, background 0.2s ease !important;

  &:hover:not(:disabled)  { transform: translateY(-2px) scale(1.03) !important; }
  &:active:not(:disabled) { transform: translateY(1px) scale(0.96) !important;
                             transition-duration: 0.1s !important; }
}

/* 对话框弹簧 */
.el-overlay-dialog .el-dialog {
  animation: dialogSpring 0.4s var(--spring) both !important;
}
@keyframes dialogSpring {
  from { opacity: 0; transform: scale(0.88) translateY(24px); }
  to   { opacity: 1; transform: scale(1)    translateY(0); }
}

/* 下拉菜单弹簧 */
.el-dropdown-menu {
  animation: dropSpring 0.32s var(--spring-soft) both !important;
  transform-origin: top center;
}
@keyframes dropSpring {
  from { opacity: 0; transform: scaleY(0.8) translateY(-6px); }
  to   { opacity: 1; transform: scaleY(1)   translateY(0); }
}

/* 消息提示弹簧 */
.el-message {
  animation: msgSpring 0.38s var(--spring) both !important;
}
@keyframes msgSpring {
  from { opacity: 0; transform: translateY(-16px) scale(0.92); }
  to   { opacity: 1; transform: translateY(0)     scale(1); }
}

/* 徽章弹簧 */
.el-badge__content {
  animation: badgePop 0.4s var(--spring-hard) both;
}
@keyframes badgePop {
  from { transform: scale(0) rotate(-15deg); }
  60%  { transform: scale(1.2) rotate(5deg); }
  to   { transform: scale(1) rotate(0); }
}

/* 抽屉弹簧 */
.el-drawer {
  animation: drawerSpring 0.4s var(--spring-damp) both !important;
}
@keyframes drawerSpring {
  from { transform: translateX(100%); }
  to   { transform: translateX(0); }
}

/* 分页弹簧 */
.el-pagination .el-pager li {
  transition: transform 0.3s var(--spring), background 0.2s ease !important;
  &:hover  { transform: scale(1.15) !important; }
  &.is-active { transform: scale(1.1) !important; }
}

/* 标签弹簧 */
.el-tag {
  transition: transform 0.3s var(--spring) !important;
  &:hover { transform: scale(1.06); }
}

/* 头像弹簧 */
.el-avatar {
  transition: transform 0.35s var(--spring) !important;
  &:hover { transform: scale(1.1); }
}

/* 图片弹簧 */
.el-image {
  transition: transform 0.4s var(--spring) !important;
}

/* 输入框聚焦弹簧 */
.el-input__wrapper, .el-textarea__wrapper {
  transition: transform 0.35s var(--spring), box-shadow 0.25s ease, border-color 0.2s ease !important;
  &.is-focus { transform: scaleX(1.008); }
}

/* 选择框弹簧 */
.el-select .el-input__wrapper {
  &:hover { transform: translateY(-1px); }
}

/* 滚动条 */
::-webkit-scrollbar { width: 6px; height: 6px; }
::-webkit-scrollbar-track { background: rgba(234,228,220,0.5); }
::-webkit-scrollbar-thumb {
  background: rgba(181,196,177,0.5);
  border-radius: 3px;
  &:hover { background: rgba(168,181,196,0.7); }
}
</style>
