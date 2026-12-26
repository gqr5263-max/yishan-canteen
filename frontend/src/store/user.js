import { defineStore } from 'pinia'
import { authApi } from '@/api'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('ys_token') || '',
    user: JSON.parse(localStorage.getItem('ys_user') || 'null')
  }),

  getters: {
    isLogin: (state) => !!state.token,
    role: (state) => state.user?.role || '',
    realName: (state) => state.user?.realName || '访客',
    roleName: (state) => state.user?.roleName || '',
    /** 是否具备管理视角 */
    isManager: (state) => ['ADMIN', 'STAFF'].includes(state.user?.role),
    /** 是否为长者侧用户 */
    isElderSide: (state) => ['ELDER', 'FAMILY'].includes(state.user?.role)
  },

  actions: {
    async login(payload) {
      const res = await authApi.login(payload)
      this.setAuth(res.data)
      return res.data
    },

    setAuth(data) {
      this.token = data.token
      this.user = data.user
      localStorage.setItem('ys_token', data.token)
      localStorage.setItem('ys_user', JSON.stringify(data.user))
    },

    async refreshProfile() {
      const res = await authApi.profile()
      this.user = res.data
      localStorage.setItem('ys_user', JSON.stringify(res.data))
      return res.data
    },

    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('ys_token')
      localStorage.removeItem('ys_user')
    }
  }
})
