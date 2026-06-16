<template>
  <view class="page">
    <view v-if="loading" class="state-card">地址加载中...</view>
    <view v-else-if="!addresses.length" class="state-card">
      <text class="state-title">暂无收货地址</text>
      <text class="state-desc">添加后即可在结算页选择配送地址</text>
    </view>

    <view v-for="address in addresses" :key="address.id" class="address-card" @click="selectAddress(address)">
      <view class="address-main">
        <view class="top-row">
          <text class="name">{{ address.contactName }}</text>
          <text class="phone">{{ address.phone }}</text>
          <text v-if="address.isDefault" class="default-tag">默认</text>
        </view>
        <text class="detail">{{ formatAddress(address) }}</text>
      </view>

      <view class="actions" @click.stop>
        <button v-if="!address.isDefault" class="small-button ghost" size="mini" @click="setDefault(address)">设默认</button>
        <button class="small-button ghost" size="mini" @click="editAddress(address)">编辑</button>
        <button class="small-button danger" size="mini" @click="deleteAddress(address)">删除</button>
      </view>
    </view>

    <button class="add-button" type="primary" @click="addAddress">新增地址</button>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import request, { get } from '../../utils/request.js'

const addresses = ref([])
const loading = ref(false)
const selectMode = ref(false)

function normalizeList(response) {
  return Array.isArray(response) ? response : response?.data || []
}

function formatAddress(address) {
  return [address.campusName, address.buildingName, address.detail].filter(Boolean).join(' ')
}

function showError(error, fallback) {
  uni.showToast({ title: error?.message || fallback, icon: 'none' })
}

async function loadAddresses() {
  loading.value = true
  try {
    addresses.value = normalizeList(await get('/api/addresses'))
  } catch (error) {
    showError(error, '地址列表加载失败')
  } finally {
    loading.value = false
  }
}

function selectAddress(address) {
  if (!selectMode.value) return
  const pages = getCurrentPages()
  const current = pages[pages.length - 1]
  const eventChannel = current?.getOpenerEventChannel?.()
  eventChannel?.emit('selectAddress', address)
  uni.navigateBack()
}

function addAddress() {
  uni.navigateTo({ url: '/pages/address/edit' })
}

function editAddress(address) {
  uni.navigateTo({ url: `/pages/address/edit?id=${address.id}` })
}

async function setDefault(address) {
  try {
    await request({ url: `/api/addresses/${address.id}/default`, method: 'PUT' })
    uni.showToast({ title: '已设为默认', icon: 'success' })
    loadAddresses()
  } catch (error) {
    showError(error, '设置默认地址失败')
  }
}

function deleteAddress(address) {
  uni.showModal({
    title: '删除地址',
    content: `确认删除 ${address.contactName} 的地址吗？`,
    success: async (res) => {
      if (!res.confirm) return
      try {
        await request({ url: `/api/addresses/${address.id}`, method: 'DELETE' })
        uni.showToast({ title: '已删除', icon: 'success' })
        loadAddresses()
      } catch (error) {
        showError(error, '删除地址失败')
      }
    }
  })
}

onLoad((query = {}) => {
  selectMode.value = query.select === '1'
})

onShow(() => {
  loadAddresses()
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 24rpx 24rpx 140rpx;
  background: #f7f7f7;
  box-sizing: border-box;
}

.state-card,
.address-card {
  margin-bottom: 24rpx;
  padding: 28rpx;
  border-radius: 24rpx;
  background: #fff;
}

.state-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  color: #777;
}

.state-title {
  color: #222;
  font-size: 32rpx;
  font-weight: 700;
}

.state-desc,
.phone,
.detail {
  color: #777;
  font-size: 26rpx;
}

.top-row,
.actions {
  display: flex;
  align-items: center;
}

.top-row {
  gap: 16rpx;
  margin-bottom: 14rpx;
}

.name {
  color: #222;
  font-size: 32rpx;
  font-weight: 700;
}

.default-tag {
  padding: 4rpx 12rpx;
  border-radius: 999rpx;
  color: #ff7a1a;
  background: #fff2e8;
  font-size: 22rpx;
}

.actions {
  justify-content: flex-end;
  gap: 16rpx;
  margin-top: 24rpx;
}

.small-button {
  margin: 0;
  padding: 0 18rpx;
  border-radius: 999rpx;
  font-size: 24rpx;
}

.ghost {
  color: #ff7a1a;
  background: #fff6ef;
}

.danger {
  color: #e54d42;
  background: #fff1f0;
}

.add-button {
  position: fixed;
  right: 24rpx;
  bottom: calc(24rpx + env(safe-area-inset-bottom));
  left: 24rpx;
  border-radius: 999rpx;
  background: #ff7a1a;
}
</style>
