<template>
  <view v-if="visible" class="mask" @click="close">
    <view class="panel" @click.stop>
      <view class="header">
        <view class="thumb">
          <text class="thumb-text">{{ product?.emoji || '餐' }}</text>
        </view>
        <view class="info">
          <text class="name">{{ product?.name || '选择规格' }}</text>
          <text class="desc">{{ selectedText }}</text>
          <text class="price">¥{{ displayPrice }}</text>
        </view>
        <view class="close" @click="close">
          <text class="close-text">×</text>
        </view>
      </view>

      <scroll-view scroll-y class="body">
        <view v-for="group in specGroups" :key="group.name" class="spec-group">
          <text class="group-title">{{ group.name }}</text>
          <view class="option-row">
            <view
              v-for="option in group.options"
              :key="`${group.name}-${option}`"
              class="option"
              :class="selected[group.name] === option ? 'option--active' : ''"
              @click="selectOption(group.name, option)"
            >
              <text class="option-text">{{ option }}</text>
            </view>
          </view>
        </view>
      </scroll-view>

      <view class="footer">
        <view class="stock">
          <text class="stock-text">库存 {{ currentSku?.stock ?? product?.stock ?? 0 }}</text>
        </view>
        <button class="confirm" :disabled="!canConfirm" @click="confirm">加入购物车</button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, reactive, watch } from 'vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  product: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['close', 'confirm'])

const selected = reactive({})

const specGroups = computed(() => props.product?.specGroups || [])

const currentSku = computed(() => {
  const product = props.product
  if (!product) return null
  if (!product.skus || product.skus.length === 0) return null

  return product.skus.find((sku) => {
    return Object.keys(sku.specs || {}).every((key) => sku.specs[key] === selected[key])
  }) || null
})

const displayPrice = computed(() => {
  const price = currentSku.value?.price ?? props.product?.price ?? 0
  return Number(price).toFixed(2)
})

const selectedText = computed(() => {
  const values = specGroups.value.map((group) => selected[group.name]).filter(Boolean)
  return values.length ? values.join(' / ') : props.product?.desc || '请选择规格'
})

const canConfirm = computed(() => {
  if (!props.product) return false
  if (specGroups.value.some((group) => !selected[group.name])) return false
  return Number(currentSku.value?.stock ?? props.product.stock ?? 0) > 0
})

function resetSelected() {
  Object.keys(selected).forEach((key) => delete selected[key])
  specGroups.value.forEach((group) => {
    selected[group.name] = group.options?.[0] || ''
  })
}

function selectOption(groupName, option) {
  selected[groupName] = option
}

function close() {
  emit('close')
}

function confirm() {
  if (!canConfirm.value) return
  emit('confirm', {
    product: props.product,
    sku: currentSku.value || {
      id: `${props.product.id}-default`,
      price: props.product.price,
      stock: props.product.stock,
      specs: {}
    },
    specs: { ...selected }
  })
}

watch(
  () => [props.visible, props.product?.id],
  () => {
    if (props.visible && props.product) resetSelected()
  },
  { immediate: true }
)
</script>

<style scoped>
.mask {
  position: fixed;
  inset: 0;
  z-index: 30;
  display: flex;
  align-items: flex-end;
  background: rgba(0, 0, 0, 0.45);
}

.panel {
  width: 100%;
  max-height: 76vh;
  border-radius: 34rpx 34rpx 0 0;
  background: #fff;
  overflow: hidden;
}

.header {
  display: flex;
  gap: 20rpx;
  padding: 30rpx;
  border-bottom: 1rpx solid #f1f1f1;
}

.thumb {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 128rpx;
  height: 128rpx;
  border-radius: 24rpx;
  background: linear-gradient(135deg, #fff0e8, #ffe2d2);
}

.thumb-text {
  font-size: 58rpx;
}

.info {
  flex: 1;
  min-width: 0;
}

.name {
  display: block;
  color: #1f1f1f;
  font-size: 34rpx;
  font-weight: 800;
}

.desc {
  display: block;
  margin-top: 10rpx;
  color: #888;
  font-size: 24rpx;
}

.price {
  display: block;
  margin-top: 12rpx;
  color: #ff6b35;
  font-size: 38rpx;
  font-weight: 900;
}

.close {
  width: 52rpx;
  height: 52rpx;
  text-align: center;
  line-height: 48rpx;
}

.close-text {
  color: #999;
  font-size: 48rpx;
}

.body {
  max-height: 48vh;
  padding: 10rpx 30rpx 28rpx;
  box-sizing: border-box;
}

.spec-group {
  padding-top: 28rpx;
}

.group-title {
  display: block;
  margin-bottom: 18rpx;
  color: #333;
  font-size: 28rpx;
  font-weight: 700;
}

.option-row {
  display: flex;
  flex-wrap: wrap;
  gap: 18rpx;
}

.option {
  padding: 14rpx 24rpx;
  border-radius: 999rpx;
  background: #f6f6f6;
  border: 2rpx solid transparent;
}

.option--active {
  color: #ff6b35;
  background: #fff4ed;
  border-color: rgba(255, 107, 53, 0.35);
}

.option-text {
  font-size: 26rpx;
}

.footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24rpx;
  padding: 22rpx 30rpx calc(22rpx + env(safe-area-inset-bottom));
  border-top: 1rpx solid #f1f1f1;
}

.stock {
  flex: 1;
}

.stock-text {
  color: #888;
  font-size: 24rpx;
}

.confirm {
  min-width: 260rpx;
  height: 78rpx;
  border-radius: 999rpx;
  background: linear-gradient(135deg, #ff8f3d, #ff6b35);
  color: #fff;
  font-size: 28rpx;
  font-weight: 800;
  line-height: 78rpx;
}

.confirm[disabled] {
  background: #d8d8d8;
  color: #fff;
}
</style>
