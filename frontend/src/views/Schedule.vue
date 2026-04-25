<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <span>定时任务操作</span>
      </template>

      <el-row :gutter="20">
        <el-col :span="6">
          <el-card shadow="hover" style="text-align: center">
            <el-icon size="40" color="#409EFF"><Timer /></el-icon>
            <div style="margin: 10px 0; font-weight: bold">扫描延期工单</div>
            <div style="color: #909399; font-size: 12px; margin-bottom: 10px">扫描所有超过预期结束时间的工单</div>
            <el-button type="primary" @click="executeTask('overdue')">执行</el-button>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" style="text-align: center">
            <el-icon size="40" color="#E6A23C"><Warning /></el-icon>
            <div style="margin: 10px 0; font-weight: bold">扫描缺料工单</div>
            <div style="color: #909399; font-size: 12px; margin-bottom: 10px">扫描所有物料不足的工单</div>
            <el-button type="warning" @click="executeTask('shortage')">执行</el-button>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" style="text-align: center">
            <el-icon size="40" color="#67C23A"><DocumentChecked /></el-icon>
            <div style="margin: 10px 0; font-weight: bold">扫描待质检工单</div>
            <div style="color: #909399; font-size: 12px; margin-bottom: 10px">扫描所有等待质检的工单</div>
            <el-button type="success" @click="executeTask('quality')">执行</el-button>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" style="text-align: center">
            <el-icon size="40" color="#909399"><Operation /></el-icon>
            <div style="margin: 10px 0; font-weight: bold">执行全部任务</div>
            <div style="color: #909399; font-size: 12px; margin-bottom: 10px">一次性执行所有定时任务</div>
            <el-button type="info" @click="executeAllTasks">执行全部</el-button>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>任务执行日志</span>
          <el-button type="primary" link @click="loadLogs">刷新</el-button>
        </div>
      </template>

      <el-table :data="logs" border stripe>
        <el-table-column prop="id" label="日志ID" width="100" />
        <el-table-column prop="taskName" label="任务名称" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'SUCCESS' ? 'success' : 'danger'">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="执行结果" />
        <el-table-column prop="executeTime" label="执行时间">
          <template #default="scope">
            {{ formatTime(scope.row.executeTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Timer, Warning, DocumentChecked, Operation } from '@element-plus/icons-vue'
import { scheduleApi } from '@/api'

const logs = ref([])

const loadLogs = async () => {
  try {
    const res = await scheduleApi.getLogs()
    logs.value = res.data
  } catch (error) {
    ElMessage.error('加载日志失败')
  }
}

const executeTask = async (type) => {
  try {
    let res
    switch (type) {
      case 'overdue':
        res = await scheduleApi.scanOverdue()
        break
      case 'shortage':
        res = await scheduleApi.scanShortage()
        break
      case 'quality':
        res = await scheduleApi.scanQuality()
        break
    }
    ElMessage.success(res.data.message)
    loadLogs()
  } catch (error) {
    ElMessage.error('执行任务失败')
  }
}

const executeAllTasks = async () => {
  try {
    const res = await scheduleApi.executeAll()
    ElMessage.success(`所有任务执行完成，共执行 ${res.data.length} 个任务`)
    loadLogs()
  } catch (error) {
    ElMessage.error('执行任务失败')
  }
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  loadLogs()
})
</script>
