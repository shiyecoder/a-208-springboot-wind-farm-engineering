<template>
  <!-- 侧边栏组件 -->
  <div class="sidebar-container">
    <!-- Logo区域 -->
    <div class="sidebar-logo">
      <el-icon :size="24" color="#1890ff"><Cloudy /></el-icon>
      <span v-show="!isCollapse" class="logo-text">风电进度管理</span>
    </div>
    <!-- 菜单列表 -->
    <el-scrollbar>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        background-color="#001529"
        text-color="#ffffffa6"
        active-text-color="#fff"
        :unique-opened="true"
        router
      >
        <template v-for="menu in menuList" :key="menu.id">
          <!-- 有子菜单的目录 -->
          <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="menu.path">
            <template #title>
              <el-icon><component :is="menu.icon" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </template>
            <el-menu-item
              v-for="child in menu.children"
              :key="child.id"
              :index="menu.path + '/' + child.path"
            >
              <el-icon><component :is="child.icon" /></el-icon>
              <span>{{ child.menuName }}</span>
            </el-menu-item>
          </el-sub-menu>
          <!-- 没有子菜单的单独菜单 -->
          <el-menu-item v-else :index="menu.path">
            <el-icon><component :is="menu.icon" /></el-icon>
            <span>{{ menu.menuName }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script setup>
/**
 * 侧边栏菜单组件
 * 根据用户角色动态渲染菜单
 */
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../store/user'

const props = defineProps({
  isCollapse: Boolean
})

const route = useRoute()
const userStore = useUserStore()

// 菜单列表从Pinia获取
const menuList = computed(() => userStore.menuList)

// 当前激活的菜单项
const activeMenu = computed(() => route.path)
</script>

<style scoped>
.sidebar-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.sidebar-logo {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border-bottom: 1px solid #ffffff1a;
}
.logo-text {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
}
/* 菜单激活项高亮样式 */
:deep(.el-menu-item.is-active) {
  background-color: #1890ff !important;
}
:deep(.el-sub-menu .el-menu-item.is-active) {
  background-color: #1890ff !important;
}
:deep(.el-menu) {
  border-right: none;
}
</style>
