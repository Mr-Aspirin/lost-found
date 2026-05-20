<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AppHeader from '@/components/AppHeader.vue'
import { publishClue } from '@/api/clue'
import { CATEGORY_OPTIONS, CLUE_TYPE_OPTIONS } from '@/constants/options'

const router = useRouter()

const formRef = ref()
const submitting = ref(false)
const form = reactive({
  title: '',
  clueType: '',
  category: '',
  location: '',
  description: '',
  tags: ''
})

const rules = {
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { max: 128, message: '标题最长 128 位', trigger: 'blur' }
  ],
  clueType: [{ required: true, message: '请选择线索类型', trigger: 'change' }],
  category: [{ required: true, message: '请选择物品分类', trigger: 'change' }],
  location: [
    { required: true, message: '请输入地点', trigger: 'blur' },
    { max: 128, message: '地点最长 128 位', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入线索描述', trigger: 'blur' },
    { max: 2000, message: '描述最长 2000 位', trigger: 'blur' }
  ],
  tags: [{ max: 255, message: '标签最长 255 位', trigger: 'blur' }]
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }

  submitting.value = true
  try {
    const result = await publishClue(form)
    ElMessage.success('线索提交成功，已进入审核流程')
    router.push(`/clues/${result.id}`)
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="page-shell">
    <div class="page-container">
      <AppHeader />

      <section class="publish-layout">
        <div class="glass-panel stack-panel">
          <h2 class="section-title publish-title">发布线索</h2>

          <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="publish-grid">
            <el-form-item label="线索标题" prop="title">
              <el-input v-model="form.title" placeholder="例如：图书馆三楼捡到一张校园卡" />
            </el-form-item>
            <el-form-item label="线索类型" prop="clueType">
              <el-select v-model="form.clueType" placeholder="请选择线索类型">
                <el-option
                  v-for="item in CLUE_TYPE_OPTIONS"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="物品分类" prop="category">
              <el-select v-model="form.category" placeholder="请选择分类">
                <el-option v-for="item in CATEGORY_OPTIONS" :key="item" :label="item" :value="item" />
              </el-select>
            </el-form-item>
            <el-form-item label="发生地点" prop="location">
              <el-input v-model="form.location" placeholder="例如：图书馆三楼自习区" />
            </el-form-item>
            <el-form-item label="标签" prop="tags" class="full-span">
              <el-input
                v-model="form.tags"
                placeholder="可用英文逗号分隔，例如：校园卡,蓝色卡套,周二晚上"
              />
            </el-form-item>
            <el-form-item label="详细描述" prop="description" class="full-span">
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="8"
                placeholder="尽量写清时间、位置、外观特征以及你掌握的其他信息。"
              />
            </el-form-item>
          </el-form>

          <div class="action-stack">
            <el-button type="primary" :loading="submitting" @click="handleSubmit">提交审核</el-button>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.publish-layout {
  display: block;
}

.publish-title {
  margin-bottom: 14px;
}

.publish-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 18px;
  margin-top: 18px;
}

.full-span {
  grid-column: 1 / -1;
}

@media (max-width: 1024px) {
  .publish-layout {
    display: block;
  }
}
@media (max-width: 720px) {
  .publish-grid {
    grid-template-columns: 1fr;
  }
}
</style>
