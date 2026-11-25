/**
 * 用户状态管理 (Pinia Store)
 * 管理登录状态、用户信息、菜单权限
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, getUserInfo as getUserInfoApi, getMenus } from '../api/auth'
import { setToken, setUserInfo, getToken, getUserInfo as getLocalUser, clearAuth } from '../utils/auth'
import router from '../router'
import Layout from '../layout/Layout.vue'

// 前端组件映射表 - 将后端返回的组件路径映射为实际的Vue组件
const modules = import.meta.glob('../views/**/*.vue')

/**
 * 根据组件路径字符串加载真实的Vue组件
 */
function loadComponent(component) {
  const path = `../views/${component}.vue`
  return modules[path]
}

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(getToken() || '')
  const userInfo = ref(getLocalUser() || {})
  const menuList = ref([])         // 菜单列表（树形）
  const routesAdded = ref(false)   // 动态路由是否已添加

  /**
   * 登录操作
   */
  async function loginAction(username, password) {
    const res = await loginApi({ username, password })
    const { token: tk, user } = res.data
    token.value = tk
    userInfo.value = user
    setToken(tk)
    setUserInfo(user)
    // 登录成功后加载菜单
    await loadMenus()
  }

  /**
   * 加载用户菜单并生成动态路由
   */
  async function loadMenus() {
    const res = await getMenus()
    const menus = res.data || []
    menuList.value = menus
    // 生成并注册动态路由
    generateRoutes(menus)
    routesAdded.value = true
  }

  /**
   * 将菜单数据转换为Vue Router路由并动态添加
   */
  function generateRoutes(menus) {
    menus.forEach(menu => {
      if (menu.children && menu.children.length > 0) {
        // 目录菜单 - 有子菜单
        const route = {
          path: menu.path,
          component: Layout,
          meta: { title: menu.menuName, icon: menu.icon },
          children: menu.children.map(child => ({
            path: child.path,
            name: `${menu.path}_${child.path}`.replace(/\//g, '_'),
            component: loadComponent(child.component),
            meta: { title: child.menuName, icon: child.icon }
          }))
        }
        router.addRoute(route)
      } else if (menu.component) {
        // 单独菜单（如工作台、消息中心）
        const route = {
          path: menu.path,
          component: Layout,
          children: [{
            path: '',
            name: menu.path.replace(/\//g, '_'),
            component: loadComponent(menu.component),
            meta: { title: menu.menuName, icon: menu.icon }
          }]
        }
        router.addRoute(route)
      }
    })

    // 添加隐藏路由（不在菜单中显示但需要访问）
    router.addRoute({
      path: '/project/detail/:id',
      component: Layout,
      children: [{
        path: '',
        name: 'ProjectDetail',
        component: () => import('../views/project/ProjectDetail.vue'),
        meta: { title: '项目详情' }
      }]
    })
    router.addRoute({
      path: '/project/stage/:projectId',
      component: Layout,
      children: [{
        path: '',
        name: 'StageManage',
        component: () => import('../views/project/StageManage.vue'),
        meta: { title: '阶段管理' }
      }]
    })
    router.addRoute({
      path: '/profile',
      component: Layout,
      children: [{
        path: '',
        name: 'Profile',
        component: () => import('../views/profile/Profile.vue'),
        meta: { title: '个人中心' }
      }]
    })
  }

  /**
   * 刷新用户信息
   */
  async function refreshUserInfo() {
    const res = await getUserInfoApi()
    userInfo.value = res.data
    setUserInfo(res.data)
  }

  /**
   * 退出登录
   */
  function logout() {
    token.value = ''
    userInfo.value = {}
    menuList.value = []
    routesAdded.value = false
    clearAuth()
    // 重置路由（刷新页面以清除动态路由）
    window.location.href = '/login'
  }

  return {
    token, userInfo, menuList, routesAdded,
    loginAction, loadMenus, refreshUserInfo, logout
  }
})
