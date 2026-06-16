<template>
  <div class="app-container">
    <el-tabs v-model="activeTab" type="border-card">
      <el-tab-pane label="帖子管理" name="post">
        <el-form :model="postQuery" ref="postQueryForm" :inline="true" v-show="postShowSearch" label-width="80px">
          <el-form-item label="帖子标题" prop="title">
            <el-input v-model="postQuery.title" placeholder="请输入帖子标题" clearable @keyup.enter.native="handlePostQuery" />
          </el-form-item>
          <el-form-item label="帖子分类" prop="category">
            <el-select v-model="postQuery.category" placeholder="请选择分类" clearable>
              <el-option v-for="dict in dict.type.ce_post_category" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="postQuery.status" placeholder="请选择状态" clearable>
              <el-option label="正常" value="0" />
              <el-option label="已删除" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="el-icon-search" @click="handlePostQuery">搜索</el-button>
            <el-button icon="el-icon-refresh" @click="resetPostQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <right-toolbar :showSearch.sync="postShowSearch" @queryTable="getPostList" />
        </el-row>

        <el-table v-loading="postLoading" :data="postList" border>
          <el-table-column label="帖子编号" align="center" prop="postId" width="100" />
          <el-table-column label="帖子标题" align="center" prop="title" :show-overflow-tooltip="true" min-width="200" />
          <el-table-column label="发布者" align="center" prop="userName" width="100" />
          <el-table-column label="分类" align="center" prop="category" width="100">
            <template slot-scope="scope">
              <dict-tag :options="dict.type.ce_post_category" :value="scope.row.category" />
            </template>
          </el-table-column>
          <el-table-column label="浏览数" align="center" prop="viewCount" width="80" />
          <el-table-column label="点赞数" align="center" prop="likeCount" width="80" />
          <el-table-column label="评论数" align="center" prop="commentCount" width="80" />
          <el-table-column label="状态" align="center" prop="status" width="80">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.status === '0'" type="success">正常</el-tag>
              <el-tag v-else-if="scope.row.status === '1'" type="danger">已删除</el-tag>
              <el-tag v-else-if="scope.row.status === '2'" type="warning">已屏蔽</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="发布时间" align="center" prop="createTime" width="180" />
          <el-table-column label="操作" align="center" width="100" fixed="right">
            <template slot-scope="scope">
              <el-button
                type="text"
                icon="el-icon-delete"
                style="color: #f56c6c;"
                @click="handlePostDelete(scope.row)"
              >删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="postTotal > 0"
          :total="postTotal"
          :page.sync="postQuery.pageNum"
          :limit.sync="postQuery.pageSize"
          @pagination="getPostList"
        />
      </el-tab-pane>

      <el-tab-pane label="拼单管理" name="groupOrder">
        <el-form :model="groupOrderQuery" ref="groupOrderQueryForm" :inline="true" v-show="groupOrderShowSearch" label-width="80px">
          <el-form-item label="拼单标题" prop="title">
            <el-input v-model="groupOrderQuery.title" placeholder="请输入拼单标题" clearable @keyup.enter.native="handleGroupOrderQuery" />
          </el-form-item>
          <el-form-item label="发起人" prop="creatorName">
            <el-input v-model="groupOrderQuery.creatorName" placeholder="请输入发起人" clearable @keyup.enter.native="handleGroupOrderQuery" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="groupOrderQuery.status" placeholder="请选择状态" clearable>
              <el-option label="进行中" value="0" />
              <el-option label="已完成" value="1" />
              <el-option label="已关闭" value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="el-icon-search" @click="handleGroupOrderQuery">搜索</el-button>
            <el-button icon="el-icon-refresh" @click="resetGroupOrderQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <right-toolbar :showSearch.sync="groupOrderShowSearch" @queryTable="getGroupOrderList" />
        </el-row>

        <el-table v-loading="groupOrderLoading" :data="groupOrderList" border>
          <el-table-column label="拼单编号" align="center" prop="groupOrderId" width="100" />
          <el-table-column label="拼单标题" align="center" prop="title" :show-overflow-tooltip="true" min-width="200" />
          <el-table-column label="店铺" align="center" prop="shopName" width="120" />
          <el-table-column label="发起人" align="center" prop="creatorName" width="100" />
          <el-table-column label="目标人数" align="center" prop="targetCount" width="90" />
          <el-table-column label="已加入" align="center" prop="currentCount" width="80" />
          <el-table-column label="截止时间" align="center" prop="deadline" width="180" />
          <el-table-column label="状态" align="center" prop="status" width="80">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.status === '0'" type="warning">进行中</el-tag>
              <el-tag v-else-if="scope.row.status === '1'" type="success">已完成</el-tag>
              <el-tag v-else-if="scope.row.status === '2'" type="danger">已关闭</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" align="center" prop="createTime" width="180" />
          <el-table-column label="操作" align="center" width="100" fixed="right">
            <template slot-scope="scope">
              <el-button
                v-if="scope.row.status === '0'"
                type="text"
                icon="el-icon-video-pause"
                style="color: #e6a23c;"
                @click="handleGroupOrderClose(scope.row)"
              >关闭</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="groupOrderTotal > 0"
          :total="groupOrderTotal"
          :page.sync="groupOrderQuery.pageNum"
          :limit.sync="groupOrderQuery.pageSize"
          @pagination="getGroupOrderList"
        />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import { listPost, delPost } from "@/api/campus/community"
import { listGroupOrder, closeGroupOrder } from "@/api/campus/community"

export default {
  name: "CampusCommunity",
  dicts: ["ce_post_category"],
  data() {
    return {
      activeTab: "post",
      postShowSearch: true,
      groupOrderShowSearch: true,
      postLoading: false,
      groupOrderLoading: false,
      postList: [],
      postTotal: 0,
      groupOrderList: [],
      groupOrderTotal: 0,
      postQuery: {
        pageNum: 1,
        pageSize: 10,
        title: "",
        category: "",
        status: ""
      },
      groupOrderQuery: {
        pageNum: 1,
        pageSize: 10,
        title: "",
        creatorName: "",
        status: ""
      }
    }
  },
  created() {
    this.getPostList()
  },
  methods: {
    getPostList() {
      this.postLoading = true
      listPost(this.postQuery)
        .then((response) => {
          this.postList = response.rows
          this.postTotal = response.total
          this.postLoading = false
        })
        .catch(() => {
          this.postLoading = false
        })
    },
    handlePostQuery() {
      this.postQuery.pageNum = 1
      this.getPostList()
    },
    resetPostQuery() {
      this.resetForm("postQueryForm")
      this.handlePostQuery()
    },
    handlePostDelete(row) {
      this.$modal
        .confirm("确认删除帖子「" + row.title + "」？")
        .then(function () {
          return delPost(row.postId)
        })
        .then(() => {
          this.$modal.msgSuccess("删除成功")
          this.getPostList()
        })
        .catch(() => {})
    },
    getGroupOrderList() {
      this.groupOrderLoading = true
      listGroupOrder(this.groupOrderQuery)
        .then((response) => {
          this.groupOrderList = response.rows
          this.groupOrderTotal = response.total
          this.groupOrderLoading = false
        })
        .catch(() => {
          this.groupOrderLoading = false
        })
    },
    handleGroupOrderQuery() {
      this.groupOrderQuery.pageNum = 1
      this.getGroupOrderList()
    },
    resetGroupOrderQuery() {
      this.resetForm("groupOrderQueryForm")
      this.handleGroupOrderQuery()
    },
    handleGroupOrderClose(row) {
      this.$modal
        .confirm("确认关闭拼单「" + row.title + "」？")
        .then(function () {
          return closeGroupOrder(row.groupOrderId)
        })
        .then(() => {
          this.$modal.msgSuccess("关闭成功")
          this.getGroupOrderList()
        })
        .catch(() => {})
    }
  }
}
</script>
