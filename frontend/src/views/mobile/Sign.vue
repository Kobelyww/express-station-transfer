<template>
  <div class="mobile-sign">
    <h1>移动签收</h1>
    <p class="sub">到达站点扫码或输入单号确认签收</p>

    <el-input v-model="signToken" placeholder="输入签收码 / 调拨单号" size="large" class="input" />
    <el-button type="primary" size="large" class="btn" @click="confirm('MANUAL')">确认签收</el-button>
    <el-button size="large" class="btn" @click="confirm('MANUAL', true)">异常签收</el-button>

    <el-divider>或输入调拨单号</el-divider>
    <el-input v-model="orderNo" placeholder="调拨单号 TB..." size="large" class="input" />
    <el-button type="success" size="large" class="btn" @click="confirmByOrderNo">按单号签收</el-button>

    <div v-if="orderInfo" class="order-info">
      <p>单号: {{ orderInfo.orderNo }}</p>
      <p>{{ orderInfo.fromStationName }} → {{ orderInfo.toStationName }}</p>
      <p>包裹: {{ orderInfo.packageCount }} 件 | 状态: {{ orderInfo.status }}</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../../stores/user'

const store = useUserStore()
const signToken = ref('')
const orderNo = ref('')
const orderInfo = ref(null)

const http = axios.create({ baseURL: '/api/v1' })
http.interceptors.request.use(c => {
  if (store.token) c.headers.Authorization = `Bearer ${store.token}`
  return c
})

async function loadOrder() {
  if (!signToken.value) return
  const res = await http.get(`/transfer-orders/token/${signToken.value}`)
  if (res.data.code === 200) orderInfo.value = res.data.data
}

async function confirm(method, hasException = false) {
  if (!signToken.value) return ElMessage.warning('请输入签收码')
  const res = await http.post('/sign/confirm', { signToken: signToken.value, signMethod: method, hasException, remark: hasException ? '包裹异常' : '' })
  if (res.data.code === 200) { ElMessage.success('签收成功'); orderInfo.value = null; signToken.value = '' }
  else ElMessage.error(res.data.message)
}

async function confirmByOrderNo() {
  if (!orderNo.value) return ElMessage.warning('请输入单号')
  const res = await http.post('/sign/confirm', { orderNo: orderNo.value, signMethod: 'MANUAL', hasException: false })
  if (res.data.code === 200) { ElMessage.success('签收成功'); orderNo.value = '' }
  else ElMessage.error(res.data.message)
}
</script>

<style scoped>
.mobile-sign {
  min-height: 100vh; padding: 24px; max-width: 480px; margin: 0 auto;
  background: #f5f7fa;
}
h1 { font-size: 22px; margin-bottom: 8px; }
.sub { color: #666; margin-bottom: 24px; font-size: 14px; }
.input { margin-bottom: 16px; }
.btn { width: 100%; height: 48px; margin-bottom: 12px; font-size: 16px; }
.order-info { margin-top: 24px; padding: 16px; background: #fff; border-radius: 8px; line-height: 1.8; }
</style>
