<template>
  <div class="page">
    <div class="toolbar">
      <el-input
        v-model="keyword"
        placeholder="按书名或作者搜索"
        clearable
        style="width: 240px"
        @keyup.enter="search"
      />
      <el-button type="primary" @click="search">搜索</el-button>
      <el-button @click="reset">重置</el-button>
      <el-button v-if="isAdmin" type="success" style="margin-left: auto" @click="openAdd">
        新增图书
      </el-button>
      <span v-else class="tip">普通用户可借阅图书，新增、编辑、删除由管理员操作</span>
    </div>

    <el-table :data="bookList" border style="margin-top: 16px;">
      <el-table-column prop="id" label="编号" width="70"></el-table-column>
      <el-table-column label="书名" min-width="160">
        <template #default="{ row }">
          <router-link :to="`/book/${row.id}`" class="book-link">{{ row.bookName }}</router-link>
        </template>
      </el-table-column>
      <el-table-column prop="category" label="分类" width="110"></el-table-column>
      <el-table-column prop="author" label="作者" width="120"></el-table-column>
      <el-table-column prop="publisher" label="出版社" width="150"></el-table-column>
      <el-table-column prop="stock" label="库存" width="80"></el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 0 ? 'danger' : 'success'">
            {{ row.status === 0 ? '已下架' : '上架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="320">
        <template #default="{ row }">
          <el-button
            size="small"
            type="primary"
            :disabled="row.stock <= 0 || row.status === 0"
            @click="borrowBook(row)"
          >
            {{ row.status === 0 ? '已下架' : row.stock <= 0 ? '无库存' : '借书' }}
          </el-button>
          <template v-if="isAdmin">
            <el-button size="small" @click="toggleStatus(row)">
              {{ row.status === 0 ? '上架' : '下架' }}
            </el-button>
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="delBook(row.id)">删除</el-button>
          </template>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑图书' : '新增图书'" width="520px">
      <el-form :model="bookForm" label-width="80px">
        <el-form-item label="书名">
          <el-input v-model="bookForm.bookName"></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="bookForm.category" placeholder="如：计算机 / 文学"></el-input>
        </el-form-item>
        <el-form-item label="作者">
          <el-input v-model="bookForm.author"></el-input>
        </el-form-item>
        <el-form-item label="出版社">
          <el-input v-model="bookForm.publisher"></el-input>
        </el-form-item>
        <el-form-item label="库存">
          <el-input v-model.number="bookForm.stock" type="number"></el-input>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="bookForm.status">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const currentUser = JSON.parse(localStorage.getItem('user') || 'null')
const isAdmin = computed(() => currentUser?.role === 'admin')

const bookList = ref([])
const keyword = ref('')
const page = ref(1)
const size = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const isEdit = ref(false)
const bookForm = ref({})

const load = async () => {
  try {
    const data = await request.get('/book/page', {
      params: { page: page.value, size: size.value, keyword: keyword.value || undefined }
    })
    bookList.value = data.list
    total.value = data.total
  } catch (e) {
    // 提示由拦截器统一弹出
  }
}

const search = () => {
  page.value = 1
  load()
}

const reset = () => {
  keyword.value = ''
  page.value = 1
  load()
}

const changePage = (p) => {
  page.value = p
  load()
}

const borrowBook = async (row) => {
  if (!currentUser) {
    ElMessage.error('请先登录')
    return
  }
  try {
    await request.post('/borrow/add', { userId: currentUser.id, bookId: row.id })
    ElMessage.success(`《${row.bookName}》借阅成功`)
    load()
  } catch (e) {
    // 库存不足、重复借阅等提示由拦截器统一弹出
  }
}

const openAdd = () => {
  isEdit.value = false
  bookForm.value = { bookName: '', author: '', publisher: '', category: '未分类', stock: 1, status: 1 }
  dialogVisible.value = true
}

const openEdit = (row) => {
  isEdit.value = true
  bookForm.value = { ...row }
  dialogVisible.value = true
}

const submit = async () => {
  try {
    if (isEdit.value) {
      await request.put('/book/update', bookForm.value)
      ElMessage.success('修改成功')
    } else {
      await request.post('/book/add', bookForm.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    load()
  } catch (e) {
    // 校验失败提示由拦截器弹出
  }
}

const toggleStatus = async (row) => {
  try {
    await request.put(`/book/${row.id}/status`, null, {
      params: { status: row.status === 1 ? 0 : 1 }
    })
    ElMessage.success(row.status === 1 ? '已下架' : '已上架')
    load()
  } catch (e) {
    // 提示由拦截器弹出
  }
}

const delBook = async (id) => {
  try {
    await ElMessageBox.confirm('删除后不可恢复，确定删除这本图书吗？', '提示', { type: 'warning' })
    await request.delete(`/book/${id}`)
    ElMessage.success('删除成功')
    load()
  } catch (e) {
    // 取消或删除失败
  }
}

onMounted(load)
</script>

<style scoped>
.page {
  padding: 20px;
}
.toolbar {
  display: flex;
  align-items: center;
  gap: 8px;
}
.tip {
  margin-left: auto;
  font-size: 13px;
  color: #909399;
}
.book-link {
  color: #409eff;
  text-decoration: none;
}
.book-link:hover {
  text-decoration: underline;
}
</style>
