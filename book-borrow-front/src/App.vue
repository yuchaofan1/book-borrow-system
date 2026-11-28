<template>
  <div class="app-shell">
    <header v-if="user && !isAuthPage" class="topbar">
      <div class="topbar-inner">
        <router-link to="/book" class="brand">
          <span class="brand-mark">书</span>
          <span class="brand-copy">
            <strong>书香借阅</strong>
            <small>BOOK LENDING</small>
          </span>
        </router-link>

        <nav class="nav">
          <router-link to="/book" class="nav-item">馆藏图书</router-link>
          <router-link to="/borrow" class="nav-item">我的借阅</router-link>
          <router-link to="/profile" class="nav-item">个人中心</router-link>
          <router-link v-if="isAdmin" to="/admin/users" class="nav-item">用户管理</router-link>
          <router-link v-if="isAdmin" to="/admin/borrows" class="nav-item">借阅管理</router-link>
        </nav>

        <div class="account">
          <span class="avatar">{{ avatarText }}</span>
          <span class="account-copy">
            <strong>{{ user.name || user.username }}</strong>
            <small>{{ user.role === 'admin' ? '管理员' : '普通用户' }}</small>
          </span>
          <button class="logout" type="button" @click="logout">退出</button>
        </div>
      </div>
    </header>

    <main :class="['app-main', { 'auth-main': isAuthPage }]">
      <router-view />
    </main>

    <footer v-if="user && !isAuthPage" class="app-footer">
      <span>书香借阅 · 让每一本书找到下一位读者</span>
      <span class="footer-mark">EST. 2026</span>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { readUser } from './utils/auth'

const route = useRoute()
const router = useRouter()
const user = ref(null)
const isAdmin = computed(() => user.value?.role === 'admin')
const isAuthPage = computed(() => ['/login', '/register'].includes(route.path))
const avatarText = computed(() => (user.value?.name || user.value?.username || '书').trim().charAt(0))

const refresh = () => {
  user.value = readUser()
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
.topbar {
  position: sticky;
  top: 0;
  z-index: 30;
  background: rgba(250, 244, 234, 0.88);
  border-bottom: 1px solid rgba(191, 161, 127, 0.42);
  backdrop-filter: blur(16px);
}

.topbar-inner {
  display: flex;
  align-items: center;
  gap: 28px;
  width: min(1180px, 100%);
  min-height: 76px;
  margin: 0 auto;
  padding: 0 20px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 0 0 auto;
  text-decoration: none;
}

.brand-mark {
  display: grid;
  place-items: center;
  width: 38px;
  height: 38px;
  border: 1px solid #bfa17f;
  border-radius: 50%;
  color: #60412c;
  font-family: var(--serif);
  font-size: 18px;
  line-height: 1;
  background: rgba(255, 250, 241, 0.78);
  box-shadow: 0 5px 14px rgba(75, 51, 31, 0.07);
}

.brand-copy {
  display: flex;
  flex-direction: column;
  line-height: 1.1;
}

.brand-copy strong {
  color: #3f2b1e;
  font-family: var(--serif);
  font-size: 19px;
  font-weight: 600;
  letter-spacing: 0.06em;
}

.brand-copy small {
  margin-top: 4px;
  color: #a08364;
  font-size: 8px;
  font-weight: 700;
  letter-spacing: 0.2em;
}

.nav {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
  flex-wrap: wrap;
}

.nav-item {
  padding: 8px 14px;
  border-radius: 999px;
  color: #6f5c49;
  font-size: 13px;
  text-decoration: none;
  letter-spacing: 0.03em;
  white-space: nowrap;
  transition: color 0.2s ease, background 0.2s ease;
}

.nav-item:hover {
  color: #3f2b1e;
  background: rgba(255, 250, 241, 0.62);
}

.nav-item.router-link-active {
  color: #4a3020;
  background: rgba(213, 190, 160, 0.34);
  font-weight: 600;
}

.account {
  display: flex;
  align-items: center;
  gap: 9px;
  flex: 0 0 auto;
  padding-left: 18px;
  border-left: 1px solid rgba(191, 161, 127, 0.38);
}

.avatar {
  display: grid;
  place-items: center;
  width: 34px;
  height: 34px;
  border-radius: 50%;
  color: #f9f1e4;
  font-family: var(--serif);
  font-size: 14px;
  background: linear-gradient(135deg, #8b6a4c, #5a3d2a);
  box-shadow: 0 5px 12px rgba(75, 51, 31, 0.16);
}

.account-copy {
  display: flex;
  flex-direction: column;
  min-width: 68px;
  line-height: 1.3;
}

.account-copy strong {
  max-width: 100px;
  overflow: hidden;
  color: #4f3a29;
  font-size: 12.5px;
  font-weight: 600;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.account-copy small {
  margin-top: 1px;
  color: #9a8672;
  font-size: 10px;
  letter-spacing: 0.04em;
}

.logout {
  padding: 5px 9px;
  border: 0;
  border-radius: 999px;
  color: #8b7864;
  background: transparent;
  font-size: 11.5px;
  cursor: pointer;
  transition: color 0.2s ease, background 0.2s ease;
}

.logout:hover {
  color: #6b4933;
  background: rgba(216, 197, 173, 0.28);
}

.app-main {
  width: min(1180px, 100%);
  min-height: calc(100vh - 76px);
  margin: 0 auto;
  padding: 30px 20px 68px;
}

.auth-main {
  width: 100%;
  min-height: 100vh;
  padding: 0;
}

.app-footer {
  display: flex;
  justify-content: space-between;
  gap: 20px;
  width: min(1180px, 100%);
  margin: -20px auto 0;
  padding: 0 20px 28px;
  color: #a08b75;
  font-size: 11px;
  letter-spacing: 0.08em;
}

.footer-mark {
  font-size: 9px;
  letter-spacing: 0.18em;
}

@media (max-width: 1080px) {
  .topbar-inner {
    gap: 16px;
  }

  .brand-copy small {
    display: none;
  }

  .nav-item {
    padding: 7px 10px;
    font-size: 12.5px;
  }
}

@media (max-width: 820px) {
  .topbar-inner {
    flex-wrap: wrap;
    gap: 8px 14px;
    padding: 12px 16px;
  }

  .brand {
    order: 0;
  }

  .account {
    order: 1;
    margin-left: auto;
    padding-left: 0;
    border-left: 0;
  }

  .nav {
    order: 2;
    flex-basis: 100%;
    padding-top: 2px;
    overflow-x: auto;
    flex-wrap: nowrap;
  }

  .nav-item {
    padding: 6px 11px;
  }

  .app-main {
    padding: 22px 16px 52px;
  }

  .app-footer {
    padding: 0 16px 22px;
  }
}

@media (max-width: 560px) {
  .account-copy {
    display: none;
  }

  .brand-copy strong {
    font-size: 17px;
  }

  .app-footer span:first-child {
    display: none;
  }

  .app-footer {
    justify-content: flex-end;
  }
}
</style>
