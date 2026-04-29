<template>
  <div class="home">
    <!-- 背景：喷泉建筑造型 -->
    <div class="bg-scene" aria-hidden="true">
      <div class="fountain-pool"></div>
      <div class="fountain-base"></div>
      <div class="fountain-tier t1"></div>
      <div class="fountain-tier t2"></div>
      <div class="fountain-top"></div>
      <div class="water-jet j1"></div>
      <div class="water-jet j2"></div>
      <div class="water-jet j3"></div>
      <div class="water-jet j4"></div>
      <div class="water-jet j5"></div>
      <div class="ripple r1"></div>
      <div class="ripple r2"></div>
      <div class="ripple r3"></div>
      <div class="arch a1"></div>
      <div class="arch a2"></div>
      <div class="pillar p1"></div>
      <div class="pillar p2"></div>
      <div class="pillar p3"></div>
      <div class="pillar p4"></div>
      <div class="orb orb1"></div>
      <div class="orb orb2"></div>
      <div class="orb orb3"></div>
    </div>

    <!-- 导航 -->
    <header class="navbar">
      <div class="nav-wrap">
        <div class="nav-logo" @click="router.push('/')">
          <div class="logo-icon">⛲</div>
          <span>闲置市集</span>
        </div>

        <div class="nav-search">
          <el-icon><Search /></el-icon>
          <input v-model="searchKeyword" placeholder="寻找心仪之物..." @keyup.enter="handleSearch" />
          <button @click="handleSearch">搜索</button>
        </div>

        <div class="nav-right">
          <button class="btn-publish" @click="goToPublish">
            <el-icon><Plus /></el-icon> 发布闲置
          </button>
          <template v-if="userStore.isLogin">
            <el-badge :value="userStore.unreadCount || 0" :hidden="!userStore.unreadCount">
              <button class="btn-icon" @click="router.push('/chat')"><el-icon><Bell /></el-icon></button>
            </el-badge>
            <el-dropdown @command="handleCommand">
              <el-avatar :src="userStore.avatar" :size="34" class="nav-avatar">{{ userStore.nickname?.[0] }}</el-avatar>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="myProducts">我的发布</el-dropdown-item>
                  <el-dropdown-item command="favorites">我的收藏</el-dropdown-item>
                  <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                  <el-dropdown-item v-if="userStore.userInfo?.role===1" command="admin" divided>🛡️ 管理后台</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <button v-else class="btn-login" @click="router.push('/login')">登录</button>
        </div>
      </div>
    </header>

    <!-- Hero -->
    <section class="hero">
      <div class="hero-glass">
        <div class="hero-badge">✨ 精选好物</div>
        <h1>发现<em>珍藏之物</em><br/>以温柔的价格</h1>
        <p>每一件闲置，都有它的故事与归宿</p>
        <div class="hero-pills">
          <span>{{ total }}+ 件在售</span>
          <span>安心交易</span>
          <span>品质保证</span>
        </div>
      </div>
    </section>

    <!-- 分类快捷栏 -->
    <div class="cat-strip">
      <div class="cat-strip-inner">
        <button class="cat-pill" :class="{ active: activeCategory==='all' }" @click="handleCategorySelect('all')">
          🛍️ 全部
        </button>
        <button v-for="c in topCategories" :key="c.id"
          class="cat-pill" :class="{ active: activeCategory===String(c.id) }"
          @click="handleCategorySelect(String(c.id))">
          {{ catEmoji(c.id) }} {{ c.name }}
        </button>
      </div>
    </div>

    <!-- 主体 -->
    <div class="body-wrap">
      <!-- 侧边栏 -->
      <aside class="sidebar">
        <div class="side-glass">
          <p class="side-label">商品分类</p>
          <ul>
            <li :class="{ active: activeCategory==='all' }" @click="handleCategorySelect('all')">
              <span>🛍️</span>全部分类
            </li>
            <li v-for="c in topCategories" :key="c.id"
              :class="{ active: activeCategory===String(c.id) }"
              @click="handleCategorySelect(String(c.id))">
              <span>{{ catEmoji(c.id) }}</span>{{ c.name }}
            </li>
          </ul>
        </div>

        <div class="side-glass">
          <p class="side-label">新旧程度</p>
          <div class="cond-chips">
            <span v-for="c in conditions" :key="c.value"
              :class="{ active: conditionType===c.value }"
              @click="conditionType = conditionType===c.value ? null : c.value; handleFilterChange()">
              {{ c.label }}
            </span>
          </div>
        </div>
      </aside>

      <!-- 商品区 -->
      <div class="products-area">
        <div class="sort-bar">
          <div class="sort-tabs">
            <button v-for="s in sorts" :key="s.value"
              :class="{ active: sortType===s.value }"
              @click="sortType=s.value; handleSortChange()">
              {{ s.label }}
            </button>
          </div>
          <span class="count-tip">共 <strong>{{ total }}</strong> 件</span>
        </div>

        <div v-loading="loading" class="grid">
          <ProductCard v-for="p in productList" :key="p.id"
            :product="p" @favorite="handleFavorite" @like="handleLike" />
        </div>

        <el-empty v-if="!loading && productList.length===0" description="暂无商品" />

        <div v-if="total > pageSize" class="pager">
          <el-pagination v-model:current-page="currentPage" :page-size="pageSize"
            :total="total" layout="prev, pager, next" @current-change="handlePageChange" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { Search, Plus, Bell } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import ProductCard from '@/components/ProductCard.vue'
import { getProductList, favoriteProduct, unfavoriteProduct, likeProduct, unlikeProduct, getCategories } from '@/api/product'

const router = useRouter()
const userStore = useUserStore()

const searchKeyword = ref('')
const activeCategory = ref('all')
const sortType = ref('time_desc')
const conditionType = ref(null)
const productList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const allCategories = ref([])

const catEmojiMap = { 1:'📱', 2:'💻', 3:'👟', 4:'🏠', 5:'📚', 6:'🚴' }
const catEmoji = (id) => catEmojiMap[id] || '📦'
const topCategories = computed(() => allCategories.value.filter(c => !c.parentId || c.parentId === 0))

const sorts = [
  { label:'最新', value:'time_desc' },
  { label:'最热', value:'hot_desc' },
  { label:'价格↑', value:'price_asc' },
  { label:'价格↓', value:'price_desc' },
]
const conditions = [
  { label:'全新', value:1 },
  { label:'几乎全新', value:2 },
  { label:'轻微使用', value:3 },
  { label:'明显使用', value:4 },
]

const fetchList = async () => {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, sort: sortType.value }
    if (activeCategory.value !== 'all') params.categoryId = activeCategory.value
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (conditionType.value) params.conditionType = conditionType.value
    const res = await getProductList(params)
    productList.value = res.data.list
    total.value = res.data.total
  } catch (e) { ElMessage.error('获取商品失败') }
  finally { loading.value = false }
}

const handleSearch = () => { currentPage.value = 1; fetchList() }
const handleCategorySelect = (id) => { activeCategory.value = id; currentPage.value = 1; fetchList() }
const handleSortChange = () => { currentPage.value = 1; fetchList() }
const handleFilterChange = () => { currentPage.value = 1; fetchList() }
const handlePageChange = () => { fetchList(); window.scrollTo({ top: 0, behavior: 'smooth' }) }

const handleFavorite = async (productId) => {
  if (!userStore.isLogin) { ElMessage.warning('请先登录'); router.push('/login'); return }
  const p = productList.value.find(x => x.id === productId)
  if (!p) return
  if (p.isFavorite) { await unfavoriteProduct(productId); p.isFavorite = false; p.favoriteCount-- }
  else { await favoriteProduct(productId); p.isFavorite = true; p.favoriteCount++ }
}

const handleLike = async (productId) => {
  if (!userStore.isLogin) { ElMessage.warning('请先登录'); router.push('/login'); return }
  const p = productList.value.find(x => x.id === productId)
  if (!p) return
  if (p.isLike) { await unlikeProduct(productId); p.isLike = false; p.likeCount-- }
  else { await likeProduct(productId); p.isLike = true; p.likeCount++ }
}

const goToPublish = () => {
  if (!userStore.isLogin) { ElMessage.warning('请先登录'); router.push('/login'); return }
  router.push('/publish')
}

const handleCommand = (cmd) => {
  const map = { profile:'/profile', myProducts:'/my-products', favorites:'/favorites', orders:'/orders', admin:'/admin' }
  if (cmd === 'logout') { userStore.logout(); router.push('/') }
  else router.push(map[cmd])
}

onMounted(async () => {
  fetchList()
  try { const res = await getCategories(); allCategories.value = res.data } catch(e) {}
})
</script>

<style scoped lang="scss">
/* ===== 莫兰蒂色系变量 ===== */
$sage:   #B5C4B1;
$warm:   #C9B8A8;
$blue:   #A8B5C4;
$rose:   #C4A8B5;
$olive:  #B8C4A8;
$bg:     #EAE4DC;
$text:   #3D3530;
$muted:  #9A9088;

/* ===== 全局 ===== */
.home {
  min-height: 100vh;
  background: $bg;
  font-family: -apple-system, 'PingFang SC', sans-serif;
  position: relative;
  overflow-x: hidden;
}

/* ===== 背景喷泉建筑 ===== */
.bg-scene {
  position: fixed;
  inset: 0;
  pointer-events: none;
  z-index: 0;
  overflow: hidden;
}

/* 水池 */
.fountain-pool {
  position: absolute;
  bottom: -60px; left: 50%; transform: translateX(-50%);
  width: 600px; height: 120px;
  background: radial-gradient(ellipse, rgba(168,181,196,0.25) 0%, transparent 70%);
  border-radius: 50%;
  border: 1px solid rgba(168,181,196,0.2);
}

/* 喷泉底座 */
.fountain-base {
  position: absolute;
  bottom: 20px; left: 50%; transform: translateX(-50%);
  width: 200px; height: 40px;
  background: linear-gradient(180deg, rgba(196,189,181,0.3), rgba(181,196,177,0.2));
  border-radius: 50% 50% 0 0 / 20px 20px 0 0;
  border: 1px solid rgba(255,255,255,0.4);
  backdrop-filter: blur(4px);
}

/* 喷泉层级 */
.fountain-tier {
  position: absolute;
  left: 50%; transform: translateX(-50%);
  background: linear-gradient(180deg, rgba(201,184,168,0.25), rgba(168,181,196,0.2));
  border-radius: 50% 50% 0 0 / 15px 15px 0 0;
  border: 1px solid rgba(255,255,255,0.35);
  backdrop-filter: blur(3px);

  &.t1 { bottom: 55px; width: 140px; height: 30px; }
  &.t2 { bottom: 80px; width: 80px; height: 25px; }
}

/* 喷泉顶部 */
.fountain-top {
  position: absolute;
  bottom: 100px; left: 50%; transform: translateX(-50%);
  width: 16px; height: 16px;
  background: radial-gradient(circle, rgba(168,181,196,0.6), rgba(181,196,177,0.3));
  border-radius: 50%;
  border: 1px solid rgba(255,255,255,0.5);
  box-shadow: 0 0 20px rgba(168,181,196,0.3);
}

/* 水柱 */
.water-jet {
  position: absolute;
  bottom: 108px; left: 50%;
  width: 3px;
  background: linear-gradient(180deg, rgba(168,181,196,0.7) 0%, rgba(168,181,196,0.1) 100%);
  border-radius: 2px;
  transform-origin: bottom center;
  animation: jet 3s ease-in-out infinite;

  &.j1 { height: 120px; transform: translateX(-50%) rotate(-30deg); animation-delay: 0s; }
  &.j2 { height: 100px; transform: translateX(-50%) rotate(-15deg); animation-delay: 0.3s; }
  &.j3 { height: 140px; transform: translateX(-50%) rotate(0deg); animation-delay: 0.1s; }
  &.j4 { height: 100px; transform: translateX(-50%) rotate(15deg); animation-delay: 0.3s; }
  &.j5 { height: 120px; transform: translateX(-50%) rotate(30deg); animation-delay: 0s; }
}

@keyframes jet {
  0%, 100% { opacity: 0.6; transform: translateX(-50%) rotate(var(--r, 0deg)) scaleY(1); }
  50% { opacity: 0.9; transform: translateX(-50%) rotate(var(--r, 0deg)) scaleY(1.1); }
}

/* 水波纹 */
.ripple {
  position: absolute;
  bottom: -20px; left: 50%; transform: translateX(-50%);
  border-radius: 50%;
  border: 1px solid rgba(168,181,196,0.3);
  animation: ripple 4s ease-out infinite;

  &.r1 { width: 200px; height: 60px; animation-delay: 0s; }
  &.r2 { width: 350px; height: 90px; animation-delay: 1.3s; }
  &.r3 { width: 500px; height: 120px; animation-delay: 2.6s; }
}

@keyframes ripple {
  0% { opacity: 0.6; transform: translateX(-50%) scale(0.8); }
  100% { opacity: 0; transform: translateX(-50%) scale(1.2); }
}

/* 拱门 */
.arch {
  position: absolute;
  bottom: 0;
  border-radius: 50% 50% 0 0;
  border-top: 2px solid rgba(196,168,181,0.2);
  border-left: 2px solid rgba(196,168,181,0.15);
  border-right: 2px solid rgba(196,168,181,0.15);

  &.a1 { width: 300px; height: 200px; left: calc(50% - 350px); }
  &.a2 { width: 300px; height: 200px; right: calc(50% - 350px); }
}

/* 柱子 */
.pillar {
  position: absolute;
  bottom: 0;
  width: 18px;
  background: linear-gradient(180deg, rgba(196,189,181,0.25), rgba(181,196,177,0.15));
  border-left: 1px solid rgba(255,255,255,0.3);
  border-right: 1px solid rgba(255,255,255,0.3);

  &.p1 { height: 180px; left: calc(50% - 280px); }
  &.p2 { height: 160px; left: calc(50% - 240px); }
  &.p3 { height: 160px; right: calc(50% - 240px); }
  &.p4 { height: 180px; right: calc(50% - 280px); }
}

/* 光晕球 */
.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.18;
  animation: float 10s ease-in-out infinite;

  &.orb1 { width: 400px; height: 400px; background: $sage; top: -100px; left: -100px; animation-delay: 0s; }
  &.orb2 { width: 350px; height: 350px; background: $blue; top: 100px; right: -80px; animation-delay: 3s; }
  &.orb3 { width: 300px; height: 300px; background: $rose; bottom: 50px; left: 30%; animation-delay: 6s; }
}

@keyframes float {
  0%, 100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-30px) scale(1.05); }
}

/* ===== 导航栏 ===== */
.navbar {
  position: sticky; top: 0; z-index: 100;
  background: rgba(234,228,220,0.7);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border-bottom: 1px solid rgba(255,255,255,0.5);
  box-shadow: 0 2px 20px rgba(100,90,80,0.08);
}

.nav-wrap {
  max-width: 1400px; margin: 0 auto; padding: 0 28px;
  height: 66px; display: flex; align-items: center; gap: 20px;
}

.nav-logo {
  display: flex; align-items: center; gap: 10px;
  cursor: pointer; white-space: nowrap;
  font-size: 18px; font-weight: 700; color: $text;

  .logo-icon {
    width: 38px; height: 38px;
    background: linear-gradient(135deg, rgba($sage, 0.6), rgba($blue, 0.6));
    backdrop-filter: blur(10px);
    border: 1px solid rgba(255,255,255,0.6);
    border-radius: 12px;
    display: flex; align-items: center; justify-content: center;
    font-size: 18px;
    box-shadow: 0 4px 12px rgba(100,90,80,0.1);
  }
}

.nav-search {
  flex: 1; max-width: 520px;
  display: flex; align-items: center; gap: 10px;
  background: rgba(255,255,255,0.45);
  backdrop-filter: blur(16px);
  border: 1px solid rgba(255,255,255,0.65);
  border-radius: 14px; padding: 0 16px;
  box-shadow: inset 0 1px 3px rgba(100,90,80,0.06);
  transition: all 0.25s;

  &:focus-within {
    background: rgba(255,255,255,0.65);
    border-color: rgba($sage, 0.6);
    box-shadow: 0 0 0 3px rgba($sage, 0.15), inset 0 1px 3px rgba(100,90,80,0.06);
  }

  .el-icon { color: $muted; font-size: 15px; }

  input {
    flex: 1; border: none; background: transparent; outline: none;
    font-size: 14px; color: $text; padding: 11px 0;
    &::placeholder { color: $muted; }
  }

  button {
    border: none; background: linear-gradient(135deg, rgba($sage,0.7), rgba($blue,0.7));
    backdrop-filter: blur(8px);
    color: #fff; padding: 6px 16px; border-radius: 9px;
    font-size: 13px; font-weight: 500; cursor: pointer;
    border: 1px solid rgba(255,255,255,0.4);
    transition: all 0.2s;
    &:hover { opacity: 0.9; transform: translateY(-1px); }
  }
}

.nav-right {
  display: flex; align-items: center; gap: 12px; margin-left: auto;
}

.btn-publish {
  display: flex; align-items: center; gap: 6px;
  background: linear-gradient(135deg, rgba($sage,0.65), rgba($blue,0.65));
  backdrop-filter: blur(12px);
  border: 1px solid rgba(255,255,255,0.55);
  color: #fff; padding: 9px 18px; border-radius: 12px;
  font-size: 14px; font-weight: 500; cursor: pointer;
  box-shadow: 0 4px 14px rgba(100,90,80,0.12);
  transition:
    transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1),
    box-shadow 0.3s ease;
  white-space: nowrap;
  &:hover  { transform: translateY(-3px) scale(1.04); box-shadow: 0 10px 24px rgba(100,90,80,0.2); }
  &:active { transform: translateY(1px) scale(0.96); transition-duration: 0.1s; }
}

.btn-icon {
  width: 38px; height: 38px;
  background: rgba(255,255,255,0.4);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.6);
  border-radius: 11px; display: flex; align-items: center; justify-content: center;
  cursor: pointer; color: $text; font-size: 16px;
  transition: all 0.2s;
  &:hover { background: rgba(255,255,255,0.6); }
}

.btn-login {
  padding: 9px 20px;
  background: rgba(255,255,255,0.4);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255,255,255,0.6);
  border-radius: 12px; font-size: 14px; font-weight: 500;
  color: $text; cursor: pointer; transition: all 0.2s;
  &:hover { background: rgba(255,255,255,0.65); }
}

.nav-avatar { cursor: pointer; border: 2px solid rgba(255,255,255,0.6); }

/* ===== Hero ===== */
.hero {
  position: relative; z-index: 1;
  padding: 60px 28px 40px;
  display: flex; justify-content: center;
}

.hero-glass {
  max-width: 600px; text-align: center;
  background: rgba(255,255,255,0.3);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border: 1px solid rgba(255,255,255,0.55);
  border-radius: 28px;
  padding: 44px 48px;
  box-shadow: 0 16px 48px rgba(100,90,80,0.1), inset 0 1px 0 rgba(255,255,255,0.7);
}

.hero-badge {
  display: inline-block;
  background: rgba(255,255,255,0.45);
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255,255,255,0.6);
  padding: 5px 16px; border-radius: 20px;
  font-size: 13px; color: $muted; margin-bottom: 20px;
}

.hero-glass h1 {
  font-size: 38px; font-weight: 800; color: $text;
  line-height: 1.25; margin: 0 0 14px;
  letter-spacing: -0.5px;

  em {
    font-style: normal;
    background: linear-gradient(135deg, #8FA88A, #7A96AA, #AA8A9A);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.hero-glass p {
  color: $muted; font-size: 15px; margin: 0 0 24px; line-height: 1.6;
}

.hero-pills {
  display: flex; justify-content: center; gap: 10px; flex-wrap: wrap;

  span {
    background: rgba(255,255,255,0.45);
    backdrop-filter: blur(8px);
    border: 1px solid rgba(255,255,255,0.6);
    padding: 6px 16px; border-radius: 20px;
    font-size: 13px; color: $text; font-weight: 500;
  }
}

/* ===== 分类快捷栏 ===== */
.cat-strip {
  position: relative; z-index: 1;
  background: rgba(255,255,255,0.25);
  backdrop-filter: blur(16px);
  border-top: 1px solid rgba(255,255,255,0.4);
  border-bottom: 1px solid rgba(255,255,255,0.4);
  padding: 0 28px;
}

.cat-strip-inner {
  max-width: 1400px; margin: 0 auto;
  display: flex; gap: 8px; padding: 12px 0;
  overflow-x: auto; scrollbar-width: none;
  &::-webkit-scrollbar { display: none; }
}

.cat-pill {
  display: flex; align-items: center; gap: 6px;
  padding: 7px 16px; border-radius: 20px;
  background: rgba(255,255,255,0.35);
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255,255,255,0.55);
  font-size: 13px; font-weight: 500; color: $text;
  cursor: pointer; white-space: nowrap;
  transition:
    transform 0.38s cubic-bezier(0.34, 1.56, 0.64, 1),
    background 0.2s ease,
    box-shadow 0.25s ease;

  &:hover  { background: rgba(255,255,255,0.55); transform: translateY(-2px) scale(1.04); }
  &:active { transform: scale(0.94); transition-duration: 0.1s; }

  &.active {
    background: linear-gradient(135deg, rgba($sage,0.6), rgba($blue,0.6));
    color: #fff; border-color: rgba(255,255,255,0.4);
    box-shadow: 0 4px 14px rgba(100,90,80,0.15);
    transform: translateY(-1px) scale(1.02);
  }
}

/* ===== 主体 ===== */
.body-wrap {
  position: relative; z-index: 1;
  max-width: 1400px; margin: 0 auto;
  padding: 28px; display: flex; gap: 24px; align-items: flex-start;
}

/* ===== 侧边栏 ===== */
.sidebar {
  width: 220px; flex-shrink: 0;
  display: flex; flex-direction: column; gap: 16px;
  position: sticky; top: 82px;
}

.side-glass {
  background: rgba(255,255,255,0.38);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255,255,255,0.6);
  border-radius: 20px; padding: 18px;
  box-shadow: 0 8px 24px rgba(100,90,80,0.08), inset 0 1px 0 rgba(255,255,255,0.7);
}

.side-label {
  font-size: 11px; font-weight: 700; color: $muted;
  text-transform: uppercase; letter-spacing: 1px;
  margin: 0 0 12px;
}

.side-glass ul {
  list-style: none; margin: 0; padding: 0;
  display: flex; flex-direction: column; gap: 2px;

  li {
    display: flex; align-items: center; gap: 8px;
    padding: 9px 12px; border-radius: 12px;
    font-size: 14px; color: $text; cursor: pointer;
    transition: all 0.2s;

    span { font-size: 15px; }

    &:hover { background: rgba(255,255,255,0.5); }

    &.active {
      background: rgba(255,255,255,0.55);
      color: #7A96AA; font-weight: 600;
      box-shadow: inset 0 1px 0 rgba(255,255,255,0.8);
    }
  }
}

.cond-chips {
  display: flex; flex-wrap: wrap; gap: 6px;

  span {
    padding: 5px 12px; border-radius: 14px;
    background: rgba(255,255,255,0.4);
    border: 1px solid rgba(255,255,255,0.6);
    font-size: 12px; color: $text; cursor: pointer;
    transition: all 0.2s;

    &:hover { background: rgba(255,255,255,0.6); }

    &.active {
      background: linear-gradient(135deg, rgba($sage,0.55), rgba($blue,0.55));
      color: #fff; border-color: rgba(255,255,255,0.4);
    }
  }
}

/* ===== 商品区 ===== */
.products-area { flex: 1; min-width: 0; }

.sort-bar {
  display: flex; align-items: center; justify-content: space-between;
  background: rgba(255,255,255,0.38);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255,255,255,0.6);
  border-radius: 16px; padding: 10px 16px;
  margin-bottom: 20px;
  box-shadow: 0 4px 16px rgba(100,90,80,0.06);
}

.sort-tabs {
  display: flex; gap: 4px;

  button {
    padding: 7px 16px; border-radius: 10px; border: none;
    background: transparent; font-size: 13px; color: $muted;
    cursor: pointer; font-weight: 500;
    transition:
      transform 0.35s cubic-bezier(0.34, 1.56, 0.64, 1),
      background 0.2s ease;

    &:hover  { background: rgba(255,255,255,0.5); color: $text; transform: translateY(-1px) scale(1.04); }
    &:active { transform: scale(0.94); transition-duration: 0.1s; }

    &.active {
      background: linear-gradient(135deg, rgba($sage,0.55), rgba($blue,0.55));
      color: #fff; box-shadow: 0 3px 10px rgba(100,90,80,0.15);
      transform: translateY(-1px);
    }
  }
}

.count-tip { font-size: 13px; color: $muted; strong { color: #7A96AA; } }

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(230px, 1fr));
  gap: 18px; min-height: 200px;
}

.pager { display: flex; justify-content: center; padding: 28px 0 8px; }

@media (max-width: 1024px) { .sidebar { display: none; } }
@media (max-width: 768px) {
  .hero-glass { padding: 28px 24px; }
  .hero-glass h1 { font-size: 26px; }
  .grid { grid-template-columns: repeat(2, 1fr); gap: 12px; }
  .nav-search { display: none; }
}
</style>
