<template>
  <view class="page">
    <view class="form">
      <!-- Star Rating -->
      <view class="section card">
        <view class="section-head">
          <text class="section-icon">⭐</text>
          <text class="section-title">评分</text>
        </view>
        <view class="star-row">
          <view
            v-for="n in 5"
            :key="n"
            class="star-btn"
            @click="rating = n"
          >
            <text class="star-icon" :class="n <= rating ? 'star-icon--active' : ''">★</text>
          </view>
          <text class="rating-text">{{ ratingLabels[rating - 1] }}</text>
        </view>
      </view>

      <!-- Text Content -->
      <view class="section card">
        <view class="section-head">
          <text class="section-icon">✏️</text>
          <text class="section-title">评价内容</text>
        </view>
        <textarea
          v-model="content"
          class="form-textarea"
          placeholder="分享你的用餐体验..."
          maxlength="500"
          :show-confirm-bar="false"
        />
        <text class="form-counter">{{ content.length }}/500</text>
      </view>

      <!-- Image Upload -->
      <view class="section card">
        <view class="section-head">
          <text class="section-icon">📷</text>
          <text class="section-title">上传图片（最多9张）</text>
        </view>

        <view v-if="uploading" class="upload-progress">
          <text class="upload-progress-text">正在上传图片...</text>
        </view>

        <view class="image-grid">
          <view
            v-for="(img, idx) in images"
            :key="idx"
            class="image-item"
          >
            <image
              :src="img"
              class="image-preview"
              mode="aspectFill"
              @click="previewImage(idx)"
            />
            <view class="image-delete" @click="removeImage(idx)">
              <text class="image-delete-text">×</text>
            </view>
          </view>

          <view
            v-if="images.length < 9 && !uploading"
            class="image-add"
            @click="chooseImages"
          >
            <text class="image-add-icon">+</text>
            <text class="image-add-text">添加图片</text>
          </view>
        </view>
      </view>

      <!-- Order Items Summary -->
      <view v-if="orderItems.length" class="section card">
        <view class="section-head">
          <text class="section-icon">🛒</text>
          <text class="section-title">订单商品</text>
        </view>
        <view class="item-list">
          <view v-for="item in orderItems" :key="item.id" class="item-row">
            <image
              v-if="item.productImage"
              :src="item.productImage"
              class="item-img"
              mode="aspectFill"
            />
            <view v-else class="item-img item-img--placeholder">
              <text class="item-img-text">餐</text>
            </view>
            <view class="item-body">
              <text class="item-name">{{ item.productName }}</text>
              <text class="item-spec" v-if="item.specCombination">{{ item.specCombination }}</text>
            </view>
            <text class="item-qty">x{{ item.quantity }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- Bottom Spacer -->
    <view class="spacer" />

    <!-- Submit Bar -->
    <view class="submit-bar">
      <view
        class="submit-btn"
        :class="canSubmit ? '' : 'submit-btn--disabled'"
        @click="submitReview"
      >
        <text class="submit-btn-text">{{ isSubmitting ? '提交中...' : '提交评价' }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { get, post } from '../../utils/request.js'
import { appConfig } from '../../config/index.js'

const ratingLabels = ['非常差', '差', '一般', '好', '非常好']

const orderId = ref('')
const shopId = ref('')
const rating = ref(5)
const content = ref('')
const images = ref([])
const uploading = ref(false)
const isSubmitting = ref(false)
const orderItems = ref([])

const canSubmit = computed(() => {
  return !isSubmitting.value && !uploading.value && rating.value > 0
})

onLoad(async (options) => {
  orderId.value = options?.orderId || ''
  if (orderId.value) {
    await fetchOrderInfo()
  }
})

async function fetchOrderInfo() {
  try {
    const res = await get(`/api/order/${orderId.value}`)
    const data = res?.data ?? res
    shopId.value = data?.shopId || ''
    orderItems.value = data?.items || []
  } catch (e) {
    console.error('加载订单信息失败', e)
  }
}

function chooseImages() {
  const remaining = 9 - images.value.length
  if (remaining <= 0) {
    uni.showToast({ title: '最多上传9张图片', icon: 'none' })
    return
  }

  uni.chooseImage({
    count: remaining,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success(res) {
      uploadImages(res.tempFilePaths)
    },
    fail(err) {
      if (err.errMsg !== 'chooseImage:fail cancel') {
        uni.showToast({ title: '选择图片失败', icon: 'none' })
      }
    }
  })
}

async function uploadImages(tempFiles) {
  uploading.value = true
  try {
    for (const tempPath of tempFiles) {
      try {
        const uploadedUrl = await uploadSingleFile(tempPath)
        images.value.push(uploadedUrl)
      } catch (e) {
        images.value.push(tempPath)
      }
    }
  } finally {
    uploading.value = false
  }
}

function uploadSingleFile(tempPath) {
  return new Promise((resolve, reject) => {
    const baseUrl = appConfig.baseUrl.replace(/\/$/, '')
    const token = uni.getStorageSync('token') || ''

    uni.uploadFile({
      url: `${baseUrl}/common/upload`,
      filePath: tempPath,
      name: 'file',
      header: token ? { Authorization: `Bearer ${token}` } : {},
      formData: {},
      success(res) {
        try {
          const data = JSON.parse(res.data)
          if (data.code === 200 && data.fileName) {
            resolve(data.fileName)
          } else if (data.url) {
            resolve(data.url)
          } else {
            reject(new Error('上传失败'))
          }
        } catch {
          reject(new Error('解析响应失败'))
        }
      },
      fail() {
        reject(new Error('上传请求失败'))
      }
    })
  })
}

function removeImage(idx) {
  images.value.splice(idx, 1)
}

function previewImage(idx) {
  uni.previewImage({
    urls: images.value,
    current: images.value[idx] || idx
  })
}

async function submitReview() {
  if (!canSubmit.value) {
    uni.showToast({ title: '请选择评分', icon: 'none' })
    return
  }

  if (!orderId.value) {
    uni.showToast({ title: '缺少订单信息', icon: 'none' })
    return
  }

  isSubmitting.value = true

  try {
    const payload = {
      orderId: Number(orderId.value),
      shopId: shopId.value ? Number(shopId.value) : undefined,
      rating: rating.value,
      content: content.value.trim(),
      images: images.value.length > 0 ? JSON.stringify(images.value) : ''
    }

    await post('/api/review', payload)
    uni.showToast({ title: '评价成功', icon: 'success' })

    setTimeout(() => {
      uni.navigateBack()
    }, 800)
  } catch (e) {
    uni.showToast({ title: e.message || '评价失败，请重试', icon: 'none' })
  } finally {
    isSubmitting.value = false
  }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f7f7f7;
}

.form {
  padding: 0 24rpx 24rpx;
}

.section {
  margin-top: 20rpx;
}

.card {
  padding: 28rpx;
  border-radius: 24rpx;
  background: #fff;
}

.section-head {
  display: flex;
  align-items: center;
  gap: 10rpx;
  margin-bottom: 20rpx;
}

.section-icon {
  font-size: 32rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #1a1a1a;
}

/* ── Star Rating ─────────────────────────────── */
.star-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.star-btn {
  padding: 8rpx;
}

.star-icon {
  font-size: 56rpx;
  color: #ddd;
  line-height: 1;
}

.star-icon--active {
  color: #ffaa00;
}

.rating-text {
  margin-left: 16rpx;
  font-size: 28rpx;
  color: #ffaa00;
  font-weight: 600;
}

/* ── Textarea ────────────────────────────────── */
.form-textarea {
  width: 100%;
  min-height: 240rpx;
  padding: 20rpx;
  background: #f9f9f9;
  border-radius: 16rpx;
  font-size: 28rpx;
  color: #333;
  line-height: 1.6;
  box-sizing: border-box;
}

.form-counter {
  display: block;
  text-align: right;
  font-size: 22rpx;
  color: #aaa;
  margin-top: 8rpx;
}

/* ── Upload Progress ─────────────────────────── */
.upload-progress {
  padding: 40rpx;
  background: #f9f9f9;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-progress-text {
  font-size: 26rpx;
  color: #999;
}

/* ── Image Grid ──────────────────────────────── */
.image-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12rpx;
}

.image-item {
  position: relative;
  width: 100%;
  padding-bottom: 100%;
  border-radius: 12rpx;
  overflow: hidden;
  background: #eee;
}

.image-preview {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-delete {
  position: absolute;
  top: 4rpx;
  right: 4rpx;
  width: 44rpx;
  height: 44rpx;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.image-delete-text {
  color: #fff;
  font-size: 28rpx;
  font-weight: 700;
  line-height: 1;
}

.image-add {
  width: 100%;
  padding-bottom: 100%;
  border-radius: 12rpx;
  border: 2rpx dashed #ddd;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #fff;
  position: relative;
}

.image-add-icon {
  font-size: 48rpx;
  color: #ccc;
  font-weight: 300;
  line-height: 1;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -70%);
}

.image-add-text {
  font-size: 22rpx;
  color: #aaa;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, 10%);
}

/* ── Order Items ─────────────────────────────── */
.item-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.item-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.item-img {
  width: 64rpx;
  height: 64rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
  background: #f0f0f0;
}

.item-img--placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
}

.item-img-text {
  font-size: 24rpx;
  color: #ccc;
  font-weight: 600;
}

.item-body {
  flex: 1;
  min-width: 0;
}

.item-name {
  display: block;
  font-size: 26rpx;
  font-weight: 500;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-spec {
  display: block;
  margin-top: 4rpx;
  font-size: 20rpx;
  color: #999;
}

.item-qty {
  font-size: 24rpx;
  color: #999;
  flex-shrink: 0;
}

/* ── Spacer ──────────────────────────────────── */
.spacer {
  height: 140rpx;
}

/* ── Submit Bar ──────────────────────────────── */
.submit-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 32rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -2rpx 16rpx rgba(0, 0, 0, 0.06);
  z-index: 10;
}

.submit-btn {
  width: 100%;
  padding: 24rpx 0;
  border-radius: 44rpx;
  background: linear-gradient(135deg, #ff7a1a, #ff6b35);
  text-align: center;
}

.submit-btn:active {
  opacity: 0.85;
}

.submit-btn--disabled {
  background: #ddd;
}

.submit-btn-text {
  font-size: 30rpx;
  font-weight: 700;
  color: #fff;
}

.submit-btn--disabled .submit-btn-text {
  color: #999;
}
</style>
