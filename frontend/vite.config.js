import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// Vite 配置
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src') // 路径别名
    }
  },
  server: {
    port: 5175, // 前端开发服务器端口
    proxy: {
      // 代理后端API请求
      '/api': {
        target: 'http://localhost:8081',
        changeOrigin: true
      },
      // 代理上传文件访问
      '/uploads': {
        target: 'http://localhost:8081',
        changeOrigin: true
      }
    }
  }
})
