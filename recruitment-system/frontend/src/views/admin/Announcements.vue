<template>
  <el-card>
    <template #header>
      <div style="display:flex;justify-content:space-between;align-items:center">
        <span>公告管理</span>
        <el-button type="primary" size="small" @click="openForm()">+ 发布公告</el-button>
      </div>
    </template>

    <el-empty v-if="!list.length" description="暂无公告" />
    <div v-for="a in list" :key="a.id" style="border:1px solid #e6eaf2;border-radius:10px;padding:14px;margin-bottom:12px">
      <div style="display:flex;justify-content:space-between;align-items:center">
        <strong>{{ a.title }}</strong>
        <div>
          <el-button size="small" @click="openForm(a)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(a)">删除</el-button>
        </div>
      </div>
      <div class="text-muted" style="font-size:12px;margin:6px 0">{{ a.createdAt }}</div>
      <p style="line-height:1.7;color:#444">{{ a.content }}</p>
    </div>

    <el-dialog v-model="formVisible" :title="form.id ? '编辑公告' : '发布公告'" width="520px">
      <el-form label-width="60px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const list = ref([])
const formVisible = ref(false)
const form = reactive({ id: null, title: '', content: '' })

async function load() {
  list.value = await request.get('/announcements')
}

function openForm(a) {
  Object.assign(form, { id: a?.id || null, title: a?.title || '', content: a?.content || '' })
  formVisible.value = true
}

async function save() {
  if (form.id) await request.put(`/admin/announcements/${form.id}`, { title: form.title, content: form.content })
  else await request.post('/admin/announcements', { title: form.title, content: form.content })
  ElMessage.success('已保存')
  formVisible.value = false
  load()
}

async function remove(a) {
  await ElMessageBox.confirm('确定删除该公告？', '提示', { type: 'warning' })
  await request.delete(`/admin/announcements/${a.id}`)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
