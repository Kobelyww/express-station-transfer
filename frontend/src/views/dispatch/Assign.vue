<template>
  <el-card>
    <template #header><span>任务分配 - 待分配调拨单</span></template>
    <el-table :data="pending" stripe>
      <el-table-column prop="orderNo" label="单号" width="160" />
      <el-table-column prop="fromStationName" label="出发站" />
      <el-table-column prop="toStationName" label="目的站" />
      <el-table-column prop="packageCount" label="包裹数" width="80" />
      <el-table-column prop="createdAt" label="创建时间" width="170" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-select v-model="assignMap[row.id]" placeholder="选择无人车" style="width:120px">
            <el-option v-for="v in idleVehicles" :key="v.id" :label="v.code" :value="v.id" />
          </el-select>
          <el-button type="primary" link @click="assign(row)">分配</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import http from '../../api/http'
import { ElMessage } from 'element-plus'

const orders = ref([])
const vehicles = ref([])
const assignMap = reactive({})
const pending = computed(() => orders.value.filter(o => o.status === 'PENDING_ASSIGN'))
const idleVehicles = computed(() => vehicles.value.filter(v => v.status === 'IDLE'))

async function load() {
  orders.value = await http.get('/transfer-orders')
  vehicles.value = await http.get('/vehicles', { params: { status: '' } })
}
async function assign(row) {
  const vehicleId = assignMap[row.id]
  if (!vehicleId) return ElMessage.warning('请选择无人车')
  await http.post('/tasks/assign', { orderId: row.id, vehicleId })
  ElMessage.success('分配成功，无人车将开始运输')
  load()
}
onMounted(load)
</script>
