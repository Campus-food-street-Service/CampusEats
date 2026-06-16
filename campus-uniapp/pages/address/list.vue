<template>
  <view class="page">
    <view class="header">
      <view>
        <text class="title">收货地址</text>
        <text class="subtitle">最多可保存 10 个常用地址</text>
      </view>
      <button class="add-btn" @click="goEdit()">新增</button>
    </view>

    <view v-if="loading" class="state-card">
      <text class="state-title">正在加载地址...</text>
    </view>

    <view v-else-if="addresses.length === 0" class="empty-card">
      <text class="empty-icon">📍</text>
      <text class="empty-title">暂无收货地址</text>
      <text class="empty-desc">添加宿舍、教学楼或手动地图选点地址</text>
      <button class="primary-btn" @click="goEdit()">添加地址</button>
    </view>

    <view v-else class="address-list">
      <view v-for="item in addresses" :key="item.id" class="address-card" @click="selectForCheckout(item)">
        <view class="card-main">
          <view class="contact-row">
            <text class="contact-name">{{ item.contactName }}</text>
            <text class="contact-phone">{{ item.phone }}</text>
            <text v-if="item.isDefault" class="default-tag">默认</text>
          </view>
          <text class="address-text">{{ formatAddress(item) }}</text>
        </view>

        <view class="card-actions" @click.stop>
          <button v-if="!item.isDefault" class="link-btn" @click="setDefault(item)">设默认</button>
          <button class="link-btn" @click="goEdit(item.id)">编辑</button>
          <button class="link-btn danger" @click="removeAddress(item)">删除</button>
        </view>
      </view>
    </view>

    <view class="bottom-safe"></view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onPullDownRefresh, onShow } from '@dcloudio/uni-app'
import { get, post, put, request } from '../../utils/request.js'

const loading = ref(false)
const addresses = ref([])
const fromCheckout = ref(false)

function normalizeList(res) {
  const data = res?.data ?? res
  if (Array.isArray(data)) return data
  return data?.rows || data?.records || data?.list || []
}

function formatAddress(item) {
  return [item.campusName, item.buildingName, item.detail].filter(Boolean).join(' ')
}

async function loadAddresses() {
  loading.value = true
  try {
    const res = await get('/api/address/list')
    addresses.value = normalizeList(res)
  } catch (err) {
    uni.showToast({ title: err.message || '地址加载失败', icon: 'none' })
  } finally {
    loading.value = false
    uni.stopPullDownRefresh()
  }
}

function goEdit(id) {
  const params = []
  if (id) params.push(`id=${id}`)
  if (fromCheckout.value) params.push('from=checkout')
  uni.navigateTo({ url: `/pages/address/edit${params.length ? `?${params.join('&')}` : ''}` })
}

function selectForCheckout(item) {
  if (!fromCheckout.value) return
  uni.setStorageSync('checkoutSelectedAddress', item)
  uni.navigateBack()
}

async function setDefault(item) {
  try {
    await put(`/api/address/${item.id}/default`)
  } catch (_) {
    await post(`/api/address/${item.id}/default`)
  }
  uni.showToast({ title: '已设为默认', icon: 'success' })
  loadAddresses()
}

function removeAddress(item) {
  uni.showModal({
    title: '删除地址',
    content: `确认删除 ${item.contactName} 的地址吗？`,
    success: async (res) => {
      if (!res.confirm) return
      try {
        await request({ url: `/api/address/${item.id}`, method: 'DELETE' })
        uni.showToast({ title: '已删除', icon: 'success' })
        loadAddresses()
      } catch (err) {
        uni.showToast({ title: err.message || '删除失败', icon: 'none' })
      }
    }
  })
}

onLoad((options) => {
  fromCheckout.value = options?.from === 'checkout'
})

onShow(loadAddresses)
onPullDownRefresh(loadAddresses)
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 28rpx;
  box-sizing: border-box;
  background: #f7f7f7;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24rpx;
}

.title {
  display: block;
  font-size: 40rpx;
  font-weight: 800;
  color: #1f1f1f;
}

.subtitle {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #888;
}

.add-btn,
.primary-btn {
  margin: 0;
  padding: 18rpx 34rpx;
  border: none;
  border-radius: 999rpx;
  background: #ff7a1a;
  color: #fff;
  font-size: 27rpx;
  font-weight: 700;
}

button::after {
  border: none;
}

.state-card,
.empty-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
  margin-top: 120rpx;
  padding: 56rpx 32rpx;
  border-radius: 28rpx;
  background: #fff;
  text-align: center;
}

.state-title,
.empty-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #1f1f1f;
}

.empty-icon {
  font-size: 72rpx;
}

.empty-desc {
  font-size: 25rpx;
  color: #999;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.address-card {
  padding: 28rpx;
  border-radius: 24rpx;
  background: #fff;
  box-shadow: 0 8rpx 28rpx rgba(0, 0, 0, 0.04);
}

.card-main {
  padding-bottom: 22rpx;
  border-bottom: 1rpx solid #f1f1f1;
}

.contact-row {
  display: flex;
  align-items: center;
  gap: 14rpx;
  margin-bottom: 10rpx;
}

.contact-name {
  font-size: 31rpx;
  font-weight: 800;
  color: #1f1f1f;
}

.contact-phone {
  font-size: 26rpx;
  color: #666;
}

.default-tag {
  padding: 3rpx 12rpx;
  border-radius: 8rpx;
  background: #fff1e8;
  color: #ff7a1a;
  font-size: 21rpx;
}

.address-text {
  font-size: 26rpx;
  line-height: 1.55;
  color: #555;
}

.card-actions {
  display: flex;
  justify-content: flex-end;
  gap: 14rpx;
  padding-top: 18rpx;
}

.link-btn {
  margin: 0;
  padding: 8rpx 10rpx;
  background: transparent;
  color: #666;
  font-size: 25rpx;
  line-height: 1.4;
}

.danger {
  color: #e84d4f;
}

.bottom-safe {
  height: calc(30rpx + env(safe-area-inset-bottom));
}
</style>
