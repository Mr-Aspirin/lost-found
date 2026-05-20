<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'
import { fetchMyClues } from '@/api/clue'
import { updateNickname, updatePassword } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { formatDateTime, getClueTypeLabel, getStatusClass, getStatusLabel } from '@/utils/format'

const userStore = useUserStore()
const router = useRouter()

const nicknameFormRef = ref()
const passwordFormRef = ref()
const clueLoading = ref(false)
const profileDialogVisible = ref(false)
const nicknameSubmitting = ref(false)
const passwordSubmitting = ref(false)

const myCluePager = reactive({
  page: 1,
  size: 6,
  total: 0,
  records: []
})

const nicknameForm = reactive({
  nickname: ''
})

const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const roleLabel = computed(() => (userStore.isAdmin ? '管理员' : '普通用户'))

const nicknameRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 64, message: '昵称长度为 2 到 64 位', trigger: 'blur' }
  ]
}

const passwordRules = {
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度为 6 到 32 位', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度为 6 到 32 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的新密码不一致'))
          return
        }
        callback()
      },
      trigger: 'blur'
    }
  ]
}

watch(
  () => userStore.currentUser,
  (user) => {
    nicknameForm.nickname = user?.nickname || ''
  },
  { immediate: true, deep: true }
)

async function handleNicknameSubmit() {
  const valid = await nicknameFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  nicknameSubmitting.value = true
  try {
    const authPayload = await updateNickname({ nickname: nicknameForm.nickname })
    userStore.updateSession(authPayload)
    ElMessage.success('昵称已更新')
    profileDialogVisible.value = false
  } finally {
    nicknameSubmitting.value = false
  }
}

async function handlePasswordSubmit() {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  passwordSubmitting.value = true
  try {
    const authPayload = await updatePassword({
      currentPassword: passwordForm.currentPassword,
      newPassword: passwordForm.newPassword
    })
    userStore.updateSession(authPayload)
    passwordForm.currentPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    ElMessage.success('密码已更新')
    profileDialogVisible.value = false
  } finally {
    passwordSubmitting.value = false
  }
}

function openProfileDialog() {
  profileDialogVisible.value = true
}

async function loadMyClues() {
  clueLoading.value = true
  try {
    Object.assign(
      myCluePager,
      await fetchMyClues({
        page: myCluePager.page,
        size: myCluePager.size
      })
    )
  } finally {
    clueLoading.value = false
  }
}

function handleMyCluePageChange(page) {
  myCluePager.page = page
  loadMyClues()
}

onMounted(loadMyClues)
</script>

<template>
  <div class="page-shell">
    <div class="page-container">
      <AppHeader />

      <section class="profile-layout">
        <div class="glass-panel stack-panel profile-card profile-summary">
          <div class="toolbar-row profile-summary-head">
            <h2 class="section-title">个人信息</h2>
            <el-button type="primary" @click="openProfileDialog">修改个人信息</el-button>
          </div>

          <div class="profile-info-grid">
            <div class="info-item soft-card">
              <div class="info-label">用户名</div>
              <div class="info-value">{{ userStore.currentUser?.username || '-' }}</div>
            </div>
            <div class="info-item soft-card">
              <div class="info-label">昵称</div>
              <div class="info-value">{{ userStore.currentUser?.nickname || '-' }}</div>
            </div>
            <div class="info-item soft-card">
              <div class="info-label">身份</div>
              <div class="info-value">{{ roleLabel }}</div>
            </div>
          </div>

          <el-dialog
            v-model="profileDialogVisible"
            title="修改个人信息"
            width="680px"
            class="profile-dialog"
          >
            <div class="dialog-stack">
              <section class="dialog-section">
                <h3 class="section-title form-title">修改昵称</h3>
                <el-form ref="nicknameFormRef" :model="nicknameForm" :rules="nicknameRules" label-position="top">
                  <el-form-item label="昵称" prop="nickname">
                    <el-input v-model="nicknameForm.nickname" placeholder="请输入新的昵称" />
                  </el-form-item>
                  <el-button type="primary" :loading="nicknameSubmitting" @click="handleNicknameSubmit">
                    保存昵称
                  </el-button>
                </el-form>
              </section>

              <section class="dialog-section">
                <h3 class="section-title form-title">修改密码</h3>
                <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-position="top">
                  <el-form-item label="当前密码" prop="currentPassword">
                    <el-input v-model="passwordForm.currentPassword" type="password" show-password />
                  </el-form-item>
                  <el-form-item label="新密码" prop="newPassword">
                    <el-input v-model="passwordForm.newPassword" type="password" show-password />
                  </el-form-item>
                  <el-form-item label="确认新密码" prop="confirmPassword">
                    <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
                  </el-form-item>
                  <el-button type="primary" :loading="passwordSubmitting" @click="handlePasswordSubmit">
                    保存密码
                  </el-button>
                </el-form>
              </section>
            </div>
          </el-dialog>
        </div>

        <div class="glass-panel stack-panel profile-history">
          <div class="toolbar-row">
            <div>
              <h2 class="section-title">我的历史发布线索</h2>
              <p class="section-subtitle">这里保留你发过的线索记录和当前状态。</p>
            </div>
            <div class="toolbar-meta">{{ myCluePager.total }} 条</div>
          </div>

          <el-table :data="myCluePager.records" v-loading="clueLoading" empty-text="你还没有发布过线索">
            <el-table-column prop="title" label="标题" min-width="220">
              <template #default="{ row }">
                <button class="title-link" type="button" @click="router.push(`/clues/${row.id}`)">
                  {{ row.title }}
                </button>
              </template>
            </el-table-column>
            <el-table-column label="类型" width="120">
              <template #default="{ row }">{{ getClueTypeLabel(row.clueType) }}</template>
            </el-table-column>
            <el-table-column prop="location" label="地点" min-width="140" />
            <el-table-column prop="category" label="分类" min-width="120" />
            <el-table-column label="状态" width="120">
              <template #default="{ row }">
                <span class="status-pill" :class="getStatusClass(row.status)">
                  {{ getStatusLabel(row.status) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="发布时间" min-width="180">
              <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrap">
            <el-pagination
              background
              layout="prev, pager, next"
              :current-page="myCluePager.page"
              :page-size="myCluePager.size"
              :total="myCluePager.total"
              @current-change="handleMyCluePageChange"
            />
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.profile-layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 18px;
}

.profile-history {
  grid-column: 1 / -1;
}

.profile-card {
  min-height: auto;
}

.form-title {
  margin-bottom: 14px;
}

.profile-summary-head {
  margin-bottom: 12px;
}

.profile-info-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 10px;
}

.info-item {
  min-height: 0;
  padding: 12px 14px;
  background: #fafafa;
  border-color: rgba(236, 239, 243, 0.9);
}

.info-label {
  color: var(--lf-muted);
  font-size: var(--lf-meta-size);
  line-height: 1.4;
}

.info-value {
  margin-top: 8px;
  font-family: var(--lf-font-title);
  font-size: 0.98rem;
  line-height: 1.4;
}

.dialog-stack {
  display: grid;
  gap: 18px;
}

.dialog-section + .dialog-section {
  padding-top: 18px;
  border-top: 1px solid var(--lf-border);
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.title-link {
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--lf-text);
  font: inherit;
  font-family: var(--lf-font-title);
  cursor: pointer;
  text-align: left;
}

.title-link:hover {
  color: var(--lf-primary);
}

@media (max-width: 900px) {
  .profile-info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
