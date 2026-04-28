import { defineStore } from 'pinia'
import { login, register } from '@/api/user'

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null,
    token: localStorage.getItem('token') || ''
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.userInfo?.role === 1
  },

  actions: {
    // 登录
    async loginAction(loginForm) {
      try {
        const res = await login(loginForm)
        if (res.code === 200) {
          const { token, userId, username, nickname, role } = res.data
          this.token = token
          this.userInfo = { userId, username, nickname, role }
          localStorage.setItem('token', token)
          localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
          return { success: true, role }
        }
        return { success: false, message: res.message }
      } catch (error) {
        return { success: false, message: '登录失败，请稍后重试' }
      }
    },

    // 注册
    async registerAction(registerForm) {
      try {
        const res = await register(registerForm)
        return { success: res.code === 200, message: res.message }
      } catch (error) {
        return { success: false, message: '注册失败，请稍后重试' }
      }
    },

    // 退出登录
    logout() {
      this.token = ''
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    },

    // 初始化用户信息
    initUserInfo() {
      const userInfo = localStorage.getItem('userInfo')
      if (userInfo) {
        this.userInfo = JSON.parse(userInfo)
      }
    }
  }
})
