<template>
  <div>
    <el-card>
      <template #header>
        <div class="card-header">
          <span>调拨单管理</span>
          <el-button type="primary" @click="showCreate = true">创建调拨单</el-button>
        </div>
      </template>
      <el-table :data="orders" stripe>
        <el-table-column prop="orderNo" label="单号" width="160" />
        <el-table-column prop="toStationName" label="目的站" />
        <el-table-column prop="packageCount" label="包裹数" width="80" />
        <el-table-column prop="packageType" label="类型" width="100" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }"><el-tag :type="statusType(row.status)">{{ statusLabel(row.status) }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="170" />
        <el-table-column label="签收码" width="120">
          <template #default="{ row }">
            <el-button v-if="row.signToken" link type="primary" @click="showQr(row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showCreate" title="创建调拨单" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="目的站点">
          <el-select v-model="form.toStationId" placeholder="选择目的站" style="width:100%">
            <el-option v-for="s in stations" :key="s.id" :label="s.name" :value="s.id" :disabled="s.id === myStationId" />
          </el-select>
        </el-form-item>
        <el-form-item label="包裹数量"><el-input-number v-model="form.packageCount" :min="1" /></el-form-item>
        <el-form-item label="包裹类型"><el-input v-model="form.packageType" placeholder="如：日用品/生鲜" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreate = false">取消</el-button>
        <el-button type="primary" @click="createOrder">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showQrDialog" title="签收二维码内容" width="400px">
      <p>单号：{{ currentOrder?.orderNo }}</p>
      <el-input :model-value="currentOrder?.signToken" readonly />
      <p class="hint">到达站扫码或输入此 token 完成签收</p>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import http from '../../api/http'
import { useUserStore } from '../../stores/user'
import { ElMessage } from 'element-plus'

const store = useUserStore()
const orders = ref([])
const stations = ref([])
const showCreate = ref(false)
const showQrDialog = ref(false)
const currentOrder = ref(null)
const myStationId = computed(() => store.user?.stationId)
const form = reactive({ toStationId: null, packageCount: 10, packageType: '日用品', remark: '' })

const statusMap = { PENDING_ASSIGN: '待分配', ASSIGNED: '已分配', IN_TRANSIT: '运输中', ARRIVED: '已到达', SIGNED: '已签收', ERROR: '异常' }
function statusLabel(s) { return statusMap[s] || s }
function statusType(s) {
  return { SIGNED: 'success', ERROR: 'danger', IN_TRANSIT: 'warning', ARRIVED: 'info' }[s] || ''
}

async function load() {
  orders.value = await http.get('/transfer-orders')
  stations.value = await http.get('/stations')
}
async function createOrder() {
  await http.post('/transfer-orders', form)
  ElMessage.success('调拨单创建成功')
  showCreate.value = false
  load()
}
function showQr(row) { currentOrder.value = row; showQrDialog.value = true }
onMounted(load)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.hint { font-size: 12px; color: #888; margin-top: 8px; }
</style>
