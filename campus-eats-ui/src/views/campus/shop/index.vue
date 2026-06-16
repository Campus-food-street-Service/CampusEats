<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="店铺名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入店铺名称" clearable @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="审核状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
          <el-option v-for="dict in ce_shop_status" :key="dict.value" :label="dict.label" :value="parseInt(dict.value)" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="handleQuery">搜索</el-button>
        <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="warning" plain :icon="Download" @click="handleExport" v-hasPermi="['campus:shop:export']">导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="shopList" border>
      <el-table-column label="店铺ID" align="center" prop="id" width="80" />
      <el-table-column label="店铺名称" align="center" prop="name" :show-overflow-tooltip="true" min-width="140" />
      <el-table-column label="Logo" align="center" prop="logo" width="80">
        <template #default="scope">
          <el-image v-if="scope.row.logo" :src="scope.row.logo" style="width: 40px; height: 40px" fit="cover" :preview-src-list="[scope.row.logo]" preview-teleported />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="联系电话" align="center" prop="phone" width="120" />
      <el-table-column label="店铺地址" align="center" prop="address" :show-overflow-tooltip="true" min-width="150" />
      <el-table-column label="营业时间" align="center" prop="businessHours" width="120" :show-overflow-tooltip="true" />
      <el-table-column label="配送费" align="center" prop="deliveryFee" width="80">
        <template #default="scope">
          {{ scope.row.deliveryFee != null ? '¥' + scope.row.deliveryFee : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="起送金额" align="center" prop="minOrder" width="80">
        <template #default="scope">
          {{ scope.row.minOrder != null ? '¥' + scope.row.minOrder : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="审核状态" align="center" prop="status" width="100">
        <template #default="scope">
          <dict-tag :options="ce_shop_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="创建时间" align="center" prop="createTime" width="160" />
      <el-table-column label="操作" align="center" width="220" fixed="right">
        <template #default="scope">
          <el-button type="primary" link :icon="View" @click="handleDetail(scope.row)" v-hasPermi="['campus:shop:query']">详情</el-button>
          <el-button v-if="scope.row.status === 0" type="success" link @click="handleApprove(scope.row)" v-hasPermi="['campus:shop:edit']">通过</el-button>
          <el-button v-if="scope.row.status === 0" type="danger" link @click="handleReject(scope.row)" v-hasPermi="['campus:shop:edit']">拒绝</el-button>
          <el-button v-if="scope.row.status !== 0" type="primary" link :icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['campus:shop:edit']">修改</el-button>
          <el-button type="primary" link :icon="Delete" style="color: #f56c6c;" @click="handleDelete(scope.row)" v-hasPermi="['campus:shop:remove']">删除</el-button>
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

    <el-dialog title="店铺详情" v-model="detailOpen" width="700px" append-to-body>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="店铺ID">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="店铺名称">{{ detail.name }}</el-descriptions-item>
        <el-descriptions-item label="商家用户ID">{{ detail.userId }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detail.phone }}</el-descriptions-item>
        <el-descriptions-item label="店铺地址" :span="2">{{ detail.address }}</el-descriptions-item>
        <el-descriptions-item label="营业时间">{{ detail.businessHours }}</el-descriptions-item>
        <el-descriptions-item label="预计送达">{{ detail.deliveryTime }}</el-descriptions-item>
        <el-descriptions-item label="配送费">{{ detail.deliveryFee != null ? '¥' + detail.deliveryFee : '-' }}</el-descriptions-item>
        <el-descriptions-item label="起送金额">{{ detail.minOrder != null ? '¥' + detail.minOrder : '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <dict-tag :options="ce_shop_status" :value="detail.status" />
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="店铺Logo" :span="2">
          <el-image v-if="detail.logo" :src="detail.logo" style="width: 120px; height: 120px" fit="cover" :preview-src-list="[detail.logo]" preview-teleported />
          <span v-else>未上传</span>
        </el-descriptions-item>
        <el-descriptions-item label="店铺描述" :span="2">{{ detail.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="店铺公告" :span="2">{{ detail.announcement || '-' }}</el-descriptions-item>
        <el-descriptions-item v-if="detail.status === 2" label="拒绝原因" :span="2">
          <span style="color: #f56c6c;">{{ detail.rejectReason }}</span>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <div class="dialog-footer">
          <el-button v-if="detail.status === 0" type="success" @click="handleApproveFromDetail">通过审核</el-button>
          <el-button v-if="detail.status === 0" type="danger" @click="handleRejectFromDetail">拒绝审核</el-button>
          <el-button @click="detailOpen = false">关 闭</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog title="拒绝审核" v-model="rejectOpen" width="500px" append-to-body>
      <el-form ref="rejectFormRef" :model="rejectForm" :rules="rejectRules" label-width="100px">
        <el-form-item label="拒绝原因" prop="rejectReason">
          <el-input v-model="rejectForm.rejectReason" type="textarea" :rows="4" placeholder="请输入拒绝原因" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="rejectOpen = false">取 消</el-button>
          <el-button type="danger" @click="submitReject">确认拒绝</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog :title="dialogTitle" v-model="open" width="650px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="店铺名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入店铺名称" maxlength="100" />
        </el-form-item>
        <el-form-item label="商家用户ID" prop="userId">
          <el-input v-model="form.userId" placeholder="请输入商家用户ID" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="店铺Logo" prop="logo">
          <ImageUpload v-model="form.logo" placeholder="上传Logo" tip="建议尺寸 200x200，支持 JPG/PNG" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" maxlength="20" />
        </el-form-item>
        <el-form-item label="店铺地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入店铺地址" maxlength="255" />
        </el-form-item>
        <el-form-item label="营业时间" prop="businessHours">
          <el-input v-model="form.businessHours" placeholder="如: 08:00-22:00" maxlength="100" />
        </el-form-item>
        <el-form-item label="预计送达" prop="deliveryTime">
          <el-input v-model="form.deliveryTime" placeholder="如: 30分钟" maxlength="50" />
        </el-form-item>
        <el-form-item label="配送费" prop="deliveryFee">
          <el-input-number v-model="form.deliveryFee" :min="0" :precision="2" :step="0.5" />
        </el-form-item>
        <el-form-item label="起送金额" prop="minOrder">
          <el-input-number v-model="form.minOrder" :min="0" :precision="2" :step="1" />
        </el-form-item>
        <el-form-item label="店铺状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option v-for="dict in ce_shop_status" :key="dict.value" :label="dict.label" :value="parseInt(dict.value)" />
          </el-select>
        </el-form-item>
        <el-form-item label="店铺描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入店铺描述" />
        </el-form-item>
        <el-form-item label="店铺公告" prop="announcement">
          <el-input v-model="form.announcement" type="textarea" :rows="3" placeholder="请输入店铺公告" />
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

<script setup name="CampusShop">
import { ref, reactive, getCurrentInstance, nextTick, onMounted } from "vue"
import { Search, Refresh, Plus, Edit, Delete, Download, View } from "@element-plus/icons-vue"
import { listShop, getShop, addShop, updateShop, delShop, auditShop } from "@/api/campus/shop"
import ImageUpload from '@/components/ImageUpload/index.vue'

const { proxy } = getCurrentInstance()
const { ce_shop_status } = useDict("ce_shop_status")

const queryRef = ref(null)
const formRef = ref(null)
const rejectFormRef = ref(null)

const loading = ref(false)
const showSearch = ref(true)
const shopList = ref([])
const total = ref(0)
const open = ref(false)
const detailOpen = ref(false)
const rejectOpen = ref(false)
const dialogTitle = ref("")

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: "",
  status: null,
})

const detail = ref({})

const rejectForm = ref({
  shopId: null,
  rejectReason: "",
})

const rejectRules = {
  rejectReason: [{ required: true, message: "拒绝原因不能为空", trigger: "blur" }],
}

const form = ref({
  id: null,
  userId: null,
  name: "",
  logo: "",
  description: "",
  businessHours: "",
  phone: "",
  address: "",
  status: 0,
  deliveryFee: 0,
  minOrder: 0,
  announcement: "",
  deliveryTime: "",
})

const rules = {
  name: [{ required: true, message: "店铺名称不能为空", trigger: "blur" }],
  userId: [{ required: true, message: "商家用户ID不能为空", trigger: "blur" }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: "请输入正确的手机号码", trigger: "blur" }],
}

function resetForm() {
  form.value = {
    id: null,
    userId: null,
    name: "",
    logo: "",
    description: "",
    businessHours: "",
    phone: "",
    address: "",
    status: 0,
    deliveryFee: 0,
    minOrder: 0,
    announcement: "",
    deliveryTime: "",
  }
}

function getList() {
  loading.value = true
  listShop(queryParams).then(response => {
    shopList.value = response.rows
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

function handleDetail(row) {
  getShop(row.id).then(response => {
    detail.value = response.data
    detailOpen.value = true
  })
}

function handleApprove(row) {
  proxy.$modal.confirm('确认通过店铺「' + row.name + '」的审核？').then(() => {
    return auditShop(row.id, { status: 1 })
  }).then(() => {
    proxy.$modal.msgSuccess("审核通过")
    getList()
  }).catch(() => {})
}

function handleApproveFromDetail() {
  handleApprove(detail.value)
  detailOpen.value = false
}

function handleReject(row) {
  rejectForm.value = { shopId: row.id, rejectReason: "" }
  rejectOpen.value = true
  nextTick(() => rejectFormRef.value?.clearValidate())
}

function handleRejectFromDetail() {
  handleReject(detail.value)
  detailOpen.value = false
}

function submitReject() {
  rejectFormRef.value.validate(valid => {
    if (valid) {
      auditShop(rejectForm.value.shopId, { status: 2, rejectReason: rejectForm.value.rejectReason }).then(() => {
        proxy.$modal.msgSuccess("已拒绝审核")
        rejectOpen.value = false
        getList()
      })
    }
  })
}

function handleUpdate(row) {
  resetForm()
  getShop(row.id).then(response => {
    form.value = response.data
    dialogTitle.value = "修改店铺"
    open.value = true
    nextTick(() => formRef.value?.clearValidate())
  })
}

function handleDelete(row) {
  proxy.$modal.confirm('确认删除店铺「' + row.name + '」？').then(() => {
    return delShop(row.id)
  }).then(() => {
    proxy.$modal.msgSuccess("删除成功")
    getList()
  }).catch(() => {})
}

function handleExport() {
  proxy.download("campus/shop/export", { ...queryParams }, `店铺数据_${new Date().getTime()}.xlsx`)
}

function submitForm() {
  formRef.value.validate(valid => {
    if (valid) {
      if (form.value.id) {
        updateShop(form.value).then(() => {
          proxy.$modal.msgSuccess("修改成功")
          open.value = false
          getList()
        })
      } else {
        addShop(form.value).then(() => {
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
