<template>
  <div class="auth-page">
    <section class="auth-visual">
      <p class="auth-kicker"><span class="auth-seal">书</span> BOOK LENDING · 2026</p>
      <h1>在书页之间，<br /><em>遇见另一种生活。</em></h1>
      <p class="auth-lead">
        一张借书证，一座随身携带的图书馆。登录后继续你的阅读清单，也把读过的好书留给下一位读者。
      </p>
      <div class="book-spines" aria-hidden="true">
        <span class="spine-a">诗</span>
        <span class="spine-b">史</span>
        <span class="spine-c">集</span>
        <span class="spine-d">书</span>
      </div>
      <blockquote class="blockquote">
        “书是一座随身携带的避难所。”
        <cite>— 毛姆</cite>
      </blockquote>
    </section>

    <section class="auth-card">
      <div class="auth-card-head">
        <span class="auth-seal">书</span>
        <div>
          <strong>书香借阅</strong>
          <span>图书借阅管理系统</span>
        </div>
      </div>

      <p class="auth-eyebrow">WELCOME BACK</p>
      <h2>欢迎回来</h2>
      <p class="auth-sub">登录你的借阅账号，继续未读完的书。</p>

      <el-form
        ref="formRef"
        class="auth-form"
        :model="form"
        :rules="rules"
        label-position="top"
        @submit.prevent="login"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" autocomplete="username"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            autocomplete="current-password"
            show-password
          ></el-input>
        </el-form-item>
        <el-button class="auth-submit" type="primary" @click="login">登 录</el-button>
      </el-form>

      <p class="auth-foot">还没有账号？<router-link to="/register">创建一个借阅账号</router-link></p>
    </section>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()
const formRef = ref(null)
const form = ref({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const login = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    const result = await request.post('/user/login', form.value)
    ElMessage.success('登录成功')
    localStorage.setItem('token', result.token)
    localStorage.setItem('user', JSON.stringify(result.user))
    router.push('/book')
  } catch (e) {
    // 错误提示由拦截器统一弹出
  }
}
</script>
