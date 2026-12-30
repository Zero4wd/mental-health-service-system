import { defineStore } from 'pinia'
import { login as apiLogin, logout as apiLogout, getMe } from '@/api/auth'
import { getToken, setToken, getRole, setRole, getUser, setUser, clearAuth } from '@/utils/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken() || '',
    role: getRole() || '',
    userInfo: getUser() || null
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    nickname: (state) => (state.userInfo && state.userInfo.nickname) || (state.userInfo && state.userInfo.username) || '未登录'
  },
  actions: {
    async login(loginForm) {
      const data = await apiLogin(loginForm)
      this.token = data.token
      this.role = data.role
      this.userInfo = data.user
      setToken(data.token)
      setRole(data.role)
      setUser(data.user)
      return data
    },
    async fetchUserInfo() {
      const me = await getMe()
      this.userInfo = me
      setUser(me)
      return me
    },
    async logout() {
      try {
        await apiLogout()
      } catch (e) {
        // 忽略登出接口异常，本地仍清理登录态
      }
      this.reset()
    },
    reset() {
      this.token = ''
      this.role = ''
      this.userInfo = null
      clearAuth()
    }
  }
})
