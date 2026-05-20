<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const navItems = computed(() => {
  const baseItems = [
    { label: '线索墙', path: '/' },
    { label: '发布线索', path: '/publish', auth: true },
    { label: '我的订阅', path: '/subscriptions', auth: true },
    { label: '消息', path: '/notifications', auth: true },
    { label: '我的', path: '/profile', auth: true }
  ]

  if (userStore.isAdmin) {
    baseItems.push({ label: '审核', path: '/admin/audits', auth: true })
  }

  return baseItems.filter((item) => !item.auth || userStore.isLoggedIn)
})

function isActive(path) {
  return route.path === path || (path !== '/' && route.path.startsWith(path))
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('退出后会清空当前登录状态，是否继续？', '退出登录', {
      confirmButtonText: '退出',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }

  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<template>
  <header class="app-header">
    <div class="brand-block">
      <div>
        <div class="brand-title">校园失物线索墙</div>
      </div>
    </div>

    <nav class="nav-links">
      <router-link
        v-for="item in navItems"
        :key="item.path"
        :to="item.path"
        class="nav-link"
        :class="{ active: isActive(item.path) }"
      >
        <span>{{ item.label }}</span>
      </router-link>
    </nav>

    <div class="header-actions">
      <template v-if="userStore.isLoggedIn">
        <div class="user-chip">
          <div class="user-chip-name">{{ userStore.currentUser?.nickname || userStore.currentUser?.username }}</div>
        </div>
        <el-button plain @click="handleLogout">退出</el-button>
      </template>
      <template v-else>
        <el-button plain @click="router.push('/login')">登录</el-button>
        <el-button type="primary" @click="router.push('/register')">注册</el-button>
      </template>
    </div>
  </header>
</template>

<style scoped>
.app-header {
  display: grid;
  grid-template-columns: auto 1fr auto;
  gap: 12px;
  align-items: center;
  padding: 6px 0 14px;
  margin-bottom: 20px;
  border-bottom: 1px solid rgba(229, 231, 235, 0.7);
}

.brand-block {
  display: flex;
  align-items: center;
  gap: 8px;
}

.brand-title {
  font-family: var(--lf-font-title);
  font-size: 1.15rem;
  font-weight: 700;
}

.nav-links {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.nav-link {
  display: inline-flex;
  align-items: center;
  padding: 6px 8px;
  border-radius: 999px;
  color: var(--lf-muted);
  font-size: var(--lf-body-size);
  transition: color 0.2s ease;
}

.nav-link.active,
.nav-link:hover {
  color: var(--lf-primary-deep);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  justify-self: end;
}

.user-chip {
  padding: 4px 0;
}

.user-chip-name {
  font-family: var(--lf-font-title);
  font-size: var(--lf-body-size);
  font-weight: 600;
}

@media (max-width: 1040px) {
  .app-header {
    grid-template-columns: 1fr;
  }

  .nav-links {
    justify-content: flex-start;
  }

  .header-actions {
    justify-self: start;
  }
}
</style>
