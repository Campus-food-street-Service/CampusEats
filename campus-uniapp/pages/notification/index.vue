<template>
  <view class="page">
    <view class="header">
      <text class="header-title">消息通知</text>
      <view v-if="unreadCount > 0" class="mark-all-btn" @click="handleMarkAllRead">
        <text class="mark-all-text">全部已读</text>
      </view>
    </view>

    <view v-if="loading" class="loading">
      <text>加载中...</text>
    </view>

    <view v-else-if="list.length === 0" class="empty">
      <text class="empty-icon">📭</text>
      <text class="empty-text">暂无通知</text>
    </view>

    <view v-else class="list">
      <view
        v-for="item in list"
        :key="item.id"
        class="item"
        :class="{ 'item--unread': item.isRead === 0 }"
        @click="handleItemClick(item)"
      >
        <view class="item-left">
          <view class="dot" v-if="item.isRead === 0" />
        </view>
        <view class="item-body">
          <view class="item-title">{{ item.title }}</view>
          <view class="item-content">{{ item.content }}</view>
          <view class="item-time">{{ formatTime(item.createTime) }}</view>
        </view>
        <view class="item-right">
          <text class="arrow">›</text>
        </view>
      </view>
    </view>

    <view v-if="hasMore && list.length > 0" class="load-more" @click="loadMore">
      <text>{{ loadingMore ? '加载中...' : '加载更多' }}</text>
    </view>
    <view v-else-if="!hasMore && list.length > 0" class="no-more">
      <text>没有更多了</text>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getNotifications, markAsRead, markAllAsRead } from '../../utils/notification-api.js'
import { onNotificationReceived } from '../../utils/notification-ws.js'

const list = ref([])
const loading = ref(true)
const loadingMore = ref(false)
const pageNum = ref(1)
const pageSize = 20
const total = ref(0)
const unreadCount = ref(0)

const hasMore = ref(true)

function formatTime(timeStr) {
  if (!timeStr) return ''
  const d = new Date(timeStr)
  const now = new Date()
  const diff = now - d
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  const month = (d.getMonth() + 1).toString().padStart(2, '0')
  const day = d.getDate().toString().padStart(2, '0')
  const hours = d.getHours().toString().padStart(2, '0')
  const minutes = d.getMinutes().toString().padStart(2, '0')
  return `${month}-${day} ${hours}:${minutes}`
}

async function loadData(isLoadMore = false) {
  try {
    const res = await getNotifications(pageNum.value, pageSize)
    const rows = res.rows || []
    total.value = res.total || 0
    if (isLoadMore) {
      list.value.push(...rows)
    } else {
      list.value = rows
    }
    hasMore.value = list.value.length < total.value
    unreadCount.value = list.value.filter(i => i.isRead === 0).length
  } catch (e) {
    uni.showToast({ title: '加载失败', icon: 'none' })
  }
}

async function loadMore() {
  if (loadingMore.value || !hasMore.value) return
  loadingMore.value = true
  pageNum.value++
  await loadData(true)
  loadingMore.value = false
}

async function handleItemClick(item) {
  if (item.isRead === 0) {
    try {
      await markAsRead(item.id)
      item.isRead = 1
      unreadCount.value--
    } catch (e) {}
  }
  if (item.orderId) {
    uni.navigateTo({ url: `/pages/order/detail?orderId=${item.orderId}` })
  }
}

async function handleMarkAllRead() {
  try {
    await markAllAsRead()
    list.value.forEach(i => { i.isRead = 1 })
    unreadCount.value = 0
    uni.showToast({ title: '已全部标记为已读', icon: 'success' })
  } catch (e) {
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

onMounted(() => {
  loadData().finally(() => { loading.value = false })
  onNotificationReceived((notification) => {
    list.value.unshift(notification)
    unreadCount.value++
    total.value++
  })
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f7f7f7;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 30rpx;
  background: #fff;
  border-bottom: 1rpx solid #eee;
}

.header-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
}

.mark-all-btn {
  padding: 8rpx 20rpx;
  border-radius: 30rpx;
  background: #ff7a1a;
}

.mark-all-text {
  font-size: 24rpx;
  color: #fff;
}

.loading {
  padding: 100rpx 0;
  text-align: center;
  color: #999;
}

.empty {
  padding: 200rpx 0;
  text-align: center;
}

.empty-icon {
  font-size: 80rpx;
  display: block;
  margin-bottom: 20rpx;
}

.empty-text {
  color: #999;
  font-size: 28rpx;
}

.item {
  display: flex;
  align-items: flex-start;
  padding: 30rpx;
  background: #fff;
  border-bottom: 1rpx solid #f0f0f0;
}

.item--unread {
  background: #fff9f5;
}

.item-left {
  width: 20rpx;
  padding-top: 8rpx;
}

.dot {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: #ff7a1a;
}

.item-body {
  flex: 1;
  margin-left: 16rpx;
}

.item-title {
  font-size: 30rpx;
  font-weight: 500;
  color: #333;
  margin-bottom: 8rpx;
}

.item-content {
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
  margin-bottom: 8rpx;
}

.item-time {
  font-size: 22rpx;
  color: #999;
}

.item-right {
  padding-top: 6rpx;
}

.arrow {
  font-size: 36rpx;
  color: #ccc;
}

.load-more, .no-more {
  padding: 30rpx 0;
  text-align: center;
  color: #999;
  font-size: 26rpx;
}
</style>
