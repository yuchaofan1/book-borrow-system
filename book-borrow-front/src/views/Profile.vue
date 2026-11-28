<template>
  <div class="page profile-page">
    <header class="page-head">
      <div class="page-head-copy">
        <p class="eyebrow">PROFILE · 读者</p>
        <h1 class="page-title">个人中心</h1>
        <p class="page-sub">把名字和密码照顾好，也把每一次借阅记录留在自己的书桌上。</p>
      </div>
    </header>

    <div v-if="user" class="profile-layout">
      <aside class="profile-card panel">
        <div class="profile-avatar">{{ initial }}</div>
        <h2>{{ user.name || user.username }}</h2>
        <p class="profile-handle">@{{ user.username }}</p>
        <el-tag :type="user.role === 'admin' ? 'danger' : 'info'" effect="plain">
          {{ user.role === 'admin' ? '管理员' : '普通读者' }}
        </el-tag>

        <div class="profile-divider"></div>
        <p class="profile-quote">“读书是在别人思想的帮助下，建立起自己的思想。”</p>
        <p class="profile-quote-by">— 鲁巴金</p>

        <div class="profile-seal">书香<br />借阅</div>
      </aside>

      <section class="profile-form-card panel">
        <div class="form-head">
          <p class="eyebrow">PROFILE SETTINGS</p>
          <h2>账号资料</h2>
          <p>修改显示姓名或更新登录密码，用户名与角色由系统维护。</p>
        </div>

        <el-form :model="form" label-position="top" class="profile-form">
          <el-form-item label="用户名">
            <el-input :model-value="user.username" disabled></el-input>
          </el-form-item>
          <el-form-item label="角色">
            <div class="role-line">
              <el-tag :type="user.role === 'admin' ? 'danger' : 'info'" effect="plain">
                {{ user.role === 'admin' ? '管理员' : '普通用户' }}
              </el-tag>
              <span>角色由管理员调整</span>
            </div>
          </el-form-item>
          <el-form-item label="姓名">
            <el-input v-model="form.name" maxlength="20" placeholder="用于页面显示"></el-input>
          </el-form-item>
          <el-form-item label="新密码">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="不改密码请留空，6-20 位"
              show-password
            ></el-input>
          </el-form-item>
          <div class="form-actions">
            <el-button type="primary" @click="save">保存修改</el-button>
            <el-button @click="load">重置</el-button>
          </div>
        </el-form>
      </section>
    </div>

    <el-empty v-else class="empty-wrap" description="未登录" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { readUser } from '../utils/auth'

const current = readUser()
const user = ref(null)
const form = ref({ name: '', password: '' })
const initial = computed(() => (user.value?.name || user.value?.username || '书').trim().charAt(0))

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
.profile-page {
  padding-top: 4px;
}

.profile-layout {
  display: grid;
  grid-template-columns: minmax(250px, 320px) minmax(0, 1fr);
  gap: 22px;
  align-items: start;
  max-width: 960px;
}

.profile-card {
  position: relative;
  padding: 30px 28px 26px;
  overflow: hidden;
  text-align: center;
}

.profile-card::after {
  content: '';
  position: absolute;
  right: -36px;
  top: -42px;
  width: 130px;
  height: 130px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(181, 138, 74, 0.12), transparent 68%);
}

.profile-avatar {
  display: grid;
  place-items: center;
  width: 76px;
  height: 76px;
  margin: 0 auto 16px;
  border: 5px solid rgba(255, 252, 246, 0.9);
  border-radius: 50%;
  color: #fbf2e4;
  font-family: var(--serif);
  font-size: 28px;
  background: linear-gradient(135deg, #8b6a4c, #513624);
  box-shadow:
    0 10px 24px rgba(75, 51, 31, 0.2),
    0 0 0 1px #bfa17f;
}

.profile-card h2 {
  color: #3f2b1e;
  font-family: var(--serif);
  font-size: 24px;
  font-weight: 600;
  letter-spacing: 0.05em;
}

.profile-handle {
  margin: 4px 0 13px;
  color: #a08b75;
  font-size: 11px;
  letter-spacing: 0.06em;
}

.profile-divider {
  width: 42px;
  height: 1px;
  margin: 22px auto 18px;
  background: rgba(191, 161, 127, 0.55);
}

.profile-quote {
  color: #7b6753;
  font-family: var(--serif);
  font-size: 12px;
  line-height: 1.9;
}

.profile-quote-by {
  margin-top: 5px;
  color: #aa9580;
  font-size: 10px;
  letter-spacing: 0.06em;
}

.profile-seal {
  position: absolute;
  right: 18px;
  bottom: 18px;
  padding: 5px 6px;
  border: 1px solid rgba(154, 77, 67, 0.35);
  color: rgba(154, 77, 67, 0.55);
  font-family: var(--serif);
  font-size: 9px;
  line-height: 1.35;
  letter-spacing: 0.18em;
  transform: rotate(-5deg);
}

.profile-form-card {
  padding: 30px clamp(22px, 4vw, 40px);
}

.form-head {
  padding-bottom: 18px;
  border-bottom: 1px solid rgba(196, 170, 140, 0.3);
}

.form-head h2 {
  color: #3f2b1e;
  font-family: var(--serif);
  font-size: 24px;
  font-weight: 600;
}

.form-head p:last-child {
  margin-top: 6px;
  color: #8b7864;
  font-size: 12px;
}

.profile-form {
  max-width: 560px;
  padding-top: 22px;
}

.profile-form .el-form-item {
  margin-bottom: 18px;
}

.profile-form .el-form-item__label {
  padding-bottom: 7px;
  font-size: 12px;
  letter-spacing: 0.04em;
}

.role-line {
  display: flex;
  align-items: center;
  gap: 10px;
}

.role-line span {
  color: #a08b75;
  font-size: 11px;
}

.form-actions {
  display: flex;
  gap: 10px;
  margin-top: 6px;
  padding-top: 20px;
  border-top: 1px solid rgba(196, 170, 140, 0.3);
}

@media (max-width: 760px) {
  .profile-layout {
    grid-template-columns: 1fr;
  }

  .profile-card {
    padding: 26px 22px;
  }
}
</style>
