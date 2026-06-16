<template>
  <view class="page">
    <view class="hero">
      <view class="hero-top">
        <view class="brand">
          <text class="eyebrow">CampusEats</text>
          <text class="sub-eyebrow">校园外卖 · 公开浏览</text>
        </view>

        <picker class="campus-picker" :range="campusOptions" :value="campusIndex" @change="onCampusChange">
        <!-- range is reactive ref -->
          <view class="campus-pill">
            <text class="campus-text">{{ selectedCampusLabel }}</text>
            <text class="campus-arrow">▾</text>
          </view>
        </picker>

        <view class="bell-icon" @click="goToNotifications">
          <text class="bell-emoji">🔔</text>
          <view v-if="unreadCount > 0" class="bell-badge">
            <text class="bell-badge-text">{{ unreadCount > 99 ? '99+' : unreadCount }}</text>
          </view>
        </view>
      </view>

      <text class="title">发现你附近的好店</text>
      <text class="subtitle">支持校区选择、分类筛选、搜索、下拉刷新与分页加载。</text>

      <view class="search">
        <view class="search-icon" />
        <input
          v-model.trim="searchQuery"
          class="search-input"
          type="text"
          confirm-type="search"
          placeholder="搜店铺名 / 标签 / 简介"
          @confirm="applyAndReset"
        />
        <view v-if="searchQuery" class="search-clear" @click="clearSearch">
          <text class="search-clear-text">×</text>
        </view>
      </view>
    </view>

    <view class="filters">
      <scroll-view scroll-x class="category-scroll" :show-scrollbar="false">
        <view class="category-row">
          <view
            v-for="cat in categoryOptions"
            :key="cat"
            class="chip"
            :class="selectedCategory === cat ? 'chip--active' : ''"
            @click="selectCategory(cat)"
          >
            <text class="chip-text">{{ cat }}</text>
          </view>
        </view>
      </scroll-view>

      <view class="result-bar">
        <text class="result-text">共 {{ filteredTotal }} 家店铺</text>
        <view class="actions">
          <view class="action" @click="resetAll">
            <text class="action-text">重置</text>
          </view>
        </view>
      </view>
    </view>

    <view class="list">
      <view v-if="isRefreshing" class="loading-top">
        <text class="loading-text">正在刷新…</text>
      </view>

      <view v-if="isLoading" class="skeleton">
        <view v-for="n in 4" :key="n" class="skeleton-card">
          <view class="skeleton-cover" />
          <view class="skeleton-body">
            <view class="skeleton-line skeleton-line--lg" />
            <view class="skeleton-line" />
            <view class="skeleton-line skeleton-line--sm" />
          </view>
        </view>
      </view>

      <view v-else-if="!isLoading && filteredTotal === 0" class="empty">
        <text class="empty-title">没有找到店铺</text>
        <text class="empty-desc">试试换个校区 / 分类，或者清空搜索关键词。</text>
        <button class="empty-button" type="primary" @click="resetAll">清空筛选</button>
      </view>

      <view v-else class="cards">
        <ShopCard v-for="shop in visibleShops" :key="shop.id" :shop="shop" />
      </view>

      <view v-if="filteredTotal > 0" class="bottom">
        <text v-if="isLoadingMore" class="bottom-text">加载中…</text>
        <text v-else-if="noMore" class="bottom-text">没有更多了</text>
        <text v-else class="bottom-text">上拉加载更多</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { onPullDownRefresh, onReachBottom, onShow } from '@dcloudio/uni-app'
import ShopCard from '../../components/ShopCard.vue'
import { get } from '../../utils/request.js'
import { getUnreadCount } from '../../utils/notification-api.js'
import { connectNotificationWebSocket, onNotificationReceived, disconnectNotificationWebSocket } from '../../utils/notification-ws.js'
import { useUserStore } from '../../stores/user.js'

const userStore = useUserStore()

const campusOptions = ref(['全部校区'])
const campusIndex = ref(0)
const selectedCampusLabel = computed(() => campusOptions.value[campusIndex.value] || '全部校区')

async function loadCampuses() {
  try {
    const res = await get('/campus/campus/list', { pageNum: 1, pageSize: 50 })
    const rows = res.rows || []
    const names = rows.map(c => c.campusName).filter(Boolean)
    campusOptions.value = ['全部校区', ...names]
  } catch (e) {}
}

const selectedCategory = ref('全部')
const searchQuery = ref('')

const isLoading = ref(true)
const isRefreshing = ref(false)
const isLoadingMore = ref(false)
const unreadCount = ref(0)

const pageSize = 6
const page = ref(1)

function normalizeText(value) {
  return String(value || '').trim().toLowerCase()
}

// 将后端 CeShop 数据适配为 ShopCard 组件所需格式
function adaptShop(s) {
  return {
    id: s.id,
    name: s.name || '未知店铺',
    campus: '主校区',
    category: s.category || '其他',
    rating: s.avgRating || 5.0,
    ratingCount: s.reviewCount || 0,
    etaMin: parseInt(s.deliveryTime?.split('-')?.[0]) || 20,
    etaMax: parseInt(s.deliveryTime?.split('-')?.[1]) || 30,
    distanceKm: 0.5,
    minOrder: s.minOrder || 0,
    deliveryFee: s.deliveryFee || 0,
    deliveryFast: (s.deliveryFee || 0) <= 2,
    isOpen: s.status === 1,
    isBusy: false,
    isNew: false,
    isTop: false,
    tags: [],
    description: s.description || '',
    logo: s.logo || '',
    announcement: s.announcement || ''
  }
}

function _createMockShops_unused() {
  const items = [
    {
      id: 101,
      name: '南区食堂·家常小炒',
      campus: '南区',
      category: '中餐',
      rating: 4.7,
      ratingCount: 3120,
      etaMin: 18,
      etaMax: 28,
      distanceKm: 0.7,
      minOrder: 12,
      deliveryFee: 2,
      deliveryFast: true,
      isOpen: true,
      isBusy: false,
      isNew: false,
      isTop: true,
      tags: ['热销', '份量足', '下饭'],
      description: '现炒现做，米饭免费续。推荐：鱼香肉丝、青椒肉丝。'
    },
    {
      id: 102,
      name: '北区·牛肉饭专门店',
      campus: '北区',
      category: '快餐',
      rating: 4.6,
      ratingCount: 1890,
      etaMin: 15,
      etaMax: 25,
      distanceKm: 1.2,
      minOrder: 15,
      deliveryFee: 3,
      deliveryFast: false,
      isOpen: true,
      isBusy: true,
      isNew: false,
      isTop: true,
      tags: ['牛肉', '酱香', '管饱'],
      description: '招牌卤牛肉饭，配温泉蛋更香。'
    },
    {
      id: 103,
      name: '东区·轻食沙拉 LAB',
      campus: '东区',
      category: '轻食',
      rating: 4.8,
      ratingCount: 980,
      etaMin: 12,
      etaMax: 20,
      distanceKm: 0.5,
      minOrder: 20,
      deliveryFee: 0,
      deliveryFast: true,
      isOpen: true,
      isBusy: false,
      isNew: true,
      isTop: false,
      tags: ['低卡', '高蛋白', '健身'],
      description: '现切蔬果 + 自制酱料，支持加鸡胸/三文鱼。'
    },
    {
      id: 104,
      name: '西区·夜宵烧烤铺',
      campus: '西区',
      category: '烧烤',
      rating: 4.5,
      ratingCount: 1560,
      etaMin: 25,
      etaMax: 40,
      distanceKm: 1.9,
      minOrder: 30,
      deliveryFee: 5,
      deliveryFast: false,
      isOpen: false,
      isBusy: false,
      isNew: false,
      isTop: false,
      tags: ['夜宵', '微辣', '啤酒搭子'],
      description: '营业时间 17:30-23:30，推荐：鸡翅、五花肉、金针菇。'
    },
    {
      id: 105,
      name: '南区·鲜榨果茶',
      campus: '南区',
      category: '饮品',
      rating: 4.7,
      ratingCount: 2210,
      etaMin: 10,
      etaMax: 18,
      distanceKm: 0.8,
      minOrder: 12,
      deliveryFee: 1,
      deliveryFast: true,
      isOpen: true,
      isBusy: false,
      isNew: false,
      isTop: true,
      tags: ['果茶', '少糖', '清爽'],
      description: '真水果现榨，招牌：葡萄冰茶、杨枝甘露。'
    },
    {
      id: 106,
      name: '北区·麻辣烫研究所',
      campus: '北区',
      category: '麻辣烫',
      rating: 4.4,
      ratingCount: 2680,
      etaMin: 20,
      etaMax: 32,
      distanceKm: 1.3,
      minOrder: 18,
      deliveryFee: 2,
      deliveryFast: false,
      isOpen: true,
      isBusy: false,
      isNew: false,
      isTop: false,
      tags: ['麻辣', '番茄', '自选'],
      description: '汤底可选：麻辣/番茄/菌菇。配料新鲜，支持加宽粉。'
    },
    {
      id: 107,
      name: '东区·日式咖喱屋',
      campus: '东区',
      category: '日料',
      rating: 4.6,
      ratingCount: 740,
      etaMin: 18,
      etaMax: 28,
      distanceKm: 0.9,
      minOrder: 25,
      deliveryFee: 3,
      deliveryFast: false,
      isOpen: true,
      isBusy: true,
      isNew: true,
      isTop: false,
      tags: ['咖喱', '炸鸡', '温泉蛋'],
      description: '浓郁咖喱配现炸鸡排，套餐更划算。'
    },
    {
      id: 108,
      name: '西区·面馆（兰州拉面）',
      campus: '西区',
      category: '面食',
      rating: 4.3,
      ratingCount: 1950,
      etaMin: 16,
      etaMax: 26,
      distanceKm: 1.4,
      minOrder: 14,
      deliveryFee: 2,
      deliveryFast: true,
      isOpen: true,
      isBusy: false,
      isNew: false,
      isTop: false,
      tags: ['拉面', '牛肉', '实惠'],
      description: '手工拉面，汤清味正。推荐：牛肉面、酸辣粉。'
    },
    {
      id: 109,
      name: '南区·韩式拌饭',
      campus: '南区',
      category: '韩餐',
      rating: 4.6,
      ratingCount: 1120,
      etaMin: 17,
      etaMax: 27,
      distanceKm: 0.9,
      minOrder: 18,
      deliveryFee: 2,
      deliveryFast: false,
      isOpen: true,
      isBusy: false,
      isNew: false,
      isTop: false,
      tags: ['泡菜', '拌饭', '微辣'],
      description: '石锅拌饭香脆锅巴，支持加牛肉/鸡肉。'
    },
    {
      id: 110,
      name: '北区·早餐铺（豆浆油条）',
      campus: '北区',
      category: '早餐',
      rating: 4.5,
      ratingCount: 860,
      etaMin: 10,
      etaMax: 18,
      distanceKm: 0.6,
      minOrder: 8,
      deliveryFee: 0,
      deliveryFast: true,
      isOpen: true,
      isBusy: true,
      isNew: false,
      isTop: true,
      tags: ['早餐', '现炸', '热乎'],
      description: '豆浆现磨，油条现炸，早八也能稳稳吃上。'
    }
  ]

  // 复制一份并轻微扰动数据，确保分页更有意义
  const extra = items.map((s, idx) => {
    const bump = ((idx % 3) - 1) * 0.1
    const etaBump = (idx % 4) * 2
    return {
      ...s,
      id: s.id + 1000,
      name: s.name.replace('·', ' · ') + '（分店）',
      rating: Math.max(4.0, Math.min(4.9, Number((s.rating + bump).toFixed(1)))),
      ratingCount: Math.max(80, Math.round(s.ratingCount * 0.28)),
      etaMin: Math.max(8, s.etaMin + etaBump),
      etaMax: Math.max(s.etaMax, s.etaMax + etaBump + 3),
      distanceKm: Number((s.distanceKm + 0.6).toFixed(1)),
      isNew: idx % 2 === 0,
      isTop: idx % 3 === 0
    }
  })

  return [...items, ...extra]
}

const allShops = ref([])

const categoryOptions = computed(() => {
  const set = new Set(['全部'])
  allShops.value.forEach((s) => set.add(s.category || '其他'))
  return Array.from(set)
})

const filteredShops = computed(() => {
  const campus = selectedCampusLabel.value
  const cat = selectedCategory.value
  const q = normalizeText(searchQuery.value)

  return allShops.value
    .filter((s) => {
      if (campus !== '全部校区' && s.campus !== campus) return false
      if (cat !== '全部' && (s.category || '其他') !== cat) return false
      return true
    })
    .sort((a, b) => {
      // 默认：优先营业 + 人气 + 评分 + 距离
      const openScore = Number(Boolean(b.isOpen)) - Number(Boolean(a.isOpen))
      if (openScore !== 0) return openScore
      const topScore = Number(Boolean(b.isTop)) - Number(Boolean(a.isTop))
      if (topScore !== 0) return topScore
      const ratingScore = (b.rating || 0) - (a.rating || 0)
      if (ratingScore !== 0) return ratingScore
      return (a.distanceKm || 0) - (b.distanceKm || 0)
    })
})

const filteredTotal = computed(() => filteredShops.value.length)

const visibleShops = computed(() => {
  const end = page.value * pageSize
  return filteredShops.value.slice(0, end)
})

const noMore = computed(() => visibleShops.value.length >= filteredTotal.value)

function onCampusChange(e) {
  const next = Number(e?.detail?.value)
  campusIndex.value = Number.isFinite(next) ? next : 0
}

function selectCategory(cat) {
  selectedCategory.value = cat
}

function applyAndReset() {
  page.value = 1
  initialLoad()
}

function clearSearch() {
  searchQuery.value = ''
  applyAndReset()
}

function resetAll() {
  campusIndex.value = 0
  selectedCategory.value = '全部'
  searchQuery.value = ''
  page.value = 1
  initialLoad()
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

async function initialLoad() {
  isLoading.value = true
  try {
    const params = { pageNum: 1, pageSize: 50 }
    if (searchQuery.value) params.keyword = searchQuery.value
    const res = await get('/api/shop/list', params)
    const rows = res.rows || res.data || []
    const shops = rows.map(adaptShop)
    // 并行加载每个店铺的招牌菜（前3个商品）
    await Promise.all(shops.map(async (shop) => {
      try {
        const prodRes = await get(`/api/shop/${shop.id}/products`, { pageNum: 1, pageSize: 3 })
        shop.topProducts = (prodRes.rows || []).map(p => ({
          id: p.id, name: p.name, price: p.price, image: p.image
        }))
      } catch (e) { shop.topProducts = [] }
    }))
    allShops.value = shops
  } catch (e) {
    console.error('加载店铺失败', e)
  }
  isLoading.value = false
}

async function refresh() {
  if (isRefreshing.value) return
  isRefreshing.value = true
  page.value = 1
  await initialLoad()
  isRefreshing.value = false
  uni.stopPullDownRefresh()
}

async function loadMore() {
  if (isLoadingMore.value) return
  if (noMore.value) return

  isLoadingMore.value = true
  await sleep(350)
  page.value += 1
  isLoadingMore.value = false
}

watch([campusIndex, selectedCategory], () => {
  page.value = 1
})

watch(searchQuery, () => {
  page.value = 1
})

async function fetchUnreadCount() {
  try {
    const res = await getUnreadCount()
    unreadCount.value = res.count || 0
  } catch (e) {}
}

function goToNotifications() {
  uni.navigateTo({ url: '/pages/notification/index' })
}

let pollTimer = null

onMounted(() => {
  loadCampuses()
  initialLoad()
  fetchUnreadCount()
  setupWebSocket()
  // 每30秒轮询未读数（WebSocket 的保底方案）
  pollTimer = setInterval(fetchUnreadCount, 30000)
})

onShow(() => {
  // 每次回到首页刷新未读数
  fetchUnreadCount()
})

onUnmounted(() => {
  disconnectNotificationWebSocket()
  if (pollTimer) { clearInterval(pollTimer); pollTimer = null }
})

function setupWebSocket() {
  const uid = userStore.userId
  if (uid) {
    connectNotificationWebSocket(uid)
    onNotificationReceived(() => {
      unreadCount.value++
    })
  }
}

onPullDownRefresh(() => {
  refresh()
})

onReachBottom(() => {
  loadMore()
})
</script>

<style scoped>
.page {
  padding: 28rpx 24rpx 40rpx;
}

.hero {
  padding: 30rpx 28rpx 26rpx;
  border-radius: 28rpx;
  background: linear-gradient(135deg, #ff8f3d, #ff6b35);
  color: #fff;
}

.hero-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18rpx;
}

.brand {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.eyebrow {
  font-size: 26rpx;
  font-weight: 800;
  letter-spacing: 0.2rpx;
}

.sub-eyebrow {
  font-size: 22rpx;
  opacity: 0.9;
}

.campus-picker {
  flex-shrink: 0;
}

.campus-pill {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 14rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.18);
  border: 1rpx solid rgba(255, 255, 255, 0.25);
  backdrop-filter: blur(10rpx);
}

.campus-text {
  font-size: 22rpx;
  font-weight: 700;
  color: #fff;
}

.campus-arrow {
  font-size: 22rpx;
  opacity: 0.95;
}

.bell-icon {
  position: relative;
  padding: 12rpx;
  margin-left: 8rpx;
}

.bell-emoji {
  font-size: 36rpx;
}

.bell-badge {
  position: absolute;
  top: 2rpx;
  right: 2rpx;
  min-width: 32rpx;
  height: 32rpx;
  background: #ff3b30;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6rpx;
}

.bell-badge-text {
  font-size: 20rpx;
  color: #fff;
  font-weight: 600;
  line-height: 1;
}

.title {
  display: block;
  margin-top: 18rpx;
  font-size: 40rpx;
  font-weight: 900;
}

.subtitle {
  display: block;
  margin-top: 10rpx;
  font-size: 24rpx;
  line-height: 1.55;
  opacity: 0.95;
}

.search {
  margin-top: 18rpx;
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 16rpx 16rpx;
  border-radius: 20rpx;
  background: rgba(255, 255, 255, 0.85);
  border: 1rpx solid rgba(255, 255, 255, 0.3);
}

.search-icon {
  width: 26rpx;
  height: 26rpx;
  border-radius: 999rpx;
  box-shadow: 0 0 0 6rpx rgba(0, 0, 0, 0.1) inset;
}

.search-input {
  flex: 1;
  min-width: 0;
  color: #333;
  font-size: 26rpx;
}

.search-clear {
  width: 44rpx;
  height: 44rpx;
  border-radius: 999rpx;
  background: rgba(0, 0, 0, 0.18);
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-clear-text {
  color: #fff;
  font-size: 32rpx;
  line-height: 1;
}

.filters {
  margin-top: 18rpx;
}

.category-scroll {
  white-space: nowrap;
}

.category-row {
  display: flex;
  gap: 12rpx;
  padding: 2rpx 2rpx;
}

.chip {
  padding: 12rpx 16rpx;
  border-radius: 999rpx;
  background: #fff;
  border: 1rpx solid rgba(20, 20, 20, 0.06);
}

.chip--active {
  background: rgba(255, 107, 53, 0.12);
  border-color: rgba(255, 107, 53, 0.22);
}

.chip-text {
  font-size: 24rpx;
  font-weight: 700;
  color: rgba(27, 27, 27, 0.78);
}

.chip--active .chip-text {
  color: #ff6b35;
}

.result-bar {
  margin-top: 14rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.result-text {
  color: rgba(27, 27, 27, 0.6);
  font-size: 24rpx;
}

.actions {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.action {
  padding: 10rpx 14rpx;
  border-radius: 999rpx;
  background: #fff4ed;
  border: 1rpx solid rgba(255, 107, 53, 0.18);
}

.action-text {
  color: #ff6b35;
  font-size: 24rpx;
  font-weight: 700;
}

.list {
  margin-top: 18rpx;
}

.cards {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.loading-top {
  margin-bottom: 14rpx;
  padding: 14rpx 16rpx;
  border-radius: 16rpx;
  background: #fff;
  border: 1rpx solid rgba(20, 20, 20, 0.06);
}

.loading-text {
  font-size: 24rpx;
  color: rgba(27, 27, 27, 0.6);
}

.bottom {
  margin-top: 20rpx;
  padding: 18rpx 0;
  text-align: center;
}

.bottom-text {
  font-size: 24rpx;
  color: rgba(27, 27, 27, 0.52);
}

.empty {
  padding: 44rpx 24rpx;
  border-radius: 24rpx;
  background: #fff;
  border: 1rpx solid rgba(20, 20, 20, 0.06);
}

.empty-title {
  display: block;
  font-size: 34rpx;
  font-weight: 900;
  color: rgba(27, 27, 27, 0.86);
}

.empty-desc {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  line-height: 1.6;
  color: rgba(27, 27, 27, 0.58);
}

.empty-button {
  margin-top: 18rpx;
}

.skeleton {
  display: flex;
  flex-direction: column;
  gap: 18rpx;
}

.skeleton-card {
  overflow: hidden;
  border-radius: 28rpx;
  background: #fff;
  border: 1rpx solid rgba(20, 20, 20, 0.06);
}

.skeleton-cover {
  height: 168rpx;
  background: linear-gradient(135deg, rgba(255, 143, 61, 0.32), rgba(255, 107, 53, 0.28));
}

.skeleton-body {
  padding: 22rpx;
}

.skeleton-line {
  height: 20rpx;
  border-radius: 999rpx;
  background: rgba(20, 20, 20, 0.08);
  margin-top: 14rpx;
}

.skeleton-line--lg {
  height: 24rpx;
  width: 66%;
  margin-top: 0;
}

.skeleton-line--sm {
  width: 42%;
}
</style>
