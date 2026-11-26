<template>
  <el-card style="width: 400px; margin: 100px auto;">
    <h3 style="text-align: center;">注册</h3>
    <el-form :model="form" label-width="80px">
      <el-form-item label="用户名">
        <el-input v-model="form.username"></el-input>
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="form.password" type="password"></el-input>
      </el-form-item>
      <el-form-item label="姓名">
        <el-input v-model="form.name"></el-input>
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="form.role">
          <el-option label="普通用户" value="user"/>
          <el-option label="管理员" value="admin"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="register">注册</el-button>
        <el-button @click="goLogin">返回登录</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
const router = useRouter()

const form = ref({
  username: '',
  password: '',
  name: '',
  role: 'user'
})

const register = async () => {
  const res = await request.post('/user/register', form.value)
  if (res.data === '注册成功') {
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } else {
    ElMessage.error(res.data)
  }
}
const goLogin = () => {
  router.push('/login')
}
</script>
