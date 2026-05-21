<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'
import { fetchNotifications, markAllNotificationsRead, markNotificationRead } from '@/api/notification'
import { formatDateTime, getNotificationTypeLabel } from '@/utils/format'

const router = useRouter()

const loading = ref(false)
const pager = reactive({
  page: 1,
  size: 10,
  total: 0,
  records: []
})

async function loadNotifications() {
  loading.value = true
  try {
    Object.assign(pager, await fetchNotifications({ page: pager.page, size: pager.size }))
  } finally {
    loading.value = false
  }
}

async function handleRead(row) {
  await markNotificationRead(row.id)
  ElMessage.success('通知已标记为已读')
  loadNotifications()
}

async function handleReadAll() {
  const result = await markAllNotificationsRead()
  ElMessage.success(`已批量处理 ${result.unreadCount} 条通知`)
  loadNotifications()
}

function handlePageChange(page) {
  pager.page = page
  loadNotifications()
}

onMounted(loadNotifications)
</script>

<template>
  <div class="page-shell">
    <div class="page-container">
      <AppHeader />

      <section class="glass-panel stack-panel">
        <div class="toolbar-row">
          <div>
            <h2 class="section-title">我的站内消息</h2>
          </div>
          <div class="action-stack">
            <el-button type="primary" @click="handleReadAll">全部已读</el-button>
          </div>
        </div>

        <div class="notice-stack" v-loading="loading">
          <article
            v-for="item in pager.records"
            :key="item.id"
            class="notice-card soft-card"
            :class="{ unread: !item.read }"
          >
            <div class="notice-top">
              <div>
                <el-tag :type="item.read ? 'info' : 'primary'" effect="light">
                  {{ getNotificationTypeLabel(item.type) }}
                </el-tag>
                <h3>{{ item.title }}</h3>
              </div>
              <span class="notice-time">{{ formatDateTime(item.createdAt) }}</span>
            </div>

            <p class="notice-content">{{ item.content }}</p>

            <div class="notice-actions">
              <span class="notice-read-state">{{ item.read ? '已读' : '未读' }}</span>
              <div class="action-stack">
                <el-button v-if="item.relatedClueId" link type="primary" @click="router.push(`/clues/${item.relatedClueId}`)">
                  查看线索
                </el-button>
                <el-button v-if="!item.read" link @click="handleRead(item)">标记已读</el-button>
              </div>
            </div>
          </article>

          <div v-if="!pager.records.length && !loading" class="empty-state">当前没有通知记录，新的审核或匹配结果会自动出现在这里。</div>
        </div>

        <div class="pagination-wrap">
          <el-pagination
            background
            layout="prev, pager, next"
            :current-page="pager.page"
            :page-size="pager.size"
            :total="pager.total"
            @current-change="handlePageChange"
          />
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.notice-stack {
  display: grid;
  gap: 14px;
  margin-top: 8px;
}

.notice-card {
  padding: 18px;
}

.notice-card.unread {
  background: var(--lf-primary-soft);
  border-color: #f3d3b3;
  box-shadow: inset 3px 0 0 var(--lf-primary);
}

.notice-top,
.notice-actions {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: center;
}

.notice-top h3 {
  margin: 10px 0 0;
  font-family: var(--lf-font-title);
  font-size: var(--lf-card-title-size);
  line-height: 1.4;
}

.notice-time,
.notice-read-state {
  color: var(--lf-muted);
  font-size: var(--lf-meta-size);
}

.notice-content {
  margin: 14px 0;
  color: var(--lf-text);
  font-size: var(--lf-body-size);
  line-height: var(--lf-line-body);
}

@media (max-width: 640px) {
  .notice-top,
  .notice-actions {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
