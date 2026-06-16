<template>
  <view class="page">
    <view class="tab-bar">
      <view
        v-for="tab in tabs"
        :key="tab.value"
        class="tab-item"
        :class="{ 'tab-item--active': activeStatus === tab.value }"
        @click="switchTab(tab.value)"
      >
        <text class="tab-text">{{ tab.label }}</text>
      </view>
    </view>

    <view v-if="loading" class="state-card">
      <text class="state-title">加载中…</text>
    </view>

    <view v-else-if="couponList.length === 0" class="state-card">
      <text class="state-icon">{{ activeStatus === '1' ? '🎫' : activeStatus === '2' ? '📋' : '⏰' }}</text>
      <text class="state-title">{{ emptyTitle }}</text>
      <text class="state-desc">{{ emptyDesc }}</text>
      <button v-if="activeStatus === '1'" class="state-button" @click="goCouponCenter">去领券</button>
    </view>

    <view v-else class="coupon-list">
      <view v-for="item in couponList" :key="item.id" class="coupon-card" :class="{ 'coupon-card--disabled': item.status !== '1' }">
        <view class="coupon-left" :class="'coupon-left--' + (item.couponType || 'FULL_REDUCTION')">
          <text class="coupon-value">{{ formatValue(item) }}</text>
          <text class="coupon-unit">{{ formatUnit(item) }}</text>
        </view>
        <view class="coupon-right">
          <text class="coupon-name">{{ item.couponName || '优惠券' }}</text>
          <view class="coupon-meta">
            <text class="coupon-condition">{{ formatCondition(item) }}</text>
          </view>
          <view class="coupon-footer">
            <text class="coupon-time">{{ formatDate(item.receiveTime) }}</text>
            <view class="coupon-status">
              <text v-if="item.status === '1'" class="status-tag status-tag--usable">未使用</text>
              <text v-else-if="item.status === '2'" class="status-tag status-tag--used">已使用</text>
              <text v-else-if="item.status === '3'" class="status-tag status-tag--expired">已过期</text>
            </view>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { get } from '../../utils/request.js'

const loading = ref(true)
const couponList = ref([])
const activeStatus = ref('1')

const emptyTitle = computed(() => {
  if (activeStatus.value === '1') return '还没有优惠券'
  if (activeStatus.value === '2') return '还没使用过优惠券'
  return '没有过期的优惠券'
})
const emptyDesc = computed(() => {
  if (activeStatus.value === '1') return '去领券中心看看，好券等你拿'
  if (activeStatus.value === '2') return '用过的优惠券会出现在这里'
  return '过期的优惠券会出现在这里'
})

const tabs = [
  { label: '未使用', value: '1' },
  { label: '已使用', value: '2' },
  { label: '已过期', value: '3' }
]

onShow(() => {
  loadCoupons()
})

function switchTab(status) {
  activeStatus.value = status
  loadCoupons()
}

async function loadCoupons() {
  loading.value = true
  try {
    const res = await get('/api/coupon/my', { status: activeStatus.value })
    const data = res?.data ?? res
    const list = Array.isArray(data) ? data : (data?.rows || data?.records || data?.list || [])
    couponList.value = list
  } catch (err) {
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

function formatValue(item) {
  const val = item.couponDiscountValue || item.discountValue || 0
  if (item.couponType === 'DISCOUNT' || item.type === 'DISCOUNT') {
    return val
  }
  return Number(val).toFixed(0)
}

function formatUnit(item) {
  const type = item.couponType || item.type
  switch (type) {
    case 'FULL_REDUCTION': return '元'
    case 'DISCOUNT': return '折'
    case 'NO_THRESHOLD': return '元'
    default: return ''
  }
}

function formatCondition(item) {
  const type = item.couponType || item.type
  const minAmt = item.couponMinAmount || item.minAmount || 0
  switch (type) {
    case 'FULL_REDUCTION': return `满${Number(minAmt).toFixed(0)}元可用`
    case 'DISCOUNT': return minAmt ? `满${Number(minAmt).toFixed(0)}元可用` : '无门槛'
    case 'NO_THRESHOLD': return '无门槛'
    default: return ''
  }
}

function formatDate(val) {
  if (!val) return ''
  return val.replace('T', ' ').substring(0, 10)
}

function goCouponCenter() {
  uni.navigateTo({ url: '/pages/coupon/index' })
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f7f7f7;
  box-sizing: border-box;
}

.tab-bar {
  display: flex;
  background: #fff;
  padding: 0 28rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.tab-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 28rpx 0;
  position: relative;
}

.tab-item--active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 48rpx;
  height: 6rpx;
  border-radius: 3rpx;
  background: #ff7a1a;
}

.tab-text {
  font-size: 30rpx;
  color: #666;
  font-weight: 600;
}

.tab-item--active .tab-text {
  color: #ff7a1a;
}

.state-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
  margin-top: 120rpx;
  padding: 56rpx 36rpx;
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

.state-button {
  margin-top: 16rpx;
  padding: 20rpx 48rpx;
  background: #ff7a1a;
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
  border: none;
  border-radius: 48rpx;
}

button::after {
  border: none;
}

.coupon-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  padding: 24rpx 28rpx;
}

.coupon-card {
  display: flex;
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}

.coupon-card--disabled {
  opacity: 0.55;
}

.coupon-left {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 200rpx;
  min-height: 180rpx;
  padding: 24rpx 16rpx;
  color: #fff;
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

.coupon-meta {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.coupon-condition {
  font-size: 22rpx;
  color: #ff7a1a;
  font-weight: 600;
}

.coupon-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 4rpx;
}

.coupon-time {
  font-size: 20rpx;
  color: #bbb;
}

.status-tag {
  font-size: 22rpx;
  padding: 4rpx 16rpx;
  border-radius: 20rpx;
  font-weight: 600;
}

.status-tag--usable {
  color: #ff7a1a;
  background: #fff4ed;
}

.status-tag--used {
  color: #999;
  background: #f5f5f5;
}

.status-tag--expired {
  color: #bbb;
  background: #f5f5f5;
}
</style>
