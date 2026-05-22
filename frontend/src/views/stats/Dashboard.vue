<template>
  <div>
    <el-row :gutter="16" class="kpi-row">
      <el-col :span="6"><el-statistic title="调拨单总数" :value="kpi.totalOrders" /></el-col>
      <el-col :span="6"><el-statistic title="已完成签收" :value="kpi.signedOrders" /></el-col>
      <el-col :span="6"><el-statistic title="完成率" :value="kpi.completionRate" suffix="%" :precision="1" /></el-col>
      <el-col :span="6"><el-statistic title="错发率" :value="kpi.errorRate" suffix="%" :precision="1" /></el-col>
    </el-row>
    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="12"><div ref="chart1" class="chart"></div></el-col>
      <el-col :span="12"><div ref="chart2" class="chart"></div></el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import http from '../../api/http'

const kpi = ref({ totalOrders: 0, signedOrders: 0, completionRate: 0, errorRate: 0, avgHours: 0 })
const chart1 = ref(null)
const chart2 = ref(null)

onMounted(async () => {
  kpi.value = await http.get('/stats/kpi')
  const c1 = echarts.init(chart1.value)
  c1.setOption({
    title: { text: '完成率 / 错发率' },
    tooltip: { trigger: 'item' },
    series: [{ type: 'pie', radius: '60%', data: [
      { name: '已完成', value: kpi.value.signedOrders },
      { name: '未完成', value: kpi.value.totalOrders - kpi.value.signedOrders },
      { name: '异常', value: kpi.value.errorOrders }
    ]}]
  })
  const c2 = echarts.init(chart2.value)
  c2.setOption({
    title: { text: '平均时效(小时)' },
    xAxis: { type: 'category', data: ['平均时效'] },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: [kpi.value.avgHours], itemStyle: { color: '#409eff' } }]
  })
})
</script>

<style scoped>
.kpi-row { margin-bottom: 8px; }
.chart { height: 320px; background: #fff; border-radius: 4px; padding: 12px; }
</style>
