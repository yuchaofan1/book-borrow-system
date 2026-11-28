<template>
  <div class="page borrow-page">
    <header class="page-head">
      <div class="page-head-copy">
        <p class="eyebrow">MY SHELF · 书桌</p>
        <h1 class="page-title">我的借阅</h1>
        <p class="page-sub">借出去的书，读完了记得还回来；书架上的下一本书，也正在等你。</p>
      </div>
      <div class="head-actions">
        <el-tag effect="plain">{{ userName }}</el-tag>
        <el-button @click="load">刷新记录</el-button>
      </div>
    </header>

    <section class="borrow-summary">
      <div class="summary-card">
        <span class="summary-number">{{ stats.borrowing }}</span>
        <span class="summary-label">在借</span>
        <small>正在阅读</small>
      </div>
      <div class="summary-card warm">
        <span class="summary-number">{{ stats.overdue }}</span>
        <span class="summary-label">已逾期</span>
        <small>记得尽快归还</small>
      </div>
      <div class="summary-card green">
        <span class="summary-number">{{ stats.returned }}</span>
        <span class="summary-label">已归还</span>
        <small>留在书架上的时间</small>
      </div>
    </section>

    <section class="table-card">
      <el-table :data="list">
        <el-table-column prop="id" label="记录编号" width="96"></el-table-column>
        <el-table-column label="书名" min-width="220">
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
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row)" effect="plain">{{ statusText(row) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button size="small" type="primary" :disabled="!!row.returnTime" @click="doReturn(row)">
              归还
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { readUser } from '../utils/auth'

const user = readUser()
const userName = user ? user.name || user.username : ''
const list = ref([])
const books = ref([])

const stats = computed(() => {
  const result = { borrowing: 0, overdue: 0, returned: 0 }
  list.value.forEach((row) => {
    if (row.returnTime) {
      result.returned += 1
    } else if (row.dueTime && new Date(row.dueTime) < new Date()) {
      result.overdue += 1
    } else {
      result.borrowing += 1
    }
  })
  return result
})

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
.borrow-page {
  padding-top: 4px;
}

.borrow-summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 18px;
}

.summary-card {
  position: relative;
  display: grid;
  grid-template-columns: auto 1fr;
  grid-template-rows: auto auto;
  column-gap: 12px;
  align-items: center;
  min-height: 96px;
  padding: 18px 20px;
  overflow: hidden;
  background: rgba(255, 252, 246, 0.82);
  border: 1px solid rgba(196, 170, 140, 0.48);
  border-radius: 14px;
  box-shadow: 0 9px 24px rgba(75, 51, 31, 0.045);
}

.summary-card::after {
  content: '';
  position: absolute;
  right: -18px;
  bottom: -20px;
  width: 74px;
  height: 74px;
  border-radius: 50%;
  background: rgba(181, 138, 74, 0.08);
}

.summary-number {
  grid-row: span 2;
  color: #60412c;
  font-family: var(--serif);
  font-size: 38px;
  line-height: 1;
}

.summary-label {
  color: #4f3b2a;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.04em;
}

.summary-card small {
  color: #a08b75;
  font-size: 10px;
}

.summary-card.warm .summary-number {
  color: #a16b36;
}

.summary-card.green .summary-number {
  color: #526b50;
}

.book-title {
  font-family: var(--serif);
  font-size: 14px;
  color: #453326;
  letter-spacing: 0.03em;
}

@media (max-width: 720px) {
  .borrow-summary {
    grid-template-columns: 1fr;
    gap: 10px;
  }

  .summary-card {
    min-height: 78px;
  }
}
</style>
