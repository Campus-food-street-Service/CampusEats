<template>
  <div class="app-container">
    <el-tabs v-model="activeTab" type="border-card">
      <el-tab-pane label="帖子管理" name="post">
        <el-form :model="postQuery" ref="postQueryRef" :inline="true" v-show="postShowSearch" label-width="80px">
          <el-form-item label="帖子内容" prop="content">
            <el-input v-model="postQuery.content" placeholder="请输入关键字" clearable @keyup.enter="handlePostQuery" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="postQuery.status" placeholder="请选择状态" clearable>
              <el-option label="已发布" value="PUBLISHED" />
              <el-option label="已删除" value="DELETED" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handlePostQuery">搜索</el-button>
            <el-button @click="resetPostQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <right-toolbar v-model:showSearch="postShowSearch" @queryTable="getPostList" />
        </el-row>

        <el-table v-loading="postLoading" :data="postList" border>
          <el-table-column label="ID" align="center" prop="id" width="80" />
          <el-table-column label="内容" align="center" prop="content" :show-overflow-tooltip="true" min-width="200" />
          <el-table-column label="用户ID" align="center" prop="userId" width="80" />
          <el-table-column label="浏览数" align="center" prop="viewCount" width="80" />
          <el-table-column label="点赞数" align="center" prop="likeCount" width="80" />
          <el-table-column label="状态" align="center" prop="status" width="100">
            <template #default="scope">
              <el-tag v-if="scope.row.status === 'PUBLISHED'" type="success">已发布</el-tag>
              <el-tag v-else type="danger">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="发布时间" align="center" prop="createTime" width="180" />
          <el-table-column label="操作" align="center" width="100" fixed="right">
            <template #default="scope">
              <el-button type="danger" link @click="handlePostDelete(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="postTotal > 0"
          :total="postTotal"
          v-model:page="postQuery.pageNum"
          v-model:limit="postQuery.pageSize"
          @pagination="getPostList"
        />
      </el-tab-pane>

      <el-tab-pane label="拼单管理" name="groupOrder">
        <el-form :model="groupOrderQuery" ref="groupOrderQueryRef" :inline="true" v-show="groupOrderShowSearch" label-width="80px">
          <el-form-item label="拼单标题" prop="title">
            <el-input v-model="groupOrderQuery.title" placeholder="请输入拼单标题" clearable @keyup.enter="handleGroupOrderQuery" />
          </el-form-item>
          <el-form-item label="发起人" prop="creatorName">
            <el-input v-model="groupOrderQuery.creatorName" placeholder="请输入发起人" clearable @keyup.enter="handleGroupOrderQuery" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="groupOrderQuery.status" placeholder="请选择状态" clearable>
              <el-option label="进行中" value="0" />
              <el-option label="已完成" value="1" />
              <el-option label="已关闭" value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleGroupOrderQuery">搜索</el-button>
            <el-button @click="resetGroupOrderQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <right-toolbar v-model:showSearch="groupOrderShowSearch" @queryTable="getGroupOrderList" />
        </el-row>

        <el-table v-loading="groupOrderLoading" :data="groupOrderList" border>
          <el-table-column label="ID" align="center" prop="id" width="80" />
          <el-table-column label="拼单标题" align="center" prop="title" :show-overflow-tooltip="true" min-width="200" />
          <el-table-column label="店铺" align="center" prop="shopName" width="120" />
          <el-table-column label="发起人" align="center" prop="creatorName" width="100" />
          <el-table-column label="目标人数" align="center" prop="targetCount" width="90" />
          <el-table-column label="已加入" align="center" prop="currentCount" width="80" />
          <el-table-column label="截止时间" align="center" prop="deadlineTime" width="180" />
          <el-table-column label="状态" align="center" prop="status" width="100">
            <template #default="scope">
              <el-tag v-if="scope.row.status === '0'" type="warning">进行中</el-tag>
              <el-tag v-else-if="scope.row.status === '1'" type="success">已完成</el-tag>
              <el-tag v-else-if="scope.row.status === '2'" type="danger">已关闭</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" align="center" prop="createTime" width="180" />
          <el-table-column label="操作" align="center" width="100" fixed="right">
            <template #default="scope">
              <el-button
                v-if="scope.row.status === '0'"
                type="warning"
                link
                @click="handleGroupOrderClose(scope.row)"
              >关闭</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="groupOrderTotal > 0"
          :total="groupOrderTotal"
          v-model:page="groupOrderQuery.pageNum"
          v-model:limit="groupOrderQuery.pageSize"
          @pagination="getGroupOrderList"
        />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { listPost, delPost, listGroupOrder, closeGroupOrder } from '@/api/campus/community'
import { ElMessageBox, ElMessage } from 'element-plus'

const activeTab = ref('post')

// ========== 帖子管理 ==========
const postShowSearch = ref(true)
const postLoading = ref(false)
const postList = ref([])
const postTotal = ref(0)
const postQueryRef = ref(null)
const postQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  content: '',
  status: ''
})

function getPostList() {
  postLoading.value = true
  listPost(postQuery).then(response => {
    postList.value = response.rows
    postTotal.value = response.total
  }).finally(() => {
    postLoading.value = false
  })
}

function handlePostQuery() {
  postQuery.pageNum = 1
  getPostList()
}

function resetPostQuery() {
  postQuery.content = ''
  postQuery.status = ''
  handlePostQuery()
}

function handlePostDelete(row) {
  ElMessageBox.confirm('确认删除该帖子？', '提示', { type: 'warning' }).then(() => {
    return delPost(row.id)
  }).then(() => {
    ElMessage.success('删除成功')
    getPostList()
  }).catch(() => {})
}

// ========== 拼单管理 ==========
const groupOrderShowSearch = ref(true)
const groupOrderLoading = ref(false)
const groupOrderList = ref([])
const groupOrderTotal = ref(0)
const groupOrderQueryRef = ref(null)
const groupOrderQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  title: '',
  creatorName: '',
  status: ''
})

function getGroupOrderList() {
  groupOrderLoading.value = true
  listGroupOrder(groupOrderQuery).then(response => {
    groupOrderList.value = response.rows
    groupOrderTotal.value = response.total
  }).finally(() => {
    groupOrderLoading.value = false
  })
}

function handleGroupOrderQuery() {
  groupOrderQuery.pageNum = 1
  getGroupOrderList()
}

function resetGroupOrderQuery() {
  groupOrderQuery.title = ''
  groupOrderQuery.creatorName = ''
  groupOrderQuery.status = ''
  handleGroupOrderQuery()
}

function handleGroupOrderClose(row) {
  ElMessageBox.confirm('确认关闭拼单「' + row.title + '」？', '提示', { type: 'warning' }).then(() => {
    return closeGroupOrder(row.id)
  }).then(() => {
    ElMessage.success('关闭成功')
    getGroupOrderList()
  }).catch(() => {})
}

onMounted(() => {
  getPostList()
})
</script>
