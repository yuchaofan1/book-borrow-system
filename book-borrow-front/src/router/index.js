import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import BookList from '../views/BookList.vue'
import BorrowList from '../views/BorrowList.vue'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: Login },
  { path: '/register', component: Register },
  { path: '/book', component: BookList },
  { path: '/borrow', component: BorrowList }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 登录守卫：未登录只能访问登录页和注册页
const publicPaths = ['/login', '/register']
router.beforeEach((to) => {
  const hasUser = !!localStorage.getItem('user')
  if (!publicPaths.includes(to.path) && !hasUser) {
    return '/login'
  }
  return true
})

export default router
