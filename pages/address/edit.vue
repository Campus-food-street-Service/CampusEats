<template>
  <view class="page">
    <view class="form-card">
      <view class="field">
        <text class="label">联系人</text>
        <input v-model="form.contactName" class="input" placeholder="请输入联系人姓名" />
      </view>
      <view class="field">
        <text class="label">手机号</text>
        <input v-model="form.phone" class="input" type="number" maxlength="11" placeholder="请输入手机号" />
      </view>
      <view class="field">
        <text class="label">楼栋ID</text>
        <input v-model="form.buildingId" class="input" type="number" placeholder="请输入楼栋ID" />
      </view>
      <view class="field">
        <text class="label">详细地址</text>
        <textarea v-model="form.detail" class="textarea" maxlength="200" placeholder="如寝室号、楼层、门牌号" />
      </view>
      <view class="switch-row">
        <text class="label">设为默认地址</text>
        <switch :checked="form.isDefault" color="#ff7a1a" @change="form.isDefault = $event.detail.value" />
      </view>
    </view>

    <button class="save-button" type="primary" :loading="saving" :disabled="saving" @click="saveAddress">保存地址</button>
  </view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import request, { get, post } from '../../utils/request.js'

const addressId = ref('')
const saving = ref(false)
const form = reactive({
  buildingId: '',
  detail: '',
  contactName: '',
  phone: '',
  isDefault: false
})

function fillForm(address = {}) {
  form.buildingId = address.buildingId ? String(address.buildingId) : ''
  form.detail = address.detail || ''
  form.contactName = address.contactName || ''
  form.phone = address.phone || ''
  form.isDefault = Boolean(address.isDefault)
}

function validate() {
  if (!form.contactName.trim()) return '请输入联系人姓名'
  if (!/^1[3-9]\d{9}$/.test(form.phone)) return '请输入正确的手机号'
  if (!form.buildingId) return '请输入楼栋ID'
  if (!form.detail.trim()) return '请输入详细地址'
  return ''
}

function payload() {
  return {
    buildingId: Number(form.buildingId),
    detail: form.detail.trim(),
    contactName: form.contactName.trim(),
    phone: form.phone,
    isDefault: form.isDefault
  }
}

function showError(error, fallback) {
  uni.showToast({ title: error?.message || fallback, icon: 'none' })
}

async function loadAddress(id) {
  try {
    const response = await get(`/api/addresses/${id}`)
    fillForm(response?.data || response)
  } catch (error) {
    showError(error, '地址详情加载失败')
  }
}

async function saveAddress() {
  const message = validate()
  if (message) {
    uni.showToast({ title: message, icon: 'none' })
    return
  }

  saving.value = true
  try {
    if (addressId.value) {
      await request({ url: `/api/addresses/${addressId.value}`, method: 'PUT', data: payload() })
    } else {
      await post('/api/addresses', payload())
    }
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 500)
  } catch (error) {
    showError(error, '保存地址失败')
  } finally {
    saving.value = false
  }
}

onLoad((query = {}) => {
  addressId.value = query.id || ''
  if (addressId.value) loadAddress(addressId.value)
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding: 24rpx;
  background: #f7f7f7;
  box-sizing: border-box;
}

.form-card {
  padding: 28rpx;
  border-radius: 24rpx;
  background: #fff;
}

.field {
  margin-bottom: 28rpx;
}

.label {
  display: block;
  margin-bottom: 14rpx;
  color: #222;
  font-size: 28rpx;
  font-weight: 700;
}

.input,
.textarea {
  width: 100%;
  padding: 20rpx;
  border-radius: 16rpx;
  background: #f8f8f8;
  box-sizing: border-box;
  font-size: 28rpx;
}

.input {
  height: 88rpx;
}

.textarea {
  height: 160rpx;
}

.switch-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.switch-row .label {
  margin-bottom: 0;
}

.save-button {
  margin-top: 32rpx;
  border-radius: 999rpx;
  background: #ff7a1a;
}
</style>
