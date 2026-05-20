<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'
import { fetchClueDetail, likeClue, updateClueStatus } from '@/api/clue'
import { useUserStore } from '@/stores/user'
import { formatDateTime, getClueTypeLabel, getStatusClass, getStatusLabel } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const detail = ref(null)

const canResolve = computed(
  () =>
    userStore.isLoggedIn &&
    detail.value &&
    detail.value.userId === userStore.currentUser?.id &&
    detail.value.status === 'PUBLISHED'
)

const tagList = computed(() =>
  String(detail.value?.tags || '')
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean)
)

async function loadDetail() {
  loading.value = true
  try {
    detail.value = await fetchClueDetail(route.params.id)
  } finally {
    loading.value = false
  }
}

async function handleLike() {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }

  detail.value = await likeClue(detail.value.id)
  ElMessage.success('感谢你的反馈，这条线索热度已更新')
}

async function handleResolve() {
  await ElMessageBox.confirm('确认将这条线索标记为“已找回”吗？', '标记已找回', {
    type: 'warning',
    confirmButtonText: '确认',
    cancelButtonText: '取消'
  }).catch(() => false)

  detail.value = await updateClueStatus(detail.value.id, { status: 'RESOLVED' })
  ElMessage.success('线索已标记为已找回')
}

onMounted(loadDetail)
</script>

<template>
  <div class="page-shell">
    <div class="page-container">
      <AppHeader />

      <section class="detail-layout">
        <div class="detail-main glass-panel stack-panel">
          <el-skeleton :loading="loading" animated :rows="10">
            <template #default>
              <template v-if="detail">
                <div class="detail-head">
                  <div class="detail-copy">
                    <div class="detail-pill-row">
                      <span class="status-pill" :class="getStatusClass(detail.status)">
                        {{ getStatusLabel(detail.status) }}
                      </span>
                      <span class="detail-type">{{ getClueTypeLabel(detail.clueType) }}</span>
                    </div>
                    <h1 class="page-title detail-title">{{ detail.title }}</h1>
                    <div class="detail-meta-grid detail-head-meta">
                      <div class="meta-item">
                        <div class="stats-label">发布者</div>
                        <div class="detail-field">{{ detail.userNickname || ('#' + detail.userId) }}</div>
                      </div>
                      <div class="meta-item">
                        <div class="stats-label">分类</div>
                        <div class="detail-field">{{ detail.category }}</div>
                      </div>
                      <div class="meta-item">
                        <div class="stats-label">地点</div>
                        <div class="detail-field">{{ detail.location }}</div>
                      </div>
                    </div>
                  </div>
                  <div class="action-stack detail-actions">
                    <el-button type="primary" @click="handleLike">点赞支持</el-button>
                    <el-button v-if="canResolve" type="success" plain @click="handleResolve">标记已找回</el-button>
                  </div>
                </div>

                <div class="soft-divider" />

                <section class="detail-section">
                  <h2 class="section-title">线索描述</h2>
                  <p class="detail-desc">{{ detail.description }}</p>
                </section>

                <div v-if="tagList.length" class="detail-section">
                  <h2 class="section-title">标签</h2>
                  <div class="tag-row">
                    <span v-for="tag in tagList" :key="tag" class="tag-chip"># {{ tag }}</span>
                  </div>
                </div>

                <div class="soft-divider" />

                <div class="detail-meta-grid">
                  <div class="meta-item">
                    <div class="stats-label">创建时间</div>
                    <div class="detail-field">{{ formatDateTime(detail.createdAt) }}</div>
                  </div>
                  <div class="meta-item">
                    <div class="stats-label">最后更新时间</div>
                    <div class="detail-field">{{ formatDateTime(detail.updatedAt) }}</div>
                  </div>
                  <div class="meta-item">
                    <div class="stats-label">互动情况</div>
                    <div class="detail-field">{{ detail.likeCount || 0 }} 赞</div>
                  </div>
                </div>
              </template>
            </template>
          </el-skeleton>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.detail-layout {
  display: block;
}

.detail-main {
  padding: 28px;
}

.detail-head {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  justify-content: space-between;
  align-items: flex-start;
}

.detail-copy {
  flex: 1;
  min-width: 0;
}

.detail-pill-row {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.detail-type {
  color: var(--lf-primary-deep);
  font-weight: 600;
  font-size: var(--lf-meta-size);
  letter-spacing: 0.02em;
}

.detail-title {
  margin-top: 14px;
}

.detail-head-meta {
  margin-top: 24px;
}

.detail-actions {
  align-self: flex-start;
}

.detail-section + .detail-section {
  margin-top: 22px;
}

.detail-desc {
  margin: 16px 0 0;
  font-size: var(--lf-body-size);
  line-height: 1.85;
  color: var(--lf-text);
  white-space: pre-wrap;
  max-width: 980px;
}

.detail-meta-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px 20px;
  margin-top: 24px;
}

.meta-item {
  min-width: 0;
  padding-top: 2px;
}

.detail-field {
  margin-top: 10px;
  font-size: var(--lf-body-size);
  line-height: var(--lf-line-body);
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 16px;
}

.tag-chip {
  display: inline-flex;
  padding: 7px 12px;
  border-radius: 999px;
  background: #f0fdfa;
  color: var(--lf-accent);
  font-size: var(--lf-meta-size);
}

@media (max-width: 640px) {
  .detail-main {
    padding: 22px;
  }

  .detail-title {
    font-size: 1.9rem;
  }

  .detail-meta-grid {
    grid-template-columns: 1fr;
  }
}
</style>
