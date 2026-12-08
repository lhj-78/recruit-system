<template>
  <div v-if="isJobseeker" class="top-layout">
    <div class="top-header">
      <div class="top-header-inner">
        <div class="brand">
          <div class="logo">招</div>
          <div>
            <div class="brand-title">招聘管理系统</div>
            <div class="brand-sub">Campus Recruitment</div>
          </div>
        </div>

        <el-menu mode="horizontal" :default-active="active" class="top-menu" @select="onSelect">
          <el-menu-item v-for="m in menus" :key="m.key" :index="m.key">
            <el-icon><component :is="m.icon" /></el-icon>
            <span>{{ m.label }}</span>
          </el-menu-item>
        </el-menu>

        <div class="header-right">
          <div class="avatar">{{ avatarText }}</div>
          <div class="user-info">
            <div class="user-name">{{ user?.name }}</div>
            <div class="user-role">{{ roleLabel }}</div>
          </div>
          <el-button text @click="onLogout">退出登录</el-button>
        </div>
      </div>
    </div>

    <el-main class="main">
      <div class="page-container">
        <component :is="currentComponent" />
      </div>
    </el-main>
  </div>

  <el-container v-else class="layout">
    <el-aside width="224px" class="aside">
      <div class="brand">
        <div class="logo">招</div>
        <div>
          <div class="brand-title">招聘管理系统</div>
          <div class="brand-sub">Campus Recruitment</div>
        </div>
      </div>

      <div class="center-label">{{ centerLabel }}</div>

      <el-menu :default-active="active" class="menu" @select="onSelect">
        <el-menu-item v-for="m in menus" :key="m.key" :index="m.key">
          <el-icon><component :is="m.icon" /></el-icon>
          <span>{{ m.label }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header" height="64px">
        <span class="page-title">{{ pageTitle }}</span>
        <div class="header-right">
          <div class="avatar">{{ avatarText }}</div>
          <div class="user-info">
            <div class="user-name">{{ user?.name }}</div>
            <div class="user-role">{{ roleLabel }}</div>
          </div>
          <el-button text @click="onLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <component :is="currentComponent" />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { useUiStore } from '../store/ui'

import StudentJobs from '../views/student/Jobs.vue'
import StudentApplications from '../views/student/Applications.vue'
import StudentInterviews from '../views/student/Interviews.vue'
import StudentOffers from '../views/student/Offers.vue'
import StudentResume from '../views/student/Resume.vue'
import EnterpriseJobs from '../views/enterprise/Jobs.vue'
import EnterpriseApplications from '../views/enterprise/Applications.vue'
import EnterpriseInterviews from '../views/enterprise/Interviews.vue'
import EnterpriseOffers from '../views/enterprise/Offers.vue'
import EnterpriseCompany from '../views/enterprise/Company.vue'
import AdminDashboard from '../views/admin/Dashboard.vue'
import AdminEnterprises from '../views/admin/Enterprises.vue'
import AdminStudents from '../views/admin/Students.vue'
import AdminJobs from '../views/admin/Jobs.vue'
import AdminAnnouncements from '../views/admin/Announcements.vue'
import Announcements from '../views/common/Announcements.vue'
import Profile from '../views/common/Profile.vue'

const store = useUserStore()
const ui = useUiStore()
const router = useRouter()
const user = computed(() => store.user)
const role = computed(() => store.role)
const isJobseeker = computed(() => role.value === 'jobseeker')

const MENU = {
  jobseeker: [
    { key: 'jobs', label: '职位大厅', comp: StudentJobs, icon: 'Search' },
    { key: 'applications', label: '我的投递', comp: StudentApplications, icon: 'Document' },
    { key: 'interviews', label: '面试通知', comp: StudentInterviews, icon: 'Calendar' },
    { key: 'offers', label: '我的 Offer', comp: StudentOffers, icon: 'Trophy' },
    { key: 'resume', label: '我的简历', comp: StudentResume, icon: 'Tickets' },
    { key: 'announcements', label: '公告', comp: Announcements, icon: 'Bell' },
    { key: 'profile', label: '个人中心', comp: Profile, icon: 'User' },
  ],
  enterprise: [
    { key: 'jobs', label: '职位管理', comp: EnterpriseJobs, icon: 'Suitcase' },
    { key: 'applications', label: '收到的简历', comp: EnterpriseApplications, icon: 'Document' },
    { key: 'interviews', label: '面试管理', comp: EnterpriseInterviews, icon: 'Calendar' },
    { key: 'offers', label: 'Offer 管理', comp: EnterpriseOffers, icon: 'Medal' },
    { key: 'company', label: '企业信息', comp: EnterpriseCompany, icon: 'OfficeBuilding' },
    { key: 'announcements', label: '公告', comp: Announcements, icon: 'Bell' },
    { key: 'profile', label: '个人中心', comp: Profile, icon: 'User' },
  ],
  admin: [
    { key: 'dashboard', label: '数据看板', comp: AdminDashboard, icon: 'DataLine' },
    { key: 'enterprises', label: '企业管理', comp: AdminEnterprises, icon: 'OfficeBuilding' },
    { key: 'students', label: '求职者管理', comp: AdminStudents, icon: 'UserFilled' },
    { key: 'jobs', label: '职位审核', comp: AdminJobs, icon: 'Files' },
    { key: 'announcements', label: '公告管理', comp: AdminAnnouncements, icon: 'Bell' },
    { key: 'profile', label: '个人中心', comp: Profile, icon: 'User' },
  ],
}

const menus = computed(() => MENU[role.value] || [])
const active = computed(() => ui.active || menus.value[0]?.key || '')
const currentComponent = computed(() => menus.value.find((m) => m.key === active.value)?.comp)
const pageTitle = computed(() => menus.value.find((m) => m.key === active.value)?.label || '')
const roleLabel = computed(() => ({ jobseeker: '求职者', enterprise: '企业', admin: '管理员' }[role.value] || ''))
const centerLabel = computed(() => ({ jobseeker: '求职者中心', enterprise: '企业管理中心', admin: '平台管理中心' }[role.value] || ''))
const avatarText = computed(() => (user.value?.name || user.value?.username || 'U').slice(0, 1))

function onSelect(key) {
  ui.setActive(key)
}
function onLogout() {
  store.logout()
  router.push('/login')
}
</script>
