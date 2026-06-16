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
      <el-col :xs="24" :lg="14">
        <ChartCard title="订单趋势" :loading="orderTrendLoading" :isEmpty="orderTrendEmpty">
          <EChart :option="orderTrendOption" height="360px" :loading="orderTrendLoading" />
        </ChartCard>
      </el-col>
      <el-col :xs="24" :lg="10">
        <ChartCard title="商品分类销售占比" :loading="salesCategoryLoading" :isEmpty="salesCategoryEmpty">
          <EChart :option="salesCategoryOption" height="360px" :loading="salesCategoryLoading" />
        </ChartCard>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="MerchantDashboard">
import { ref, reactive, computed, onMounted, markRaw } from 'vue'
import {
  Goods, Money, Clock, Tickets
} from '@element-plus/icons-vue'
import ChartCard from '@/components/ECharts/ChartCard.vue'
import EChart from '@/components/ECharts/EChart.vue'
import {
  getOverview,
  getOrderTrend,
  getSalesCategory
} from '@/api/merchant/dashboard'

const trendRange = ref('7')

const overviewLoading = ref(false)
const orderTrendLoading = ref(false)
const salesCategoryLoading = ref(false)

const overview = reactive({
  todayOrders: 0,
  todayRevenue: 0,
  pendingOrders: 0,
  totalProducts: 0
})

const orderTrendData = ref({ dates: [], values: [] })
const salesCategoryData = ref([])

const icons = {
  Goods: markRaw(Goods),
  Money: markRaw(Money),
  Clock: markRaw(Clock),
  Tickets: markRaw(Tickets)
}

const statsCards = computed(() => [
  {
    label: '今日订单',
    value: overview.todayOrders,
    formatted: formatNumber(overview.todayOrders),
    icon: icons.Goods,
    color: 'blue',
    prefix: ''
  },
  {
    label: '今日营收',
    value: overview.todayRevenue,
    formatted: formatAmount(overview.todayRevenue),
    icon: icons.Money,
    color: 'green',
    prefix: '¥'
  },
  {
    label: '待处理订单',
    value: overview.pendingOrders,
    formatted: formatNumber(overview.pendingOrders),
    icon: icons.Clock,
    color: 'orange',
    prefix: ''
  },
  {
    label: '在售商品',
    value: overview.totalProducts,
    formatted: formatNumber(overview.totalProducts),
    icon: icons.Tickets,
    color: 'purple',
    prefix: ''
  }
])

const orderTrendEmpty = computed(() => !orderTrendData.value.dates || orderTrendData.value.dates.length === 0)
const salesCategoryEmpty = computed(() => !salesCategoryData.value || salesCategoryData.value.length === 0)

const orderTrendOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: { type: 'cross' }
  },
  legend: {
    data: ['订单数', '营收'],
    bottom: 0
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '12%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: orderTrendData.value.dates || [],
    axisLabel: { rotate: 30 }
  },
  yAxis: [
    {
      type: 'value',
      name: '订单数',
      minInterval: 1
    },
    {
      type: 'value',
      name: '营收(元)',
      axisLabel: {
        formatter: (val) => '¥' + (val / 100).toFixed(0)
      }
    }
  ],
  series: [
    {
      name: '订单数',
      type: 'line',
      smooth: true,
      data: (orderTrendData.value.orders || []),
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
    },
    {
      name: '营收',
      type: 'bar',
      yAxisIndex: 1,
      data: (orderTrendData.value.revenues || []),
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
      barMaxWidth: 30
    }
  ]
}))

const salesCategoryOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    formatter: '{b}: ¥{c} ({d}%)'
  },
  legend: {
    orient: 'vertical',
    right: 10,
    top: 'center'
  },
  series: [{
    name: '销售额',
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
    data: salesCategoryData.value || [],
    color: ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4', '#ea7ccc']
  }]
}))

function getQueryParams() {
  return { range: trendRange.value }
}

function loadOverview() {
  overviewLoading.value = true
  getOverview().then(res => {
    const data = res.data || {}
    overview.todayOrders = data.todayOrders ?? 0
    overview.todayRevenue = data.todayRevenue ?? 0
    overview.pendingOrders = data.pendingOrders ?? 0
    overview.totalProducts = data.totalProducts ?? 0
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
      orders: data.orders || [],
      revenues: data.revenues || []
    }
    orderTrendLoading.value = false
  }).catch(() => {
    orderTrendLoading.value = false
  })
}

function loadSalesCategory() {
  salesCategoryLoading.value = true
  getSalesCategory(getQueryParams()).then(res => {
    const data = res.data || {}
    salesCategoryData.value = data.list || data.data || []
    salesCategoryLoading.value = false
  }).catch(() => {
    salesCategoryLoading.value = false
  })
}

function handleRangeChange() {
  loadOrderTrend()
  loadSalesCategory()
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
  loadSalesCategory()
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
  &.stat-card-purple { border-left-color: #9b59b6; }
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
