<template>
  <div class="worker-layout">
    <!-- 顶部导航栏 -->
    <header class="top-bar">
      <div class="top-bar-inner">
        <div class="top-left">
          <!-- Logo -->
          <div class="top-logo" @click="$router.push('/dashboard')">
            <el-icon :size="22" color="#1890ff"><Cloudy /></el-icon>
            <span class="logo-text">风电进度平台</span>
          </div>
          <!-- 水平菜单 -->
          <nav class="top-nav">
            <router-link
              v-for="item in flatMenus"
              :key="item.fullPath"
              :to="item.fullPath"
              :class="['nav-link', { active: isActive(item.fullPath) }]"
            >
              <el-icon :size="16"><component :is="item.icon || 'Document'" /></el-icon>
              <span>{{ item.label }}</span>
            </router-link>
          </nav>
        </div>
        <div class="top-right">
          <!-- 通知 -->
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99" class="notif-badge">
            <el-icon class="top-icon" @click="$router.push('/notification')"><Bell /></el-icon>
          </el-badge>
          <!-- 用户 -->
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-area">
              <el-avatar :size="30" :src="avatarUrl" class="user-avatar">
                <el-icon :size="16"><UserFilled /></el-icon>
              </el-avatar>
              <span class="user-name">{{ userStore.userInfo.realName || userStore.userInfo.username }}</span>
              <el-icon :size="12"><ArrowDown /></el-icon>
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
    </header>
    <!-- 内容区域 -->
    <main class="worker-main">
      <div class="worker-content-shell">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getUnreadCount } from '@/api/notification'
import { resolveUploadUrl } from '@/utils/file'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const unreadCount = ref(0)

const avatarUrl = computed(() => {
  const avatar = userStore.userInfo.avatar
  return resolveUploadUrl(avatar)
})

/** 菜单名称映射 - 去掉"管理"相关字眼，更友好 */
const menuRenameMap = {
  '仪表盘': '工作台',
  '首页': '工作台',
  '数据看板': '工作台',
  '任务列表': '我的任务',
  '任务看板': '任务看板',
  '进度填报': '进度填报',
  '问题列表': '问题反馈',
  '消息通知': '消息',
  '通知公告': '消息',
  '个人中心': '我的'
}

/** 展平菜单树为一维数组，去掉"管理"字样 */
const flatMenus = computed(() => {
  const items = []
  const menus = userStore.menuList || []
  for (const menu of menus) {
    if (menu.children && menu.children.length > 0) {
      for (const child of menu.children) {
        const fullPath = menu.path.endsWith('/') ? menu.path + child.path : menu.path + '/' + child.path
        items.push({
          fullPath,
          label: menuRenameMap[child.menuName] || child.menuName.replace(/管理/g, ''),
          icon: child.icon || menu.icon
        })
      }
    } else {
      items.push({
        fullPath: menu.path,
        label: menuRenameMap[menu.menuName] || menu.menuName.replace(/管理/g, ''),
        icon: menu.icon
      })
    }
  }
  return items
})

function isActive(path) {
  return route.path === path || route.path.startsWith(path + '/')
}

async function fetchUnread() {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.data || 0
  } catch {}
}

function handleCommand(cmd) {
  if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消'
    }).then(() => userStore.logout()).catch(() => {})
  }
}

onMounted(() => {
  fetchUnread()
  setInterval(fetchUnread, 60000)
})
</script>

<style scoped>
.worker-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f0f2f5;
}

/* 顶部导航栏 */
.top-bar {
  height: 64px;
  background: #fff;
  box-shadow: 0 1px 6px rgba(0,21,41,0.08);
  flex-shrink: 0;
  z-index: 100;
}

.top-bar-inner {
  width: min(1320px, calc(100vw - 40px));
  height: 100%;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.top-left {
  display: flex;
  align-items: center;
  gap: 24px;
  min-width: 0;
}

.top-logo {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  flex-shrink: 0;
}
.logo-text {
  font-size: 16px;
  font-weight: 700;
  color: #1a1a2e;
  white-space: nowrap;
}

/* 水平导航菜单 */
.top-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-wrap: wrap;
}
.nav-link {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 7px 14px;
  border-radius: 8px;
  font-size: 13px;
  color: #595959;
  text-decoration: none;
  transition: all 0.25s;
  white-space: nowrap;
  font-weight: 500;
}
.nav-link:hover {
  color: #1890ff;
  background: rgba(24,144,255,0.06);
}
.nav-link.active {
  color: #1890ff;
  background: rgba(24,144,255,0.1);
  font-weight: 600;
}

/* 右侧用户区域 */
.top-right {
  display: flex;
  align-items: center;
  gap: 20px;
}
.top-icon {
  font-size: 20px;
  color: #666;
  cursor: pointer;
  transition: color 0.2s;
}
.top-icon:hover {
  color: #1890ff;
}
.notif-badge {
  line-height: 1;
}
.user-area {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.2s;
}
.user-area:hover {
  background: #f5f5f5;
}
.user-avatar {
  background: #1890ff;
}
.user-name {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

/* 内容区域 */
.worker-main {
  flex: 1;
  overflow-y: auto;
  padding: 24px 20px 28px;
}

.worker-content-shell {
  width: min(1280px, 100%);
  margin: 0 auto;
}

:deep(.page-container),
:deep(.notification-container),
:deep(.worker-dashboard) {
  padding: 0;
}

:deep(.page-container),
:deep(.notification-container) {
  background: transparent;
  border-radius: 0;
  min-height: auto;
}

:deep(.search-card),
:deep(.table-card),
:deep(.notification-container .el-card),
:deep(.section-card),
:deep(.chart-card) {
  border-radius: 14px;
}

:deep(.search-card .el-card__body),
:deep(.table-card .el-card__body),
:deep(.notification-container .el-card__body) {
  padding: 18px 20px;
}

:deep(.search-card .el-form) {
  display: flex !important;
  flex-wrap: wrap !important;
  gap: 16px 24px !important;
  align-items: center !important;
}

:deep(.search-card .el-form-item) {
  margin-right: 0 !important;
  margin-bottom: 0 !important;
  flex: 1 1 200px; /* Let items grow but have a base width */
  max-width: 320px;
}

:deep(.search-card .el-form-item__label) {
  padding-right: 12px !important;
  color: #4b5563;
  white-space: nowrap;
}

/* Make buttons not stretch too wide */
:deep(.search-card .el-form-item:last-child) {
  flex: 0 0 auto;
}

:deep(.search-card .el-form-item__content) {
  width: 100%;
}

:deep(.search-card .el-select),
:deep(.search-card .el-input),
:deep(.search-card .el-input__wrapper) {
  width: 100%;
}

:deep(.table-toolbar) {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

:deep(.el-table) {
  border-radius: 12px;
  overflow: hidden;
}

:deep(.el-table th.el-table__cell) {
  background: #f7f9fc;
}

:deep(.el-table .cell) {
  line-height: 1.45;
}

:deep(.pagination-wrapper),
:deep(.pagination-box) {
  margin-top: 14px;
}

@media (max-width: 1200px) {
  .top-bar-inner {
    width: calc(100vw - 32px);
  }

  :deep(.search-card .el-form) {
    grid-template-columns: repeat(2, minmax(220px, 1fr));
  }
}

@media (max-width: 960px) {
  .top-bar {
    height: auto;
  }

  .top-bar-inner {
    width: calc(100vw - 24px);
    padding: 12px 0;
    flex-direction: column;
    align-items: stretch;
  }

  .top-left,
  .top-right {
    justify-content: space-between;
  }

  .top-nav {
    gap: 8px;
  }

  :deep(.search-card .el-form) {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .worker-main {
    padding: 16px 12px 20px;
  }

  .top-left {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .top-right {
    gap: 12px;
  }

  .user-name {
    display: none;
  }

  :deep(.search-card .el-form) {
    grid-template-columns: 1fr;
  }

  :deep(.search-card .el-card__body),
  :deep(.table-card .el-card__body),
  :deep(.notification-container .el-card__body) {
    padding: 14px;
  }
}
</style>
