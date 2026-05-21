<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'
import { createSubscription, deleteSubscription, fetchMySubscriptions, fetchSubscriptionMatches } from '@/api/subscription'
import { CATEGORY_OPTIONS } from '@/constants/options'
import { formatDateTime, getClueTypeLabel, getMatchedFieldsLabel } from '@/utils/format'

const creating = ref(false)
const loadingSubscriptions = ref(false)
const loadingMatches = ref(false)

const formRef = ref()
const form = reactive({
  keyword: '',
  location: '',
  category: ''
})

const subscriptionPager = reactive({
  page: 1,
  size: 10,
  total: 0,
  records: []
})

const matchPager = reactive({
  page: 1,
  size: 10,
  total: 0,
  records: []
})

const rules = {
  keyword: [{ max: 128, message: '关键词最长 128 位', trigger: 'blur' }],
  location: [{ max: 128, message: '地点最长 128 位', trigger: 'blur' }],
  category: [{ max: 64, message: '分类最长 64 位', trigger: 'change' }]
}

async function loadSubscriptions() {
  loadingSubscriptions.value = true
  try {
    Object.assign(
      subscriptionPager,
      await fetchMySubscriptions({ page: subscriptionPager.page, size: subscriptionPager.size })
    )
  } finally {
    loadingSubscriptions.value = false
  }
}

async function loadMatches() {
  loadingMatches.value = true
  try {
    Object.assign(matchPager, await fetchSubscriptionMatches({ page: matchPager.page, size: matchPager.size }))
  } finally {
    loadingMatches.value = false
  }
}

async function handleCreate() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  if (!form.keyword && !form.location && !form.category) {
    ElMessage.warning('关键词、地点、分类至少填写一项')
    return
  }

  creating.value = true
  try {
    await createSubscription(form)
    ElMessage.success('订阅创建成功')
    form.keyword = ''
    form.location = ''
    form.category = ''
    loadSubscriptions()
  } finally {
    creating.value = false
  }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('删除后将不再收到该条件的匹配提醒，是否继续？', '删除订阅', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }

  await deleteSubscription(id)
  ElMessage.success('订阅已删除')
  loadSubscriptions()
}

function handleSubscriptionPageChange(page) {
  subscriptionPager.page = page
  loadSubscriptions()
}

function handleMatchPageChange(page) {
  matchPager.page = page
  loadMatches()
}

onMounted(() => {
  loadSubscriptions()
  loadMatches()
})
</script>

<template>
  <div class="page-shell">
    <div class="page-container">
      <AppHeader />

      <section class="subscription-layout">
        <div class="glass-panel stack-panel">
          <h2 class="section-title subscription-title">新增订阅</h2>

          <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="form-grid">
            <el-form-item label="关键词" prop="keyword">
              <el-input v-model="form.keyword" placeholder="例如：校园卡、AirPods、教材" />
            </el-form-item>
            <el-form-item label="地点" prop="location">
              <el-input v-model="form.location" placeholder="例如：图书馆、食堂、宿舍楼" />
            </el-form-item>
            <el-form-item label="分类" prop="category">
              <el-select v-model="form.category" clearable placeholder="可选分类">
                <el-option v-for="item in CATEGORY_OPTIONS" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
          </el-form>

          <div class="action-stack">
            <el-button type="primary" :loading="creating" @click="handleCreate">新增订阅</el-button>
          </div>
        </div>

        <div class="glass-panel stack-panel">
          <div class="toolbar-row">
            <div>
              <h2 class="section-title">订阅列表</h2>
            </div>
            <div class="toolbar-meta">{{ subscriptionPager.total }} 条</div>
          </div>

          <el-table :data="subscriptionPager.records" v-loading="loadingSubscriptions" empty-text="还没有订阅记录">
            <el-table-column prop="keyword" label="关键词" min-width="140" />
            <el-table-column prop="location" label="地点" min-width="140" />
            <el-table-column prop="category" label="分类" min-width="120" />
            <el-table-column label="创建时间" min-width="180">
              <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrap">
            <el-pagination
              background
              layout="prev, pager, next"
              :current-page="subscriptionPager.page"
              :page-size="subscriptionPager.size"
              :total="subscriptionPager.total"
              @current-change="handleSubscriptionPageChange"
            />
          </div>
        </div>

        <div class="glass-panel stack-panel full-width">
          <div class="toolbar-row">
            <div>
              <h2 class="section-title">匹配记录</h2>
            </div>
            <div class="toolbar-meta">{{ matchPager.total }} 条</div>
          </div>

          <el-table :data="matchPager.records" v-loading="loadingMatches" empty-text="暂时还没有新的匹配线索">
            <el-table-column prop="clueTitle" label="线索标题" min-width="220" />
            <el-table-column label="类型" width="120">
              <template #default="{ row }">{{ getClueTypeLabel(row.clueType) }}</template>
            </el-table-column>
            <el-table-column prop="location" label="地点" min-width="140" />
            <el-table-column prop="category" label="分类" min-width="120" />
            <el-table-column label="命中字段" min-width="140">
              <template #default="{ row }">{{ getMatchedFieldsLabel(row.matchedFields) }}</template>
            </el-table-column>
            <el-table-column label="匹配时间" min-width="180">
              <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrap">
            <el-pagination
              background
              layout="prev, pager, next"
              :current-page="matchPager.page"
              :page-size="matchPager.size"
              :total="matchPager.total"
              @current-change="handleMatchPageChange"
            />
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.subscription-layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 18px;
}

.full-width {
  grid-column: 1 / -1;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 0 14px;
  margin-top: 16px;
}

.subscription-title {
  margin-bottom: 14px;
}

.subscription-layout .action-stack {
  justify-content: flex-end;
}

@media (max-width: 720px) {
  .form-grid {
    grid-template-columns: 1fr;
  }

  .subscription-layout .action-stack {
    justify-content: flex-start;
  }
}
</style>
