<template>
  <div>
    <el-card>
      <template #header>
        <span>生产计划列表</span>
      </template>

      <el-table :data="plans" border stripe>
        <el-table-column prop="id" label="计划ID" />
        <el-table-column prop="planNo" label="计划编号" />
        <el-table-column prop="salesOrderNo" label="销售订单号" />
        <el-table-column prop="productName" label="产品名称" />
        <el-table-column prop="totalQuantity" label="总数量" />
        <el-table-column prop="remainingQuantity" label="剩余数量" />
        <el-table-column prop="planDate" label="计划日期">
          <template #default="scope">
            {{ scope.row.planDate }}
          </template>
        </el-table-column>
        <el-table-column prop="productionLineName" label="生产线" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { productionPlanApi } from '@/api'

const plans = ref([])

const loadPlans = async () => {
  try {
    const res = await productionPlanApi.getAll()
    plans.value = res.data
  } catch (error) {
    ElMessage.error('加载生产计划列表失败')
  }
}

const getStatusType = (status) => {
  const types = {
    'PENDING': 'warning',
    'MATERIAL_SHORTAGE': 'danger',
    'IN_PROGRESS': 'primary',
    'COMPLETED': 'success'
  }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  const labels = {
    'PENDING': '待处理',
    'MATERIAL_SHORTAGE': '缺料',
    'IN_PROGRESS': '进行中',
    'COMPLETED': '已完成'
  }
  return labels[status] || status
}

onMounted(() => {
  loadPlans()
})
</script>
