<template>
  <div class="app-container">
    <div class="dashboard-header">
      <h2 class="dashboard-title">数据看板</h2>
      <div class="dashboard-actions">
        <el-radio-group v-model="trendRange" size="small" @change="handleRangeChange">
          <el-radio-button value="7">近7天</el-radio-button>
          <el-radio-button value="15">近15天</el-radio-button>
          <el-radio-button value="30">近30天</el-radio-button>
        </el-radio-group>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          size="small"
          class="ml16"
          @change="handleRangeChange"
        />
      </div>
    </div>

    <el-row :gutter="16" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6" v-for="(stat, idx) in statsCards" :key="idx">
        <el-card shadow="hover" class="stat-card" :class="'stat-card-' + stat.color">
          <div class="stat-card-inner">
            <div class="stat-info">
              <div class="stat-label">{{ stat.label }}</div>
              <div class="stat-value">
                <span v-if="stat.prefix === '¥'" class="stat-prefix">¥</span>
                {{ stat.formatted }}
              </div>
            </div>
            <div class="stat-icon">
              <el-icon :size="36">
                <component :is="stat.icon" />
              </el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="12">
        <ChartCard title="订单趋势" :loading="orderTrendLoading" :isEmpty="orderTrendEmpty">
          <EChart :option="orderTrendOption" height="320px" :loading="orderTrendLoading" />
        </ChartCard>
      </el-col>
      <el-col :xs="24" :lg="12">
        <ChartCard title="营收趋势" :loading="revenueTrendLoading" :isEmpty="revenueTrendEmpty">
          <EChart :option="revenueTrendOption" height="320px" :loading="revenueTrendLoading" />
        </ChartCard>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :xs="24" :lg="12">
        <ChartCard title="订单状态分布" :loading="orderStatusLoading" :isEmpty="orderStatusEmpty">
          <EChart :option="orderStatusOption" height="320px" :loading="orderStatusLoading" />
        </ChartCard>
      </el-col>
      <el-col :xs="24" :lg="12">
        <ChartCard title="商户订单排行" :loading="merchantRankingLoading" :isEmpty="merchantRankingEmpty">
          <EChart :option="merchantRankingOption" height="320px" :loading="merchantRankingLoading" />
        </ChartCard>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="CampusDashboard">
import { ref, reactive, computed, onMounted, markRaw } from 'vue'
import {
  Goods, Money, User, Shop, TrendCharts
} from '@element-plus/icons-vue'
import ChartCard from '@/components/ECharts/ChartCard.vue'
import EChart from '@/components/ECharts/EChart.vue'
import {
  getOverview,
  getOrderTrend,
  getRevenueTrend,
  getOrderStatusDistribution,
  getMerchantRanking
} from '@/api/campus/dashboard'

const trendRange = ref('7')
const dateRange = ref([])

const overviewLoading = ref(false)
const orderTrendLoading = ref(false)
const revenueTrendLoading = ref(false)
const orderStatusLoading = ref(false)
const merchantRankingLoading = ref(false)

const overview = reactive({
  totalOrders: 0,
  todayOrders: 0,
  totalRevenue: 0,
  todayRevenue: 0,
  totalUsers: 0,
  totalMerchants: 0
})

const orderTrendData = ref({ dates: [], values: [] })
const revenueTrendData = ref({ dates: [], values: [] })
const orderStatusData = ref([])
const merchantRankingData = ref([])

const icons = {
  Goods: markRaw(Goods),
  Money: markRaw(Money),
  User: markRaw(User),
  Shop: markRaw(Shop),
  TrendCharts: markRaw(TrendCharts)
}

const statsCards = computed(() => [
  {
    label: '总订单数',
    value: overview.totalOrders,
    formatted: formatNumber(overview.totalOrders),
    icon: icons.Goods,
    color: 'blue',
    prefix: ''
  },
  {
    label: '今日订单',
    value: overview.todayOrders,
    formatted: formatNumber(overview.todayOrders),
    icon: icons.TrendCharts,
    color: 'green',
    prefix: ''
  },
  {
    label: '总营收',
    value: overview.totalRevenue,
    formatted: formatAmount(overview.totalRevenue),
    icon: icons.Money,
    color: 'orange',
    prefix: '¥'
  },
  {
    label: '今日营收',
    value: overview.todayRevenue,
    formatted: formatAmount(overview.todayRevenue),
    icon: icons.Money,
    color: 'red',
    prefix: '¥'
  },
  {
    label: '用户数',
    value: overview.totalUsers,
    formatted: formatNumber(overview.totalUsers),
    icon: icons.User,
    color: 'purple',
    prefix: ''
  },
  {
    label: '商户数',
    value: overview.totalMerchants,
    formatted: formatNumber(overview.totalMerchants),
    icon: icons.Shop,
    color: 'cyan',
    prefix: ''
  }
])

const orderTrendEmpty = computed(() => !orderTrendData.value.dates || orderTrendData.value.dates.length === 0)
const revenueTrendEmpty = computed(() => !revenueTrendData.value.dates || revenueTrendData.value.dates.length === 0)
const orderStatusEmpty = computed(() => !orderStatusData.value || orderStatusData.value.length === 0)
const merchantRankingEmpty = computed(() => !merchantRankingData.value || merchantRankingData.value.length === 0)

const orderTrendOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' }
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: orderTrendData.value.dates || [],
    axisLabel: { rotate: 30 }
  },
  yAxis: {
    type: 'value',
    minInterval: 1
  },
  series: [{
    name: '订单数',
    type: 'line',
    smooth: true,
    data: orderTrendData.value.values || [],
    itemStyle: { color: '#409eff' },
    areaStyle: {
      color: {
        type: 'linear',
        x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [
          { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
        ]
      }
    }
  }]
}))

const revenueTrendOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'shadow' }
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: revenueTrendData.value.dates || [],
    axisLabel: { rotate: 30 }
  },
  yAxis: {
    type: 'value',
    axisLabel: {
      formatter: (val) => '¥' + (val / 100).toFixed(0)
    }
  },
  series: [{
    name: '营收',
    type: 'bar',
    data: revenueTrendData.value.values || [],
    itemStyle: {
      color: {
        type: 'linear',
        x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [
          { offset: 0, color: '#67c23a' },
          { offset: 1, color: '#b3e19d' }
        ]
      }
    },
    barMaxWidth: 40
  }]
}))

const orderStatusOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    formatter: '{b}: {c} ({d}%)'
  },
  legend: {
    orient: 'vertical',
    right: 10,
    top: 'center'
  },
  series: [{
    name: '订单状态',
    type: 'pie',
    radius: ['40%', '70%'],
    center: ['40%', '50%'],
    avoidLabelOverlap: false,
    itemStyle: {
      borderRadius: 4,
      borderColor: '#fff',
      borderWidth: 2
    },
    label: {
      show: false,
      position: 'center'
    },
    emphasis: {
      label: { show: true, fontSize: 16, fontWeight: 'bold' }
    },
    labelLine: { show: false },
    data: orderStatusData.value || [],
    color: ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452']
  }]
}))

const merchantRankingOption = computed(() => {
  const data = merchantRankingData.value || []
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: { type: 'value' },
    yAxis: {
      type: 'category',
      data: data.map(item => item.name) || [],
      inverse: true,
      axisLabel: {
        width: 100,
        overflow: 'truncate'
      }
    },
    series: [{
      name: '订单数',
      type: 'bar',
      data: data.map(item => item.value) || [],
      itemStyle: {
        borderRadius: [0, 4, 4, 0],
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 1, y2: 0,
          colorStops: [
            { offset: 0, color: '#79bbff' },
            { offset: 1, color: '#409eff' }
          ]
        }
      },
      barMaxWidth: 30
    }]
  }
})

function getQueryParams() {
  const params = { range: trendRange.value }
  if (dateRange.value && dateRange.value.length === 2) {
    params.beginDate = dateRange.value[0]
    params.endDate = dateRange.value[1]
  }
  return params
}

function loadOverview() {
  overviewLoading.value = true
  getOverview().then(res => {
    const data = res.data || {}
    overview.totalOrders = data.totalOrders ?? 0
    overview.todayOrders = data.todayOrders ?? 0
    overview.totalRevenue = data.totalRevenue ?? 0
    overview.todayRevenue = data.todayRevenue ?? 0
    overview.totalUsers = data.totalUsers ?? 0
    overview.totalMerchants = data.totalMerchants ?? 0
    overviewLoading.value = false
  }).catch(() => {
    overviewLoading.value = false
  })
}

function loadOrderTrend() {
  orderTrendLoading.value = true
  getOrderTrend(getQueryParams()).then(res => {
    const data = res.data || {}
    orderTrendData.value = {
      dates: data.dates || [],
      values: data.values || []
    }
    orderTrendLoading.value = false
  }).catch(() => {
    orderTrendLoading.value = false
  })
}

function loadRevenueTrend() {
  revenueTrendLoading.value = true
  getRevenueTrend(getQueryParams()).then(res => {
    const data = res.data || {}
    revenueTrendData.value = {
      dates: data.dates || [],
      values: data.values || []
    }
    revenueTrendLoading.value = false
  }).catch(() => {
    revenueTrendLoading.value = false
  })
}

function loadOrderStatus() {
  orderStatusLoading.value = true
  getOrderStatusDistribution(getQueryParams()).then(res => {
    const data = res.data || {}
    orderStatusData.value = data.list || data.data || []
    orderStatusLoading.value = false
  }).catch(() => {
    orderStatusLoading.value = false
  })
}

function loadMerchantRanking() {
  merchantRankingLoading.value = true
  getMerchantRanking(getQueryParams()).then(res => {
    const data = res.data || {}
    merchantRankingData.value = data.list || data.data || []
    merchantRankingLoading.value = false
  }).catch(() => {
    merchantRankingLoading.value = false
  })
}

function handleRangeChange() {
  loadOrderTrend()
  loadRevenueTrend()
  loadOrderStatus()
  loadMerchantRanking()
}

function formatNumber(val) {
  if (val === undefined || val === null) return '0'
  return Number(val).toLocaleString()
}

function formatAmount(val) {
  if (val === undefined || val === null) return '0.00'
  return (val / 100).toFixed(2)
}

onMounted(() => {
  loadOverview()
  loadOrderTrend()
  loadRevenueTrend()
  loadOrderStatus()
  loadMerchantRanking()
})
</script>

<style scoped lang="scss">
.app-container {
  padding: 20px;
}

.dashboard-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 12px;
}

.dashboard-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.dashboard-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.ml16 {
  margin-left: 16px;
}

.stats-row {
  margin-bottom: 16px;
}

.stat-card {
  margin-bottom: 16px;
  border-left: 4px solid #409eff;
  transition: transform 0.2s;

  &:hover {
    transform: translateY(-2px);
  }

  &.stat-card-blue { border-left-color: #409eff; }
  &.stat-card-green { border-left-color: #67c23a; }
  &.stat-card-orange { border-left-color: #e6a23c; }
  &.stat-card-red { border-left-color: #f56c6c; }
  &.stat-card-purple { border-left-color: #9b59b6; }
  &.stat-card-cyan { border-left-color: #00d2d3; }
}

.stat-card-inner {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  white-space: nowrap;
}

.stat-prefix {
  font-size: 16px;
  font-weight: 400;
  color: #e6a23c;
}

.stat-icon {
  color: #c0c4cc;
  flex-shrink: 0;
  margin-left: 16px;
}
</style>
