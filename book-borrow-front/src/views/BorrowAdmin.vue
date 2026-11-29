<template>
  <div class="page admin-page">
    <header class="page-head">
      <div class="page-head-copy">
        <p class="eyebrow">ADMINISTRATION · 借阅</p>
        <h1 class="page-title">借阅管理</h1>
        <p class="page-sub">查看全部借阅记录，处理逾期与代还。所有操作都会立即回补库存。</p>
      </div>
      <div class="head-actions">
        <el-tag effect="plain">共 {{ total }} 条记录</el-tag>
        <el-button @click="load">刷新记录</el-button>
      </div>
    </header>

    <section class="filter-bar">
      <el-input
        v-model="filters.userKeyword"
        class="user-filter"
        placeholder="用户 ID 或用户名"
        clearable
      />
      <el-input
        v-model.number="filters.bookId"
        class="id-filter"
        placeholder="图书 ID"
        clearable
      />
      <el-select v-model="filters.status" class="status-filter" placeholder="状态" clearable>
        <el-option label="全部" value="" />
        <el-option label="在借" value="borrowing" />
        <el-option label="已逾期" value="overdue" />
        <el-option label="已归还" value="returned" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <span class="filter-note">借阅人支持用户名或用户 ID</span>
    </section>

    <section class="table-card">
      <el-table :data="list" empty-text="没有符合条件的借阅记录">
        <el-table-column prop="id" label="记录 ID" width="76"></el-table-column>
        <el-table-column label="借阅人" width="135">
          <template #default="{ row }">{{ userName(row.userId) }}</template>
        </el-table-column>
        <el-table-column label="图书" min-width="210">
          <template #default="{ row }">
            <span class="book-title">{{ bookName(row.bookId) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="借书时间" width="150">
          <template #default="{ row }">{{ fmt(row.borrowTime) }}</template>
        </el-table-column>
        <el-table-column label="应还时间" width="150">
          <template #default="{ row }">{{ fmt(row.dueTime) }}</template>
        </el-table-column>
        <el-table-column label="归还时间" width="150">
          <template #default="{ row }">{{ fmt(row.returnTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="96">
          <template #default="{ row }">
            <el-tag :type="statusType(row)" effect="plain">{{ statusText(row) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="98">
          <template #default="{ row }">
            <el-button size="small" type="primary" :disabled="!!row.returnTime" @click="doReturn(row)">
              代还
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="total > 0" class="table-footer">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="size"
          :current-page="page"
          :hide-on-single-page="true"
          @current-change="changePage"
        />
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const list = ref([])
const users = ref([])
const books = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const appliedUserId = ref(undefined)
const filters = ref({ userKeyword: '', bookId: undefined, status: '' })

const fmt = (value) => {
  if (!value) return '—'
  const d = new Date(value)
  if (isNaN(d.getTime())) return value
  const p = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}`
}

const userName = (id) => {
  const u = users.value.find((x) => x.id === id)
  return u ? `${u.name || u.username}（${id}）` : `用户 ${id}`
}

const bookName = (id) => {
  const b = books.value.find((x) => x.id === id)
  return b ? b.bookName : `图书 ${id}`
}

const statusText = (row) => {
  if (row.returnTime) return '已归还'
  if (row.dueTime && new Date(row.dueTime) < new Date()) return '已逾期'
  return '在借'
}

const statusType = (row) => {
  if (row.returnTime) return 'success'
  if (row.dueTime && new Date(row.dueTime) < new Date()) return 'danger'
  return 'warning'
}

const load = async () => {
  try {
    const data = await request.get('/borrow/admin/list', {
      params: {
        page: page.value,
        size: size.value,
        userId: appliedUserId.value || undefined,
        bookId: filters.value.bookId || undefined,
        status: filters.value.status || undefined
      }
    })
    list.value = data.list
    total.value = data.total
  } catch (e) {
    // 提示由拦截器弹出
  }
}

const loadRefs = async () => {
  try {
    const [userPage, allBooks] = await Promise.all([
      request.get('/user/admin/list', { params: { page: 1, size: 50 } }),
      request.get('/book/list')
    ])
    users.value = userPage.list
    books.value = allBooks
  } catch (e) {
    // 提示由拦截器弹出
  }
}

const search = () => {
  const keyword = String(filters.value.userKeyword || '').trim()
  let userId
  if (keyword) {
    if (/^\d+$/.test(keyword)) {
      userId = Number(keyword)
    } else {
      const matched = users.value.find(
        (u) => u.username.toLowerCase() === keyword.toLowerCase() || u.name === keyword
      )
      if (!matched) {
        ElMessage.error(`没有找到用户「${keyword}」，请检查用户名或用户 ID`)
        return
      }
      userId = matched.id
    }
  }
  appliedUserId.value = userId
  page.value = 1
  load()
}

const reset = () => {
  filters.value = { userKeyword: '', bookId: undefined, status: '' }
  appliedUserId.value = undefined
  page.value = 1
  load()
}

const changePage = (p) => {
  page.value = p
  load()
}

const doReturn = async (row) => {
  try {
    await request.put(`/borrow/return/${row.id}`)
    ElMessage.success('代还成功，库存已回补')
    load()
  } catch (e) {
    // 提示由拦截器弹出
  }
}

onMounted(() => {
  loadRefs()
  load()
})
</script>

<style scoped>
.admin-page {
  padding-top: 4px;
}

.user-filter {
  width: 150px;
}

.id-filter {
  width: 112px;
}

.status-filter {
  width: 128px;
}

.book-title {
  color: #453326;
  font-family: var(--serif);
  font-size: 13.5px;
  letter-spacing: 0.03em;
}

@media (max-width: 640px) {
  .user-filter,
  .id-filter,
  .status-filter {
    width: 100%;
  }
}
</style>
