import { defineStore } from 'pinia'
import { getAvailableStrategies } from '@/api/recommend'

const STORAGE_KEY = 'meituan-recommendation-strategy'
const STRATEGY_LABELS = {
  classic: '经典推荐',
  llm: 'LLM 重排'
}

function getStoredStrategy() {
  if (typeof window === 'undefined') {
    return 'classic'
  }
  const strategy = window.localStorage.getItem(STORAGE_KEY)
  return strategy === 'llm' ? 'llm' : 'classic'
}

function normalizeStrategies(strategies) {
  const normalized = Array.isArray(strategies)
    ? strategies.filter((strategy) => strategy === 'classic' || strategy === 'llm')
    : []
  return normalized.length ? normalized : ['classic']
}

export const useRecommendationStore = defineStore('recommendation', {
  state: () => ({
    currentStrategy: getStoredStrategy(),
    availableStrategies: ['classic', 'llm'],
    initialized: false
  }),
  getters: {
    strategyOptions(state) {
      return state.availableStrategies.map((strategy) => ({
        label: STRATEGY_LABELS[strategy],
        value: strategy
      }))
    },
    currentStrategyLabel(state) {
      return STRATEGY_LABELS[state.currentStrategy] || STRATEGY_LABELS.classic
    }
  },
  actions: {
    async ensureAvailableStrategiesLoaded() {
      if (this.initialized) {
        return
      }
      try {
        const strategies = await getAvailableStrategies()
        this.setAvailableStrategies(strategies)
      } catch (error) {
        this.setAvailableStrategies(['classic'])
      } finally {
        this.initialized = true
      }
    },
    setAvailableStrategies(strategies) {
      const normalized = normalizeStrategies(strategies)
      this.availableStrategies = normalized
      if (!normalized.includes(this.currentStrategy)) {
        this.setStrategy(normalized[0])
      }
    },
    setStrategy(strategy) {
      const fallbackStrategy = this.availableStrategies[0] || 'classic'
      this.currentStrategy = this.availableStrategies.includes(strategy) ? strategy : fallbackStrategy
      if (typeof window !== 'undefined') {
        window.localStorage.setItem(STORAGE_KEY, this.currentStrategy)
      }
    }
  }
})
