<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { Location, Star } from '@element-plus/icons-vue'
import { getClueTypeLabel, getStatusClass, getStatusLabel, formatDateTime } from '@/utils/format'

const props = defineProps({
  clue: {
    type: Object,
    required: true
  }
})

const router = useRouter()

const tagList = computed(() =>
  String(props.clue.tags || '')
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean)
)

function openDetail() {
  router.push(`/clues/${props.clue.id}`)
}
</script>

<template>
  <article class="clue-card" @click="openDetail">
    <div class="clue-card-top">
      <span class="status-pill" :class="getStatusClass(clue.status)">
        {{ getStatusLabel(clue.status) }}
      </span>
      <span class="clue-type">{{ getClueTypeLabel(clue.clueType) }}</span>
    </div>

    <h3 class="clue-title">{{ clue.title }}</h3>
    <p class="clue-desc">{{ clue.description }}</p>

    <div class="clue-meta">
      <span><el-icon><Location /></el-icon>{{ clue.location }}</span>
      <span>{{ clue.category }}</span>
      <span>{{ formatDateTime(clue.createdAt) }}</span>
    </div>

    <div v-if="tagList.length" class="tag-row">
      <span v-for="tag in tagList" :key="tag" class="tag-chip"># {{ tag }}</span>
    </div>

    <div class="clue-footer">
      <span><el-icon><Star /></el-icon>{{ clue.likeCount || 0 }} 赞</span>
      <span class="detail-link">查看详情</span>
    </div>
  </article>
</template>

<style scoped>
.clue-card {
  cursor: pointer;
  padding: 18px;
  border-radius: var(--lf-radius-md);
  background: var(--lf-card);
  border: 1px solid var(--lf-border);
  box-shadow: 0 4px 14px rgba(15, 23, 42, 0.04);
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease,
    border-color 0.2s ease;
}

.clue-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.06);
  border-color: #ddd6cf;
}

.clue-card-top,
.clue-footer,
.clue-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  justify-content: space-between;
}

.clue-type {
  color: var(--lf-primary-deep);
  font-size: var(--lf-meta-size);
  font-weight: 600;
}

.clue-title {
  margin: 12px 0 8px;
  font-family: var(--lf-font-title);
  font-size: var(--lf-card-title-size);
  line-height: 1.4;
}

.clue-desc {
  margin: 0;
  color: var(--lf-muted);
  font-size: var(--lf-body-size);
  line-height: var(--lf-line-body);
  min-height: 50px;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.clue-meta {
  margin-top: 14px;
  color: var(--lf-muted);
  font-size: var(--lf-meta-size);
  justify-content: flex-start;
}

.clue-meta span,
.clue-footer span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.tag-row {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 14px;
}

.tag-chip {
  display: inline-flex;
  padding: 5px 10px;
  border-radius: 999px;
  background: #f0fdfa;
  color: var(--lf-accent);
  font-size: var(--lf-meta-size);
}

.clue-footer {
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid var(--lf-border);
  color: var(--lf-muted);
  font-size: var(--lf-meta-size);
}

.detail-link {
  margin-left: auto;
  color: var(--lf-primary);
  font-weight: 600;
}
</style>
