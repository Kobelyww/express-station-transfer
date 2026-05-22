<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>调拨台账</span>
        <el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD" start-placeholder="开始" end-placeholder="结束" />
        <el-button type="primary" @click="load">查询</el-button>
      </div>
    </template>
    <el-table :data="ledger" stripe>
      <el-table-column prop="orderNo" label="单号" width="160" />
      <el-table-column prop="fromStationName" label="出发站" />
      <el-table-column prop="toStationName" label="目的站" />
      <el-table-column prop="packageCount" label="包裹数" width="80" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column prop="vehicleCode" label="无人车" width="100" />
      <el-table-column prop="createdAt" label="创建时间" width="170" />
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import http from '../../api/http'

const ledger = ref([])
const dateRange = ref(null)

async function load() {
  const params = {}
  if (dateRange.value) { params.start = dateRange.value[0]; params.end = dateRange.value[1] }
  ledger.value = await http.get('/stats/ledger', { params })
}
onMounted(load)
</script>

<style scoped>
.card-header { display: flex; gap: 12px; align-items: center; }
</style>
