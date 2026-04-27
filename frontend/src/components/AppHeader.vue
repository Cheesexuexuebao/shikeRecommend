<template>
  <header class="app-header">
    <div class="page-container app-header__inner">
      <RouterLink class="brand" to="/">
        <div class="brand__badge">食</div>
        <div class="brand__copy">
          <strong>食刻推荐</strong>
          <span>推荐系统</span>
        </div>
      </RouterLink>

      <nav class="app-nav">
        <RouterLink class="app-nav__item" to="/">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </RouterLink>
        <RouterLink class="app-nav__item" to="/user-center">
          <el-icon><User /></el-icon>
          <span>用户中心</span>
        </RouterLink>
      </nav>

      <div class="app-header__actions soft-panel">
        <div class="app-header__user-text">
          <span>当前用户</span>
          <strong>{{ currentUserLabel }}</strong>
        </div>

        <el-radio-group
          v-model="selectedStrategy"
          class="app-header__strategy"
          size="small"
          @change="handleStrategyChange"
        >
          <el-radio-button
            v-for="option in recommendationStore.strategyOptions"
            :key="option.value"
            :label="option.value"
          >
            {{ option.label }}
          </el-radio-button>
        </el-radio-group>

        <el-badge :value="cartStore.cartCount" :hidden="cartStore.cartCount === 0" class="app-header__cart-badge">
          <el-button plain round @click="cartVisible = true">
            <el-icon><ShoppingCart /></el-icon>
            <span>购物车</span>
          </el-button>
        </el-badge>

        <el-button plain round @click="goLogin">切换账号</el-button>
        <el-button type="warning" round @click="handleLogout">退出</el-button>
      </div>
    </div>

    <el-drawer v-model="cartVisible" title="购物车" size="420px">
      <div v-if="cartStore.groupList.length" class="cart-drawer">
        <div v-for="group in cartStore.groupList" :key="group.merchantId" class="cart-group soft-panel">
          <div class="cart-group__header">
            <div>
              <strong>{{ group.merchantName }}</strong>
              <p>共 {{ group.items.length }} 个商品</p>
            </div>
            <strong>￥{{ formatPrice(group.totalAmount) }}</strong>
          </div>

          <div v-for="item in group.items" :key="item.id" class="cart-item">
            <div class="cart-item__info">
              <strong>{{ item.name }}</strong>
              <span>￥{{ formatPrice(item.price) }}</span>
            </div>

            <div class="cart-item__actions">
              <el-input-number
                :min="1"
                :model-value="item.quantity"
                size="small"
                @change="(value) => cartStore.changeQuantity(item.id, Number(value || 1))"
              />
              <el-button text type="danger" @click="cartStore.removeItem(item.id)">删除</el-button>
            </div>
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
    </el-drawer>
  </header>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { House, ShoppingCart, User } from '@element-plus/icons-vue'
import { useCartStore } from '@/stores/cart'
import { useCatalogStore } from '@/stores/catalog'
import { useRecommendationStore } from '@/stores/recommendation'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const recommendationStore = useRecommendationStore()
const cartStore = useCartStore()
const catalogStore = useCatalogStore()
const selectedStrategy = ref(recommendationStore.currentStrategy)
const cartVisible = ref(false)

const currentUserLabel = computed(() => {
  const currentUser = userStore.currentUser
  if (!currentUser) {
    return '未登录'
  }
  return `${currentUser.nickname || currentUser.username} (#${currentUser.id})`
})

function formatPrice(price) {
  return Number(price || 0).toFixed(2)
}

function handleStrategyChange(value) {
  recommendationStore.setStrategy(value)
}

function goLogin() {
  router.push({
    name: 'login',
    query: {
      redirect: router.currentRoute.value.fullPath
    }
  })
}

async function handleCheckout(merchantId) {
  if (!userStore.currentUserId) {
    ElMessage.warning('请先登录后再下单')
    return
  }
  const orderId = await cartStore.checkoutMerchantGroup(userStore.currentUserId, merchantId)
  await Promise.all([catalogStore.fetchAllProducts(true), userStore.loadUserCenter()])
  ElMessage.success(`下单成功，订单号：${orderId}`)
}

function handleLogout() {
  userStore.logout()
  cartStore.clearAll()
  router.push({ name: 'login' })
}

watch(
  () => userStore.currentUserId,
  (value) => {
    cartStore.hydrate(value)
    if (value) {
      userStore.loadBehaviors().catch(() => {})
    }
  },
  { immediate: true }
)

watch(
  () => recommendationStore.currentStrategy,
  (value) => {
    selectedStrategy.value = value
  }
)

onMounted(() => {
  if (userStore.currentUserId) {
    userStore.loadBehaviors().catch(() => {})
  }
})
</script>

<style scoped>
.app-header {
  position: sticky;
  top: 0;
  z-index: 20;
  padding: 18px 0 0;
}

.app-header__inner {
  display: grid;
  grid-template-columns: auto 1fr auto;
  gap: 20px;
  align-items: center;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 14px;
}

.brand__badge {
  width: 54px;
  height: 54px;
  display: grid;
  place-items: center;
  border-radius: 18px;
  background: linear-gradient(135deg, #ffd55a 0%, #ff9b2f 100%);
  color: #432300;
  font-size: 1.45rem;
  font-weight: 800;
  box-shadow: 0 18px 34px rgba(255, 164, 52, 0.28);
}

.brand__copy {
  display: flex;
  flex-direction: column;
}

.brand__copy strong {
  font-size: 1.15rem;
  letter-spacing: 0.04em;
}

.brand__copy span {
  color: var(--mt-subtext);
  font-size: 0.88rem;
}

.app-nav {
  justify-self: center;
  display: inline-flex;
  align-items: center;
  gap: 12px;
  padding: 8px;
  background: rgba(255, 255, 255, 0.72);
  border: 1px solid rgba(255, 185, 92, 0.24);
  border-radius: 999px;
  box-shadow: 0 16px 38px rgba(181, 117, 33, 0.09);
  backdrop-filter: blur(12px);
}

.app-nav__item {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  border-radius: 999px;
  color: var(--mt-subtext);
  transition: all 0.2s ease;
}

.app-nav__item.router-link-active {
  background: linear-gradient(135deg, rgba(255, 198, 76, 0.95), rgba(255, 141, 48, 0.95));
  color: #4d2d00;
  font-weight: 700;
}

.app-header__actions {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 14px;
  border-radius: 24px;
}

.app-header__user-text {
  display: flex;
  flex-direction: column;
  min-width: 150px;
}

.app-header__user-text span {
  font-size: 0.76rem;
  color: var(--mt-subtext);
}

.app-header__user-text strong {
  font-size: 0.95rem;
}

.app-header__strategy {
  white-space: nowrap;
}

.cart-drawer {
  display: grid;
  gap: 14px;
}

.cart-group {
  padding: 16px;
  border-radius: 22px;
}

.cart-group__header,
.cart-group__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.cart-group__header p {
  margin: 4px 0 0;
  color: var(--mt-subtext);
  font-size: 0.88rem;
}

.cart-item {
  display: flex;
  justify-content: space-between;
  gap: 14px;
  padding: 14px 0;
  border-bottom: 1px dashed rgba(140, 104, 58, 0.18);
}

.cart-item:last-of-type {
  border-bottom: none;
}

.cart-item__info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.cart-item__info span {
  color: #e35b2d;
  font-weight: 700;
}

.cart-item__actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

@media (max-width: 1100px) {
  .app-header__inner {
    grid-template-columns: 1fr;
    gap: 14px;
  }

  .app-nav {
    justify-self: start;
  }
}

@media (max-width: 720px) {
  .app-header__actions {
    flex-direction: column;
    align-items: stretch;
  }

  .app-header__strategy {
    width: 100%;
  }

  .cart-item {
    flex-direction: column;
    align-items: stretch;
  }

  .cart-group__footer {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
