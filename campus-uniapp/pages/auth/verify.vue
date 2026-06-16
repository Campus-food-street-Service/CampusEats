<template>
  <view class="page">
    <text class="title">学号认证</text>
    <view class="card">
      <view class="field">
        <text class="label">学号</text>
        <input
          class="input"
          v-model.trim="studentId"
          type="text"
          placeholder="请输入学号，例如 20250001"
        />
      </view>

      <view class="field">
        <text class="label">姓名（可选）</text>
        <input class="input" v-model.trim="name" type="text" placeholder="请输入姓名" />
      </view>

      <button class="button" type="primary" @click="submit">提交认证</button>
      <button class="button secondary" @click="backToHome">稍后再说</button>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '../../stores/user.js'

const userStore = useUserStore()

const studentId = ref('')
const name = ref('')

function getPendingRedirect() {
  return uni.getStorageSync('pendingRedirect') || ''
}

function popPendingRedirect() {
  const url = getPendingRedirect()
  uni.removeStorageSync('pendingRedirect')
  return url
}

function submit() {
  if (!userStore.isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    uni.reLaunch({ url: '/pages/login/index' })
    return
  }

  if (!studentId.value) {
    uni.showToast({ title: '请输入学号', icon: 'none' })
    return
  }

  userStore.setStudentVerify({
    studentId: studentId.value,
    name: name.value,
    verifiedAt: Date.now()
  })

  uni.showToast({ title: '认证成功', icon: 'success' })

  const redirect = popPendingRedirect()
  if (redirect) {
    uni.reLaunch({ url: redirect })
    return
  }

  // 认证后优先进入“我的”，符合验收描述
  uni.switchTab({ url: '/pages/profile/index' })
}

function backToHome() {
  uni.switchTab({ url: '/pages/home/index' })
}
</script>

<style scoped>
.page {
  padding: 32rpx;
}

.title {
  display: block;
  margin-bottom: 24rpx;
  font-size: 40rpx;
  font-weight: 700;
}

.card {
  padding: 32rpx;
  border-radius: 24rpx;
  background: #fff;
}

.field {
  margin-bottom: 24rpx;
}

.label {
  display: block;
  margin-bottom: 12rpx;
  font-size: 26rpx;
  color: #333;
}

.input {
  border-radius: 16rpx;
  padding: 22rpx 20rpx;
  background: #f7f7f7;
  font-size: 28rpx;
}

.button {
  margin-top: 20rpx;
}

.secondary {
  color: #ff6b35;
  background: #fff4ed;
}
</style>
