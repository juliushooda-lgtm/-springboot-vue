<template>
  <div class="product-card" @click="goToDetail">
    <div class="card-img">
      <el-image :src="productImage" fit="cover" lazy :alt="product.title">
        <template #placeholder><div class="img-ph"><el-icon><Picture /></el-icon></div></template>
        <template #error><div class="img-ph"><el-icon><Picture /></el-icon></div></template>
      </el-image>

      <div class="img-overlay">
        <button class="ov-btn" @click.stop="handleFavorite" :class="{ active: product.isFavorite }">
          <el-icon><Star /></el-icon> {{ product.favoriteCount || 0 }}
        </button>
        <button class="ov-btn" @click.stop="handleLike" :class="{ active: product.isLike }">
          <el-icon><Pointer /></el-icon> {{ product.likeCount || 0 }}
        </button>
      </div>

      <div class="card-badge">{{ conditionText }}</div>
      <div v-if="product.status === 2" class="sold-mask">已售出</div>
    </div>

    <div class="card-body">
      <h3 class="card-title">{{ product.title }}</h3>

      <div class="card-price">
        <span class="price-now">¥{{ product.price }}</span>
        <span v-if="product.originalPrice" class="price-old">¥{{ product.originalPrice }}</span>
        <span v-if="product.originalPrice" class="price-off">
          {{ Math.round((1 - product.price / product.originalPrice) * 100) }}%
        </span>
      </div>

      <div class="card-foot">
        <div class="seller">
          <el-avatar :src="product.seller?.avatar" :size="20">{{ product.seller?.nickname?.[0] }}</el-avatar>
          <span>{{ product.seller?.nickname }}</span>
        </div>
        <span class="location">
          <el-icon><Location /></el-icon>{{ shortLoc }}
        </span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { Picture, Star, Pointer, Location } from '@element-plus/icons-vue'

const props = defineProps({ product: { type: Object, required: true } })
const emit = defineEmits(['favorite', 'like'])
const router = useRouter()

const productImage = computed(() =>
  props.product.images?.[0] || 'https://images.unsplash.com/photo-1560472354-b33ff0c44a43?w=800&q=80'
)
const conditionText = computed(() =>
  ['', '全新', '几乎全新', '轻微使用', '明显使用'][props.product.conditionType] || ''
)
const shortLoc = computed(() => (props.product.location || '').replace(/省|市/, '').slice(0, 4))

const goToDetail = () => router.push(`/product/${props.product.id}`)
const handleFavorite = () => emit('favorite', props.product.id)
const handleLike = () => emit('like', props.product.id)
</script>

<style scoped lang="scss">
$sage: #B5C4B1;
$blue: #A8B5C4;
$text: #3D3530;
$muted: #9A9088;

.product-card {
  background: rgba(255,255,255,0.42);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255,255,255,0.65);
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  transition:
    transform 0.45s cubic-bezier(0.34, 1.56, 0.64, 1),
    box-shadow 0.35s ease;
  box-shadow: 0 4px 20px rgba(100,90,80,0.08), inset 0 1px 0 rgba(255,255,255,0.8);

  &:hover {
    transform: translateY(-8px) scale(1.018);
    box-shadow: 0 24px 56px rgba(100,90,80,0.15), inset 0 1px 0 rgba(255,255,255,0.8);
    .img-overlay { opacity: 1; }
    .card-img .el-image { transform: scale(1.06); }
  }

  &:active {
    transform: translateY(-2px) scale(1.005);
    transition-duration: 0.12s;
  }
}

.card-img {
  position: relative; height: 210px; overflow: hidden;
  background: rgba(234,228,220,0.5);

  .el-image { width: 100%; height: 100%; transition: transform 0.4s ease; }

  .img-ph {
    width: 100%; height: 100%;
    display: flex; align-items: center; justify-content: center;
    background: linear-gradient(135deg, rgba($sage,0.15), rgba($blue,0.15));
    color: rgba($muted, 0.5); font-size: 36px;
  }
}

.img-overlay {
  position: absolute; bottom: 0; left: 0; right: 0;
  padding: 10px 12px;
  background: linear-gradient(to top, rgba(60,50,40,0.45), transparent);
  display: flex; gap: 8px; justify-content: flex-end;
  opacity: 0; transition: opacity 0.3s;
}

.ov-btn {
  display: flex; align-items: center; gap: 4px;
  padding: 5px 11px; border-radius: 16px; border: none;
  background: rgba(255,255,255,0.22);
  backdrop-filter: blur(10px);
  color: rgba(255,255,255,0.9); font-size: 12px; cursor: pointer;
  border: 1px solid rgba(255,255,255,0.3);
  transition:
    transform 0.35s cubic-bezier(0.34, 1.56, 0.64, 1),
    background 0.2s ease;

  &:hover  { background: rgba(255,255,255,0.38); transform: scale(1.15); }
  &:active { transform: scale(0.9); transition-duration: 0.1s; }
  &.active { color: #f0d080; transform: scale(1.08); }
}

.card-badge {
  position: absolute; top: 10px; left: 10px;
  background: rgba(255,255,255,0.55);
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255,255,255,0.7);
  padding: 3px 10px; border-radius: 14px;
  font-size: 11px; font-weight: 600; color: $text;
}

.sold-mask {
  position: absolute; inset: 0;
  background: rgba(60,50,40,0.45);
  backdrop-filter: blur(3px);
  display: flex; align-items: center; justify-content: center;
  color: rgba(255,255,255,0.85); font-size: 16px; font-weight: 600;
  letter-spacing: 2px;
}

.card-body { padding: 14px 16px 16px; }

.card-title {
  margin: 0 0 10px; font-size: 14px; font-weight: 500; color: $text;
  line-height: 1.5; display: -webkit-box;
  -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}

.card-price {
  display: flex; align-items: baseline; gap: 6px; margin-bottom: 12px;

  .price-now { font-size: 20px; font-weight: 700; color: #AA7A8A; letter-spacing: -0.5px; }
  .price-old { font-size: 12px; color: #C4BDB5; text-decoration: line-through; }
  .price-off {
    font-size: 11px; color: #fff; font-weight: 600;
    background: linear-gradient(135deg, rgba(196,168,181,0.7), rgba(168,181,196,0.7));
    backdrop-filter: blur(4px);
    padding: 1px 7px; border-radius: 10px;
    border: 1px solid rgba(255,255,255,0.4);
  }
}

.card-foot {
  display: flex; align-items: center; justify-content: space-between;
  padding-top: 10px;
  border-top: 1px solid rgba(255,255,255,0.5);
}

.seller {
  display: flex; align-items: center; gap: 6px;
  font-size: 12px; color: $muted;
  span { max-width: 70px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
}

.location {
  display: flex; align-items: center; gap: 3px;
  font-size: 11px; color: #C4BDB5;
  .el-icon { font-size: 11px; }
}
</style>
