import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/home/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'upload',
        name: 'Upload',
        component: () => import('@/views/upload/index.vue'),
        meta: { title: '上传文件' }
      },
      {
        path: 'my-files',
        name: 'MyFiles',
        component: () => import('@/views/my-files/index.vue'),
        meta: { title: '我的文件' }
      },
      {
        path: 'admin-files',
        name: 'AdminFiles',
        component: () => import('@/views/admin-files/index.vue'),
        meta: { title: '文件管理', roles: [1] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const token = localStorage.getItem('token')

  // 设置页面标题
  if (to.meta.title) {
    document.title = to.meta.title + ' - 文件管理系统'
  }

  // 不需要登录的页面
  const whiteList = ['/login', '/register']
  if (whiteList.includes(to.path)) {
    if (token) {
      next('/home')
    } else {
      next()
    }
    return
  }

  // 需要登录的页面
  if (!token) {
    next('/login')
    return
  }

  // 检查角色权限
  if (to.meta.roles && to.meta.roles.length > 0) {
    const userRole = userStore.userInfo?.role
    if (!to.meta.roles.includes(userRole)) {
      next('/home/dashboard')
      return
    }
  }

  next()
})

export default router
