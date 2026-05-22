<template>
  <div class="monitor">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card>
          <template #header>在途任务</template>
          <el-table :data="tasks" highlight-current-row @current-change="selectTask" height="400">
            <el-table-column prop="orderNo" label="单号" width="130" />
            <el-table-column prop="vehicleCode" label="车辆" width="80" />
            <el-table-column prop="status" label="状态" width="80" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>轨迹监控</span>
            <el-tag v-if="selected" style="margin-left:12px">{{ selected.vehicleCode }} - {{ selected.fromStationName }} → {{ selected.toStationName }}</el-tag>
          </template>
          <div ref="mapRef" class="map"></div>
          <div v-if="selected" class="info">
            <span>包裹状态: {{ selected.packageStatus === 'ALARM' ? '异常' : '正常' }}</span>
            <span>进度: {{ ((selected.progress || 0) * 100).toFixed(0) }}%</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import L from 'leaflet'
import http from '../../api/http'

const tasks = ref([])
const selected = ref(null)
const mapRef = ref(null)
let map, marker, polyline, ws, pollTimer

async function loadTasks() {
  tasks.value = await http.get('/tasks/monitoring')
  if (!selected.value && tasks.value.length) selectTask(tasks.value[0])
}

async function selectTask(task) {
  if (!task) return
  selected.value = task
  const points = await http.get(`/tasks/${task.taskId}/trajectory`)
  drawMap(task, points)
  connectWs(task.taskId)
}

function drawMap(task, points) {
  if (!map) {
    map = L.map(mapRef.value).setView([30.57, 114.31], 13)
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', { attribution: '© OpenStreetMap' }).addTo(map)
  }
  const lat = Number(task.latitude) || 30.57
  const lng = Number(task.longitude) || 114.31
  if (!marker) marker = L.marker([lat, lng]).addTo(map)
  else marker.setLatLng([lat, lng])
  if (polyline) map.removeLayer(polyline)
  if (points?.length) {
    const latlngs = points.map(p => [Number(p.latitude), Number(p.longitude)])
    polyline = L.polyline(latlngs, { color: '#409eff' }).addTo(map)
    map.fitBounds(polyline.getBounds(), { padding: [30, 30] })
  } else {
    map.setView([lat, lng], 13)
  }
}

function connectWs(taskId) {
  if (ws) ws.close()
  const proto = location.protocol === 'https:' ? 'wss' : 'ws'
  ws = new WebSocket(`${proto}://${location.host}/ws/trajectory/${taskId}`)
  ws.onmessage = (e) => {
    const data = JSON.parse(e.data)
    if (marker) marker.setLatLng([Number(data.latitude), Number(data.longitude)])
    selected.value.progress = data.progress
    selected.value.packageStatus = data.packageStatus
  }
}

onMounted(() => {
  loadTasks()
  pollTimer = setInterval(loadTasks, 3000)
})
onUnmounted(() => {
  clearInterval(pollTimer)
  if (ws) ws.close()
  if (map) map.remove()
})
</script>

<style scoped>
.map { height: 450px; border-radius: 4px; }
.info { margin-top: 12px; display: flex; gap: 24px; font-size: 14px; }
</style>
