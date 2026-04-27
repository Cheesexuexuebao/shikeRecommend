<template>
  <section class="page-container merchant-view">
    <div v-if="merchant" class="soft-panel merchant-hero">
      <div class="merchant-hero__copy">
        <div class="merchant-hero__eyebrow">商户</div>
        <h1>{{ merchant.name }}</h1>
        <p>{{ merchant.description || '暂无商户介绍' }}</p>

        <div class="merchant-hero__meta">
          <span>
            <el-icon><Location /></el-icon>
            {{ merchant.address || '暂无地址' }}
          </span>
          <span>
            <el-icon><Phone /></el-icon>
            {{ merchant.phone || '暂无电话' }}
          </span>
        </div>
      </div>

      <div class="merchant-hero__pill">
        <strong>{{ products.length }}</strong>
        <span>在售商品</span>
      </div>
    </div>

    <el-empty v-else class="page-state soft-panel" description="未找到商户" />

    <section class="merchant-section">
      <div class="section-heading">
        <div>
          <h2>商品</h2>
          <p>当前商户商品列表。</p>
        </div>
      </div>

      <div v-if="products.length" class="product-grid">
        <ProductCard
          v-for="product in products"
          :key="product.id"
          :merchant-name="merchant?.name"
          :product="product"
        />
      </div>
      <el-empty v-else class="page-state soft-panel" description="暂无商品" />
    </section>
  </section>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Location, Phone } from '@element-plus/icons-vue'
import ProductCard from '@/components/ProductCard.vue'
import { getProducts } from '@/api/product'
import { useCatalogStore } from '@/stores/catalog'

const route = useRoute()
const catalogStore = useCatalogStore()

const merchant = ref(null)
const products = ref([])

async function loadMerchant() {
  const merchantId = Number(route.params.id)
  merchant.value = await catalogStore.fetchMerchantById(merchantId)
  const result = await getProducts({ merchantId })
  products.value = Array.isArray(result) ? result : []
}

watch(
  () => route.params.id,
  () => {
    loadMerchant()
  },
  { immediate: true }
)
</script>

<style scoped>
.merchant-view {
  display: grid;
  gap: 24px;
}

.merchant-hero {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  align-items: center;
  padding: 28px;
}

.merchant-hero__copy h1 {
  margin: 8px 0 12px;
  font-size: clamp(2rem, 4vw, 3rem);
}

.merchant-hero__copy p {
  margin: 0;
  color: var(--mt-subtext);
  max-width: 720px;
}

.merchant-hero__eyebrow {
  display: inline-flex;
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(255, 192, 74, 0.18);
  color: #a06304;
  font-size: 0.82rem;
  font-weight: 700;
}

.merchant-hero__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  margin-top: 20px;
  color: var(--mt-subtext);
}

.merchant-hero__meta span {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.merchant-hero__pill {
  min-width: 190px;
  padding: 26px 24px;
  border-radius: 30px;
  background: linear-gradient(145deg, #ffd056 0%, #ff8e2b 100%);
  color: #593100;
  text-align: center;
  box-shadow: 0 22px 48px rgba(255, 152, 52, 0.22);
}

.merchant-hero__pill strong {
  display: block;
  font-size: 2.2rem;
}

.merchant-section {
  display: grid;
  gap: 16px;
}

@media (max-width: 768px) {
  .merchant-hero {
    flex-direction: column;
    align-items: stretch;
  }

  .merchant-hero__pill {
    min-width: auto;
  }
}
</style>
