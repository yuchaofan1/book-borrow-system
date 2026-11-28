<template>
  <div class="page">
    <div class="head">
      <h2>用户管理</h2>
      <el-input
        v-model="keyword"
        placeholder="按用户名或姓名搜索"
        clearable
        style="width: 240px; margin-left: 16px;"
        @keyup.enter="search"
      />
      <el-button type="primary" @click="search">搜索</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <el-table :data="list" border style="margin-top: 16px;">
      <el-table-column prop="id" label="ID" width="70"></el-table-column>
      <el-table-column prop="username" label="用户名" min-width="130"></el-table-column>
      <el-table-column prop="name" label="姓名" min-width="110"></el-table-column>
      <el-table-column label="角色" width="110">
        <template #default="{ row }">
          <el-tag :type="row.role === 'admin' ? 'danger' : 'info'">
            {{ row.role === 'admin' ? '管理员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="账号状态" width="110">
        <template #default="{ row }">
          <el-tag :type="row.enabled === 0 ? 'danger' : 'success'">
            {{ row.enabled === 0 ? '已禁用' : '启用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="注册时间" width="170">
        <template #default="{ row }">{{ fmt(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="330">
        <template #default="{ row }">
          <el-button size="small" @click="toggleEnabled(row)" :type="row.enabled === 0 ? 'success' : 'warning'">
            {{ row.enabled === 0 ? '启用' : '禁用' }}
          </el-button>
          <el-button size="small" @click="resetPassword(row)">重置密码</el-button>
          <el-button size="small" type="primary" @click="changeRole(row)">
            {{ row.role === 'admin' ? '设为普通用户' : '设为管理员' }}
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
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const keyword = ref('')
const page = ref(1)
const size = ref(10)
const total = ref(0)

const fmt = (value) => {
  if (!value) return '—'
  const d = new Date(value)
  if (isNaN(d.getTime())) return value
  const p = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}`
}

const load = async () => {
  try {
    const data = await request.get('/user/admin/list', {
      params: { page: page.value, size: size.value, keyword: keyword.value || undefined }
    })
    list.value = data.list
    total.value = data.total
  } catch (e) {
    // 提示由拦截器弹出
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

const toggleEnabled = async (row) => {
  const next = row.enabled === 0 ? 1 : 0
  try {
    await ElMessageBox.confirm(
      next === 0 ? `确定禁用「${row.username}」吗？禁用后该账号无法登录。` : `确定启用「${row.username}」吗？`,
      '提示',
      { type: 'warning' }
    )
    await request.put(`/user/admin/${row.id}/enabled`, null, { params: { enabled: next } })
    ElMessage.success(next === 0 ? '已禁用' : '已启用')
    load()
  } catch (e) {
    // 取消或失败
  }
}

const resetPassword = async (row) => {
  try {
    const { value } = await ElMessageBox.prompt('输入新密码（6-20 位），留空则重置为 123456', '重置密码', {
      inputValue: '123456',
      inputValidator: (v) => {
        if (v === '') return true
        return (v && v.length >= 6 && v.length <= 20) || '密码长度需为 6 到 20 个字符'
      }
    })
    await request.put(`/user/admin/${row.id}/password`, null, { params: { password: value } })
    ElMessage.success('密码已重置')
  } catch (e) {
    // 取消或失败
  }
}

const changeRole = async (row) => {
  const next = row.role === 'admin' ? 'user' : 'admin'
  try {
    await ElMessageBox.confirm(
      next === 'admin' ? `确定把「${row.username}」提升为管理员吗？` : `确定把「${row.username}」降为普通用户吗？`,
      '提示',
      { type: 'warning' }
    )
    await request.put(`/user/admin/${row.id}/role`, null, { params: { role: next } })
    ElMessage.success('角色已更新')
    load()
  } catch (e) {
    // 取消或失败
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
}
.head h2 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}
</style>
