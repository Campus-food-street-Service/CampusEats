<template>
  <view class="page">
    <!-- 地图区域（始终显示，选楼栋时自动定位） -->
    <view class="map-card">
      <view id="amap-container" class="map-box">
        <view v-if="mapLoading" class="map-overlay">加载中...</view>
        <view v-else-if="mapError" class="map-overlay error">{{ mapError }}</view>
      </view>
      <view class="location-bar">
        <text class="location-icon">📍</text>
        <text class="location-text">{{ locationDisplayText }}</text>
      </view>
    </view>

    <!-- 搜索楼栋 -->
    <view class="search-card">
      <view class="search-box">
        <text class="search-icon">🔍</text>
        <input v-model="keyword" class="search-input" placeholder="搜索宿舍楼、教学楼、食堂" @input="onSearch" />
        <text v-if="keyword" class="clear-btn" @click="keyword = ''">×</text>
      </view>
    </view>

    <!-- 搜索结果 / 热门楼栋 -->
    <view class="building-card">
      <view v-if="keyword && filteredBuildings.length > 0" class="building-list">
        <view v-for="b in filteredBuildings" :key="b.id" class="building-item" :class="form.buildingId === b.id ? 'active' : ''" @click="selectBuilding(b)">
          <view class="building-info">
            <text class="building-name">{{ b.name }}</text>
            <text class="building-campus">{{ b.campusName }}</text>
          </view>
          <text class="building-action">{{ form.buildingId === b.id ? '✓ 已选' : '选择' }}</text>
        </view>
      </view>
      <view v-else-if="keyword" class="empty-tip">
        <text>没有匹配结果，试试点击地图直接选位置</text>
      </view>
      <view v-else>
        <view v-if="recentAddresses.length > 0" class="section">
          <text class="section-title">最近使用</text>
          <scroll-view scroll-x class="recent-scroll">
            <view class="recent-row">
              <view v-for="addr in recentAddresses" :key="addr.id" class="recent-chip" @click="useRecentAddress(addr)">
                <text class="recent-name">{{ addr.buildingName || '常用' }}</text>
                <text class="recent-detail">{{ addr.detail }}</text>
              </view>
            </view>
          </scroll-view>
        </view>
        <view class="section">
          <text class="section-title">校内楼栋</text>
          <view class="building-grid">
            <view v-for="b in hotBuildings" :key="b.id" class="grid-chip" :class="form.buildingId === b.id ? 'active' : ''" @click="selectBuilding(b)">
              {{ b.name }}
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 详细信息 -->
    <view class="form-card">
      <view class="field">
        <text class="label">房间号 / 详细位置</text>
        <input v-model="form.detail" class="input" placeholder="如：5楼502 / 校门口左边" maxlength="200" />
      </view>
      <view class="field">
        <text class="label">联系人</text>
        <input v-model="form.contactName" class="input" placeholder="收货人姓名" maxlength="50" />
      </view>
      <view class="field">
        <text class="label">手机号</text>
        <input v-model="form.phone" class="input" type="number" placeholder="收货人手机号" maxlength="11" />
      </view>
      <view class="default-row">
        <text class="default-label">设为默认地址</text>
        <switch :checked="form.isDefault" color="#ff7a1a" @change="form.isDefault = $event.detail.value" />
      </view>
    </view>

    <view class="bottom-bar">
      <button class="save-btn" :disabled="submitting" @click="save">{{ submitting ? '保存中...' : '保存地址' }}</button>
    </view>
  </view>
</template>

<script setup>
import { computed, nextTick, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { appConfig } from '../../config/index.js'
import { get, post, put } from '../../utils/request.js'

const addressId = ref(null)
const keyword = ref('')
const submitting = ref(false)
const mapLoading = ref(true)
const mapReady = ref(false)
const mapError = ref('')
const customLocation = ref('')

const campuses = ref([])
const allBuildings = ref([])
const recentAddresses = ref([])

const form = ref({
  buildingId: null,
  detail: '',
  contactName: '',
  phone: '',
  isDefault: false,
  longitude: '',
  latitude: ''
})

let mapInstance = null
let markerInstance = null
let geocoderInstance = null

const selectedBuilding = computed(() => allBuildings.value.find(b => String(b.id) === String(form.value.buildingId)) || null)
const hotBuildings = computed(() => allBuildings.value.slice(0, 12))
const filteredBuildings = computed(() => {
  const q = keyword.value.trim().toLowerCase()
  if (!q) return []
  return allBuildings.value.filter(b =>
    [b.name, b.campusName].filter(Boolean).some(t => t.toLowerCase().includes(q))
  ).slice(0, 20)
})
const locationDisplayText = computed(() => {
  if (selectedBuilding.value) return `${selectedBuilding.value.campusName || ''} ${selectedBuilding.value.name}`
  if (customLocation.value) return customLocation.value
  if (form.value.latitude && form.value.longitude) return `自定义位置 (${form.value.longitude}, ${form.value.latitude})`
  return '请选择或在地图上点击'
})

onLoad(async (options) => {
  addressId.value = options?.id || null
  // 预填用户信息
  if (!addressId.value) {
    const p = uni.getStorageSync('profile') || {}
    form.value.contactName = p.nickName || uni.getStorageSync('nickName') || ''
    form.value.phone = p.phone || uni.getStorageSync('phone') || ''
  }
  await loadData()
  await nextTick()
  await initMap()
})

async function loadData() {
  try {
    // 加载校区和楼栋
    const campusRes = await tryGet(['/api/shop/campus/list', '/campus/campus/list'], { pageNum: 1, pageSize: 200 })
    campuses.value = normalizeRows(campusRes).map(c => ({ id: c.campusId || c.id, name: c.campusName || c.name })).filter(c => c.id && c.name)

    const buildingRes = await tryGet(['/api/shop/building/list', '/campus/building/list'], { pageNum: 1, pageSize: 200 })
    const campusMap = new Map(campuses.value.map(c => [String(c.id), c.name]))
    allBuildings.value = normalizeRows(buildingRes).map(b => ({
      id: b.buildingId || b.id,
      name: b.buildingName || b.name,
      campusId: b.campusId,
      campusName: campusMap.get(String(b.campusId)) || '',
      latitude: b.latitude,
      longitude: b.longitude
    })).filter(b => b.id && b.name)

    // 加载已有地址（编辑模式 / 最近使用）
    try {
      const addrRes = await get('/api/address/list')
      const addrs = Array.isArray(addrRes?.data) ? addrRes.data : []
      recentAddresses.value = addrs.slice(0, 5)
      if (addressId.value) {
        const existing = addrs.find(a => String(a.id) === String(addressId.value))
        if (existing) {
          form.value.buildingId = existing.buildingId
          form.value.detail = existing.detail || ''
          form.value.contactName = existing.contactName || ''
          form.value.phone = existing.phone || ''
          form.value.isDefault = Boolean(existing.isDefault)
          const building = allBuildings.value.find(b => String(b.id) === String(existing.buildingId))
          if (building) {
            form.value.latitude = building.latitude || ''
            form.value.longitude = building.longitude || ''
          }
        }
      }
    } catch (e) {}
  } catch (e) {
    console.error('加载数据失败', e)
  }
}

function selectBuilding(building) {
  form.value.buildingId = building.id
  form.value.latitude = building.latitude || ''
  form.value.longitude = building.longitude || ''
  keyword.value = ''
  customLocation.value = ''
  panMapTo(building.longitude, building.latitude)
}

function useRecentAddress(addr) {
  form.value.buildingId = addr.buildingId
  form.value.detail = addr.detail || ''
  form.value.contactName = addr.contactName || ''
  form.value.phone = addr.phone || ''
  const building = allBuildings.value.find(b => String(b.id) === String(addr.buildingId))
  if (building) {
    form.value.latitude = building.latitude || ''
    form.value.longitude = building.longitude || ''
    panMapTo(building.longitude, building.latitude)
  }
}

function panMapTo(lng, lat) {
  if (!mapInstance || !lng || !lat) return
  const pos = [Number(lng), Number(lat)]
  mapInstance.setCenter(pos)
  if (markerInstance) markerInstance.setPosition(pos)
}

// === 地图 ===
function loadAmapScript() {
  if (!appConfig.amapJsKey) return Promise.reject(new Error('高德地图 Key 未配置'))
  if (typeof window === 'undefined') return Promise.reject(new Error('非浏览器环境'))
  if (window.AMap) return Promise.resolve(window.AMap)

  if (appConfig.amapSecurityJsCode) {
    window._AMapSecurityConfig = { securityJsCode: appConfig.amapSecurityJsCode }
  }

  return new Promise((resolve, reject) => {
    const existed = document.getElementById('amap-js-api')
    if (existed) {
      if (window.AMap) return resolve(window.AMap)
      existed.addEventListener('load', () => resolve(window.AMap))
      existed.addEventListener('error', () => reject(new Error('地图加载失败')))
      return
    }
    const script = document.createElement('script')
    script.id = 'amap-js-api'
    script.src = `https://webapi.amap.com/maps?v=2.0&key=${appConfig.amapJsKey}&plugin=AMap.Geocoder,AMap.PlaceSearch`
    script.onload = () => resolve(window.AMap)
    script.onerror = () => reject(new Error('地图加载失败'))
    document.head.appendChild(script)
  })
}

async function initMap() {
  mapLoading.value = true
  mapError.value = ''
  try {
    const AMap = await loadAmapScript()
    await nextTick()
    const container = document.getElementById('amap-container')
    if (!container) { mapError.value = '地图容器未就绪'; return }

    const center = [
      Number(form.value.longitude) || 109.445577,
      Number(form.value.latitude) || 24.332787
    ]
    mapInstance = new AMap.Map('amap-container', { zoom: 17, center })
    markerInstance = new AMap.Marker({ position: center, anchor: 'bottom-center' })
    mapInstance.add(markerInstance)
    geocoderInstance = new AMap.Geocoder({ city: '全国' })

    // 点击地图选位置 + 自动匹配最近楼栋 + 逆地理编码
    mapInstance.on('click', (e) => {
      const lng = e.lnglat.lng
      const lat = e.lnglat.lat
      form.value.longitude = lng.toFixed(6)
      form.value.latitude = lat.toFixed(6)
      markerInstance.setPosition([lng, lat])

      // 自动选最近的内置楼栋
      const nearest = findNearestBuilding(lng, lat)
      if (nearest && nearest.distance < 0.3) {
        form.value.buildingId = nearest.building.id
        customLocation.value = ''
      } else {
        form.value.buildingId = null
        // 用 PlaceSearch 搜附近 POI（比逆地理编码更精确）
        resolveLocation(lng, lat)
      }
    })

    // 已有楼栋的标记点
    allBuildings.value.forEach(b => {
      if (!b.longitude || !b.latitude) return
      const label = new AMap.Marker({
        position: [Number(b.longitude), Number(b.latitude)],
        content: `<div style="background:#ff7a1a;color:#fff;padding:2px 6px;border-radius:4px;font-size:11px;white-space:nowrap;">${b.name}</div>`,
        anchor: 'bottom-center',
        zIndex: 10
      })
      label.on('click', () => selectBuilding(b))
      mapInstance.add(label)
    })

    mapReady.value = true
  } catch (err) {
    mapError.value = err.message || '地图初始化失败'
  } finally {
    mapLoading.value = false
  }
}

function findNearestBuilding(lng, lat) {
  let minDist = Infinity
  let nearest = null
  allBuildings.value.forEach(b => {
    if (!b.longitude || !b.latitude) return
    const d = Math.sqrt(Math.pow(Number(b.longitude) - lng, 2) + Math.pow(Number(b.latitude) - lat, 2))
    const km = d * 111
    if (km < minDist) { minDist = km; nearest = b }
  })
  return nearest ? { building: nearest, distance: minDist } : null
}

function resolveLocation(lng, lat) {
  // 优先用 PlaceSearch 搜最近的 POI
  if (window.AMap) {
    const placeSearch = new window.AMap.PlaceSearch({ pageSize: 1, pageIndex: 1 })
    placeSearch.searchNearBy('', [lng, lat], 200, (status, result) => {
      if (status === 'complete' && result.poiList?.pois?.length > 0) {
        const poi = result.poiList.pois[0]
        customLocation.value = poi.name + (poi.address ? ` (${poi.address})` : '')
        return
      }
      // PlaceSearch 没结果，fallback 到逆地理编码
      if (geocoderInstance) {
        geocoderInstance.getAddress([lng, lat], (s, r) => {
          if (s === 'complete' && r.regeocode) {
            const nearPoi = r.regeocode.pois?.[0]?.name
            const addr = r.regeocode.formattedAddress || ''
            customLocation.value = nearPoi || addr.replace(/^广西壮族自治区柳州市/, '') || `${lng.toFixed(4)}, ${lat.toFixed(4)}`
          } else {
            customLocation.value = `${lng.toFixed(4)}, ${lat.toFixed(4)}`
          }
        })
      }
    })
  }
}

function onSearch() {}

// === 保存 ===
async function save() {
  if (!form.value.buildingId && !form.value.latitude) {
    uni.showToast({ title: '请选择位置', icon: 'none' }); return
  }
  if (!form.value.detail.trim()) {
    uni.showToast({ title: '请填写详细地址', icon: 'none' }); return
  }
  if (!form.value.contactName.trim()) {
    uni.showToast({ title: '请填写联系人', icon: 'none' }); return
  }
  if (!/^1[3-9]\d{9}$/.test(form.value.phone)) {
    uni.showToast({ title: '请填写正确手机号', icon: 'none' }); return
  }
  submitting.value = true
  try {
    const payload = {
      buildingId: form.value.buildingId,
      detail: form.value.detail.trim(),
      contactName: form.value.contactName.trim(),
      phone: form.value.phone,
      isDefault: form.value.isDefault
    }
    if (addressId.value) {
      await put(`/api/address/${addressId.value}`, payload)
    } else {
      await post('/api/address', payload)
    }
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 500)
  } catch (e) {
    uni.showToast({ title: e.message || '保存失败', icon: 'none' })
  } finally {
    submitting.value = false
  }
}

// === 工具 ===
async function tryGet(urls, params) {
  for (const url of urls) {
    try { return await get(url, params) } catch (e) {}
  }
  return {}
}
function normalizeRows(res) {
  const data = res?.data ?? res
  if (Array.isArray(data)) return data
  return data?.rows || data?.records || []
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f5f5; padding-bottom: 120rpx; }

.map-card { background: #fff; }
.map-box { width: 100%; height: 350rpx; position: relative; }
.map-overlay { position: absolute; inset: 0; display: flex; align-items: center; justify-content: center; background: #f0f0f0; color: #999; font-size: 26rpx; }
.map-overlay.error { color: #ff4d4f; }
.location-bar { display: flex; align-items: center; gap: 10rpx; padding: 16rpx 24rpx; border-top: 1px solid #f0f0f0; }
.location-icon { font-size: 28rpx; }
.location-text { font-size: 26rpx; color: #333; flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }

.search-card { margin: 16rpx 20rpx 0; background: #fff; border-radius: 16rpx; padding: 16rpx 20rpx; }
.search-box { display: flex; align-items: center; gap: 12rpx; background: #f5f5f5; border-radius: 12rpx; padding: 12rpx 16rpx; }
.search-icon { font-size: 26rpx; }
.search-input { flex: 1; font-size: 26rpx; }
.clear-btn { color: #ccc; font-size: 32rpx; padding: 0 8rpx; }

.building-card { margin: 16rpx 20rpx; background: #fff; border-radius: 16rpx; padding: 20rpx; }
.section { margin-bottom: 20rpx; }
.section:last-child { margin-bottom: 0; }
.section-title { font-size: 26rpx; color: #999; font-weight: 600; display: block; margin-bottom: 12rpx; }

.building-list { max-height: 400rpx; overflow-y: auto; }
.building-item { display: flex; justify-content: space-between; align-items: center; padding: 20rpx 16rpx; border-bottom: 1px solid #f5f5f5; }
.building-item.active { background: #fff8f4; }
.building-info { flex: 1; }
.building-name { font-size: 28rpx; color: #222; font-weight: 600; display: block; }
.building-campus { font-size: 22rpx; color: #999; display: block; margin-top: 4rpx; }
.building-action { font-size: 24rpx; color: #ff7a1a; font-weight: 600; }

.empty-tip { padding: 30rpx 0; text-align: center; color: #999; font-size: 24rpx; }

.recent-scroll { white-space: nowrap; }
.recent-row { display: inline-flex; gap: 12rpx; }
.recent-chip { display: inline-flex; flex-direction: column; background: #f8f8f8; border-radius: 12rpx; padding: 14rpx 18rpx; min-width: 160rpx; }
.recent-name { font-size: 24rpx; font-weight: 600; color: #333; }
.recent-detail { font-size: 20rpx; color: #999; margin-top: 4rpx; }

.building-grid { display: flex; flex-wrap: wrap; gap: 12rpx; }
.grid-chip { padding: 14rpx 20rpx; background: #f5f5f5; border-radius: 12rpx; font-size: 24rpx; color: #333; }
.grid-chip.active { background: #ff7a1a; color: #fff; }

.form-card { margin: 16rpx 20rpx; background: #fff; border-radius: 16rpx; padding: 8rpx 20rpx; }
.field { padding: 16rpx 0; border-bottom: 1px solid #f8f8f8; }
.field:last-child { border-bottom: none; }
.label { font-size: 24rpx; color: #999; display: block; margin-bottom: 8rpx; }
.input { font-size: 28rpx; color: #222; width: 100%; }

.default-row { display: flex; justify-content: space-between; align-items: center; padding: 20rpx 0; }
.default-label { font-size: 28rpx; color: #333; }

.bottom-bar { position: fixed; bottom: 0; left: 0; right: 0; padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom)); background: #fff; box-shadow: 0 -4rpx 16rpx rgba(0,0,0,0.06); }
.save-btn { background: #ff7a1a; color: #fff; border: none; border-radius: 40rpx; height: 80rpx; line-height: 80rpx; font-size: 30rpx; font-weight: 600; }
.save-btn[disabled] { background: #ccc; }
</style>
