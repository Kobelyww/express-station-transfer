<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2>无人车包裹分发汇聚管理系统</h2>
      <p class="sub">乡镇快递站点调拨管理平台</p>
      <el-form :model="form" @submit.prevent="login">
        <el-form-item><el-input v-model="form.username" placeholder="用户名" prefix-icon="User" /></el-form-item>
        <el-form-item><el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" show-password /></el-form-item>
        <el-button type="primary" native-type="submit" style="width:100%">登 录</el-button>
      </el-form>
      <div class="hints">
        <p>演示账号：station_a / dispatcher / station_b / admin</p>
        <p>密码均为：123456</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api/http'
import { useUserStore } from '../stores/user'

const router = useRouter()
const store = useUserStore()
const form = reactive({ username: 'station_a', password: '123456' })

async function login() {
  const data = await http.post('/auth/login', form)
  store.setLogin(data)
  if (data.role === 'STATION') router.push('/station/orders')
  else if (data.role === 'DISPATCH') router.push('/dispatch/assign')
  else router.push('/stats/dashboard')
}
</script>

<style scoped>
.login-page { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg, #1d2b3a, #409eff); }
.login-card { width: 400px; padding: 20px; }
h2 { text-align: center; margin-bottom: 8px; }
.sub { text-align: center; color: #888; margin-bottom: 24px; font-size: 13px; }
.hints { margin-top: 16px; font-size: 12px; color: #999; line-height: 1.6; }
</style>
