<template>
  <view class="page">
    <view v-if="loading" class="empty"><text>加载中...</text></view>

    <view v-else-if="cartItems.length === 0" class="empty">
      <text class="empty-icon">🛒</text>
      <text class="empty-title">购物车是空的</text>
      <text class="empty-desc">去首页挑选美食吧</text>
      <button class="go-btn" @click="goHome">去逛逛</button>
    </view>

    <view v-else class="cart-body">
      <view v-for="group in shopGroups" :key="group.shopId" class="shop-card">
        <view class="shop-head" @click="toggleShop(group)">
          <view :class="['check', isShopAllSelected(group) && 'checked']">
            <text v-if="isShopAllSelected(group)" class="check-icon">✓</text>
          </view>
          <text class="shop-name">{{ group.shopName }}</text>
        </view>

        <view v-for="item in group.items" :key="item.id" class="cart-item">
          <view :class="['check', item.selected && 'checked']" @click="toggleItem(item)">
            <text v-if="item.selected" class="check-icon">✓</text>
          </view>

          <image v-if="item.image" class="item-img" :src="item.image" mode="aspectFill" />
          <view v-else class="item-img item-img--placeholder"><text>餐</text></view>

          <view class="item-info">
            <text class="item-name">{{ item.name }}</text>
            <text v-if="item.skuLabel" class="item-sku">{{ item.skuLabel }}</text>
            <view class="item-bottom">
              <text class="item-price">¥{{ item.price.toFixed(2) }}</text>
              <view class="qty-box">
                <text class="qty-btn" @click="changeQty(item, -1)">－</text>
                <text class="qty-num">{{ item.quantity }}</text>
                <text class="qty-btn" @click="changeQty(item, 1)">＋</text>
              </view>
            </view>
          </view>

          <text class="del-btn" @click="removeItem(item)">×</text>
        </view>
      </view>
    </view>

    <view v-if="cartItems.length > 0" class="bottom-bar">
      <view class="bar-left" @click="toggleAll">
        <view :class="['check', allSelected && 'checked']">
          <text v-if="allSelected" class="check-icon">✓</text>
        </view>
        <text class="all-label">全选</text>
      </view>
      <view class="bar-right">
        <text class="total-text">合计 <text class="total-price">¥{{ selectedTotal.toFixed(2) }}</text></text>
        <button class="settle-btn" :disabled="selectedCount === 0" @click="goCheckout">
          结算({{ selectedCount }})
        </button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { request } from '../../utils/request.js'
import { useUserStore } from '../../stores/user.js'

const userStore = useUserStore()
const loading = ref(false)
const cartItems = ref([])

const shopGroups = computed(() => {
  const map = new Map()
  cartItems.value.forEach(item => {
    const key = item.shopId || 'unknown'
    if (!map.has(key)) {
      map.set(key, { shopId: key, shopName: item.shopName || '未知店铺', items: [] })
    }
    map.get(key).items.push(item)
  })
  return Array.from(map.values())
})

const selectedItems = computed(() => cartItems.value.filter(i => i.selected))
const selectedCount = computed(() => selectedItems.value.reduce((s, i) => s + i.quantity, 0))
const selectedTotal = computed(() => selectedItems.value.reduce((s, i) => s + i.price * i.quantity, 0))
const allSelected = computed(() => cartItems.value.length > 0 && cartItems.value.every(i => i.selected))

onShow(() => { loadCart() })

async function loadCart() {
  loading.value = true
  try {
    const res = await request({ url: '/api/cart', method: 'GET' })
    const data = res?.data ?? res
    const payload = data?.data ?? data
    let items = []
    if (Array.isArray(payload?.shops)) {
      payload.shops.forEach(shop => {
        (shop.items || []).forEach(raw => {
          items.push(normalize(raw, shop))
        })
      })
    } else if (Array.isArray(payload)) {
      items = payload.map(raw => normalize(raw, {}))
    }
    cartItems.value = items
    userStore.setCartCount(items.reduce((s, i) => s + i.quantity, 0))
  } catch (e) {
    console.error('加载购物车失败', e)
  } finally {
    loading.value = false
  }
}

function normalize(raw, shop) {
  // 解析 skuName: 如果是 JSON 对象格式 {"份量":"大份"} 转成 "大份"
  let skuLabel = raw.skuName || ''
  if (skuLabel.startsWith('{')) {
    try { skuLabel = Object.values(JSON.parse(skuLabel)).join(' / ') } catch (e) {}
  }
  return {
    id: raw.id,
    shopId: raw.shopId ?? shop.shopId,
    shopName: raw.shopName ?? shop.shopName,
    productId: raw.productId,
    skuId: raw.skuId,
    name: raw.productName || raw.name || '未命名',
    skuLabel,
    image: raw.productImage || raw.image || '',
    price: Number(raw.currentPrice ?? raw.price) || 0,
    quantity: raw.quantity || 1,
    selected: raw.selected !== false
  }
}

function isShopAllSelected(group) {
  return group.items.length > 0 && group.items.every(i => i.selected)
}

function toggleItem(item) {
  item.selected = !item.selected
}

function toggleShop(group) {
  const allSel = isShopAllSelected(group)
  group.items.forEach(i => { i.selected = !allSel })
}

function toggleAll() {
  const val = !allSelected.value
  cartItems.value.forEach(i => { i.selected = val })
}

async function changeQty(item, delta) {
  const newQty = item.quantity + delta
  if (newQty < 1) return
  try {
    await request({ url: `/api/cart/${item.id}`, method: 'PUT', data: { quantity: newQty } })
    item.quantity = newQty
  } catch (e) {
    uni.showToast({ title: '更新失败', icon: 'none' })
  }
}

async function removeItem(item) {
  try {
    await request({ url: `/api/cart/${item.id}`, method: 'DELETE' })
    cartItems.value = cartItems.value.filter(i => i.id !== item.id)
    uni.showToast({ title: '已删除', icon: 'none' })
  } catch (e) {
    uni.showToast({ title: '删除失败', icon: 'none' })
  }
}

function goCheckout() {
  if (selectedItems.value.length === 0) return
  const cartItemIds = selectedItems.value.map(i => i.id).join(',')
  uni.navigateTo({ url: `/pages/order/checkout?cartItemIds=${encodeURIComponent(cartItemIds)}&from=cart` })
}

function goHome() {
  uni.switchTab({ url: '/pages/home/index' })
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f5f5; padding-bottom: 240rpx; }

.empty { display: flex; flex-direction: column; align-items: center; padding-top: 200rpx; }
.empty-icon { font-size: 80rpx; margin-bottom: 20rpx; }
.empty-title { font-size: 32rpx; font-weight: 600; color: #333; }
.empty-desc { font-size: 26rpx; color: #999; margin-top: 10rpx; }
.go-btn { margin-top: 30rpx; background: #ff7a1a; color: #fff; border-radius: 40rpx; font-size: 28rpx; padding: 0 60rpx; height: 72rpx; line-height: 72rpx; border: none; }

.cart-body { padding: 20rpx; }

.shop-card { background: #fff; border-radius: 20rpx; margin-bottom: 20rpx; overflow: hidden; }
.shop-head { display: flex; align-items: center; gap: 16rpx; padding: 24rpx; border-bottom: 1px solid #f5f5f5; }
.shop-name { font-size: 30rpx; font-weight: 700; color: #222; }

.cart-item { display: flex; align-items: center; gap: 16rpx; padding: 20rpx 24rpx; position: relative; }
.item-img { width: 130rpx; height: 130rpx; border-radius: 16rpx; flex-shrink: 0; background: #f0f0f0; }
.item-img--placeholder { display: flex; align-items: center; justify-content: center; background: #fff4ed; color: #ff7a1a; font-size: 36rpx; font-weight: 700; }
.item-info { flex: 1; min-width: 0; }
.item-name { font-size: 28rpx; font-weight: 600; color: #222; display: block; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.item-sku { font-size: 22rpx; color: #999; display: block; margin-top: 6rpx; }
.item-bottom { display: flex; justify-content: space-between; align-items: center; margin-top: 16rpx; }
.item-price { font-size: 30rpx; font-weight: 700; color: #ff4d1a; }

.qty-box { display: flex; align-items: center; gap: 16rpx; }
.qty-btn { width: 44rpx; height: 44rpx; line-height: 44rpx; text-align: center; background: #f5f5f5; border-radius: 50%; font-size: 28rpx; color: #666; }
.qty-num { font-size: 28rpx; font-weight: 600; min-width: 36rpx; text-align: center; }

.del-btn { position: absolute; top: 16rpx; right: 16rpx; width: 40rpx; height: 40rpx; line-height: 40rpx; text-align: center; color: #ccc; font-size: 32rpx; }

.check { width: 36rpx; height: 36rpx; border: 2rpx solid #ddd; border-radius: 50%; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.checked { background: #ff7a1a; border-color: #ff7a1a; }
.check-icon { color: #fff; font-size: 22rpx; font-weight: 700; }

.bottom-bar { position: fixed; bottom: 100rpx; left: 0; right: 0; background: #fff; display: flex; align-items: center; justify-content: space-between; padding: 16rpx 24rpx; box-shadow: 0 -4rpx 16rpx rgba(0,0,0,0.06); z-index: 100; border-radius: 20rpx 20rpx 0 0; }
.bar-left { display: flex; align-items: center; gap: 12rpx; }
.all-label { font-size: 26rpx; color: #666; }
.bar-right { display: flex; align-items: center; gap: 20rpx; }
.total-text { font-size: 26rpx; color: #333; }
.total-price { font-size: 34rpx; font-weight: 800; color: #ff4d1a; }
.settle-btn { background: #ff7a1a; color: #fff; border: none; border-radius: 40rpx; font-size: 28rpx; font-weight: 600; padding: 0 40rpx; height: 72rpx; line-height: 72rpx; margin: 0; }
.settle-btn[disabled] { background: #ccc; }
</style>
