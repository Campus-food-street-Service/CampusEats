<template>
  <view
    class="card"
    role="button"
    :aria-label="`进入店铺：${shop.name}`"
    hover-class="card--hover"
    @click="handleClick"
  >
    <view class="body">
      <view class="title-row">
        <image v-if="shop.logo" class="shop-logo" :src="shop.logo" mode="aspectFill" />
        <view v-else class="shop-logo shop-logo--placeholder">
          <text class="logo-letter">{{ shop.name ? shop.name[0] : '店' }}</text>
        </view>
        <view class="title-info">
          <text class="name">{{ shop.name }}</text>
          <view class="meta-row">
            <text class="rating-text">{{ (shop.rating || 5).toFixed(1) }}分</text>
            <text class="meta">月售{{ shop.ratingCount }}</text>
            <text class="meta">{{ shop.etaMin }}-{{ shop.etaMax }}分钟</text>
            <text class="meta">起送¥{{ shop.minOrder }}</text>
            <text class="meta">配送¥{{ shop.deliveryFee }}</text>
          </view>
        </view>
      </view>

      <view v-if="shop.topProducts && shop.topProducts.length" class="top-products">
        <view v-for="p in (shop.topProducts || []).slice(0, 3)" :key="p.id" class="top-item">
          <image v-if="p.image" class="top-img" :src="p.image" mode="aspectFill" />
          <view v-else class="top-img top-img--placeholder"><text>🍽️</text></view>
          <text class="top-name">{{ p.name }}</text>
          <text class="top-price">¥{{ p.price }}</text>
        </view>
      </view>

      <text v-if="shop.description" class="desc">{{ shop.description }}</text>
    </view>
  </view>
</template>

<script setup>
const props = defineProps({
  shop: {
    type: Object,
    required: true
  }
})

function navigateToShopDetail(id) {
  const url = `/pages/shop/detail?id=${encodeURIComponent(String(id))}`

  const showFailToast = () => {
    uni.showToast({
      title: '店铺详情页暂未实现',
      icon: 'none'
    })
  }

  try {
    const res = uni.navigateTo({
      url,
      fail: showFailToast
    })
    if (res && typeof res.catch === 'function') {
      res.catch(showFailToast)
    }
  } catch (e) {
    showFailToast()
  }
}

function handleClick() {
  navigateToShopDetail(props.shop.id)
}
</script>

<style scoped>
.card {
  background: #fff;
  border-radius: 20rpx;
  overflow: hidden;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(0,0,0,0.06);
}

.body { padding: 20rpx; }

.title-row { display: flex; align-items: center; gap: 16rpx; }
.shop-logo { width: 80rpx; height: 80rpx; border-radius: 16rpx; flex-shrink: 0; }
.shop-logo--placeholder { background: linear-gradient(135deg, #ff8f3d, #ff6b35); display: flex; align-items: center; justify-content: center; }
.logo-letter { color: #fff; font-size: 36rpx; font-weight: 800; }
.title-info { flex: 1; min-width: 0; }
.name { font-size: 30rpx; font-weight: 700; color: #222; display: block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

.meta-row { display: flex; align-items: center; gap: 12rpx; margin-top: 6rpx; flex-wrap: wrap; }
.rating-text { color: #ff6b35; font-size: 24rpx; font-weight: 700; }
.meta { color: #999; font-size: 22rpx; }

.top-products { display: flex; gap: 16rpx; padding: 16rpx 0 4rpx; overflow-x: auto; }
.top-item { display: flex; flex-direction: column; align-items: center; width: 140rpx; flex-shrink: 0; }
.top-img { width: 130rpx; height: 130rpx; border-radius: 12rpx; }
.top-img--placeholder { background: #f5f5f5; display: flex; align-items: center; justify-content: center; font-size: 32rpx; }
.top-name { font-size: 22rpx; color: #333; margin-top: 6rpx; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 130rpx; }
.top-price { font-size: 22rpx; color: #ff6b35; font-weight: 600; }

.desc { display: block; margin-top: 10rpx; color: #999; font-size: 22rpx; line-height: 1.5; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
</style>
