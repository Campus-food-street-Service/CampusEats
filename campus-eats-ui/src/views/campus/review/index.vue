<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="店铺" prop="shopId">
        <el-select v-model="queryParams.shopId" placeholder="选择店铺" clearable style="width: 200px">
          <el-option v-for="s in shopOptions" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="评分" prop="rating">
        <el-select v-model="queryParams.rating" placeholder="选择评分" clearable style="width: 120px">
          <el-option v-for="i in 5" :key="i" :label="i + '星'" :value="i" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="handleQuery">搜索</el-button>
        <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="reviewList" border>
      <el-table-column label="ID" align="center" prop="id" width="70" />
      <el-table-column label="订单ID" align="center" prop="orderId" width="80" />
      <el-table-column label="用户ID" align="center" prop="userId" width="80" />
      <el-table-column label="店铺ID" align="center" prop="shopId" width="80" />
      <el-table-column label="评分" align="center" width="120">
        <template #default="scope">
          <el-rate v-model="scope.row.rating" disabled />
        </template>
      </el-table-column>
      <el-table-column label="评价内容" align="center" prop="content" min-width="200" :show-overflow-tooltip="true" />
      <el-table-column label="图片" align="center" width="120">
        <template #default="scope">
          <template v-if="parseImages(scope.row.images).length > 0">
            <el-image
              v-for="(img, idx) in parseImages(scope.row.images).slice(0, 3)"
              :key="idx"
              :src="img"
              style="width: 30px; height: 30px; margin-right: 4px;"
              fit="cover"
              :preview-src-list="parseImages(scope.row.images)"
              preview-teleported
            />
            <span v-if="parseImages(scope.row.images).length > 3">+{{ parseImages(scope.row.images).length - 3 }}</span>
          </template>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="评价时间" align="center" prop="createTime" width="170" />
      <el-table-column label="操作" align="center" width="80">
        <template #default="scope">
          <el-button type="danger" link @click="handleDelete(scope.row)">删除</el-button>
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
  </div>
</template>

<script setup name="CampusReview">
import { ref, reactive, onMounted, getCurrentInstance } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'

const { proxy } = getCurrentInstance()
const loading = ref(false)
const showSearch = ref(true)
const reviewList = ref([])
const total = ref(0)
const shopOptions = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  shopId: undefined,
  rating: undefined
})

function getList() {
  loading.value = true
  request({ url: '/campus/review/list', method: 'get', params: queryParams }).then(res => {
    reviewList.value = res.rows || []
    total.value = res.total || 0
  }).finally(() => { loading.value = false })
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.shopId = undefined
  queryParams.rating = undefined
  handleQuery()
}

function handleDelete(row) {
  proxy.$modal.confirm('确认删除该评价？').then(() => {
    return request({ url: '/campus/review/' + row.id, method: 'delete' })
  }).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getList()
  }).catch(() => {})
}

function parseImages(images) {
  if (!images) return []
  try { return JSON.parse(images) } catch (e) { return [] }
}

function loadShops() {
  request({ url: '/campus/shop/list', method: 'get', params: { pageSize: 100 } }).then(res => {
    shopOptions.value = res.rows || []
  })
}

onMounted(() => {
  loadShops()
  getList()
})
</script>
