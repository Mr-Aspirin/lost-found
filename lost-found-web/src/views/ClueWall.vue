<script setup>
import { onMounted, reactive, ref } from 'vue'
import AppHeader from '@/components/AppHeader.vue'
import SearchBar from '@/components/SearchBar.vue'
import ClueCard from '@/components/ClueCard.vue'
import { fetchClues, searchClues } from '@/api/clue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const loading = ref(false)
const pager = reactive({
  page: 1,
  size: 9,
  total: 0,
  totalPages: 0,
  records: []
})

const filters = reactive({
  keyword: '',
  location: '',
  category: '',
  clueType: ''
})

async function loadData() {
  loading.value = true
  try {
    const api = filters.keyword ? searchClues : fetchClues
    const data = await api({
      page: pager.page,
      size: pager.size,
      keyword: filters.keyword || undefined,
      location: filters.location || undefined,
      category: filters.category || undefined,
      clueType: filters.clueType || undefined
    })
    Object.assign(pager, data)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pager.page = 1
  loadData()
}

function handleReset() {
  pager.page = 1
  loadData()
}

function handlePageChange(page) {
  pager.page = page
  loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="page-shell">
    <div class="page-container">
      <AppHeader />

      <SearchBar v-model="filters" :loading="loading" @search="handleSearch" @reset="handleReset" />

      <section class="list-section glass-panel">
        <div class="toolbar-row">
          <div>
            <h2 class="section-title">线索墙</h2>
          </div>
        </div>

        <el-skeleton :rows="8" animated :loading="loading">
          <template #default>
            <div v-if="pager.records.length" class="clue-grid">
              <ClueCard v-for="clue in pager.records" :key="clue.id" :clue="clue" />
            </div>
            <div v-else class="empty-state">当前没有符合条件的线索，换个关键词试试，或者自己先发一条。</div>
          </template>
        </el-skeleton>

        <div class="pagination-wrap">
          <el-pagination background layout="prev, pager, next" :current-page="pager.page" :page-size="pager.size" :total="pager.total" @current-change="handlePageChange" />
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.list-section {
  padding: 0;
  border: 0;
  box-shadow: none;
  background: transparent;
}

.clue-grid {
  display: grid;
  gap: 16px;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  margin-top: 18px;
}

.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

@media (max-width: 1040px) {
  .clue-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
@media (max-width: 680px) {
  .clue-grid {
    grid-template-columns: 1fr;
  }
}
</style>
