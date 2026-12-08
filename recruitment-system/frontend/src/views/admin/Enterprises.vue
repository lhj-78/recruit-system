<template>
  <el-card>
    <template #header>企业管理（{{ list.length }}）</template>
    <el-table :data="list" v-loading="loading" empty-text="暂无企业">
      <el-table-column label="企业名称" min-width="180">
        <template #default="{ row }">{{ row.company?.name || '-' }}</template>
      </el-table-column>
      <el-table-column label="行业" width="120">
        <template #default="{ row }">{{ row.company?.industry || '-' }}</template>
      </el-table-column>
      <el-table-column label="规模" width="110">
        <template #default="{ row }">{{ row.company?.scale || '-' }}</template>
      </el-table-column>
      <el-table-column label="联系人" width="100">
        <template #default="{ row }">{{ row.company?.contact || '-' }}</template>
      </el-table-column>
      <el-table-column label="认证状态" width="110">
        <template #default="{ row }"><el-tag :type="statusType(row.company?.verified || 'pending')">{{ statusText(row.company?.verified || 'pending') }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="applyCount" label="投递数" width="90" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <template v-if="row.company?.verified === 'pending'">
            <el-button size="small" type="success" @click="verify(row.id, 'approved')">通过</el-button>
            <el-button size="small" type="danger" @click="verify(row.id, 'rejected')">拒绝</el-button>
          </template>
          <el-button v-else size="small" @click="verify(row.id, row.company?.verified === 'approved' ? 'rejected' : 'approved')">
            {{ row.company?.verified === 'approved' ? '取消认证' : '重新认证' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import { statusText, statusType } from '../../utils/status'

const list = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    list.value = await request.get('/admin/enterprises')
  } finally {
    loading.value = false
  }
}

async function verify(id, status) {
  await request.put(`/admin/enterprises/${id}/status`, { status })
  ElMessage.success('已处理')
  load()
}

onMounted(load)
</script>
