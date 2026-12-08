<template>
  <el-card>
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <span>企业信息</span>
        <el-tag :type="statusType(company.verified || 'pending')">{{ statusText(company.verified || 'pending') }}</el-tag>
      </div>
    </template>

    <el-alert v-if="company.verified === 'rejected'" title="企业认证被拒绝，请修改信息后重新提交。" type="error" show-icon :closable="false" class="mb16" />

    <el-form label-width="130px">
      <el-row :gutter="16">
        <el-col :span="12"><el-form-item label="企业名称"><el-input v-model="form.name" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="统一社会信用代码"><el-input v-model="form.creditCode" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="所属行业"><el-input v-model="form.industry" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="企业规模"><el-input v-model="form.scale" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="公司地址"><el-input v-model="form.address" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="联系人"><el-input v-model="form.contact" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="联系电话"><el-input v-model="form.contactPhone" /></el-form-item></el-col>
        <el-col :span="12"><el-form-item label="联系邮箱"><el-input v-model="form.email" /></el-form-item></el-col>
      </el-row>
      <el-form-item label="企业简介">
        <el-input v-model="form.intro" type="textarea" :rows="3" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="saving" @click="save">保存企业信息</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { reactive, ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import { statusText, statusType } from '../../utils/status'
import { useUserStore } from '../../store/user'

const store = useUserStore()
const saving = ref(false)
const company = computed(() => store.user?.company || {})
const c = company.value

const form = reactive({
  name: c.name || '', creditCode: c.creditCode || '', industry: c.industry || '',
  scale: c.scale || '', address: c.address || '', contact: c.contact || '',
  contactPhone: c.contactPhone || '', email: store.user?.email || '', intro: c.intro || '',
})

async function save() {
  saving.value = true
  try {
    const user = await request.put('/me/company', {
      name: form.name, creditCode: form.creditCode, industry: form.industry, scale: form.scale,
      address: form.address, contact: form.contact, contactPhone: form.contactPhone, intro: form.intro,
    })
    store.setUser(user)
    ElMessage.success('已保存（企业信息变更后需重新认证）')
  } finally {
    saving.value = false
  }
}
</script>
