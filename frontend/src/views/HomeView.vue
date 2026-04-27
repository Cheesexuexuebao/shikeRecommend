<template>
  <section class="page-container home-view">
    <div class="soft-panel hero-panel">
      <div class="hero-panel__content">
        <div class="hero-panel__eyebrow">首页</div>
        <h1>为你推荐</h1>
        <p>
          当前用户：
          <strong>{{ userStore.currentUser?.nickname || `用户 #${userStore.currentUserId}` }}</strong>
          ，当前策略：
          <strong>{{ recommendationStore.currentStrategyLabel }}</strong>
        </p>

        <div class="hero-panel__stats">
          <div class="hero-panel__stat">
            <strong>{{ recommendTotal }}</strong>
            <span>推荐</span>
          </div>
          <div class="hero-panel__stat">
            <strong>{{ hotTotal }}</strong>
            <span>热门</span>
          </div>
          <div class="hero-panel__stat">
            <strong>{{ catalogStore.merchants.length }}</strong>
            <span>商户</span>
          </div>
        </div>
      </div>

      <div class="hero-panel__visual">
        <div class="hero-panel__plate">
          <span>{{ recommendationStore.currentStrategyLabel }}</span>
          <strong>推荐 · 热门</strong>
        </div>
      </div>
    </div>

    <div class="soft-panel tabs-panel">
      <el-tabs v-model="activeTab" class="home-tabs">
        <el-tab-pane label="推荐商品" name="recommend">
          <div class="section-heading">
            <div>
              <h2>推荐商品</h2>
              <p>当前用户推荐列表。</p>
            </div>
          </div>

          <el-skeleton :loading="loadingRecommend" animated :count="2">
            <template #template>
              <div class="product-grid">
                <div v-for="index in 4" :key="index" class="soft-panel skeleton-card">
                  <el-skeleton-item variant="image" style="width: 100%; height: 180px" />
                  <div style="padding: 18px">
                    <el-skeleton-item variant="h3" style="width: 70%" />
                    <el-skeleton-item variant="text" style="margin-top: 12px" />
                    <el-skeleton-item variant="text" style="margin-top: 8px; width: 84%" />
                  </div>
                </div>
              </div>
            </template>

            <template #default>
              <div v-if="recommendedProducts.length" class="home-section__content">
                <div class="product-grid">
                  <ProductCard
                    v-for="product in recommendedProducts"
                    :key="`${recommendationStore.currentStrategy}-${product.id}`"
                    :merchant-name="catalogStore.merchantMap[product.merchantId]?.name"
                    :product="product"
                  />
                </div>

                <el-pagination
                  v-if="recommendTotal > recommendPageSize"
                  class="home-section__pagination"
                  background
                  layout="prev, pager, next"
                  :current-page="recommendPage"
                  :page-size="recommendPageSize"
                  :total="recommendTotal"
                  @current-change="handleRecommendPageChange"
                />
              </div>
              <el-empty v-else class="page-state" description="暂无推荐" />
            </template>
          </el-skeleton>
        </el-tab-pane>

        <el-tab-pane label="热门商品" name="hot">
          <div class="section-heading">
            <div>
              <h2>热门商品</h2>
              <p>热销商品列表。</p>
            </div>
          </div>

          <el-skeleton :loading="loadingHot" animated :count="2">
            <template #template>
              <div class="product-grid">
                <div v-for="index in 4" :key="index" class="soft-panel skeleton-card">
                  <el-skeleton-item variant="image" style="width: 100%; height: 180px" />
                  <div style="padding: 18px">
                    <el-skeleton-item variant="h3" style="width: 70%" />
                    <el-skeleton-item variant="text" style="margin-top: 12px" />
                    <el-skeleton-item variant="text" style="margin-top: 8px; width: 84%" />
                  </div>
                </div>
              </div>
            </template>

            <template #default>
              <div v-if="hotProducts.length" class="home-section__content">
                <div class="product-grid">
                  <ProductCard
                    v-for="product in hotProducts"
                    :key="product.id"
                    :merchant-name="catalogStore.merchantMap[product.merchantId]?.name"
                    :product="product"
                  />
                </div>

                <el-pagination
                  v-if="hotTotal > hotPageSize"
                  class="home-section__pagination"
                  background
                  layout="prev, pager, next"
                  :current-page="hotPage"
                  :page-size="hotPageSize"
                  :total="hotTotal"
                  @current-change="handleHotPageChange"
                />
              </div>
              <el-empty v-else class="page-state" description="暂无热门商品" />
            </template>
          </el-skeleton>
        </el-tab-pane>
      </el-tabs>
    </div>
  </section>
</template>

<script setup>
import { ref, watch } from 'vue'
import ProductCard from '@/components/ProductCard.vue'
import { getHotProducts, getUserRecommendationPage } from '@/api/recommend'
import { useCatalogStore } from '@/stores/catalog'
import { useRecommendationStore } from '@/stores/recommendation'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const recommendationStore = useRecommendationStore()
const catalogStore = useCatalogStore()

const activeTab = ref('recommend')
const loadingRecommend = ref(false)
const loadingHot = ref(false)

const recommendPage = ref(1)
const recommendPageSize = 8
const recommendTotal = ref(0)
const recommendedProducts = ref([])

const hotPage = ref(1)
const hotPageSize = 8
const hotTotal = ref(0)
const hotProducts = ref([])

async function loadRecommendPage() {
  if (!userStore.currentUserId) {
    recommendedProducts.value = []
    recommendTotal.value = 0
    return
  }

  loadingRecommend.value = true
  try {
    await catalogStore.fetchMerchants()
    const result = await getUserRecommendationPage(
      userStore.currentUserId,
      recommendPage.value,
      recommendPageSize,
      recommendationStore.currentStrategy
    )
    recommendedProducts.value = Array.isArray(result.records) ? result.records : []
    recommendTotal.value = Number(result.total || 0)
  } finally {
    loadingRecommend.value = false
  }
}

async function loadHotPage() {
  loadingHot.value = true
  try {
    await catalogStore.fetchMerchants()
    const result = await getHotProducts(hotPage.value, hotPageSize)
    hotProducts.value = Array.isArray(result.records) ? result.records : []
    hotTotal.value = Number(result.total || 0)
  } finally {
    loadingHot.value = false
  }
}

function handleRecommendPageChange(page) {
  recommendPage.value = page
  loadRecommendPage()
}

function handleHotPageChange(page) {
  hotPage.value = page
  loadHotPage()
}

watch(
  () => [userStore.currentUserId, recommendationStore.currentStrategy],
  () => {
    recommendPage.value = 1
    loadRecommendPage()
  },
  { immediate: true }
)

watch(
  () => activeTab.value,
  (value) => {
    if (value === 'hot' && hotProducts.value.length === 0) {
      loadHotPage()
    }
  },
  { immediate: true }
)
</script>

<style scoped>
.home-view {
  display: grid;
  gap: 26px;
}

.hero-panel {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 24px;
  padding: 30px;
}

.hero-panel__content h1 {
  margin: 8px 0 14px;
  font-size: clamp(2rem, 4vw, 3.5rem);
  line-height: 1.08;
}

.hero-panel__content p {
  margin: 0;
  max-width: 640px;
  color: var(--mt-subtext);
  font-size: 1rem;
}

.hero-panel__eyebrow {
  display: inline-flex;
  align-items: center;
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(255, 194, 64, 0.18);
  color: #9f6200;
  font-size: 0.82rem;
  font-weight: 700;
}

.hero-panel__stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-top: 28px;
}

.hero-panel__stat {
  padding: 18px;
  background: rgba(255, 255, 255, 0.72);
  border-radius: 22px;
  border: 1px solid rgba(255, 191, 79, 0.25);
}

.hero-panel__stat strong {
  display: block;
  font-size: 1.5rem;
}

.hero-panel__stat span {
  color: var(--mt-subtext);
}

.hero-panel__visual {
  display: grid;
  place-items: center;
}

.hero-panel__plate {
  width: min(100%, 320px);
  aspect-ratio: 1;
  border-radius: 40px;
  background:
    radial-gradient(circle at top, rgba(255, 255, 255, 0.36), transparent 42%),
    linear-gradient(160deg, #ffcf63 0%, #ff8e27 100%);
  color: #593000;
  box-shadow: 0 28px 60px rgba(250, 145, 50, 0.28);
  padding: 28px;
  display: flex;
  flex-direction: column;
  justify-content: end;
}

.hero-panel__plate span {
  font-size: 0.88rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.hero-panel__plate strong {
  margin-top: 8px;
  font-size: 1.8rem;
  line-height: 1.15;
}

.tabs-panel {
  padding: 18px 22px 24px;
}

:deep(.home-tabs .el-tabs__header) {
  margin-bottom: 16px;
}

.home-section__content {
  display: grid;
  gap: 18px;
}

.home-section__pagination {
  justify-self: center;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(248px, 1fr));
  gap: 18px;
}

.page-state {
  padding: 48px 0;
}

.skeleton-card {
  overflow: hidden;
}

@media (max-width: 900px) {
  .hero-panel {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .hero-panel {
    padding: 22px;
  }

  .hero-panel__stats {
    grid-template-columns: 1fr;
  }

  .tabs-panel {
    padding: 16px;
  }
}
</style>
