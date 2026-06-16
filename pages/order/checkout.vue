<template>
  <view class="page">
    <view class="address-card" @click="chooseAddress">
      <view v-if="selectedAddress" class="address-content">
        <view class="address-title-row">
          <text class="address-name">{{ selectedAddress.contactName }}</text>
          <text class="address-phone">{{ selectedAddress.phone }}</text>
          <text v-if="selectedAddress.isDefault" class="default-tag">默认</text>
        </view>
        <text class="address-detail">{{ formatAddress(selectedAddress) }}</text>
      </view>
      <view v-else class="empty-address">
        <text class="empty-title">请选择收货地址</text>
        <text class="empty-desc">用于确认配送范围和联系人信息</text>
      </view>
      <text class="arrow">›</text>
    </view>

    <view class="section">
      <view class="section-header">
        <text class="section-title">订单商品</text>
        <text class="section-subtitle">{{ orderItems.length }} 件</text>
      </view>
      <view v-for="item in orderItems" :key="itemKey(item)" class="goods-row">
        <view class="goods-info">
          <text class="goods-name">{{ item.name }}</text>
          <text class="goods-spec">{{ item.spec || item.skuName || '默认规格' }}</text>
        </view>
        <view class="goods-price-box">
          <text class="goods-price">¥{{ money(item.price) }}</text>
          <text class="goods-count">x{{ item.quantity }}</text>
        </view>
      </view>
    </view>

    <view class="section amount-section">
      <view class="amount-row">
        <text>商品金额</text>
        <text>¥{{ money(goodsAmount) }}</text>
      </view>
      <view class="amount-row">
        <text>配送费</text>
        <text>¥{{ money(deliveryFee) }}</text>
      </view>
      <view v-if="discountAmount > 0" class="amount-row discount">
        <text>优惠</text>
        <text>-¥{{ money(discountAmount) }}</text>
      </view>
      <view class="amount-total">
        <text>合计</text>
        <text class="total-price">¥{{ money(payAmount) }}</text>
      </view>
    </view>

    <view class="section">
      <text class="section-title">订单备注</text>
      <textarea v-model="remark" class="remark" placeholder="口味、配送等特殊要求，可不填" maxlength="100" />
    </view>

    <view class="bottom-bar">
      <view class="bottom-total">
        <text class="bottom-label">应付</text>
        <text class="bottom-price">¥{{ money(payAmount) }}</text>
      </view>
      <button class="submit-button" :loading="submitting" :disabled="submitting || !orderItems.length" @click="submitOrder">
        提交订单
      </button>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { get, post } from '../../utils/request.js'

const PREVIEW_URL = '/api/orders/preview'
const SUBMIT_URL = '/api/orders'

const selectedAddress = ref(null)
const orderItems = ref([])
const previewData = ref(null)
const remark = ref('')
const submitting = ref(false)

function decodeJson(value) {
  if (!value) return null
  try {
    return JSON.parse(decodeURIComponent(value))
  } catch (error) {
    return null
  }
}

function normalizeItems(items) {
  if (!Array.isArray(items) || !items.length) {
    return [
      {
        productId: 1,
        skuId: 1,
        name: '校园套餐',
        spec: '默认规格',
        price: 18,
        quantity: 1
      }
    ]
  }

  return items.map((item, index) => ({
    productId: item.productId || item.goodsId || item.id || index + 1,
    skuId: item.skuId || item.id || index + 1,
    name: item.name || item.productName || item.goodsName || '商品',
    spec: item.spec || item.skuName || item.specName || '',
    price: Number(item.price || item.salePrice || item.amount || 0),
    quantity: Number(item.quantity || item.count || item.num || 1)
  }))
}

function buildPayload() {
  return {
    addressId: selectedAddress.value?.id,
    remark: remark.value,
    items: orderItems.value.map((item) => ({
      productId: item.productId,
      skuId: item.skuId,
      quantity: item.quantity
    }))
  }
}

function normalizePreview(data) {
  const source = data?.data || data || {}
  previewData.value = source
  if (Array.isArray(source.items) && source.items.length) {
    orderItems.value = normalizeItems(source.items)
  }
}

function getAmount(name, fallback) {
  const source = previewData.value || {}
  const value = source[name]
  return value === undefined || value === null ? fallback : Number(value)
}

const goodsAmount = computed(() => {
  const fallback = orderItems.value.reduce((sum, item) => sum + Number(item.price || 0) * Number(item.quantity || 0), 0)
  return getAmount('goodsAmount', fallback)
})

const deliveryFee = computed(() => getAmount('deliveryFee', getAmount('deliveryAmount', 0)))
const discountAmount = computed(() => getAmount('discountAmount', 0))
const payAmount = computed(() => getAmount('payAmount', goodsAmount.value + deliveryFee.value - discountAmount.value))

function money(value) {
  return Number(value || 0).toFixed(2)
}

function itemKey(item) {
  return `${item.productId || 'p'}-${item.skuId || 's'}-${item.name}`
}

function formatAddress(address) {
  return [address.campusName, address.buildingName, address.detail].filter(Boolean).join(' ')
}

function showError(error, fallback) {
  uni.showToast({
    title: error?.message || fallback,
    icon: 'none'
  })
}

function chooseAddress() {
  uni.navigateTo({
    url: '/pages/address/list?select=1',
    success(res) {
      res.eventChannel.on('selectAddress', (address) => {
        selectedAddress.value = address
        previewOrder(false)
      })
    }
  })
}

async function loadDefaultAddress() {
  try {
    const response = await get('/api/addresses')
    const list = Array.isArray(response) ? response : response?.data || []
    selectedAddress.value = list.find((item) => item.isDefault) || list[0] || null
  } catch (error) {
    showError(error, '地址加载失败')
  }
}

async function previewOrder(showToast = true) {
  if (!selectedAddress.value) return false
  try {
    const response = await post(PREVIEW_URL, buildPayload())
    normalizePreview(response)
    return true
  } catch (error) {
    if (showToast) showError(error, '订单校验失败，请稍后重试')
    return false
  }
}

async function submitOrder() {
  if (!selectedAddress.value) {
    uni.showToast({ title: '请先选择收货地址', icon: 'none' })
    return
  }

  submitting.value = true
  try {
    const valid = await previewOrder(true)
    if (!valid) return

    const response = await post(SUBMIT_URL, buildPayload())
    const order = response?.data || response || {}
    const orderId = order.orderId || order.id || ''
    uni.showToast({ title: '下单成功', icon: 'success' })
    setTimeout(() => {
      uni.navigateTo({ url: `/pages/order/pay?orderId=${orderId}` })
    }, 500)
  } catch (error) {
    showError(error, '提交失败，请检查库存或稍后重试')
  } finally {
    submitting.value = false
  }
}

onLoad((query = {}) => {
  const queryItems = decodeJson(query.items)
  const storageItems = uni.getStorageSync('checkoutItems')
  orderItems.value = normalizeItems(queryItems || storageItems)
  loadDefaultAddress().then(() => previewOrder(false))
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 24rpx 24rpx 160rpx;
  background: #f7f7f7;
  box-sizing: border-box;
}

.address-card,
.section {
  margin-bottom: 24rpx;
  padding: 28rpx;
  border-radius: 24rpx;
  background: #fff;
}

.address-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.address-content,
.empty-address,
.goods-info,
.goods-price-box {
  display: flex;
  flex-direction: column;
}

.address-title-row,
.section-header,
.goods-row,
.amount-row,
.amount-total,
.bottom-bar,
.bottom-total {
  display: flex;
  align-items: center;
}

.address-title-row {
  gap: 16rpx;
  margin-bottom: 12rpx;
}

.address-name,
.section-title {
  color: #222;
  font-size: 32rpx;
  font-weight: 700;
}

.address-phone,
.address-detail,
.empty-desc,
.section-subtitle,
.goods-spec,
.goods-count,
.amount-row {
  color: #777;
  font-size: 26rpx;
}

.default-tag {
  padding: 4rpx 12rpx;
  border-radius: 999rpx;
  color: #ff7a1a;
  background: #fff2e8;
  font-size: 22rpx;
}

.empty-title {
  margin-bottom: 8rpx;
  color: #222;
  font-size: 30rpx;
  font-weight: 600;
}

.arrow {
  color: #bbb;
  font-size: 48rpx;
}

.section-header,
.goods-row,
.amount-row,
.amount-total,
.bottom-bar {
  justify-content: space-between;
}

.goods-row {
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}

.goods-row:last-child {
  border-bottom: 0;
}

.goods-name {
  margin-bottom: 10rpx;
  color: #222;
  font-size: 30rpx;
  font-weight: 600;
}

.goods-price-box {
  align-items: flex-end;
  gap: 8rpx;
}

.goods-price {
  color: #222;
  font-size: 28rpx;
  font-weight: 700;
}

.amount-row {
  margin-bottom: 18rpx;
}

.discount {
  color: #ff7a1a;
}

.amount-total {
  padding-top: 18rpx;
  border-top: 1rpx solid #f0f0f0;
  font-size: 30rpx;
  font-weight: 700;
}

.total-price,
.bottom-price {
  color: #ff7a1a;
  font-size: 36rpx;
  font-weight: 800;
}

.remark {
  width: 100%;
  height: 140rpx;
  margin-top: 18rpx;
  padding: 20rpx;
  border-radius: 16rpx;
  background: #f8f8f8;
  box-sizing: border-box;
  font-size: 28rpx;
}

.bottom-bar {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  padding: 20rpx 24rpx calc(20rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -8rpx 24rpx rgba(0, 0, 0, 0.06);
}

.bottom-total {
  flex-direction: column;
  align-items: flex-start;
}

.bottom-label {
  color: #777;
  font-size: 24rpx;
}

.submit-button {
  width: 300rpx;
  margin: 0;
  border-radius: 999rpx;
  color: #fff;
  background: #ff7a1a;
}
</style>
