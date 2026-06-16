<template>
  <div class="app-container">
    <el-card class="category-section mb16">
      <template #header>
        <div class="section-header">
          <span>商品分类管理</span>
          <el-button type="primary" size="small" :icon="Plus" @click="handleAddCategory">添加分类</el-button>
        </div>
      </template>

      <div class="category-tags">
        <el-tag
          v-for="item in categoryList"
          :key="item.categoryId"
          closable
          class="category-tag-item"
          size="large"
          :type="selectedCategory === item.categoryId ? '' : 'info'"
          :effect="selectedCategory === item.categoryId ? 'dark' : 'plain'"
          @click="handleCategoryFilter(item.categoryId)"
          @close="handleDeleteCategory(item)"
          @dblclick="handleEditCategory(item)"
        >
          <span @click.stop="handleCategoryFilter(item.categoryId)">{{ item.categoryName }}</span>
        </el-tag>
      </div>
    </el-card>

    <el-card class="product-section">
      <template #header>
        <div class="section-header">
          <span>商品列表</span>
          <el-button type="primary" :icon="Plus" @click="handleAddProduct">添加商品</el-button>
        </div>
      </template>

      <el-form :model="queryForm" inline class="search-form">
        <el-form-item label="商品名称">
          <el-input
            v-model="queryForm.productName"
            placeholder="请输入商品名称"
            clearable
            @clear="handleQuery"
            @keyup.enter="handleQuery"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择状态" clearable @change="handleQuery">
            <el-option label="上架" value="0" />
            <el-option label="下架" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleQuery">查询</el-button>
          <el-button :icon="Refresh" @click="handleResetQuery">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table
        v-loading="tableLoading"
        :data="productList"
        border
        stripe
        row-key="productId"
      >
        <el-table-column label="商品图片" width="100" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.productImage"
              :src="row.productImage"
              fit="cover"
              style="width: 60px; height: 60px; border-radius: 4px;"
              :preview-src-list="[row.productImage]"
              preview-teleported
            />
            <span v-else class="no-image">无图</span>
          </template>
        </el-table-column>
        <el-table-column label="商品名称" prop="productName" min-width="160" show-overflow-tooltip />
        <el-table-column label="分类" prop="categoryName" width="110" />
        <el-table-column label="价格(元)" width="110" align="right">
          <template #default="{ row }">
            <span class="price-cell">¥{{ row.price?.toFixed(2) || '0.00' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="库存" prop="stock" width="80" align="center" />
        <el-table-column label="销量" prop="sales" width="80" align="center" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status"
              active-value="0"
              inactive-value="1"
              active-text="上架"
              inactive-text="下架"
              inline-prompt
              @change="handleStatusChange(row, $event)"
            />
          </template>
        </el-table-column>
        <el-table-column label="排序" prop="sortOrder" width="70" align="center" />
        <el-table-column label="创建时间" prop="createTime" width="170" show-overflow-tooltip />
        <el-table-column label="操作" width="200" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" :icon="Edit" @click="handleEditProduct(row)">编辑</el-button>
            <el-button link type="primary" size="small" :icon="View" @click="handleViewProduct(row)">详情</el-button>
            <el-popconfirm
              title="确认删除该商品?"
              confirm-button-text="确认"
              cancel-button-text="取消"
              @confirm="handleDeleteProduct(row)"
            >
              <template #reference>
                <el-button link type="danger" size="small" :icon="Delete">删除</el-button>
              </template>
            </el-popconfirm>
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
      :title="dialogTitle"
      width="900px"
      :close-on-click-modal="false"
      destroy-on-close
      @closed="handleDialogClosed"
    >
      <el-form ref="productFormRef" :model="productForm" :rules="productRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="商品名称" prop="productName">
              <el-input v-model="productForm.productName" placeholder="请输入商品名称" maxlength="50" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品分类" prop="categoryId">
              <el-select v-model="productForm.categoryId" placeholder="请选择商品分类" class="w-full">
                <el-option
                  v-for="item in categoryList"
                  :key="item.categoryId"
                  :label="item.categoryName"
                  :value="item.categoryId"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="商品图片">
          <ImageUpload v-model="productForm.productImage" placeholder="上传商品图片" tip="建议尺寸 400x400，支持 jpg/png，不超过 2MB" />
        </el-form-item>

        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="productForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入商品描述"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="排序" prop="sortOrder">
              <el-input-number
                v-model="productForm.sortOrder"
                :min="0"
                :max="9999"
                :step="1"
                controls-position="right"
                class="w-full"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="标签">
              <el-input v-model="productForm.tag" placeholder="如：新品、热销" maxlength="20" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">规格与SKU</el-divider>

        <SkuEditor ref="skuEditorRef" />
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmitProduct">
            保存
          </el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="categoryDialogVisible" :title="categoryDialogTitle" width="500px" destroy-on-close>
      <el-form ref="categoryFormRef" :model="categoryForm" :rules="categoryRules" label-width="100px">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="categoryForm.categoryName" placeholder="请输入分类名称" maxlength="20" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number
            v-model="categoryForm.sortOrder"
            :min="0"
            :max="9999"
            :step="1"
            controls-position="right"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="categoryDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="categorySubmitLoading" @click="handleSubmitCategory">
            保存
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="MerchantProduct">
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Edit, View, Delete } from '@element-plus/icons-vue'
import ImageUpload from '@/components/ImageUpload/index.vue'
import SkuEditor from '@/components/SkuEditor/index.vue'
import {
  listCategory,
  addCategory,
  updateCategory,
  deleteCategory,
  listProduct,
  getProduct,
  addProduct,
  updateProduct,
  deleteProduct,
  updateProductStatus
} from '@/api/merchant/product'

const productFormRef = ref(null)
const categoryFormRef = ref(null)
const skuEditorRef = ref(null)
const tableLoading = ref(false)
const submitLoading = ref(false)
const categorySubmitLoading = ref(false)

const categoryList = ref([])
const productList = ref([])
const total = ref(0)
const selectedCategory = ref(null)

const dialogVisible = ref(false)
const dialogTitle = computed(() => isEdit.value ? '编辑商品' : '添加商品')
const isEdit = ref(false)
const editProductId = ref(null)

const categoryDialogVisible = ref(false)
const categoryDialogTitle = computed(() => isEditCategory.value ? '编辑分类' : '添加分类')
const isEditCategory = ref(false)
const editCategoryId = ref(null)

const queryForm = reactive({
  productName: '',
  status: '',
  categoryId: null,
  pageNum: 1,
  pageSize: 10
})

const productForm = reactive({
  productName: '',
  categoryId: null,
  productImage: '',
  description: '',
  sortOrder: 0,
  tag: ''
})

const categoryForm = reactive({
  categoryName: '',
  sortOrder: 0
})

const productRules = {
  productName: [
    { required: true, message: '请输入商品名称', trigger: 'blur' },
    { min: 1, max: 50, message: '商品名称长度在1到50个字符之间', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ]
}

const categoryRules = {
  categoryName: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 1, max: 20, message: '分类名称长度在1到20个字符之间', trigger: 'blur' }
  ]
}

function loadCategoryList() {
  listCategory().then(res => {
    categoryList.value = res.data || []
  }).catch(() => {})
}

function handleQuery() {
  tableLoading.value = true
  const params = { ...queryForm }
  if (selectedCategory.value) {
    params.categoryId = selectedCategory.value
  }
  listProduct(params).then(res => {
    productList.value = res.rows || res.data?.rows || []
    total.value = res.total || res.data?.total || 0
    tableLoading.value = false
  }).catch(() => {
    tableLoading.value = false
  })
}

function handleResetQuery() {
  queryForm.productName = ''
  queryForm.status = ''
  selectedCategory.value = null
  queryForm.pageNum = 1
  handleQuery()
}

function handleCategoryFilter(categoryId) {
  if (selectedCategory.value === categoryId) {
    selectedCategory.value = null
  } else {
    selectedCategory.value = categoryId
  }
  queryForm.pageNum = 1
  handleQuery()
}

function handleAddCategory() {
  isEditCategory.value = false
  editCategoryId.value = null
  categoryForm.categoryName = ''
  categoryForm.sortOrder = 0
  categoryDialogVisible.value = true
  nextTick(() => {
    categoryFormRef.value?.resetFields()
  })
}

function handleEditCategory(item) {
  isEditCategory.value = true
  editCategoryId.value = item.categoryId
  categoryForm.categoryName = item.categoryName
  categoryForm.sortOrder = item.sortOrder ?? 0
  categoryDialogVisible.value = true
}

function handleSubmitCategory() {
  categoryFormRef.value?.validate(valid => {
    if (!valid) return
    categorySubmitLoading.value = true
    const apiCall = isEditCategory.value
      ? updateCategory({ categoryId: editCategoryId.value, ...categoryForm })
      : addCategory(categoryForm)

    apiCall.then(() => {
      ElMessage.success(isEditCategory.value ? '分类修改成功' : '分类添加成功')
      categorySubmitLoading.value = false
      categoryDialogVisible.value = false
      loadCategoryList()
    }).catch(() => {
      categorySubmitLoading.value = false
    })
  })
}

function handleDeleteCategory(item) {
  ElMessageBox.confirm(`确认删除分类"${item.categoryName}"？若分类下有商品，可能无法删除。`, '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    deleteCategory(item.categoryId).then(() => {
      ElMessage.success('分类删除成功')
      if (selectedCategory.value === item.categoryId) {
        selectedCategory.value = null
      }
      loadCategoryList()
      handleQuery()
    }).catch(() => {})
  }).catch(() => {})
}

function handleAddProduct() {
  isEdit.value = false
  editProductId.value = null
  resetProductForm()
  dialogVisible.value = true
}

function handleEditProduct(row) {
  isEdit.value = true
  editProductId.value = row.productId
  dialogVisible.value = true
  loadProductDetail(row.productId)
}

function loadProductDetail(productId) {
  getProduct(productId).then(res => {
    const data = res.data || {}
    productForm.productName = data.productName || ''
    productForm.categoryId = data.categoryId || null
    productForm.productImage = data.productImage || ''
    productForm.description = data.description || ''
    productForm.sortOrder = data.sortOrder ?? 0
    productForm.tag = data.tag || ''

    nextTick(() => {
      if (skuEditorRef.value) {
        const skuList = data.skuList || data.skus || []
        const specGroups = data.specGroups || data.specs || []
        if (specGroups.length > 0 || (skuList.length > 0 && skuList[0].specs && skuList[0].specs.length > 0)) {
          skuEditorRef.value.initFromData(skuList, specGroups)
        } else if (skuList.length === 1) {
          skuEditorRef.value.initFromData(skuList, [])
        }
      }
    })
  }).catch(() => {})
}

function handleViewProduct(row) {
  ElMessage.info('商品详情功能：' + row.productName)
}

function handleDeleteProduct(row) {
  deleteProduct(row.productId).then(() => {
    ElMessage.success('商品删除成功')
    handleQuery()
  }).catch(() => {})
}

function handleStatusChange(row, status) {
  const statusText = status === '0' ? '上架' : '下架'
  ElMessageBox.confirm(`确认将"${row.productName}"${statusText}？`, '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    updateProductStatus(row.productId, status).then(() => {
      ElMessage.success(`${statusText}成功`)
      row.status = status
    }).catch(() => {})
  }).catch(() => {})
}

function handleSubmitProduct() {
  productFormRef.value?.validate(valid => {
    if (!valid) return

    const skuData = skuEditorRef.value?.getSkuData() || []
    const specData = skuEditorRef.value?.getSpecGroupsData() || []

    if (skuData.length === 0) {
      ElMessage.warning('请至少填写一个SKU的价格和库存信息')
      return
    }

    const emptySku = skuData.some(s => !s.price && s.price !== 0)
    if (emptySku) {
      ElMessage.warning('请填写所有SKU的价格信息')
      return
    }

    submitLoading.value = true

    const payload = {
      ...productForm,
      skuList: skuData,
      specGroups: specData
    }

    const apiCall = isEdit.value
      ? updateProduct({ productId: editProductId.value, ...payload })
      : addProduct(payload)

    apiCall.then(() => {
      ElMessage.success(isEdit.value ? '商品修改成功' : '商品添加成功')
      submitLoading.value = false
      dialogVisible.value = false
      handleQuery()
    }).catch(() => {
      submitLoading.value = false
    })
  })
}

function handleDialogClosed() {
  resetProductForm()
  productFormRef.value?.resetFields()
}

function resetProductForm() {
  productForm.productName = ''
  productForm.categoryId = null
  productForm.productImage = ''
  productForm.description = ''
  productForm.sortOrder = 0
  productForm.tag = ''
  nextTick(() => {
    skuEditorRef.value?.reset()
  })
}

onMounted(() => {
  loadCategoryList()
  handleQuery()
})
</script>

<style scoped lang="scss">
.app-container {
  padding: 20px;
}

.mb16 {
  margin-bottom: 16px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.category-section {
  .category-tags {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;

    .category-tag-item {
      cursor: pointer;
      font-size: 14px;

      :deep(.el-tag__content) {
        cursor: pointer;
      }
    }
  }
}

.search-form {
  margin-bottom: 16px;
}

.price-cell {
  color: #f56c6c;
  font-weight: 500;
}

.no-image {
  color: #c0c4cc;
  font-size: 12px;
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

.w-full {
  width: 100%;
}
</style>
