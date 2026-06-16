<template>
  <view class="page">
    <view class="header">
      <text class="title">{{ shopName }}</text>
      <text class="logout" @click="logout">退出</text>
    </view>

    <view class="tabs">
      <text :class="['tab', activeTab === s.value && 'tab-active']" v-for="s in tabList" :key="s.value" @click="switchTab(s.value)">
        {{ s.label }}
        <text v-if="s.count > 0" class="badge">{{ s.count }}</text>
      </text>
    </view>

    <scroll-view scroll-y class="order-list">
      <view v-if="loading" class="loading"><text>加载中...</text></view>
      <view v-else-if="orders.length === 0" class="empty"><text>暂无订单</text></view>

      <view v-for="order in orders" :key="order.id" class="order-card">
        <view class="order-top">
          <text class="order-no">#{{ order.orderNo?.slice(-6) }}</text>
          <text :class="['status-tag', 'status-' + order.status]">{{ statusText(order.status) }}</text>
        </view>
        <view class="order-info">
          <text class="info-line">联系人: {{ order.contactName }} {{ order.contactPhone }}</text>
          <text class="info-line">地址: {{ order.deliveryAddress }}</text>
          <text class="info-line">金额: ¥{{ order.payAmount }} (配送费 ¥{{ order.deliveryFee || 0 }})</text>
          <text class="info-line" v-if="order.remark">备注: {{ order.remark }}</text>
          <text class="info-line time">{{ order.createTime }}</text>
        </view>
        <view class="order-actions">
          <button v-if="order.status === '1'" class="btn btn-accept" @click="handleAction(order.id, 'accept')">接单</button>
          <button v-if="order.status === '1'" class="btn btn-reject" @click="handleReject(order.id)">拒单</button>
          <button v-if="order.status === '2'" class="btn btn-prepare" @click="handleAction(order.id, 'prepare')">出餐</button>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { get, put } from '../../utils/request.js'

const activeTab = ref('')
const allOrders = ref([])
const loading = ref(false)
const shopName = ref('')

const tabList = computed(() => [
  { label: '新订单', value: '1', count: allOrders.value.filter(o => o.status === '1').length },
  { label: '制作中', value: '2', count: allOrders.value.filter(o => o.status === '2').length },
  { label: '配送中', value: '3', count: 0 },
  { label: '全部', value: '', count: 0 }
])

const orders = computed(() => {
  if (!activeTab.value) return allOrders.value
  return allOrders.value.filter(o => o.status === activeTab.value)
})

function statusText(status) {
  const map = { '0': '待支付', '1': '待接单', '2': '制作中', '3': '配送中', '4': '已完成', '5': '已取消', '6': '已退款' }
  return map[status] || status
}

async function loadOrders() {
  loading.value = true
  try {
    const res = await get('/merchant/order/list', { pageNum: 1, pageSize: 50 })
    allOrders.value = res.rows || []
  } catch (e) {
    console.error('加载订单失败', e)
  } finally {
    loading.value = false
  }
}

function switchTab(val) {
  activeTab.value = val
}

async function handleAction(orderId, action) {
  try {
    await put(`/merchant/order/${orderId}/${action}`)
    uni.showToast({ title: '操作成功', icon: 'success' })
    loadOrders()
  } catch (e) {
    uni.showToast({ title: e.message || '操作失败', icon: 'none' })
  }
}

function handleReject(orderId) {
  uni.showModal({
    title: '确认拒单',
    content: '拒单后将自动退款给用户',
    success: async (res) => {
      if (res.confirm) {
        try {
          await put(`/merchant/order/${orderId}/reject`, { reason: '商家拒单' })
          uni.showToast({ title: '已拒单', icon: 'success' })
          loadOrders()
        } catch (e) {
          uni.showToast({ title: e.message || '拒单失败', icon: 'none' })
        }
      }
    }
  })
}

function logout() {
  uni.removeStorageSync('token')
  uni.removeStorageSync('userRole')
  uni.reLaunch({ url: '/pages/login/index' })
}

onMounted(() => {
  shopName.value = uni.getStorageSync('shopName') || '商家工作台'
  loadOrders()
})
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f5f5; }
.header { background: linear-gradient(135deg, #ff7a1a, #ff9a44); padding: 40rpx 30rpx 30rpx; color: #fff; display: flex; align-items: center; }
.title { font-size: 36rpx; font-weight: 700; flex: 1; }
.logout { font-size: 24rpx; padding: 8rpx 20rpx; border: 1px solid rgba(255,255,255,0.6); border-radius: 20rpx; }

.tabs { display: flex; background: #fff; border-bottom: 1px solid #eee; position: sticky; top: 0; z-index: 10; }
.tab { flex: 1; text-align: center; padding: 24rpx 0; font-size: 26rpx; color: #666; position: relative; }
.tab-active { color: #ff7a1a; font-weight: 600; border-bottom: 4rpx solid #ff7a1a; }
.badge { position: absolute; top: 10rpx; right: 20rpx; background: #ff4d4f; color: #fff; font-size: 20rpx; min-width: 32rpx; height: 32rpx; line-height: 32rpx; border-radius: 16rpx; text-align: center; }

.order-list { height: calc(100vh - 220rpx); }
.loading, .empty { text-align: center; padding: 80rpx 0; color: #999; font-size: 28rpx; }

.order-card { background: #fff; margin: 20rpx; border-radius: 16rpx; padding: 24rpx; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06); }
.order-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx; }
.order-no { font-size: 30rpx; font-weight: 700; color: #222; }
.status-tag { font-size: 22rpx; padding: 4rpx 16rpx; border-radius: 20rpx; }
.status-1 { background: #fff1f0; color: #ff4d4f; }
.status-2 { background: #fff7e6; color: #fa8c16; }
.status-3 { background: #e6f7ff; color: #1890ff; }
.status-4 { background: #f6ffed; color: #52c41a; }
.status-5, .status-6 { background: #f0f0f0; color: #999; }

.order-info { margin-bottom: 16rpx; }
.info-line { display: block; font-size: 24rpx; color: #666; line-height: 40rpx; }
.time { color: #999; font-size: 22rpx; }

.order-actions { display: flex; gap: 16rpx; }
.btn { flex: 1; height: 72rpx; line-height: 72rpx; text-align: center; border-radius: 12rpx; font-size: 28rpx; font-weight: 600; color: #fff; border: none; }
.btn-accept { background: #52c41a; }
.btn-reject { background: #ff4d4f; }
.btn-prepare { background: #fa8c16; }
</style>
