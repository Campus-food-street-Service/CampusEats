<template>
  <div class="profile-container">
    <!-- 未登录状态 -->
    <div v-if="!isLoggedIn" class="unauthorized-card">
      <el-card shadow="hover">
        <div class="unauthorized-content">
          <el-icon class="unauthorized-icon" :size="64"><UserFilled /></el-icon>
          <h3>您还未登录</h3>
          <p class="unauthorized-tip">登录后可查看个人中心</p>
          <el-button type="primary" size="large" round @click="handleGoLogin">立即登录</el-button>
        </div>
      </el-card>
    </div>

    <!-- 已登录状态 -->
    <template v-else>
      <!-- 用户信息卡片 -->
      <el-card shadow="hover" class="user-card" v-loading="profileLoading">
        <div class="user-header">
          <div class="user-avatar-wrap">
            <el-avatar :size="72" :src="profile.avatar">
              <el-icon :size="36"><UserFilled /></el-icon>
            </el-avatar>
            <span v-if="profile.isVerified" class="verified-badge">
              <el-icon><CircleCheckFilled /></el-icon>
            </span>
          </div>
          <div class="user-info">
            <div class="user-name-row">
              <span class="user-name">{{ profile.nickName || '未设置昵称' }}</span>
              <el-tag v-if="profile.isVerified" type="success" size="small" effect="plain">
                <el-icon><CircleCheckFilled /></el-icon> 已认证
              </el-tag>
              <el-tag v-else type="info" size="small" effect="plain">未认证</el-tag>
            </div>
            <div class="user-meta">
              <span class="user-phone">{{ maskPhone(profile.phone) }}</span>
              <span class="user-id">ID: {{ profile.userId || '-' }}</span>
            </div>
          </div>
          <div class="user-edit">
            <el-button :icon="Edit" circle size="small" @click="handleEditProfile" />
          </div>
        </div>
      </el-card>

      <!-- 订单快捷入口 -->
      <el-card shadow="hover" class="order-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">我的订单</span>
            <el-button link type="primary" size="small" @click="handleViewAllOrders">
              查看全部 <el-icon><ArrowRight /></el-icon>
            </el-button>
          </div>
        </template>
        <div class="order-entries">
          <div class="order-entry" v-for="entry in orderEntries" :key="entry.key" @click="handleOrderEntry(entry.key)">
            <el-badge :value="entry.count" :hidden="entry.count === 0" :max="99" class="order-badge">
              <div class="entry-icon">
                <el-icon :size="28">
                  <component :is="entry.icon" />
                </el-icon>
              </div>
            </el-badge>
            <span class="entry-label">{{ entry.label }}</span>
          </div>
        </div>
      </el-card>

      <!-- 功能菜单 -->
      <el-card shadow="hover" class="menu-card">
        <template #header>
          <span class="card-title">常用功能</span>
        </template>
        <div class="menu-list">
          <div class="menu-item" v-for="menu in menuItems" :key="menu.key" @click="handleMenuClick(menu.key)">
            <div class="menu-item-left">
              <el-icon :size="20" :color="menu.color"><component :is="menu.icon" /></el-icon>
              <span class="menu-label">{{ menu.label }}</span>
            </div>
            <div class="menu-item-right">
              <span v-if="menu.extra" class="menu-extra">{{ menu.extra }}</span>
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 退出登录 -->
      <div class="logout-section">
        <el-button type="danger" class="logout-btn" @click="handleLogout" plain>
          <el-icon><SwitchButton /></el-icon> 退出登录
        </el-button>
      </div>
    </template>

    <!-- 编辑资料对话框 -->
    <el-dialog v-model="editVisible" title="编辑资料" width="480px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="80px">
        <el-form-item label="头像">
          <div class="avatar-edit" @click="handleUploadAvatar">
            <el-avatar :size="72" :src="editForm.avatar">
              <el-icon :size="36"><UserFilled /></el-icon>
            </el-avatar>
            <div class="avatar-edit-mask">
              <el-icon :size="24"><Camera /></el-icon>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="昵称" prop="nickName">
          <el-input v-model="editForm.nickName" placeholder="请输入昵称" maxlength="20" show-word-limit />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="editVisible = false">取消</el-button>
          <el-button type="primary" :loading="editLoading" @click="handleSaveProfile">保存</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Profile">
import { ref, reactive, onMounted, markRaw, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  UserFilled, CircleCheckFilled, Edit, ArrowRight,
  Wallet, Clock, Van, Comment, Star, Location, Setting,
  QuestionFilled, Headset, SwitchButton, Camera
} from '@element-plus/icons-vue'
import { getProfile, getOrderCount, updateProfile, logout } from '@/api/profile'
import { getToken, removeToken } from '@/utils/auth'

const isLoggedIn = ref(false)
const profileLoading = ref(false)
const editLoading = ref(false)
const editVisible = ref(false)
const editFormRef = ref(null)

const profile = reactive({
  userId: '',
  nickName: '',
  avatar: '',
  phone: '',
  isVerified: false
})

const orderCounts = reactive({
  pendingPay: 0,
  pendingDeliver: 0,
  delivering: 0,
  comment: 0
})

const orderEntries = computed(() => [
  { key: 'pendingPay', label: '待付款', icon: markRaw(Wallet), count: orderCounts.pendingPay },
  { key: 'pendingDeliver', label: '待配送', icon: markRaw(Clock), count: orderCounts.pendingDeliver },
  { key: 'delivering', label: '配送中', icon: markRaw(Van), count: orderCounts.delivering },
  { key: 'comment', label: '待评价', icon: markRaw(Comment), count: orderCounts.comment }
])

const menuItems = [
  { key: 'favorites', label: '我的收藏', icon: markRaw(Star), color: '#e6a23c' },
  { key: 'address', label: '收货地址', icon: markRaw(Location), color: '#409eff' },
  { key: 'settings', label: '设置', icon: markRaw(Setting), color: '#909399' },
  { key: 'help', label: '帮助中心', icon: markRaw(QuestionFilled), color: '#67c23a' },
  { key: 'feedback', label: '意见反馈', icon: markRaw(Headset), color: '#e040fb' }
]

const editForm = reactive({
  nickName: '',
  avatar: '',
  phone: ''
})

const editRules = {
  nickName: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 1, max: 20, message: '昵称长度在1到20个字符之间', trigger: 'blur' }
  ]
}

function maskPhone(phone) {
  if (!phone) return ''
  return phone.replace(/^(\d{3})\d{4}(\d{4})$/, '$1****$2')
}

function checkLogin() {
  const token = getToken()
  isLoggedIn.value = !!token
  return isLoggedIn.value
}

function loadProfile() {
  if (!checkLogin()) return
  profileLoading.value = true
  getProfile().then(res => {
    const data = res.data || {}
    profile.userId = data.userId || ''
    profile.nickName = data.nickName || ''
    profile.avatar = data.avatar || ''
    profile.phone = data.phone || data.userPhone || ''
    profile.isVerified = data.isVerified === true || data.verifiedStatus === 1
    profileLoading.value = false
  }).catch(() => {
    profileLoading.value = false
  })
}

function loadOrderCount() {
  if (!checkLogin()) return
  getOrderCount().then(res => {
    const data = res.data || {}
    orderCounts.pendingPay = data.pendingPay ?? 0
    orderCounts.pendingDeliver = data.pendingDeliver ?? 0
    orderCounts.delivering = data.delivering ?? 0
    orderCounts.comment = data.comment ?? 0
  }).catch(() => {})
}

function handleGoLogin() {
  uni.navigateTo({ url: '/pages/login/index' })
}

function handleEditProfile() {
  editForm.nickName = profile.nickName
  editForm.avatar = profile.avatar
  editForm.phone = profile.phone
  editVisible.value = true
}

function handleUploadAvatar() {
  ElMessage.info('上传头像功能将在后续版本开放')
}

function handleSaveProfile() {
  editFormRef.value?.validate(valid => {
    if (!valid) return
    editLoading.value = true
    updateProfile({ nickName: editForm.nickName, avatar: editForm.avatar }).then(() => {
      ElMessage.success('保存成功')
      profile.nickName = editForm.nickName
      profile.avatar = editForm.avatar
      editLoading.value = false
      editVisible.value = false
    }).catch(() => {
      editLoading.value = false
    })
  })
}

function handleOrderEntry(key) {
  const query = {}
  if (key === 'pendingPay') query.status = 'pendingPay'
  else if (key === 'pendingDeliver') query.status = 'pendingDeliver'
  else if (key === 'delivering') query.status = 'delivering'
  else if (key === 'comment') query.status = 'comment'

  const queryStr = Object.keys(query).map(k => k + '=' + query[k]).join('&')
  uni.navigateTo({ url: '/pages/order/list?' + queryStr })
}

function handleViewAllOrders() {
  uni.navigateTo({ url: '/pages/order/list' })
}

function handleMenuClick(key) {
  if (key === 'favorites') {
    uni.navigateTo({ url: '/views/profile/favorites' })
  } else if (key === 'settings') {
    uni.navigateTo({ url: '/views/profile/settings' })
  } else if (key === 'address') {
    uni.navigateTo({ url: '/views/profile/address' })
  } else {
    ElMessage.info('功能开发中，敬请期待')
  }
}

function handleLogout() {
  ElMessageBox.confirm('确定要退出登录吗？退出后需要重新登录。', '退出确认', {
    confirmButtonText: '确定退出',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    return logout()
  }).then(() => {
    removeToken()
    isLoggedIn.value = false
    ElMessage.success('已退出登录')
    uni.reLaunch({ url: '/pages/index/index' })
  }).catch(err => {
    if (err !== 'cancel') {
      removeToken()
      isLoggedIn.value = false
    }
  })
}

onMounted(() => {
  loadProfile()
  loadOrderCount()
})
</script>

<style scoped lang="scss">
.profile-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 16px;
}

.unauthorized-card {
  padding-top: 120px;

  .unauthorized-content {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 48px 0;

    .unauthorized-icon {
      color: #c0c4cc;
      margin-bottom: 16px;
    }

    h3 {
      font-size: 18px;
      color: #303133;
      margin: 0 0 8px 0;
    }

    .unauthorized-tip {
      color: #909399;
      font-size: 14px;
      margin: 0 0 24px 0;
    }
  }
}

.user-card {
  margin-bottom: 14px;
  border-radius: 12px;

  .user-header {
    display: flex;
    align-items: center;
    gap: 16px;
  }

  .user-avatar-wrap {
    position: relative;
    flex-shrink: 0;

    .verified-badge {
      position: absolute;
      bottom: 0;
      right: 0;
      color: #67c23a;
      background: #fff;
      border-radius: 50%;
      font-size: 18px;
      line-height: 1;
    }
  }

  .user-info {
    flex: 1;
    min-width: 0;

    .user-name-row {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 8px;
    }

    .user-name {
      font-size: 18px;
      font-weight: 600;
      color: #303133;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .user-meta {
      display: flex;
      gap: 16px;

      .user-phone {
        color: #606266;
        font-size: 14px;
      }

      .user-id {
        color: #909399;
        font-size: 12px;
      }
    }
  }

  .user-edit {
    flex-shrink: 0;
  }
}

.order-card {
  margin-bottom: 14px;
  border-radius: 12px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.order-entries {
  display: flex;
  justify-content: space-around;
  padding: 8px 0;
}

.order-entry {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 8px;
  transition: background 0.2s;

  &:hover {
    background: #f5f7fa;
  }
}

.order-badge {
  :deep(.el-badge__content) {
    font-size: 10px;
    min-width: 16px;
    height: 16px;
    line-height: 16px;
    padding: 0 4px;
  }
}

.entry-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #409eff;
}

.entry-label {
  font-size: 13px;
  color: #606266;
}

.menu-card {
  margin-bottom: 24px;
  border-radius: 12px;
}

.menu-list {
  padding: 0;
}

.menu-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 4px;
  cursor: pointer;
  border-bottom: 1px solid #f0f0f0;
  transition: background 0.2s;

  &:last-child {
    border-bottom: none;
  }

  &:hover {
    background: #f5f7fa;
  }
}

.menu-item-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.menu-label {
  font-size: 15px;
  color: #303133;
}

.menu-item-right {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #c0c4cc;
}

.menu-extra {
  font-size: 13px;
  color: #909399;
}

.logout-section {
  padding: 0 16px;
  margin-bottom: 40px;
}

.logout-btn {
  width: 100%;
  border-radius: 24px;
  height: 44px;
  font-size: 15px;
}

.avatar-edit {
  position: relative;
  cursor: pointer;
  border-radius: 50%;
  overflow: hidden;

  .avatar-edit-mask {
    position: absolute;
    inset: 0;
    background: rgba(0, 0, 0, 0.4);
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    opacity: 0;
    transition: opacity 0.3s;
  }

  &:hover .avatar-edit-mask {
    opacity: 1;
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
