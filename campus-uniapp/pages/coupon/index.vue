<template>
  <view class="page">
    <view v-if="loading" class="state-card">
      <text class="state-title">加载中…</text>
    </view>

    <view v-else-if="couponList.length === 0" class="state-card">
      <text class="state-icon">🎫</text>
      <text class="state-title">暂无可领取的优惠券</text>
      <text class="state-desc">去看看有没有喜欢的店铺吧</text>
    </view>

    <view v-else class="coupon-list">
      <view v-for="item in couponList" :key="item.id" class="coupon-card">
        <view class="coupon-left" :class="'coupon-left--' + item.type">
          <text class="coupon-value">{{ formatValue(item) }}</text>
          <text class="coupon-unit">{{ formatUnit(item) }}</text>
        </view>
        <view class="coupon-right">
          <text class="coupon-name">{{ item.name }}</text>
          <text v-if="item.description" class="coupon-desc">{{ item.description }}</text>
          <view class="coupon-meta">
            <text class="coupon-condition">{{ formatCondition(item) }}</text>
            <text class="coupon-time">{{ formatDate(item.startTime) }} - {{ formatDate(item.endTime) }}</text>
          </view>
          <view class="coupon-action">
            <text class="coupon-stock">剩余 {{ item.remainingQuantity }} 张</text>
            <button
              class="claim-btn"
              :class="{ 'claim-btn--done': claimedIds.has(item.id) }"
              :disabled="claimedIds.has(item.id)"
              @click="claimCoupon(item)"
            >
              {{ claimedIds.has(item.id) ? '已领取' : '立即领取' }}
            </button>
          </view>
        </view>
      </view>
    </view>

    <view class="bottom-link" @click="goMyCoupons">
      <text class="bottom-link-text">查看我的优惠券 ›</text>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { get, post } from '../../utils/request.js'

const loading = ref(true)
const couponList = ref([])
const claimedIds = ref(new Set())

onShow(() => {
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const [availableRes, myRes] = await Promise.all([
      get('/api/coupon/available'),
      get('/api/coupon/my', { status: '1' })
    ])
    const available = (availableRes?.data ?? availableRes) || []
    const myCoupons = (myRes?.data ?? myRes) || []
    const list = Array.isArray(available) ? available : (available?.rows || [])

    const myCouponIds = new Set()
    const myData = Array.isArray(myCoupons) ? myCoupons : (myCoupons?.rows || [])
    myData.forEach(uc => myCouponIds.add(uc.couponId))

    couponList.value = list
    claimedIds.value = myCouponIds
  } catch (err) {
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

async function claimCoupon(item) {
  if (claimedIds.value.has(item.id)) return
  try {
    await post(`/api/coupon/${item.id}/claim`)
    claimedIds.value = new Set([...claimedIds.value, item.id])
    item.remainingQuantity = Math.max(0, (item.remainingQuantity || 0) - 1)
    uni.showToast({ title: '领取成功', icon: 'success' })
  } catch (err) {
    uni.showToast({ title: err.message || '领取失败', icon: 'none' })
  }
}

function formatValue(item) {
  if (item.type === 'DISCOUNT') {
    return item.discountValue
  }
  return Number(item.discountValue).toFixed(0)
}

function formatUnit(item) {
  switch (item.type) {
    case 'FULL_REDUCTION': return '元'
    case 'DISCOUNT': return '折'
    case 'NO_THRESHOLD': return '元'
    default: return ''
  }
}

function formatCondition(item) {
  switch (item.type) {
    case 'FULL_REDUCTION': return `满${Number(item.minAmount).toFixed(0)}元可用`
    case 'DISCOUNT': return item.minAmount ? `满${Number(item.minAmount).toFixed(0)}元可用` : '无门槛'
    case 'NO_THRESHOLD': return '无门槛'
    default: return ''
  }
}

function formatDate(val) {
  if (!val) return ''
  return val.replace('T', ' ').substring(0, 10)
}

function goMyCoupons() {
  uni.navigateTo({ url: '/pages/coupon/my' })
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f7f7f7;
  padding: 24rpx 28rpx 140rpx;
  box-sizing: border-box;
}

.state-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
  margin-top: 160rpx;
  padding: 56rpx 36rpx;
  border-radius: 32rpx;
  background: #fff;
  text-align: center;
}

.state-icon {
  font-size: 72rpx;
}

.state-title {
  font-size: 34rpx;
  font-weight: 700;
  color: #1f1f1f;
}

.state-desc {
  font-size: 26rpx;
  color: #999;
}

.coupon-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.coupon-card {
  display: flex;
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}

.coupon-left {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 200rpx;
  min-height: 200rpx;
  padding: 24rpx 16rpx;
  color: #fff;
  position: relative;
}

.coupon-left::after {
  content: '';
  position: absolute;
  right: -12rpx;
  top: 0;
  bottom: 0;
  width: 24rpx;
  background: radial-gradient(circle at left, #f7f7f7 12rpx, transparent 12rpx) 0 0 / 24rpx 24rpx;
}

.coupon-left--FULL_REDUCTION {
  background: linear-gradient(135deg, #ff7a1a, #ff5722);
}

.coupon-left--DISCOUNT {
  background: linear-gradient(135deg, #4caf50, #2e7d32);
}

.coupon-left--NO_THRESHOLD {
  background: linear-gradient(135deg, #e91e63, #c2185b);
}

.coupon-value {
  font-size: 56rpx;
  font-weight: 800;
  line-height: 1.1;
}

.coupon-unit {
  font-size: 24rpx;
  margin-top: 4rpx;
  opacity: 0.9;
}

.coupon-right {
  flex: 1;
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.coupon-name {
  font-size: 30rpx;
  font-weight: 700;
  color: #1f1f1f;
}

.coupon-desc {
  font-size: 24rpx;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.coupon-meta {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
  margin-top: 4rpx;
}

.coupon-condition {
  font-size: 22rpx;
  color: #ff7a1a;
  font-weight: 600;
}

.coupon-time {
  font-size: 20rpx;
  color: #bbb;
}

.coupon-action {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 8rpx;
}

.coupon-stock {
  font-size: 22rpx;
  color: #999;
}

.claim-btn {
  margin: 0;
  padding: 10rpx 32rpx;
  background: #ff7a1a;
  color: #fff;
  font-size: 24rpx;
  font-weight: 600;
  border: none;
  border-radius: 40rpx;
  line-height: 1.4;
}

.claim-btn[disabled] {
  background: #e0e0e0;
  color: #999;
}

.claim-btn--done {
  background: #e0e0e0;
  color: #999;
}

button::after {
  border: none;
}

.bottom-link {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 28rpx 0 calc(28rpx + env(safe-area-inset-bottom));
  background: #fff;
  text-align: center;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.bottom-link-text {
  font-size: 30rpx;
  color: #ff7a1a;
  font-weight: 600;
}
</style>
