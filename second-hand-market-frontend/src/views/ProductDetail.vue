<template>
  <div v-loading="loading" class="product-detail-page">
    <div class="container">
      <!-- 返回按钮 -->
      <div class="back-button">
        <el-button :icon="ArrowLeft" @click="goBack">返回</el-button>
      </div>

      <div v-if="product" class="product-content">
        <!-- 左侧：商品图片 -->
        <div class="product-images">
          <el-carousel
            :interval="5000"
            arrow="always"
            height="500px"
            indicator-position="outside"
          >
            <el-carousel-item v-for="(image, index) in product.images" :key="index">
              <el-image
                :src="image"
                fit="contain"
                :preview-src-list="product.images"
                :initial-index="index"
                class="carousel-image"
              />
            </el-carousel-item>
          </el-carousel>

          <!-- 缩略图 -->
          <div class="thumbnail-list">
            <div
              v-for="(image, index) in product.images"
              :key="index"
              class="thumbnail-item"
              :class="{ active: currentImageIndex === index }"
              @click="currentImageIndex = index"
            >
              <el-image :src="image" fit="cover" />
            </div>
          </div>
        </div>

        <!-- 右侧：商品信息 -->
        <div class="product-info">
          <!-- 商品标题 -->
          <h1 class="product-title">{{ product.title }}</h1>

          <!-- 商品标签 -->
          <div class="product-tags">
            <el-tag v-if="product.conditionType" type="success">
              {{ conditionText }}
            </el-tag>
            <el-tag type="info">{{ product.location }}</el-tag>
          </div>

          <!-- 价格信息 -->
          <div class="price-section">
            <div class="current-price">
              <span class="label">出售价</span>
              <span class="price">¥{{ product.price }}</span>
            </div>
            <div v-if="product.originalPrice" class="original-price">
              <span class="label">原价</span>
              <span class="price">¥{{ product.originalPrice }}</span>
            </div>
          </div>

          <!-- 商品统计 -->
          <div class="product-stats">
            <div class="stat-item">
              <el-icon><View /></el-icon>
              <span>{{ formatCount(product.viewCount) }} 浏览</span>
            </div>
            <div class="stat-item">
              <el-icon><Star /></el-icon>
              <span>{{ formatCount(product.favoriteCount) }} 收藏</span>
            </div>
            <div class="stat-item">
              <el-icon><ChatDotRound /></el-icon>
              <span>{{ formatCount(product.commentCount) }} 评论</span>
            </div>
          </div>

          <!-- 卖家信息 -->
          <div class="seller-section">
            <div class="seller-header">
              <span class="section-title">卖家信息</span>
            </div>
            <div class="seller-info">
              <el-avatar :src="product.seller.avatar" :size="60">
                {{ product.seller.nickname[0] }}
              </el-avatar>
              <div class="seller-details">
                <div class="seller-name">{{ product.seller.nickname }}</div>
                <div class="seller-credit">
                  <span>信誉分：</span>
                  <el-rate
                    v-model="sellerRating"
                    disabled
                    show-score
                    text-color="#ff9900"
                  />
                </div>
              </div>
              <el-button type="primary" plain @click="contactSeller">
                <el-icon><ChatDotRound /></el-icon>
                联系卖家
              </el-button>
            </div>
          </div>

          <!-- 商品描述 -->
          <div class="description-section">
            <div class="section-title">商品描述</div>
            <div class="description-content">
              {{ product.description }}
            </div>
          </div>
        </div>
      </div>

      <!-- 评论区 -->
      <CommentSection v-if="product" :product-id="product.id" />
    </div>

    <!-- 底部悬浮操作栏 -->
    <div v-if="product" class="action-bar">
      <div class="container">
        <div class="action-left">
          <el-button
            circle
            :icon="product.isFavorite ? 'StarFilled' : 'Star'"
            :type="product.isFavorite ? 'warning' : 'default'"
            @click="handleFavorite"
          >
          </el-button>
          <span class="action-text">{{ product.isFavorite ? '已收藏' : '收藏' }}</span>
        </div>

        <div class="action-right">
          <el-button
            v-if="product.status === 1"
            type="primary"
            size="large"
            :icon="ShoppingCart"
            @click="handleBuy"
          >
            立即购买
          </el-button>
          <el-button v-else size="large" disabled>
            已售出
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import {
  ArrowLeft,
  View,
  Star,
  ChatDotRound,
  ShoppingCart
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import CommentSection from '@/components/CommentSection.vue'
import {
  getProductDetail,
  favoriteProduct,
  unfavoriteProduct
} from '@/api/product'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const product = ref(null)
const currentImageIndex = ref(0)

// 新旧程度文本
const conditionText = computed(() => {
  const map = {
    1: '全新',
    2: '几乎全新',
    3: '轻微使用',
    4: '明显使用'
  }
  return map[product.value?.conditionType] || ''
})

// 卖家评分
const sellerRating = computed(() => {
  return product.value?.seller?.creditScore / 20 || 5
})

// 格式化数字
const formatCount = (count) => {
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + 'w'
  }
  return count || 0
}

// 获取商品详情
const fetchProductDetail = async () => {
  loading.value = true
  try {
    const res = await getProductDetail(route.params.id)
    product.value = res.data
    
    // 如果没有图片，使用占位图
    if (!product.value.images || product.value.images.length === 0) {
      product.value.images = ['/placeholder.png']
    }
  } catch (error) {
    console.error('获取商品详情失败:', error)
    ElMessage.error('获取商品详情失败')
  } finally {
    loading.value = false
  }
}

// 返回
const goBack = () => {
  router.back()
}

// 收藏
const handleFavorite = async () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    if (product.value.isFavorite) {
      await unfavoriteProduct(product.value.id)
      product.value.isFavorite = false
      product.value.favoriteCount--
      ElMessage.success('已取消收藏')
    } else {
      await favoriteProduct(product.value.id)
      product.value.isFavorite = true
      product.value.favoriteCount++
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
  }
}

// 联系卖家
const contactSeller = () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  if (product.value?.seller?.id === userStore.userInfo?.id) {
    ElMessage.warning('不能联系自己')
    return
  }
  router.push(`/chat?peerId=${product.value.seller.id}`)
}

// 立即购买
const handleBuy = () => {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  // 跳转到订单确认页
  router.push({
    path: '/order/confirm',
    query: {
      productId: product.value.id
    }
  })
}

onMounted(() => {
  fetchProductDetail()
})
</script>

<style scoped lang="scss">
.product-detail-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 24px 0 100px;
}

.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

.back-button {
  margin-bottom: 24px;
}

.product-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
  background: #fff;
  border-radius: 12px;
  padding: 40px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.product-images {
  .carousel-image {
    width: 100%;
    height: 100%;
  }

  .thumbnail-list {
    display: flex;
    gap: 12px;
    margin-top: 16px;
    overflow-x: auto;

    .thumbnail-item {
      width: 80px;
      height: 80px;
      border-radius: 8px;
      overflow: hidden;
      cursor: pointer;
      border: 2px solid transparent;
      transition: all 0.3s;

      &:hover,
      &.active {
        border-color: #409eff;
      }

      .el-image {
        width: 100%;
        height: 100%;
      }
    }
  }
}

.product-info {
  .product-title {
    font-size: 28px;
    font-weight: 600;
    color: #303133;
    margin: 0 0 16px;
    line-height: 1.4;
  }

  .product-tags {
    display: flex;
    gap: 8px;
    margin-bottom: 24px;
  }

  .price-section {
    display: flex;
    align-items: center;
    gap: 32px;
    padding: 24px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 12px;
    margin-bottom: 24px;

    .current-price,
    .original-price {
      display: flex;
      flex-direction: column;
      gap: 4px;

      .label {
        font-size: 14px;
        color: rgba(255, 255, 255, 0.8);
      }

      .price {
        font-size: 32px;
        font-weight: 600;
        color: #fff;
      }
    }

    .original-price .price {
      font-size: 20px;
      text-decoration: line-through;
      opacity: 0.7;
    }
  }

  .product-stats {
    display: flex;
    gap: 32px;
    padding: 16px 0;
    border-bottom: 1px solid #f0f0f0;
    margin-bottom: 24px;

    .stat-item {
      display: flex;
      align-items: center;
      gap: 6px;
      color: #606266;
      font-size: 14px;

      .el-icon {
        font-size: 18px;
      }
    }
  }

  .seller-section,
  .description-section {
    margin-bottom: 24px;

    .section-title {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 16px;
      display: block;
    }
  }

  .seller-info {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 12px;

    .seller-details {
      flex: 1;

      .seller-name {
        font-size: 16px;
        font-weight: 500;
        color: #303133;
        margin-bottom: 8px;
      }

      .seller-credit {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 14px;
        color: #606266;
      }
    }
  }

  .description-content {
    line-height: 1.8;
    color: #606266;
    white-space: pre-wrap;
    word-break: break-word;
  }
}

.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.08);
  z-index: 100;

  .container {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 24px;
  }

  .action-left {
    display: flex;
    align-items: center;
    gap: 8px;

    .action-text {
      font-size: 14px;
      color: #606266;
    }
  }

  .action-right {
    .el-button {
      min-width: 160px;
    }
  }
}

@media (max-width: 1024px) {
  .product-content {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .product-content {
    padding: 24px 16px;
  }

  .product-info .product-title {
    font-size: 22px;
  }

  .price-section {
    flex-direction: column;
    align-items: flex-start !important;
    gap: 16px !important;
  }
}
</style>
