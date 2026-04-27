import { defineStore } from 'pinia'
import { createOrder } from '@/api/order'
import { recordCart } from '@/api/behavior'

const STORAGE_KEY_PREFIX = 'meituan-cart-items'

function buildStorageKey(userId) {
  return `${STORAGE_KEY_PREFIX}:${userId || 'guest'}`
}

function getStoredCart(userId) {
  if (typeof window === 'undefined') {
    return []
  }
  const rawValue = window.localStorage.getItem(buildStorageKey(userId))
  if (!rawValue) {
    return []
  }
  try {
    const cartItems = JSON.parse(rawValue)
    return Array.isArray(cartItems) ? cartItems : []
  } catch (error) {
    window.localStorage.removeItem(STORAGE_KEY)
    return []
  }
}

export const useCartStore = defineStore('cart', {
  state: () => ({
    ownerId: null,
    items: [],
    checkoutLoading: false
  }),
  getters: {
    cartCount(state) {
      return state.items.reduce((total, item) => total + item.quantity, 0)
    },
    cartItemMap(state) {
      return state.items.reduce((map, item) => {
        map[item.id] = item
        return map
      }, {})
    },
    merchantGroups(state) {
      return state.items.reduce((groups, item) => {
        if (!groups[item.merchantId]) {
          groups[item.merchantId] = {
            merchantId: item.merchantId,
            merchantName: item.merchantName || `商户 #${item.merchantId}`,
            items: [],
            totalAmount: 0
          }
        }
        groups[item.merchantId].items.push(item)
        groups[item.merchantId].totalAmount += Number(item.price || 0) * item.quantity
        return groups
      }, {})
    },
    groupList() {
      return Object.values(this.merchantGroups)
    }
  },
  actions: {
    persist() {
      if (typeof window !== 'undefined' && this.ownerId) {
        window.localStorage.setItem(buildStorageKey(this.ownerId), JSON.stringify(this.items))
      }
    },
    hydrate(userId) {
      this.ownerId = userId || null
      this.items = userId ? getStoredCart(userId) : []
    },
    hasItem(productId) {
      return this.items.some((item) => item.id === productId)
    },
    async addItem(product, userId) {
      const existingItem = this.items.find((item) => item.id === product.id)
      if (existingItem) {
        existingItem.quantity += 1
      } else {
        this.items.push({
          id: product.id,
          merchantId: product.merchantId,
          merchantName: product.merchantName || '',
          name: product.name,
          price: Number(product.price || 0),
          category: product.category || '',
          description: product.description || '',
          quantity: 1
        })
      }
      this.persist()
      if (userId) {
        await recordCart(userId, product.id)
      }
    },
    changeQuantity(productId, quantity) {
      const target = this.items.find((item) => item.id === productId)
      if (!target) {
        return
      }
      if (quantity <= 0) {
        this.removeItem(productId)
        return
      }
      target.quantity = quantity
      this.persist()
    },
    removeItem(productId) {
      this.items = this.items.filter((item) => item.id !== productId)
      this.persist()
    },
    clearMerchant(merchantId) {
      this.items = this.items.filter((item) => item.merchantId !== merchantId)
      this.persist()
    },
    clearAll() {
      this.items = []
      this.persist()
    },
    async checkoutMerchantGroup(userId, merchantId, remark = '前端快捷下单') {
      const group = this.groupList.find((entry) => entry.merchantId === merchantId)
      if (!group || !group.items.length) {
        return null
      }

      this.checkoutLoading = true
      try {
        const orderId = await createOrder({
          userId,
          merchantId,
          remark,
          items: group.items.map((item) => ({
            productId: item.id,
            quantity: item.quantity
          }))
        })
        this.clearMerchant(merchantId)
        return orderId
      } finally {
        this.checkoutLoading = false
      }
    }
  }
})
