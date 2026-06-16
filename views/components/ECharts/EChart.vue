<template>
  <div ref="chartRef" class="echart-container" v-loading="loading"></div>
</template>

<script setup name="EChart">
import { ref, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  option: {
    type: Object,
    default: () => ({})
  },
  loading: {
    type: Boolean,
    default: false
  },
  height: {
    type: String,
    default: '300px'
  }
})

const chartRef = ref(null)
let chartInstance = null

function initChart() {
  if (!chartRef.value) return
  chartInstance = echarts.init(chartRef.value)
  chartInstance.setOption(props.option)
}

function updateChart() {
  if (!chartInstance) return
  chartInstance.setOption(props.option, true)
}

function resizeChart() {
  if (chartInstance) {
    chartInstance.resize()
  }
}

function destroyChart() {
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
}

watch(() => props.option, () => {
  updateChart()
}, { deep: true })

onMounted(() => {
  nextTick(() => {
    initChart()
  })
  window.addEventListener('resize', resizeChart)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeChart)
  destroyChart()
})
</script>

<style scoped lang="scss">
.echart-container {
  width: 100%;
  height: v-bind(height);
}
</style>
