<template>
  <div class="favorites-container">
    <el-form :model="queryForm" inline class="search-form">
      <el-form-item label="商品名称">
        <el-input
          v-model="queryForm.keyword"
          placeholder="搜索收藏商品"
          clearable
          @clear="handleQuery"
          @keyup.enter="handleQuery"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="handleQuery">搜索</el-button>
        <el-button :icon="Refresh" @click="handleResetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <div v-if="!isLoggedIn" class="unauthorized-card">
      <el-empty description="请先登录后查看收藏" :image-size="120">
        <template #default>
          <el-button type="primary" @click="handleGoLogin">立即登录</el-button>
        </template>
      </el-empty>
    </div>

    <el-table
      v-else
      v-loading="tableLoading"
      :data="favoriteList"
      border
      stripe
      row-key="favoriteId"
    >
      <el-table-column label="商品图片" width="90" align="center">
        <template #default="{ row }">
          <el-image
            v-if="row.productImage"
            :src="row.productImage"
            fit="cover"
            style="width: 60px; height: 60px; border-radius: 6px;"
            :preview-src-list="[row.productImage]"
            preview-teleported
          />
          <span v-else class="no-image">无图</span>
        </template>
      </el-table-column>
      <el-table-column label="商品名称" prop="productName" min-width="180" show-overflow-tooltip />
      <el-table-column label="商户名称" prop="shopName" min-width="140" show-overflow-tooltip />
      <el-table-column label="价格(元)" width="100" align="right">
        <template #default="{ row }">
          <span class="price-cell">¥{{ (row.price / 100).toFixed(2) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="收藏时间" prop="createTime" width="170" show-overflow-tooltip />
      <el-table-column label="操作" width="140" align="center" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" :icon="View" @click="handleViewProduct(row)">
            查看
          </el-button>
          <el-popconfirm
            title="确认取消收藏？"
            confirm-button-text="确认"
            cancel-button-text="取消"
            @confirm="handleRemoveFavorite(row)"
          >
            <template #reference>
              <el-button link type="danger" size="small" :icon="Delete">取消</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="isLoggedIn" class="pagination-wrap">
      <el-pagination
        v-model:current-page="queryForm.pageNum"
        v-model:page-size="queryForm.pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        background
        @size-change="handleQuery"
        @current-change="handleQuery"
      />
    </div>
  </div>
</template>

<script setup name="ProfileFavorites">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, View, Delete } from '@element-plus/icons-vue'
import { getFavorites, removeFavorite } from '@/api/profile'
import { getToken } from '@/utils/auth'

const tableLoading = ref(false)
const favoriteList = ref([])
const total = ref(0)

const isLoggedIn = ref(!!getToken())

const queryForm = reactive({
  keyword: '',
  pageNum: 1,
  pageSize: 10
})

function handleQuery() {
  if (!isLoggedIn.value) return
  tableLoading.value = true
  const params = { ...queryForm }
  if (!params.keyword) delete params.keyword
  getFavorites(params).then(res => {
    favoriteList.value = res.rows || res.data?.rows || []
    total.value = res.total || res.data?.total || 0
    tableLoading.value = false
  }).catch(() => {
    tableLoading.value = false
  })
}

function handleResetQuery() {
  queryForm.keyword = ''
  queryForm.pageNum = 1
  handleQuery()
}

function handleViewProduct(row) {
  uni.navigateTo({ url: '/pages/product/detail?id=' + row.productId })
}

function handleRemoveFavorite(row) {
  removeFavorite(row.favoriteId || row.id).then(() => {
    ElMessage.success('已取消收藏')
    handleQuery()
  }).catch(() => {})
}

function handleGoLogin() {
  uni.navigateTo({ url: '/pages/login/index' })
}

handleQuery()
</script>

<style scoped lang="scss">
.favorites-container {
  padding: 20px;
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

.unauthorized-card {
  padding: 60px 0;
}
</style>
