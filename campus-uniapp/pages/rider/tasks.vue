<template>
  <view class="page">
    <view class="header">
      <text class="title">骑手工作台</text>
      <text class="subtitle">{{ riderName }}</text>
      <text class="logout" @click="logout">退出</text>
    </view>

    <view class="tabs">
      <text :class="['tab', activeTab === 'active' && 'tab-active']" @click="activeTab = 'active'">进行中</text>
      <text :class="['tab', activeTab === 'completed' && 'tab-active']" @click="activeTab = 'completed'">已完成</text>
    </view>

    <scroll-view scroll-y class="task-list" @scrolltolower="loadMore">
      <view v-if="loading" class="loading"><text>加载中...</text></view>
      <view v-else-if="filteredTasks.length === 0" class="empty"><text>暂无任务</text></view>

      <view v-for="task in filteredTasks" :key="task.taskId" class="task-card">
        <view class="task-top">
          <text class="shop-name">{{ task.shopName }}</text>
          <text :class="['status-tag', 'status-' + task.status]">{{ statusText(task.status) }}</text>
        </view>
        <view class="task-info">
          <text class="info-line">订单号: {{ task.orderNo }}</text>
          <text class="info-line">联系人: {{ task.contactName }} {{ task.contactPhone }}</text>
          <text class="info-line">送达地址: {{ task.deliveryAddress }}</text>
          <text class="info-line">金额: ¥{{ task.payAmount }}</text>
        </view>
        <view class="task-actions">
          <button v-if="['ASSIGNED','PICKING'].includes(task.status)" class="btn btn-pickup" @click="doAction(task.taskId, 'start')">取餐配送</button>
          <button v-if="task.status === 'DELIVERING'" class="btn btn-complete" @click="doAction(task.taskId, 'complete')">确认送达</button>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { get, put } from '../../utils/request.js'

const activeTab = ref('active')
const tasks = ref([])
const loading = ref(false)
const riderName = ref('')

const filteredTasks = computed(() => {
  if (activeTab.value === 'active') {
    return tasks.value.filter(t => ['PENDING', 'ASSIGNED', 'PICKING', 'DELIVERING'].includes(t.status))
  }
  return tasks.value.filter(t => ['COMPLETED', 'CANCELLED'].includes(t.status))
})

function statusText(status) {
  const map = { PENDING: '待分配', ASSIGNED: '待取餐', PICKING: '已取餐', DELIVERING: '配送中', COMPLETED: '已完成', CANCELLED: '已取消' }
  return map[status] || status
}

async function loadTasks() {
  loading.value = true
  try {
    const res = await get('/api/rider/tasks')
    tasks.value = res.data || []
  } catch (e) {
    console.error('加载任务失败', e)
  } finally {
    loading.value = false
  }
}

async function doAction(taskId, action) {
  try {
    await put(`/api/rider/task/${taskId}/${action}`)
    uni.showToast({ title: '操作成功', icon: 'success' })
    loadTasks()
  } catch (e) {
    uni.showToast({ title: e.message || '操作失败', icon: 'none' })
  }
}

function logout() {
  uni.removeStorageSync('token')
  uni.removeStorageSync('userRole')
  uni.reLaunch({ url: '/pages/login/index' })
}

function loadMore() {}

onMounted(() => {
  riderName.value = uni.getStorageSync('nickName') || '骑手'
  loadTasks()
})
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f5f5; }
.header { background: linear-gradient(135deg, #1890ff, #36cfc9); padding: 40rpx 30rpx 30rpx; color: #fff; display: flex; align-items: center; }
.title { font-size: 36rpx; font-weight: 700; flex: 1; }
.subtitle { font-size: 26rpx; margin-right: 20rpx; }
.logout { font-size: 24rpx; padding: 8rpx 20rpx; border: 1px solid rgba(255,255,255,0.6); border-radius: 20rpx; }

.tabs { display: flex; background: #fff; border-bottom: 1px solid #eee; }
.tab { flex: 1; text-align: center; padding: 24rpx 0; font-size: 28rpx; color: #666; }
.tab-active { color: #1890ff; font-weight: 600; border-bottom: 4rpx solid #1890ff; }

.task-list { height: calc(100vh - 260rpx); }
.loading, .empty { text-align: center; padding: 80rpx 0; color: #999; font-size: 28rpx; }

.task-card { background: #fff; margin: 20rpx; border-radius: 16rpx; padding: 24rpx; box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.06); }
.task-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16rpx; }
.shop-name { font-size: 30rpx; font-weight: 600; color: #222; }
.status-tag { font-size: 22rpx; padding: 4rpx 16rpx; border-radius: 20rpx; }
.status-ASSIGNED { background: #fff7e6; color: #fa8c16; }
.status-PICKING { background: #e6f7ff; color: #1890ff; }
.status-DELIVERING { background: #f6ffed; color: #52c41a; }
.status-COMPLETED { background: #f0f0f0; color: #999; }
.status-CANCELLED { background: #fff1f0; color: #ff4d4f; }

.task-info { margin-bottom: 16rpx; }
.info-line { display: block; font-size: 24rpx; color: #666; line-height: 40rpx; }

.task-actions { display: flex; gap: 16rpx; }
.btn { flex: 1; height: 72rpx; line-height: 72rpx; text-align: center; border-radius: 12rpx; font-size: 28rpx; font-weight: 600; color: #fff; border: none; }
.btn-pickup { background: #fa8c16; }
.btn-start { background: #1890ff; }
.btn-complete { background: #52c41a; }
</style>
