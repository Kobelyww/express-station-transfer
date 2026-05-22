<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">无人车调拨系统</div>
      <el-menu :default-active="$route.path" router background-color="#1d2b3a" text-color="#fff" active-text-color="#409eff">
        <el-menu-item v-if="isStation" index="/station/orders"><el-icon><Document /></el-icon>调拨单管理</el-menu-item>
        <el-sub-menu v-if="isDispatch" index="dispatch">
          <template #title><el-icon><Box /></el-icon>调度中心</template>
          <el-menu-item index="/dispatch/vehicles">无人车管理</el-menu-item>
          <el-menu-item index="/dispatch/assign">任务分配</el-menu-item>
          <el-menu-item index="/dispatch/monitor">运输监控</el-menu-item>
        </el-sub-menu>
        <el-sub-menu v-if="isAdmin || isDispatch" index="stats">
          <template #title><el-icon><DataAnalysis /></el-icon>统计分析</template>
          <el-menu-item index="/stats/ledger">调拨台账</el-menu-item>
          <el-menu-item index="/stats/dashboard">指标看板</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/mobile/sign"><el-icon><Iphone /></el-icon>移动签收</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span>{{ user?.realName }} ({{ roleLabel }})</span>
        <el-button type="danger" link @click="logout">退出</el-button>
      </el-header>
      <el-main><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const store = useUserStore()
const router = useRouter()
const user = computed(() => store.user)
const isStation = computed(() => ['STATION', 'ADMIN'].includes(store.user?.role))
const isDispatch = computed(() => ['DISPATCH', 'ADMIN'].includes(store.user?.role))
const isAdmin = computed(() => store.user?.role === 'ADMIN')
const roleLabel = computed(() => ({ STATION: '站点', DISPATCH: '调度', ADMIN: '管理员' }[store.user?.role] || ''))

function logout() {
  store.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #1d2b3a; }
.logo { color: #fff; padding: 20px; font-weight: bold; font-size: 14px; border-bottom: 1px solid #334; }
.header { display: flex; justify-content: space-between; align-items: center; background: #fff; border-bottom: 1px solid #eee; }
</style>
