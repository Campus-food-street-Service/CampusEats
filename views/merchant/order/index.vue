<template>
  <div class="app-container">
    <el-card class="search-section mb16">
      <el-form :model="queryForm" inline>
        <el-form-item label="订单编号">
          <el-input
            v-model="queryForm.orderNo"
            placeholder="请输入订单编号"
            clearable
            @clear="handleQuery"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable @change="handleQuery">
            <el-option label="待接单" :value="0" />
            <el-option label="已接单" :value="1" />
            <el-option label="制作中" :value="2" />
            <el-option label="已出餐" :value="3" />
            <el-option label="已拒单" :value="-1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
          <el-button :icon="Refresh" @click="handleResetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="order-section">
      <template #header>
        <div class="section-header">
          <span>订单列表</span>
          <div>
            <el-switch
              v-model="autoRefresh"
              active-text="自动刷新"
              inactive-text="自动刷新"
              inline-prompt
              @change="handleAutoRefreshChange"
            />
            <el-button :icon="Refresh" @click="handleQuery" class="ml16">刷新</el-button>
          </div>
        </div>
      </template>

      <el-table
        v-loading="tableLoading"
        :data="orderList"
        border
        stripe
        row-key="orderId"
      >
        <el-table-column label="订单编号" prop="orderNo" width="180" show-overflow-tooltip />
        <el-table-column label="顾客" prop="userName" width="120" />
        <el-table-column label="联系电话" prop="userPhone" width="130" />
        <el-table-column label="商品" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.items && row.items.length">
              <template v-for="(item, idx) in row.items" :key="idx">
                {{ item.productName }} x{{ item.quantity }}<template v-if="idx < row.items.length - 1">，</template>
              </template>
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="实付金额(元)" width="110" align="right">
          <template #default="{ row }">
            <span class="price-cell">¥{{ (row.totalAmount || 0).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" prop="createTime" width="170" show-overflow-tooltip />
        <el-table-column label="操作" width="280" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" :icon="View" @click="handleViewDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0"
              link type="success" size="small" :icon="Select"
              @click="handleAccept(row)"
            >接单</el-button>
            <el-button
              v-if="row.status === 0"
              link type="danger" size="small" :icon="CloseBold"
              @click="handleShowReject(row)"
            >拒单</el-button>
            <el-button
              v-if="row.status === 1"
              link type="warning" size="small" :icon="SetUp"
              @click="handleCook(row)"
            >制作</el-button>
            <el-button
              v-if="row.status === 2"
              link type="success" size="small" :icon="Finished"
              @click="handleDeliver(row)"
            >出餐</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="queryForm.pageNum"
          v-model:page-size="queryForm.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleQuery"
          @current-change="handleQuery"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="detailVisible"
      title="订单详情"
      width="700px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <div v-if="currentOrder" class="order-detail">
        <el-descriptions :column="2" border size="default">
          <el-descriptions-item label="订单编号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(currentOrder.status)" size="small">
              {{ getStatusText(currentOrder.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="顾客姓名">{{ currentOrder.userName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentOrder.userPhone }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ currentOrder.createTime }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ currentOrder.remark || '无' }}</el-descriptions-item>
          <el-descriptions-item v-if="currentOrder.status === -1" label="拒单原因" :span="2">
            <span style="color: #f56c6c">{{ currentOrder.rejectReason }}</span>
          </el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">商品明细</el-divider>

        <el-table :data="currentOrder.items || []" border size="small">
          <el-table-column label="商品名称" prop="productName" min-width="160" />
          <el-table-column label="规格" prop="specs" width="120" />
          <el-table-column label="单价(元)" width="90" align="right">
            <template #default="{ row }">
              ¥{{ (row.price || 0).toFixed(2) }}
            </template>
          </el-table-column>
          <el-table-column label="数量" prop="quantity" width="60" align="center" />
          <el-table-column label="小计(元)" width="100" align="right">
            <template #default="{ row }">
              <span class="price-cell">¥{{ ((row.price || 0) * (row.quantity || 0)).toFixed(2) }}</span>
            </template>
          </el-table-column>
        </el-table>

        <div class="order-total">
          <span>订单总金额：</span>
          <span class="price-cell">¥{{ (currentOrder.totalAmount || 0).toFixed(2) }}</span>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="rejectVisible"
      title="拒单"
      width="500px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form ref="rejectFormRef" :model="rejectForm" :rules="rejectRules" label-width="80px">
        <el-form-item label="拒单原因" prop="rejectReason">
          <el-input
            v-model="rejectForm.rejectReason"
            type="textarea"
            :rows="4"
            placeholder="请输入拒单原因"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="rejectVisible = false">取消</el-button>
          <el-button type="danger" :loading="rejectLoading" @click="handleRejectSubmit">
            确认拒单
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="MerchantOrder">
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, View, Select, CloseBold, SetUp, Finished } from '@element-plus/icons-vue'
import {
  listOrder,
  getOrder,
  acceptOrder,
  rejectOrder,
  cookOrder,
  deliverOrder
} from '@/api/merchant/order'

const tableLoading = ref(false)
const orderList = ref([])
const total = ref(0)

const detailVisible = ref(false)
const currentOrder = ref(null)

const rejectVisible = ref(false)
const rejectLoading = ref(false)
const rejectFormRef = ref(null)
const rejectOrderId = ref(null)

const autoRefresh = ref(true)
let refreshTimer = null

const queryForm = reactive({
  orderNo: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})

const rejectForm = reactive({
  rejectReason: ''
})

const rejectRules = {
  rejectReason: [
    { required: true, message: '请输入拒单原因', trigger: 'blur' }
  ]
}

const statusMap = {
  0: { text: '待接单', type: 'warning' },
  1: { text: '已接单', type: 'primary' },
  2: { text: '制作中', type: '' },
  3: { text: '已出餐', type: 'success' },
  '-1': { text: '已拒单', type: 'danger' }
}

function getStatusText(status) {
  return statusMap[status]?.text || '未知'
}

function getStatusType(status) {
  return statusMap[status]?.type || 'info'
}

function handleQuery() {
  tableLoading.value = true
  const params = { ...queryForm }
  listOrder(params).then(res => {
    orderList.value = res.rows || res.data?.rows || []
    total.value = res.total || res.data?.total || 0
    tableLoading.value = false
  }).catch(() => {
    tableLoading.value = false
  })
}

function handleResetQuery() {
  queryForm.orderNo = ''
  queryForm.status = ''
  queryForm.pageNum = 1
  handleQuery()
}

function handleAccept(row) {
  ElMessageBox.confirm(`确认接单"${row.orderNo}"？`, '提示', {
    confirmButtonText: '确认接单',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    acceptOrder(row.orderId).then(() => {
      ElMessage.success('接单成功')
      handleQuery()
    }).catch(() => {})
  }).catch(() => {})
}

function handleShowReject(row) {
  rejectOrderId.value = row.orderId
  rejectForm.rejectReason = ''
  rejectVisible.value = true
}

function handleRejectSubmit() {
  rejectFormRef.value?.validate(valid => {
    if (!valid) return
    rejectLoading.value = true
    rejectOrder(rejectOrderId.value, rejectForm.rejectReason).then(() => {
      ElMessage.success('拒单成功')
      rejectLoading.value = false
      rejectVisible.value = false
      handleQuery()
    }).catch(() => {
      rejectLoading.value = false
    })
  })
}

function handleCook(row) {
  ElMessageBox.confirm(`确认开始制作订单"${row.orderNo}"？`, '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    cookOrder(row.orderId).then(() => {
      ElMessage.success('已开始制作')
      handleQuery()
    }).catch(() => {})
  }).catch(() => {})
}

function handleDeliver(row) {
  ElMessageBox.confirm(`确认订单"${row.orderNo}"已出餐？`, '提示', {
    confirmButtonText: '确认出餐',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deliverOrder(row.orderId).then(() => {
      ElMessage.success('出餐成功')
      handleQuery()
    }).catch(() => {})
  }).catch(() => {})
}

function handleViewDetail(row) {
  getOrder(row.orderId).then(res => {
    currentOrder.value = res.data || res
    detailVisible.value = true
  }).catch(() => {})
}

function startAutoRefresh() {
  stopAutoRefresh()
  refreshTimer = setInterval(() => {
    handleQuery()
  }, 30000)
}

function stopAutoRefresh() {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

function handleAutoRefreshChange(val) {
  if (val) {
    startAutoRefresh()
  } else {
    stopAutoRefresh()
  }
}

onMounted(() => {
  handleQuery()
  startAutoRefresh()
})

onBeforeUnmount(() => {
  stopAutoRefresh()
})
</script>

<style scoped lang="scss">
.app-container {
  padding: 20px;
}

.mb16 {
  margin-bottom: 16px;
}

.ml16 {
  margin-left: 16px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.search-section {
  :deep(.el-form) {
    margin-bottom: 0;
  }
}

.price-cell {
  color: #f56c6c;
  font-weight: 500;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.order-detail {
  .order-total {
    display: flex;
    justify-content: flex-end;
    align-items: center;
    margin-top: 16px;
    font-size: 16px;

    .price-cell {
      font-size: 20px;
    }
  }
}
</style>
