import { defineStore } from 'pinia'
import { getMerchant, getMerchants } from '@/api/merchant'
import { getProduct, getProducts } from '@/api/product'

function upsertById(list, item) {
  const index = list.findIndex((current) => current.id === item.id)
  if (index === -1) {
    list.push(item)
  } else {
    list.splice(index, 1, item)
  }
}

export const useCatalogStore = defineStore('catalog', {
  state: () => ({
    merchants: [],
    products: [],
    merchantsLoaded: false,
    productsLoaded: false
  }),
  getters: {
    merchantMap(state) {
      return state.merchants.reduce((map, merchant) => {
        map[merchant.id] = merchant
        return map
      }, {})
    },
    productMap(state) {
      return state.products.reduce((map, product) => {
        map[product.id] = product
        return map
      }, {})
    },
    hotProducts(state) {
      return [...state.products]
        .sort((a, b) => (b.sales || 0) - (a.sales || 0))
        .slice(0, 12)
    }
  },
  actions: {
    async fetchMerchants(force = false) {
      if (this.merchantsLoaded && !force) {
        return this.merchants
      }
      const merchants = await getMerchants()
      this.merchants = Array.isArray(merchants) ? merchants : []
      this.merchantsLoaded = true
      return this.merchants
    },
    async fetchAllProducts(force = false) {
      if (this.productsLoaded && !force) {
        return this.products
      }
      const products = await getProducts()
      this.products = Array.isArray(products) ? products : []
      this.productsLoaded = true
      return this.products
    },
    async fetchMerchantById(id) {
      const merchantId = Number(id)
      const cached = this.merchants.find((merchant) => merchant.id === merchantId)
      if (cached) {
        return cached
      }
      const merchant = await getMerchant(merchantId)
      if (merchant) {
        upsertById(this.merchants, merchant)
      }
      return merchant
    },
    async fetchProductById(id) {
      const productId = Number(id)
      const cached = this.products.find((product) => product.id === productId)
      if (cached) {
        return cached
      }
      const product = await getProduct(productId)
      if (product) {
        upsertById(this.products, product)
      }
      return product
    }
  }
})
