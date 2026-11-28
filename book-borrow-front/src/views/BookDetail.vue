<template>
  <div class="page">
    <div class="head">
      <h2>图书详情</h2>
      <el-button size="small" @click="$router.back()">返回列表</el-button>
    </div>

    <el-card v-if="book" style="margin-top: 16px; max-width: 640px;">
      <h3 class="title">{{ book.bookName }}</h3>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="作者">{{ book.author || '—' }}</el-descriptions-item>
        <el-descriptions-item label="出版社">{{ book.publisher || '—' }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ book.category || '未分类' }}</el-descriptions-item>
        <el-descriptions-item label="库存">{{ book.stock }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="book.status === 0 ? 'danger' : 'success'">
            {{ book.status === 0 ? '已下架' : '上架' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="入库时间">{{ fmt(book.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <el-button
        type="primary"
        style="margin-top: 16px;"
        :disabled="book.stock <= 0 || book.status === 0"
        @click="borrowBook"
      >
        {{ book.status === 0 ? '已下架不可借' : book.stock <= 0 ? '无库存' : '借这本书' }}
      </el-button>
    </el-card>

    <el-empty v-else description="图书不存在或已删除" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const route = useRoute()
const user = JSON.parse(localStorage.getItem('user') || 'null')
const book = ref(null)

const fmt = (value) => {
  if (!value) return '—'
  const d = new Date(value)
  if (isNaN(d.getTime())) return value
  const p = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}`
}

const load = async () => {
  try {
    book.value = await request.get(`/book/${route.params.id}`)
  } catch (e) {
    book.value = null
  }
}

const borrowBook = async () => {
  if (!user) {
    ElMessage.error('请先登录')
    return
  }
  try {
    await request.post('/borrow/add', { userId: user.id, bookId: book.value.id })
    ElMessage.success(`《${book.value.bookName}》借阅成功`)
    load()
  } catch (e) {
    // 提示由拦截器统一弹出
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
.title {
  margin: 0 0 16px;
  font-size: 20px;
  color: #303133;
}
</style>
