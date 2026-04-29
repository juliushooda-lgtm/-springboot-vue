import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, logout as logoutApi, getUserInfo } from '@/api/auth'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  const unreadCount = ref(0)

  // 计算属性
  const isLogin = computed(() => !!token.value)
  const userId = computed(() => userInfo.value?.id)
  const username = computed(() => userInfo.value?.username)
  const nickname = computed(() => userInfo.value?.nickname || userInfo.value?.username)
  const avatar = computed(() => userInfo.value?.avatar || '/default-avatar.png')
  const creditScore = computed(() => userInfo.value?.creditScore || 100)

  // 登录
  const login = async (loginForm) => {
    try {
      const res = await loginApi(loginForm)
      token.value = res.data.token
      userInfo.value = res.data
      
      // 保存到localStorage
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      
      ElMessage.success('登录成功')
      return res
    } catch (error) {
      console.error('登录失败:', error)
      throw error
    }
  }

  // 登出
  const logout = async () => {
    try {
      await logoutApi()
    } catch (error) {
      console.error('登出失败:', error)
    } finally {
      // 清除状态
      token.value = ''
      userInfo.value = null
      unreadCount.value = 0
      
      // 清除localStorage
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      
      ElMessage.success('已退出登录')
    }
  }

  // 获取用户信息
  const fetchUserInfo = async () => {
    try {
      const res = await getUserInfo()
      userInfo.value = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      return res
    } catch (error) {
      console.error('获取用户信息失败:', error)
      throw error
    }
  }

  // 更新用户信息
  const updateUserInfo = (data) => {
    userInfo.value = { ...userInfo.value, ...data }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  // 设置未读消息数
  const setUnreadCount = (count) => {
    unreadCount.value = count
  }

  // 增加未读消息数
  const incrementUnreadCount = () => {
    unreadCount.value++
  }

  // 清空未读消息数
  const clearUnreadCount = () => {
    unreadCount.value = 0
  }

  // 初始化（从localStorage恢复）
  const init = () => {
    const savedUserInfo = localStorage.getItem('userInfo')
    if (savedUserInfo) {
      try {
        userInfo.value = JSON.parse(savedUserInfo)
      } catch (error) {
        console.error('解析用户信息失败:', error)
      }
    }
  }

  // 初始化
  init()

  return {
    // 状态
    token,
    userInfo,
    unreadCount,
    
    // 计算属性
    isLogin,
    userId,
    username,
    nickname,
    avatar,
    creditScore,
    
    // 方法
    login,
    logout,
    fetchUserInfo,
    updateUserInfo,
    setUnreadCount,
    incrementUnreadCount,
    clearUnreadCount
  }
})
