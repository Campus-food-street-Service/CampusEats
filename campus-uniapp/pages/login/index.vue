<template>
  <view class="page">
    <view class="card">
      <text class="title">登录</text>
      <text class="desc">使用手机号和密码登录 CampusEats</text>

      <view class="form">
        <view class="form-item">
          <text class="label">手机号</text>
          <input
            v-model="form.phone"
            type="number"
            maxlength="11"
            placeholder="请输入手机号"
            class="input"
          />
        </view>

        <view class="form-item">
          <text class="label">密码</text>
          <input
            v-model="form.password"
            type="safe-password"
            password
            placeholder="请输入密码"
            class="input"
          />
        </view>

        <button class="btn-primary" :loading="loading" @click="handleLogin">
          登录
        </button>

        <view class="footer">
          <text class="link" @click="goRegister">还没有账号？去注册</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { post } from '../../utils/request.js'
import { useUserStore } from '../../stores/user.js'

const userStore = useUserStore()
const loading = ref(false)

const form = reactive({
  phone: '',
  password: ''
})

function getPendingRedirect() {
  return uni.getStorageSync('pendingRedirect') || ''
}

function popPendingRedirect() {
  const url = getPendingRedirect()
  uni.removeStorageSync('pendingRedirect')
  return url
}

async function handleLogin() {
  if (!form.phone) {
    uni.showToast({ title: '请输入手机号', icon: 'none' })
    return
  }
  if (!/^1[3-9]\d{9}$/.test(form.phone)) {
    uni.showToast({ title: '手机号格式不正确', icon: 'none' })
    return
  }
  if (!form.password) {
    uni.showToast({ title: '请输入密码', icon: 'none' })
    return
  }
  if (form.password.length < 6) {
    uni.showToast({ title: '密码至少6位', icon: 'none' })
    return
  }

  loading.value = true
  try {
    const res = await post('/api/auth/login', { phone: form.phone, password: form.password })
    const data = res.data

    if (res.code === 200 && data) {
      userStore.setToken(data.token)
      userStore.setProfile({
        userId: data.userId,
        userName: data.userName,
        nickName: data.nickName,
        phone: data.phone,
        avatar: data.avatar,
        role: data.role
      })
      uni.setStorageSync('userRole', data.role)
      uni.setStorageSync('nickName', data.nickName)
      uni.setStorageSync('phone', data.phone)
      if (data.shopName) uni.setStorageSync('shopName', data.shopName)

      // 根据角色跳转
      const targetUrl = data.role === 'rider' ? '/pages/rider/tasks'
          : data.role === 'merchant' ? '/pages/merchant-app/orders'
          : null

      if (targetUrl) {
        uni.reLaunch({ url: targetUrl })
        return
      }

      uni.showToast({ title: '登录成功', icon: 'success' })

      setTimeout(() => {
        const redirect = popPendingRedirect()
        if (redirect) {
          uni.reLaunch({ url: redirect })
          return
        }
        if (!userStore.isVerified) {
          uni.reLaunch({ url: '/pages/auth/verify' })
          return
        }
        uni.reLaunch({ url: '/pages/home/index' })
      }, 500)
    } else {
      uni.showToast({ title: res.msg || '登录失败', icon: 'none' })
    }
  } catch (e) {
    uni.showToast({ title: e.message || '登录失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

function goRegister() {
  uni.navigateTo({ url: '/pages/register/index' })
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 80rpx 32rpx 48rpx;
  box-sizing: border-box;
  background: linear-gradient(135deg, #ff7a1a 0%, #ff9a44 100%);
}

.card {
  padding: 48rpx 32rpx;
  border-radius: 24rpx;
  background: #fff;
}

.title {
  display: block;
  font-size: 48rpx;
  font-weight: 700;
  color: #333;
}

.desc {
  display: block;
  margin-top: 12rpx;
  font-size: 28rpx;
  color: #999;
}

.form {
  margin-top: 48rpx;
}

.form-item {
  margin-bottom: 32rpx;
}

.label {
  display: block;
  font-size: 28rpx;
  color: #333;
  margin-bottom: 12rpx;
}

.input {
  width: 100%;
  height: 88rpx;
  padding: 0 24rpx;
  border-radius: 12rpx;
  border: 2rpx solid #e0e0e0;
  font-size: 30rpx;
  box-sizing: border-box;
}

.input:focus {
  border-color: #ff7a1a;
}

.btn-primary {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  border-radius: 12rpx;
  background: #ff7a1a;
  color: #fff;
  font-size: 32rpx;
  font-weight: 600;
  border: none;
  margin-top: 16rpx;
}

.btn-primary[loading] {
  opacity: 0.7;
}

.footer {
  margin-top: 32rpx;
  text-align: center;
}

.link {
  color: #ff7a1a;
  font-size: 28rpx;
}
</style>
