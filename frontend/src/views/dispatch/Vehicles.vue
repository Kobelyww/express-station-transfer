<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>无人车管理</span>
        <el-button type="primary" @click="openEdit()">添加车辆</el-button>
      </div>
    </template>
    <el-table :data="vehicles" stripe>
      <el-table-column prop="code" label="编号" />
      <el-table-column prop="loadCapacity" label="载重(kg)" width="100" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }"><el-tag>{{ { IDLE: '空闲', TRANSPORT: '运输中', MAINTENANCE: '维护' }[row.status] }}</el-tag></template>
      </el-table-column>
      <el-table-column label="位置" width="200">
        <template #default="{ row }">{{ row.latitude }}, {{ row.longitude }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }"><el-button link type="primary" @click="openEdit(row)">编辑</el-button></template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dialog" :title="form.id ? '编辑' : '新增'" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="编号"><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="载重"><el-input-number v-model="form.loadCapacity" :min="10" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width:100%">
            <el-option label="空闲" value="IDLE" /><el-option label="运输中" value="TRANSPORT" /><el-option label="维护" value="MAINTENANCE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import http from '../../api/http'
import { ElMessage } from 'element-plus'

const vehicles = ref([])
const dialog = ref(false)
const form = reactive({ id: null, code: '', loadCapacity: 60, status: 'IDLE' })

async function load() { vehicles.value = await http.get('/vehicles') }
function openEdit(row) {
  Object.assign(form, row || { id: null, code: 'UAV-00' + (vehicles.value.length + 1), loadCapacity: 60, status: 'IDLE' })
  dialog.value = true
}
async function save() {
  await http.put('/vehicles', form)
  ElMessage.success('保存成功')
  dialog.value = false
  load()
}
onMounted(load)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; }
</style>
