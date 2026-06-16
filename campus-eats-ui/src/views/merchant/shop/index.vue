<template>
  <div class="app-container">
    <el-form ref="shopFormRef" :model="shopForm" :rules="rules" label-width="100px" v-loading="formLoading">
      <el-row :gutter="20">
        <el-col :span="24">
          <el-card class="mb16">
            <template #header>
              <span>基本信息</span>
            </template>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="店铺名称" prop="shopName">
                  <el-input v-model="shopForm.shopName" placeholder="请输入店铺名称" maxlength="50" show-word-limit />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="店铺分类" prop="category">
                  <el-select v-model="shopForm.category" placeholder="请选择店铺分类" class="w-full">
                    <el-option
                      v-for="item in categoryOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="店铺简介" prop="description">
              <el-input v-model="shopForm.description" type="textarea" :rows="3" placeholder="请输入店铺简介" maxlength="200" show-word-limit />
            </el-form-item>
          </el-card>
        </el-col>

        <el-col :span="24">
          <el-card class="mb16">
            <template #header>
              <span>店铺图片</span>
            </template>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="店铺Logo">
                  <ImageUpload v-model="shopForm.shopLogo" placeholder="上传Logo" tip="建议尺寸 200x200，支持 jpg/png，不超过 2MB" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="店铺封面">
                  <ImageUpload v-model="shopForm.shopCover" placeholder="上传封面" tip="建议尺寸 750x300，支持 jpg/png，不超过 2MB" />
                </el-form-item>
              </el-col>
            </el-row>
          </el-card>
        </el-col>

        <el-col :span="24">
          <el-card class="mb16">
            <template #header>
              <span>联系与地址</span>
            </template>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="联系电话" prop="phone">
                  <el-input v-model="shopForm.phone" placeholder="请输入联系电话" maxlength="20" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="店铺地址" prop="address">
                  <el-input v-model="shopForm.address" placeholder="请输入店铺地址" maxlength="100" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="营业时间" prop="businessHours">
              <el-input v-model="shopForm.businessHours" placeholder="如: 09:00-21:00" maxlength="50" />
            </el-form-item>

            <el-form-item label="店铺公告">
              <el-input v-model="shopForm.announcement" type="textarea" :rows="3" placeholder="请输入店铺公告" maxlength="500" show-word-limit />
            </el-form-item>
          </el-card>
        </el-col>

        <el-col :span="24">
          <el-card class="mb16">
            <template #header>
              <span>配送设置</span>
            </template>

            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="起送价(元)" prop="minPrice">
                  <el-input-number
                    v-model="shopForm.minPrice"
                    :min="0"
                    :precision="2"
                    :step="1"
                    controls-position="right"
                    class="w-full"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="配送费(元)" prop="deliveryFee">
                  <el-input-number
                    v-model="shopForm.deliveryFee"
                    :min="0"
                    :precision="2"
                    :step="0.5"
                    controls-position="right"
                    class="w-full"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="营业状态">
                  <el-switch
                    v-model="shopForm.status"
                    :active-value="1"
                    :inactive-value="0"
                    active-text="营业中"
                    inactive-text="休息中"
                    inline-prompt
                  />
                </el-form-item>
              </el-col>
            </el-row>
          </el-card>
        </el-col>
      </el-row>

      <div class="form-footer">
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading" icon="Check">
          保存
        </el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </el-form>
  </div>
</template>

<script setup name="MerchantShop">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import ImageUpload from '@/components/ImageUpload/index.vue'
import { getMerchantShop as getShop, updateMerchantShop as updateShop } from '@/api/merchant/shop'

const shopFormRef = ref(null)
const formLoading = ref(false)
const submitLoading = ref(false)

const categoryOptions = [
  { label: '中式快餐', value: '中式快餐' },
  { label: '面食', value: '面食' },
  { label: '奶茶饮品', value: '奶茶饮品' },
  { label: '炸鸡小吃', value: '炸鸡小吃' },
  { label: '粉面', value: '粉面' },
  { label: '小吃快餐', value: '小吃快餐' },
  { label: '咖啡', value: '咖啡' },
  { label: '烧烤', value: '烧烤' },
  { label: '火锅', value: '火锅' },
  { label: '日韩料理', value: '日韩料理' },
  { label: '西餐', value: '西餐' },
  { label: '甜品', value: '甜品' }
]

const shopForm = reactive({
  shopId: undefined,
  shopName: '',
  shopLogo: '',
  shopCover: '',
  category: '',
  description: '',
  address: '',
  phone: '',
  businessHours: '',
  minPrice: 0,
  deliveryFee: 0,
  status: 1
})

const rules = {
  shopName: [
    { required: true, message: '请输入店铺名称', trigger: 'blur' },
    { min: 2, max: 50, message: '店铺名称长度在2到50个字符之间', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择店铺分类', trigger: 'change' }
  ],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入店铺地址', trigger: 'blur' }
  ],
  businessHours: [
    { required: true, message: '请输入营业时间', trigger: 'blur' }
  ],
  minPrice: [
    { required: true, message: '请输入起送价', trigger: 'blur' }
  ],
  deliveryFee: [
    { required: true, message: '请输入配送费', trigger: 'blur' }
  ]
}

function loadShop() {
  formLoading.value = true
  getShop().then(res => {
    const d = res.data || {}
    shopForm.shopId = d.id
    shopForm.shopName = d.name || ''
    shopForm.shopLogo = d.logo || ''
    shopForm.shopCover = d.cover || ''
    shopForm.category = d.category || ''
    shopForm.description = d.description || ''
    shopForm.phone = d.phone || ''
    shopForm.address = d.address || ''
    shopForm.businessHours = d.businessHours || ''
    shopForm.minPrice = d.minOrder
    shopForm.deliveryFee = d.deliveryFee
    shopForm.status = d.status
    shopForm.announcement = d.announcement || ''
    formLoading.value = false
  }).catch(() => {
    formLoading.value = false
  })
}

function handleSubmit() {
  shopFormRef.value?.validate(valid => {
    if (!valid) return
    submitLoading.value = true
    const payload = {
      id: shopForm.shopId,
      name: shopForm.shopName,
      logo: shopForm.shopLogo,
      cover: shopForm.shopCover,
      description: shopForm.description,
      phone: shopForm.phone,
      address: shopForm.address,
      businessHours: shopForm.businessHours,
      minOrder: shopForm.minPrice,
      deliveryFee: shopForm.deliveryFee,
      status: shopForm.status,
      announcement: shopForm.announcement
    }
    updateShop(payload).then(() => {
      ElMessage.success('店铺信息修改成功')
      submitLoading.value = false
    }).catch(() => {
      submitLoading.value = false
    })
  })
}

function handleReset() {
  shopFormRef.value?.resetFields()
  loadShop()
}

onMounted(() => {
  loadShop()
})
</script>

<style scoped lang="scss">
.app-container {
  padding: 20px;
}

.mb16 {
  margin-bottom: 16px;
}

.w-full {
  width: 100%;
}

.form-footer {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding: 24px 0;
  background: #fff;
  border-radius: 4px;
}
</style>
