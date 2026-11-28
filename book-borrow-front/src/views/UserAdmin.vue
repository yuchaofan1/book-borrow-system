<template>
  <div class="page admin-page">
    <header class="page-head">
      <div class="page-head-copy">
        <p class="eyebrow">ADMINISTRATION · 用户</p>
        <h1 class="page-title">用户管理</h1>
        <p class="page-sub">管理读者账号、启用状态与角色权限。禁用后，该账号的登录态会立即失效。</p>
      </div>
      <div class="head-actions">
        <el-tag effect="plain">共 {{ total }} 位用户</el-tag>
        <el-button @click="load">刷新列表</el-button>
      </div>
    </header>

    <section class="filter-bar">
      <el-input
        v-model="keyword"
        class="user-search"
        placeholder="按用户名或姓名搜索"
        clearable
        @keyup.enter="search"
      />
      <el-button type="primary" @click="search">搜索</el-button>
      <el-button @click="reset">重置</el-button>
      <span class="filter-note">角色调整后立即生效，不需要用户重新登录</span>
    </section>

    <section class="table-card">
      <el-table :data="list">
        <el-table-column prop="id" label="ID" width="64"></el-table-column>
        <el-table-column label="用户名" min-width="130">
          <template #default="{ row }">
            <span class="user-name">{{ row.username }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="姓名" min-width="104"></el-table-column>
        <el-table-column label="角色" width="105">
          <template #default="{ row }">
            <el-tag :type="row.role === 'admin' ? 'danger' : 'info'" effect="plain">
              {{ row.role === 'admin' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="账号状态" width="105">
          <template #default="{ row }">
            <el-tag :type="row.enabled === 0 ? 'danger' : 'success'" effect="plain">
              {{ row.enabled === 0 ? '已禁用' : '启用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="150">
          <template #default="{ row }">{{ fmt(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="300">
          <template #default="{ row }">
            <el-button
              size="small"
              :type="row.enabled === 0 ? 'success' : 'warning'"
              @click="toggleEnabled(row)"
            >
              {{ row.enabled === 0 ? '启用' : '禁用' }}
            </el-button>
            <el-button size="small" @click="resetPassword(row)">重置密码</el-button>
            <el-button size="small" type="primary" @click="changeRole(row)">
              {{ row.role === 'admin' ? '设为普通用户' : '设为管理员' }}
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
.admin-page {
  padding-top: 4px;
}

.user-name {
  color: #453326;
  font-family: var(--serif);
  font-size: 13.5px;
  letter-spacing: 0.03em;
}

.user-search {
  width: min(280px, 100%);
}

@media (max-width: 640px) {
  .user-search {
    width: 100%;
  }
}
</style>
