<template>
  <div style="padding: 20px;">
    <el-button type="primary" @click="openAdd">新增图书</el-button>
    <el-table :data="bookList" border style="margin-top: 20px;">
      <el-table-column prop="id" label="编号" width="80"></el-table-column>
      <el-table-column prop="bookName" label="书名"></el-table-column>
      <el-table-column prop="author" label="作者"></el-table-column>
      <el-table-column prop="publisher" label="出版社"></el-table-column>
      <el-table-column prop="stock" label="库存" width="100"></el-table-column>
      <el-table-column label="操作" width="300">
        <template #default="scope">
          <el-button size="small" type="primary" :disabled="scope.row.stock <= 0" @click="borrowBook(scope.row)">
            {{ scope.row.stock <= 0 ? '无库存' : '借书' }}
          </el-button>
          <el-button size="small" @click="openEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="delBook(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑图书' : '新增图书'" width="500px">
      <el-form :model="bookForm" label-width="80px">
        <el-form-item label="书名">
          <el-input v-model="bookForm.bookName"></el-input>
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
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const bookList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const bookForm = ref({
  id: null,
  bookName: '',
  author: '',
  publisher: '',
  stock: 0
})

// 获取图书列表
const getList = async () => {
  bookList.value =await request.get('/book/list')
}

// 借书：userId 从登录态里取，bookId 是被点的那一行
const borrowBook = async (row) => {
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  if (!user) {
    ElMessage.error('请先登录')
    return
  }
  try {
    await request.post('/borrow/add', { userId: user.id, bookId: row.id })
    ElMessage.success(`《${row.bookName}》借阅成功`)
    getList()
  } catch (e) {
    // 库存不足、重复借阅等提示由拦截器统一弹出
  }
}

// 打开新增
const openAdd = () => {
  isEdit.value = false
  bookForm.value = { id: null, bookName: '', author: '', publisher: '', stock: 0 }
  dialogVisible.value = true
}

// 打开编辑
const openEdit = (row) => {
  isEdit.value = true
  bookForm.value = { ...row }
  dialogVisible.value = true
}

// 提交
const submit = async () => {
  try{
  if (isEdit.value) {
    await request.put('/book/update', bookForm.value)
    ElMessage.success('修改成功')
  } else {
    await request.post('/book/add', bookForm.value)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  getList()
}catch(e){
  // ElMessage.error('操作失败')
}
}

// 删除
const delBook = async (id) => {
  try{
      await request.delete(`/book/${id}`)
  ElMessage.success('删除成功')
  getList()
  }
catch(e){
}}
onMounted(() => {
  getList()
})
</script>
