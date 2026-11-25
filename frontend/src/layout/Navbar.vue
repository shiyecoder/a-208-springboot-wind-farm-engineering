<template>
  <!-- 顶部导航栏 -->
  <div class="navbar">
    <!-- 左侧：折叠按钮 + 面包屑 -->
    <div class="navbar-left">
      <el-icon class="collapse-btn" @click="$emit('toggleCollapse')">
        <component :is="isCollapse ? 'Expand' : 'Fold'" />
      </el-icon>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
          {{ item.meta.title }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    <!-- 右侧：通知 + 用户信息 -->
    <div class="navbar-right">
      <!-- 未读消息 -->
      <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99" class="notification-badge">
        <el-icon class="nav-icon" @click="$router.push('/notification')"><Bell /></el-icon>
      </el-badge>
      <!-- 用户下拉菜单 -->
      <el-dropdown trigger="click" @command="handleCommand">
        <div class="user-info">
          <el-avatar :size="32" :src="avatarUrl" class="user-avatar">
            <el-icon :size="18"><UserFilled /></el-icon>
          </el-avatar>
          <span class="username">{{ userStore.userInfo.realName || userStore.userInfo.username }}</span>
          <el-icon><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <el-icon><User /></el-icon>个人中心
            </el-dropdown-item>
            <el-dropdown-item command="logout" divided>
              <el-icon><SwitchButton /></el-icon>退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
/**
 * 顶部导航栏组件
 * 包含侧边栏折叠、面包屑、消息通知、用户下拉菜单
 */
import { computed, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { getUnreadCount } from '../api/notification'
import { resolveUploadUrl } from '../utils/file'
import { ElMessageBox } from 'element-plus'

defineProps({
  isCollapse: Boolean
})
defineEmits(['toggleCollapse'])

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 未读消息数量
const unreadCount = ref(0)

// 头像URL（优先显示用户上传的头像）
const avatarUrl = computed(() => {
  const avatar = userStore.userInfo.avatar
  return resolveUploadUrl(avatar)
})

// 面包屑导航
const breadcrumbs = computed(() => {
  return route.matched.filter(item => item.meta && item.meta.title)
})

// 获取未读消息计数
async function fetchUnreadCount() {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data || 0
  } catch {}
}

// 处理下拉菜单命令
function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    }).then(() => {
      userStore.logout()
    }).catch(() => {})
  }
}

onMounted(() => {
  fetchUnreadCount()
  // 每60秒刷新未读消息计数
  setInterval(fetchUnreadCount, 60000)
})
</script>

<style scoped>
.navbar {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.navbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #333;
}
.collapse-btn:hover {
  color: #1890ff;
}
.navbar-right {
  display: flex;
  align-items: center;
  gap: 20px;
}
.nav-icon {
  font-size: 20px;
  cursor: pointer;
  color: #666;
}
.nav-icon:hover {
  color: #1890ff;
}
.notification-badge {
  line-height: 1;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
}
.user-info:hover {
  background: #f5f5f5;
}
.username {
  font-size: 14px;
  color: #333;
}
.user-avatar {
  background: #1890ff;
}
</style>
