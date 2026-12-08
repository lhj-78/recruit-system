<template>
  <el-card>
    <template #header>我的 Offer</template>
    <el-empty v-if="!list.length" description="暂无 Offer" />
    <div v-for="o in list" :key="o.id" class="job-card" style="cursor:default;margin-bottom:12px">
      <div style="display:flex;justify-content:space-between;align-items:center">
        <div class="title">{{ o.jobTitle }}</div>
        <el-tag :type="statusType(o.status)">{{ statusText(o.status) }}</el-tag>
      </div>
      <div class="company">{{ o.companyName }}</div>
      <p style="margin:8px 0 0">薪资：<span class="salary">{{ o.salary || '面议' }}</span></p>
      <p v-if="o.description" style="margin:4px 0 0;color:#555">{{ o.description }}</p>
      <div v-if="o.status === 'pending'" style="margin-top:12px">
        <el-button type="success" size="small" @click="accept(o.id, true)">接受 Offer</el-button>
        <el-button type="danger" size="small" @click="accept(o.id, false)">拒绝</el-button>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '../../utils/request'
import { statusText, statusType } from '../../utils/status'

const list = ref([])

async function load() {
  list.value = await request.get('/student/offers')
}

async function accept(id, ok) {
  await request.post(`/offers/${id}/accept`, { accept: ok })
  ElMessage.success(ok ? '已接受 Offer，恭喜！' : '已拒绝 Offer')
  load()
}

onMounted(load)
</script>
