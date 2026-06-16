import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(uni.getStorageSync('token') || '')
  const profile = ref(uni.getStorageSync('profile') || null)
  const cartCount = ref(Number(uni.getStorageSync('cartCount') || 0))
  const studentVerify = ref(uni.getStorageSync('studentVerify') || null)

  const isLoggedIn = computed(() => Boolean(token.value))
  const isVerified = computed(() => Boolean(studentVerify.value && studentVerify.value.studentId))
  const userId = computed(() => profile.value?.userId || null)
  const nickName = computed(() => profile.value?.nickName || '')

  function setToken(nextToken) {
    token.value = nextToken
    if (nextToken) {
      uni.setStorageSync('token', nextToken)
      return
    }

    uni.removeStorageSync('token')
  }

  function setProfile(nextProfile) {
    profile.value = nextProfile
    if (nextProfile) {
      uni.setStorageSync('profile', nextProfile)
    } else {
      uni.removeStorageSync('profile')
    }
  }

  function setCartCount(nextCount) {
    cartCount.value = Math.max(0, Number(nextCount) || 0)
    uni.setStorageSync('cartCount', cartCount.value)
  }

  function logout() {
    setToken('')
    setProfile(null)
    setStudentVerify(null)
    uni.removeStorageSync('nickName')
    uni.removeStorageSync('phone')
    uni.removeStorageSync('userRole')
    uni.removeStorageSync('shopName')
  }

  function setStudentVerify(nextVerify) {
    studentVerify.value = nextVerify
    if (nextVerify) {
      uni.setStorageSync('studentVerify', nextVerify)
      return
    }
    uni.removeStorageSync('studentVerify')
  }

  return {
    token,
    profile,
    cartCount,
    studentVerify,
    isLoggedIn,
    isVerified,
    userId,
    nickName,
    setToken,
    setProfile,
    setCartCount,
    setStudentVerify,
    logout
  }
})
