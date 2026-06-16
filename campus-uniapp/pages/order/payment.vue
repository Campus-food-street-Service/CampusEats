<template>
  <view class="page">
    <!-- Loading -->
    <view v-if="loading" class="state-card">
      <text class="state-icon">⏳</text>
      <text class="state-title">正在加载订单信息…</text>
    </view>

    <!-- Error -->
    <view v-else-if="loadError" class="state-card">
      <text class="state-icon">😵</text>
      <text class="state-title">加载失败</text>
      <text class="state-desc">{{ loadError }}</text>
      <button class="state-button" @click="fetchPaymentOrder">重新加载</button>
    </view>

    <!-- Expired / Cancelled -->
    <view v-else-if="allClosed" class="state-card">
      <text class="state-icon">⏰</text>
      <text class="state-title">{{ closedTitle }}</text>
      <text class="state-desc">{{ closedDesc }}</text>
      <button class="state-button" @click="goOrders">返回订单列表</button>
    </view>

    <!-- Paid -->
    <view v-else-if="allPaid" class="state-card">
      <text class="state-icon">✅</text>
      <text class="state-title">订单已支付</text>
      <text class="state-desc">该订单已完成支付，无需重复操作</text>
      <button class="state-button" @click="goOrders">返回订单列表</button>
    </view>

    <!-- Payment Content -->
    <view v-else class="content">
      <!-- Countdown Banner -->
      <view class="countdown-banner" :class="countdownUrgent ? 'countdown-banner--urgent' : ''">
        <view class="countdown-left">
          <text class="countdown-label">支付剩余时间</text>
          <view class="countdown-timer">
            <text class="timer-digit">{{ countdownMM }}</text>
            <text class="timer-sep">:</text>
            <text class="timer-digit">{{ countdownSS }}</text>
          </view>
        </view>
        <view class="countdown-right">
          <text class="countdown-hint">超时自动取消</text>
        </view>
      </view>

      <!-- Order Cards (one per shop) -->
      <view v-for="order in orders" :key="order.id" class="order-card">
        <view class="order-head">
          <image v-if="order.shopLogo" :src="order.shopLogo" class="shop-logo" mode="aspectFill" />
          <view v-else class="shop-logo shop-logo--placeholder">
            <text class="shop-logo-text">{{ order.shopName ? order.shopName.charAt(0) : '店' }}</text>
          </view>
          <view class="order-head-info">
            <text class="shop-name">{{ order.shopName }}</text>
            <text class="order-no">订单号: {{ order.orderNo }}</text>
          </view>
        </view>

        <view class="order-items">
          <view v-for="item in order.items" :key="item.id" class="order-item">
            <image v-if="item.productImage" :src="item.productImage" class="item-img" mode="aspectFill" />
            <view v-else class="item-img item-img--placeholder">
              <text class="item-img-text">餐</text>
            </view>
            <view class="item-body">
              <text class="item-name">{{ item.productName }}</text>
              <text v-if="item.specCombination" class="item-spec">{{ item.specCombination }}</text>
            </view>
            <view class="item-price">
              <text class="item-qty">x{{ item.quantity }}</text>
              <text class="item-amount">¥{{ money(item.totalPrice) }}</text>
            </view>
          </view>
        </view>

        <view class="order-divider" />

        <view class="order-amounts">
          <view class="amount-row">
            <text class="amount-label">商品小计</text>
            <text class="amount-value">¥{{ money(order.totalAmount) }}</text>
          </view>
          <view class="amount-row">
            <text class="amount-label">配送费</text>
            <text class="amount-value">¥{{ money(order.deliveryFee) }}</text>
          </view>
          <view v-if="order.discountAmount > 0" class="amount-row amount-row--discount">
            <text class="amount-label">优惠</text>
            <text class="amount-value discount">-¥{{ money(order.discountAmount) }}</text>
          </view>
        </view>

        <view class="order-divider" />

        <view class="order-total">
          <text class="total-label">小计</text>
          <text class="total-amount-text">¥{{ money(order.payAmount) }}</text>
        </view>
      </view>

      <!-- Combined Total -->
      <view v-if="orders.length > 1" class="combine-card">
        <text class="combine-label">多店合计</text>
        <view class="total-price-box">
          <text class="total-symbol">¥</text>
          <text class="total-price">{{ priceInteger }}</text>
          <text class="total-decimal">.{{ priceDecimal }}</text>
        </view>
      </view>

      <!-- Mock Payment Banner -->
      <view class="mock-banner">
        <text class="mock-banner-icon">🔶</text>
        <text class="mock-banner-text">当前为模拟支付环境，不会真实扣款</text>
      </view>

      <!-- Payment Actions -->
      <view class="actions">
        <button
          class="pay-btn pay-btn--alipay"
          :disabled="paying"
          :loading="paying && payMethod === 'alipay'"
          @click="payByAlipay"
        >
          <text class="pay-btn-text">支付宝支付 ¥{{ money(totalAmount) }}</text>
        </button>

        <button
          class="pay-btn pay-btn--mock"
          :disabled="paying"
          :loading="paying && payMethod === 'mock'"
          @click="payByMock"
        >
          <text class="pay-btn-text">模拟支付 (Mock)</text>
        </button>

        <button class="cancel-btn" :disabled="paying" @click="cancelOrder">取消订单</button>
      </view>
    </view>

    <!-- Toast Overlay (Mock) -->
    <view v-if="showSuccessOverlay" class="overlay" @click="showSuccessOverlay = false">
      <view class="success-modal">
        <text class="success-icon">🎉</text>
        <text class="success-title">支付成功</text>
        <text class="success-desc">此为模拟支付，订单状态已更新</text>
        <button class="success-button" @click="goOrders">查看订单</button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, onBeforeUnmount, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { get, post } from '../../utils/request.js'

// ─── State ────────────────────────────────────────
const loading = ref(true)
const loadError = ref('')
const paymentData = ref(null)
const paying = ref(false)
const payMethod = ref('')
const showSuccessOverlay = ref(false)
const countdownLeft = ref(0)
const wasRedirected = ref(false)

let countdownTimer = null
let pulseTimer = null

// ─── Computed ─────────────────────────────────────
const orders = computed(() => paymentData.value?.orders || [])

const totalAmount = computed(() => {
  if (paymentData.value?.totalAmount) {
    return paymentData.value.totalAmount
  }
  return orders.value.reduce((sum, o) => sum + (o.payAmount || 0), 0)
})

const allPaid = computed(() => {
  return orders.value.length > 0 && orders.value.every(o => o.status !== '0')
})

const allClosed = computed(() => {
  if (!orders.value.length) return false
  return orders.value.every(o => o.status === '5' || o.status === '6') || countdownLeft.value <= 0
})

const closedTitle = computed(() => {
  if (countdownLeft.value <= 0) return '订单已超时'
  return '订单已关闭'
})

const closedDesc = computed(() => {
  if (countdownLeft.value <= 0) return '支付超时，该订单已自动取消'
  return '该订单无法继续支付'
})

const countdownUrgent = computed(() => countdownLeft.value > 0 && countdownLeft.value <= 300)

const countdownMM = computed(() => {
  const m = Math.floor(Math.max(0, countdownLeft.value) / 60)
  return String(m).padStart(2, '0')
})

const countdownSS = computed(() => {
  const s = Math.floor(Math.max(0, countdownLeft.value) % 60)
  return String(s).padStart(2, '0')
})

const priceParts = computed(() => {
  const fixed = Number(totalAmount.value).toFixed(2)
  const [intPart, decPart] = fixed.split('.')
  return { intPart: intPart || '0', decPart: decPart || '00' }
})

const priceInteger = computed(() => priceParts.value.intPart)
const priceDecimal = computed(() => priceParts.value.decPart)

// ─── Helpers ──────────────────────────────────────
function money(val) {
  if (val === null || val === undefined) return '0.00'
  return Number(val).toFixed(2)
}

function getPaymentNo() {
  const pages = getCurrentPages()
  const current = pages[pages.length - 1]
  const query = current?.$page?.options || current?.options || {}
  return query.paymentNo || ''
}

// ─── Data Fetching ────────────────────────────────
async function fetchPaymentOrder() {
  loading.value = true
  loadError.value = ''

  const paymentNo = getPaymentNo()
  if (!paymentNo) {
    loadError.value = '缺少支付单参数'
    loading.value = false
    return
  }

  try {
    const res = await get(`/api/payment-order/${paymentNo}`)
    const data = res?.data ?? res
    paymentData.value = data

    const firstOrder = data?.orders?.[0]
    if (firstOrder && firstOrder.expireTime) {
      const expire = new Date(firstOrder.expireTime).getTime()
      const now = Date.now()
      countdownLeft.value = Math.max(0, Math.floor((expire - now) / 1000))
      startCountdown()
    }
  } catch (err) {
    loadError.value = err.message || '网络异常，请稍后重试'
  } finally {
    loading.value = false
  }
}

// ─── Countdown ────────────────────────────────────
function startCountdown() {
  stopCountdown()
  if (countdownLeft.value <= 0) return

  countdownTimer = setInterval(() => {
    countdownLeft.value -= 1
    if (countdownLeft.value <= 0) {
      stopCountdown()
      fetchPaymentOrder()
    }
  }, 1000)
}

function stopCountdown() {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
  if (pulseTimer) {
    clearInterval(pulseTimer)
    pulseTimer = null
  }
}

// ─── Payment ──────────────────────────────────────
async function payByAlipay() {
  if (paying.value) return
  payMethod.value = 'alipay'

  // #ifdef H5
  paying.value = true
  try {
    const paymentNo = getPaymentNo()
    const amount = totalAmount.value

    // Call backend to get payment form
    const payRes = await post('/api/pay/alipay/h5', { paymentOrderNo: paymentNo })
    const payData = payRes?.data ?? payRes

    // If mock, handle directly
    if (payData?.mock) {
      showSuccessOverlay.value = true
      paying.value = false
      return
    }

    // Build Alipay sandbox URL
    const alipayUrl = buildAlipayUrl(paymentNo, amount)
    if (!alipayUrl) {
      paying.value = false
      return
    }

    wasRedirected.value = true
    uni.setStorageSync('pendingPaymentNo', paymentNo)
    window.location.href = alipayUrl
  } catch (err) {
    uni.showToast({ title: '跳转支付宝失败', icon: 'none' })
    paying.value = false
  }
  // #endif

  // #ifndef H5
  uni.showToast({ title: '支付宝支付仅在H5环境可用', icon: 'none' })
  // #endif
}

function buildAlipayUrl(outTradeNo, amount) {
  const alipaySandbox = 'https://openapi-sandbox.dl.alipaydev.com/gateway.do'

  const params = {
    app_id: 'SANDBOX_APP_ID',
    method: 'alipay.trade.wap.pay',
    format: 'JSON',
    charset: 'utf-8',
    sign_type: 'RSA2',
    timestamp: new Date().toISOString().replace(/\.\d{3}Z$/, ''),
    version: '1.0',
    notify_url: '',
    biz_content: JSON.stringify({
      out_trade_no: outTradeNo,
      total_amount: Number(amount).toFixed(2),
      subject: 'CampusEats订单支付',
      product_code: 'QUICK_WAP_WAY',
      quit_url: window.location.origin + '/#/pages/order/list'
    })
  }

  const query = Object.entries(params)
    .map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(v)}`)
    .join('&')

  return `${alipaySandbox}?${query}`
}

async function payByMock() {
  if (paying.value) return
  payMethod.value = 'mock'
  paying.value = true

  try {
    const paymentNo = getPaymentNo()

    // Call backend mock payment
    const res = await post('/api/pay/alipay/h5', { paymentOrderNo: paymentNo })
    const data = res?.data ?? res

    if (data?.mock) {
      stopCountdown()
      showSuccessOverlay.value = true
    } else {
      // Fallback: mark locally
      paymentData.value = paymentData.value ? {
        ...paymentData.value,
        orders: paymentData.value.orders.map(o => ({ ...o, status: '1' }))
      } : null
      stopCountdown()
      showSuccessOverlay.value = true
    }
  } catch (err) {
    if (err.message?.includes('404') || err.message?.includes('not found') || err.message?.includes('Not Found')) {
      paymentData.value = paymentData.value ? {
        ...paymentData.value,
        orders: paymentData.value.orders.map(o => ({ ...o, status: '1' }))
      } : null
      stopCountdown()
      showSuccessOverlay.value = true
    } else {
      uni.showToast({ title: err.message || '支付失败', icon: 'none' })
    }
  } finally {
    paying.value = false
  }
}

// ─── Cancel Order ─────────────────────────────────
async function cancelOrder() {
  const firstOrder = orders.value[0]
  if (!firstOrder) return

  uni.showModal({
    title: '取消订单',
    content: '确定要取消该订单吗？',
    success: async (modalRes) => {
      if (!modalRes.confirm) return

      try {
        // Cancel all orders
        for (const o of orders.value) {
          await post(`/api/order/${o.id}/cancel`, {})
        }
        uni.showToast({ title: '订单已取消', icon: 'success' })
        paymentData.value = paymentData.value ? {
          ...paymentData.value,
          orders: paymentData.value.orders.map(o => ({ ...o, status: '5' }))
        } : null
        stopCountdown()
      } catch (err) {
        uni.showToast({ title: '取消失败，请稍后重试', icon: 'none' })
      }
    }
  })
}

// ─── Navigation ───────────────────────────────────
function goOrders() {
  uni.switchTab({ url: '/pages/order/list' })
}

// ─── Lifecycle ────────────────────────────────────
onLoad((query = {}) => {
  fetchPaymentOrder()
})

onShow(() => {
  if (wasRedirected.value) {
    wasRedirected.value = false
    const pendingNo = uni.getStorageSync('pendingPaymentNo')
    if (pendingNo) {
      uni.removeStorageSync('pendingPaymentNo')
      fetchPaymentOrder().then(() => {
        if (allPaid.value) {
          uni.showToast({ title: '支付成功！', icon: 'success' })
        } else {
          uni.showToast({ title: '支付状态待确认，请稍后查看', icon: 'none' })
        }
      })
    }
  }
})

onBeforeUnmount(() => {
  stopCountdown()
})
</script>

<style scoped>
/* ─── Page ──────────────────────────────────────── */
.page {
  min-height: 100vh;
  background: #f7f7f7;
  padding: 0 0 40rpx;
  box-sizing: border-box;
}

/* ─── State Card ────────────────────────────────── */
.state-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 80vh;
  padding: 48rpx 40rpx;
  text-align: center;
  gap: 16rpx;
}

.state-icon {
  font-size: 96rpx;
  margin-bottom: 16rpx;
}

.state-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #1f1f1f;
}

.state-desc {
  font-size: 28rpx;
  color: #999;
  line-height: 1.6;
}

.state-button {
  margin-top: 32rpx;
  padding: 20rpx 56rpx;
  background: #ff7a1a;
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
  border: none;
  border-radius: 48rpx;
}

/* ─── Countdown Banner ──────────────────────────── */
.countdown-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 28rpx 32rpx;
  margin: 24rpx 28rpx 0;
  background: linear-gradient(135deg, #fff7ef, #ffe8d6);
  border-radius: 20rpx;
  border: 1rpx solid #ffd9b3;
}

.countdown-banner--urgent {
  background: linear-gradient(135deg, #fff0f0, #ffe5e5);
  border-color: #ffcccc;
}

.countdown-left {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.countdown-label {
  font-size: 28rpx;
  color: #666;
}

.countdown-timer {
  display: flex;
  align-items: center;
  gap: 4rpx;
}

.timer-digit {
  font-size: 40rpx;
  font-weight: 800;
  color: #ff7a1a;
  font-variant-numeric: tabular-nums;
  letter-spacing: 2rpx;
  min-width: 52rpx;
  text-align: center;
}

.countdown-banner--urgent .timer-digit {
  color: #e6453a;
  animation: timer-pulse 0.5s ease-in-out infinite alternate;
}

.timer-sep {
  font-size: 36rpx;
  font-weight: 800;
  color: #ff7a1a;
}

.countdown-banner--urgent .timer-sep {
  color: #e6453a;
}

.countdown-right {
  display: flex;
  align-items: center;
}

.countdown-hint {
  font-size: 24rpx;
  color: #999;
}

@keyframes timer-pulse {
  from { opacity: 1; }
  to { opacity: 0.5; }
}

/* ─── Order Card ────────────────────────────────── */
.order-card {
  margin: 20rpx 28rpx;
  padding: 32rpx 28rpx;
  background: #fff;
  border-radius: 24rpx;
}

.order-head {
  display: flex;
  align-items: center;
  gap: 20rpx;
  margin-bottom: 24rpx;
}

.shop-logo {
  width: 72rpx;
  height: 72rpx;
  border-radius: 16rpx;
  flex-shrink: 0;
}

.shop-logo--placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
}

.shop-logo-text {
  font-size: 32rpx;
  color: #999;
  font-weight: 700;
}

.order-head-info {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.shop-name {
  font-size: 32rpx;
  font-weight: 700;
  color: #1f1f1f;
}

.order-no {
  font-size: 24rpx;
  color: #999;
}

.order-items {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.item-img {
  width: 80rpx;
  height: 80rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
}

.item-img--placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
}

.item-img-text {
  font-size: 36rpx;
  color: #ccc;
}

.item-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
  overflow: hidden;
}

.item-name {
  font-size: 28rpx;
  color: #1f1f1f;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-spec {
  font-size: 24rpx;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-price {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4rpx;
  flex-shrink: 0;
}

.item-qty {
  font-size: 24rpx;
  color: #999;
}

.item-amount {
  font-size: 28rpx;
  font-weight: 600;
  color: #1f1f1f;
}

.order-divider {
  height: 1rpx;
  background: #f0f0f0;
  margin: 20rpx 0;
}

.order-amounts {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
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

.order-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.total-amount-text {
  font-size: 32rpx;
  font-weight: 800;
  color: #ff7a1a;
}

/* ─── Combine Card ────────────────────────────────── */
.combine-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 32rpx 28rpx;
  margin: 0 28rpx;
  background: linear-gradient(135deg, #fff7ef, #ffe8d6);
  border-radius: 20rpx;
  border: 1rpx solid #ffd9b3;
}

.combine-label {
  font-size: 30rpx;
  font-weight: 700;
  color: #1f1f1f;
}

.total-price--sm {
  font-size: 36rpx;
}

.total-label {
  font-size: 32rpx;
  font-weight: 600;
  color: #1f1f1f;
}

.total-price-box {
  display: flex;
  align-items: baseline;
}

.total-symbol {
  font-size: 28rpx;
  font-weight: 700;
  color: #ff7a1a;
}

.total-price {
  font-size: 48rpx;
  font-weight: 800;
  color: #ff7a1a;
  line-height: 1;
}

.total-decimal {
  font-size: 28rpx;
  font-weight: 700;
  color: #ff7a1a;
}

/* ─── Mock Banner ───────────────────────────────── */
.mock-banner {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  margin: 20rpx 28rpx;
  padding: 20rpx 28rpx;
  background: #fff8e1;
  border-radius: 16rpx;
  border: 1rpx dashed #f0c040;
}

.mock-banner-icon {
  font-size: 28rpx;
}

.mock-banner-text {
  font-size: 26rpx;
  color: #b8860b;
}

/* ─── Actions ───────────────────────────────────── */
.actions {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  margin: 32rpx 28rpx;
}

.pay-btn {
  width: 100%;
  padding: 28rpx 0;
  font-size: 32rpx;
  font-weight: 700;
  border: none;
  border-radius: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.pay-btn--alipay {
  background: linear-gradient(135deg, #1677ff, #0958d9);
  color: #fff;
}

.pay-btn--mock {
  background: #fff;
  color: #ff7a1a;
  border: 2rpx solid #ff7a1a;
}

.pay-btn-text {
  font-size: 32rpx;
  font-weight: 700;
}

.cancel-btn {
  width: 100%;
  padding: 20rpx 0;
  font-size: 26rpx;
  color: #999;
  background: transparent;
  border: none;
  text-align: center;
}

button::after {
  border: none;
}

/* ─── Success Overlay ───────────────────────────── */
.overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

.success-modal {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16rpx;
  padding: 56rpx 48rpx;
  background: #fff;
  border-radius: 32rpx;
  margin: 0 40rpx;
  text-align: center;
}

.success-icon {
  font-size: 80rpx;
  margin-bottom: 8rpx;
}

.success-title {
  font-size: 40rpx;
  font-weight: 800;
  color: #1f1f1f;
}

.success-desc {
  font-size: 28rpx;
  color: #999;
  margin-bottom: 16rpx;
}

.success-button {
  padding: 20rpx 72rpx;
  background: #ff7a1a;
  color: #fff;
  font-size: 28rpx;
  font-weight: 600;
  border: none;
  border-radius: 48rpx;
}
</style>
