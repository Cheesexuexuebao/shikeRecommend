<template>
  <section class="page-container user-center-view">
    <div class="soft-panel user-hero">
      <div>
        <div class="user-hero__eyebrow">用户中心</div>
        <h1>{{ userStore.currentUser?.nickname || `用户 #${userStore.currentUserId}` }}</h1>
        <p>订单、购物车、收藏和浏览记录。</p>
      </div>

      <div class="user-hero__stats">
        <div class="user-hero__stat">
          <strong>{{ userStore.orders.length }}</strong>
          <span>订单</span>
        </div>
        <div class="user-hero__stat">
          <strong>{{ cartStore.cartCount }}</strong>
          <span>购物车</span>
        </div>
        <div class="user-hero__stat">
          <strong>{{ favoriteRecords.length }}</strong>
          <span>收藏</span>
        </div>
      </div>
    </div>

    <section class="user-center-grid">
      <div class="soft-panel panel-card">
        <div class="section-heading">
          <div>
            <h2>订单</h2>
            <p>当前用户订单。</p>
          </div>
        </div>

        <el-table v-if="userStore.orders.length" :data="userStore.orders" stripe>
          <el-table-column label="订单号" prop="id" min-width="90" />
          <el-table-column label="商户" min-width="180">
            <template #default="{ row }">
              {{ catalogStore.merchantMap[row.merchantId]?.name || `商户 #${row.merchantId}` }}
            </template>
          </el-table-column>
          <el-table-column label="金额" min-width="100">
            <template #default="{ row }">
              ￥{{ formatPrice(row.totalAmount) }}
            </template>
          </el-table-column>
          <el-table-column label="状态" min-width="110">
            <template #default="{ row }">
              <el-tag :type="statusType(row.status)" effect="light" round>
                {{ statusText(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" prop="createTime" min-width="180" />
        </el-table>
        <el-empty v-else description="暂无订单" />
      </div>

      <div class="soft-panel panel-card">
        <div class="section-heading">
          <div>
            <h2>购物车</h2>
            <p>当前购物车。</p>
          </div>
        </div>

        <div v-if="cartStore.groupList.length" class="cart-group-list">
          <div v-for="group in cartStore.groupList" :key="group.merchantId" class="cart-group">
            <div class="cart-group__head">
              <strong>{{ group.merchantName }}</strong>
              <span>￥{{ formatPrice(group.totalAmount) }}</span>
            </div>

            <div v-for="item in group.items" :key="item.id" class="cart-group__item">
              <div>
                <strong>{{ item.name }}</strong>
                <p>数量 {{ item.quantity }}</p>
              </div>
              <el-button text type="danger" @click="cartStore.removeItem(item.id)">移除</el-button>
            </div>

            <div class="cart-group__footer">
              <el-button plain @click="cartStore.clearMerchant(group.merchantId)">清空</el-button>
              <el-button
                type="warning"
                :loading="cartStore.checkoutLoading"
                @click="handleCheckout(group.merchantId)"
              >
                提交订单
              </el-button>
            </div>
          </div>
        </div>
        <el-empty v-else description="购物车为空" />
      </div>
    </section>

    <section class="user-center-grid">
      <div class="soft-panel panel-card">
        <div class="section-heading">
          <div>
            <h2>收藏</h2>
            <p>已收藏商品。</p>
          </div>
        </div>

        <el-timeline v-if="favoriteRecords.length">
          <el-timeline-item
            v-for="record in favoriteRecords"
            :key="record.id"
            :timestamp="record.createTime"
            placement="top"
            type="danger"
          >
            <div class="record-item">
              <RouterLink :to="`/product/${record.itemId}`" class="record-item__title">
                {{ catalogStore.productMap[record.itemId]?.name || `商品 #${record.itemId}` }}
              </RouterLink>
              <p>{{ catalogStore.productMap[record.itemId]?.description || '已收藏' }}</p>
            </div>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无收藏" />
      </div>

      <div class="soft-panel panel-card">
        <div class="section-heading">
          <div>
            <h2>浏览记录</h2>
            <p>最近浏览商品。</p>
          </div>
        </div>

        <el-timeline v-if="clickRecords.length">
          <el-timeline-item
            v-for="record in clickRecords"
            :key="record.id"
            :timestamp="record.createTime"
            placement="top"
            type="warning"
          >
            <div class="record-item">
              <RouterLink :to="`/product/${record.itemId}`" class="record-item__title">
                {{ catalogStore.productMap[record.itemId]?.name || `商品 #${record.itemId}` }}
              </RouterLink>
              <p>{{ catalogStore.productMap[record.itemId]?.description || '已浏览' }}</p>
            </div>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无浏览记录" />
      </div>
    </section>
  </section>
</template>

<script setup>
import { computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useCartStore } from '@/stores/cart'
import { useCatalogStore } from '@/stores/catalog'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const cartStore = useCartStore()
const catalogStore = useCatalogStore()

const clickRecords = computed(() => userStore.browseRecords.slice(0, 20))
const favoriteRecords = computed(() => userStore.favoriteRecords.slice(0, 20))

function formatPrice(price) {
  return Number(price || 0).toFixed(2)
}

function statusText(status) {
  if (status === 2) {
    return '已完成'
  }
  if (status === 3) {
    return '已取消'
  }
  return '待处理'
}

function statusType(status) {
  if (status === 2) {
    return 'success'
  }
  if (status === 3) {
    return 'danger'
  }
  return 'warning'
}

async function handleCheckout(merchantId) {
  if (!userStore.currentUserId) {
    ElMessage.warning('请先登录后再下单')
    return
  }
  const orderId = await cartStore.checkoutMerchantGroup(userStore.currentUserId, merchantId, '用户中心提交订单')
  await Promise.all([catalogStore.fetchAllProducts(true), userStore.loadUserCenter()])
  ElMessage.success(`下单成功，订单号：${orderId}`)
}

async function loadCenter() {
  await Promise.all([
    catalogStore.fetchMerchants(),
    catalogStore.fetchAllProducts(),
    userStore.loadUserCenter()
  ])
}

watch(
  () => userStore.currentUserId,
  () => {
    loadCenter()
  },
  { immediate: true }
)
</script>

<style scoped>
.user-center-view {
  display: grid;
  gap: 24px;
}

.user-hero {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  align-items: center;
  padding: 28px;
}

.user-hero__eyebrow {
  display: inline-flex;
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(255, 194, 84, 0.18);
  color: #9f6502;
  font-size: 0.82rem;
  font-weight: 700;
}

.user-hero h1 {
  margin: 10px 0 12px;
  font-size: clamp(2rem, 4vw, 2.8rem);
}

.user-hero p {
  margin: 0;
  color: var(--mt-subtext);
  max-width: 680px;
}

.user-hero__stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  min-width: 360px;
}

.user-hero__stat {
  padding: 18px;
  border-radius: 24px;
  background: linear-gradient(160deg, rgba(255, 212, 90, 0.95), rgba(255, 143, 52, 0.95));
  color: #573000;
  text-align: center;
}

.user-hero__stat strong {
  display: block;
  font-size: 1.85rem;
}

.user-center-grid {
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  gap: 24px;
}

.panel-card {
  padding: 24px;
}

.record-item {
  display: grid;
  gap: 6px;
}

.record-item__title {
  font-weight: 700;
}

.record-item p {
  margin: 0;
  color: var(--mt-subtext);
}

.cart-group-list {
  display: grid;
  gap: 14px;
}

.cart-group {
  padding: 16px;
  border-radius: 18px;
  background: rgba(255, 250, 240, 0.88);
  border: 1px solid rgba(255, 191, 78, 0.18);
}

.cart-group__head,
.cart-group__footer,
.cart-group__item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: center;
}

.cart-group__item {
  padding: 12px 0;
  border-bottom: 1px dashed rgba(140, 104, 58, 0.18);
}

.cart-group__item:last-of-type {
  border-bottom: none;
}

.cart-group__item p {
  margin: 4px 0 0;
  color: var(--mt-subtext);
}

@media (max-width: 960px) {
  .user-hero {
    flex-direction: column;
    align-items: stretch;
  }

  .user-hero__stats {
    min-width: auto;
  }

  .user-center-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .user-hero__stats {
    grid-template-columns: 1fr;
  }

  .panel-card {
    padding: 18px;
  }

  .cart-group__head,
  .cart-group__footer,
  .cart-group__item {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
