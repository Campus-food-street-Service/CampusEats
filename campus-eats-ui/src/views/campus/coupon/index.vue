<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="券名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入优惠券名称" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="券类型" prop="type">
        <el-select v-model="queryParams.type" placeholder="请选择类型" clearable>
          <el-option v-for="item in couponTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option label="启用" value="1" />
          <el-option label="停用" value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="handleQuery">搜索</el-button>
        <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain :icon="Plus" @click="handleAdd" v-hasPermi="['campus:coupon:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain :icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['campus:coupon:remove']">删除</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="couponList" border @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="ID" align="center" prop="id" width="80" />
      <el-table-column label="券名称" align="center" prop="name" :show-overflow-tooltip="true" min-width="140" />
      <el-table-column label="类型" align="center" prop="type" width="100">
        <template #default="scope">
          <el-tag :type="getTypeTag(scope.row.type)">{{ getTypeLabel(scope.row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="优惠内容" align="center" min-width="160">
        <template #default="scope">
          <span>{{ formatCouponValue(scope.row) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="发行量" align="center" width="100">
        <template #default="scope">
          <span>{{ scope.row.remainingQuantity }} / {{ scope.row.totalQuantity }}</span>
        </template>
      </el-table-column>
      <el-table-column label="有效期" align="center" width="180">
        <template #default="scope">
          <span>{{ formatTime(scope.row.startTime) }}</span>
          <br />
          <span>至 {{ formatTime(scope.row.endTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="80">
        <template #default="scope">
          <el-switch
            v-model="scope.row.status"
            active-value="1"
            inactive-value="0"
            @change="handleStatusChange(scope.row)"
            v-hasPermi="['campus:coupon:edit']"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="160" fixed="right">
        <template #default="scope">
          <el-button type="primary" link :icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['campus:coupon:edit']">修改</el-button>
          <el-button type="primary" link :icon="Delete" style="color: #f56c6c;" @click="handleDelete(scope.row)" v-hasPermi="['campus:coupon:remove']">删除</el-button>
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

    <el-dialog :title="dialogTitle" v-model="open" width="600px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="券名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入优惠券名称" maxlength="100" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入优惠券描述" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="券类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择券类型" @change="handleTypeChange">
            <el-option v-for="item in couponTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="优惠值" prop="discountValue">
          <el-input-number v-model="form.discountValue" :min="0.01" :precision="2" :step="1" controls-position="right" />
          <span class="form-tip">{{ discountValueTip }}</span>
        </el-form-item>
        <el-form-item v-if="form.type === 'FULL_REDUCTION' || form.type === 'DISCOUNT'" label="最低消费" prop="minAmount">
          <el-input-number v-model="form.minAmount" :min="0" :precision="2" :step="1" controls-position="right" />
          <span class="form-tip">元</span>
        </el-form-item>
        <el-form-item label="总发行量" prop="totalQuantity">
          <el-input-number v-model="form.totalQuantity" :min="1" :step="10" controls-position="right" />
        </el-form-item>
        <el-form-item label="有效期" prop="dateRange">
          <el-date-picker
            v-model="form.dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio value="1">启用</el-radio>
            <el-radio value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="open = false">取 消</el-button>
          <el-button type="primary" @click="submitForm">确 定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="CampusCoupon">
import { ref, reactive, getCurrentInstance, nextTick, computed, onMounted } from "vue"
import { Search, Refresh, Plus, Edit, Delete } from "@element-plus/icons-vue"
import { listCoupon, getCoupon, addCoupon, updateCoupon, delCoupon } from "@/api/campus/coupon"

const { proxy } = getCurrentInstance()

const couponTypeOptions = [
  { value: "FULL_REDUCTION", label: "满减" },
  { value: "DISCOUNT", label: "折扣" },
  { value: "NO_THRESHOLD", label: "无门槛" }
]

const formRef = ref(null)
const queryRef = ref(null)
const loading = ref(false)
const showSearch = ref(true)
const couponList = ref([])
const total = ref(0)
const open = ref(false)
const dialogTitle = ref("")
const ids = ref([])
const multiple = ref(true)

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: "",
  type: "",
  status: ""
})

const form = ref(getInitialForm())

const discountValueTip = computed(() => {
  switch (form.value.type) {
    case "FULL_REDUCTION": return "满减金额（元）"
    case "DISCOUNT": return "折扣率（如 8 = 8折）"
    case "NO_THRESHOLD": return "减免金额（元）"
    default: return ""
  }
})

function getInitialForm() {
  return {
    id: null,
    name: "",
    description: "",
    type: "FULL_REDUCTION",
    discountValue: null,
    minAmount: 0,
    totalQuantity: 100,
    dateRange: [],
    status: "1"
  }
}

const rules = {
  name: [{ required: true, message: "券名称不能为空", trigger: "blur" }],
  type: [{ required: true, message: "请选择券类型", trigger: "change" }],
  discountValue: [{ required: true, message: "优惠值不能为空", trigger: "blur" }],
  totalQuantity: [{ required: true, message: "发行量不能为空", trigger: "blur" }],
  dateRange: [{ required: true, message: "请选择有效期", trigger: "change" }]
}

function getTypeLabel(type) {
  const opt = couponTypeOptions.find(o => o.value === type)
  return opt ? opt.label : type
}

function getTypeTag(type) {
  switch (type) {
    case "FULL_REDUCTION": return "warning"
    case "DISCOUNT": return "success"
    case "NO_THRESHOLD": return "danger"
    default: return "info"
  }
}

function formatCouponValue(row) {
  switch (row.type) {
    case "FULL_REDUCTION":
      return `满${row.minAmount}减${row.discountValue}元`
    case "DISCOUNT":
      return `${row.discountValue}折${row.minAmount ? '（满' + row.minAmount + '元）' : ''}`
    case "NO_THRESHOLD":
      return `立减${row.discountValue}元`
    default:
      return "-"
  }
}

function formatTime(val) {
  if (!val) return "-"
  return val.replace("T", " ").substring(0, 16)
}

function getList() {
  loading.value = true
  listCoupon(queryParams).then(response => {
    couponList.value = response.rows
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
  proxy.resetForm("queryRef")
  handleQuery()
}

function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id)
  multiple.value = !selection.length
}

function resetForm() {
  form.value = getInitialForm()
  nextTick(() => formRef.value?.clearValidate())
}

function handleAdd() {
  resetForm()
  dialogTitle.value = "新增优惠券"
  open.value = true
}

function handleUpdate(row) {
  resetForm()
  const id = row.id || ids.value[0]
  getCoupon(id).then(response => {
    const data = response.data
    form.value = {
      id: data.id,
      name: data.name,
      description: data.description || "",
      type: data.type,
      discountValue: data.discountValue,
      minAmount: data.minAmount || 0,
      totalQuantity: data.totalQuantity,
      dateRange: [
        data.startTime ? data.startTime.replace("T", " ").substring(0, 19) : "",
        data.endTime ? data.endTime.replace("T", " ").substring(0, 19) : ""
      ],
      status: data.status
    }
    dialogTitle.value = "修改优惠券"
    open.value = true
  })
}

function handleTypeChange() {
  if (form.value.type === "NO_THRESHOLD") {
    form.value.minAmount = 0
  }
}

function handleStatusChange(row) {
  const text = row.status === "1" ? "启用" : "停用"
  updateCoupon({ id: row.id, status: row.status }).then(() => {
    proxy.$modal.msgSuccess(text + "成功")
  }).catch(() => {
    row.status = row.status === "1" ? "0" : "1"
  })
}

function handleDelete(row) {
  const deleteIds = row.id || ids.value
  proxy.$modal.confirm('是否确认删除所选优惠券？').then(() => {
    return delCoupon(deleteIds)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

function submitForm() {
  formRef.value.validate(valid => {
    if (valid) {
      const payload = {
        id: form.value.id,
        name: form.value.name,
        description: form.value.description,
        type: form.value.type,
        discountValue: form.value.discountValue,
        minAmount: form.value.type === "NO_THRESHOLD" ? 0 : form.value.minAmount,
        totalQuantity: form.value.totalQuantity,
        startTime: form.value.dateRange?.[0] || null,
        endTime: form.value.dateRange?.[1] || null,
        status: form.value.status
      }

      if (payload.id) {
        updateCoupon(payload).then(() => {
          proxy.$modal.msgSuccess("修改成功")
          open.value = false
          getList()
        })
      } else {
        addCoupon(payload).then(() => {
          proxy.$modal.msgSuccess("新增成功")
          open.value = false
          getList()
        })
      }
    }
  })
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.form-tip {
  margin-left: 8px;
  color: #999;
  font-size: 12px;
}
</style>
