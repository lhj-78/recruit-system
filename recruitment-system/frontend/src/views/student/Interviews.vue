<template>
  <el-card>
    <template #header>面试通知</template>
    <el-empty v-if="!list.length" description="暂无面试通知" />
    <div v-for="i in list" :key="i.id" class="job-card" style="cursor:default;margin-bottom:12px">
      <div style="display:flex;justify-content:space-between;align-items:center">
        <div class="title">{{ i.jobTitle }}</div>
        <el-tag :type="statusType(i.status)">{{ statusText(i.status) }}</el-tag>
      </div>
      <div class="company">{{ i.companyName }} · {{ i.round || '第一轮' }}</div>
      <p style="margin:8px 0 0">时间：{{ i.interviewTime || '-' }}</p>
      <p style="margin:4px 0 0">方式：{{ typeText(i.type) }} {{ i.address ? '· ' + i.address : '' }}</p>
      <div v-if="i.status === 'pending'" style="margin-top:12px">
        <el-button type="success" size="small" @click="confirm(i.id, true)">确认参加</el-button>
        <el-button type="danger" size="small" @click="confirm(i.id, false)">拒绝</el-button>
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

function typeText(t) {
  return { online: '线上', offline: '线下' }[t] || t || '-'
}

async function load() {
  list.value = await request.get('/student/interviews')
}

async function confirm(id, ok) {
  await request.post(`/interviews/${id}/confirm`, { confirm: ok })
  ElMessage.success(ok ? '已确认参加' : '已拒绝')
  load()
}

onMounted(load)
</script>
