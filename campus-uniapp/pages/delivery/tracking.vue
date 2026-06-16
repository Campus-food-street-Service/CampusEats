<template>
  <view class="page">
    <map
      id="deliveryMap"
      class="map"
      :latitude="mapCenter.latitude"
      :longitude="mapCenter.longitude"
      :markers="markers"
      :polyline="polyline"
      :scale="14"
      :show-location="false"
      @markertap="onMarkerTap"
    />

    <view class="status-bar">
      <view class="status-dot" :class="wsStatusClass" />
      <text class="status-text">{{ statusLabel }}</text>
    </view>

    <view class="bottom-panel">
      <view v-if="rider" class="rider-card">
        <view class="rider-avatar">
          <text class="rider-avatar-text">{{ rider.name?.charAt(0) || '骑' }}</text>
        </view>
        <view class="rider-info">
          <text class="rider-name">{{ rider.name || '骑手' }}</text>
          <text class="rider-meta">{{ rider.vehicle || '电动车' }} · {{ rider.plateNo || '' }}</text>
        </view>
        <view class="rider-actions">
          <view class="action-btn action-btn--call" @click="callRider">
            <text class="action-btn-icon">📞</text>
            <text class="action-btn-text">电话</text>
          </view>
          <view class="action-btn action-btn--msg" @click="messageRider">
            <text class="action-btn-icon">💬</text>
            <text class="action-btn-text">消息</text>
          </view>
        </view>
      </view>

      <view v-else class="rider-card rider-card--empty">
        <text class="empty-rider-text">正在分配骑手，请稍候...</text>
      </view>

      <view class="progress-track">
        <view
          v-for="(step, idx) in progressSteps"
          :key="idx"
          class="progress-step"
          :class="step.active ? 'progress-step--active' : ''"
        >
          <view class="step-dot" />
          <text class="step-label">{{ step.label }}</text>
        </view>
      </view>

      <view class="order-summary">
        <text class="summary-title">配送信息</text>
        <view class="summary-row">
          <text class="summary-label">订单号</text>
          <text class="summary-value">{{ orderId }}</text>
        </view>
        <view class="summary-row">
          <text class="summary-label">预计送达</text>
          <text class="summary-value">{{ estimatedArrival }}</text>
        </view>
        <view v-if="distanceText" class="summary-row">
          <text class="summary-label">距离</text>
          <text class="summary-value">{{ distanceText }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { get } from '../../utils/request.js'
import { appConfig } from '../../config/index.js'

const orderId = ref('')
const rider = ref(null)
const deliveryStatus = ref('pending')
const estimatedArrival = ref('--')
const distanceText = ref('')
const wsStatus = ref('disconnected')

const pickup = reactive({ latitude: 30.516, longitude: 114.404, name: '南区食堂' })
const destination = reactive({ latitude: 30.520, longitude: 114.410, name: '学生宿舍6栋' })
const riderPosition = reactive({ latitude: 30.517, longitude: 114.406 })

let socketTask = null
let reconnectAttempts = 0
const MAX_RECONNECT = 3
let reconnectTimer = null

const mapCenter = computed(() => ({
  latitude: (pickup.latitude + destination.latitude) / 2,
  longitude: (pickup.longitude + destination.longitude) / 2
}))

const MARKER_COLORS = {
  pickup: '#ff6b35',
  rider: '#3478f6',
  destination: '#34c759'
}

const markers = computed(() => {
  const list = [
    {
      id: 1,
      latitude: pickup.latitude,
      longitude: pickup.longitude,
      title: pickup.name,
      iconPath: '/static/marker-pickup.png',
      width: 28,
      height: 36,
      callout: {
        content: pickup.name,
        color: '#fff',
        fontSize: 12,
        borderRadius: 8,
        bgColor: MARKER_COLORS.pickup,
        padding: 6,
        display: 'ALWAYS'
      }
    },
    {
      id: 2,
      latitude: destination.latitude,
      longitude: destination.longitude,
      title: destination.name,
      iconPath: '/static/marker-dest.png',
      width: 28,
      height: 36,
      callout: {
        content: destination.name,
        color: '#fff',
        fontSize: 12,
        borderRadius: 8,
        bgColor: MARKER_COLORS.destination,
        padding: 6,
        display: 'ALWAYS'
      }
    }
  ]

  if (deliveryStatus.value !== 'pending' && deliveryStatus.value !== 'completed') {
    list.push({
      id: 3,
      latitude: riderPosition.latitude,
      longitude: riderPosition.longitude,
      title: '骑手位置',
      iconPath: '/static/marker-rider.png',
      width: 32,
      height: 40,
      callout: {
        content: '骑手',
        color: '#fff',
        fontSize: 12,
        borderRadius: 8,
        bgColor: MARKER_COLORS.rider,
        padding: 6,
        display: 'ALWAYS'
      }
    })
  }

  return list
})

const polyline = computed(() => {
  if (deliveryStatus.value === 'pending' || deliveryStatus.value === 'completed') return []

  return [
    {
      points: [
        { latitude: pickup.latitude, longitude: pickup.longitude },
        { latitude: riderPosition.latitude, longitude: riderPosition.longitude },
        { latitude: destination.latitude, longitude: destination.longitude }
      ],
      color: '#ff6b35',
      width: 4,
      dottedLine: false,
      arrowLine: true,
      borderColor: '#ff9a6c',
      borderWidth: 2
    }
  ]
})

const STATUS_MAP = {
  pending: { label: '等待骑手接单', class: 'pending' },
  accepted: { label: '骑手已接单，正在前往取餐', class: 'accepted' },
  picked_up: { label: '骑手已取餐，配送中', class: 'delivering' },
  delivering: { label: '配送中，即将送达', class: 'delivering' },
  completed: { label: '已送达', class: 'completed' }
}

const statusLabel = computed(() => {
  if (wsStatus.value === 'connecting') return '连接中...'
  if (wsStatus.value === 'disconnected' && reconnectAttempts >= MAX_RECONNECT) {
    return '连接断开，请稍后再试'
  }
  return STATUS_MAP[deliveryStatus.value]?.label || '查询配送状态...'
})

const wsStatusClass = computed(() => {
  if (wsStatus.value === 'connected') return 'dot--connected'
  if (wsStatus.value === 'connecting') return 'dot--connecting'
  return 'dot--disconnected'
})

const progressSteps = computed(() => {
  const current = deliveryStatus.value
  return [
    { label: '已下单', active: true },
    { label: '骑手接单', active: ['accepted', 'picked_up', 'delivering', 'completed'].includes(current) },
    { label: '取餐中', active: ['picked_up', 'delivering', 'completed'].includes(current) },
    { label: '配送中', active: ['delivering', 'completed'].includes(current) },
    { label: '已送达', active: current === 'completed' }
  ]
})

function onMarkerTap(e) {
  const markerId = e.detail?.markerId || e.markerId
  if (markerId === 3) {
    uni.showToast({ title: '骑手正在赶来', icon: 'none' })
  }
}

function callRider() {
  if (!rider.value?.phone) {
    uni.showToast({ title: '暂无骑手电话', icon: 'none' })
    return
  }
  uni.makePhoneCall({ phoneNumber: rider.value.phone })
}

function messageRider() {
  uni.showToast({ title: '消息功能开发中', icon: 'none' })
}

async function fetchTrackData() {
  try {
    const res = await get(`/api/delivery/track/${orderId.value}`)
    const data = res?.data || res

    if (data) {
      if (data.pickup) {
        pickup.latitude = Number(data.pickup.latitude) || pickup.latitude
        pickup.longitude = Number(data.pickup.longitude) || pickup.longitude
        pickup.name = data.pickup.name || pickup.name
      }
      if (data.destination) {
        destination.latitude = Number(data.destination.latitude) || destination.latitude
        destination.longitude = Number(data.destination.longitude) || destination.longitude
        destination.name = data.destination.name || destination.name
      }
      if (data.riderPosition) {
        riderPosition.latitude = Number(data.riderPosition.latitude) || riderPosition.latitude
        riderPosition.longitude = Number(data.riderPosition.longitude) || riderPosition.longitude
      }
      if (data.rider) {
        rider.value = data.rider
      }
      if (data.status) {
        deliveryStatus.value = data.status
      }
      if (data.estimatedArrival) {
        estimatedArrival.value = data.estimatedArrival
      }
      if (data.distance) {
        distanceText.value = data.distance
      }
    }
  } catch (err) {
    console.error('fetchTrackData failed:', err)
  }
}

function buildWsUrl() {
  const base = (appConfig.wsUrl || 'wss://api.example.com').replace(/\/$/, '')
  const token = uni.getStorageSync('token') || ''
  return `${base}/ws/delivery/${orderId.value}${token ? `?token=${encodeURIComponent(token)}` : ''}`
}

function connectWebSocket() {
  if (socketTask) {
    socketTask.close({})
    socketTask = null
  }

  if (reconnectAttempts >= MAX_RECONNECT) {
    wsStatus.value = 'disconnected'
    return
  }

  wsStatus.value = 'connecting'

  const url = buildWsUrl()
  socketTask = uni.connectSocket({
    url,
    complete: () => {}
  })

  if (!socketTask) return

  socketTask.onOpen(() => {
    wsStatus.value = 'connected'
    reconnectAttempts = 0
  })

  socketTask.onMessage((res) => {
    try {
      const data = typeof res.data === 'string' ? JSON.parse(res.data) : res.data
      handleWsMessage(data)
    } catch (e) {
      console.error('WS parse error:', e)
    }
  })

  socketTask.onClose(() => {
    wsStatus.value = 'disconnected'
    socketTask = null
    scheduleReconnect()
  })

  socketTask.onError(() => {
    wsStatus.value = 'disconnected'
    socketTask = null
    scheduleReconnect()
  })
}

function handleWsMessage(data) {
  if (data.type === 'position' && data.latitude && data.longitude) {
    riderPosition.latitude = Number(data.latitude)
    riderPosition.longitude = Number(data.longitude)
  }
  if (data.status) {
    deliveryStatus.value = data.status
  }
  if (data.rider) {
    rider.value = data.rider
  }
  if (data.estimatedArrival) {
    estimatedArrival.value = data.estimatedArrival
  }
  if (data.distance) {
    distanceText.value = data.distance
  }
}

function scheduleReconnect() {
  if (reconnectAttempts >= MAX_RECONNECT) return
  if (reconnectTimer) clearTimeout(reconnectTimer)

  reconnectAttempts++
  const delay = Math.min(1000 * Math.pow(2, reconnectAttempts - 1), 8000)

  reconnectTimer = setTimeout(() => {
    connectWebSocket()
  }, delay)
}

function disconnectWebSocket() {
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
    reconnectTimer = null
  }
  if (socketTask) {
    socketTask.close({})
    socketTask = null
  }
  wsStatus.value = 'disconnected'
  reconnectAttempts = MAX_RECONNECT
}

onLoad((query = {}) => {
  orderId.value = query.orderId || query.id || ''
})

onMounted(async () => {
  if (orderId.value) {
    await fetchTrackData()
    connectWebSocket()
  }
})

onBeforeUnmount(() => {
  disconnectWebSocket()
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f7f7f7;
}

.map {
  width: 750rpx;
  height: 560rpx;
}

.status-bar {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 18rpx 28rpx;
  background: #fff;
  border-bottom: 1rpx solid #f0f0f0;
}

.status-dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  background: #ccc;
}

.dot--connected {
  background: #34c759;
}

.dot--connecting {
  background: #ff9500;
  animation: blink 1s infinite;
}

.dot--disconnected {
  background: #ff3b30;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

.status-text {
  font-size: 26rpx;
  color: #555;
}

.bottom-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 18rpx;
  padding: 22rpx 24rpx;
}

.rider-card {
  display: flex;
  align-items: center;
  gap: 20rpx;
  padding: 24rpx;
  border-radius: 24rpx;
  background: #fff;
}

.rider-card--empty {
  justify-content: center;
  padding: 32rpx 24rpx;
}

.empty-rider-text {
  color: #999;
  font-size: 28rpx;
}

.rider-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff8f3d, #ff6b35);
  flex-shrink: 0;
}

.rider-avatar-text {
  color: #fff;
  font-size: 34rpx;
  font-weight: 800;
}

.rider-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 6rpx;
}

.rider-name {
  font-size: 30rpx;
  font-weight: 700;
  color: #222;
}

.rider-meta {
  font-size: 24rpx;
  color: #999;
}

.rider-actions {
  display: flex;
  gap: 16rpx;
  flex-shrink: 0;
}

.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6rpx;
  padding: 14rpx 20rpx;
  border-radius: 16rpx;
  background: #f5f5f5;
}

.action-btn--call {
  background: #fff4ed;
}

.action-btn--msg {
  background: #edf4ff;
}

.action-btn-icon {
  font-size: 32rpx;
}

.action-btn-text {
  font-size: 20rpx;
  color: #666;
  font-weight: 700;
}

.progress-track {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 16rpx;
  border-radius: 24rpx;
  background: #fff;
}

.progress-step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10rpx;
  position: relative;
}

.progress-step:not(:last-child)::after {
  content: '';
  position: absolute;
  top: 12rpx;
  right: -50%;
  width: 100%;
  height: 4rpx;
  background: #e0e0e0;
}

.progress-step--active:not(:last-child)::after {
  background: #ff6b35;
}

.step-dot {
  width: 18rpx;
  height: 18rpx;
  border-radius: 50%;
  background: #e0e0e0;
}

.progress-step--active .step-dot {
  background: #ff6b35;
}

.step-label {
  font-size: 20rpx;
  color: #bbb;
  white-space: nowrap;
}

.progress-step--active .step-label {
  color: #ff6b35;
  font-weight: 700;
}

.order-summary {
  padding: 24rpx;
  border-radius: 24rpx;
  background: #fff;
}

.summary-title {
  display: block;
  font-size: 28rpx;
  font-weight: 700;
  color: #222;
  margin-bottom: 16rpx;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8rpx 0;
}

.summary-label {
  font-size: 24rpx;
  color: #999;
}

.summary-value {
  font-size: 24rpx;
  color: #333;
  font-weight: 600;
}
</style>
