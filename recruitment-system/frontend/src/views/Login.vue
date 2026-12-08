<template>
  <div class="login-page">
    <el-card class="login-card" shadow="always">
      <div class="brand">
        <div class="logo">招</div>
        <div>
          <h2>学院招聘管理系统</h2>
          <p>求职者 · 企业 · 管理员 一站式招聘平台</p>
        </div>
      </div>

      <el-tabs v-model="tab">
        <el-tab-pane label="登录" name="login">
          <el-form label-position="top">
            <el-form-item label="登录身份">
              <el-radio-group v-model="loginForm.role">
                <el-radio-button value="jobseeker">求职者</el-radio-button>
                <el-radio-button value="enterprise">企业</el-radio-button>
                <el-radio-button value="admin">管理员</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="用户名">
              <el-input v-model="loginForm.username" placeholder="用户名" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="loginForm.password" type="password" show-password placeholder="密码" @keyup.enter="onLogin" />
            </el-form-item>
            <el-button type="primary" class="block" :loading="loading" @click="onLogin">登 录</el-button>
          </el-form>
          <div class="hint">student / student123 · company / company123 · admin / admin123</div>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form label-position="top">
            <el-form-item label="注册身份">
              <el-radio-group v-model="regForm.role">
                <el-radio-button value="jobseeker">求职者</el-radio-button>
                <el-radio-button value="enterprise">企业</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="用户名"><el-input v-model="regForm.username" /></el-form-item>
            <el-form-item label="密码"><el-input v-model="regForm.password" type="password" show-password /></el-form-item>
            <el-form-item label="姓名 / 联系人"><el-input v-model="regForm.name" /></el-form-item>
            <el-form-item label="邮箱"><el-input v-model="regForm.email" /></el-form-item>
            <el-form-item label="手机号"><el-input v-model="regForm.phone" /></el-form-item>
            <el-button type="primary" class="block" :loading="loading" @click="onRegister">注 册</el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'
import { useUserStore } from '../store/user'

const router = useRouter()
const store = useUserStore()
const tab = ref('login')
const loading = ref(false)

const loginForm = reactive({ role: 'jobseeker', username: '', password: '' })
const regForm = reactive({
  role: 'jobseeker', username: '', password: '', name: '', email: '', phone: '',
})

async function onLogin() {
  if (!loginForm.username || !loginForm.password) return ElMessage.warning('请输入用户名和密码')
  loading.value = true
  try {
    const data = await request.post('/auth/login', loginForm)
    store.setLogin(data.token, data.user)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (e) {
    /* 错误已在拦截器提示 */
  } finally {
    loading.value = false
  }
}

async function onRegister() {
  loading.value = true
  try {
    await request.post('/auth/register', regForm)
    ElMessage.success('注册成功，请登录')
    tab.value = 'login'
  } catch (e) {
    /* 错误已在拦截器提示 */
  } finally {
    loading.value = false
  }
}
</script>
