<template>
  <el-card style="width: 400px; margin: 100px auto;">
    <h3 style="text-align: center;">登录</h3>
    <el-form :model="form" label-width="80px">
      <el-form-item label="用户名">
        <el-input v-model="form.username"></el-input>
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="form.password" type="password"></el-input>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="login">登录</el-button>
        <el-button @click="goRegister">去注册</el-button>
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
  password: ''
})

const login = async () => {
  const res = await request.post('/user/login', form.value)
  if (res.data.username) {
    ElMessage.success('登录成功')
    localStorage.setItem('user', JSON.stringify(res.data))
    router.push('/book')
  } else {
    ElMessage.error('账号或密码错误')
  }
}

const goRegister = () => {
  router.push('/register')
}
</script>
