<template>
  <el-card class="product-card" body-style="padding: 0">
    <div class="product-card__cover" @click="goDetail">
      <div class="product-card__cover-top">
        <el-tag effect="dark" round type="warning">
          {{ product.category || '商品' }}
        </el-tag>
      </div>
      <div class="product-card__cover-badge">{{ coverLabel }}</div>
      <div class="product-card__cover-subtitle">{{ merchantName || `商户 #${product.merchantId}` }}</div>
    </div>

    <div class="product-card__body">
      <div class="product-card__title-row">
        <h3>{{ product.name }}</h3>
        <strong>￥{{ formatPrice(product.price) }}</strong>
      </div>

      <p class="product-card__desc">
        {{ product.description || '暂无描述' }}
      </p>

      <div class="product-card__meta">
        <span class="product-card__merchant">
          <el-icon><Shop /></el-icon>
          {{ merchantName || `商户 #${product.merchantId}` }}
        </span>
        <span class="product-card__sales">月售 {{ product.sales ?? 0 }}</span>
      </div>

      <div class="product-card__quick-actions">
        <el-button :type="isFavorited ? 'danger' : undefined" plain round @click="handleFavorite">
          <el-icon><Star /></el-icon>
          <span>{{ isFavorited ? '已收藏' : '收藏' }}</span>
        </el-button>
        <el-button :type="isInCart ? 'success' : undefined" plain round @click="handleAddToCart">
          <el-icon><ShoppingCart /></el-icon>
          <span>{{ isInCart ? '已在购物车' : '加入购物车' }}</span>
        </el-button>
      </div>

      <div class="product-card__actions">
        <el-button type="warning" @click="goDetail">详情</el-button>
        <el-button text @click="goMerchant">商户</el-button>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Shop, ShoppingCart, Star } from '@element-plus/icons-vue'
import { recordLike } from '@/api/behavior'
import { useCartStore } from '@/stores/cart'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  product: {
    type: Object,
    required: true
  },
  merchantName: {
    type: String,
    default: ''
  }
})

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()
const isFavorited = computed(() => Boolean(userStore.favoriteProductMap[props.product?.id]))
const isInCart = computed(() => cartStore.hasItem(props.product?.id))

const coverLabel = computed(() => {
  const name = props.product?.name || ''
  return name.slice(0, 2) || '美味'
})

function formatPrice(price) {
  return Number(price || 0).toFixed(2)
}

async function handleFavorite() {
  if (!userStore.currentUserId) {
    ElMessage.warning('请先登录后再收藏')
    return
  }
  if (isFavorited.value) {
    ElMessage.info('该商品已收藏')
    return
  }
  await recordLike(userStore.currentUserId, props.product.id)
  await userStore.loadBehaviors()
  ElMessage.success('收藏成功')
}

async function handleAddToCart() {
  if (!userStore.currentUserId) {
    ElMessage.warning('请先登录后再加入购物车')
    return
  }
  if (isInCart.value) {
    ElMessage.info('该商品已在购物车中')
    return
  }
  await cartStore.addItem(
    {
      ...props.product,
      merchantName: props.merchantName
    },
    userStore.currentUserId
  )
  await userStore.loadBehaviors()
  ElMessage.success('已加入购物车')
}

function goDetail() {
  router.push(`/product/${props.product.id}`)
}

function goMerchant() {
  router.push(`/merchant/${props.product.merchantId}`)
}
</script>

<style scoped>
.product-card {
  border: none;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 20px 42px rgba(168, 117, 41, 0.12);
  transition: transform 0.24s ease, box-shadow 0.24s ease;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 28px 56px rgba(168, 117, 41, 0.18);
}

.product-card__cover {
  position: relative;
  min-height: 176px;
  padding: 18px;
  background:
    radial-gradient(circle at top left, rgba(255, 255, 255, 0.34), transparent 42%),
    linear-gradient(135deg, #ffc34d 0%, #ff8f1c 100%);
  color: #5a3000;
  cursor: pointer;
}

.product-card__cover-top {
  display: flex;
  justify-content: flex-end;
}

.product-card__cover-badge {
  margin-top: 16px;
  width: 76px;
  height: 76px;
  display: grid;
  place-items: center;
  border-radius: 22px;
  background: rgba(255, 255, 255, 0.22);
  backdrop-filter: blur(8px);
  font-size: 1.7rem;
  font-weight: 800;
  letter-spacing: 0.06em;
}

.product-card__cover-subtitle {
  margin-top: 18px;
  max-width: 220px;
  font-size: 0.92rem;
  line-height: 1.6;
}

.product-card__body {
  padding: 18px 18px 20px;
}

.product-card__title-row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: start;
}

.product-card__title-row h3 {
  margin: 0;
  font-size: 1.05rem;
}

.product-card__title-row strong {
  color: #e35b2d;
  white-space: nowrap;
  font-size: 1.1rem;
}

.product-card__desc {
  margin: 12px 0 14px;
  color: var(--mt-subtext);
  min-height: 44px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-card__meta {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 14px;
  color: #8a735e;
  font-size: 0.9rem;
}

.product-card__merchant {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.product-card__quick-actions {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
}

.product-card__quick-actions .el-button {
  flex: 1;
}

.product-card__actions {
  display: flex;
  justify-content: space-between;
  gap: 10px;
}

.product-card__actions .el-button {
  flex: 1;
}
</style>
