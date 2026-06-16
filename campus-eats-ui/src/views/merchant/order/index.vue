<template>
  <div class="app-container">
    <el-card>
      <template #header>
        <span>订单管理</span>
      </template>

      <el-form :model="queryForm" inline class="search-form">
        <el-form-item label="订单状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable @change="handleQuery">
            <el-option label="待支付" value="0" />
            <el-option label="已支付" value="1" />
            <el-option label="商家接单" value="2" />
            <el-option label="配送中" value="3" />
            <el-option label="已完成" value="4" />
            <el-option label="已取消" value="5" />
            <el-option label="已退款" value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="订单号">
          <el-input
            v-model="queryForm.orderNo"
            placeholder="请输入订单号"
            clearable
            @clear="handleQuery"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
          <el-button :icon="Refresh" @click="handleResetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table
        v-loading="tableLoading"
        :data="orderList"
        border
        stripe
        row-key="id"
      >
        <el-table-column label="订单号" prop="orderNo" width="180" show-overflow-tooltip />
        <el-table-column label="联系人" prop="contactName" width="100" align="center" />
        <el-table-column label="商品总金额" width="120" align="right">
          <template #default="{ row }">
            <span class="price-cell">¥{{ row.totalAmount?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="实付金额" width="120" align="right">
          <template #default="{ row }">
            <span class="price-cell">¥{{ row.payAmount?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="配送费" width="100" align="right">
          <template #default="{ row }">
            <span class="price-cell">¥{{ row.deliveryFee?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="订单状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="联系电话" prop="contactPhone" width="130" show-overflow-tooltip />
        <el-table-column label="下单时间" prop="createTime" width="170" show-overflow-tooltip>
          <template #default="{ row }">
            <span>{{ row.createTime || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="备注" prop="remark" width="120" show-overflow-tooltip />
        <el-table-column label="操作" width="260" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === '1'"
              link
              type="success"
              size="small"
              @click="handleAccept(row)"
            >
              接单
            </el-button>
            <el-button
              v-if="row.status === '1'"
              link
              type="danger"
              size="small"
              @click="handleReject(row)"
            >
              拒单
            </el-button>
            <el-button
              v-if="row.status === '2'"
              link
              type="success"
              size="small"
              @click="handlePrepare(row)"
            >
              出餐
            </el-button>
            <el-button link type="info" size="small" @click="handleViewDetail(row)">
              详情
            </el-button>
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
      v-model="dialogVisible"
      title="订单详情"
      width="700px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(currentOrder.status)" size="small">
            {{ getStatusText(currentOrder.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="联系人">{{ currentOrder.contactName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="商品总金额">¥{{ currentOrder.totalAmount?.toFixed(2) || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">¥{{ currentOrder.payAmount?.toFixed(2) || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="配送费">¥{{ currentOrder.deliveryFee?.toFixed(2) || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">¥{{ currentOrder.discountAmount?.toFixed(2) || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ currentOrder.contactName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentOrder.contactPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="配送地址" :span="2">{{ currentOrder.deliveryAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentOrder.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ currentOrder.createTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ currentOrder.payTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="到期时间" v-if="currentOrder.expireTime">{{ currentOrder.expireTime }}</el-descriptions-item>
        <el-descriptions-item label="取消时间" v-if="currentOrder.cancelTime">{{ currentOrder.cancelTime }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">订单商品</el-divider>
      <el-table :data="currentOrder.items" border size="small" v-if="currentOrder.items && currentOrder.items.length">
        <el-table-column label="商品名称" prop="productName" min-width="140" />
        <el-table-column label="规格" prop="skuName" width="100">
          <template #default="{ row }">{{ row.skuName || row.specCombination || '-' }}</template>
        </el-table-column>
        <el-table-column label="单价" width="80" align="right">
          <template #default="{ row }">¥{{ row.unitPrice?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="数量" prop="quantity" width="60" align="center" />
        <el-table-column label="小计" width="80" align="right">
          <template #default="{ row }">¥{{ row.totalPrice?.toFixed(2) }}</template>
        </el-table-column>
      </el-table>
      <el-divider content-position="left">聊天</el-divider>
      <ChatWindow :order-id="currentOrder?.id" sender-type="MERCHANT" api-base="/merchant" />

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="MerchantOrder">
import { ref, reactive, shallowRef, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import {
  listOrder,
  getOrder,
  acceptOrder,
  rejectOrder,
  prepareOrder
} from '@/api/merchant/order'
import ChatWindow from '@/components/ChatWindow/index.vue'

const tableLoading = ref(false)
const orderList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const currentOrder = shallowRef(null)

const queryForm = reactive({
  status: '',
  orderNo: '',
  pageNum: 1,
  pageSize: 10
})

const statusMap = {
  '0': { text: '待支付', type: 'info' },
  '1': { text: '已支付', type: 'warning' },
  '2': { text: '商家接单', type: 'primary' },
  '3': { text: '配送中', type: '' },
  '4': { text: '已完成', type: 'success' },
  '5': { text: '已取消', type: 'info' },
  '6': { text: '已退款', type: 'danger' }
}

function getStatusText(status) {
  return statusMap[status]?.text || status
}

function getStatusType(status) {
  return statusMap[status]?.type || 'info'
}

function handleQuery() {
  tableLoading.value = true
  const params = {
    pageNum: queryForm.pageNum,
    pageSize: queryForm.pageSize
  }
  if (queryForm.status) {
    params.status = queryForm.status
  }
  if (queryForm.orderNo) {
    params.orderNo = queryForm.orderNo
  }
  listOrder(params).then(res => {
    orderList.value = res.rows || res.data?.rows || []
    total.value = res.total || res.data?.total || 0
    tableLoading.value = false
  }).catch(() => {
    tableLoading.value = false
  })
}

function handleResetQuery() {
  queryForm.status = ''
  queryForm.orderNo = ''
  queryForm.pageNum = 1
  handleQuery()
}

function handleAccept(row) {
  ElMessageBox.confirm(
    `确认接单"${row.orderNo}"？接单后将开始备货。`,
    '接单确认',
    {
      confirmButtonText: '确认接单',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    acceptOrder(row.id).then(() => {
      ElMessage.success('接单成功')
      row.status = '2'
      handleQuery()
    }).catch(() => {})
  }).catch(() => {})
}

function handleReject(row) {
  ElMessageBox.prompt(
    `确认拒单"${row.orderNo}"？请填写拒单原因。`,
    '拒单确认',
    {
      confirmButtonText: '确认拒单',
      cancelButtonText: '取消',
      type: 'warning',
      inputPlaceholder: '请输入拒单原因',
      inputType: 'textarea',
      inputValidator: (value) => {
        if (!value || !value.trim()) {
          return '请填写拒单原因'
        }
        return true
      }
    }
  ).then(({ value }) => {
    rejectOrder(row.id, value).then(() => {
      ElMessage.success('拒单成功')
      handleQuery()
    }).catch(() => {})
  }).catch(() => {})
}

function handlePrepare(row) {
  ElMessageBox.confirm(
    `确认"${row.orderNo}"已备货完成？`,
    '备货确认',
    {
      confirmButtonText: '确认出餐',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(() => {
    prepareOrder(row.id).then(() => {
      ElMessage.success('已出餐，等待骑手取餐')
      handleQuery()
    }).catch(() => {})
  }).catch(() => {})
}

function handleViewDetail(row) {
  getOrder(row.id).then(res => {
    currentOrder.value = res.data || {}
    dialogVisible.value = true
  }).catch(() => {})
}

onMounted(() => {
  handleQuery()
})
</script>

<style scoped lang="scss">
.app-container {
  padding: 20px;
}

.search-form {
  margin-bottom: 16px;
}

.price-cell {
  color: #f56c6c;
  font-weight: 500;
}

.pagination-wrap {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
}
</style>
