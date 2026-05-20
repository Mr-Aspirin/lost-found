<script setup>
import { reactive, watch } from 'vue'
import { CATEGORY_OPTIONS, CLUE_TYPE_OPTIONS } from '@/constants/options'

const props = defineProps({
  modelValue: {
    type: Object,
    required: true
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'search', 'reset'])

const form = reactive({
  keyword: '',
  location: '',
  category: '',
  clueType: ''
})

watch(
  () => props.modelValue,
  (value) => {
    Object.assign(form, {
      keyword: value.keyword || '',
      location: value.location || '',
      category: value.category || '',
      clueType: value.clueType || ''
    })
  },
  { immediate: true, deep: true }
)

watch(
  form,
  (value) => emit('update:modelValue', { ...value }),
  { deep: true }
)

function handleReset() {
  Object.assign(form, {
    keyword: '',
    location: '',
    category: '',
    clueType: ''
  })
  emit('reset')
}
</script>

<template>
  <div class="search-bar">
    <el-form :model="form" label-position="top">
      <div class="search-grid">
        <el-form-item label="关键词">
          <el-input v-model="form.keyword" placeholder="校园卡、耳机、钥匙..." clearable />
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="form.location" placeholder="图书馆、食堂、操场..." clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.category" placeholder="全部分类" clearable>
            <el-option
              v-for="item in CATEGORY_OPTIONS"
              :key="item"
              :label="item"
              :value="item"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="线索类型">
          <el-select v-model="form.clueType" placeholder="全部类型" clearable>
            <el-option
              v-for="item in CLUE_TYPE_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
      </div>
      <div class="search-actions">
        <el-button :loading="loading" type="primary" @click="$emit('search')">搜索</el-button>
      </div>
    </el-form>
  </div>
</template>

<style scoped>
.search-bar {
  padding: 0 0 18px;
  margin-bottom: 18px;
  border-bottom: 1px solid rgba(229, 231, 235, 0.7);
}

.search-grid {
  display: grid;
  gap: 8px 12px;
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.search-actions {
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 960px) {
  .search-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .search-grid {
    grid-template-columns: 1fr;
  }

  .search-actions {
    justify-content: flex-start;
  }
}
</style>
