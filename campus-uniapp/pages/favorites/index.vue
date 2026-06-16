<template>
  <view class="page">
    <!-- 加载态 -->
    <view v-if="loading" class="state-box">
      <text class="state-text">加载中...</text>
    </view>

    <!-- 错误态 -->
    <view v-else-if="error" class="state-box">
      <text class="state-text">{{ error }}</text>
      <view class="retry-btn" @click="loadFavorites">
        <text class="retry-btn-text">重新加载</text>
      </view>
    </view>

    <!-- 空态 -->
    <view v-else-if="shops.length === 0" class="state-box">
      <text class="state-icon">♡</text>
      <text class="state-text">还没有收藏的店铺</text>
      <text class="state-desc">去首页逛逛，收藏喜欢的店铺吧</text>
    </view>

    <!-- 收藏列表 -->
    <scroll-view v-else scroll-y class="list" @scrolltolower="loadMore">
      <view
        v-for="item in shops"
        :key="item.favoriteId"
        class="shop-card"
        hover-class="shop-card--hover"
        @click="goShop(item.id)"
      >
        <view class="shop-card-top">
          <image v-if="item.logo" class="shop-logo" :src="item.logo" mode="aspectFill" />
          <view v-else class="shop-logo shop-logo--placeholder">
            <text class="logo-letter">{{ (item.name || '店')[0] }}</text>
          </view>
          <view class="shop-info">
            <text class="shop-name">{{ item.name }}</text>
            <view class="shop-meta-row">
              <text class="shop-rating">{{ (item.rating || 5).toFixed(1) }}分</text>
              <text class="shop-meta">月售{{ item.sales || 0 }}</text>
              <text class="shop-meta">起送¥{{ item.minOrder || 0 }}</text>
              <text class="shop-meta">配送¥{{ item.deliveryFee || 0 }}</text>
            </view>
            <text v-if="item.description" class="shop-desc">{{ item.description }}</text>
          </view>
        </view>
        <view class="shop-card-bottom">
          <text class="favorite-time">收藏于 {{ formatTime(item.favoriteTime) }}</text>
        </view>
      </view>

      <view v-if="loadingMore" class="load-more">
        <text class="load-more-text">加载更多...</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onPullDownRefresh } from '@dcloudio/uni-app'
import { get } from '../../utils/request.js'

const shops = ref([])
const loading = ref(true)
const loadingMore = ref(false)
const error = ref('')
const page = ref(1)
const pageSize = 20
const hasMore = ref(true)

onLoad(() => {
  loadFavorites()
})

onPullDownRefresh(() => {
  loadFavorites()
})

function normalizeFavoriteRecords(res) {
  if (Array.isArray(res)) return res
  if (Array.isArray(res?.rows)) return res.rows
  if (Array.isArray(res?.data)) return res.data
  return []
}

async function loadFavorites() {
  loading.value = true
  error.value = ''
  page.value = 1
  shops.value = []
  try {
    const res = await get('/api/favorites', { page: 1, pageSize })
    const records = normalizeFavoriteRecords(res)
    hasMore.value = records.length >= pageSize
    if (records.length > 0) {
      shops.value = await fetchShopDetails(records)
    }
  } catch (e) {
    error.value = e.message || '加载失败'
  } finally {
    loading.value = false
    uni.stopPullDownRefresh()
  }
}

async function fetchShopDetails(records) {
  const details = []
  for (const fav of records) {
    try {
      const shopRes = await get(`/api/shop/${fav.shopId}`)
      const shopData = shopRes.data || shopRes
      details.push({
        favoriteId: fav.id,
        id: shopData.id || fav.shopId,
        name: shopData.name || '未知店铺',
        logo: shopData.logo || '',
        rating: shopData.avgRating || 5.0,
        sales: shopData.reviewCount || 0,
        minOrder: shopData.minOrder || 0,
        deliveryFee: shopData.deliveryFee || 0,
        description: shopData.description || shopData.announcement || '',
        favoriteTime: fav.createTime
      })
    } catch (e) {
      // 单个店铺加载失败，跳过
    }
  }
  return details
}

function formatTime(time) {
  if (!time) return '未知'
  try {
    const d = new Date(time)
    const y = d.getFullYear()
    const m = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    const h = String(d.getHours()).padStart(2, '0')
    const min = String(d.getMinutes()).padStart(2, '0')
    return `${y}-${m}-${day} ${h}:${min}`
  } catch {
    return time
  }
}

async function loadMore() {
  if (loadingMore.value || !hasMore.value) return
  loadingMore.value = true
  page.value += 1
  try {
    const res = await get('/api/favorites', { page: page.value, pageSize })
    const records = normalizeFavoriteRecords(res)
    hasMore.value = records.length >= pageSize
    if (records.length > 0) {
      const nextShops = await fetchShopDetails(records)
      shops.value = [...shops.value, ...nextShops]
    }
  } catch (e) {
    page.value -= 1
  } finally {
    loadingMore.value = false
  }
}

function goShop(id) {
  uni.navigateTo({ url: `/pages/shop/detail?id=${encodeURIComponent(String(id))}` })
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f7f7f7;
  padding: 20rpx;
}

.state-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 160rpx 40rpx;
}

.state-icon {
  font-size: 80rpx;
  color: #ccc;
  margin-bottom: 24rpx;
}

.state-text {
  font-size: 30rpx;
  color: #999;
  text-align: center;
}

.state-desc {
  margin-top: 12rpx;
  font-size: 26rpx;
  color: #bbb;
  text-align: center;
}

.retry-btn {
  margin-top: 24rpx;
  padding: 16rpx 48rpx;
  border-radius: 999rpx;
  background: #ff6b35;
}

.retry-btn-text {
  color: #fff;
  font-size: 28rpx;
  font-weight: 700;
}

.list {
  height: calc(100vh - 88rpx);
}

.shop-card {
  background: #fff;
  border-radius: 20rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
}

.shop-card--hover {
  opacity: 0.9;
}

.shop-card-top {
  display: flex;
  gap: 20rpx;
  padding: 24rpx 24rpx 16rpx;
}

.shop-logo {
  width: 100rpx;
  height: 100rpx;
  border-radius: 20rpx;
  flex-shrink: 0;
}

.shop-logo--placeholder {
  background: linear-gradient(135deg, #ff8f3d, #ff6b35);
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-letter {
  color: #fff;
  font-size: 42rpx;
  font-weight: 800;
}

.shop-info {
  flex: 1;
  min-width: 0;
}

.shop-name {
  display: block;
  font-size: 30rpx;
  font-weight: 700;
  color: #222;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.shop-meta-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: 8rpx;
  flex-wrap: wrap;
}

.shop-rating {
  color: #ff6b35;
  font-size: 24rpx;
  font-weight: 700;
}

.shop-meta {
  color: #999;
  font-size: 22rpx;
}

.shop-desc {
  display: block;
  margin-top: 8rpx;
  color: #999;
  font-size: 22rpx;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.shop-card-bottom {
  padding: 0 24rpx 16rpx;
}

.favorite-time {
  color: #bbb;
  font-size: 20rpx;
}

.load-more {
  text-align: center;
  padding: 20rpx;
}

.load-more-text {
  color: #999;
  font-size: 24rpx;
}
</style>
