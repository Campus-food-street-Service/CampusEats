<template>
  <view class="page">
    <view class="shop-hero">
      <view class="back" @click="goBack"><text class="back-text">‹</text></view>
      <view class="favorite-btn" @click="toggleFavorite">
        <text class="heart-icon" :class="{ 'heart-icon--active': favorited }">{{ favorited ? '♥' : '♡' }}</text>
      </view>
      <view class="hero-content">
        <image v-if="shop.logo" class="logo-img" :src="shop.logo" mode="aspectFill" />
        <view v-else class="logo"><text class="logo-text">{{ shop.logoText }}</text></view>
        <view class="shop-info">
          <text class="shop-name">{{ shop.name }}</text>
          <text class="shop-meta">{{ displayRating.toFixed(1) }}分 · 月售{{ shop.sales }} · {{ shop.etaMin }}-{{ shop.etaMax }}分钟</text>
          <text class="shop-fee">起送 ¥{{ shop.minOrder }} · 配送 ¥{{ shop.deliveryFee }} · {{ shop.notice }}</text>
        </view>
      </view>
      <view class="tag-row">
        <view v-for="tag in shop.tags" :key="tag" class="tag"><text class="tag-text">{{ tag }}</text></view>
      </view>
    </view>

    <view class="tabs">
      <view
        v-for="tab in tabList"
        :key="tab.key"
        class="tab"
        :class="activeTab === tab.key ? 'tab--active' : ''"
        @click="activeTab = tab.key"
      >
        <text class="tab-text">{{ tab.label }}</text>
      </view>
    </view>

    <!-- Menu Tab -->
    <view v-if="activeTab === 'menu'" class="menu-area">
      <scroll-view scroll-y class="category-list" :scroll-into-view="categoryIntoView" scroll-with-animation>
        <view
          v-for="category in categories"
          :id="`cat-${category.id}`"
          :key="category.id"
          class="category-item"
          :class="activeCategoryId === category.id ? 'category-item--active' : ''"
          @click="selectCategory(category.id)"
        >
          <text class="category-name">{{ category.name }}</text>
          <view v-if="categoryCount(category.id) > 0" class="category-badge">
            <text class="category-badge-text">{{ categoryCount(category.id) }}</text>
          </view>
        </view>
      </scroll-view>

      <scroll-view
        scroll-y
        class="goods-list"
        :scroll-into-view="goodsIntoView"
        scroll-with-animation
        @scroll="onGoodsScroll"
      >
        <view
          v-for="category in categories"
          :id="`goods-${category.id}`"
          :key="category.id"
          class="goods-section"
        >
          <view class="section-head">
            <text class="section-title">{{ category.name }}</text>
            <text class="section-desc">{{ category.desc }}</text>
          </view>

          <view v-for="product in category.products" :key="product.id" class="goods-card">
            <image v-if="product.image" class="food-thumb-img" :src="product.image" mode="aspectFill" />
            <view v-else class="food-thumb"><text class="food-emoji">🍽️</text></view>
            <view class="food-body">
              <text class="food-name">{{ product.name }}</text>
              <text class="food-desc">{{ product.desc }}</text>
              <text class="food-sales">月售 {{ product.sales }} · 好评 {{ product.likeRate }}%</text>
              <view class="food-bottom">
                <view class="price-box">
                  <text class="price-prefix">¥</text>
                  <text class="price">{{ money(product.price) }}</text>
                  <text v-if="hasSku(product)" class="price-from">起</text>
                </view>

                <view class="actions">
                  <template v-if="hasSku(product)">
                    <button class="sku-button" @click="openSku(product)">
                      选规格
                      <text v-if="productCount(product.id) > 0" class="sku-count">{{ productCount(product.id) }}</text>
                    </button>
                  </template>
                  <template v-else>
                    <view v-if="productCount(product.id) > 0" class="mini-step" @click="subtractProduct(product)">
                      <text class="mini-step-text">−</text>
                    </view>
                    <text v-if="productCount(product.id) > 0" class="mini-qty">{{ productCount(product.id) }}</text>
                    <view class="mini-step mini-step--add" @click="addPlainProduct(product)">
                      <text class="mini-step-text">+</text>
                    </view>
                  </template>
                </view>
              </view>
            </view>
          </view>
        </view>
        <view class="list-space" />
      </scroll-view>
    </view>

    <!-- Review Tab -->
    <view v-if="activeTab === 'review'" class="review-area">
      <!-- Review Summary -->
      <view class="review-summary card">
        <view class="review-score">
          <text class="score-number">{{ avgRating.toFixed(1) }}</text>
          <view class="score-stars">
            <text
              v-for="n in 5"
              :key="n"
              class="score-star"
              :class="n <= Math.round(avgRating) ? 'score-star--active' : ''"
            >★</text>
          </view>
          <text class="score-count">{{ reviewTotal }}条评价</text>
        </view>
      </view>

      <!-- Review List -->
      <view v-if="reviewList.length === 0 && !reviewLoading" class="review-empty card">
        <text class="review-empty-icon">📝</text>
        <text class="review-empty-text">暂无评价，快来第一个评价吧</text>
      </view>

      <view v-else class="review-list">
        <view v-for="review in reviewList" :key="review.id" class="review-item card">
          <view class="review-header">
            <view class="review-avatar">
              <text class="review-avatar-text">{{ (review.nickname || '用').charAt(0) }}</text>
            </view>
            <view class="review-user">
              <text class="review-nickname">{{ review.nickname || '匿名用户' }}</text>
              <view class="review-stars">
                <text
                  v-for="n in 5"
                  :key="n"
                  class="review-star"
                  :class="n <= review.rating ? 'review-star--active' : ''"
                >★</text>
              </view>
            </view>
            <text class="review-time">{{ formatReviewTime(review.createTime) }}</text>
          </view>
          <text v-if="review.content" class="review-content">{{ review.content }}</text>
          <view v-if="parseReviewImages(review.images).length" class="review-images">
            <image
              v-for="(img, imgIdx) in parseReviewImages(review.images)"
              :key="imgIdx"
              :src="img"
              class="review-img"
              mode="aspectFill"
              @click="previewReviewImage(parseReviewImages(review.images), imgIdx)"
            />
          </view>
        </view>
      </view>

      <view v-if="reviewLoading" class="review-loading">
        <text class="review-loading-text">加载中...</text>
      </view>
    </view>

    <!-- Shop Info Tab -->
    <view v-if="activeTab === 'info'" class="shop-info-tab">
      <view class="card info-card">
        <view class="info-row">
          <text class="info-label">店铺名称</text>
          <text class="info-value">{{ shop.name }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">评分</text>
          <text class="info-value">{{ avgRating.toFixed(1) }}分</text>
        </view>
        <view class="info-row">
          <text class="info-label">起送价</text>
          <text class="info-value">¥{{ shop.minOrder }}</text>
        </view>
        <view class="info-row">
          <text class="info-label">配送费</text>
          <text class="info-value">¥{{ shop.deliveryFee }}</text>
        </view>
        <view v-if="shop.notice" class="info-row">
          <text class="info-label">公告</text>
          <text class="info-value">{{ shop.notice }}</text>
        </view>
      </view>
    </view>

    <SkuSelector
      :visible="skuVisible"
      :product="selectedProduct"
      @close="skuVisible = false"
      @confirm="confirmSku"
    />

    <!-- Group Order Submit Bar -->
    <view v-if="groupOrderMode" class="go-bar">
      <view class="go-address" @click="showGoAddressPicker = true">
        <text class="go-address-icon">📍</text>
        <text v-if="goSelectedAddress" class="go-address-text">{{ goSelectedAddress.label }}</text>
        <text v-else class="go-address-placeholder">点击选择你的收货地址</text>
        <text class="go-address-arrow">›</text>
      </view>
      <view class="go-bar-inner">
        <view class="go-bar-left">
          <view class="go-bar-icon" :class="goTotalCount > 0 ? 'go-bar-icon--active' : ''">
            <text class="go-bar-symbol">🛒</text>
            <view v-if="goTotalCount > 0" class="go-bar-badge">
              <text class="go-bar-badge-text">{{ goTotalCount }}</text>
            </view>
          </view>
          <text class="go-bar-count">已选 {{ goTotalCount }} 件</text>
        </view>
        <button class="go-bar-submit" :class="goTotalCount > 0 && goSelectedAddress ? '' : 'go-bar-submit--disabled'" @click="submitGroupOrderItems">
          提交选菜
        </button>
      </view>
    </view>

    <!-- 拼单地址选择弹窗 -->
    <view v-if="showGoAddressPicker" class="go-overlay" @click="showGoAddressPicker = false">
      <view class="go-sheet" @click.stop>
        <view class="go-sheet-head">
          <text class="go-sheet-title">选择收货地址</text>
          <text class="go-sheet-close" @click="showGoAddressPicker = false">✕</text>
        </view>
        <scroll-view class="go-sheet-body" scroll-y>
          <view v-if="goAddressList.length === 0" class="go-sheet-empty"><text>暂无地址，请先新增</text></view>
          <view v-for="addr in goAddressList" :key="addr.id" class="go-addr-item" :class="goSelectedAddress?.id === addr.id ? 'go-addr-item--active' : ''" @click="pickGoAddress(addr)">
            <text class="go-addr-name">{{ addr.contactName }} {{ addr.phone }}</text>
            <text class="go-addr-detail">{{ addr.label }}</text>
          </view>
        </scroll-view>
        <button class="go-sheet-add" @click="showGoAddressPicker = false; uni.navigateTo({url:'/pages/address/edit'})">+ 新增地址</button>
      </view>
    </view>

    <!-- Normal CartBar -->
    <CartBar
      v-if="!groupOrderMode"
      :items="cartItems"
      :subtotal="cartSubtotal"
      :delivery-fee="shop.deliveryFee"
      :min-order="shop.minOrder"
      :total-count="cartTotalCount"
      :expanded="cartExpanded"
      @toggle="toggleCart"
      @checkout="checkout"
      @clear="clearCart"
      @add="addCartItem"
      @subtract="subtractCartItem"
    />
  </view>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import CartBar from '../../components/CartBar.vue'
import SkuSelector from '../../components/SkuSelector.vue'
import { get, post, request } from '../../utils/request.js'
import { useUserStore } from '../../stores/user.js'

const userStore = useUserStore()
const shopId = ref('')
const favorited = ref(false)
const favoriteLoading = ref(false)
const activeCategoryId = ref('all')
const categoryIntoView = ref('cat-all')
const goodsIntoView = ref('goods-all')
const skuVisible = ref(false)
const selectedProduct = ref(null)
const cartExpanded = ref(false)
const cartMap = ref({})

// ─── Group order mode ────────────────────────────────────────────────────────
const groupOrderId = ref(null)
const groupOrderMode = computed(() => !!groupOrderId.value)
const groupOrderSelections = ref({})
const goAddressList = ref([])
const goSelectedAddress = ref(null)
const showGoAddressPicker = ref(false)
const goTotalCount = computed(() =>
  Object.values(groupOrderSelections.value).reduce((sum, item) => sum + item.quantity, 0)
)

// Tab state
const tabList = [
  { key: 'menu', label: '点餐' },
  { key: 'review', label: '评价' },
  { key: 'info', label: '商家' }
]
const activeTab = ref('menu')

// Review state
const reviewList = ref([])
const reviewLoading = ref(false)
const reviewTotal = ref(0)
const avgRating = ref(0)
const displayRating = computed(() => avgRating.value > 0 ? avgRating.value : shop.value.rating)

const shop = ref({ id: '', name: '加载中...', logoText: '', rating: 0, sales: 0, etaMin: 0, etaMax: 0, minOrder: 0, deliveryFee: 0, notice: '', tags: [], categories: [] })
const categories = computed(() => shop.value.categories)
const cartItems = computed(() => Object.values(cartMap.value))
const cartTotalCount = computed(() => cartItems.value.reduce((sum, item) => sum + item.quantity, 0))
const cartSubtotal = computed(() => cartItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0))

onLoad(async (query = {}) => {
  shopId.value = query.id ? String(query.id) : '1'
  groupOrderId.value = query.groupOrderId || null
  console.log('[shop-detail] onLoad query:', JSON.stringify(query), 'groupOrderId:', groupOrderId.value, 'groupOrderMode:', !!groupOrderId.value)
  await loadShopDetail()
  loadReviews()
  await checkFavorite()
  if (groupOrderId.value) {
    await loadGroupOrderExistingItems()
    await loadGoAddresses()
  }
})

async function loadReviews() {
  reviewLoading.value = true
  try {
    const res = await get(`/api/review/shop/${shopId.value}`)
    const data = res?.data ?? res
    const rows = data?.records || data?.rows || data || []
    reviewList.value = Array.isArray(rows) ? rows : []
    reviewTotal.value = data?.total || reviewList.value.length
    if (reviewList.value.length > 0) {
      const sum = reviewList.value.reduce((acc, r) => acc + (r.rating || 0), 0)
      avgRating.value = sum / reviewList.value.length
    }
  } catch (e) {
    console.error('加载评价失败', e)
    reviewList.value = []
  } finally {
    reviewLoading.value = false
  }
}

function parseReviewImages(images) {
  if (!images) return []
  if (Array.isArray(images)) return images
  try {
    const parsed = JSON.parse(images)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

function formatReviewTime(time) {
  if (!time) return ''
  const d = new Date(time)
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const h = String(d.getHours()).padStart(2, '0')
  const min = String(d.getMinutes()).padStart(2, '0')
  return `${m}-${day} ${h}:${min}`
}

function previewReviewImage(urls, idx) {
  uni.previewImage({ urls, current: urls[idx] || idx })
}

async function loadShopDetail() {
  try {
    const shopRes = await get(`/api/shop/${shopId.value}`)
    const shopData = shopRes.data || shopRes
    const prodRes = await get(`/api/shop/${shopId.value}/products`, { pageNum: 1, pageSize: 100 })
    const products = (prodRes.rows || []).map(p => ({
      id: p.id,
      name: p.name,
      desc: p.description || '',
      emoji: '🍽️',
      price: p.price,
      sales: p.monthlySales || 0,
      image: p.image,
      menuGroupId: p.menuGroupId,
      skus: null
    }))

    // 按 menuGroup 分类
    const groupMap = new Map()
    groupMap.set('all', { id: 'all', name: '全部', desc: '', products: [] })
    products.forEach(p => {
      const gid = p.menuGroupId || 'other'
      if (!groupMap.has(gid)) {
        groupMap.set(gid, { id: gid, name: '分类' + gid, desc: '', products: [] })
      }
      groupMap.get(gid).products.push(p)
      groupMap.get('all').products.push(p)
    })

    // 尝试加载分组名称
    try {
      const groupRes = await get('/campus/menu-group/list', { shopId: shopId.value, pageSize: 50 })
      const groups = groupRes.rows || []
      groups.forEach(g => {
        if (groupMap.has(g.id)) {
          groupMap.get(g.id).name = g.name
        }
      })
    } catch (e) { /* 分组加载失败不影响 */ }

    const cats = Array.from(groupMap.values()).filter(c => c.products.length > 0)

    shop.value = {
      id: shopData.id,
      name: shopData.name || '未知店铺',
      logo: shopData.logo || '',
      logoText: (shopData.name || '店')[0],
      minOrder: shopData.minOrder || 0,
      deliveryFee: shopData.deliveryFee || 0,
      rating: shopData.avgRating || 5.0,
      sales: shopData.reviewCount || 0,
      etaMin: parseInt(shopData.deliveryTime?.split('-')?.[0]) || 20,
      etaMax: parseInt(shopData.deliveryTime?.split('-')?.[1]) || 30,
      notice: shopData.announcement || '',
      tags: [],
      categories: cats
    }
    activeCategoryId.value = cats[0]?.id || 'all'

    // 加载后端购物车中该店铺的已选商品
    await loadExistingCart()
  } catch (e) {
    console.error('加载店铺详情失败', e)
  }
}

async function loadExistingCart() {
  if (groupOrderMode.value) return
  try {
    const token = uni.getStorageSync('token')
    if (!token) return
    const res = await get('/api/cart')
    const data = res?.data ?? res
    const payload = data?.data ?? data
    if (!payload?.shops) return
    const shopData = payload.shops.find(s => String(s.shopId) === String(shopId.value))
    if (!shopData?.items) return
    const newMap = {}
    shopData.items.forEach(item => {
      const key = item.skuId ? `${item.productId}_${item.skuId}` : `${item.productId}`
      newMap[key] = {
        productId: item.productId,
        skuId: item.skuId || null,
        quantity: item.quantity,
        price: Number(item.currentPrice ?? item.price) || 0,
        specText: item.skuName || '',
        cartItemId: item.id
      }
    })
    cartMap.value = newMap
  } catch (e) { /* 购物车加载失败不影响 */ }
}

watch(cartTotalCount, (count) => {
  userStore.setCartCount(count)
})

function selectCategory(categoryId) {
  activeCategoryId.value = categoryId
  categoryIntoView.value = `cat-${categoryId}`
  goodsIntoView.value = `goods-${categoryId}`
}

function onGoodsScroll(event) {
  const index = Math.max(0, Math.min(categories.value.length - 1, Math.floor((event.detail.scrollTop || 0) / 520)))
  const next = categories.value[index]
  if (next && next.id !== activeCategoryId.value) {
    activeCategoryId.value = next.id
    categoryIntoView.value = `cat-${next.id}`
  }
}

function hasSku(product) {
  return Boolean(product.specGroups && product.specGroups.length)
}

function openSku(product) {
  selectedProduct.value = product
  skuVisible.value = true
}

function confirmSku(payload) {
  addProductWithSku(payload.product, payload.sku, payload.specs)
  skuVisible.value = false
}

async function addPlainProduct(product) {
  // 懒加载SKU
  if (!product.skus) {
    try {
      const skuRes = await get(`/api/shop/product/${product.id}/skus`)
      const skuList = (skuRes.data || []).map(s => ({
        id: s.id,
        price: s.price,
        stock: s.stock,
        specs: typeof s.specValues === 'string' ? JSON.parse(s.specValues) : (s.specValues || {})
      }))
      product.skus = skuList.length > 0 ? skuList : []
    } catch (e) {
      product.skus = []
    }
  }

  if (product.skus.length > 1) {
    // 从skus构造specGroups给SkuSelector用
    const groupMap = {}
    product.skus.forEach(s => {
      Object.entries(s.specs || {}).forEach(([k, v]) => {
        if (!groupMap[k]) groupMap[k] = new Set()
        groupMap[k].add(v)
      })
    })
    product.specGroups = Object.entries(groupMap).map(([name, opts]) => ({
      name,
      options: Array.from(opts)
    }))
    selectedProduct.value = product
    skuVisible.value = true
    return
  }
  const sku = product.skus[0] || { id: null, price: product.price, specs: {} }
  addProductWithSku(product, sku, sku.specs || {})
}

async function addProductWithSku(product, sku, specs) {
  const specText = Object.values(specs || {}).filter(Boolean).join(' / ')
  const key = `${product.id}:${sku.id || ''}`

  // Group order mode: local selection only, no cart API
  if (groupOrderMode.value) {
    const current = groupOrderSelections.value[key]
    groupOrderSelections.value = {
      ...groupOrderSelections.value,
      [key]: current
        ? { ...current, quantity: current.quantity + 1 }
        : {
            productId: product.id,
            skuId: sku.id || null,
            quantity: 1,
            name: product.name,
            price: Number(sku.price ?? product.price),
            specText
          }
    }
    return
  }

  const current = cartMap.value[key]

  // 调后端加购
  try {
    await post('/api/cart', { productId: product.id, skuId: sku.id || null, quantity: 1 })
  } catch (e) {
    uni.showToast({ title: e.message || '加购失败', icon: 'none' })
    return
  }

  cartMap.value = {
    ...cartMap.value,
    [key]: current
      ? { ...current, quantity: current.quantity + 1 }
      : {
          key,
          shopId: shop.value.id,
          productId: product.id,
          skuId: sku.id,
          name: product.name,
          specText,
          price: Number(sku.price ?? product.price),
          quantity: 1
        }
  }
}

function addCartItem(item) {
  cartMap.value = {
    ...cartMap.value,
    [item.key]: { ...item, quantity: item.quantity + 1 }
  }
  syncCart()
}

async function subtractCartItem(item) {
  const next = { ...cartMap.value }
  const current = next[item.key]
  if (!current) return

  try {
    if (current.cartItemId) {
      if (current.quantity <= 1) {
        await request({ url: `/api/cart/${current.cartItemId}`, method: 'DELETE' })
      } else {
        await request({ url: `/api/cart/${current.cartItemId}`, method: 'PUT', data: { quantity: current.quantity - 1 } })
      }
    }
  } catch (e) { /* 静默 */ }

  if (current.quantity <= 1) {
    delete next[item.key]
  } else {
    next[item.key] = { ...current, quantity: current.quantity - 1 }
  }
  cartMap.value = next
  if (cartItems.value.length === 0) cartExpanded.value = false
}

function subtractProduct(product) {
  if (groupOrderMode.value) {
    const key = Object.keys(groupOrderSelections.value).find(
      k => Number(groupOrderSelections.value[k].productId) === Number(product.id)
    )
    if (key) {
      const current = groupOrderSelections.value[key]
      if (current.quantity <= 1) {
        const next = { ...groupOrderSelections.value }
        delete next[key]
        groupOrderSelections.value = next
      } else {
        groupOrderSelections.value = {
          ...groupOrderSelections.value,
          [key]: { ...current, quantity: current.quantity - 1 }
        }
      }
    }
    return
  }
  const target = cartItems.value.find((item) => item.productId === product.id)
  if (target) subtractCartItem(target)
}

function clearCart() {
  cartMap.value = {}
  cartExpanded.value = false
  syncCart()
}

function toggleCart() {
  if (cartTotalCount.value <= 0) return
  cartExpanded.value = !cartExpanded.value
}

async function checkout() {
  if (cartTotalCount.value <= 0) {
    uni.showToast({ title: '请先选择商品', icon: 'none' })
    return
  }
  if (cartSubtotal.value < shop.value.minOrder) {
    uni.showToast({ title: `还差¥${money(shop.value.minOrder - cartSubtotal.value)}起送`, icon: 'none' })
    return
  }
  // 检查登录
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.setStorageSync('pendingRedirect', `/pages/shop/detail?id=${shopId.value}`)
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  // 同步到后端购物车
  try {
    console.log('[checkout] 开始同步购物车, items:', cartItems.value.length)
    await request({ url: '/api/cart/clear', method: 'DELETE' })
    console.log('[checkout] 清空完成')
    for (const item of cartItems.value) {
      console.log('[checkout] 加购:', item.productId, item.skuId, item.quantity)
      await post('/api/cart', {
        productId: item.productId,
        skuId: item.skuId || null,
        quantity: item.quantity
      })
    }
    console.log('[checkout] 同步完成, 跳转结算页')
  } catch (e) {
    console.error('[checkout] 同步失败:', e)
    uni.showToast({ title: '同步购物车失败: ' + (e.message || ''), icon: 'none' })
    return
  }
  uni.navigateTo({
    url: '/pages/order/checkout',
    success: () => console.log('[checkout] navigateTo success'),
    fail: (err) => {
      console.error('[checkout] navigateTo fail:', err)
      uni.showToast({ title: '跳转失败: ' + (err.errMsg || ''), icon: 'none' })
    }
  })
}

function productCount(productId) {
  if (groupOrderMode.value) {
    return Object.values(groupOrderSelections.value)
      .filter(item => Number(item.productId) === Number(productId))
      .reduce((sum, item) => sum + item.quantity, 0)
  }
  return cartItems.value.filter((item) => item.productId === productId).reduce((sum, item) => sum + item.quantity, 0)
}

function categoryCount(categoryId) {
  const prods = categories.value.find((category) => category.id === categoryId)?.products || []
  const ids = prods.map((product) => product.id)
  if (groupOrderMode.value) {
    return Object.values(groupOrderSelections.value)
      .filter(item => ids.includes(Number(item.productId)))
      .reduce((sum, item) => sum + item.quantity, 0)
  }
  return cartItems.value.filter((item) => ids.includes(item.productId)).reduce((sum, item) => sum + item.quantity, 0)
}

// 不再用 syncCart 全量同步，改为单品操作直接调后端
function syncCart() {}

// ─── Group order functions ────────────────────────────────────────────────────

async function loadGroupOrderExistingItems() {
  try {
    const res = await get(`/api/groupOrder/${groupOrderId.value}`)
    const data = res.data || res
    const myId = userStore.userId || data.currentUserId
    const myMember = (data.members || []).find(m => Number(m.userId) === Number(myId))
    if (myMember && myMember.items && myMember.items.length) {
      const next = {}
      myMember.items.forEach(item => {
        const key = item.skuId ? `${item.productId}:${item.skuId}` : `${item.productId}:`
        next[key] = {
          productId: item.productId,
          skuId: item.skuId || null,
          quantity: item.quantity,
          name: item.productName,
          price: Number(item.unitPrice || 0),
          specText: item.specCombination || ''
        }
      })
      groupOrderSelections.value = next
    }
  } catch (e) { /* ignore */ }
}

async function loadGoAddresses() {
  try {
    const res = await get('/api/address/list')
    const list = Array.isArray(res?.data) ? res.data : []
    goAddressList.value = list.map(a => ({
      id: a.id,
      contactName: a.contactName || '',
      phone: a.phone || '',
      label: [a.campusName, a.buildingName, a.detail].filter(Boolean).join(' '),
      isDefault: a.isDefault
    }))
    const def = goAddressList.value.find(a => a.isDefault) || goAddressList.value[0]
    if (def) goSelectedAddress.value = def
  } catch (e) {}
}

function pickGoAddress(addr) {
  goSelectedAddress.value = addr
  showGoAddressPicker.value = false
}

async function submitGroupOrderItems() {
  if (!goSelectedAddress.value) {
    uni.showToast({ title: '请选择收货地址', icon: 'none' })
    showGoAddressPicker.value = true
    return
  }
  const items = Object.values(groupOrderSelections.value)
    .filter(item => item.quantity > 0)
    .map(item => ({
      productId: Number(item.productId),
      skuId: item.skuId ? Number(item.skuId) : null,
      quantity: item.quantity
    }))
  if (!items.length) {
    uni.showToast({ title: '请至少选择一份菜品', icon: 'none' })
    return
  }
  try {
    await post(`/api/groupOrder/${groupOrderId.value}/items`, { items, addressId: goSelectedAddress.value.id })
    uni.showToast({ title: '选菜成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 600)
  } catch (e) {
    uni.showToast({ title: e.message || '提交失败', icon: 'none' })
  }
}

async function checkFavorite() {
  const token = uni.getStorageSync('token')
  if (!token) return
  try {
    const res = await get(`/api/favorites/check/${shopId.value}`)
    favorited.value = res?.favorited === true
  } catch (e) {
    // 静默处理
  }
}

async function toggleFavorite() {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.setStorageSync('pendingRedirect', `/pages/shop/detail?id=${shopId.value}`)
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  if (favoriteLoading.value) return
  favoriteLoading.value = true
  try {
    const res = await post(`/api/favorites/toggle/${shopId.value}`)
    favorited.value = res?.favorited === true
    uni.showToast({
      title: favorited.value ? '已收藏' : '已取消收藏',
      icon: 'none'
    })
  } catch (e) {
    uni.showToast({ title: e.message || '操作失败', icon: 'none' })
  } finally {
    favoriteLoading.value = false
  }
}

function goBack() {
  uni.navigateBack({
    fail() {
      uni.switchTab({ url: '/pages/home/index' })
    }
  })
}

function money(value) {
  return Number(value || 0).toFixed(2)
}

function createShopDetail(id) {
  const variants = {
    102: ['北区·牛肉饭专门店', '牛', 15, 3],
    103: ['东区·轻食沙拉 LAB', '🥗', 20, 0],
    105: ['南区·鲜榨果茶', '🍹', 12, 1],
    106: ['北区·麻辣烫研究所', '🍲', 18, 2]
  }
  const [name, logoText, minOrder, deliveryFee] = variants[id] || ['南区食堂·家常小炒', '炒', 12, 2]

  return {
    id,
    name,
    logoText,
    minOrder,
    deliveryFee,
    rating: 4.7,
    sales: 3210,
    etaMin: 18,
    etaMax: 28,
    notice: '米饭免费续，餐具按需提供',
    tags: ['满25减3', '校内闪送', '热销好店'],
    categories: createCategories()
  }
}

function createCategories() {
  return [
    {
      id: 'hot',
      name: '热销',
      desc: '同学们都爱点',
      products: [
        skuProduct(1001, '鱼香肉丝盖饭', '酸甜微辣，下饭首选', '🍱', 16.8, 286),
        plainProduct(1002, '番茄炒蛋盖饭', '经典家常味，现炒出锅', '🍅', 13.8, 241)
      ]
    },
    {
      id: 'set',
      name: '套餐',
      desc: '主食饮品一次配齐',
      products: [
        skuProduct(2001, '招牌双拼套餐', '两种主菜 + 米饭 + 小菜', '🍛', 22.8, 198),
        plainProduct(2002, '鸡腿饭套餐', '卤鸡腿配时蔬和例汤', '🍗', 19.8, 176)
      ]
    },
    {
      id: 'drink',
      name: '饮品',
      desc: '解腻搭子',
      products: [
        skuProduct(3001, '手打柠檬茶', '清爽少糖可选冰度', '🍋', 8.8, 156),
        plainProduct(3002, '冰镇酸梅汤', '酸甜解腻', '🥤', 6.8, 132)
      ]
    },
    {
      id: 'side',
      name: '小吃',
      desc: '加点更满足',
      products: [
        plainProduct(4001, '黄金炸薯条', '外酥里糯', '🍟', 9.9, 118),
        skuProduct(4002, '烤肠拼盘', '原味/黑椒可组合', '🌭', 7.8, 95)
      ]
    }
  ]
}

function plainProduct(id, name, desc, emoji, price, sales) {
  return { id, name, desc, emoji, price, sales, likeRate: 96, stock: 99 }
}

function skuProduct(id, name, desc, emoji, price, sales) {
  const specGroups = [
    { name: '份量', options: ['标准', '加量'] },
    { name: '口味', options: ['微辣', '中辣', '不辣'] }
  ]
  const skus = []
  specGroups[0].options.forEach((size, sizeIndex) => {
    specGroups[1].options.forEach((taste, tasteIndex) => {
      skus.push({
        id: `${id}-${size}-${taste}`,
        specs: { 份量: size, 口味: taste },
        price: Number((price + sizeIndex * 3 + tasteIndex * 0.5).toFixed(2)),
        stock: 20 + sizeIndex * 8 + tasteIndex * 3
      })
    })
  })
  return { id, name, desc, emoji, price, sales, likeRate: 97, stock: 88, specGroups, skus }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: #f7f7f7;
  padding-bottom: 150rpx;
}

.shop-hero {
  position: relative;
  padding: 24rpx 28rpx 26rpx;
  color: #fff;
  background: linear-gradient(135deg, #ff8f3d, #ff6b35);
}

.back {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  text-align: center;
  line-height: 48rpx;
}

.back-text {
  color: #fff;
  font-size: 56rpx;
}

.favorite-btn {
  position: absolute;
  top: 24rpx;
  right: 28rpx;
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}

.heart-icon {
  color: #fff;
  font-size: 32rpx;
  transition: transform 0.2s;
}

.heart-icon--active {
  color: #ffeb3b;
}

.hero-content {
  display: flex;
  align-items: center;
  gap: 22rpx;
  margin-top: 26rpx;
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 128rpx;
  height: 128rpx;
  border-radius: 28rpx;
  background: rgba(255, 255, 255, 0.22);
  border: 1rpx solid rgba(255, 255, 255, 0.26);
}

.logo-text {
  color: #fff;
  font-size: 46rpx;
  font-weight: 900;
}

.shop-info {
  flex: 1;
  min-width: 0;
}

.shop-name {
  display: block;
  font-size: 40rpx;
  font-weight: 900;
}

.shop-meta,
.shop-fee {
  display: block;
  margin-top: 10rpx;
  color: rgba(255, 255, 255, 0.9);
  font-size: 24rpx;
}

.tag-row {
  display: flex;
  gap: 12rpx;
  margin-top: 22rpx;
}

.tag {
  padding: 8rpx 14rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.18);
}

.tag-text {
  color: #fff;
  font-size: 22rpx;
  font-weight: 700;
}

.tabs {
  display: flex;
  align-items: center;
  height: 92rpx;
  background: #fff;
  border-bottom: 1rpx solid #f0f0f0;
}

.tab {
  flex: 1;
  text-align: center;
}

.tab-text {
  color: #777;
  font-size: 28rpx;
  font-weight: 700;
}

.tab--active .tab-text {
  color: #ff6b35;
}

.menu-area {
  display: flex;
  height: calc(100vh - 380rpx);
  min-height: 720rpx;
}

.category-list {
  width: 176rpx;
  background: #f1f1f1;
}

.category-item {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 104rpx;
  padding: 12rpx 14rpx;
  box-sizing: border-box;
}

.category-item--active {
  background: #fff;
}

.category-item--active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 28rpx;
  bottom: 28rpx;
  width: 8rpx;
  border-radius: 999rpx;
  background: #ff6b35;
}

.category-name {
  color: #444;
  font-size: 25rpx;
  font-weight: 700;
  text-align: center;
}

.category-badge {
  position: absolute;
  right: 12rpx;
  top: 14rpx;
  min-width: 30rpx;
  height: 30rpx;
  padding: 0 7rpx;
  border-radius: 999rpx;
  background: #ff3b30;
  text-align: center;
  line-height: 30rpx;
}

.category-badge-text {
  color: #fff;
  font-size: 18rpx;
  font-weight: 800;
}

.goods-list {
  flex: 1;
  min-width: 0;
  background: #fff;
}

.goods-section {
  padding: 24rpx 24rpx 4rpx;
}

.section-head {
  margin-bottom: 18rpx;
}

.section-title {
  color: #222;
  font-size: 32rpx;
  font-weight: 900;
}

.section-desc {
  margin-left: 12rpx;
  color: #999;
  font-size: 22rpx;
}

.goods-card {
  display: flex;
  gap: 20rpx;
  padding: 22rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.food-thumb-img {
  width: 150rpx;
  height: 150rpx;
  border-radius: 24rpx;
  flex-shrink: 0;
}

.food-thumb {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 150rpx;
  height: 150rpx;
  border-radius: 24rpx;
  background: linear-gradient(135deg, #fff8f4, #ffe6d8);
  flex-shrink: 0;
}

.food-emoji {
  font-size: 66rpx;
}

.logo-img {
  width: 128rpx;
  height: 128rpx;
  border-radius: 28rpx;
  flex-shrink: 0;
}

.food-body {
  flex: 1;
  min-width: 0;
}

.food-name {
  display: block;
  color: #222;
  font-size: 30rpx;
  font-weight: 900;
}

.food-desc,
.food-sales {
  display: block;
  margin-top: 8rpx;
  color: #999;
  font-size: 22rpx;
}

.food-bottom {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 18rpx;
  margin-top: 12rpx;
}

.price-prefix,
.price,
.price-from {
  color: #ff6b35;
  font-weight: 900;
}

.price-prefix {
  font-size: 22rpx;
}

.price {
  font-size: 34rpx;
}

.price-from {
  margin-left: 4rpx;
  font-size: 20rpx;
}

.actions {
  display: flex;
  align-items: center;
  gap: 14rpx;
}

.sku-button {
  position: relative;
  height: 58rpx;
  min-width: 136rpx;
  border-radius: 999rpx;
  background: #ff6b35;
  color: #fff;
  font-size: 24rpx;
  font-weight: 800;
  line-height: 58rpx;
  overflow: visible;
  margin-top: 16rpx;
}

.sku-count {
  position: absolute;
  right: -8rpx;
  top: -16rpx;
  z-index: 5;
  min-width: 30rpx;
  height: 30rpx;
  padding: 0 7rpx;
  border-radius: 999rpx;
  background: #ff3b30;
  color: #fff;
  font-size: 18rpx;
  line-height: 30rpx;
}

.mini-step {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  border: 2rpx solid #ff6b35;
  text-align: center;
  line-height: 44rpx;
}

.mini-step--add {
  background: #ff6b35;
}

.mini-step-text {
  color: #ff6b35;
  font-size: 30rpx;
  font-weight: 900;
}

.mini-step--add .mini-step-text {
  color: #fff;
}

.mini-qty {
  min-width: 26rpx;
  color: #222;
  text-align: center;
  font-size: 28rpx;
  font-weight: 800;
}

.list-space {
  height: 170rpx;
}

/* ── Review Tab ──────────────────────────────── */
.review-area {
  padding: 20rpx 24rpx;
}

.review-summary {
  padding: 28rpx;
  margin-bottom: 20rpx;
}

.review-score {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.score-number {
  font-size: 56rpx;
  font-weight: 900;
  color: #ff6b35;
}

.score-stars {
  display: flex;
  gap: 4rpx;
}

.score-star {
  font-size: 32rpx;
  color: #ddd;
}

.score-star--active {
  color: #ffaa00;
}

.score-count {
  font-size: 24rpx;
  color: #999;
}

.review-empty {
  padding: 80rpx 32rpx;
  text-align: center;
}

.review-empty-icon {
  font-size: 64rpx;
  display: block;
  margin-bottom: 16rpx;
}

.review-empty-text {
  font-size: 26rpx;
  color: #999;
}

.review-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.review-item {
  padding: 24rpx;
  margin-bottom: 0;
}

.review-header {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.review-avatar {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #ffe0cc, #ffcc99);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.review-avatar-text {
  font-size: 26rpx;
  font-weight: 700;
  color: #ff7a1a;
}

.review-user {
  flex: 1;
  min-width: 0;
}

.review-nickname {
  display: block;
  font-size: 26rpx;
  font-weight: 600;
  color: #333;
}

.review-stars {
  display: flex;
  gap: 2rpx;
}

.review-star {
  font-size: 22rpx;
  color: #ddd;
}

.review-star--active {
  color: #ffaa00;
}

.review-time {
  font-size: 20rpx;
  color: #bbb;
  flex-shrink: 0;
}

.review-content {
  display: block;
  margin-top: 14rpx;
  font-size: 26rpx;
  color: #333;
  line-height: 1.6;
}

.review-images {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
  margin-top: 14rpx;
}

.review-img {
  width: 160rpx;
  height: 160rpx;
  border-radius: 12rpx;
}

.review-loading {
  padding: 40rpx;
  text-align: center;
}

.review-loading-text {
  font-size: 26rpx;
  color: #999;
}

/* ── Shop Info Tab ───────────────────────────── */
.shop-info-tab {
  padding: 20rpx 24rpx;
}

.info-card {
  padding: 28rpx;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 26rpx;
  color: #999;
  flex-shrink: 0;
}

.info-value {
  font-size: 26rpx;
  color: #333;
  text-align: right;
}

/* ── Group Order Bar ────────────────────────────── */
.go-address { display: flex; align-items: center; gap: 10rpx; padding: 12rpx 24rpx; background: #fff8f4; border-bottom: 1px solid #f0f0f0; }
.go-address-icon { font-size: 24rpx; }
.go-address-text { flex: 1; font-size: 24rpx; color: #333; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.go-address-placeholder { flex: 1; font-size: 24rpx; color: #ccc; }
.go-address-arrow { font-size: 28rpx; color: #ccc; }
.go-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.5); z-index: 200; display: flex; align-items: flex-end; }
.go-sheet { background: #fff; border-radius: 24rpx 24rpx 0 0; width: 100%; max-height: 60vh; }
.go-sheet-head { display: flex; justify-content: space-between; align-items: center; padding: 24rpx; border-bottom: 1px solid #f0f0f0; }
.go-sheet-title { font-size: 30rpx; font-weight: 700; }
.go-sheet-close { font-size: 32rpx; color: #999; }
.go-sheet-body { max-height: 40vh; overflow-y: auto; padding: 0 24rpx; }
.go-sheet-empty { text-align: center; padding: 40rpx; color: #999; }
.go-addr-item { padding: 20rpx 0; border-bottom: 1px solid #f5f5f5; }
.go-addr-item--active { background: #fff8f4; }
.go-addr-name { font-size: 28rpx; font-weight: 600; display: block; }
.go-addr-detail { font-size: 24rpx; color: #666; display: block; margin-top: 4rpx; }
.go-sheet-add { margin: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom)); background: #fff4ed; color: #ff7a1a; border: none; border-radius: 12rpx; font-size: 28rpx; }

.go-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 20;
  padding: 0 20rpx calc(18rpx + env(safe-area-inset-bottom));
  background: transparent;
}

.go-bar-inner {
  display: flex;
  align-items: center;
  gap: 18rpx;
  padding: 14rpx 14rpx 14rpx 22rpx;
  border-radius: 999rpx;
  background: #252525;
  box-shadow: 0 16rpx 44rpx rgba(0, 0, 0, 0.22);
}

.go-bar-left {
  display: flex;
  align-items: center;
  gap: 14rpx;
  flex: 1;
  min-width: 0;
}

.go-bar-icon {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: #3a3a3a;
}

.go-bar-icon--active {
  background: linear-gradient(135deg, #ff8f3d, #ff6b35);
}

.go-bar-symbol {
  font-size: 36rpx;
}

.go-bar-badge {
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

.go-bar-badge-text {
  color: #fff;
  font-size: 20rpx;
  font-weight: 800;
}

.go-bar-count {
  color: rgba(255, 255, 255, 0.9);
  font-size: 28rpx;
  font-weight: 700;
}

.go-bar-submit {
  min-width: 190rpx;
  height: 76rpx;
  border-radius: 999rpx;
  background: #ff6b35;
  color: #fff;
  font-size: 28rpx;
  font-weight: 900;
  line-height: 76rpx;
}

.go-bar-submit--disabled {
  background: #777;
}
</style>
