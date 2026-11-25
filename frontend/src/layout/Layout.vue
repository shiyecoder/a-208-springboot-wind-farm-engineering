<template>
  <!-- 施工人员使用顶部导航布局 -->
  <WorkerLayout v-if="isWorker" />
  <!-- 管理员/经理使用侧边栏布局 -->
  <el-container v-else class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <Sidebar :is-collapse="isCollapse" />
    </el-aside>
    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="layout-header">
        <Navbar :is-collapse="isCollapse" @toggle-collapse="isCollapse = !isCollapse" />
      </el-header>
      <!-- 内容区域 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import Sidebar from './Sidebar.vue'
import Navbar from './Navbar.vue'
import WorkerLayout from './WorkerLayout.vue'
import { useUserStore } from '@/store/user'

const isCollapse = ref(false)
const userStore = useUserStore()
const isWorker = computed(() => {
  const roleKey = userStore.userInfo?.roleKey
  return roleKey === 'worker'
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.layout-aside {
  background: #001529;
  transition: width 0.3s;
  overflow: hidden;
}
.layout-header {
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  padding: 0 16px;
  display: flex;
  align-items: center;
  height: 56px;
  z-index: 10;
}
.layout-main {
  background: #f0f2f5;
  padding: 16px;
  overflow-y: auto;
}
</style>
