<template>
  <div class="auth-page">
    <section class="auth-visual">
      <p class="auth-kicker"><span class="auth-seal">书</span> NEW READER · 2026</p>
      <h1>从今天起，<br /><em>把阅读留在身边。</em></h1>
      <p class="auth-lead">
        注册一个借阅账号，建立自己的阅读清单。借一本书，读一段安静的时间，再把它交到下一位读者手里。
      </p>
      <div class="book-spines" aria-hidden="true">
        <span class="spine-a">读</span>
        <span class="spine-b">书</span>
        <span class="spine-c">日</span>
        <span class="spine-d">记</span>
      </div>
      <blockquote class="blockquote">
        “阅读不是为了逃离生活，而是为了更清楚地回到生活。”
        <cite>— 书香借阅</cite>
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

      <p class="auth-eyebrow">JOIN THE LIBRARY</p>
      <h2>创建账号</h2>
      <p class="auth-sub">注册后即可借阅馆藏图书。</p>

      <el-form
        ref="formRef"
        class="auth-form"
        :model="form"
        :rules="rules"
        label-position="top"
        @submit.prevent="register"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="3 到 20 个字符" autocomplete="username"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="6 到 20 个字符"
            autocomplete="new-password"
            show-password
          ></el-input>
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="用于页面显示" autocomplete="name"></el-input>
        </el-form-item>
        <el-button class="auth-submit" type="primary" @click="register">注 册</el-button>
      </el-form>

      <p class="auth-foot">已有账号？<router-link to="/login">返回登录</router-link></p>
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
  password: '',
  name: ''
})

// 注册只创建普通用户，角色由后端写死；管理员账号由已有管理员或数据库维护
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度需为 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需为 6 到 20 个字符', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { max: 20, message: '姓名不能超过 20 个字符', trigger: 'blur' }
  ]
}

const register = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  try {
    await request.post('/user/register', form.value)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (e) {
    // 拦截器已提示“用户名已存在”等错误
  }
}
</script>
