<template>
  <view class="page">
    <text class="title">我的</text>
    <view class="card">
      <text class="name">{{ userStore.isLoggedIn ? '已登录用户' : '游客' }}</text>
      <text class="meta">Token 状态：{{ userStore.isLoggedIn ? '已保存' : '未登录' }}</text>
      <text class="meta">学号认证：{{ userStore.isVerified ? '已认证' : '未认证' }}</text>
    </view>

    <button v-if="!userStore.isLoggedIn" class="button" type="primary" @click="goLogin">去登录</button>
    <button v-else-if="!userStore.isVerified" class="button" type="primary" @click="goVerify">去学号认证</button>
    <button v-else class="button" type="primary" @click="goHome">返回首页</button>

    <view class="menu-list">
      <view class="menu-item" @click="goCouponCenter">
        <text class="menu-item-icon">🎫</text>
        <text class="menu-item-text">领券中心</text>
        <text class="menu-item-arrow">›</text>
      </view>
      <view class="menu-item" @click="goMyCoupons">
        <text class="menu-item-icon">🎟</text>
        <text class="menu-item-text">我的优惠券</text>
        <text class="menu-item-arrow">›</text>
      </view>
      <view class="menu-item" @click="goFavorites">
        <text class="menu-item-icon">♥</text>
        <text class="menu-item-text">我的收藏</text>
        <text class="menu-item-arrow">›</text>
      </view>
      <view class="menu-item" @click="goAddress">
        <text class="menu-item-icon">📍</text>
        <text class="menu-item-text">收货地址</text>
        <text class="menu-item-arrow">›</text>
      </view>
    </view>

    <button class="button secondary" @click="handleLogout">退出登录</button>
  </view>
</template>

<script setup>
import { useUserStore } from '../../stores/user.js'

const userStore = useUserStore()

function goLogin() {
  uni.reLaunch({ url: '/pages/login/index' })
}

function goVerify() {
  uni.reLaunch({ url: '/pages/auth/verify' })
}

function goHome() {
  uni.switchTab({ url: '/pages/home/index' })
}

function goFavorites() {
  uni.navigateTo({ url: '/pages/favorites/index' })
}

function goCouponCenter() {
  uni.navigateTo({ url: '/pages/coupon/index' })
}

function goMyCoupons() {
  uni.navigateTo({ url: '/pages/coupon/my' })
}

function goAddress() {
  uni.navigateTo({ url: '/pages/address/list' })
}

function handleLogout() {
  userStore.logout()
  uni.showToast({ title: '已退出', icon: 'none' })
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
  display: flex;
  flex-direction: column;
  gap: 12rpx;
  margin-bottom: 28rpx;
  padding: 32rpx;
  border-radius: 24rpx;
  background: #fff;
}

.name {
  font-size: 34rpx;
  font-weight: 700;
}

.meta {
  color: #666;
  font-size: 26rpx;
}

.button {
  margin-top: 20rpx;
}

.secondary {
  color: #ff6b35;
  background: #fff4ed;
}

.menu-list {
  margin-top: 28rpx;
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 28rpx 32rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-item-icon {
  font-size: 32rpx;
  color: #ff6b35;
  margin-right: 16rpx;
}

.menu-item-text {
  flex: 1;
  font-size: 30rpx;
  color: #222;
  font-weight: 600;
}

.menu-item-arrow {
  font-size: 36rpx;
  color: #ccc;
  font-weight: 700;
}
</style>
