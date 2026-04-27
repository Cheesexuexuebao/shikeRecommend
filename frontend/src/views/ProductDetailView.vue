<template>
  <section class="page-container detail-view">
    <el-skeleton :loading="loading" animated>
      <template #template>
        <div class="soft-panel detail-panel">
          <el-skeleton-item variant="image" class="detail-panel__skeleton-cover" />
          <div class="detail-panel__skeleton-main">
            <el-skeleton-item variant="h1" style="width: 50%" />
            <el-skeleton-item variant="text" style="margin-top: 18px; width: 88%" />
            <el-skeleton-item variant="text" style="margin-top: 10px; width: 78%" />
          </div>
        </div>
      </template>

      <template #default>
        <div v-if="product" class="soft-panel detail-panel">
          <div class="detail-panel__cover">
            <span>{{ product.category || '商品' }}</span>
            <strong>{{ product.name.slice(0, 2) }}</strong>
          </div>

          <div class="detail-panel__main">
            <div class="detail-panel__badge">{{ recommendationStore.currentStrategyLabel }}</div>
            <h1>{{ product.name }}</h1>
            <p class="detail-panel__desc">
              {{ product.description || '暂无描述' }}
            </p>

            <div class="detail-panel__price">
              ￥{{ formatPrice(product.price) }}
              <span>月售 {{ product.sales ?? 0 }}</span>
            </div>

            <div class="detail-panel__tags">
              <el-tag effect="light" round type="warning">{{ product.category || '商品' }}</el-tag>
              <el-tag effect="light" round>
                商户：{{ merchant?.name || `#${product.merchantId}` }}
              </el-tag>
              <el-tag effect="light" round type="success">
                {{ recommendationStore.currentStrategyLabel }}
              </el-tag>
            </div>

            <div class="detail-panel__action-bar">
              <el-button :type="isFavorited ? 'danger' : undefined" plain round @click="handleFavorite">
                <el-icon><Star /></el-icon>
                <span>{{ isFavorited ? '已收藏' : '收藏' }}</span>
              </el-button>
              <el-button :type="isInCart ? 'success' : undefined" plain round @click="handleAddToCart">
                <el-icon><ShoppingCart /></el-icon>
                <span>{{ isInCart ? '已在购物车' : '加入购物车' }}</span>
              </el-button>
              <el-input-number v-model="buyQuantity" :min="1" class="detail-panel__quantity" />
              <el-button type="warning" :loading="buyLoading" @click="handleBuyNow">立即下单</el-button>
            </div>

            <div class="detail-panel__merchant" v-if="merchant">
              <div>
                <h3>{{ merchant.name }}</h3>
                <p>{{ merchant.description || '暂无商户介绍' }}</p>
              </div>
              <el-button type="warning" plain @click="goMerchant">进入商户</el-button>
            </div>
          </div>
        </div>

        <el-empty v-else class="page-state soft-panel" description="未找到商品" />
      </template>
    </el-skeleton>

    <section class="detail-section">
      <div class="section-heading">
        <div>
          <h2>相似推荐</h2>
          <p>{{ recommendationStore.currentStrategyLabel }}</p>
        </div>
      </div>

      <div v-if="similarProducts.length" class="product-grid">
        <ProductCard
          v-for="item in similarProducts"
          :key="`${recommendationStore.currentStrategy}-${item.id}`"
          :merchant-name="catalogStore.merchantMap[item.merchantId]?.name"
          :product="item"
        />
      </div>
      <el-empty v-else class="page-state soft-panel" description="暂无相似推荐" />
    </section>
  </section>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart, Star } from '@element-plus/icons-vue'
import ProductCard from '@/components/ProductCard.vue'
import { recordClick, recordLike } from '@/api/behavior'
import { createOrder } from '@/api/order'
import { getItemRecommendations } from '@/api/recommend'
import { useCartStore } from '@/stores/cart'
import { useCatalogStore } from '@/stores/catalog'
import { useRecommendationStore } from '@/stores/recommendation'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const recommendationStore = useRecommendationStore()
const catalogStore = useCatalogStore()
const cartStore = useCartStore()
const isFavorited = computed(() => Boolean(userStore.favoriteProductMap[productId.value]))
const isInCart = computed(() => cartStore.hasItem(productId.value))

const product = ref(null)
const merchant = ref(null)
const similarProducts = ref([])
const loading = ref(false)
const buyLoading = ref(false)
const buyQuantity = ref(1)

const productId = computed(() => Number(route.params.id))

function formatPrice(price) {
  return Number(price || 0).toFixed(2)
}

function goMerchant() {
  if (product.value?.merchantId) {
    router.push(`/merchant/${product.value.merchantId}`)
  }
}

async function handleFavorite() {
  if (!userStore.currentUserId || !product.value) {
    ElMessage.warning('请先登录后再收藏')
    return
  }
  if (isFavorited.value) {
    ElMessage.info('该商品已收藏')
    return
  }
  await recordLike(userStore.currentUserId, product.value.id)
  await userStore.loadBehaviors()
  ElMessage.success('收藏成功')
}

async function handleAddToCart() {
  if (!userStore.currentUserId || !product.value) {
    ElMessage.warning('请先登录后再加购')
    return
  }
  if (isInCart.value) {
    ElMessage.info('该商品已在购物车中')
    return
  }
  await cartStore.addItem(
    {
      ...product.value,
      merchantName: merchant.value?.name || ''
    },
    userStore.currentUserId
  )
  await userStore.loadBehaviors()
  ElMessage.success('已加入购物车')
}

async function handleBuyNow() {
  if (!userStore.currentUserId || !product.value) {
    ElMessage.warning('请先登录后再下单')
    return
  }
  buyLoading.value = true
  try {
    const orderId = await createOrder({
      userId: userStore.currentUserId,
      merchantId: product.value.merchantId,
      remark: '商品详情页下单',
      items: [
        {
          productId: product.value.id,
          quantity: buyQuantity.value
        }
      ]
    })
    await Promise.all([
      catalogStore.fetchAllProducts(true),
      userStore.loadUserCenter()
    ])
    ElMessage.success(`下单成功，订单号：${orderId}`)
  } finally {
    buyLoading.value = false
  }
}

async function loadDetail() {
  loading.value = true
  try {
    await catalogStore.fetchMerchants()
    product.value = await catalogStore.fetchProductById(productId.value)
    merchant.value = product.value?.merchantId
      ? await catalogStore.fetchMerchantById(product.value.merchantId)
      : null

    const recommendations = await getItemRecommendations(
      productId.value,
      8,
      recommendationStore.currentStrategy
    )
    similarProducts.value = Array.isArray(recommendations)
      ? recommendations.filter((item) => item.id !== productId.value)
      : []

    if (userStore.currentUserId && productId.value) {
      recordClick(userStore.currentUserId, productId.value).catch(() => {})
    }
  } finally {
    loading.value = false
  }
}

watch(
  () => [productId.value, recommendationStore.currentStrategy],
  () => {
    loadDetail()
  },
  { immediate: true }
)
</script>

<style scoped>
.detail-view {
  display: grid;
  gap: 24px;
}

.detail-panel {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 24px;
  padding: 24px;
}

.detail-panel__cover,
.detail-panel__skeleton-cover {
  min-height: 320px;
  border-radius: 30px;
}

.detail-panel__cover {
  background:
    radial-gradient(circle at top, rgba(255, 255, 255, 0.34), transparent 42%),
    linear-gradient(145deg, #ffb52c 0%, #ff7c45 100%);
  padding: 24px;
  color: #5b2a00;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.detail-panel__cover span {
  font-size: 0.9rem;
  text-transform: uppercase;
  letter-spacing: 0.06em;
}

.detail-panel__cover strong {
  font-size: clamp(2.5rem, 7vw, 4.5rem);
  line-height: 1;
}

.detail-panel__main {
  display: grid;
  align-content: center;
}

.detail-panel__badge {
  display: inline-flex;
  width: fit-content;
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(255, 190, 75, 0.18);
  color: #a35f00;
  font-size: 0.82rem;
  font-weight: 700;
}

.detail-panel__main h1 {
  margin: 14px 0 12px;
  font-size: clamp(2rem, 4vw, 3rem);
  line-height: 1.1;
}

.detail-panel__desc {
  margin: 0;
  max-width: 720px;
  color: var(--mt-subtext);
  font-size: 1rem;
}

.detail-panel__price {
  margin-top: 22px;
  display: flex;
  align-items: end;
  gap: 14px;
  font-size: 2rem;
  font-weight: 800;
  color: #e9622a;
}

.detail-panel__price span {
  font-size: 0.95rem;
  font-weight: 500;
  color: var(--mt-subtext);
  margin-bottom: 6px;
}

.detail-panel__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 20px;
}

.detail-panel__action-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 20px;
  align-items: center;
}

.detail-panel__quantity {
  width: 120px;
}

.detail-panel__merchant {
  margin-top: 22px;
  padding: 18px 20px;
  border: 1px solid rgba(255, 197, 95, 0.25);
  border-radius: 24px;
  background: rgba(255, 252, 245, 0.92);
  display: flex;
  justify-content: space-between;
  gap: 18px;
  align-items: center;
}

.detail-panel__merchant h3 {
  margin: 0 0 6px;
}

.detail-panel__merchant p {
  margin: 0;
  color: var(--mt-subtext);
}

.detail-section {
  display: grid;
  gap: 16px;
}

@media (max-width: 900px) {
  .detail-panel {
    grid-template-columns: 1fr;
  }

  .detail-panel__cover {
    min-height: 240px;
  }
}

@media (max-width: 640px) {
  .detail-panel {
    padding: 18px;
  }

  .detail-panel__merchant {
    flex-direction: column;
    align-items: stretch;
  }

  .detail-panel__action-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .detail-panel__quantity {
    width: 100%;
  }
}
</style>
