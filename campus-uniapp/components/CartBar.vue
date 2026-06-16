<template>
  <view class="cart-wrap">
    <view v-if="expanded" class="shade" @click="emit('toggle')" />

    <view v-if="expanded" class="drawer">
      <view class="drawer-head">
        <text class="drawer-title">已选商品</text>
        <view class="clear" @click="emit('clear')">
          <text class="clear-text">清空</text>
        </view>
      </view>

      <scroll-view scroll-y class="drawer-list">
        <view v-if="items.length === 0" class="empty">
          <text class="empty-text">购物车还是空的</text>
        </view>
        <view v-for="item in items" :key="item.key" class="cart-item">
          <view class="item-info">
            <text class="item-name">{{ item.name }}</text>
            <text class="item-spec">{{ item.specText || '默认规格' }}</text>
            <text class="item-price">¥{{ money(item.price) }}</text>
          </view>
          <view class="stepper">
            <view class="step" @click="emit('subtract', item)"><text class="step-text">−</text></view>
            <text class="qty">{{ item.quantity }}</text>
            <view class="step step--add" @click="emit('add', item)"><text class="step-text">+</text></view>
          </view>
        </view>
      </scroll-view>
    </view>

    <view class="bar">
      <view class="cart-icon" :class="totalCount > 0 ? 'cart-icon--active' : ''" @click="emit('toggle')">
        <text class="cart-symbol">🛒</text>
        <view v-if="totalCount > 0" class="badge">
          <text class="badge-text">{{ totalCount }}</text>
        </view>
      </view>

      <view class="summary" @click="emit('toggle')">
        <text class="amount">¥{{ money(subtotal) }}</text>
        <text class="fee">另需配送费 ¥{{ money(deliveryFee) }}</text>
      </view>

      <button class="checkout" :class="canCheckout ? '' : 'checkout--disabled'" @click="emit('checkout')">
        {{ checkoutText }}
      </button>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  items: {
    type: Array,
    default: () => []
  },
  subtotal: {
    type: Number,
    default: 0
  },
  deliveryFee: {
    type: Number,
    default: 0
  },
  minOrder: {
    type: Number,
    default: 0
  },
  totalCount: {
    type: Number,
    default: 0
  },
  expanded: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['toggle', 'checkout', 'clear', 'add', 'subtract'])

const canCheckout = computed(() => props.totalCount > 0 && props.subtotal >= props.minOrder)
const checkoutText = computed(() => {
  if (props.totalCount <= 0) return `¥${money(props.minOrder)}起送`
  if (props.subtotal < props.minOrder) return `差¥${money(props.minOrder - props.subtotal)}起送`
  return '去结算'
})

function money(value) {
  return Number(value || 0).toFixed(2)
}
</script>

<style scoped>
.cart-wrap {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 20;
}

.shade {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.35);
}

.drawer {
  position: relative;
  margin: 0 20rpx;
  border-radius: 28rpx 28rpx 0 0;
  background: #fff;
  overflow: hidden;
  box-shadow: 0 -16rpx 48rpx rgba(0, 0, 0, 0.12);
}

.drawer-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 28rpx;
  border-bottom: 1rpx solid #f1f1f1;
}

.drawer-title {
  color: #222;
  font-size: 30rpx;
  font-weight: 800;
}

.clear-text {
  color: #999;
  font-size: 24rpx;
}

.drawer-list {
  max-height: 520rpx;
}

.empty {
  padding: 44rpx 0;
  text-align: center;
}

.empty-text {
  color: #999;
  font-size: 26rpx;
}

.cart-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20rpx;
  padding: 24rpx 28rpx;
  border-bottom: 1rpx solid #f7f7f7;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-name {
  display: block;
  color: #222;
  font-size: 28rpx;
  font-weight: 700;
}

.item-spec {
  display: block;
  margin-top: 8rpx;
  color: #999;
  font-size: 22rpx;
}

.item-price {
  display: block;
  margin-top: 8rpx;
  color: #ff6b35;
  font-size: 28rpx;
  font-weight: 800;
}

.stepper {
  display: flex;
  align-items: center;
  gap: 18rpx;
}

.step {
  width: 46rpx;
  height: 46rpx;
  border-radius: 50%;
  border: 2rpx solid #ff6b35;
  text-align: center;
  line-height: 42rpx;
}

.step--add {
  background: #ff6b35;
}

.step-text {
  color: #ff6b35;
  font-size: 30rpx;
  font-weight: 800;
}

.step--add .step-text {
  color: #fff;
}

.qty {
  min-width: 28rpx;
  text-align: center;
  color: #222;
  font-size: 28rpx;
  font-weight: 700;
}

.bar {
  position: relative;
  display: flex;
  align-items: center;
  gap: 18rpx;
  margin: 0 20rpx calc(18rpx + env(safe-area-inset-bottom));
  padding: 14rpx 14rpx 14rpx 22rpx;
  border-radius: 999rpx;
  background: #252525;
  box-shadow: 0 16rpx 44rpx rgba(0, 0, 0, 0.22);
}

.cart-icon {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: #3a3a3a;
}

.cart-icon--active {
  background: linear-gradient(135deg, #ff8f3d, #ff6b35);
}

.cart-symbol {
  font-size: 36rpx;
}

.badge {
  position: absolute;
  right: -4rpx;
  top: -8rpx;
  min-width: 34rpx;
  height: 34rpx;
  padding: 0 8rpx;
  border-radius: 999rpx;
  background: #ff3b30;
  text-align: center;
  line-height: 34rpx;
}

.badge-text {
  color: #fff;
  font-size: 20rpx;
  font-weight: 800;
}

.summary {
  flex: 1;
  min-width: 0;
}

.amount {
  display: block;
  color: #fff;
  font-size: 34rpx;
  font-weight: 900;
}

.fee {
  display: block;
  margin-top: 4rpx;
  color: rgba(255, 255, 255, 0.62);
  font-size: 22rpx;
}

.checkout {
  min-width: 190rpx;
  height: 76rpx;
  border-radius: 999rpx;
  background: #ff6b35;
  color: #fff;
  font-size: 28rpx;
  font-weight: 900;
  line-height: 76rpx;
}

.checkout--disabled {
  background: #777;
}
</style>
