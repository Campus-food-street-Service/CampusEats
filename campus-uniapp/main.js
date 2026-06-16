import { createSSRApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import { setupRouteGuard } from './utils/guard.js'

export function createApp() {
  const app = createSSRApp(App)
  app.use(createPinia())

  setupRouteGuard()

  return {
    app
  }
}
