<template>
  <view class="page">
    <view class="card">
      <text class="title">注册</text>
      <text class="desc">创建 CampusEats 学生账号</text>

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
            placeholder="请输入密码（6-20位）"
            class="input"
          />
        </view>

        <view class="form-item">
          <text class="label">确认密码</text>
          <input
            v-model="form.confirmPassword"
            type="safe-password"
            password
            placeholder="请再次输入密码"
            class="input"
          />
        </view>

        <view class="form-item">
          <text class="label">昵称（选填）</text>
          <input
            v-model="form.nickName"
            type="text"
            maxlength="30"
            placeholder="给自己取个名字吧"
            class="input"
          />
        </view>

        <button class="btn-primary" :loading="loading" @click="handleRegister">
          注册
        </button>

        <view class="footer">
          <text class="link" @click="goLogin">已有账号？去登录</text>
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
  password: '',
  confirmPassword: '',
  nickName: ''
})

async function handleRegister() {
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
  if (form.password.length < 6 || form.password.length > 20) {
    uni.showToast({ title: '密码长度为6-20位', icon: 'none' })
    return
  }
  if (form.password !== form.confirmPassword) {
    uni.showToast({ title: '两次密码不一致', icon: 'none' })
    return
  }

  loading.value = true
  try {
    const res = await post('/api/auth/register', {
      phone: form.phone,
      password: form.password,
      nickName: form.nickName || undefined
    })

    if (res.code === 200 && res.data) {
      const data = res.data
      userStore.setToken(data.token)
      userStore.setProfile({
        userId: data.userId,
        userName: data.userName,
        nickName: data.nickName,
        phone: data.phone,
        avatar: data.avatar,
        role: data.role
      })

      uni.showToast({ title: '注册成功', icon: 'success' })

      setTimeout(() => {
        if (!userStore.isVerified) {
          uni.reLaunch({ url: '/pages/auth/verify' })
          return
        }
        uni.reLaunch({ url: '/pages/home/index' })
      }, 500)
    } else {
      uni.showToast({ title: res.msg || '注册失败', icon: 'none' })
    }
  } catch (e) {
    uni.showToast({ title: e.message || '注册失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

function goLogin() {
  uni.navigateBack()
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
