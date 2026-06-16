<template>
  <div class="app-container">
    <!-- 搜索表单 -->
    <el-form :model="queryParams" ref="queryFormRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="订单编号" prop="orderNo">
        <el-input v-model="queryParams.orderNo" placeholder="请输入订单编号" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="订单状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择订单状态" clearable>
          <el-option
            v-for="dict in campus_order_status"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="退款状态" prop="refundStatus">
        <el-select v-model="queryParams.refundStatus" placeholder="请选择退款状态" clearable>
          <el-option
            v-for="dict in campus_refund_status"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="商户名称" prop="shopName">
        <el-input v-model="queryParams.shopName" placeholder="请输入商户名称" clearable />
      </el-form-item>
      <el-form-item label="用户手机" prop="phone">
        <el-input v-model="queryParams.phone" placeholder="请输入用户手机号" clearable />
      </el-form-item>
      <el-form-item label="下单时间" prop="dateRange">
        <el-date-picker
          v-model="dateRange"
          type="datetimerange"
          range-separator="-"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          value-format="YYYY-MM-DD HH:mm:ss"
          :default-time="[new Date('2000-01-01 00:00:00'), new Date('2000-01-01 23:59:59')]"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 操作按钮区 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport" :loading="exportLoading">导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="handleQuery" />
    </el-row>

    <!-- 订单列表表格 -->
    <el-table v-loading="loading" :data="orderList" @selection-change="handleSelectionChange" border stripe>
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="订单编号" align="center" prop="orderNo" min-width="180" show-overflow-tooltip />
      <el-table-column label="商户名称" align="center" prop="shopName" min-width="120" show-overflow-tooltip />
      <el-table-column label="用户昵称" align="center" prop="nickName" min-width="100" show-overflow-tooltip />
      <el-table-column label="用户手机" align="center" prop="phone" min-width="120" />
      <el-table-column label="订单金额" align="center" prop="totalAmount" min-width="100">
        <template #default="scope">
          <span>¥{{ (scope.row.totalAmount / 100).toFixed(2) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="实付金额" align="center" prop="paidAmount" min-width="100">
        <template #default="scope">
          <span>¥{{ (scope.row.paidAmount / 100).toFixed(2) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="订单状态" align="center" prop="status" min-width="100">
        <template #default="scope">
          <dict-tag :options="campus_order_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="退款状态" align="center" prop="refundStatus" min-width="100">
        <template #default="scope">
          <dict-tag :options="campus_refund_status" :value="scope.row.refundStatus" />
        </template>
      </el-table-column>
      <el-table-column label="支付方式" align="center" prop="payType" min-width="100">
        <template #default="scope">
          <dict-tag :options="campus_pay_type" :value="scope.row.payType" />
        </template>
      </el-table-column>
      <el-table-column label="下单时间" align="center" prop="createTime" min-width="160" show-overflow-tooltip />
      <el-table-column label="支付时间" align="center" prop="payTime" min-width="160" show-overflow-tooltip />
      <el-table-column label="操作" align="center" min-width="180" fixed="right">
        <template #default="scope">
          <el-button link type="primary" icon="View" @click="handleDetail(scope.row)">详情</el-button>
          <el-button
            link
            type="danger"
            icon="Money"
            @click="handleRefund(scope.row)"
            :disabled="!canRefund(scope.row)"
          >退款</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 订单详情对话框 -->
    <el-dialog :title="'订单详情 - ' + detailForm.orderNo" v-model="detailOpen" width="750px" append-to-body>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号" :span="2">{{ detailForm.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="商户名称">{{ detailForm.shopName }}</el-descriptions-item>
        <el-descriptions-item label="商户电话">{{ detailForm.shopPhone }}</el-descriptions-item>
        <el-descriptions-item label="用户昵称">{{ detailForm.nickName }}</el-descriptions-item>
        <el-descriptions-item label="用户手机">{{ detailForm.phone }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <dict-tag :options="campus_order_status" :value="detailForm.status" />
        </el-descriptions-item>
        <el-descriptions-item label="退款状态">
          <dict-tag :options="campus_refund_status" :value="detailForm.refundStatus" />
        </el-descriptions-item>
        <el-descriptions-item label="支付方式">
          <dict-tag :options="campus_pay_type" :value="detailForm.payType" />
        </el-descriptions-item>
        <el-descriptions-item label="支付流水号" :span="2">{{ detailForm.transactionId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ formatAmount(detailForm.totalAmount) }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">¥{{ formatAmount(detailForm.discountAmount) }}</el-descriptions-item>
        <el-descriptions-item label="配送费">¥{{ formatAmount(detailForm.deliveryFee) }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">¥{{ formatAmount(detailForm.paidAmount) }}</el-descriptions-item>
        <el-descriptions-item label="配送地址" :span="2">{{ detailForm.deliveryAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="用户备注" :span="2">{{ detailForm.userRemark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ detailForm.createTime }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ detailForm.payTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ detailForm.finishTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="取消时间">{{ detailForm.cancelTime || '-' }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">订单商品</el-divider>
      <el-table :data="detailForm.orderItems" border>
        <el-table-column label="商品名称" prop="goodsName" min-width="160" show-overflow-tooltip />
        <el-table-column label="规格" prop="specName" min-width="100">
          <template #default="scope">
            <span>{{ scope.row.specName || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="单价" prop="price" min-width="100">
          <template #default="scope">
            <span>¥{{ formatAmount(scope.row.price) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="数量" prop="quantity" min-width="80" />
        <el-table-column label="小计" min-width="100">
          <template #default="scope">
            <span>¥{{ formatAmount(scope.row.price * scope.row.quantity) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 退款记录 -->
      <template v-if="detailForm.refundRecords && detailForm.refundRecords.length > 0">
        <el-divider content-position="left">退款记录</el-divider>
        <el-table :data="detailForm.refundRecords" border>
          <el-table-column label="退款编号" prop="refundNo" min-width="180" show-overflow-tooltip />
          <el-table-column label="退款金额" prop="refundAmount" min-width="100">
            <template #default="scope">
              <span>¥{{ formatAmount(scope.row.refundAmount) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="退款原因" prop="reason" min-width="160" show-overflow-tooltip />
          <el-table-column label="退款状态" prop="status" min-width="100">
            <template #default="scope">
              <dict-tag :options="campus_refund_status" :value="scope.row.status" />
            </template>
          </el-table-column>
          <el-table-column label="退款时间" prop="refundTime" min-width="160" show-overflow-tooltip />
          <el-table-column label="操作人" prop="operatorName" min-width="100" />
        </el-table>
      </template>
    </el-dialog>

    <!-- 退款操作对话框 -->
    <el-dialog :title="'退款确认 - ' + refundForm.orderNo" v-model="refundOpen" width="500px" append-to-body>
      <el-form :model="refundForm" ref="refundFormRef" :rules="refundRules" label-width="90px">
        <el-form-item label="订单编号">
          <span>{{ refundForm.orderNo }}</span>
        </el-form-item>
        <el-form-item label="原始金额">
          <span>¥{{ formatAmount(refundForm.originalAmount) }}</span>
        </el-form-item>
        <el-form-item label="退款金额" prop="refundAmount">
          <el-input-number
            v-model="refundForm.refundAmount"
            :min="1"
            :max="refundForm.originalAmount"
            :precision="2"
            controls-position="right"
          />
          <span class="text-gray-400 ml-1">元</span>
        </el-form-item>
        <el-form-item label="退款原因" prop="reason">
          <el-input v-model="refundForm.reason" type="textarea" :rows="3" placeholder="请输入退款原因" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="warning" @click="handleRefundSubmit" :loading="refundLoading">
            确认退款
          </el-button>
          <el-button @click="refundOpen = false">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="CampusOrder">
import { ref, reactive, getCurrentInstance } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listOrder, getOrder, refundOrder, exportOrder } from '@/api/campus/order'
import { download } from '@/utils/request'

const { proxy } = getCurrentInstance()
const { campus_order_status, campus_refund_status, campus_pay_type } = proxy.useDict(
  'campus_order_status',
  'campus_refund_status',
  'campus_pay_type'
)

// 搜索显示控制
const showSearch = ref(true)
const loading = ref(false)
const exportLoading = ref(false)
const refundLoading = ref(false)
const total = ref(0)
const orderList = ref([])
const ids = ref([])
const dateRange = ref([])
const queryFormRef = ref(null)
const refundFormRef = ref(null)

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  orderNo: undefined,
  status: undefined,
  refundStatus: undefined,
  shopName: undefined,
  phone: undefined,
  beginTime: undefined,
  endTime: undefined
})

// 详情弹窗
const detailOpen = ref(false)
const detailForm = reactive({
  orderNo: '',
  shopName: '',
  shopPhone: '',
  nickName: '',
  phone: '',
  status: undefined,
  refundStatus: undefined,
  payType: undefined,
  transactionId: '',
  totalAmount: 0,
  discountAmount: 0,
  deliveryFee: 0,
  paidAmount: 0,
  deliveryAddress: '',
  userRemark: '',
  createTime: '',
  payTime: '',
  finishTime: '',
  cancelTime: '',
  orderItems: [],
  refundRecords: []
})

// 退款弹窗
const refundOpen = ref(false)
const refundForm = reactive({
  orderId: undefined,
  orderNo: '',
  originalAmount: 0,
  refundAmount: 0,
  reason: ''
})

const refundRules = {
  refundAmount: [
    { required: true, message: '请输入退款金额', trigger: 'blur' },
    {
      validator: (_rule, value, callback) => {
        if (value <= 0) {
          callback(new Error('退款金额必须大于0'))
        } else if (value > refundForm.originalAmount) {
          callback(new Error('退款金额不能超过原始金额'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  reason: [
    { required: true, message: '请输入退款原因', trigger: 'blur' },
    { min: 2, max: 200, message: '退款原因长度在2到200个字符之间', trigger: 'blur' }
  ]
}

/** 获取订单列表 */
function getList() {
  loading.value = true
  const params = { ...queryParams }
  if (dateRange.value && dateRange.value.length === 2) {
    params.beginTime = dateRange.value[0]
    params.endTime = dateRange.value[1]
  } else {
    params.beginTime = undefined
    params.endTime = undefined
  }
  listOrder(params).then(res => {
    orderList.value = res.rows || []
    total.value = res.total || 0
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

/** 搜索 */
function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

/** 重置 */
function resetQuery() {
  dateRange.value = []
  queryFormRef.value?.resetFields()
  handleQuery()
}

/** 多选 */
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id)
}

/** 查看详情 */
function handleDetail(row) {
  getOrder(row.id).then(res => {
    Object.assign(detailForm, res.data)
    detailOpen.value = true
  })
}

/** 判断是否可退款 */
function canRefund(row) {
  // 已支付、配送中、已完成等状态可退款，已退款和已取消不可退款
  const refundableStatuses = ['paid', 'delivering', 'completed', 'preparing']
  const refundDisabledStatuses = ['refunded', 'refunding', 'cancelled', 'pending']
  return !refundDisabledStatuses.includes(row.status) && !refundDisabledStatuses.includes(row.refundStatus)
}

/** 退款操作 */
function handleRefund(row) {
  refundForm.orderId = row.id
  refundForm.orderNo = row.orderNo
  refundForm.originalAmount = row.paidAmount
  refundForm.refundAmount = row.paidAmount
  refundForm.reason = ''
  refundOpen.value = true
  // 重置表单校验状态
  proxy.$nextTick(() => {
    refundFormRef.value?.clearValidate()
  })
}

/** 提交退款 */
function handleRefundSubmit() {
  refundFormRef.value?.validate(valid => {
    if (!valid) return
    const amountInCents = Math.round(refundForm.refundAmount * 100)
    ElMessageBox.confirm(
      `<div style="line-height: 1.8;">
        <p><strong>订单编号：</strong>${refundForm.orderNo}</p>
        <p><strong>退款金额：</strong><span style="color: #f56c6c;">¥${refundForm.refundAmount.toFixed(2)}</span></p>
        <p><strong>退款原因：</strong>${refundForm.reason}</p>
        <p style="color: #e6a23c; margin-top: 8px;">确认执行退款操作？退款后金额将原路返回用户账户。</p>
      </div>`,
      '退款二次确认',
      {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '确认退款',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger',
        distinguishCancelAndClose: true
      }
    ).then(() => {
      refundLoading.value = true
      return refundOrder({
        orderId: refundForm.orderId,
        refundAmount: amountInCents,
        reason: refundForm.reason
      })
    }).then(() => {
      ElMessage.success('退款操作成功')
      refundOpen.value = false
      refundLoading.value = false
      getList()
    }).catch(err => {
      refundLoading.value = false
      if (err !== 'cancel' && err !== 'close') {
        // 非用户取消时，错误信息已在请求拦截器中处理
      }
    })
  })
}

/** 导出Excel */
function handleExport() {
  ElMessageBox.confirm(
    '确认导出所有符合条件的订单数据？',
    '导出确认',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(() => {
    exportLoading.value = true
    const params = { ...queryParams }
    if (dateRange.value && dateRange.value.length === 2) {
      params.beginTime = dateRange.value[0]
      params.endTime = dateRange.value[1]
    } else {
      params.beginTime = undefined
      params.endTime = undefined
    }
    delete params.pageNum
    delete params.pageSize
    return exportOrder(params)
  }).then(res => {
    download(res, '校园订单数据_' + new Date().getTime() + '.xlsx')
    ElMessage.success('导出成功')
    exportLoading.value = false
  }).catch(err => {
    exportLoading.value = false
    if (err !== 'cancel' && err !== 'close') {
      // 非用户取消时，错误信息已在请求拦截器中处理
    }
  })
}

/** 格式化金额（分转元） */
function formatAmount(amountInCents) {
  if (amountInCents === undefined || amountInCents === null) return '0.00'
  return (amountInCents / 100).toFixed(2)
}

// 页面加载时获取列表
getList()
</script>

<style scoped lang="scss">
.mb8 {
  margin-bottom: 8px;
}

.text-gray-400 {
  color: #999;
}

.ml-1 {
  margin-left: 4px;
}

.dialog-footer {
  text-align: right;
}
</style>
