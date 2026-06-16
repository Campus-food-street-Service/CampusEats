<template>
  <view class="page">
    <view class="header">
      <view class="back-btn" @click="goBack">
        <text class="back-text">←</text>
      </view>
      <text class="header-title">发布动态</text>
      <view class="header-spacer" />
    </view>

    <view class="form">
      <view class="form-group">
        <input
          v-model="form.title"
          class="form-input form-input--title"
          type="text"
          placeholder="给动态起个标题吧（选填）"
          maxlength="50"
        />
      </view>

      <view class="form-group">
        <textarea
          v-model="form.content"
          class="form-textarea"
          placeholder="分享你的校园生活..."
          maxlength="2000"
          :show-confirm-bar="false"
        />
        <text class="form-counter">{{ form.content.length }}/2000</text>
      </view>

      <view class="form-group">
        <text class="form-label">选择分类</text>
        <scroll-view scroll-x class="category-scroll" :show-scrollbar="false">
          <view class="category-row">
            <view
              v-for="cat in categories"
              :key="cat"
              class="chip"
              :class="form.category === cat ? 'chip--active' : ''"
              @click="form.category = cat"
            >
              <text class="chip-text">{{ cat }}</text>
            </view>
          </view>
        </scroll-view>
      </view>

      <view class="form-group">
        <text class="form-label">添加图片（最多9张）</text>
        <text class="form-hint">点击图片可预览大图，长按可删除</text>

        <view v-if="uploading" class="upload-progress">
          <text class="upload-progress-text">正在上传图片...</text>
        </view>

        <view class="image-grid" v-if="form.images.length || !uploading">
          <view
            v-for="(img, idx) in form.images"
            :key="idx"
            class="image-item"
          >
            <image
              :src="typeof img === 'string' ? img : (img.url || img)"
              class="image-preview"
              mode="aspectFill"
              @click="previewImage(idx)"
            />
            <view class="image-delete" @click="removeImage(idx)">
              <text class="image-delete-text">×</text>
            </view>
          </view>

          <view
            v-if="form.images.length < 9"
            class="image-add"
            @click="chooseImages"
          >
            <text class="image-add-icon">+</text>
            <text class="image-add-text">添加图片</text>
          </view>
        </view>
      </view>

      <view class="form-group">
        <text class="form-label">标签</text>
        <text class="form-hint">用逗号分隔多个标签</text>
        <input
          v-model="form.tagsInput"
          class="form-input"
          type="text"
          placeholder="例如：美食,校园,推荐"
          maxlength="100"
        />
      </view>
    </view>

    <view class="submit-bar">
      <view class="submit-note">
        <text class="submit-note-text">
          {{ isSubmitting ? '发布中...' : '发布后其他人即可看到你的动态' }}
        </text>
      </view>
      <view
        class="submit-btn"
        :class="canSubmit ? '' : 'submit-btn--disabled'"
        @click="submitPost"
      >
        <text class="submit-btn-text">{{ isSubmitting ? '发布中...' : '发布' }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { post } from '../../utils/request.js'
import { appConfig } from '../../config/index.js'

const categories = ['美食推荐', '生活求助', '经验分享', '二手交易', '吐槽', '校园风景', '活动通知', '其他']

const form = ref({
  title: '',
  content: '',
  category: '',
  images: [],
  tagsInput: ''
})

const uploading = ref(false)
const isSubmitting = ref(false)

const canSubmit = computed(() => {
  return !isSubmitting.value && !uploading.value && form.value.content.trim().length > 0
})

function goBack() {
  uni.navigateBack()
}

function chooseImages() {
  const remaining = 9 - form.value.images.length
  if (remaining <= 0) {
    uni.showToast({ title: '最多上传9张图片', icon: 'none' })
    return
  }

  uni.chooseImage({
    count: remaining,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success(res) {
      const tempFiles = res.tempFilePaths
      uploadImages(tempFiles)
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
        form.value.images.push(uploadedUrl)
      } catch (e) {
        console.warn('Image upload failed, skipping:', e)
      }
    }
    if (form.value.images.length > 0) {
      uni.showToast({ title: `已上传${tempFiles.length}张图片`, icon: 'success' })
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
          } else if (data.code === 200 && data.url) {
            resolve(data.url)
          } else {
            reject(new Error(data.msg || 'Upload failed'))
          }
        } catch (e) {
          reject(new Error('Parse upload response failed'))
        }
      },
      fail(err) {
        reject(new Error(err.errMsg || 'Upload failed'))
      }
    })
  })
}

function removeImage(idx) {
  form.value.images.splice(idx, 1)
}

function previewImage(idx) {
  const urls = form.value.images.map((img) => {
    if (typeof img === 'string') return img
    return img.url || img
  })
  uni.previewImage({
    urls,
    current: urls[idx] || idx
  })
}

function parseTags(input) {
  if (!input || !input.trim()) return []
  return input
    .split(/[,，]/)
    .map((t) => t.trim())
    .filter(Boolean)
    .slice(0, 5)
}

async function submitPost() {
  if (!canSubmit.value) {
    if (!form.value.content.trim()) {
      uni.showToast({ title: '请输入内容', icon: 'none' })
    }
    return
  }

  isSubmitting.value = true

  try {
    const payload = {
      content: form.value.content.trim(),
      images: JSON.stringify(form.value.images)
    }

    const res = await post('/student/community/post', payload)
    if (res && res.code === 200) {
      uni.showToast({ title: '发布成功！', icon: 'success' })
      setTimeout(() => {
        uni.navigateBack()
      }, 600)
    } else {
      uni.showToast({ title: res.msg || '发布失败', icon: 'none' })
    }
  } catch (e) {
    uni.showToast({ title: '发布失败，请重试', icon: 'none' })
  } finally {
    isSubmitting.value = false
  }
}
</script>

<style scoped>
/* ─── Page ──────────────────────────────────────────────────────────────────── */
.page {
  min-height: 100vh;
  background: #f7f7f7;
  padding-bottom: 160rpx;
}

/* ─── Header ────────────────────────────────────────────────────────────────── */
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 24rpx;
  background: #fff;
  border-bottom: 1rpx solid #f0f0f0;
  position: sticky;
  top: 0;
  z-index: 10;
}

.back-btn {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.back-text {
  font-size: 40rpx;
  color: #333;
  font-weight: 600;
}

.header-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #222;
}

.header-spacer {
  width: 64rpx;
}

/* ─── Form ──────────────────────────────────────────────────────────────────── */
.form {
  padding: 24rpx;
}

.form-group {
  margin-bottom: 32rpx;
}

.form-label {
  display: block;
  font-size: 28rpx;
  font-weight: 700;
  color: #333;
  margin-bottom: 8rpx;
}

.form-hint {
  display: block;
  font-size: 22rpx;
  color: #aaa;
  margin-bottom: 12rpx;
}

.form-input {
  width: 100%;
  padding: 20rpx;
  background: #fff;
  border-radius: 12rpx;
  font-size: 28rpx;
  color: #333;
  box-sizing: border-box;
  border: 2rpx solid #e8e8e8;
  position: relative;
  z-index: 1;
}

.form-input--title {
  font-size: 32rpx;
  font-weight: 600;
}

.form-textarea {
  width: 100%;
  min-height: 280rpx;
  padding: 20rpx;
  background: #fff;
  border-radius: 12rpx;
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

/* ─── Category ──────────────────────────────────────────────────────────────── */
.category-scroll {
  white-space: nowrap;
}

.category-row {
  display: flex;
  gap: 12rpx;
  padding: 4rpx 0;
}

.chip {
  padding: 12rpx 16rpx;
  border-radius: 999rpx;
  background: #fff;
  border: 1rpx solid rgba(20, 20, 20, 0.06);
  flex-shrink: 0;
}

.chip--active {
  background: rgba(255, 107, 53, 0.12);
  border-color: rgba(255, 107, 53, 0.22);
}

.chip-text {
  font-size: 24rpx;
  font-weight: 600;
  color: rgba(27, 27, 27, 0.78);
}

.chip--active .chip-text {
  color: #ff6b35;
}

/* ─── Upload Progress ──────────────────────────────────────────────────────── */
.upload-progress {
  padding: 40rpx;
  background: #fff;
  border-radius: 12rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-progress-text {
  font-size: 26rpx;
  color: #999;
}

/* ─── Image Grid (九宫格) ──────────────────────────────────────────────────── */
.image-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10rpx;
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
}

.image-add-icon {
  font-size: 48rpx;
  color: #ccc;
  font-weight: 300;
  line-height: 1;
}

.image-add-text {
  font-size: 22rpx;
  color: #aaa;
  margin-top: 6rpx;
}

/* ─── Submit Bar ────────────────────────────────────────────────────────────── */
.submit-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 24rpx;
  background: #fff;
  border-top: 1rpx solid #f0f0f0;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
}

.submit-note {
  flex: 1;
  margin-right: 20rpx;
}

.submit-note-text {
  font-size: 22rpx;
  color: #999;
}

.submit-btn {
  padding: 16rpx 48rpx;
  border-radius: 24rpx;
  background: linear-gradient(135deg, #ff8f3d, #ff6b35);
}

.submit-btn:active {
  opacity: 0.85;
}

.submit-btn--disabled {
  background: #ddd;
}

.submit-btn-text {
  font-size: 28rpx;
  font-weight: 700;
  color: #fff;
}

.submit-btn--disabled .submit-btn-text {
  color: #999;
}
</style>
