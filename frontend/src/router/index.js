
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/profile/:id',
    name: 'Profile',
    component: () => import('../views/Profile.vue')
  },
  {
    path: '/weibo/:id',
    name: 'WeiboDetail',
    component: () => import('../views/WeiboDetail.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const isLoggedIn = localStorage.getItem('sessionId')
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  
  // 如果访问需要登录的页面但未登录，跳转到登录页
  if ((to.path === '/profile' || to.path.startsWith('/profile/')) && !isLoggedIn) {
    next('/login')
    return
  }
  
  // 如果已登录，访问登录/注册页跳转到首页
  if ((to.path === '/login' || to.path === '/register') && isLoggedIn) {
    next('/')
    return
  }
  
  next()
})

export default router