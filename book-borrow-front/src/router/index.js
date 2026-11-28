import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import BookList from '../views/BookList.vue'
import BookDetail from '../views/BookDetail.vue'
import BorrowList from '../views/BorrowList.vue'
import Profile from '../views/Profile.vue'
import UserAdmin from '../views/UserAdmin.vue'
import BorrowAdmin from '../views/BorrowAdmin.vue'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: Login },
  { path: '/register', component: Register },
  { path: '/book', component: BookList },
  { path: '/book/:id', component: BookDetail },
  { path: '/borrow', component: BorrowList },
  { path: '/profile', component: Profile },
  { path: '/admin/users', component: UserAdmin, meta: { requiresAdmin: true } },
  { path: '/admin/borrows', component: BorrowAdmin, meta: { requiresAdmin: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 登录守卫：未登录只能访问登录页和注册页；管理页还要求 role=admin
const publicPaths = ['/login', '/register']
router.beforeEach((to) => {
  const raw = localStorage.getItem('user')
  const token = localStorage.getItem('token')
  if (!publicPaths.includes(to.path) && (!raw || !token)) {
    return '/login'
  }
  if (to.meta.requiresAdmin) {
    const user = JSON.parse(raw || 'null')
    if (!user || user.role !== 'admin') {
      return '/book'
    }
  }
  return true
})

export default router
