import { defineStore } from 'pinia'
import { getBehaviorsByUser } from '@/api/behavior'
import { getOrdersByUser } from '@/api/order'
import { login as loginApi } from '@/api/user'

const STORAGE_KEY = 'meituan-login-user'

function getStoredLoginUser() {
  if (typeof window === 'undefined') {
    return null
  }
  const rawValue = window.localStorage.getItem(STORAGE_KEY)
  if (!rawValue) {
    return null
  }
  try {
    return JSON.parse(rawValue)
  } catch (error) {
    window.localStorage.removeItem(STORAGE_KEY)
    return null
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    loginUser: getStoredLoginUser(),
    orders: [],
    behaviors: [],
    loginLoading: false,
    loadingCenter: false,
    loadingBehaviors: false
  }),
  getters: {
    isAuthenticated(state) {
      return Boolean(state.loginUser && state.loginUser.id)
    },
    currentUserId(state) {
      return state.loginUser?.id || null
    },
    currentUser(state) {
      return state.loginUser || null
    },
    browseRecords(state) {
      return state.behaviors.filter((record) => record.behaviorType === 'click')
    },
    favoriteRecords(state) {
      return state.behaviors.filter((record) => record.behaviorType === 'like')
    },
    favoriteProductMap() {
      return this.favoriteRecords.reduce((map, record) => {
        map[record.itemId] = true
        return map
      }, {})
    }
  },
  actions: {
    persistLoginUser(loginUser) {
      this.loginUser = loginUser
      if (typeof window !== 'undefined') {
        if (loginUser) {
          window.localStorage.setItem(STORAGE_KEY, JSON.stringify(loginUser))
        } else {
          window.localStorage.removeItem(STORAGE_KEY)
        }
      }
    },
    async login(payload) {
      this.loginLoading = true
      try {
        const loginUser = await loginApi(payload)
        this.persistLoginUser(loginUser)
        return loginUser
      } finally {
        this.loginLoading = false
      }
    },
    logout() {
      this.persistLoginUser(null)
      this.orders = []
      this.behaviors = []
    },
    async loadBehaviors() {
      if (!this.currentUserId) {
        this.behaviors = []
        return
      }

      this.loadingBehaviors = true
      try {
        const behaviors = await getBehaviorsByUser(this.currentUserId)
        this.behaviors = Array.isArray(behaviors) ? behaviors : []
      } finally {
        this.loadingBehaviors = false
      }
    },
    async loadOrders() {
      if (!this.currentUserId) {
        this.orders = []
        return
      }

      const orders = await getOrdersByUser(this.currentUserId)
      this.orders = Array.isArray(orders) ? orders : []
    },
    async loadUserCenter() {
      if (!this.currentUserId) {
        this.orders = []
        this.behaviors = []
        return
      }

      this.loadingCenter = true
      try {
        await Promise.all([this.loadOrders(), this.loadBehaviors()])
      } finally {
        this.loadingCenter = false
      }
    }
  }
})
