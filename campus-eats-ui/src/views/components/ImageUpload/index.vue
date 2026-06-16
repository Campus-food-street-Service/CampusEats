<template>
  <div class="image-upload-widget">
    <el-upload
      class="image-uploader"
      :action="uploadUrl"
      :headers="uploadHeaders"
      :show-file-list="false"
      :before-upload="beforeUpload"
      :on-success="handleSuccess"
      :on-error="handleError"
      :disabled="disabled"
      accept=".jpg,.jpeg,.png"
      name="file"
    >
      <div class="upload-trigger" :class="{ 'has-image': modelValue }">
        <img v-if="modelValue" :src="modelValue" class="upload-preview" />
        <div v-else class="upload-placeholder">
          <el-icon class="upload-icon"><Plus /></el-icon>
          <span class="upload-text">{{ placeholder }}</span>
        </div>
        <div v-if="modelValue && !disabled" class="upload-mask">
          <el-icon class="mask-icon"><Edit /></el-icon>
          <span>重新上传</span>
        </div>
      </div>
    </el-upload>
    <div v-if="tip" class="upload-tip">{{ tip }}</div>
  </div>
</template>

<script setup name="ImageUpload">
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Edit } from '@element-plus/icons-vue'
import { getToken } from '@/utils/auth'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  disabled: {
    type: Boolean,
    default: false
  },
  placeholder: {
    type: String,
    default: '点击上传'
  },
  tip: {
    type: String,
    default: ''
  },
  maxSize: {
    type: Number,
    default: 2
  }
})

const emit = defineEmits(['update:modelValue'])

const uploadUrl = computed(() => {
  return import.meta.env.VITE_APP_BASE_API + '/common/upload'
})

const uploadHeaders = computed(() => {
  return {
    Authorization: 'Bearer ' + getToken()
  }
})

function beforeUpload(file) {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
  if (!isImage) {
    ElMessage.error('只允许上传 JPG/PNG 格式的图片')
    return false
  }

  const isLimit = file.size / 1024 / 1024 < props.maxSize
  if (!isLimit) {
    ElMessage.error(`图片大小不能超过 ${props.maxSize}MB`)
    return false
  }

  return true
}

function handleSuccess(response) {
  if (response.code === 200) {
    const url = response.data?.url || response.url || response.data
    emit('update:modelValue', url)
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.msg || '上传失败')
  }
}

function handleError() {
  ElMessage.error('图片上传失败，请检查网络后重试')
}
</script>

<style scoped lang="scss">
.image-upload-widget {
  display: inline-block;
}

.image-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    overflow: hidden;

    &:hover {
      border-color: #409eff;
    }
  }
}

.upload-trigger {
  width: 148px;
  height: 148px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;

  &.has-image {
    border-style: solid;
  }
}

.upload-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #8c939d;
}

.upload-icon {
  font-size: 28px;
  margin-bottom: 4px;
}

.upload-text {
  font-size: 12px;
}

.upload-mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  font-size: 13px;

  .mask-icon {
    font-size: 20px;
    margin-bottom: 2px;
  }

  .upload-trigger:hover & {
    opacity: 1;
  }
}

.upload-tip {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}
</style>
