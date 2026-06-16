<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="商品名称" prop="name">
        <el-input v-model="queryParams.name" placeholder="请输入商品名称" clearable style="width: 200px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="所属店铺" prop="shopId">
        <el-select v-model="queryParams.shopId" placeholder="请选择店铺" clearable style="width: 200px" @change="handleShopChange">
          <el-option v-for="s in shopOptions" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="商品类别" prop="productTypeId">
        <el-select v-model="queryParams.productTypeId" placeholder="请选择商品类别" clearable style="width: 200px">
          <el-option v-for="c in productTypeOptions" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="店内分组" prop="menuGroupId">
        <el-select v-model="queryParams.menuGroupId" placeholder="请选择店内分组" clearable style="width: 200px">
          <el-option v-for="c in categoryOptions" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="商品状态" clearable style="width: 200px">
          <el-option v-for="dict in ce_product_status" :key="dict.value" :label="dict.label" :value="dict.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['campus:product:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate" v-hasPermi="['campus:product:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['campus:product:remove']">删除</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" :columns="columns" />
    </el-row>

    <el-table v-loading="loading" :data="productList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="商品ID" align="center" prop="id" width="80" v-if="columns.id.visible" />
      <el-table-column label="商品图片" align="center" width="80" v-if="columns.image.visible">
        <template #default="scope">
          <el-image v-if="scope.row.image" :src="scope.row.image" style="width: 40px; height: 40px" fit="cover" :preview-src-list="[scope.row.image]" preview-teleported />
        </template>
      </el-table-column>
      <el-table-column label="商品名称" align="center" prop="name" :show-overflow-tooltip="true" v-if="columns.name.visible">
        <template #default="scope">
          <a class="link-type" style="cursor:pointer" @click="handleUpdate(scope.row)">{{ scope.row.name }}</a>
        </template>
      </el-table-column>
      <el-table-column label="所属店铺" align="center" width="140" v-if="columns.shopId.visible">
        <template #default="scope">
          {{ getShopName(scope.row.shopId) }}
        </template>
      </el-table-column>
      <el-table-column label="商品类别" align="center" width="120" v-if="columns.productTypeId.visible">
        <template #default="scope">
          {{ getProductTypeName(scope.row.productTypeId) }}
        </template>
      </el-table-column>
      <el-table-column label="店内分组" align="center" width="120" v-if="columns.menuGroupId.visible">
        <template #default="scope">
          {{ getMenuGroupName(scope.row.menuGroupId) }}
        </template>
      </el-table-column>
      <el-table-column label="价格" align="center" prop="price" width="100" v-if="columns.price.visible" />
      <el-table-column label="状态" align="center" width="80" v-if="columns.status.visible">
        <template #default="scope">
          <dict-tag :options="ce_product_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="排序" align="center" prop="sort" width="70" v-if="columns.sort.visible" />
      <el-table-column label="月销量" align="center" prop="monthlySales" width="90" v-if="columns.monthlySales.visible" />
      <el-table-column label="创建时间" align="center" prop="createTime" width="160" v-if="columns.createTime.visible">
        <template #default="scope">
          <span>{{ parseTime(scope.row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="150" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['campus:product:edit']" />
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['campus:product:remove']" />
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" v-model="open" width="680px" append-to-body>
      <el-form :model="form" :rules="rules" ref="productRef" label-width="80px">
        <el-row>
          <el-col :span="24">
            <el-form-item label="商品名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入商品名称" maxlength="100" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="商品类别" prop="productTypeId">
              <el-select v-model="form.productTypeId" placeholder="请选择商品类别" clearable style="width: 100%">
                <el-option v-for="c in productTypeOptions" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="所属店铺" prop="shopId">
              <el-select v-model="form.shopId" placeholder="请选择店铺" clearable style="width: 100%" @change="(val) => { form.menuGroupId = undefined; if(val) getCategoryOptions(val) }">
                <el-option v-for="s in shopOptions" :key="s.id" :label="s.name" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="店内分组" prop="menuGroupId">
              <el-select v-model="form.menuGroupId" placeholder="请选择店内分组" clearable style="width: 100%">
                <el-option v-for="c in categoryOptions" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="form.price" :precision="2" :min="0" :step="0.5" placeholder="请输入价格" style="width: 100%" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio v-for="dict in ce_product_status" :key="dict.value" :value="Number(dict.value)">{{ dict.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="排序" prop="sort">
              <el-input-number v-model="form.sort" :min="0" placeholder="请输入排序号" style="width: 100%" controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品图片" prop="image">
              <ImageUpload v-model="form.image" placeholder="上传商品图片" tip="建议尺寸 400x400，支持 jpg/png" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="商品描述" prop="description">
              <el-input v-model="form.description" type="textarea" placeholder="请输入商品描述" :rows="3" maxlength="500" show-word-limit />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="CampusDish">
import { listProduct, getProduct, addProduct, updateProduct, delProduct } from "@/api/campus/product"
import { listProductType } from "@/api/campus/productType"
import ImageUpload from '@/components/ImageUpload/index.vue'
import { listShop } from "@/api/campus/shop"
import request from '@/utils/request'

const { proxy } = getCurrentInstance()
const { ce_product_status } = useDict("ce_product_status")

const productList = ref([])
const open = ref(false)
const loading = ref(true)
const showSearch = ref(true)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const title = ref("")
const shopOptions = ref([])
const categoryOptions = ref([])
const productTypeOptions = ref([])

const columns = ref({
  id: { label: "商品ID", visible: true },
  image: { label: "商品图片", visible: true },
  name: { label: "商品名称", visible: true },
  shopId: { label: "所属店铺", visible: true },
  productTypeId: { label: "商品类别", visible: true },
  menuGroupId: { label: "店内分组", visible: true },
  price: { label: "价格", visible: true },
  status: { label: "状态", visible: true },
  sort: { label: "排序", visible: false },
  monthlySales: { label: "月销量", visible: false },
  createTime: { label: "创建时间", visible: true }
})

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    name: undefined,
    shopId: undefined,
    productTypeId: undefined,
    menuGroupId: undefined,
    status: undefined
  },
  rules: {
    name: [{ required: true, message: "商品名称不能为空", trigger: "blur" }],
    shopId: [{ required: true, message: "所属店铺不能为空", trigger: "change" }],
    productTypeId: [{ required: true, message: "商品类别不能为空", trigger: "change" }],
    menuGroupId: [{ required: true, message: "店内分组不能为空", trigger: "change" }],
    price: [{ required: true, message: "价格不能为空", trigger: "blur" }]
  }
})

const { queryParams, form, rules } = toRefs(data)

function getList() {
  loading.value = true
  listProduct(queryParams.value).then(res => {
    loading.value = false
    productList.value = res.rows
    total.value = res.total
  })
}

function getShopOptions() {
  listShop({ pageNum: 1, pageSize: 1000 }).then(res => {
    shopOptions.value = res.rows || []
  })
}

function getCategoryOptions(shopId) {
  const params = { pageNum: 1, pageSize: 1000 }
  if (shopId) params.shopId = shopId
  request({ url: '/campus/menu-group/list', method: 'get', params }).then(res => {
    categoryOptions.value = res.rows || []
  })
}

function getShopName(shopId) {
  const shop = shopOptions.value.find(s => s.id === shopId)
  return shop ? shop.name : shopId
}

function getMenuGroupName(menuGroupId) {
  const cat = categoryOptions.value.find(c => c.id === menuGroupId)
  return cat ? cat.name : menuGroupId
}

function getProductTypeName(productTypeId) {
  if (!productTypeId) return '-'
  const pt = productTypeOptions.value.find(c => c.id === productTypeId)
  return pt ? pt.name : '-'
}

function loadProductTypes() {
  listProductType({ pageNum: 1, pageSize: 100 }).then(res => {
    productTypeOptions.value = res.rows || []
  })
}

function handleShopChange(shopId) {
  queryParams.value.menuGroupId = undefined
  if (shopId) {
    getCategoryOptions(shopId)
  } else {
    categoryOptions.value = []
    getCategoryOptions()
  }
  handleQuery()
}

function handleQuery() {
  queryParams.value.pageNum = 1
  getList()
}

function resetQuery() {
  proxy.resetForm("queryRef")
  handleQuery()
}

function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.id)
  single.value = selection.length !== 1
  multiple.value = !selection.length
}

function handleAdd() {
  reset()
  open.value = true
  title.value = "添加商品"
}

function handleUpdate(row) {
  reset()
  const productId = row.id || ids.value[0]
  getProduct(productId).then(response => {
    form.value = response.data
    open.value = true
    title.value = "修改商品"
  })
}

function handleDelete(row) {
  const productIds = row.id || ids.value.join(",")
  proxy.$modal.confirm('是否确认删除商品编号为"' + productIds + '"的数据项？').then(function () {
    return delProduct(productIds)
  }).then(() => {
    getList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => {})
}

function reset() {
  form.value = {
    id: undefined,
    name: undefined,
    shopId: undefined,
    productTypeId: undefined,
    menuGroupId: undefined,
    price: undefined,
    status: 1,
    sort: 0,
    image: undefined,
    description: undefined
  }
  proxy.resetForm("productRef")
}

function cancel() {
  open.value = false
  reset()
}

function submitForm() {
  proxy.$refs["productRef"].validate(valid => {
    if (valid) {
      if (form.value.id != undefined) {
        updateProduct(form.value).then(() => {
          proxy.$modal.msgSuccess("修改成功")
          open.value = false
          getList()
        })
      } else {
        addProduct(form.value).then(() => {
          proxy.$modal.msgSuccess("新增成功")
          open.value = false
          getList()
        })
      }
    }
  })
}

onMounted(() => {
  getShopOptions()
  getCategoryOptions()
  loadProductTypes()
  getList()
})
</script>
