<template>
  <div class="app-container">
    <el-tabs v-model="activeTab" @tab-change="handleTabClick">
      <!-- ==================== Tab 1: 店铺类型 ==================== -->
      <el-tab-pane label="店铺类型" name="shopType">
        <el-form :model="shopTypeQueryParams" ref="shopTypeQueryRef" :inline="true" v-show="shopTypeShowSearch">
          <el-form-item label="类型名称" prop="name">
            <el-input
              v-model="shopTypeQueryParams.name"
              placeholder="请输入类型名称"
              clearable
              style="width: 200px"
              @keyup.enter="handleShopTypeQuery"
            />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-input
              v-model="shopTypeQueryParams.status"
              placeholder="请选择状态"
              clearable
              style="width: 200px"
              @keyup.enter="handleShopTypeQuery"
            />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="shopTypeQueryParams.status" placeholder="类型状态" clearable style="width: 200px">
              <el-option v-for="item in campus_status" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleShopTypeQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetShopTypeQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="handleAddShopType" v-hasPermi="['campus:category:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="shopTypeSingle" @click="handleUpdateShopType" v-hasPermi="['campus:category:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="shopTypeMultiple" @click="handleDeleteShopType" v-hasPermi="['campus:category:remove']">删除</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="shopTypeShowSearch" @queryTable="getShopTypeList" />
        </el-row>

        <el-table v-loading="shopTypeLoading" :data="shopTypeList" @selection-change="handleShopTypeSelectionChange">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="类型名称" align="center" prop="name" />
          <!-- <el-table-column label="类型编码" align="center" prop="code" /> -->
          <el-table-column label="图标" align="center" prop="icon" width="100">
            <template #default="scope">
              <img v-if="scope.row.icon" :src="scope.row.icon" style="width: 40px; height: 40px; object-fit: cover; border-radius: 4px;" />
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="排序" align="center" prop="sortOrder" width="80" />
          <el-table-column label="状态" align="center" prop="status" width="80">
            <template #default="scope">
              <dict-tag :options="campus_status" :value="scope.row.status" />
            </template>
          </el-table-column>
          <el-table-column label="创建时间" align="center" prop="createTime" width="180">
            <template #default="scope">
              <span>{{ parseTime(scope.row.createTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" align="center" class-name="small-padding fixed-width">
            <template #default="scope">
              <el-button link type="primary" icon="Edit" @click="handleUpdateShopType(scope.row)" v-hasPermi="['campus:category:edit']">修改</el-button>
              <el-button link type="primary" icon="Delete" @click="handleDeleteShopType(scope.row)" v-hasPermi="['campus:category:remove']">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="shopTypeTotal > 0"
          :total="shopTypeTotal"
          v-model:page="shopTypeQueryParams.pageNum"
          v-model:limit="shopTypeQueryParams.pageSize"
          @pagination="getShopTypeList"
        />

        <el-dialog :title="shopTypeTitle" v-model="shopTypeOpen" width="500px" append-to-body>
          <el-form ref="shopTypeRef" :model="shopTypeForm" :rules="shopTypeRules" label-width="80px">
            <el-form-item label="类型名称" prop="name">
              <el-input v-model="shopTypeForm.name" placeholder="请输入类型名称" />
            </el-form-item>
            <el-form-item label="图标" prop="icon">
              <ImageUpload v-model="shopTypeForm.icon" />
            </el-form-item>
            <el-form-item label="排序" prop="sortOrder">
              <el-input-number v-model="shopTypeForm.sortOrder" controls-position="right" :min="0" />
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="shopTypeForm.status">
                <el-radio v-for="item in campus_status" :key="item.value" :value="item.value">{{ item.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="备注" prop="remark">
              <el-input v-model="shopTypeForm.remark" type="textarea" placeholder="请输入内容" />
            </el-form-item>
          </el-form>
          <template #footer>
            <div class="dialog-footer">
              <el-button type="primary" @click="submitShopTypeForm">确 定</el-button>
              <el-button @click="cancelShopType">取 消</el-button>
            </div>
          </template>
        </el-dialog>
      </el-tab-pane>

      <!-- ==================== Tab 2: 商品类别 ==================== -->
      <el-tab-pane label="商品类别" name="productType">
        <el-form :model="productTypeQueryParams" ref="productTypeQueryRef" :inline="true" v-show="productTypeShowSearch">
          <el-form-item label="类别名称" prop="name">
            <el-input
              v-model="productTypeQueryParams.name"
              placeholder="请输入类别名称"
              clearable
              style="width: 200px"
              @keyup.enter="handleProductTypeQuery"
            />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="productTypeQueryParams.status" placeholder="类别状态" clearable style="width: 200px">
              <el-option v-for="item in campus_status" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleProductTypeQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetProductTypeQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="handleAddProductType" v-hasPermi="['campus:category:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="productTypeSingle" @click="handleUpdateProductType" v-hasPermi="['campus:category:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="productTypeMultiple" @click="handleDeleteProductType" v-hasPermi="['campus:category:remove']">删除</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="productTypeShowSearch" @queryTable="getProductTypeList" />
        </el-row>

        <el-table v-loading="productTypeLoading" :data="productTypeList" @selection-change="handleProductTypeSelectionChange">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="类别名称" align="center" prop="name" />
          <!-- <el-table-column label="类别编码" align="center" prop="code" /> -->
          <el-table-column label="图标" align="center" prop="icon" width="100">
            <template #default="scope">
              <img v-if="scope.row.icon" :src="scope.row.icon" style="width: 40px; height: 40px; object-fit: cover; border-radius: 4px;" />
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="排序" align="center" prop="sort" width="80" />
          <el-table-column label="状态" align="center" prop="status" width="80">
            <template #default="scope">
              <dict-tag :options="campus_status" :value="scope.row.status" />
            </template>
          </el-table-column>
          <el-table-column label="创建时间" align="center" prop="createTime" width="180">
            <template #default="scope">
              <span>{{ parseTime(scope.row.createTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" align="center" class-name="small-padding fixed-width">
            <template #default="scope">
              <el-button link type="primary" icon="Edit" @click="handleUpdateProductType(scope.row)" v-hasPermi="['campus:category:edit']">修改</el-button>
              <el-button link type="primary" icon="Delete" @click="handleDeleteProductType(scope.row)" v-hasPermi="['campus:category:remove']">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="productTypeTotal > 0"
          :total="productTypeTotal"
          v-model:page="productTypeQueryParams.pageNum"
          v-model:limit="productTypeQueryParams.pageSize"
          @pagination="getProductTypeList"
        />

        <el-dialog :title="productTypeTitle" v-model="productTypeOpen" width="500px" append-to-body>
          <el-form ref="productTypeRef" :model="productTypeForm" :rules="productTypeRules" label-width="80px">
            <el-form-item label="类别名称" prop="name">
              <el-input v-model="productTypeForm.name" placeholder="请输入类别名称" />
            </el-form-item>
            <el-form-item label="图标" prop="icon">
              <ImageUpload v-model="productTypeForm.icon" />
            </el-form-item>
            <el-form-item label="排序" prop="sort">
              <el-input-number v-model="productTypeForm.sort" controls-position="right" :min="0" />
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="productTypeForm.status">
                <el-radio v-for="item in campus_status" :key="item.value" :value="item.value">{{ item.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="备注" prop="remark">
              <el-input v-model="productTypeForm.remark" type="textarea" placeholder="请输入内容" />
            </el-form-item>
          </el-form>
          <template #footer>
            <div class="dialog-footer">
              <el-button type="primary" @click="submitProductTypeForm">确 定</el-button>
              <el-button @click="cancelProductType">取 消</el-button>
            </div>
          </template>
        </el-dialog>
      </el-tab-pane>

      <!-- ==================== Tab 3: 店内分组 ==================== -->
      <el-tab-pane label="店内分组" name="menuGroup">
        <el-form :model="menuGroupQueryParams" ref="menuGroupQueryRef" :inline="true" v-show="menuGroupShowSearch">
          <el-form-item label="所属店铺" prop="shopId">
            <el-select
              v-model="menuGroupQueryParams.shopId"
              placeholder="请选择店铺"
              clearable
              style="width: 200px"
              @change="handleMenuGroupQuery"
            >
              <el-option v-for="item in shopList" :key="item.shopId || item.id" :label="item.shopName || item.name" :value="item.shopId || item.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="分组名称" prop="name">
            <el-input
              v-model="menuGroupQueryParams.name"
              placeholder="请输入分组名称"
              clearable
              style="width: 200px"
              @keyup.enter="handleMenuGroupQuery"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleMenuGroupQuery">搜索</el-button>
            <el-button icon="Refresh" @click="resetMenuGroupQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" :disabled="!menuGroupQueryParams.shopId" @click="handleAddMenuGroup" v-hasPermi="['campus:category:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="menuGroupSingle" @click="handleUpdateMenuGroup" v-hasPermi="['campus:category:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="menuGroupMultiple" @click="handleDeleteMenuGroup" v-hasPermi="['campus:category:remove']">删除</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="menuGroupShowSearch" @queryTable="getMenuGroupList" />
        </el-row>

        <el-table v-loading="menuGroupLoading" :data="menuGroupList" @selection-change="handleMenuGroupSelectionChange">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="分组名称" align="center" prop="name" />
          <el-table-column label="排序" align="center" prop="sort" width="80" />
          <el-table-column label="创建时间" align="center" prop="createTime" width="180">
            <template #default="scope">
              <span>{{ parseTime(scope.row.createTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" align="center" class-name="small-padding fixed-width">
            <template #default="scope">
              <el-button link type="primary" icon="Edit" @click="handleUpdateMenuGroup(scope.row)" v-hasPermi="['campus:category:edit']">修改</el-button>
              <el-button link type="primary" icon="Delete" @click="handleDeleteMenuGroup(scope.row)" v-hasPermi="['campus:category:remove']">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="menuGroupTotal > 0"
          :total="menuGroupTotal"
          v-model:page="menuGroupQueryParams.pageNum"
          v-model:limit="menuGroupQueryParams.pageSize"
          @pagination="getMenuGroupList"
        />

        <el-dialog :title="menuGroupTitle" v-model="menuGroupOpen" width="500px" append-to-body>
          <el-form ref="menuGroupRef" :model="menuGroupForm" :rules="menuGroupRules" label-width="80px">
            <el-form-item label="所属店铺" prop="shopId">
              <el-select v-model="menuGroupForm.shopId" placeholder="请选择店铺" disabled>
                <el-option v-for="item in shopList" :key="item.shopId || item.id" :label="item.shopName || item.name" :value="item.shopId || item.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="分组名称" prop="name">
              <el-input v-model="menuGroupForm.name" placeholder="请输入分组名称" />
            </el-form-item>
            <el-form-item label="排序" prop="sort">
              <el-input-number v-model="menuGroupForm.sort" controls-position="right" :min="0" />
            </el-form-item>
            <el-form-item label="备注" prop="remark">
              <el-input v-model="menuGroupForm.remark" type="textarea" placeholder="请输入内容" />
            </el-form-item>
          </el-form>
          <template #footer>
            <div class="dialog-footer">
              <el-button type="primary" @click="submitMenuGroupForm">确 定</el-button>
              <el-button @click="cancelMenuGroup">取 消</el-button>
            </div>
          </template>
        </el-dialog>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup name="Category">
import { listShopType, getShopType, addShopType, updateShopType, delShopType } from "@/api/campus/shopType"
import { listProductType, getProductType, addProductType, updateProductType, delProductType } from "@/api/campus/productType"
import { listMenuGroup, getMenuGroup, addMenuGroup, updateMenuGroup, delMenuGroup } from "@/api/campus/menuGroup"
import { listShop } from "@/api/campus/shop"
import ImageUpload from "@/components/ImageUpload/index.vue"

const { proxy } = getCurrentInstance()

const campus_status = [
  { value: "0", label: "正常" },
  { value: "1", label: "停用" }
]

const activeTab = ref("shopType")

// ==================== Shop Type State ====================
const shopTypeList = ref([])
const shopTypeOpen = ref(false)
const shopTypeLoading = ref(true)
const shopTypeShowSearch = ref(true)
const shopTypeIds = ref([])
const shopTypeSingle = ref(true)
const shopTypeMultiple = ref(true)
const shopTypeTotal = ref(0)
const shopTypeTitle = ref("")

const shopTypeData = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    name: undefined,
    code: undefined,
    status: undefined
  },
  rules: {
    name: [{ required: true, message: "类型名称不能为空", trigger: "blur" }],
    sortOrder: [{ required: true, message: "排序不能为空", trigger: "blur" }]
  }
})

const { queryParams: shopTypeQueryParams, form: shopTypeForm, rules: shopTypeRules } = toRefs(shopTypeData)

// ==================== Product Type State ====================
const productTypeList = ref([])
const productTypeOpen = ref(false)
const productTypeLoading = ref(true)
const productTypeShowSearch = ref(true)
const productTypeIds = ref([])
const productTypeSingle = ref(true)
const productTypeMultiple = ref(true)
const productTypeTotal = ref(0)
const productTypeTitle = ref("")

const productTypeData = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    name: undefined,
    code: undefined,
    status: undefined
  },
  rules: {
    name: [{ required: true, message: "类别名称不能为空", trigger: "blur" }],
    sort: [{ required: true, message: "排序不能为空", trigger: "blur" }]
  }
})

const { queryParams: productTypeQueryParams, form: productTypeForm, rules: productTypeRules } = toRefs(productTypeData)

// ==================== Menu Group State ====================
const menuGroupList = ref([])
const menuGroupOpen = ref(false)
const menuGroupLoading = ref(true)
const menuGroupShowSearch = ref(true)
const menuGroupIds = ref([])
const menuGroupSingle = ref(true)
const menuGroupMultiple = ref(true)
const menuGroupTotal = ref(0)
const menuGroupTitle = ref("")
const shopList = ref([])

const menuGroupData = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    shopId: undefined,
    name: undefined,
    status: undefined
  },
  rules: {
    name: [{ required: true, message: "分组名称不能为空", trigger: "blur" }],
    shopId: [{ required: true, message: "请选择所属店铺", trigger: "change" }],
    sort: [{ required: true, message: "排序不能为空", trigger: "blur" }]
  }
})

const { queryParams: menuGroupQueryParams, form: menuGroupForm, rules: menuGroupRules } = toRefs(menuGroupData)

/** Tab click handler */
function handleTabClick() {
  if (activeTab.value === "shopType") {
    getShopTypeList()
  } else if (activeTab.value === "productType") {
    getProductTypeList()
  } else if (activeTab.value === "menuGroup") {
    getShopList()
    getMenuGroupList()
  }
}

// ==================== Shop Type CRUD ====================
function getShopTypeList() {
  shopTypeLoading.value = true
  listShopType(shopTypeQueryParams.value).then(response => {
    shopTypeList.value = response.rows
    shopTypeTotal.value = response.total
    shopTypeLoading.value = false
  })
}

function cancelShopType() {
  shopTypeOpen.value = false
  resetShopType()
}

function resetShopType() {
  shopTypeForm.value = {
    shopTypeId: undefined,
    name: undefined,
    icon: undefined,
    sortOrder: 0,
    status: "0",
    remark: undefined
  }
  proxy.resetForm("shopTypeRef")
}

function handleShopTypeQuery() {
  shopTypeQueryParams.value.pageNum = 1
  getShopTypeList()
}

function resetShopTypeQuery() {
  proxy.resetForm("shopTypeQueryRef")
  handleShopTypeQuery()
}

function handleShopTypeSelectionChange(selection) {
  shopTypeIds.value = selection.map(item => item.shopTypeId || item.id)
  shopTypeSingle.value = selection.length !== 1
  shopTypeMultiple.value = !selection.length
}

function handleAddShopType() {
  resetShopType()
  shopTypeOpen.value = true
  shopTypeTitle.value = "添加店铺类型"
}

function handleUpdateShopType(row) {
  resetShopType()
  const id = (row && (row.shopTypeId || row.id)) || shopTypeIds.value[0]
  getShopType(id).then(response => {
    shopTypeForm.value = response.data
    shopTypeOpen.value = true
    shopTypeTitle.value = "修改店铺类型"
  })
}

function submitShopTypeForm() {
  proxy.$refs["shopTypeRef"].validate(valid => {
    if (valid) {
      if (shopTypeForm.value.shopTypeId != undefined || shopTypeForm.value.id != undefined) {
        updateShopType(shopTypeForm.value).then(() => {
          proxy.$modal.msgSuccess("修改成功")
          shopTypeOpen.value = false
          getShopTypeList()
        })
      } else {
        addShopType(shopTypeForm.value).then(() => {
          proxy.$modal.msgSuccess("新增成功")
          shopTypeOpen.value = false
          getShopTypeList()
        })
      }
    }
  })
}

function handleDeleteShopType(row) {
  const ids = (row && (row.shopTypeId || row.id)) || shopTypeIds.value
  proxy.$modal.confirm('是否确认删除所选店铺类型数据项？').then(function () {
    return delShopType(ids)
  }).then(() => {
    getShopTypeList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => { })
}

// ==================== Product Type CRUD ====================
function getProductTypeList() {
  productTypeLoading.value = true
  listProductType(productTypeQueryParams.value).then(response => {
    productTypeList.value = response.rows
    productTypeTotal.value = response.total
    productTypeLoading.value = false
  })
}

function cancelProductType() {
  productTypeOpen.value = false
  resetProductType()
}

function resetProductType() {
  productTypeForm.value = {
    productTypeId: undefined,
    name: undefined,
    code: undefined,
    icon: undefined,
    sort: 0,
    status: "0",
    remark: undefined
  }
  proxy.resetForm("productTypeRef")
}

function handleProductTypeQuery() {
  productTypeQueryParams.value.pageNum = 1
  getProductTypeList()
}

function resetProductTypeQuery() {
  proxy.resetForm("productTypeQueryRef")
  handleProductTypeQuery()
}

function handleProductTypeSelectionChange(selection) {
  productTypeIds.value = selection.map(item => item.productTypeId || item.id)
  productTypeSingle.value = selection.length !== 1
  productTypeMultiple.value = !selection.length
}

function handleAddProductType() {
  resetProductType()
  productTypeOpen.value = true
  productTypeTitle.value = "添加商品类别"
}

function handleUpdateProductType(row) {
  resetProductType()
  const id = (row && (row.productTypeId || row.id)) || productTypeIds.value[0]
  getProductType(id).then(response => {
    productTypeForm.value = response.data
    productTypeOpen.value = true
    productTypeTitle.value = "修改商品类别"
  })
}

function submitProductTypeForm() {
  proxy.$refs["productTypeRef"].validate(valid => {
    if (valid) {
      if (productTypeForm.value.productTypeId != undefined || productTypeForm.value.id != undefined) {
        updateProductType(productTypeForm.value).then(() => {
          proxy.$modal.msgSuccess("修改成功")
          productTypeOpen.value = false
          getProductTypeList()
        })
      } else {
        addProductType(productTypeForm.value).then(() => {
          proxy.$modal.msgSuccess("新增成功")
          productTypeOpen.value = false
          getProductTypeList()
        })
      }
    }
  })
}

function handleDeleteProductType(row) {
  const ids = (row && (row.productTypeId || row.id)) || productTypeIds.value
  proxy.$modal.confirm('是否确认删除所选商品类别数据项？').then(function () {
    return delProductType(ids)
  }).then(() => {
    getProductTypeList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => { })
}

// ==================== Menu Group CRUD ====================
function getShopList() {
  listShop({ pageNum: 1, pageSize: 9999 }).then(response => {
    shopList.value = response.rows || []
  })
}

function getMenuGroupList() {
  if (!menuGroupQueryParams.value.shopId) {
    menuGroupList.value = []
    menuGroupTotal.value = 0
    menuGroupLoading.value = false
    return
  }
  menuGroupLoading.value = true
  listMenuGroup(menuGroupQueryParams.value).then(response => {
    menuGroupList.value = response.rows
    menuGroupTotal.value = response.total
    menuGroupLoading.value = false
  })
}

function cancelMenuGroup() {
  menuGroupOpen.value = false
  resetMenuGroup()
}

function resetMenuGroup() {
  menuGroupForm.value = {
    menuGroupId: undefined,
    shopId: menuGroupQueryParams.value.shopId,
    name: undefined,
    sort: 0,
    status: "0",
    remark: undefined
  }
  proxy.resetForm("menuGroupRef")
}

function handleMenuGroupQuery() {
  menuGroupQueryParams.value.pageNum = 1
  getMenuGroupList()
}

function resetMenuGroupQuery() {
  proxy.resetForm("menuGroupQueryRef")
  handleMenuGroupQuery()
}

function handleMenuGroupSelectionChange(selection) {
  menuGroupIds.value = selection.map(item => item.menuGroupId || item.id)
  menuGroupSingle.value = selection.length !== 1
  menuGroupMultiple.value = !selection.length
}

function handleAddMenuGroup() {
  if (!menuGroupQueryParams.value.shopId) {
    proxy.$modal.msgWarning("请先选择所属店铺")
    return
  }
  resetMenuGroup()
  menuGroupOpen.value = true
  menuGroupTitle.value = "添加店内分组"
}

function handleUpdateMenuGroup(row) {
  resetMenuGroup()
  const id = (row && (row.menuGroupId || row.id)) || menuGroupIds.value[0]
  getMenuGroup(id).then(response => {
    menuGroupForm.value = response.data
    menuGroupOpen.value = true
    menuGroupTitle.value = "修改店内分组"
  })
}

function submitMenuGroupForm() {
  proxy.$refs["menuGroupRef"].validate(valid => {
    if (valid) {
      if (menuGroupForm.value.menuGroupId != undefined || menuGroupForm.value.id != undefined) {
        updateMenuGroup(menuGroupForm.value).then(() => {
          proxy.$modal.msgSuccess("修改成功")
          menuGroupOpen.value = false
          getMenuGroupList()
        })
      } else {
        addMenuGroup(menuGroupForm.value).then(() => {
          proxy.$modal.msgSuccess("新增成功")
          menuGroupOpen.value = false
          getMenuGroupList()
        })
      }
    }
  })
}

function handleDeleteMenuGroup(row) {
  const ids = (row && (row.menuGroupId || row.id)) || menuGroupIds.value
  proxy.$modal.confirm('是否确认删除所选店内分组数据项？').then(function () {
    return delMenuGroup(ids)
  }).then(() => {
    getMenuGroupList()
    proxy.$modal.msgSuccess("删除成功")
  }).catch(() => { })
}

// ==================== Initialize ====================
getShopTypeList()
</script>
