<template>
  <div class="page">
    <h2>个人中心</h2>
    <el-card v-if="user" style="max-width: 480px; margin-top: 16px;">
      <el-form :model="form" label-width="90px">
        <el-form-item label="用户名">
          <el-input :model-value="user.username" disabled></el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-tag :type="user.role === 'admin' ? 'danger' : 'info'">
            {{ user.role === 'admin' ? '管理员' : '普通用户' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.name" maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="form.password" type="password" placeholder="不改密码请留空，6-20 位"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="save">保存</el-button>
          <el-button @click="load">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <el-empty v-else description="未登录" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const current = JSON.parse(localStorage.getItem('user') || 'null')
const user = ref(null)
const form = ref({ name: '', password: '' })

const load = async () => {
  if (!current) return
  try {
    user.value = await request.get(`/user/${current.id}`)
    form.value = { name: user.value.name || '', password: '' }
  } catch (e) {
    user.value = null
  }
}

const save = async () => {
  if (!user.value) return
  if (!form.value.name || !form.value.name.trim()) {
    ElMessage.error('姓名不能为空')
    return
  }
  if (form.value.password && (form.value.password.length < 6 || form.value.password.length > 20)) {
    ElMessage.error('密码长度需为 6 到 20 个字符')
    return
  }
  try {
    await request.put('/user', {
      id: user.value.id,
      username: user.value.username,
      name: form.value.name.trim(),
      password: form.value.password || ''
    })
    ElMessage.success('保存成功')
    const updated = { ...current, name: form.value.name.trim() }
    localStorage.setItem('user', JSON.stringify(updated))
    load()
  } catch (e) {
    // 提示由拦截器弹出
  }
}

onMounted(load)
</script>

<style scoped>
.page {
  padding: 20px;
}
.page h2 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}
</style>
