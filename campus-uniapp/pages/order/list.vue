<template>
  <view class="page">
    <!-- Header -->
    <view class="hero">
      <text class="title">我的订单</text>
      <text class="subtitle">追踪订单进度 · 管理全部订单</text>

      <scroll-view scroll-x class="tabs-scroll" :show-scrollbar="false">
        <view class="tabs-row">
          <view
            v-for="tab in statusTabs"
            :key="tab.value"
            class="tab"
            :class="activeTab === tab.value ? 'tab--active' : ''"
            @click="switchTab(tab.value)"
          >
            <text class="tab-text">{{ tab.label }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- Skeleton Loading -->
    <view v-if="loading" class="skeleton">
      <view v-for="n in 4" :key="n" class="skeleton-card">
        <view class="skeleton-row">
          <view class="skeleton-img" />
          <view class="skeleton-lines">
            <view class="skeleton-line skeleton-line--md" />
            <view class="skeleton-line skeleton-line--sm" />
          </view>
        </view>
        <view class="skeleton-line skeleton-line--lg" style="margin-top: 24rpx" />
        <view class="skeleton-line" />
      </view>
    </view>

    <!-- Error -->
    <view v-else-if="loadError" class="state-card">
      <text class="state-icon">😵</text>
      <text class="state-title">加载失败</text>
      <text class="state-desc">{{ loadError }}</text>
      <button class="state-button" @click="fetchOrders">重新加载</button>
    </view>

    <!-- Empty -->
    <view v-else-if="orders.length === 0" class="state-card">
      <text class="state-icon">📦</text>
      <text class="state-title">暂无订单</text>
      <text class="state-desc">{{ activeTab === '' ? '还没有下过单，去逛逛吧' : '没有该状态的订单' }}</text>
      <button v-if="activeTab === ''" class="state-button" @click="goHome">去逛逛</button>
    </view>

    <!-- Order List -->
    <view v-else class="content">
      <view
        v-for="order in orders"
        :key="order.id"
        class="order-card"
        :class="isClosedOrder(order) ? 'order-card--closed' : ''"
        @click="goDetail(order.id)"
      >
        <!-- Shop Info -->
        <view class="order-head">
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
            <view class="status-row">
              <text class="order-no">订单号: {{ order.orderNo }}</text>
            </view>
          </view>
          <view class="status-badge" :class="statusBadgeClass(order.status)">
            <text class="status-badge-text">{{ statusLabel(order.status) }}</text>
          </view>
        </view>

        <view class="order-divider" />

        <!-- Order Items Preview -->
        <view class="order-items">
          <view v-for="(item, idx) in (order.items || []).slice(0, 3)" :key="idx" class="item-preview">
            <image
              v-if="item.productImage"
              :src="item.productImage"
              class="item-img"
              mode="aspectFill"
            />
            <view v-else class="item-img item-img--placeholder">
              <text class="item-img-text">餐</text>
            </view>
            <text class="item-name">{{ item.productName }}</text>
            <text class="item-qty">x{{ item.quantity }}</text>
          </view>
          <view v-if="(order.items || []).length > 3" class="item-more">
            <text class="item-more-text">等{{ order.items.length }}件商品</text>
          </view>
        </view>

        <view class="order-divider" />

        <!-- Total & Time -->
        <view class="order-footer">
          <view class="order-time">
            <text class="time-label">{{ order.createTime ? formatTime(order.createTime) : '' }}</text>
          </view>
          <view class="order-total">
            <text class="total-label">合计</text>
            <text class="total-price">¥{{ money(order.payAmount) }}</text>
          </view>
        </view>

        <!-- Action Buttons -->
        <view
          v-if="getActions(order).length > 0"
          class="order-actions"
          @click.stop
        >
          <button
            v-for="action in getActions(order)"
            :key="action.key"
            class="action-btn"
            :class="action.type === 'primary' ? 'action-btn--primary' : 'action-btn--default'"
            @click="action.handler(order)"
          >
            <text class="action-btn-text">{{ action.label }}</text>
          </button>
        </view>
      </view>

      <!-- Pagination -->
      <view v-if="total > 0" class="bottom">
        <text v-if="loadingMore" class="bottom-text">加载中…</text>
        <text v-else-if="noMore" class="bottom-text">没有更多了</text>
        <text v-else class="bottom-text" @click="loadMore">上拉加载更多</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { get, post } from '../../utils/request.js'

// ─── Status Tabs ──────────────────────────────────
const statusTabs = [
  { label: '全部', value: '' },
  { label: '待支付', value: '0' },
  { label: '进行中', value: 'inProgress' },
  { label: '已完成', value: '4' },
  { label: '已关闭', value: 'closed' }
]
const activeTab = ref('')

// ─── State ────────────────────────────────────────
const orders = ref([])
const loading = ref(true)
const loadingMore = ref(false)
const loadError = ref('')
const page = ref(1)
const size = 10
const total = ref(0)

// ─── Computed ─────────────────────────────────────
const noMore = computed(() => orders.value.length >= total.value)

// ─── Helpers ──────────────────────────────────────
function money(val) {
  if (val === null || val === undefined) return '0.00'
  return Number(val).toFixed(2)
}

function formatTime(time) {
  if (!time) return ''
  const d = new Date(time)
  const now = new Date()
  const diffMs = now - d
  const diffMin = Math.floor(diffMs / 60000)

  if (diffMin < 1) return '刚刚'
  if (diffMin < 60) return `${diffMin}分钟前`

  const diffHour = Math.floor(diffMin / 60)
  if (diffHour < 24) return `${diffHour}小时前`

  const diffDay = Math.floor(diffHour / 24)
  if (diffDay < 7) return `${diffDay}天前`

  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const mins = String(d.getMinutes()).padStart(2, '0')
  return `${month}-${day} ${hours}:${mins}`
}

function isClosedOrder(order) {
  return order && (order.status === '5' || order.status === '6')
}

function statusLabel(status) {
  const map = {
    '0': '待支付',
    '1': '已支付',
    '2': '商家接单',
    '3': '配送中',
    '4': '已完成',
    '5': '已取消',
    '6': '已退款'
  }
  return map[status] || status
}

function statusBadgeClass(status) {
  if (status === '0') return 'status--pending'
  if (status === '1' || status === '2' || status === '3') return 'status--active'
  if (status === '4') return 'status--done'
  if (status === '5' || status === '6') return 'status--closed'
  return ''
}

// ─── Actions ──────────────────────────────────────
function getActions(order) {
  const status = order.status
  const actions = []

  if (status === '0') {
    actions.push({ key: 'pay', label: '去支付', type: 'primary', handler: goPay })
    actions.push({ key: 'cancel', label: '取消订单', type: 'default', handler: cancelOrder })
  } else if (status === '1' || status === '2') {
    actions.push({ key: 'refund', label: '申请退款', type: 'default', handler: applyRefund })
    actions.push({ key: 'reorder', label: '再来一单', type: 'default', handler: reorder })
  } else if (status === '3') {
    actions.push({ key: 'confirm', label: '确认收货', type: 'primary', handler: confirmReceive })
    actions.push({ key: 'track', label: '查看配送', type: 'default', handler: trackDelivery })
  } else if (status === '4') {
    if (!order.reviewed) {
      actions.push({ key: 'review', label: '去评价', type: 'primary', handler: goReview })
    }
    actions.push({ key: 'reorder', label: '再来一单', type: order.reviewed ? 'primary' : 'default', handler: reorder })
  } else if (status === '5' || status === '6') {
    actions.push({ key: 'reorder', label: '再来一单', type: 'primary', handler: reorder })
  }

  return actions
}

function mapApiStatus(tabValue) {
  if (tabValue === 'inProgress') return '1,2,3'
  if (tabValue === 'closed') return '5,6'
  return tabValue
}

// ─── Data Fetching ────────────────────────────────
async function fetchOrders(resetPage = true) {
  if (resetPage) {
    page.value = 1
    orders.value = []
  }

  loading.value = true
  loadError.value = ''

  try {
    const params = {
      page: page.value,
      size: size
    }
    const apiStatus = mapApiStatus(activeTab.value)
    if (apiStatus) {
      params.status = apiStatus
    }

    const res = await get('/api/order/list', params)
    const data = res?.data ?? res
    const records = Array.isArray(data?.records) ? data.records : (Array.isArray(data) ? data : [])

    if (resetPage) {
      orders.value = records
    } else {
      orders.value = [...orders.value, ...records]
    }
    total.value = data?.total ?? records.length

    // 标记已评价的订单
    const completedOrders = records.filter(o => o.status === '4')
    for (const order of completedOrders) {
      try {
        const reviewRes = await get(`/api/review/order/${order.id}`)
        const reviewData = reviewRes?.data ?? reviewRes
        order.reviewed = !!(reviewData && reviewData.id)
      } catch (e) {
        order.reviewed = false
      }
    }
  } catch (err) {
    loadError.value = err.message || '网络异常，请稍后重试'
    if (!resetPage) {
      page.value = Math.max(1, page.value - 1)
    }
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

async function loadMore() {
  if (loadingMore.value || noMore.value) return
  loadingMore.value = true
  page.value += 1
  await fetchOrders(false)
}

// ─── Tab Switching ────────────────────────────────
function switchTab(tab) {
  if (activeTab.value === tab) return
  activeTab.value = tab
  fetchOrders()
}

// ─── Navigation ───────────────────────────────────
function goDetail(orderId) {
  uni.navigateTo({ url: `/pages/order/detail?orderId=${orderId}` })
}

async function goPay(order) {
  try {
    const res = await post('/api/payment-order/create', { orderIds: [order.id] })
    const data = res?.data ?? res
    if (!data.paymentNo) {
      uni.showToast({ title: '创建支付单失败', icon: 'none' })
      return
    }
    uni.navigateTo({ url: `/pages/order/payment?paymentNo=${encodeURIComponent(data.paymentNo)}` })
  } catch (e) {
    uni.showToast({ title: e.message || '支付失败', icon: 'none' })
  }
}

function goHome() {
  uni.switchTab({ url: '/pages/home/index' })
}

// ─── Order Mutations ──────────────────────────────
async function confirmReceive(order) {
  uni.showModal({
    title: '确认收货',
    content: '确认已收到商品？',
    success: async (res) => {
      if (!res.confirm) return
      try {
        await post(`/api/order/${order.id}/confirm`)
        uni.showToast({ title: '已确认收货', icon: 'success' })
        loadOrders()
      } catch (err) {
        uni.showToast({ title: err.message || '确认失败', icon: 'none' })
      }
    }
  })
}

async function cancelOrder(order) {
  uni.showModal({
    title: '确认取消',
    content: '确定要取消该订单吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await post(`/api/order/${order.id}/cancel`)
          uni.showToast({ title: '订单已取消', icon: 'success' })
          fetchOrders()
        } catch (err) {
          uni.showToast({ title: err.message || '取消失败', icon: 'none' })
        }
      }
    }
  })
}

async function applyRefund(order) {
  uni.showModal({
    title: '申请退款',
    content: `确定要为订单 ${order.orderNo} 申请退款吗？`,
    success: async (res) => {
      if (res.confirm) {
        try {
          await post(`/api/refund/${order.id}`)
          uni.showToast({ title: '退款申请已提交', icon: 'success' })
          fetchOrders()
        } catch (err) {
          uni.showToast({ title: err.message || '退款提交失败', icon: 'none' })
        }
      }
    }
  })
}

function goReview(order) {
  uni.navigateTo({ url: `/pages/review/create?orderId=${order.id}` })
}

async function reorder(order) {
  try {
    await post(`/api/order/${order.id}/reorder`)
    uni.showToast({ title: '已加入购物车', icon: 'success' })
    uni.switchTab({ url: '/pages/cart/index' })
  } catch (err) {
    uni.showToast({ title: err.message || '操作失败', icon: 'none' })
  }
}

function trackDelivery(order) {
  uni.navigateTo({ url: `/pages/delivery/tracking?orderId=${order.id}` })
}

// ─── Lifecycle ────────────────────────────────────
onShow(() => {
  fetchOrders()
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f7f7f7;
}

/* ── Hero ─────────────────────────────────────── */
.hero {
  padding: 24rpx 32rpx 0;
  background: #fff;
}

.title {
  display: block;
  font-size: 40rpx;
  font-weight: 700;
  color: #1a1a1a;
  line-height: 1.3;
}

.subtitle {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #999;
  line-height: 1.4;
}

/* ── Tabs ─────────────────────────────────────── */
.tabs-scroll {
  margin-top: 20rpx;
  white-space: nowrap;
}

.tabs-row {
  display: inline-flex;
  gap: 0;
  padding-bottom: 8rpx;
}

.tab {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 14rpx 28rpx;
  margin-right: 8rpx;
  border-radius: 40rpx;
  background: #f5f5f5;
  transition: all 0.2s;
}

.tab--active {
  background: #ff7a1a;
}

.tab--active .tab-text {
  color: #fff;
  font-weight: 600;
}

.tab-text {
  font-size: 26rpx;
  color: #666;
}

/* ── Skeleton ─────────────────────────────────── */
.skeleton {
  padding: 24rpx 32rpx;
}

.skeleton-card {
  padding: 28rpx;
  margin-bottom: 20rpx;
  border-radius: 24rpx;
  background: #fff;
}

.skeleton-row {
  display: flex;
  gap: 16rpx;
  align-items: center;
}

.skeleton-img {
  width: 80rpx;
  height: 80rpx;
  border-radius: 16rpx;
  background: #e8e8e8;
  flex-shrink: 0;
}

.skeleton-lines {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.skeleton-line {
  height: 20rpx;
  border-radius: 6rpx;
  background: #e8e8e8;
}

.skeleton-line--sm {
  width: 45%;
}

.skeleton-line--md {
  width: 65%;
}

.skeleton-line--lg {
  width: 80%;
}

/* ── State Card ────────────────────────────────── */
.state-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 32rpx;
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
  padding: 24rpx 32rpx;
}

/* ── Order Card ───────────────────────────────── */
.order-card {
  padding: 28rpx;
  margin-bottom: 20rpx;
  border-radius: 24rpx;
  background: #fff;
  transition: opacity 0.2s;
}

.order-card:active {
  opacity: 0.95;
}

.order-card--closed {
  opacity: 0.65;
  background: #f9f9f9;
}

.order-head {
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
  font-size: 30rpx;
  font-weight: 600;
  color: #1a1a1a;
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-row {
  margin-top: 4rpx;
}

.order-no {
  font-size: 22rpx;
  color: #999;
}

/* ── Status Badge ─────────────────────────────── */
.status-badge {
  flex-shrink: 0;
  padding: 8rpx 18rpx;
  border-radius: 20rpx;
}

.status-badge-text {
  font-size: 22rpx;
  font-weight: 500;
}

.status--pending {
  background: #fff3e0;
}
.status--pending .status-badge-text {
  color: #ff7a1a;
}

.status--active {
  background: #e8f5e9;
}
.status--active .status-badge-text {
  color: #2e7d32;
}

.status--done {
  background: #e3f2fd;
}
.status--done .status-badge-text {
  color: #1565c0;
}

.status--closed {
  background: #f5f5f5;
}
.status--closed .status-badge-text {
  color: #999;
}

/* ── Divider ──────────────────────────────────── */
.order-divider {
  height: 1rpx;
  background: #f0f0f0;
  margin: 20rpx 0;
}

/* ── Order Items ──────────────────────────────── */
.order-items {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.item-preview {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.item-img {
  width: 64rpx;
  height: 64rpx;
  border-radius: 12rpx;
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
  font-size: 24rpx;
  color: #ccc;
  font-weight: 600;
}

.item-name {
  flex: 1;
  font-size: 26rpx;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-qty {
  font-size: 24rpx;
  color: #999;
  flex-shrink: 0;
}

.item-more {
  padding-top: 4rpx;
}

.item-more-text {
  font-size: 24rpx;
  color: #bbb;
}

/* ── Order Footer ─────────────────────────────── */
.order-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.order-time {
  flex-shrink: 0;
}

.time-label {
  font-size: 24rpx;
  color: #bbb;
}

.order-total {
  display: flex;
  align-items: baseline;
  gap: 8rpx;
}

.total-label {
  font-size: 24rpx;
  color: #999;
}

.total-price {
  font-size: 30rpx;
  font-weight: 700;
  color: #ff7a1a;
}

/* ── Action Buttons ───────────────────────────── */
.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 16rpx;
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #f0f0f0;
}

.action-btn {
  padding: 12rpx 28rpx;
  border-radius: 36rpx;
  font-size: 24rpx;
  border: none;
  line-height: 1.4;
  min-width: 140rpx;
  text-align: center;
}

.action-btn--primary {
  background: linear-gradient(135deg, #ff7a1a, #ff6b35);
}

.action-btn--primary .action-btn-text {
  color: #fff;
  font-weight: 600;
}

.action-btn--default {
  background: #f5f5f5;
  border: 1rpx solid #e0e0e0;
}

.action-btn--default .action-btn-text {
  color: #666;
}

/* ── Bottom ───────────────────────────────────── */
.bottom {
  display: flex;
  justify-content: center;
  padding: 32rpx 0 48rpx;
}

.bottom-text {
  font-size: 26rpx;
  color: #bbb;
}
</style>
