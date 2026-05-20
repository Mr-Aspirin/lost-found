<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const submitting = ref(false)
const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 64, message: '用户名长度为 3 到 64 位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度为 6 到 32 位', trigger: 'blur' }
  ]
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  submitting.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    router.push(route.query.redirect || '/')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-card glass-panel">
      <div class="card-head">
        <h2>欢迎回来</h2>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-button type="primary" :loading="submitting" class="submit-btn" @click="handleSubmit">
          登录
        </el-button>
      </el-form>

      <div class="auth-switch">
        还没有账号？
        <router-link to="/register">去注册</router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 20px;
  background: var(--lf-bg);
}

.auth-card {
  width: min(460px, 100%);
  padding: 34px 28px 28px;
}

.card-head h2 {
  margin: 0;
  font-family: var(--lf-font-title);
  font-size: var(--lf-page-title-size);
  font-weight: 700;
  line-height: 1.2;
}

.submit-btn {
  width: 100%;
  margin-top: 12px;
}

.auth-switch {
  margin-top: 22px;
  color: var(--lf-muted);
}

.auth-switch a {
  color: var(--lf-primary);
  font-weight: 600;
}

@media (max-width: 980px) {
  .auth-card {
    padding: 28px 22px 22px;
  }
}
</style>
