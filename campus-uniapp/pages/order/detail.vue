<template>
  <view class="page">
    <!-- Loading -->
    <view v-if="loading" class="state-card">
      <text class="state-icon">⏳</text>
      <text class="state-title">正在加载订单详情…</text>
    </view>

    <!-- Error -->
    <view v-else-if="loadError" class="state-card">
      <text class="state-icon">😵</text>
      <text class="state-title">加载失败</text>
      <text class="state-desc">{{ loadError }}</text>
      <button class="state-button" @click="fetchOrder">重新加载</button>
    </view>

    <!-- Not Found -->
    <view v-else-if="!order" class="state-card">
      <text class="state-icon">🔍</text>
      <text class="state-title">订单不存在</text>
      <text class="state-desc">请确认订单号是否正确</text>
      <button class="state-button" @click="goBack">返回</button>
    </view>

    <!-- Order Detail Content -->
    <view v-else class="content">
      <!-- Status Banner -->
      <view class="status-banner" :class="statusBannerClass">
        <text class="status-icon-large">{{ statusIcon }}</text>
        <text class="status-title">{{ statusTitle }}</text>
        <text class="status-desc">{{ statusDesc }}</text>
      </view>

      <!-- Delivery Address -->
      <view class="section card">
        <view class="section-head">
          <text class="section-icon">📍</text>
          <text class="section-title">收货信息</text>
        </view>
        <view class="address-info">
          <view class="address-contact">
            <text class="contact-name">{{ order.contactName || '-' }}</text>
            <text class="contact-phone">{{ order.contactPhone || '-' }}</text>
          </view>
          <text class="address-text">{{ order.deliveryAddress || '-' }}</text>
        </view>
      </view>

      <!-- Shop Info -->
      <view class="section card">
        <view class="section-head">
          <text class="section-icon">🏪</text>
          <text class="section-title">店铺信息</text>
        </view>
        <view class="shop-row">
          <image
            v-if="order.shopLogo"
            :src="order.shopLogo"
            class="shop-logo"
            mode="aspectFill"
          />
          <view v-else class="shop-logo shop-logo--placeholder">
            <text class="shop-logo-text">{{ order.shopName ? order.shopName.charAt(0) : '店' }}</text>
          </view>
          <view class="shop-info">
            <text class="shop-name">{{ order.shopName }}</text>
            <text class="shop-detail">订单号: {{ order.orderNo }}</text>
          </view>
        </view>
      </view>

      <!-- Order Items -->
      <view class="section card">
        <view class="section-head">
          <text class="section-icon">🛒</text>
          <text class="section-title">商品明细</text>
        </view>

        <view class="items-list">
          <view v-for="item in (order.items || [])" :key="item.id" class="item-row">
            <image
              v-if="item.productImage"
              :src="item.productImage"
              class="item-img"
              mode="aspectFill"
            />
            <view v-else class="item-img item-img--placeholder">
              <text class="item-img-text">餐</text>
            </view>
            <view class="item-body">
              <text class="item-name">{{ item.productName }}</text>
              <text v-if="item.specCombination" class="item-spec">{{ item.specCombination }}</text>
            </view>
            <view class="item-price">
              <text class="item-unit-price">¥{{ money(item.unitPrice) }}</text>
              <text class="item-qty">x{{ item.quantity }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- Price Breakdown -->
      <view class="section card">
        <view class="section-head">
          <text class="section-icon">💰</text>
          <text class="section-title">费用明细</text>
        </view>

        <view class="price-rows">
          <view class="price-row">
            <text class="price-label">商品小计</text>
            <text class="price-value">¥{{ money(order.totalAmount) }}</text>
          </view>
          <view class="price-row">
            <text class="price-label">配送费</text>
            <text class="price-value">¥{{ money(order.deliveryFee) }}</text>
          </view>
          <view v-if="order.discountAmount && order.discountAmount > 0" class="price-row">
            <text class="price-label">优惠</text>
            <text class="price-value price-value--discount">-¥{{ money(order.discountAmount) }}</text>
          </view>
        </view>

        <view class="price-divider" />

        <view class="price-row price-row--total">
          <text class="price-label price-label--total">实付金额</text>
          <text class="price-value price-value--total">¥{{ money(order.payAmount) }}</text>
        </view>
      </view>

      <!-- Order Info -->
      <view class="section card">
        <view class="section-head">
          <text class="section-icon">📋</text>
          <text class="section-title">订单信息</text>
        </view>

        <view class="info-rows">
          <view class="info-row">
            <text class="info-label">订单编号</text>
            <text class="info-value">{{ order.orderNo }}</text>
          </view>
          <view class="info-row">
            <text class="info-label">创建时间</text>
            <text class="info-value">{{ formatDateTime(order.createTime) }}</text>
          </view>
          <view v-if="order.payTime" class="info-row">
            <text class="info-label">支付时间</text>
            <text class="info-value">{{ formatDateTime(order.payTime) }}</text>
          </view>
          <view v-if="order.acceptTime" class="info-row">
            <text class="info-label">接单时间</text>
            <text class="info-value">{{ formatDateTime(order.acceptTime) }}</text>
          </view>
          <view v-if="order.completeTime" class="info-row">
            <text class="info-label">完成时间</text>
            <text class="info-value">{{ formatDateTime(order.completeTime) }}</text>
          </view>
          <view v-if="order.cancelTime" class="info-row">
            <text class="info-label">取消时间</text>
            <text class="info-value">{{ formatDateTime(order.cancelTime) }}</text>
          </view>
          <view v-if="order.remark" class="info-row">
            <text class="info-label">备注</text>
            <text class="info-value">{{ order.remark }}</text>
          </view>
        </view>
      </view>

      <!-- Timeline -->
      <view class="section card">
        <view class="section-head">
          <text class="section-icon">🕐</text>
          <text class="section-title">订单进度</text>
        </view>

        <view class="timeline">
          <view
            v-for="(step, idx) in timelineSteps"
            :key="idx"
            class="timeline-step"
            :class="step.active ? 'timeline-step--active' : 'timeline-step--inactive'"
          >
            <view class="timeline-dot" :class="step.active ? 'timeline-dot--active' : ''">
              <text v-if="step.active" class="timeline-dot-check">✓</text>
            </view>
            <view v-if="idx < timelineSteps.length - 1" class="timeline-line" :class="timelineSteps[idx + 1].active ? 'timeline-line--active' : ''" />
            <view class="timeline-content">
              <text class="timeline-title" :class="step.active ? 'timeline-title--active' : ''">{{ step.title }}</text>
              <text v-if="step.time && step.active" class="timeline-time">{{ step.time }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- Bottom Spacer -->
      <view class="spacer" />

      <!-- Bottom Action Bar -->
      <view class="bottom-bar">
        <button
          v-for="action in getDetailActions()"
          :key="action.key"
          class="bottom-btn"
          :class="action.type === 'primary' ? 'bottom-btn--primary' : 'bottom-btn--default'"
          @click="action.handler"
        >
          <text class="bottom-btn-text">{{ action.label }}</text>
        </button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { get, post } from '../../utils/request.js'

// ─── State ────────────────────────────────────────
const orderId = ref('')
const order = ref(null)
const loading = ref(true)
const loadError = ref('')
const reviewed = ref(false)

// ─── Helpers ──────────────────────────────────────
function money(val) {
  if (val === null || val === undefined) return '0.00'
  return Number(val).toFixed(2)
}

function formatDateTime(time) {
  if (!time) return '-'
  const d = new Date(time)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  const s = String(d.getSeconds()).padStart(2, '0')
  return `${y}-${m}-${day} ${h}:${min}:${s}`
}

function formatTimeShort(time) {
  if (!time) return ''
  const d = new Date(time)
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${m}-${day} ${h}:${min}`
}

// ─── Status Computed ──────────────────────────────
const statusConfig = computed(() => {
  const status = order.value?.status
  const map = {
    '0': { title: '等待支付', desc: '请尽快完成支付，超时订单将自动取消', icon: '⏰', cls: 'banner--pending' },
    '1': { title: '已支付', desc: '商家正在确认您的订单', icon: '✅', cls: 'banner--paid' },
    '2': { title: '商家已接单', desc: '商家正在为您准备餐品', icon: '👨‍🍳', cls: 'banner--accepted' },
    '3': { title: '配送中', desc: '骑手正在火速赶来', icon: '🛵', cls: 'banner--delivering' },
    '4': { title: '订单已完成', desc: '感谢您的订购，期待下次光临', icon: '🎉', cls: 'banner--done' },
    '5': { title: '订单已取消', desc: '该订单已被取消', icon: '❌', cls: 'banner--closed' },
    '6': { title: '已退款', desc: '退款已处理，款项将原路返回', icon: '↩️', cls: 'banner--closed' }
  }
  return map[status] || { title: '未知状态', desc: '', icon: '❓', cls: '' }
})

const statusTitle = computed(() => statusConfig.value.title)
const statusDesc = computed(() => statusConfig.value.desc)
const statusIcon = computed(() => statusConfig.value.icon)
const statusBannerClass = computed(() => statusConfig.value.cls)

// ─── Timeline ─────────────────────────────────────
const timelineSteps = computed(() => {
  if (!order.value) return []

  const o = order.value
  const steps = [
    { key: 'created', title: '订单提交', time: formatTimeShort(o.createTime), active: !!o.createTime },
    { key: 'paid', title: '支付成功', time: formatTimeShort(o.payTime), active: !!o.payTime },
    { key: 'accepted', title: '商家接单', time: formatTimeShort(o.acceptTime), active: !!o.acceptTime },
    { key: 'delivering', title: '开始配送', time: null, active: o.status === '3' || o.status === '4' },
    { key: 'completed', title: '订单完成', time: formatTimeShort(o.completeTime), active: !!o.completeTime }
  ]

  // Handle cancelled/refunded
  if (o.status === '5' || o.status === '6') {
    const cancelIdx = steps.findIndex(s => s.key === 'paid') + 1
    steps.splice(cancelIdx, steps.length - cancelIdx)
    steps.push({
      key: 'cancelled',
      title: o.status === '6' ? '已退款' : '已取消',
      time: formatTimeShort(o.cancelTime),
      active: true
    })
  }

  // Mark all steps up to current as active based on status
  const statusOrder = ['0', '1', '2', '3', '4']
  const currentIdx = statusOrder.indexOf(o.status)

  for (let i = 0; i < steps.length; i++) {
    if (o.status === '5' || o.status === '6') break
    const stepKey = steps[i].key
    const stepIdx = ({ created: 0, paid: 1, accepted: 2, delivering: 3, completed: 4 })[stepKey]
    if (stepIdx !== undefined && stepIdx <= currentIdx + 1 && stepIdx <= 4) {
      steps[i].active = true
    }
  }

  return steps
})

// ─── Actions ──────────────────────────────────────
function getDetailActions() {
  if (!order.value) return []

  const status = order.value.status
  console.log('[detail] getDetailActions status=', status, 'reviewed=', reviewed.value, 'order=', order.value?.id)
  const actions = []

  if (status === '0') {
    actions.push({ key: 'cancel', label: '取消订单', type: 'default', handler: cancelOrder })
    actions.push({ key: 'pay', label: '去支付', type: 'primary', handler: goPay })
  } else if (status === '1' || status === '2') {
    actions.push({ key: 'refund', label: '申请退款', type: 'default', handler: applyRefund })
    actions.push({ key: 'call', label: '联系商家', type: 'default', handler: contactShop })
  } else if (status === '3') {
    actions.push({ key: 'track', label: '查看配送', type: 'primary', handler: trackDelivery })
    actions.push({ key: 'call', label: '联系骑手', type: 'default', handler: contactRider })
  } else if (status === '4') {
    if (!reviewed.value) {
      actions.push({ key: 'review', label: '去评价', type: 'primary', handler: goReview })
    }
    actions.push({ key: 'reorder', label: '再来一单', type: 'default', handler: reorder })
  } else if (status === '5' || status === '6') {
    actions.push({ key: 'reorder', label: '再来一单', type: 'primary', handler: reorder })
  }

  return actions
}

// ─── Data Fetching ────────────────────────────────
async function fetchOrder() {
  loading.value = true
  loadError.value = ''

  if (!orderId.value) {
    loadError.value = '缺少订单参数'
    loading.value = false
    return
  }

  try {
    const res = await get(`/api/order/${orderId.value}`)
    const data = res?.data ?? res
    order.value = data

    // Check if order already has a review
    if (data?.status === '4') {
      try {
        const reviewRes = await get(`/api/review/order/${orderId.value}`)
        const reviewData = reviewRes?.data ?? reviewRes
        reviewed.value = !!(reviewData && (reviewData.id || reviewData.rating))
      } catch (e) {
        reviewed.value = false
      }
    }
  } catch (err) {
    loadError.value = err.message || '网络异常，请稍后重试'
  } finally {
    loading.value = false
  }
}

// ─── Navigation ───────────────────────────────────
function goBack() {
  const pages = getCurrentPages()
  if (pages.length > 1) {
    uni.navigateBack()
  } else {
    uni.switchTab({ url: '/pages/order/list' })
  }
}

async function goPay() {
  try {
    const res = await post('/api/payment-order/create', { orderIds: [Number(orderId.value)] })
    const data = res?.data ?? res
    const paymentNo = data.paymentNo
    if (!paymentNo) {
      uni.showToast({ title: '创建支付单失败', icon: 'none' })
      return
    }
    uni.navigateTo({ url: `/pages/order/payment?paymentNo=${encodeURIComponent(paymentNo)}` })
  } catch (e) {
    uni.showToast({ title: e.message || '创建支付单失败', icon: 'none' })
  }
}

function trackDelivery() {
  uni.navigateTo({ url: `/pages/delivery/tracking?orderId=${orderId.value}` })
}

// ─── Order Mutations ──────────────────────────────
async function cancelOrder() {
  uni.showModal({
    title: '确认取消',
    content: '确定要取消该订单吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await post(`/api/order/${orderId.value}/cancel`)
          uni.showToast({ title: '订单已取消', icon: 'success' })
          fetchOrder()
        } catch (err) {
          uni.showToast({ title: err.message || '取消失败', icon: 'none' })
        }
      }
    }
  })
}

async function applyRefund() {
  uni.showModal({
    title: '申请退款',
    content: '确定要为该订单申请退款吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await post(`/api/refund/${orderId.value}`)
          uni.showToast({ title: '退款申请已提交', icon: 'success' })
          fetchOrder()
        } catch (err) {
          uni.showToast({ title: err.message || '退款提交失败', icon: 'none' })
        }
      }
    }
  })
}

async function reorder() {
  try {
    await post(`/api/order/${orderId.value}/reorder`)
    uni.showToast({ title: '已加入购物车', icon: 'success' })
    uni.switchTab({ url: '/pages/cart/index' })
  } catch (err) {
    uni.showToast({ title: err.message || '操作失败', icon: 'none' })
  }
}

function contactShop() {
  uni.showToast({ title: '暂无商家联系方式', icon: 'none' })
}

function goReview() {
  uni.navigateTo({ url: `/pages/review/create?orderId=${orderId.value}` })
}

async function contactRider() {
  try {
    const res = await get(`/api/delivery/track/${orderId.value}`)
    const data = res?.data ?? res
    const phone = data?.riderPhone
    if (phone) {
      uni.makePhoneCall({ phoneNumber: phone })
    } else {
      uni.showToast({ title: '骑手尚未分配', icon: 'none' })
    }
  } catch (e) {
    uni.showToast({ title: '暂无骑手信息', icon: 'none' })
  }
}

// ─── Lifecycle ────────────────────────────────────
onLoad((options) => {
  orderId.value = options?.orderId || ''
  fetchOrder()
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f7f7f7;
}

/* ── State Card ────────────────────────────────── */
.state-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 32rpx;
  text-align: center;
}

.state-icon {
  font-size: 80rpx;
  margin-bottom: 24rpx;
}

.state-title {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 12rpx;
}

.state-desc {
  display: block;
  font-size: 26rpx;
  color: #999;
  margin-bottom: 32rpx;
  line-height: 1.5;
}

.state-button {
  padding: 16rpx 48rpx;
  border-radius: 40rpx;
  background: #ff7a1a;
  color: #fff;
  font-size: 28rpx;
  font-weight: 500;
  border: none;
  line-height: 1.4;
}

/* ── Content ──────────────────────────────────── */
.content {
  padding-bottom: calc(120rpx + env(safe-area-inset-bottom));
}

/* ── Status Banner ─────────────────────────────── */
.status-banner {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 48rpx 32rpx 40rpx;
  text-align: center;
}

.banner--pending {
  background: linear-gradient(180deg, #fff3e0, #ffecd2);
}

.banner--paid {
  background: linear-gradient(180deg, #e8f5e9, #c8e6c9);
}

.banner--accepted {
  background: linear-gradient(180deg, #e3f2fd, #bbdefb);
}

.banner--delivering {
  background: linear-gradient(180deg, #f3e5f5, #e1bee7);
}

.banner--done {
  background: linear-gradient(180deg, #e8f5e9, #c8e6c9);
}

.banner--closed {
  background: linear-gradient(180deg, #f5f5f5, #eeeeee);
}

.status-icon-large {
  font-size: 72rpx;
  margin-bottom: 16rpx;
}

.status-title {
  display: block;
  font-size: 36rpx;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 8rpx;
}

.status-desc {
  display: block;
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
}

/* ── Section / Card ────────────────────────────── */
.section {
  margin: 0 24rpx 20rpx;
}

.card {
  padding: 28rpx;
  border-radius: 24rpx;
  background: #fff;
}

.section-head {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 20rpx;
}

.section-icon {
  font-size: 32rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #1a1a1a;
}

/* ── Address ───────────────────────────────────── */
.address-info {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.address-contact {
  display: flex;
  gap: 24rpx;
}

.contact-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

.contact-phone {
  font-size: 28rpx;
  color: #666;
}

.address-text {
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
}

/* ── Shop Row ──────────────────────────────────── */
.shop-row {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.shop-logo {
  width: 80rpx;
  height: 80rpx;
  border-radius: 16rpx;
  flex-shrink: 0;
  background: #f0f0f0;
}

.shop-logo--placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ffe0cc, #ffcc99);
}

.shop-logo-text {
  font-size: 36rpx;
  font-weight: 700;
  color: #ff7a1a;
}

.shop-info {
  flex: 1;
  min-width: 0;
}

.shop-name {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #1a1a1a;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.shop-detail {
  display: block;
  margin-top: 4rpx;
  font-size: 22rpx;
  color: #999;
}

/* ── Items List ────────────────────────────────── */
.items-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.item-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.item-img {
  width: 80rpx;
  height: 80rpx;
  border-radius: 16rpx;
  flex-shrink: 0;
  background: #f0f0f0;
}

.item-img--placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
}

.item-img-text {
  font-size: 28rpx;
  color: #ccc;
  font-weight: 600;
}

.item-body {
  flex: 1;
  min-width: 0;
}

.item-name {
  display: block;
  font-size: 28rpx;
  font-weight: 500;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-spec {
  display: block;
  margin-top: 4rpx;
  font-size: 22rpx;
  color: #999;
}

.item-price {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4rpx;
  flex-shrink: 0;
}

.item-unit-price {
  font-size: 26rpx;
  color: #666;
}

.item-qty {
  font-size: 22rpx;
  color: #999;
}

/* ── Price Rows ────────────────────────────────── */
.price-rows {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price-row--total {
  margin-top: 0;
}

.price-label {
  font-size: 26rpx;
  color: #666;
}

.price-label--total {
  font-size: 30rpx;
  font-weight: 600;
  color: #1a1a1a;
}

.price-value {
  font-size: 26rpx;
  color: #333;
  font-weight: 500;
}

.price-value--discount {
  color: #ff7a1a;
}

.price-value--total {
  font-size: 32rpx;
  font-weight: 700;
  color: #ff7a1a;
}

.price-divider {
  height: 1rpx;
  background: #f0f0f0;
  margin: 20rpx 0;
}

/* ── Info Rows ─────────────────────────────────── */
.info-rows {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 24rpx;
}

.info-label {
  font-size: 26rpx;
  color: #999;
  flex-shrink: 0;
}

.info-value {
  font-size: 26rpx;
  color: #333;
  text-align: right;
  word-break: break-all;
}

/* ── Timeline ──────────────────────────────────── */
.timeline {
  display: flex;
  flex-direction: column;
  padding-left: 16rpx;
}

.timeline-step {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
  padding-bottom: 28rpx;
}

.timeline-step:last-child {
  padding-bottom: 0;
}

.timeline-dot {
  width: 36rpx;
  height: 36rpx;
  border-radius: 50%;
  background: #e0e0e0;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1;
  margin-top: 2rpx;
}

.timeline-dot--active {
  background: #ff7a1a;
}

.timeline-dot-check {
  font-size: 20rpx;
  color: #fff;
  font-weight: 700;
}

.timeline-line {
  position: absolute;
  left: 33rpx;
  top: 40rpx;
  width: 3rpx;
  height: calc(100% - 12rpx);
  background: #e0e0e0;
}

.timeline-line--active {
  background: #ff7a1a;
}

.timeline-content {
  flex: 1;
  min-width: 0;
}

.timeline-title {
  display: block;
  font-size: 28rpx;
  color: #999;
  line-height: 1.4;
}

.timeline-title--active {
  color: #1a1a1a;
  font-weight: 600;
}

.timeline-time {
  display: block;
  margin-top: 4rpx;
  font-size: 22rpx;
  color: #bbb;
}

/* ── Spacer ────────────────────────────────────── */
.spacer {
  height: 40rpx;
}

/* ── Bottom Action Bar ─────────────────────────── */
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  gap: 20rpx;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -2rpx 16rpx rgba(0, 0, 0, 0.06);
  z-index: 10;
}

.bottom-btn {
  flex: 1;
  padding: 22rpx 0;
  border-radius: 44rpx;
  font-size: 28rpx;
  font-weight: 500;
  border: none;
  text-align: center;
  line-height: 1.4;
}

.bottom-btn--primary {
  background: linear-gradient(135deg, #ff7a1a, #ff6b35);
}

.bottom-btn--primary .bottom-btn-text {
  color: #fff;
}

.bottom-btn--default {
  background: #f5f5f5;
  border: 1rpx solid #e0e0e0;
}

.bottom-btn--default .bottom-btn-text {
  color: #666;
}
</style>
