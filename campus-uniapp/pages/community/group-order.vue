<template>
  <view class="page">
    <view class="header">
      <view class="back-btn" @click="goBack"><text class="back-text">‹</text></view>
      <text class="header-title">{{ isCreateMode ? '发起拼单' : '拼单详情' }}</text>
      <view class="header-spacer" />
    </view>

    <!-- ═══ Create Mode ═══ -->
    <scroll-view v-if="isCreateMode" scroll-y class="form-scroll">
      <view class="form">
        <view class="form-group">
          <text class="form-label">拼单店铺</text>
          <picker :range="shopOptions" range-key="name" :value="shopIndex" @change="onShopChange">
            <view class="form-input form-input--picker">
              <text :class="selectedShopName ? 'form-input-text' : 'form-input-text form-input-text--placeholder'">{{ selectedShopName || '请选择店铺' }}</text>
              <text class="form-input-arrow">▾</text>
            </view>
          </picker>
        </view>

        <view class="form-group">
          <text class="form-label">标题</text>
          <input v-model="createForm.title" class="form-input" type="text" placeholder="例如：一起拼这家店" maxlength="50" :adjust-position="false" />
        </view>

        <view class="form-group">
          <text class="form-label">说明</text>
          <textarea v-model="createForm.description" class="form-textarea" placeholder="备注口味、送达位置或拼单说明" maxlength="500" :show-confirm-bar="false" />
        </view>

        <!-- 送达位置在每个成员选菜时各自选 -->

        <view class="form-row">
          <view class="form-group form-group--half">
            <text class="form-label">目标人数</text>
            <view class="stepper-row">
              <view class="stepper-btn" @click="createForm.targetCount = Math.max(2, createForm.targetCount - 1)"><text class="stepper-text">−</text></view>
              <text class="stepper-value">{{ createForm.targetCount }}</text>
              <view class="stepper-btn" @click="createForm.targetCount = Math.min(20, createForm.targetCount + 1)"><text class="stepper-text">+</text></view>
            </view>
          </view>
          <view class="form-group form-group--half">
            <text class="form-label">截止日期</text>
            <picker mode="date" :start="todayStr" :value="createForm.deadlineDate" @change="createForm.deadlineDate = $event.detail.value">
              <view class="form-input form-input--picker"><text class="form-input-text">{{ createForm.deadlineDate }}</text></view>
            </picker>
          </view>
        </view>

        <view class="form-group">
          <text class="form-label">截止时间</text>
          <picker mode="time" :value="createForm.deadlineClock" @change="createForm.deadlineClock = $event.detail.value">
            <view class="form-input form-input--picker"><text class="form-input-text">{{ createForm.deadlineClock }}</text></view>
          </picker>
        </view>

        <view v-if="deadlineError" class="form-error">
          <text class="form-error-text">{{ deadlineError }}</text>
        </view>

        <view class="submit-btn" :class="canCreateSubmit ? '' : 'submit-btn--disabled'" @click="submitCreate">
          <text class="submit-btn-text">{{ isCreating ? '发起中...' : '发起拼单' }}</text>
        </view>
      </view>
    </scroll-view>

    <!-- ═══ Detail Mode ═══ -->
    <scroll-view v-else scroll-y class="detail-scroll">
      <view v-if="loading" class="state-card"><text class="state-text">正在加载拼单...</text></view>

      <template v-else>
        <!-- Main info card -->
        <view class="detail-card">
          <view class="detail-head">
            <view class="detail-head-left">
              <text class="shop-name">{{ group.shopName || '店铺' }}</text>
              <text class="detail-title">{{ group.title }}</text>
            </view>
            <view class="status-badge" :class="'status-' + group.status"><text class="status-badge-text">{{ statusText }}</text></view>
          </view>

          <text v-if="group.description" class="detail-desc">{{ group.description }}</text>

          <view class="detail-meta-grid">
            <view class="meta-item">
              <text class="meta-label">送达</text>
              <text class="meta-value">{{ group.destination || '-' }}</text>
            </view>
            <view class="meta-item">
              <text class="meta-label">截止</text>
              <text class="meta-value countdown" :class="isExpired ? 'countdown--expired' : ''">{{ countdownText }}</text>
            </view>
            <view class="meta-item">
              <text class="meta-label">发起人</text>
              <text class="meta-value">{{ group.creatorName }}</text>
            </view>
            <view class="meta-item">
              <text class="meta-label">人数</text>
              <text class="meta-value">{{ group.currentCount || 0 }}/{{ group.targetCount }}</text>
            </view>
          </view>

          <view class="progress-wrap">
            <view class="progress-bar"><view class="progress-fill" :style="{ width: progressPercent + '%' }" /></view>
            <text class="progress-label">{{ group.currentCount || 0 }}/{{ group.targetCount }}人</text>
          </view>

          <view v-if="shopDeliveryFee > 0" class="fee-estimate">
            <text class="fee-estimate-text">配送费 ¥{{ money(shopDeliveryFee) }} ÷ {{ group.targetCount }}人 ≈ ¥{{ money(shopDeliveryFee / (group.targetCount || 1)) }}/人</text>
          </view>
        </view>

        <!-- Members & dishes -->
        <view class="members-section">
          <text class="section-title">成员与选菜</text>

          <view v-for="member in members" :key="member.userId" class="member-card">
            <view class="member-head">
              <view class="member-avatar"><text class="member-avatar-char">{{ (member.userName || '同').charAt(0) }}</text></view>
              <view class="member-info">
                <text class="member-name">
                  {{ member.userName || '同学' }}
                  <text v-if="Number(member.userId) === currentUserId" class="me-tag">（我）</text>
                  <text v-if="member.isCreator === 1" class="creator-tag">发起人</text>
                </text>
              </view>
              <text class="member-total">¥{{ money(member.itemAmount || 0) }}</text>
            </view>

            <view v-if="member.items && member.items.length" class="dish-list">
              <view v-for="item in member.items" :key="item.id" class="dish-row">
                <text class="dish-name">{{ item.productName }}{{ item.specCombination ? ' / ' + item.specCombination : '' }}</text>
                <text class="dish-qty">x{{ item.quantity }}</text>
                <text class="dish-price">¥{{ money(item.totalPrice) }}</text>
              </view>
            </view>
            <view v-else class="empty-dish"><text class="empty-dish-text">还未选菜</text></view>

            <view v-if="member.deliveryFeeShare != null" class="fee-line">
              <text class="fee-line-label">配送费分摊</text>
              <text class="fee-line-value">¥{{ money(member.deliveryFeeShare) }}</text>
            </view>
          </view>
        </view>
      </template>

      <view class="bottom-spacer" />
    </scroll-view>

    <!-- ═══ Bottom action bar (detail mode only) ═══ -->
    <view v-if="!isCreateMode && !loading" class="action-bar">
      <view v-if="isExpired" class="action-btn action-btn--disabled"><text class="action-btn-text">{{ statusText }}</text></view>
      <view v-else-if="!isJoined" class="action-btn action-btn--join" @click="joinGroup"><text class="action-btn-text">{{ isJoining ? '加入中...' : '加入拼单' }}</text></view>
      <view v-else-if="!hasMyItems" class="action-btn action-btn--join" @click="goSelectItems"><text class="action-btn-text">去选菜</text></view>
      <view v-else class="action-btn action-btn--join" @click="goSelectItems"><text class="action-btn-text">修改选菜</text></view>
    </view>

    <!-- 地址选择弹窗 -->
    <view v-if="showAddressPicker" class="overlay" @click="showAddressPicker = false">
      <view class="address-sheet" @click.stop>
        <view class="sheet-head">
          <text class="sheet-title">选择收货地址</text>
          <text class="sheet-close" @click="showAddressPicker = false">✕</text>
        </view>
        <scroll-view class="sheet-body" scroll-y>
          <view v-if="addressOptions.length === 0" class="sheet-empty">
            <text>暂无地址</text>
            <button class="sheet-add-btn" @click="goAddAddress">新增地址</button>
          </view>
          <view v-for="addr in addressOptions" :key="addr.id" class="addr-item" :class="selectedAddress?.id === addr.id ? 'addr-item--active' : ''" @click="pickAddress(addr)">
            <view class="addr-top">
              <text class="addr-name">{{ addr.contactName }}</text>
              <text class="addr-phone">{{ addr.phone }}</text>
            </view>
            <text class="addr-text">{{ addr.label }}</text>
            <view v-if="selectedAddress?.id === addr.id" class="addr-check"><text>✓</text></view>
          </view>
        </scroll-view>
        <view class="sheet-footer">
          <button class="sheet-add-btn" @click="goAddAddress">+ 新增地址</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { get, post } from '../../utils/request.js'
import { useUserStore } from '../../stores/user.js'

const userStore = useUserStore()
const myUserId = computed(() => Number(userStore.userId || uni.getStorageSync('userId') || 0))

// ─── Mode ────────────────────────────────────────────────────────────────────
const isCreateMode = ref(true)
const groupId = ref(null)
const loading = ref(false)
const isCreating = ref(false)
const isJoining = ref(false)

// ─── Create form ─────────────────────────────────────────────────────────────
const today = new Date()
const tomorrow = new Date(today.getTime() + 24 * 60 * 60 * 1000)
const todayStr = `${today.getFullYear()}-${pad(today.getMonth() + 1)}-${pad(today.getDate())}`
const shopOptions = ref([])
const shopIndex = ref(0)
const addressOptions = ref([])
const selectedAddress = ref(null)
const showAddressPicker = ref(false)
const createForm = ref({
  shopId: null,
  type: 'food',
  title: '',
  description: '',
  destination: '',
  targetCount: 4,
  deadlineDate: `${tomorrow.getFullYear()}-${pad(tomorrow.getMonth() + 1)}-${pad(tomorrow.getDate())}`,
  deadlineClock: '12:00'
})

// ─── Detail data ─────────────────────────────────────────────────────────────
const group = ref({ members: [], status: '0', currentCount: 0, targetCount: 2, deadlineTime: null })
const shopDeliveryFee = ref(0)

// ─── Countdown timer ─────────────────────────────────────────────────────────
const now = ref(Date.now())
let countdownTimer = null

onMounted(() => {
  countdownTimer = setInterval(() => { now.value = Date.now() }, 1000)
})
onUnmounted(() => {
  if (countdownTimer) clearInterval(countdownTimer)
})

// ─── Computed ────────────────────────────────────────────────────────────────

const selectedShopName = computed(() => shopOptions.value[shopIndex.value]?.name || '')

const canCreateSubmit = computed(() => {
  return !isCreating.value && createForm.value.shopId && createForm.value.title.trim() && createForm.value.destination.trim()
})

const deadlineError = computed(() => {
  const { deadlineDate, deadlineClock } = createForm.value
  if (!deadlineDate || !deadlineClock) return ''
  const deadline = new Date(`${deadlineDate}T${deadlineClock}:00`)
  if (isNaN(deadline.getTime())) return ''
  if (deadline <= new Date()) return '截止时间不能早于当前时间'
  return ''
})

const members = computed(() => group.value.members || [])
const currentUserId = computed(() => Number(group.value.currentUserId || myUserId.value || 0))
const isJoined = computed(() => members.value.some(m => Number(m.userId) === currentUserId.value))
const hasMyItems = computed(() => {
  const mine = members.value.find(m => Number(m.userId) === currentUserId.value)
  return mine && mine.items && mine.items.length > 0
})
const isActive = computed(() => group.value.status === '0')
const isExpired = computed(() => !isActive.value)
const progressPercent = computed(() => {
  return Math.min(100, Math.round(((group.value.currentCount || 0) / (group.value.targetCount || 1)) * 100))
})
const statusText = computed(() => {
  if (group.value.status === '1') return '已成单'
  if (group.value.status === '2') return '已关闭'
  return '进行中'
})

const countdownText = computed(() => {
  const dt = group.value.deadlineTime
  if (!dt) return ''
  const deadline = new Date(dt).getTime()
  if (isNaN(deadline)) return ''
  const diff = deadline - now.value
  if (diff <= 0) return '已截止'
  const hours = Math.floor(diff / 3600000)
  const minutes = Math.floor((diff % 3600000) / 60000)
  const seconds = Math.floor((diff % 60000) / 1000)
  if (hours >= 24) return `${Math.floor(hours / 24)}天${hours % 24}小时后`
  if (hours > 0) return `${hours}小时${minutes}分后`
  return `${minutes}分${seconds}秒后`
})

// ─── Lifecycle ───────────────────────────────────────────────────────────────

onLoad(async (query = {}) => {
  groupId.value = query.id ? Number(query.id) : null
  isCreateMode.value = !groupId.value

  if (isCreateMode.value) {
    await loadShops()
    await loadAddresses()
  } else {
    await loadDetail()
    // Auto-navigate to shop detail for item selection if just created
    if (query.autoSelect === '1' && isJoined.value && !hasMyItems.value) {
      goSelectItems()
    }
  }
})

onShow(async () => {
  // Reload detail when coming back from shop detail page
  if (!isCreateMode.value && groupId.value) {
    await loadDetail()
  }
})

// ─── Create functions ────────────────────────────────────────────────────────

async function loadShops() {
  try {
    const res = await get('/api/shop/list', { pageNum: 1, pageSize: 100 })
    shopOptions.value = res.rows || res.data || []
    if (shopOptions.value.length) {
      createForm.value.shopId = shopOptions.value[0].id
    }
  } catch (e) {
    uni.showToast({ title: e.message || '店铺加载失败', icon: 'none' })
  }
}

async function loadAddresses() {
  try {
    const res = await get('/api/address/list')
    const list = Array.isArray(res?.data) ? res.data : []
    addressOptions.value = list.map(a => ({
      id: a.id,
      contactName: a.contactName || '',
      phone: a.phone || '',
      label: [a.campusName, a.buildingName, a.detail].filter(Boolean).join(' '),
      isDefault: a.isDefault
    }))
    // 自动选默认地址
    const def = addressOptions.value.find(a => a.isDefault) || addressOptions.value[0]
    if (def) pickAddress(def)
  } catch (e) {}
}

function pickAddress(addr) {
  selectedAddress.value = addr
  createForm.value.destination = addr.label
  showAddressPicker.value = false
}

function goAddAddress() {
  showAddressPicker.value = false
  uni.navigateTo({ url: '/pages/address/edit?from=groupOrder' })
}

function onShopChange(e) {
  shopIndex.value = Number(e.detail.value || 0)
  createForm.value.shopId = shopOptions.value[shopIndex.value]?.id || null
}

async function submitCreate() {
  if (!canCreateSubmit.value || deadlineError.value) {
    uni.showToast({ title: deadlineError.value || '请选择店铺并填写标题、位置', icon: 'none' })
    return
  }
  isCreating.value = true
  try {
    const payload = {
      shopId: createForm.value.shopId,
      type: createForm.value.type,
      title: createForm.value.title.trim(),
      description: createForm.value.description.trim(),
      destination: createForm.value.destination.trim(),
      targetCount: createForm.value.targetCount,
      deadlineTime: `${createForm.value.deadlineDate} ${createForm.value.deadlineClock}:00`
    }
    const res = await post('/api/groupOrder', payload)
    const created = res.data || res
    // Redirect to this page in detail mode with autoSelect flag
    uni.redirectTo({
      url: `/pages/community/group-order?id=${created.groupOrderId}&autoSelect=1`
    })
  } catch (e) {
    uni.showToast({ title: e.message || '发起失败', icon: 'none' })
  } finally {
    isCreating.value = false
  }
}

// ─── Detail functions ────────────────────────────────────────────────────────

async function loadDetail() {
  loading.value = true
  try {
    const res = await get(`/api/groupOrder/${groupId.value}`)
    group.value = res.data || res
    await loadShopDeliveryFee()
  } catch (e) {
    uni.showToast({ title: e.message || '拼单加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

async function loadShopDeliveryFee() {
  if (!group.value.shopId) return
  try {
    const res = await get(`/api/shop/${group.value.shopId}`)
    const data = res.data || res
    shopDeliveryFee.value = data.deliveryFee || 0
  } catch (e) { /* ignore */ }
}

async function joinGroup() {
  if (isJoining.value) return
  isJoining.value = true
  try {
    await post(`/api/groupOrder/${groupId.value}/join`)
    uni.showToast({ title: '已加入拼单', icon: 'success' })
    await loadDetail()
    // Auto navigate to shop detail for item selection
    goSelectItems()
  } catch (e) {
    uni.showToast({ title: e.message || '加入失败', icon: 'none' })
  } finally {
    isJoining.value = false
  }
}

function goSelectItems() {
  const url = `/pages/shop/detail?id=${group.value.shopId}&groupOrderId=${groupId.value}`
  console.log('[group-order] goSelectItems url:', url, 'shopId:', group.value.shopId, 'groupId:', groupId.value)
  uni.navigateTo({
    url,
    fail: () => {
      uni.redirectTo({
        url: `/pages/shop/detail?id=${group.value.shopId}&groupOrderId=${groupId.value}`
      })
    }
  })
}

function goBack() {
  uni.navigateBack({ fail: () => uni.switchTab({ url: '/pages/community/index' }) })
}

function money(value) {
  return Number(value || 0).toFixed(2)
}

function pad(value) {
  return String(value).padStart(2, '0')
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f7f7f7;
  display: flex;
  flex-direction: column;
}

/* ─── Header ────────────────────────────────────────────────────────────────── */
.header {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20rpx 24rpx;
  background: #fff;
  border-bottom: 1rpx solid #f0f0f0;
}

.back-btn,
.header-spacer {
  width: 64rpx;
  height: 64rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.back-text {
  font-size: 52rpx;
  color: #333;
}

.header-title {
  font-size: 32rpx;
  font-weight: 800;
  color: #222;
}

/* ─── Form (create mode) ────────────────────────────────────────────────────── */
.form-scroll,
.detail-scroll {
  flex: 1;
}

.form {
  padding: 24rpx;
}

.form-group {
  margin-bottom: 28rpx;
}

.form-row {
  display: flex;
  gap: 20rpx;
}

.form-group--half {
  flex: 1;
}

.form-label {
  display: block;
  margin-bottom: 12rpx;
  font-size: 26rpx;
  font-weight: 700;
  color: #333;
}

.form-input,
.form-textarea {
  width: 100%;
  box-sizing: border-box;
  border-radius: 18rpx;
  background: #fff;
  padding: 22rpx 24rpx;
  font-size: 28rpx;
  color: #222;
  border: 2rpx solid #e8e8e8;
  position: relative;
  z-index: 1;
}

.form-textarea {
  height: 160rpx;
}

.form-input--picker {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 84rpx;
}

.form-input-text {
  color: #222;
}

.form-input-text--placeholder {
  color: #bbb;
}

.form-input-arrow {
  color: #aaa;
}

.form-error {
  margin-bottom: 20rpx;
  padding: 16rpx 20rpx;
  border-radius: 12rpx;
  background: #fff3f3;
}

.form-error-text {
  color: #e53935;
  font-size: 24rpx;
}

.stepper-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 84rpx;
  padding: 0 20rpx;
  border-radius: 18rpx;
  background: #fff;
  border: 2rpx solid #e8e8e8;
}

.stepper-btn {
  width: 52rpx;
  height: 52rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff2e8;
}

.stepper-text {
  color: #ff6b35;
  font-weight: 800;
  font-size: 32rpx;
}

.stepper-value {
  color: #ff6b35;
  font-weight: 800;
  font-size: 32rpx;
}

.submit-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 88rpx;
  border-radius: 44rpx;
  background: linear-gradient(135deg, #ff8f3d, #ff6b35);
  margin-top: 12rpx;
}

.submit-btn--disabled {
  background: #ccc;
}

.submit-btn-text {
  color: #fff;
  font-size: 30rpx;
  font-weight: 800;
}

/* ─── Detail card ───────────────────────────────────────────────────────────── */
.detail-card,
.members-section,
.member-card,
.state-card {
  background: #fff;
  border-radius: 22rpx;
  padding: 24rpx;
  margin: 0 24rpx 20rpx;
}

.detail-card {
  margin-top: 24rpx;
}

.detail-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16rpx;
}

.detail-head-left {
  flex: 1;
  min-width: 0;
}

.shop-name {
  display: block;
  font-size: 24rpx;
  color: #999;
  margin-bottom: 6rpx;
}

.detail-title {
  display: block;
  font-size: 36rpx;
  font-weight: 900;
  color: #222;
}

.status-badge {
  padding: 8rpx 18rpx;
  border-radius: 999rpx;
  background: #ff7a1a;
  flex-shrink: 0;
}

.status-badge-text {
  font-size: 22rpx;
  color: #fff;
  font-weight: 700;
}

.status-1 {
  background: #2e7d32;
}

.status-2 {
  background: #999;
}

.detail-desc {
  display: block;
  margin-top: 16rpx;
  font-size: 26rpx;
  color: #666;
  line-height: 1.6;
}

.detail-meta-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18rpx;
  margin-top: 22rpx;
}

.meta-item {
  padding: 18rpx;
  border-radius: 16rpx;
  background: #fafafa;
}

.meta-label {
  display: block;
  color: #999;
  font-size: 22rpx;
}

.meta-value {
  display: block;
  margin-top: 8rpx;
  color: #222;
  font-size: 26rpx;
  font-weight: 700;
}

.countdown--expired {
  color: #e53935;
}

.progress-wrap {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-top: 22rpx;
}

.progress-bar {
  flex: 1;
  height: 12rpx;
  border-radius: 999rpx;
  background: #f0f0f0;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #ff8f3d, #ff6b35);
  border-radius: 999rpx;
}

.progress-label {
  font-size: 24rpx;
  color: #666;
  font-weight: 700;
  flex-shrink: 0;
}

.fee-estimate {
  margin-top: 18rpx;
  padding: 16rpx 20rpx;
  border-radius: 12rpx;
  background: #fff8f2;
}

.fee-estimate-text {
  color: #ff6b35;
  font-size: 24rpx;
  font-weight: 600;
}

.state-text {
  color: #666;
  font-size: 28rpx;
  text-align: center;
  display: block;
  padding: 80rpx 0;
}

/* ─── Members ───────────────────────────────────────────────────────────────── */
.members-section {
  padding-bottom: 8rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: 900;
  color: #222;
  display: block;
  margin-bottom: 20rpx;
}

.member-card {
  margin: 0 0 16rpx;
  border: 1rpx solid #f5f5f5;
}

.member-head {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.member-avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff2e8;
  flex-shrink: 0;
}

.member-avatar-char {
  color: #ff6b35;
  font-size: 26rpx;
  font-weight: 900;
}

.member-info {
  flex: 1;
  min-width: 0;
}

.member-name {
  font-size: 28rpx;
  font-weight: 800;
  color: #222;
}

.me-tag {
  color: #ff6b35;
  font-weight: 600;
  font-size: 24rpx;
}

.creator-tag {
  display: inline-block;
  margin-left: 10rpx;
  padding: 2rpx 12rpx;
  border-radius: 8rpx;
  background: #fff2e8;
  color: #ff6b35;
  font-size: 20rpx;
  font-weight: 700;
}

.member-total {
  color: #ff6b35;
  font-size: 28rpx;
  font-weight: 900;
  flex-shrink: 0;
}

.dish-list {
  margin-top: 16rpx;
  padding-top: 12rpx;
  border-top: 1rpx solid #f0f0f0;
}

.dish-row {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 8rpx 0;
}

.dish-name {
  flex: 1;
  color: #333;
  font-size: 26rpx;
}

.dish-qty {
  color: #999;
  font-size: 24rpx;
}

.dish-price {
  width: 120rpx;
  text-align: right;
  color: #333;
  font-size: 24rpx;
  font-weight: 700;
}

.empty-dish {
  margin-top: 12rpx;
  padding-top: 10rpx;
  border-top: 1rpx solid #f0f0f0;
}

.empty-dish-text {
  color: #ccc;
  font-size: 24rpx;
}

.fee-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12rpx;
  padding-top: 12rpx;
  border-top: 1rpx dashed #eee;
}

.fee-line-label,
.fee-line-value {
  color: #ff6b35;
  font-size: 24rpx;
  font-weight: 600;
}

/* ─── Bottom spacer for action bar ─────────────────────────────────────────── */
.bottom-spacer {
  height: 160rpx;
}

/* ─── Action bar ────────────────────────────────────────────────────────────── */
.action-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 20;
  padding: 18rpx 24rpx calc(18rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.06);
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 88rpx;
  border-radius: 44rpx;
  background: linear-gradient(135deg, #ff8f3d, #ff6b35);
}

.action-btn--disabled {
  background: #ccc;
}

.action-btn--join:active {
  opacity: 0.85;
}

.action-btn-text {
  color: #fff;
  font-size: 30rpx;
  font-weight: 800;
}
.address-select { display: flex; align-items: center; justify-content: space-between; background: #fff; border-radius: 18rpx; padding: 22rpx 24rpx; border: 2rpx solid #e8e8e8; }
.address-selected { flex: 1; }
.address-name { font-size: 28rpx; font-weight: 600; color: #222; display: block; }
.address-detail { font-size: 24rpx; color: #666; display: block; margin-top: 6rpx; }
.address-placeholder { font-size: 28rpx; color: #ccc; }
.overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.5); z-index: 100; display: flex; align-items: flex-end; }
.address-sheet { background: #fff; border-radius: 24rpx 24rpx 0 0; width: 100%; max-height: 70vh; display: flex; flex-direction: column; }
.sheet-head { display: flex; justify-content: space-between; align-items: center; padding: 24rpx; border-bottom: 1px solid #f0f0f0; }
.sheet-title { font-size: 30rpx; font-weight: 700; }
.sheet-close { font-size: 32rpx; color: #999; padding: 8rpx; }
.sheet-body { flex: 1; overflow-y: auto; padding: 0 24rpx; max-height: 50vh; }
.sheet-empty { text-align: center; padding: 40rpx; color: #999; }
.addr-item { padding: 20rpx 0; border-bottom: 1px solid #f5f5f5; position: relative; }
.addr-item--active { background: #fff8f4; }
.addr-top { display: flex; gap: 16rpx; margin-bottom: 6rpx; }
.addr-name { font-size: 28rpx; font-weight: 600; }
.addr-phone { font-size: 26rpx; color: #666; }
.addr-text { font-size: 24rpx; color: #999; }
.addr-check { position: absolute; right: 0; top: 50%; transform: translateY(-50%); color: #ff7a1a; font-weight: 700; }
.sheet-footer { padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom)); border-top: 1px solid #f0f0f0; }
.sheet-add-btn { background: #fff4ed; color: #ff7a1a; border: none; border-radius: 12rpx; font-size: 28rpx; padding: 16rpx 0; }
</style>
