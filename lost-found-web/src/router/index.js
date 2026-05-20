import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/',
    name: 'clue-wall',
    component: () => import('@/views/ClueWall.vue'),
    meta: { title: '线索墙' }
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', guestOnly: true }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', guestOnly: true }
  },
  {
    path: '/clues/:id',
    name: 'clue-detail',
    component: () => import('@/views/ClueDetail.vue'),
    meta: { title: '线索详情' }
  },
  {
    path: '/publish',
    name: 'publish',
    component: () => import('@/views/PublishClue.vue'),
    meta: { title: '发布线索', requiresAuth: true }
  },
  {
    path: '/subscriptions',
    name: 'subscriptions',
    component: () => import('@/views/Subscription.vue'),
    meta: { title: '我的订阅', requiresAuth: true }
  },
  {
    path: '/notifications',
    name: 'notifications',
    component: () => import('@/views/Notification.vue'),
    meta: { title: '消息通知', requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'profile',
    component: () => import('@/views/Profile.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/admin/audits',
    name: 'admin-audits',
    component: () => import('@/views/AdminAudit.vue'),
    meta: { title: '审核台', requiresAuth: true, requiresAdmin: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

router.beforeEach(async (to) => {
  const userStore = useUserStore()

  if (userStore.isLoggedIn && !userStore.currentUser && !userStore.loading) {
    try {
      await userStore.refreshProfile()
    } catch {
      userStore.logout()
    }
  }

  if (to.meta.guestOnly && userStore.isLoggedIn) {
    return { path: '/' }
  }

  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (to.meta.requiresAdmin && !userStore.isAdmin) {
    return { path: '/' }
  }

  document.title = `${to.meta.title || '失物线索墙'} | 失物线索墙`
  return true
})

export default router
