import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

//侧边栏菜单配置（同时也用于路由角色校验）
export const menus = [
  { path: '/dashboard', title: '运营看板', icon: 'DataAnalysis', roles: ['ADMIN', 'STAFF'] },
  { path: '/order', title: '预约订餐', icon: 'Bowl', roles: ['ADMIN', 'STAFF', 'ELDER', 'FAMILY'] },
  { path: '/orders', title: '订单管理', icon: 'Tickets', roles: ['ADMIN', 'STAFF', 'ELDER', 'FAMILY', 'COURIER'] },
  { path: '/delivery', title: '配送工作台', icon: 'Van', roles: ['ADMIN', 'STAFF', 'COURIER'] },
  { path: '/elders', title: '长者档案', icon: 'User', roles: ['ADMIN', 'STAFF', 'ELDER', 'FAMILY'] },
  { path: '/packages', title: '助餐套餐', icon: 'Food', roles: ['ADMIN', 'STAFF', 'ELDER', 'FAMILY'] },
  { path: '/reviews', title: '服务评价', icon: 'ChatDotRound', roles: ['ADMIN', 'STAFF', 'ELDER', 'FAMILY', 'COURIER'] }
]

export function homePathOf(role) {
  if (['ADMIN', 'STAFF'].includes(role)) return '/dashboard'
  if (role === 'COURIER') return '/delivery'
  return '/order'
}

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/Layout.vue'),
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '运营看板', roles: ['ADMIN', 'STAFF'] }
      },
      {
        path: 'order',
        name: 'OrderCreate',
        component: () => import('@/views/OrderCreate.vue'),
        meta: { title: '预约订餐', roles: ['ADMIN', 'STAFF', 'ELDER', 'FAMILY'] }
      },
      {
        path: 'orders',
        name: 'Orders',
        component: () => import('@/views/Orders.vue'),
        meta: { title: '订单管理', roles: ['ADMIN', 'STAFF', 'ELDER', 'FAMILY', 'COURIER'] }
      },
      {
        path: 'delivery',
        name: 'Delivery',
        component: () => import('@/views/Delivery.vue'),
        meta: { title: '配送工作台', roles: ['ADMIN', 'STAFF', 'COURIER'] }
      },
      {
        path: 'elders',
        name: 'Elders',
        component: () => import('@/views/Elders.vue'),
        meta: { title: '长者档案', roles: ['ADMIN', 'STAFF', 'ELDER', 'FAMILY'] }
      },
      {
        path: 'packages',
        name: 'Packages',
        component: () => import('@/views/Packages.vue'),
        meta: { title: '助餐套餐', roles: ['ADMIN', 'STAFF', 'ELDER', 'FAMILY'] }
      },
      {
        path: 'reviews',
        name: 'Reviews',
        component: () => import('@/views/Reviews.vue'),
        meta: { title: '服务评价', roles: ['ADMIN', 'STAFF', 'ELDER', 'FAMILY', 'COURIER'] }
      }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  const store = useUserStore()

  if (to.meta.public) {
    return true
  }
  if (!store.isLogin) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  // 访问根路径时按角色导向各自首页
  if (to.path === '/') {
    return homePathOf(store.role)
  }
  const allow = to.meta.roles
  if (allow && !allow.includes(store.role)) {
    ElMessage.warning('当前账号无权访问该页面')
    return homePathOf(store.role)
  }
  document.title = to.meta.title ? `${to.meta.title} · 颐膳` : '颐膳 · 社区长者饭堂'
  return true
})

export default router
