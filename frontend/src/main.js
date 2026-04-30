import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import { pinia } from './stores'
import { useRecommendationStore } from './stores/recommendation'
import 'element-plus/dist/index.css'
import './assets/main.css'

const app = createApp(App)

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(pinia)
app.use(router)
app.use(ElementPlus)

const recommendationStore = useRecommendationStore(pinia)
recommendationStore.ensureAvailableStrategiesLoaded().finally(() => {
  app.mount('#app')
})
