<template>
  <div class="register">
    <el-form ref="registerRef" :model="registerForm" :rules="registerRules" class="register-form">
      <h3 class="title">商家注册</h3>
      <el-form-item prop="phone">
        <el-input
          v-model="registerForm.phone"
          type="text"
          size="large"
          auto-complete="off"
          placeholder="手机号"
          maxlength="11"
        >
          <template #prefix><svg-icon icon-class="phone" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>
      <el-form-item prop="password">
        <el-input
          v-model="registerForm.password"
          type="password"
          size="large"
          auto-complete="off"
          placeholder="密码"
          show-password
        >
          <template #prefix><svg-icon icon-class="password" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>
      <el-form-item prop="contactName">
        <el-input
          v-model="registerForm.contactName"
          type="text"
          size="large"
          auto-complete="off"
          placeholder="联系人"
          maxlength="30"
        >
          <template #prefix><svg-icon icon-class="user" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>
      <el-form-item prop="shopName">
        <el-input
          v-model="registerForm.shopName"
          type="text"
          size="large"
          auto-complete="off"
          placeholder="店铺名称"
          maxlength="100"
        >
          <template #prefix><svg-icon icon-class="component" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>
      <el-form-item prop="shopAddress">
        <el-input
          v-model="registerForm.shopAddress"
          type="text"
          size="large"
          auto-complete="off"
          placeholder="店铺地址"
          maxlength="200"
        >
          <template #prefix><svg-icon icon-class="location" class="el-input__icon input-icon" /></template>
        </el-input>
      </el-form-item>
      <el-form-item prop="shopDescription">
        <el-input
          v-model="registerForm.shopDescription"
          type="textarea"
          size="large"
          auto-complete="off"
          placeholder="店铺简介"
          :rows="3"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>
      <el-form-item style="width:100%;">
        <el-button
          :loading="loading"
          size="large"
          type="primary"
          style="width:100%;"
          @click.prevent="handleRegister"
        >
          <span v-if="!loading">注 册</span>
          <span v-else>注 册 中...</span>
        </el-button>
        <div style="float: right; margin-top: 10px;">
          <router-link class="link-type" :to="'/login'">已有账户？去登录</router-link>
        </div>
      </el-form-item>
    </el-form>
    <div class="el-register-footer">
      <span>{{ footerContent }}</span>
    </div>
  </div>
</template>

<script setup>
import { ElMessageBox } from "element-plus"
import { merchantRegister } from "@/api/merchant/auth"
import defaultSettings from '@/settings'

const title = ref('')
const footerContent = defaultSettings.footerContent
const router = useRouter()
const { proxy } = getCurrentInstance()

const registerForm = ref({
  phone: "",
  password: "",
  contactName: "",
  shopName: "",
  shopAddress: "",
  shopDescription: ""
})

const validatePhone = (rule, value, callback) => {
  if (value === "") {
    callback(new Error("请输入手机号"))
  } else if (!/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error("请输入正确的手机号"))
  } else {
    callback()
  }
}

const registerRules = {
  phone: [
    { required: true, trigger: "blur", validator: validatePhone }
  ],
  password: [
    { required: true, trigger: "blur", message: "请输入密码" },
    { min: 6, max: 20, message: "密码长度必须介于 6 和 20 之间", trigger: "blur" }
  ],
  contactName: [
    { required: true, trigger: "blur", message: "请输入联系人姓名" },
    { max: 30, message: "联系人姓名不能超过30个字符", trigger: "blur" }
  ],
  shopName: [
    { required: true, trigger: "blur", message: "请输入店铺名称" },
    { max: 100, message: "店铺名称不能超过100个字符", trigger: "blur" }
  ],
  shopAddress: [
    { required: true, trigger: "blur", message: "请输入店铺地址" },
    { max: 200, message: "店铺地址不能超过200个字符", trigger: "blur" }
  ],
  shopDescription: [
    { required: true, trigger: "blur", message: "请输入店铺简介" },
    { max: 500, message: "店铺简介不能超过500个字符", trigger: "blur" }
  ]
}

const loading = ref(false)

function handleRegister() {
  proxy.$refs.registerRef.validate(valid => {
    if (valid) {
      loading.value = true
      merchantRegister(registerForm.value).then(res => {
        ElMessageBox.alert(
          "恭喜您，商家注册成功！您的店铺已提交审核，请耐心等待。",
          "系统提示",
          {
            type: "success",
          }
        ).then(() => {
          router.push("/login")
        }).catch(() => {})
      }).catch(() => {
        loading.value = false
      })
    }
  })
}
</script>

<style lang='scss' scoped>
.register {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
  background-image: url("../../../assets/images/login-background.jpg");
  background-size: cover;
}
.title {
  margin: 0px auto 30px auto;
  text-align: center;
  color: #707070;
}

.register-form {
  border-radius: 6px;
  background: #ffffff;
  width: 480px;
  padding: 25px 25px 5px 25px;
  .el-input {
    height: 40px;
    input {
      height: 40px;
    }
  }
  .input-icon {
    height: 39px;
    width: 14px;
    margin-left: 0px;
  }
}
.register-tip {
  font-size: 13px;
  text-align: center;
  color: #bfbfbf;
}
.el-register-footer {
  height: 40px;
  line-height: 40px;
  position: fixed;
  bottom: 0;
  width: 100%;
  text-align: center;
  color: #fff;
  font-family: Arial;
  font-size: 12px;
  letter-spacing: 1px;
}
</style>
