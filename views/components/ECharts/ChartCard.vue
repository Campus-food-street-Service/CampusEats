<template>
  <el-card class="chart-card" shadow="hover">
    <template #header>
      <div class="chart-card-header">
        <span class="chart-card-title">{{ title }}</span>
        <slot name="header-extra" />
      </div>
    </template>

    <div class="chart-card-body">
      <div v-if="loading" class="chart-loading">
        <el-skeleton :rows="6" animated />
      </div>
      <div v-else-if="isEmpty" class="chart-empty">
        <el-empty :description="emptyText" :image-size="80" />
      </div>
      <slot v-else />
    </div>
  </el-card>
</template>

<script setup name="ChartCard">
defineProps({
  title: {
    type: String,
    default: ''
  },
  loading: {
    type: Boolean,
    default: false
  },
  isEmpty: {
    type: Boolean,
    default: false
  },
  emptyText: {
    type: String,
    default: '暂无数据'
  }
})
</script>

<style scoped lang="scss">
.chart-card {
  margin-bottom: 16px;

  .chart-card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .chart-card-title {
    font-size: 15px;
    font-weight: 600;
    color: #303133;
  }

  .chart-card-body {
    min-height: 120px;
  }

  .chart-loading {
    padding: 20px 0;
  }

  .chart-empty {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 40px 0;
  }
}
</style>
