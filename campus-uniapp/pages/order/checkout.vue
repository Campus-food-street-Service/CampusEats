<template>
  <view class="page">
    <!-- Loading -->
    <view v-if="loading" class="state-card">
      <text class="state-icon">⏳</text>
      <text class="state-title">正在加载订单信息…</text>
    </view>

    <!-- Error -->
    <view v-else-if="error" class="state-card">
      <text class="state-icon">😵</text>
      <text class="state-title">加载失败</text>
      <text class="state-desc">{{ error }}</text>
      <button class="state-button" @click="loadPreview">重新加载</button>
    </view>

    <!-- Content -->
    <view v-else class="content">
      <!-- Address -->
      <view class="section-card address-card" @click="openAddressPicker">
        <view class="address-left">
          <text class="address-icon">📍</text>
          <view class="address-info">
            <view class="address-contact">
              <text class="contact-name">{{ address.contactName || '请选择收货地址' }}</text>
              <text v-if="address.contactPhone" class="contact-phone">{{ address.contactPhone }}</text>
            </view>
            <text v-if="address.fullAddress" class="address-detail">{{ address.fullAddress }}</text>
            <text v-else class="address-placeholder">点击选择收货地址</text>
          </view>
        </view>
        <text class="address-arrow">›</text>
      </view>

      <!-- Shop Groups -->
      <view v-for="shop in preview.shops" :key="shop.shopId" class="section-card shop-card">
        <view class="shop-head">
          <image v-if="shop.shopLogo" :src="shop.shopLogo" class="shop-logo" mode="aspectFill" />
          <view v-else class="shop-logo shop-logo--placeholder">
            <text>{{ shop.shopName ? shop.shopName.charAt(0) : '店' }}</text>
          </view>
          <text class="shop-name">{{ shop.shopName }}</text>
        </view>

        <view v-for="item in shop.items" :key="item.cartId" class="item">
          <image v-if="item.productImage" :src="item.productImage" class="item-img" mode="aspectFill" />
          <view v-else class="item-img item-img--placeholder">
            <text>餐</text>
          </view>
          <view class="item-body">
            <text class="item-name">{{ item.productName }}</text>
            <text v-if="item.specCombination" class="item-spec">{{ item.specCombination }}</text>
          </view>
          <view class="item-right">
            <text class="item-price">¥{{ money(item.unitPrice) }}</text>
            <text class="item-qty">x{{ item.quantity }}</text>
          </view>
        </view>

        <view class="shop-total">
          <text class="total-label">小计</text>
          <text class="total-amount">¥{{ money(shop.shopTotal) }}</text>
        </view>

        <view class="shop-remark">
          <textarea v-model="shopRemarks[shop.shopId]" class="remark-input" :placeholder="`${shop.shopName} 备注（选填）`" maxlength="100" />
        </view>
      </view>

      <!-- Coupon -->
      <view class="section-card coupon-card-checkout" @click="showCouponPicker = true">
        <view class="coupon-checkout-left">
          <text class="coupon-checkout-icon">🎫</text>
          <text class="coupon-checkout-label">优惠券</text>
        </view>
        <view class="coupon-checkout-right">
          <text v-if="selectedCoupon" class="coupon-checkout-discount">-¥{{ money(couponDiscount) }}</text>
          <text v-else-if="availableCoupons.length > 0" class="coupon-checkout-count">{{ availableCoupons.length }}张可用</text>
          <text v-else class="coupon-checkout-empty">暂无可用</text>
          <text class="coupon-checkout-arrow">›</text>
        </view>
      </view>

      <!-- Amount Summary -->
      <view class="section-card amount-card">
        <view class="amount-row">
          <text class="amount-label">商品金额</text>
          <text class="amount-value">¥{{ money(preview.totalAmount) }}</text>
        </view>
        <view class="amount-row">
          <text class="amount-label">配送费</text>
          <text class="amount-value">¥{{ money(preview.deliveryFee) }}</text>
        </view>
        <view v-if="couponDiscount > 0" class="amount-row amount-row--discount">
          <text class="amount-label">优惠券</text>
          <text class="amount-value discount">-¥{{ money(couponDiscount) }}</text>
        </view>
        <view v-if="preview.discountAmount > 0" class="amount-row amount-row--discount">
          <text class="amount-label">优惠</text>
          <text class="amount-value discount">-¥{{ money(preview.discountAmount) }}</text>
        </view>
      </view>

      <!-- Submit Bar -->
      <view class="submit-bar">
        <view class="submit-left">
          <text class="submit-label">合计</text>
          <view class="submit-price-box">
            <text class="submit-symbol">¥</text>
            <text class="submit-price">{{ priceInteger }}</text>
            <text class="submit-decimal">.{{ priceDecimal }}</text>
          </view>
        </view>
        <button class="submit-btn" :disabled="submitting || !address.addressId" @click="submitOrder">
          {{ submitting ? '提交中…' : '提交订单' }}
        </button>
      </view>
    </view>

    <!-- Address Picker Popup -->
    <view v-if="showAddressPicker" class="overlay" @click="showAddressPicker = false">
      <view class="address-sheet" @click.stop>
        <view class="sheet-head">
          <text class="sheet-title">选择收货地址</text>
          <text class="sheet-close" @click="showAddressPicker = false">✕</text>
        </view>
        <view class="sheet-actions">
          <button class="sheet-action-btn" @click="goAddressList">管理地址</button>
          <button class="sheet-action-btn primary" @click="goAddressEdit">新增地址</button>
        </view>
        <scroll-view class="sheet-body" scroll-y>
          <view v-if="addressList.length === 0" class="sheet-empty">
            <text>暂无收货地址</text>
          </view>
          <view
            v-for="addr in addressList"
            :key="addr.id"
            class="addr-item"
            :class="address.addressId === addr.id ? 'addr-item--active' : ''"
            @click="selectAddress(addr)"
          >
            <view class="addr-top">
              <text class="addr-name">{{ addr.contactName }}</text>
              <text class="addr-phone">{{ addr.phone }}</text>
              <text v-if="addr.isDefault" class="addr-tag">默认</text>
            </view>
            <text class="addr-text">{{ formatAddress(addr) }}</text>
            <view v-if="address.addressId === addr.id" class="addr-check">
              <text>✓</text>
            </view>
          </view>
        </scroll-view>
      </view>
    </view>

    <!-- Coupon Picker Popup -->
    <view v-if="showCouponPicker" class="overlay" @click="showCouponPicker = false">
      <view class="address-sheet" @click.stop>
        <view class="sheet-head">
          <text class="sheet-title">选择优惠券</text>
          <text class="sheet-close" @click="showCouponPicker = false">✕</text>
        </view>
        <scroll-view class="sheet-body" scroll-y>
          <view v-if="availableCoupons.length === 0" class="sheet-empty">
            <text>暂无可用优惠券</text>
          </view>
          <view
            class="coupon-pick-item"
            :class="{ 'coupon-pick-item--active': selectedCoupon?.id === uc.id }"
            v-for="uc in availableCoupons"
            :key="uc.id"
            @click="pickCoupon(uc)"
          >
            <view class="coupon-pick-value" :class="'coupon-pick-value--' + (uc.couponType || 'FULL_REDUCTION')">
              <text class="coupon-pick-num">{{ formatCouponVal(uc) }}</text>
              <text class="coupon-pick-unit">{{ formatCouponUnit(uc) }}</text>
            </view>
            <view class="coupon-pick-info">
              <text class="coupon-pick-name">{{ uc.couponName || '优惠券' }}</text>
              <text class="coupon-pick-cond">{{ formatCouponCond(uc) }}</text>
            </view>
            <view v-if="selectedCoupon?.id === uc.id" class="coupon-pick-check">
              <text>✓</text>
            </view>
          </view>
          <view class="coupon-pick-item coupon-pick-item--none" @click="pickCoupon(null)">
            <text class="coupon-pick-none-text">不使用优惠券</text>
            <view v-if="!selectedCoupon" class="coupon-pick-check">
              <text>✓</text>
            </view>
          </view>
        </scroll-view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { get, post } from '../../utils/request.js'

const loading = ref(true)
const error = ref('')
const submitting = ref(false)
const remark = ref('')
const shopRemarks = ref({})
const showAddressPicker = ref(false)
const showCouponPicker = ref(false)
const pageCartItemIds = ref([])
const selectedCoupon = ref(null)
const couponDiscount = ref(0)
const availableCoupons = ref([])

const preview = ref({
  shops: [],
  totalAmount: 0,
  deliveryFee: 0,
  discountAmount: 0,
  payAmount: 0,
  totalQuantity: 0,
  defaultAddress: null
})

const address = ref({
  addressId: null,
  contactName: '',
  contactPhone: '',
  fullAddress: ''
})

const addressList = ref([])

const priceParts = computed(() => {
  const base = (preview.value.payAmount || 0) - couponDiscount.value
  const amount = Math.max(0, base)
  const fixed = Number(amount).toFixed(2)
  const [intPart, decPart] = fixed.split('.')
  return { intPart: intPart || '0', decPart: decPart || '00' }
})

const priceInteger = computed(() => priceParts.value.intPart)
const priceDecimal = computed(() => priceParts.value.decPart)

function money(val) {
  if (val === null || val === undefined) return '0.00'
  return Number(val).toFixed(2)
}

async function loadPreview() {
  loading.value = true
  error.value = ''
  try {
    const res = await post('/api/order/preview')
    const data = res?.data ?? res
    preview.value = data

    if (data.defaultAddress) {
      address.value = {
        addressId: data.defaultAddress.addressId,
        contactName: data.defaultAddress.contactName || '',
        contactPhone: data.defaultAddress.contactPhone || '',
        fullAddress: data.defaultAddress.fullAddress || ''
      }
    }

    loadAddresses()
    loadCoupons()
  } catch (err) {
    error.value = err.message || '加载失败'
  } finally {
    loading.value = false
  }
}

async function loadAddresses() {
  try {
    const res = await get('/api/address/list')
    const data = res?.data ?? res
    const list = Array.isArray(data) ? data : (data?.rows || data?.records || data?.list || [])
    addressList.value = list
  } catch (_) {
    // silently fail
  }
}

function selectAddress(addr) {
  address.value = {
    addressId: addr.id,
    contactName: addr.contactName || '',
    contactPhone: addr.phone || '',
    fullAddress: formatAddress(addr)
  }
  showAddressPicker.value = false
}

function formatAddress(addr) {
  return [addr.campusName, addr.buildingName, addr.detail].filter(Boolean).join(' ')
}

function openAddressPicker() {
  showAddressPicker.value = true
  loadAddresses()
}

function goAddressList() {
  showAddressPicker.value = false
  uni.navigateTo({ url: '/pages/address/list?from=checkout' })
}

function goAddressEdit() {
  showAddressPicker.value = false
  uni.navigateTo({ url: '/pages/address/edit?from=checkout' })
}

function applyStoredAddress() {
  const selected = uni.getStorageSync('checkoutSelectedAddress')
  if (!selected || !selected.id) return
  selectAddress(selected)
  uni.removeStorageSync('checkoutSelectedAddress')
}

async function loadCoupons() {
  try {
    const res = await get('/api/coupon/my', { status: '1' })
    const data = res?.data ?? res
    const list = Array.isArray(data) ? data : (data?.rows || data?.records || data?.list || [])
    const totalAmount = preview.value.totalAmount || 0
    availableCoupons.value = list.filter(uc => {
      const minAmt = uc.couponMinAmount || uc.minAmount || 0
      return totalAmount >= Number(minAmt)
    })
  } catch (_) {
    availableCoupons.value = []
  }
}

async function pickCoupon(uc) {
  if (!uc) {
    selectedCoupon.value = null
    couponDiscount.value = 0
    showCouponPicker.value = false
    return
  }
  try {
    const res = await post('/api/coupon/verify', {
      userCouponId: uc.id,
      orderAmount: preview.value.totalAmount || 0
    })
    const data = res?.data ?? res
    couponDiscount.value = Number(data.discount) || 0
    selectedCoupon.value = uc
    showCouponPicker.value = false
  } catch (err) {
    uni.showToast({ title: err.message || '优惠券不可用', icon: 'none' })
  }
}

function formatCouponVal(uc) {
  const val = uc.couponDiscountValue || uc.discountValue || 0
  const type = uc.couponType || uc.type
  if (type === 'DISCOUNT') return val
  return Number(val).toFixed(0)
}

function formatCouponUnit(uc) {
  const type = uc.couponType || uc.type
  switch (type) {
    case 'FULL_REDUCTION': return '元'
    case 'DISCOUNT': return '折'
    case 'NO_THRESHOLD': return '元'
    default: return ''
  }
}

function formatCouponCond(uc) {
  const type = uc.couponType || uc.type
  const minAmt = uc.couponMinAmount || uc.minAmount || 0
  switch (type) {
    case 'FULL_REDUCTION': return `满${Number(minAmt).toFixed(0)}元可用`
    case 'DISCOUNT': return minAmt ? `满${Number(minAmt).toFixed(0)}元可用` : '无门槛'
    case 'NO_THRESHOLD': return '无门槛'
    default: return ''
  }
}

async function submitOrder() {
  if (!address.value.addressId) {
    uni.showToast({ title: '请选择收货地址', icon: 'none' })
    return
  }
  if (submitting.value) return
  submitting.value = true

  try {
    // 合并各店铺备注
    const allRemarks = Object.entries(shopRemarks.value)
      .filter(([_, v]) => v && v.trim())
      .map(([shopId, v]) => {
        const shop = preview.value.shops?.find(s => String(s.shopId) === String(shopId))
        return shop ? `【${shop.shopName}】${v.trim()}` : v.trim()
      })
      .join('；')
    const orderPayload = {
      addressId: address.value.addressId,
      remark: allRemarks || remark.value || ''
    }
    if (pageCartItemIds.value.length > 0) {
      orderPayload.cartItemIds = pageCartItemIds.value
    }
    if (selectedCoupon.value) {
      orderPayload.userCouponId = selectedCoupon.value.id
      orderPayload.couponDiscount = couponDiscount.value
    }
    const createRes = await post('/api/order', orderPayload)
    const orderData = createRes?.data ?? createRes
    const orderIds = Array.isArray(orderData) ? orderData : [orderData]

    if (!orderIds || orderIds.length === 0) {
      throw new Error('创建订单失败')
    }

    const payRes = await post('/api/payment-order/create', { orderIds })
    const payData = payRes?.data ?? payRes
    const paymentNo = payData.paymentNo

    if (!paymentNo) {
      throw new Error('创建支付单失败')
    }

    uni.redirectTo({
      url: `/pages/order/payment?paymentNo=${encodeURIComponent(paymentNo)}`
    })
  } catch (err) {
    uni.showToast({ title: err.message || '提交失败', icon: 'none' })
  } finally {
    submitting.value = false
  }
}

onLoad((options) => {
  if (options?.cartItemIds) {
    pageCartItemIds.value = decodeURIComponent(options.cartItemIds).split(',').map(Number).filter(Boolean)
  }
  setTimeout(() => loadPreview(), 500)
})

onShow(() => {
  applyStoredAddress()
  if (!loading.value) loadAddresses()
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f7f7f7;
  padding: 24rpx 28rpx 180rpx;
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
  line-height: 1.6;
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

.content {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.section-card {
  padding: 28rpx;
  background: #fff;
  border-radius: 20rpx;
}

/* Address */
.address-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.address-left {
  display: flex;
  align-items: center;
  gap: 16rpx;
  flex: 1;
  min-width: 0;
}

.address-icon {
  font-size: 40rpx;
  flex-shrink: 0;
}

.address-info {
  display: flex;
  flex-direction: column;
  gap: 6rpx;
  min-width: 0;
}

.address-contact {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.contact-name {
  font-size: 30rpx;
  font-weight: 700;
  color: #1f1f1f;
}

.contact-phone {
  font-size: 26rpx;
  color: #666;
}

.address-detail {
  font-size: 24rpx;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.address-placeholder {
  font-size: 26rpx;
  color: #ccc;
}

.address-arrow {
  font-size: 36rpx;
  color: #ccc;
  flex-shrink: 0;
}

/* Shop Card */
.shop-head {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 20rpx;
  padding-bottom: 16rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.shop-logo {
  width: 56rpx;
  height: 56rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
}

.shop-logo--placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  font-size: 28rpx;
  font-weight: 700;
  color: #999;
}

.shop-name {
  font-size: 30rpx;
  font-weight: 700;
  color: #1f1f1f;
}

.item {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 14rpx 0;
}

.item-img {
  width: 72rpx;
  height: 72rpx;
  border-radius: 10rpx;
  flex-shrink: 0;
}

.item-img--placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  font-size: 30rpx;
  color: #ccc;
}

.item-body {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.item-name {
  font-size: 27rpx;
  font-weight: 600;
  color: #1f1f1f;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-spec {
  font-size: 23rpx;
  color: #999;
}

.item-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4rpx;
  flex-shrink: 0;
}

.item-price {
  font-size: 27rpx;
  font-weight: 600;
  color: #1f1f1f;
}

.item-qty {
  font-size: 23rpx;
  color: #999;
}

.shop-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 14rpx;
  margin-top: 8rpx;
  border-top: 1rpx dashed #f0f0f0;
}

.total-label {
  font-size: 26rpx;
  color: #666;
}

.total-amount {
  font-size: 28rpx;
  font-weight: 700;
  color: #ff7a1a;
}

/* Remark */
.remark-head {
  margin-bottom: 14rpx;
}

.remark-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #1f1f1f;
}

.shop-remark {
  padding: 0 24rpx 20rpx;
}

.remark-input {
  width: 100%;
  min-height: 80rpx;
  padding: 16rpx;
  font-size: 26rpx;
  color: #1f1f1f;
  background: #f8f8f8;
  border-radius: 12rpx;
  box-sizing: border-box;
  box-sizing: border-box;
}

/* Amount Summary */
.amount-card {
  display: flex;
  flex-direction: column;
  gap: 14rpx;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.amount-label {
  font-size: 26rpx;
  color: #666;
}

.amount-value {
  font-size: 26rpx;
  color: #1f1f1f;
}

.discount {
  color: #ff7a1a;
}

/* Submit Bar */
.submit-bar {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
  padding: 20rpx 28rpx calc(20rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.submit-left {
  display: flex;
  align-items: baseline;
  gap: 10rpx;
}

.submit-label {
  font-size: 26rpx;
  color: #555;
}

.submit-price-box {
  display: flex;
  align-items: baseline;
}

.submit-symbol {
  font-size: 24rpx;
  font-weight: 700;
  color: #ff4d1a;
}

.submit-price {
  font-size: 42rpx;
  font-weight: 800;
  color: #ff4d1a;
  line-height: 1;
}

.submit-decimal {
  font-size: 24rpx;
  font-weight: 700;
  color: #ff4d1a;
}

.submit-btn {
  padding: 20rpx 48rpx;
  margin: 0;
  background: #ff7a1a;
  color: #fff;
  font-size: 28rpx;
  font-weight: 700;
  border: none;
  border-radius: 48rpx;
}

.submit-btn[disabled] {
  background: #ccc;
}

button::after {
  border: none;
}

/* Address Picker */
.overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 999;
  display: flex;
  align-items: flex-end;
}

.address-sheet {
  width: 100%;
  max-height: 70vh;
  background: #fff;
  border-radius: 28rpx 28rpx 0 0;
  display: flex;
  flex-direction: column;
}

.sheet-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.sheet-actions {
  display: flex;
  gap: 16rpx;
  padding: 20rpx 28rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.sheet-action-btn {
  flex: 1;
  margin: 0;
  padding: 16rpx 0;
  border: none;
  border-radius: 999rpx;
  background: #f7f7f7;
  color: #555;
  font-size: 26rpx;
  font-weight: 700;
}

.sheet-action-btn.primary {
  background: #ff7a1a;
  color: #fff;
}

.sheet-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #1f1f1f;
}

.sheet-close {
  font-size: 32rpx;
  color: #999;
  padding: 8rpx;
}

.sheet-body {
  flex: 1;
  overflow-y: auto;
  padding: 0 28rpx 28rpx;
}

.sheet-empty {
  text-align: center;
  padding: 80rpx 0;
  color: #999;
  font-size: 28rpx;
}

.addr-item {
  position: relative;
  padding: 24rpx 56rpx 24rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.addr-item--active {
  background: #fff7ef;
  border-radius: 12rpx;
  margin: 4rpx 0;
  padding-left: 16rpx;
}

.addr-top {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 8rpx;
}

.addr-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1f1f1f;
}

.addr-phone {
  font-size: 24rpx;
  color: #999;
}

.addr-tag {
  padding: 2rpx 10rpx;
  font-size: 20rpx;
  color: #ff7a1a;
  background: #fff4ed;
  border-radius: 6rpx;
}

.addr-text {
  font-size: 24rpx;
  color: #999;
  line-height: 1.5;
}

.addr-check {
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background: #ff7a1a;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;
  font-weight: 700;
}

/* Coupon Section */
.coupon-card-checkout {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.coupon-checkout-left {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.coupon-checkout-icon {
  font-size: 36rpx;
}

.coupon-checkout-label {
  font-size: 28rpx;
  font-weight: 600;
  color: #1f1f1f;
}

.coupon-checkout-right {
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.coupon-checkout-discount {
  font-size: 28rpx;
  font-weight: 700;
  color: #ff4d1a;
}

.coupon-checkout-count {
  font-size: 26rpx;
  color: #ff7a1a;
  font-weight: 600;
}

.coupon-checkout-empty {
  font-size: 26rpx;
  color: #ccc;
}

.coupon-checkout-arrow {
  font-size: 36rpx;
  color: #ccc;
}

/* Coupon Picker */
.coupon-pick-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 24rpx 56rpx 24rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.coupon-pick-item--active {
  background: #fff7ef;
  border-radius: 12rpx;
  margin: 4rpx 0;
  padding-left: 16rpx;
}

.coupon-pick-item--none {
  justify-content: center;
  padding: 28rpx 0;
}

.coupon-pick-none-text {
  font-size: 28rpx;
  color: #666;
}

.coupon-pick-value {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 120rpx;
  min-height: 100rpx;
  border-radius: 12rpx;
  color: #fff;
  flex-shrink: 0;
}

.coupon-pick-value--FULL_REDUCTION {
  background: linear-gradient(135deg, #ff7a1a, #ff5722);
}

.coupon-pick-value--DISCOUNT {
  background: linear-gradient(135deg, #4caf50, #2e7d32);
}

.coupon-pick-value--NO_THRESHOLD {
  background: linear-gradient(135deg, #e91e63, #c2185b);
}

.coupon-pick-num {
  font-size: 40rpx;
  font-weight: 800;
  line-height: 1.1;
}

.coupon-pick-unit {
  font-size: 20rpx;
  opacity: 0.9;
}

.coupon-pick-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.coupon-pick-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #1f1f1f;
}

.coupon-pick-cond {
  font-size: 22rpx;
  color: #999;
}

.coupon-pick-check {
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  background: #ff7a1a;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22rpx;
  font-weight: 700;
}
</style>
