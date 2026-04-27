import { defineStore } from 'pinia'

const STORAGE_KEY = 'meituan-recommendation-strategy'

function getStoredStrategy() {
  if (typeof window === 'undefined') {
    return 'classic'
  }
  const strategy = window.localStorage.getItem(STORAGE_KEY)
  return strategy === 'llm' ? 'llm' : 'classic'
}

export const useRecommendationStore = defineStore('recommendation', {
  state: () => ({
    currentStrategy: getStoredStrategy()
  }),
  getters: {
    strategyOptions() {
      return [
        { label: '经典推荐', value: 'classic' },
        { label: 'LLM 重排', value: 'llm' }
      ]
    },
    currentStrategyLabel(state) {
      return state.currentStrategy === 'llm' ? 'LLM 重排' : '经典推荐'
    }
  },
  actions: {
    setStrategy(strategy) {
      this.currentStrategy = strategy === 'llm' ? 'llm' : 'classic'
      if (typeof window !== 'undefined') {
        window.localStorage.setItem(STORAGE_KEY, this.currentStrategy)
      }
    }
  }
})
