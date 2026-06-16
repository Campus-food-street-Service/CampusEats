<template>
  <div class="settings-container">
    <el-card shadow="never" class="settings-section">
      <template #header>
        <span class="section-title">账号安全</span>
      </template>
      <div class="settings-list">
        <div class="settings-item" @click="handleChangePhone">
          <div class="settings-item-left">
            <span class="settings-label">手机号</span>
          </div>
          <div class="settings-item-right">
            <span class="settings-value">{{ maskPhone(profilePhone) }}</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
        <div class="settings-item" @click="handleChangePassword">
          <div class="settings-item-left">
            <span class="settings-label">修改密码</span>
          </div>
          <div class="settings-item-right">
            <span class="settings-value"></span>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
        <div class="settings-item" @click="handleVerifyAccount">
          <div class="settings-item-left">
            <span class="settings-label">实名认证</span>
          </div>
          <div class="settings-item-right">
            <el-tag v-if="isVerified" type="success" size="small">已认证</el-tag>
            <el-tag v-else type="warning" size="small">未认证</el-tag>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="settings-section">
      <template #header>
        <span class="section-title">通知设置</span>
      </template>
      <div class="settings-list">
        <div class="settings-item">
          <div class="settings-item-left">
            <span class="settings-label">消息推送</span>
          </div>
          <div class="settings-item-right">
            <el-switch v-model="notificationSettings.push" @change="handleSaveNotification" />
          </div>
        </div>
        <div class="settings-item">
          <div class="settings-item-left">
            <span class="settings-label">订单提醒</span>
          </div>
          <div class="settings-item-right">
            <el-switch v-model="notificationSettings.order" @change="handleSaveNotification" />
          </div>
        </div>
        <div class="settings-item">
          <div class="settings-item-left">
            <span class="settings-label">活动通知</span>
          </div>
          <div class="settings-item-right">
            <el-switch v-model="notificationSettings.activity" @change="handleSaveNotification" />
          </div>
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="settings-section">
      <template #header>
        <span class="section-title">其他</span>
      </template>
      <div class="settings-list">
        <div class="settings-item" @click="handleClearCache">
          <div class="settings-item-left">
            <span class="settings-label">清除缓存</span>
          </div>
          <div class="settings-item-right">
            <span class="settings-value">{{ cacheSize }}</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
        <div class="settings-item" @click="handleAbout">
          <div class="settings-item-left">
            <span class="settings-label">关于我们</span>
          </div>
          <div class="settings-item-right">
            <span class="settings-value">v1.0.0</span>
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>
    </el-card>

    <div class="logout-section">
      <el-button type="danger" class="logout-btn" @click="handleLogout" plain>
        <el-icon><SwitchButton /></el-icon> 退出登录
      </el-button>
    </div>
  </div>
</template>

<script setup name="ProfileSettings">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowRight, SwitchButton } from '@element-plus/icons-vue'
import { getProfile, logout } from '@/api/profile'
import { getToken, removeToken } from '@/utils/auth'

const profilePhone = ref('')
const isVerified = ref(false)
const cacheSize = ref('2.5 MB')

const notificationSettings = reactive({
  push: true,
  order: true,
  activity: false
})

function maskPhone(phone) {
  if (!phone) return ''
  return phone.replace(/^(\d{3})\d{4}(\d{4})$/, '$1****$2')
}

function loadProfile() {
  const token = getToken()
  if (!token) return
  getProfile().then(res => {
    const data = res.data || {}
    profilePhone.value = data.phone || data.userPhone || ''
    isVerified.value = data.isVerified === true || data.verifiedStatus === 1
  }).catch(() => {})
}

function handleChangePhone() {
  ElMessage.info('修改手机号功能将在后续版本开放')
}

function handleChangePassword() {
  uni.navigateTo({ url: '/views/profile/changePassword' })
}

function handleVerifyAccount() {
  if (isVerified.value) {
    ElMessage.info('您已完成实名认证')
  } else {
    uni.navigateTo({ url: '/views/profile/verifyAccount' })
  }
}

function handleSaveNotification() {
  ElMessage.success('已保存通知设置')
}

function handleClearCache() {
  ElMessageBox.confirm('确定要清除应用缓存吗？清除后图片等数据需要重新加载。', '清除缓存', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('缓存清除成功')
    cacheSize.value = '0 KB'
  }).catch(() => {})
}

function handleAbout() {
  ElMessageBox.alert(
    '<div style="text-align:center;line-height:2;">' +
    '<h3>CampusEats 校园外卖</h3>' +
    '<p>版本：v1.0.0</p>' +
    '<p>为校园师生提供便捷的外卖服务</p>' +
    '</div>',
    '关于我们',
    {
      dangerouslyUseHTMLString: true,
      confirmButtonText: '知道了'
    }
  )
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
    ElMessage.success('已退出登录')
    uni.reLaunch({ url: '/pages/index/index' })
  }).catch(err => {
    if (err !== 'cancel') {
      removeToken()
    }
  })
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped lang="scss">
.settings-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 16px;
}

.settings-section {
  margin-bottom: 14px;
  border-radius: 12px;

  :deep(.el-card__header) {
    padding: 14px 16px 8px;
    border-bottom: none;
  }

  :deep(.el-card__body) {
    padding: 0 16px 8px;
  }
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #909399;
}

.settings-list {
  background: #fff;
}

.settings-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 0;
  border-bottom: 1px solid #f0f0f0;

  &:last-child {
    border-bottom: none;
  }

  &.clickable {
    cursor: pointer;
  }
}

.settings-item-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.settings-label {
  font-size: 15px;
  color: #303133;
}

.settings-item-right {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #c0c4cc;
}

.settings-value {
  font-size: 14px;
  color: #909399;
}

.logout-section {
  padding: 24px 0;
  margin-bottom: 40px;
}

.logout-btn {
  width: 100%;
  border-radius: 24px;
  height: 44px;
  font-size: 15px;
}
</style>
