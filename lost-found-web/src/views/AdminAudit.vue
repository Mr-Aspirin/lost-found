<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'
import { approveAudit, fetchAuditRecords, fetchPendingAudits, rejectAudit } from '@/api/audit'
import { AUDIT_STATUS_OPTIONS } from '@/constants/options'
import { formatDateTime, getClueTypeLabel, getStatusClass, getStatusLabel } from '@/utils/format'

const loadingPending = ref(false)
const loadingHistory = ref(false)

const pendingPager = reactive({
  page: 1,
  size: 10,
  total: 0,
  records: []
})

const historyPager = reactive({
  page: 1,
  size: 10,
  total: 0,
  records: []
})

const historyFilter = reactive({
  status: ''
})

async function loadPending() {
  loadingPending.value = true
  try {
    Object.assign(pendingPager, await fetchPendingAudits({ page: pendingPager.page, size: pendingPager.size }))
  } finally {
    loadingPending.value = false
  }
}

async function loadHistory() {
  loadingHistory.value = true
  try {
    Object.assign(
      historyPager,
      await fetchAuditRecords({
        page: historyPager.page,
        size: historyPager.size,
        status: historyFilter.status || undefined
      })
    )
  } finally {
    loadingHistory.value = false
  }
}

function handlePendingPageChange(page) {
  pendingPager.page = page
  loadPending()
}

function handleHistoryPageChange(page) {
  historyPager.page = page
  loadHistory()
}

async function handleApprove(row) {
  const { value } = await ElMessageBox.prompt('可选填写通过备注，便于留档。', '审核通过', {
    inputPlaceholder: '例如：信息完整，审核通过',
    confirmButtonText: '通过',
    cancelButtonText: '取消'
  }).catch(() => ({ value: null }))

  if (value === null) {
    return
  }

  await approveAudit(row.clueId, { reason: value?.trim() || undefined })
  ElMessage.success('已审核通过')
  loadPending()
  loadHistory()
}

async function handleReject(row) {
  const { value } = await ElMessageBox.prompt('请填写驳回原因，这会同步写入审核记录并通知用户。', '审核驳回', {
    inputPlaceholder: '例如：描述不清晰或含敏感内容',
    confirmButtonText: '驳回',
    cancelButtonText: '取消',
    inputValidator: (input) => Boolean(input && input.trim()) || '驳回原因不能为空'
  }).catch(() => ({ value: null }))

  if (!value) {
    return
  }

  await rejectAudit(row.clueId, { reason: value.trim() })
  ElMessage.success('已驳回该线索')
  loadPending()
  loadHistory()
}

onMounted(() => {
  loadPending()
  loadHistory()
})
</script>

<template>
  <div class="page-shell">
    <div class="page-container">
      <AppHeader />

      <section class="glass-panel stack-panel">
        <div class="toolbar-row">
          <div>
            <h2 class="section-title">待审核线索</h2>
          </div>
          <el-button plain @click="loadPending">刷新待审核</el-button>
        </div>

        <el-table :data="pendingPager.records" v-loading="loadingPending" empty-text="当前没有待审核线索">
          <el-table-column prop="title" label="标题" min-width="220" />
          <el-table-column label="类型" width="120">
            <template #default="{ row }">{{ getClueTypeLabel(row.clueType) }}</template>
          </el-table-column>
          <el-table-column prop="location" label="地点" min-width="140" />
          <el-table-column prop="category" label="分类" min-width="120" />
          <el-table-column prop="sensitiveHitWords" label="敏感词命中" min-width="140" />
          <el-table-column label="提交时间" min-width="180">
            <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <div class="audit-actions">
                <el-button link type="success" @click="handleApprove(row)">通过</el-button>
                <el-button link type="danger" @click="handleReject(row)">驳回</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrap">
          <el-pagination
            background
            layout="prev, pager, next"
            :current-page="pendingPager.page"
            :page-size="pendingPager.size"
            :total="pendingPager.total"
            @current-change="handlePendingPageChange"
          />
        </div>
      </section>

      <section class="glass-panel stack-panel">
        <div class="toolbar-row">
          <div>
            <h2 class="section-title">审核记录</h2>
          </div>
          <div class="action-stack">
            <el-select v-model="historyFilter.status" clearable placeholder="筛选状态" style="width: 180px">
              <el-option
                v-for="item in AUDIT_STATUS_OPTIONS"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
            <el-button plain @click="loadHistory">查询记录</el-button>
          </div>
        </div>

        <el-table :data="historyPager.records" v-loading="loadingHistory" empty-text="暂无审核记录">
          <el-table-column prop="title" label="标题" min-width="220" />
          <el-table-column label="当前状态" width="120">
            <template #default="{ row }">
              <span class="status-pill" :class="getStatusClass(row.currentStatus)">
                {{ getStatusLabel(row.currentStatus) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="审核结果" width="120">
            <template #default="{ row }">
              <span class="status-pill" :class="getStatusClass(row.auditStatus)">
                {{ getStatusLabel(row.auditStatus) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="auditReason" label="审核原因" min-width="220" />
          <el-table-column label="审核时间" min-width="180">
            <template #default="{ row }">{{ formatDateTime(row.auditedAt) }}</template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrap">
          <el-pagination
            background
            layout="prev, pager, next"
            :current-page="historyPager.page"
            :page-size="historyPager.size"
            :total="historyPager.total"
            @current-change="handleHistoryPageChange"
          />
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.audit-actions {
  display: flex;
  gap: 12px;
}
</style>
