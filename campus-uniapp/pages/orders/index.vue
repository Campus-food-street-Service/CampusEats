<template>
  <view class="page">
    <text class="title">我的订单</text>
    <view v-for="order in orders" :key="order.id" class="card">
      <text class="name">{{ order.name }}</text>
      <text class="meta">{{ order.status }} · {{ order.time }}</text>
    </view>
  </view>
</template>

<script setup>
const orders = [
  { id: 1, name: '南区食堂午餐', status: '备餐中', time: '12:20' },
  { id: 2, name: '咖啡店下午茶', status: '已完成', time: '昨天' }
]
</script>

<style scoped>
.page {
  padding: 32rpx;
}

.title {
  display: block;
  margin-bottom: 24rpx;
  font-size: 40rpx;
  font-weight: 700;
}

.card {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
  margin-bottom: 20rpx;
  padding: 28rpx;
  border-radius: 24rpx;
  background: #fff;
}

.name {
  font-size: 32rpx;
  font-weight: 600;
}

.meta {
  color: #666;
  font-size: 26rpx;
}
</style>
