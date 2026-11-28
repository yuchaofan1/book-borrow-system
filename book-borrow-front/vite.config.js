import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vite'

// 本地默认代理到 8080；可用 VITE_PROXY_TARGET 临时指到其他端口
const target = process.env.VITE_PROXY_TARGET || 'http://localhost:8080'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target,
        changeOrigin: true,
        rewrite: path => path.replace(/^\/api/, '')
      }
    }
  },
  preview: {
    port: 4173,
    proxy: {
      '/api': {
        target,
        changeOrigin: true,
        rewrite: path => path.replace(/^\/api/, '')
      }
    }
  }
})
