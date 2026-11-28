<template>
  <div class="layout">
    <header class="topbar" v-if="user">
      <div class="brand">图书借阅系统</div>
      <nav class="nav">
        <router-link to="/book" class="nav-item">图书列表</router-link>
        <router-link to="/borrow" class="nav-item">我的借阅</router-link>
        <router-link to="/profile" class="nav-item">个人中心</router-link>
        <router-link v-if="isAdmin" to="/admin/users" class="nav-item">用户管理</router-link>
        <router-link v-if="isAdmin" to="/admin/borrows" class="nav-item">借阅管理</router-link>
      </nav>
      <div class="account">
        <span class="who">{{ user.name || user.username }}</span>
        <el-tag size="small" :type="user.role === 'admin' ? 'danger' : 'info'">
          {{ user.role === 'admin' ? '管理员' : '普通用户' }}
        </el-tag>
        <el-button link type="primary" @click="logout">退出</el-button>
      </div>
    </header>
    <router-view />
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const user = ref(null)
const isAdmin = computed(() => user.value?.role === 'admin')

// 登录状态存在 localStorage 里，路由一变就重新读一次，
// 这样登录成功跳转后导航栏能立刻出现
const refresh = () => {
  user.value = JSON.parse(localStorage.getItem('user') || 'null')
}
watch(() => route.fullPath, refresh, { immediate: true })

const logout = () => {
  localStorage.removeItem('user')
  localStorage.removeItem('token')
  user.value = null
  router.push('/login')
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
  background: #f5f7fa;
}
.topbar {
  display: flex;
  align-items: center;
  gap: 24px;
  height: 56px;
  padding: 0 20px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}
.brand {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}
.nav {
  display: flex;
  gap: 4px;
  flex: 1;
}
.nav-item {
  padding: 6px 12px;
  border-radius: 4px;
  color: #606266;
  text-decoration: none;
  font-size: 14px;
}
.nav-item:hover {
  background: #f2f6fc;
}
.nav-item.router-link-active {
  color: #409eff;
  background: #ecf5ff;
  font-weight: 500;
}
.account {
  display: flex;
  align-items: center;
  gap: 8px;
}
.who {
  font-size: 14px;
  color: #909399;
}
</style>
