<template>
  <div class="page">
    <div class="head">
      <h2>我的借阅</h2>
      <el-tag type="info">当前用户：{{ userName }}</el-tag>
      <el-button size="small" @click="load">刷新</el-button>
    </div>

    <el-table :data="list" border style="margin-top: 16px;">
      <el-table-column prop="id" label="记录编号" width="100"></el-table-column>
      <el-table-column label="书名">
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
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="statusType(row)">{{ statusText(row) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button size="small" type="primary" :disabled="!!row.returnTime" @click="doReturn(row)">
            归还
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const user = JSON.parse(localStorage.getItem('user') || 'null')
const userName = user ? (user.name || user.username) : ''
const list = ref([])
const books = ref([])

// 后端返回的时间可能带时区（如 2026-11-27T11:26:07.000+00:00），
// 直接截取字符串会显示成 UTC 时间，差 8 小时，所以先转 Date 再按本地时间格式化
const fmt = (value) => {
  if (!value) return '—'
  const d = new Date(value)
  if (isNaN(d.getTime())) return value
  const p = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}`
}

const bookName = (bookId) => {
  const book = books.value.find((b) => b.id === bookId)
  return book ? book.bookName : `图书 ${bookId}`
}

const load = async () => {
  if (!user) return
  try {
    // 借阅记录和图书列表一起取，前者只有 bookId，书名要靠后者翻译
    const [borrows, allBooks] = await Promise.all([
      request.get(`/borrow/user/${user.id}`),
      request.get('/book/list')
    ])
    list.value = borrows
    books.value = allBooks
  } catch (e) {
    // 提示交给拦截器
  }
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

const doReturn = async (row) => {
  try {
    await request.put(`/borrow/return/${row.id}`)
    ElMessage.success('还书成功')
    load()
  } catch (e) {
    // 已归还、记录不存在等提示由拦截器统一弹出
  }
}

onMounted(load)
</script>

<style scoped>
.page {
  padding: 20px;
}
.head {
  display: flex;
  align-items: center;
  gap: 12px;
}
.head h2 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}
.head .el-button {
  margin-left: auto;
}
</style>
