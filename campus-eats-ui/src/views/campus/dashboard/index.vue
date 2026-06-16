<template>
  <div class="app-container dashboard-container">
    <el-row :gutter="16" class="stat-cards">
      <el-col :xs="12" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-card-body">
            <div class="stat-info">
              <div class="stat-label">今日订单</div>
              <div class="stat-value">{{ stats.todayOrders }}</div>
            </div>
            <div class="stat-icon" style="background-color: #409eff;">
              <el-icon :size="28"><List /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-card-body">
            <div class="stat-info">
              <div class="stat-label">今日收入</div>
              <div class="stat-value">¥{{ stats.todayRevenue }}</div>
            </div>
            <div class="stat-icon" style="background-color: #67c23a;">
              <el-icon :size="28"><Wallet /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-card-body">
            <div class="stat-info">
              <div class="stat-label">总用户数</div>
              <div class="stat-value">{{ stats.totalUsers }}</div>
            </div>
            <div class="stat-icon" style="background-color: #e6a23c;">
              <el-icon :size="28"><User /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-card-body">
            <div class="stat-info">
              <div class="stat-label">总店铺数</div>
              <div class="stat-value">{{ stats.totalShops }}</div>
            </div>
            <div class="stat-icon" style="background-color: #f56c6c;">
              <el-icon :size="28"><Shop /></el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :sm="24" :md="16">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">近7日订单趋势</span>
          </template>
          <div ref="orderTrendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="24" :md="8">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">订单状态分布</span>
          </template>
          <div ref="orderStatusChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :sm="24" :md="8">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">店铺状态分布</span>
          </template>
          <div ref="shopStatusChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="24" :md="16">
        <el-card shadow="hover">
          <template #header>
            <span class="card-title">近7日收入趋势</span>
          </template>
          <div ref="revenueTrendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="CampusDashboard">
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { List, Wallet, User, Shop } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getDashboardStats } from '@/api/campus/dashboard'

const stats = ref({
  todayOrders: 0,
  todayRevenue: '0.00',
  totalUsers: 0,
  totalShops: 0,
})

const orderTrendChartRef = ref(null)
const orderStatusChartRef = ref(null)
const shopStatusChartRef = ref(null)
const revenueTrendChartRef = ref(null)

const chartInstances = []

const mockStats = {
  todayOrders: 186,
  todayRevenue: '4,528.50',
  totalUsers: 3520,
  totalShops: 48,
}

const mockOrderTrend = {
  dates: ['05-05', '05-06', '05-07', '05-08', '05-09', '05-10', '05-11'],
  values: [120, 152, 138, 165, 142, 178, 186],
}

const mockRevenueTrend = {
  dates: ['05-05', '05-06', '05-07', '05-08', '05-09', '05-10', '05-11'],
  values: [3280, 4150, 3560, 4920, 3880, 5100, 4528],
}

const mockOrderStatus = [
  { name: '待支付', value: 12 },
  { name: '已支付', value: 25 },
  { name: '商家接单', value: 18 },
  { name: '配送中', value: 32 },
  { name: '已完成', value: 89 },
  { name: '已取消', value: 10 },
]

const mockShopStatus = [
  { name: '营业中', value: 35 },
  { name: '休息中', value: 8 },
  { name: '审核中', value: 3 },
  { name: '已关闭', value: 2 },
]

function initChart(domRef, option) {
  const chart = echarts.init(domRef)
  chart.setOption(option)
  chartInstances.push(chart)
  return chart
}

function buildOrderTrendChart() {
  initChart(orderTrendChartRef.value, {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: mockOrderTrend.dates,
    },
    yAxis: { type: 'value' },
    series: [{
      name: '订单数',
      type: 'line',
      smooth: true,
      areaStyle: { opacity: 0.15 },
      lineStyle: { width: 3, color: '#409eff' },
      itemStyle: { color: '#409eff' },
      data: mockOrderTrend.values,
    }],
  })
}

function buildRevenueTrendChart() {
  initChart(revenueTrendChartRef.value, {
    tooltip: { trigger: 'axis', formatter: (params) => `${params[0].axisValue}<br/>收入: ¥${params[0].value}` },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: mockRevenueTrend.dates,
    },
    yAxis: { type: 'value', axisLabel: { formatter: '¥{value}' } },
    series: [{
      name: '收入',
      type: 'line',
      smooth: true,
      areaStyle: { opacity: 0.15 },
      lineStyle: { width: 3, color: '#67c23a' },
      itemStyle: { color: '#67c23a' },
      data: mockRevenueTrend.values,
    }],
  })
}

function buildOrderStatusChart() {
  initChart(orderStatusChartRef.value, {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'horizontal', bottom: 0 },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
      data: mockOrderStatus,
    }],
  })
}

function buildShopStatusChart() {
  initChart(shopStatusChartRef.value, {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'horizontal', bottom: 0 },
    color: ['#67c23a', '#909399', '#e6a23c', '#f56c6c'],
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      label: { show: false },
      emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
      data: mockShopStatus,
    }],
  })
}

function handleResize() {
  chartInstances.forEach(chart => chart.resize())
}

function loadStats() {
  getDashboardStats().then(response => {
    if (response.data) {
      stats.value = response.data
    }
  }).catch(() => {
    stats.value = mockStats
  })
}

onMounted(() => {
  loadStats()
  nextTick(() => {
    buildOrderTrendChart()
    buildOrderStatusChart()
    buildShopStatusChart()
    buildRevenueTrendChart()
    window.addEventListener('resize', handleResize)
  })
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(chart => chart.dispose())
})
</script>

<style scoped>
.dashboard-container {
  padding: 16px;
}

.stat-cards {
  margin-bottom: 16px;
}

.stat-card {
  margin-bottom: 16px;
}

.stat-card-body {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.chart-row {
  margin-bottom: 16px;
}

.chart-container {
  width: 100%;
  height: 320px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
</style>
