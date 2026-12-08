<template>
  <div>
    <el-card style="margin-bottom:16px">
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>账号信息</span>
          <el-button type="primary" size="small" :loading="savingInfo" @click="saveInfo">保存资料</el-button>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">{{ user?.username }}</el-descriptions-item>
        <el-descriptions-item label="角色">{{ roleLabel }}</el-descriptions-item>
      </el-descriptions>

      <el-form label-width="90px" style="margin-top:20px">
        <el-row :gutter="16">
          <el-col :span="8"><el-form-item label="姓名"><el-input v-model="info.name" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="邮箱"><el-input v-model="info.email" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="手机号"><el-input v-model="info.phone" /></el-form-item></el-col>
        </el-row>
      </el-form>
    </el-card>

    <el-card>
      <template #header>修改密码</template>
      <el-form ref="pwdRef" :model="pwd" :rules="rules" label-width="90px" style="max-width:420px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwd.oldPassword" type="password" show-password autocomplete="off" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwd.newPassword" type="password" show-password autocomplete="off" placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="pwd.confirmPassword" type="password" show-password autocomplete="off" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="savingPwd" @click="submitPwd">确认修改</el-button>
          <el-button @click="resetPwd">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import { useUserStore } from '../../store/user'

const store = useUserStore()
const user = computed(() => store.user)
const roleLabel = computed(() => ({ jobseeker: '求职者', enterprise: '企业', admin: '管理员' }[store.role] || ''))

const savingInfo = ref(false)
const info = reactive({
  name: store.user?.name || '',
  email: store.user?.email || '',
  phone: store.user?.phone || '',
})

async function saveInfo() {
  savingInfo.value = true
  try {
    const u = await request.put('/me/profile', {
      name: info.name,
      email: info.email,
      phone: info.phone,
    })
    store.setUser(u)
    ElMessage.success('资料已保存')
  } finally {
    savingInfo.value = false
  }
}

const pwdRef = ref()
const savingPwd = ref(false)
const pwd = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const rules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '新密码至少 6 位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (_r, v, cb) =>
        v === pwd.newPassword ? cb() : cb(new Error('两次输入的密码不一致')),
      trigger: 'blur',
    },
  ],
}

async function submitPwd() {
  await pwdRef.value.validate()
  savingPwd.value = true
  try {
    await request.put('/me/password', {
      oldPassword: pwd.oldPassword,
      newPassword: pwd.newPassword,
    })
    ElMessage.success('密码修改成功，请重新登录')
    store.logout()
    location.hash = '#/login'
    location.reload()
  } finally {
    savingPwd.value = false
  }
}

function resetPwd() {
  pwdRef.value.resetFields()
  pwd.oldPassword = ''
  pwd.newPassword = ''
  pwd.confirmPassword = ''
}
</script>
