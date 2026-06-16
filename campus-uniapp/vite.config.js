import { defineConfig } from 'vite'
import uniPlugin from '@dcloudio/vite-plugin-uni'

const uni = uniPlugin.default || uniPlugin

export default defineConfig({
  plugins: [uni()],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/campus': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/merchant': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/common': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/profile': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
