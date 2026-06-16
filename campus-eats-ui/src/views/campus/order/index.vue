<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="订单编号" prop="orderNo">
        <el-input v-model="queryParams.orderNo" placeholder="请输入订单编号" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="订单状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="下单时间" prop="dateRange">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 240px"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="handleQuery">搜索</el-button>
        <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="warning" plain :icon="Download" @click="handleExport" v-hasPermi="['campus:order:export']">导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="orderList" border>
      <el-table-column label="订单ID" align="center" prop="id" width="80" />
      <el-table-column label="订单编号" align="center" prop="orderNo" width="180" :show-overflow-tooltip="true" />
      <el-table-column label="店铺名称" align="center" prop="shopName" :show-overflow-tooltip="true" min-width="140" />
      <el-table-column label="下单人" align="center" prop="contactName" width="100" />
      <el-table-column label="商品总额" align="center" prop="totalAmount" width="100">
        <template #default="scope">
          {{ scope.row.totalAmount != null ? '¥' + scope.row.totalAmount : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="实付金额" align="center" prop="payAmount" width="100">
        <template #default="scope">
          <span style="color: #e6a23c; font-weight: bold;">{{ scope.row.payAmount != null ? '¥' + scope.row.payAmount : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="配送费" align="center" prop="deliveryFee" width="80">
        <template #default="scope">
          {{ scope.row.deliveryFee != null ? '¥' + scope.row.deliveryFee : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="订单状态" align="center" prop="status" width="100">
        <template #default="scope">
          <el-tag :type="getStatusTagType(scope.row.status)">{{ getStatusLabel(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" align="center" prop="createTime" width="160" />
      <el-table-column label="操作" align="center" width="180" fixed="right">
        <template #default="scope">
          <el-button type="primary" link :icon="View" @click="handleDetail(scope.row)" v-hasPermi="['campus:order:query']">详情</el-button>
          <el-button v-if="['1','2','3','4'].includes(scope.row.status)" type="warning" link @click="handleRefund(scope.row)">退款</el-button>
          <el-button type="danger" link :icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['campus:order:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 订单详情对话框 -->
    <el-dialog title="订单详情" v-model="detailOpen" width="750px" append-to-body>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ detail.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusTagType(detail.status)">{{ getStatusLabel(detail.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="店铺名称">{{ detail.shopName }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ detail.userId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ detail.contactName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detail.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="配送地址" :span="2">{{ detail.deliveryAddress }}</el-descriptions-item>
        <el-descriptions-item label="商品总额">¥{{ detail.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="配送费">¥{{ detail.deliveryFee }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">¥{{ detail.discountAmount }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">
          <span style="color: #e6a23c; font-weight: bold;">¥{{ detail.payAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ detail.payTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">订单商品</el-divider>
      <el-table :data="detail.items" border size="small">
        <el-table-column label="商品图片" align="center" width="80">
          <template #default="scope">
            <el-image v-if="scope.row.productImage" :src="scope.row.productImage" style="width: 40px; height: 40px" fit="cover" :preview-src-list="[scope.row.productImage]" preview-teleported />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="商品名称" prop="productName" :show-overflow-tooltip="true" min-width="120" />
        <el-table-column label="规格" prop="specCombination" :show-overflow-tooltip="true" min-width="100" />
        <el-table-column label="单价" align="center" width="80">
          <template #default="scope">¥{{ scope.row.unitPrice }}</template>
        </el-table-column>
        <el-table-column label="数量" align="center" prop="quantity" width="60" />
        <el-table-column label="小计" align="center" width="80">
          <template #default="scope">¥{{ scope.row.totalPrice }}</template>
        </el-table-column>
      </el-table>

      <el-divider content-position="left">聊天</el-divider>
      <ChatWindow :order-id="detail.id" sender-type="ADMIN" api-base="/campus" />
    </el-dialog>
  </div>
</template>

<script setup name="CampusOrder">
import { ref, reactive, getCurrentInstance, onMounted } from "vue"
import { Search, Refresh, Delete, Download, View } from "@element-plus/icons-vue"
import { listOrder, getOrder, delOrder } from "@/api/campus/order"
import ChatWindow from '@/components/ChatWindow/index.vue'
import request from "@/utils/request"

const { proxy } = getCurrentInstance()

const queryRef = ref(null)

const loading = ref(false)
const showSearch = ref(true)
const orderList = ref([])
const total = ref(0)
const detailOpen = ref(false)
const detail = ref({})
const dateRange = ref([])

const statusOptions = [
  { value: "0", label: "待支付" },
  { value: "1", label: "已支付" },
  { value: "2", label: "商家接单" },
  { value: "3", label: "配送中" },
  { value: "4", label: "已完成" },
  { value: "5", label: "已取消" },
  { value: "6", label: "已退款" },
]

const statusMap = Object.fromEntries(statusOptions.map(i => [i.value, i.label]))

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  orderNo: "",
  status: "",
})

function getStatusLabel(status) {
  return statusMap[status] || status || "-"
}

function getStatusTagType(status) {
  const map = {
    "0": "info",
    "1": "warning",
    "2": "",
    "3": "primary",
    "4": "success",
    "5": "info",
    "6": "danger",
  }
  return map[status] || "info"
}

function getList() {
  loading.value = true
  const params = { ...queryParams }
  if (dateRange.value && dateRange.value.length === 2) {
    params.beginTime = dateRange.value[0]
    params.endTime = dateRange.value[1]
  }
  listOrder(params).then(response => {
    orderList.value = response.rows
    total.value = response.total
  }).finally(() => {
    loading.value = false
  })
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  dateRange.value = []
  proxy.resetForm("queryRef")
  handleQuery()
}

function handleDetail(row) {
  getOrder(row.id).then(response => {
    detail.value = response.data
    detailOpen.value = true
  })
}

function handleDelete(row) {
  proxy.$modal.confirm('确认删除订单「' + row.orderNo + '」？').then(() => {
    return delOrder(row.id)
  }).then(() => {
    proxy.$modal.msgSuccess("删除成功")
    getList()
  }).catch(() => {})
}

function handleRefund(row) {
  proxy.$modal.confirm('确认对订单「' + row.orderNo + '」发起退款？').then(() => {
    return request({ url: '/campus/refund/' + row.id, method: 'post', data: { reason: '管理员操作退款' } })
  }).then(() => {
    proxy.$modal.msgSuccess("退款成功")
    getList()
  }).catch(() => {})
}

function handleExport() {
  proxy.download("campus/order/export", { ...queryParams }, `订单数据_${new Date().getTime()}.xlsx`)
}

onMounted(() => {
  getList()
})
</script>
