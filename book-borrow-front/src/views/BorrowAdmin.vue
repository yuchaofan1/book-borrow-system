<template>
  <div class="page">
    <div class="head">
      <h2>借阅管理</h2>
      <el-input v-model.number="filters.userId" placeholder="用户 ID" style="width: 110px;" clearable />
      <el-input v-model.number="filters.bookId" placeholder="图书 ID" style="width: 110px;" clearable />
      <el-select v-model="filters.status" placeholder="状态" style="width: 130px;" clearable>
        <el-option label="全部" value="" />
        <el-option label="在借" value="borrowing" />
        <el-option label="已逾期" value="overdue" />
        <el-option label="已归还" value="returned" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <el-table :data="list" border style="margin-top: 16px;">
      <el-table-column prop="id" label="记录 ID" width="80"></el-table-column>
      <el-table-column label="借阅人" width="140">
        <template #default="{ row }">{{ userName(row.userId) }}</template>
      </el-table-column>
      <el-table-column label="图书" min-width="160">
        <template #default="{ row }">{{ bookName(row.bookId) }}</template>
      </el-table-column>
      <el-table-column label="借书时间" width="170">
        <template #default="{ row }">{{ fmt(row.borrowTime) }}</template>
      </el-table-column>
      <el-table-column label="应还时间" width="170">
        <template #default="{ row }">{{ fmt(row.dueTime) }}</template>
      </el-table-column>
      <el-table-column label="归还时间" width="170">
        <template #default="{ row }">{{ fmt(row.returnTime) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row)">{{ statusText(row) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="110">
        <template #default="{ row }">
          <el-button size="small" type="primary" :disabled="!!row.returnTime" @click="doReturn(row)">
            代还
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      style="margin-top: 16px; justify-content: flex-end;"
      background
      layout="total, prev, pager, next"
      :total="total"
      :page-size="size"
      :current-page="page"
      @current-change="changePage"
    />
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
const filters = ref({ userId: undefined, bookId: undefined, status: '' })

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
        userId: filters.value.userId || undefined,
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
  page.value = 1
  load()
}

const reset = () => {
  filters.value = { userId: undefined, bookId: undefined, status: '' }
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
.page {
  padding: 20px;
}
.head {
  display: flex;
  align-items: center;
  gap: 8px;
}
.head h2 {
  margin: 0 8px 0 0;
  font-size: 18px;
  color: #303133;
}
</style>
