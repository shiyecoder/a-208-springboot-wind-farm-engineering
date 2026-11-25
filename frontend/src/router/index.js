/**
 * Vue Router 配置
 * 包含静态路由和动态路由守卫
 */
import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '../utils/auth'

// 静态路由（不需要权限就能访问）
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/login/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 - 登录鉴权和动态路由加载
router.beforeEach(async (to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title
    ? `${to.meta.title} - 风电场建设工程进度管理平台`
    : '风电场建设工程进度管理平台'

  const token = getToken()

  // 未登录状态
  if (!token) {
    if (to.path === '/login' || to.path === '/register') {
      next()
    } else {
      next('/login')
    }
    return
  }

  // 已登录访问登录页，重定向到首页
  if (to.path === '/login' || to.path === '/register') {
    next('/dashboard')
    return
  }

  // 检查是否已加载动态路由
  const { useUserStore } = await import('../store/user')
  const userStore = useUserStore()

  if (!userStore.routesAdded) {
    try {
      // 加载菜单并生成动态路由
      await userStore.loadMenus()
      // 重新导航到目标路由（此时动态路由已注册）
      next({ ...to, replace: true })
    } catch (error) {
      // 加载失败，清除登录状态
      userStore.logout()
      next('/login')
    }
  } else {
    // 权限检查：如果路由有 roles 限制，检查当前用户角色
    if (to.meta.roles && to.meta.roles.length > 0) {
      const roleKey = userStore.userInfo?.roleKey
      if (!to.meta.roles.includes(roleKey)) {
        next('/dashboard')
        return
      }
    }
    // 路由不存在（动态路由已加载但目标不在其中），跳转首页
    if (to.matched.length === 0) {
      next('/dashboard')
      return
    }
    next()
  }
})

export default router
