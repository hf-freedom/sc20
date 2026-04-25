<template>
  <div>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="box-card">
          <div style="text-align: center">
            <el-icon size="40" color="#409EFF"><ShoppingCart /></el-icon>
            <div style="font-size: 24px; font-weight: bold; margin: 10px 0">{{ stats.salesOrders }}</div>
            <div style="color: #909399">销售订单</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="box-card">
          <div style="text-align: center">
            <el-icon size="40" color="#67C23A"><Setting /></el-icon>
            <div style="font-size: 24px; font-weight: bold; margin: 10px 0">{{ stats.workOrders }}</div>
            <div style="color: #909399">工单数量</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="box-card">
          <div style="text-align: center">
            <el-icon size="40" color="#E6A23C"><Goods /></el-icon>
            <div style="font-size: 24px; font-weight: bold; margin: 10px 0">{{ stats.materials }}</div>
            <div style="color: #909399">物料种类</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="box-card">
          <div style="text-align: center">
            <el-icon size="40" color="#F56C6C"><DocumentChecked /></el-icon>
            <div style="font-size: 24px; font-weight: bold; margin: 10px 0">{{ stats.qualityPending }}</div>
            <div style="color: #909399">待质检</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>工单状态分布</span>
          </template>
          <el-table :data="workOrderStats" border>
            <el-table-column prop="status" label="状态" />
            <el-table-column prop="label" label="说明" />
            <el-table-column prop="count" label="数量" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近销售订单</span>
          </template>
          <el-table :data="recentSalesOrders" border>
            <el-table-column prop="orderNo" label="订单号" />
            <el-table-column prop="customerName" label="客户" />
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">{{ getStatusLabel(scope.row.status) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <el-space wrap>
            <el-button type="primary" @click="goTo('/sales-orders')">创建销售订单</el-button>
            <el-button type="success" @click="goTo('/production-plans')">生成生产计划</el-button>
            <el-button type="warning" @click="goTo('/purchases')">采购到货处理</el-button>
            <el-button type="danger" @click="goTo('/work-orders')">工单管理</el-button>
            <el-button type="info" @click="goTo('/quality')">质检管理</el-button>
          </el-space>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingCart, Setting, Goods, DocumentChecked } from '@element-plus/icons-vue'
import { salesOrderApi, workOrderApi, materialApi, qualityApi } from '@/api'

const router = useRouter()

const stats = ref({
  salesOrders: 0,
  workOrders: 0,
  materials: 0,
  qualityPending: 0
})

const workOrderStats = ref([])
const recentSalesOrders = ref([])

const loadData = async () => {
  try {
    const [salesRes, workRes, materialRes, qualityRes] = await Promise.all([
      salesOrderApi.getAll(),
      workOrderApi.getAll(),
      materialApi.getAll(),
      qualityApi.getInspections()
    ])

    stats.value.salesOrders = salesRes.data.length
    stats.value.workOrders = workRes.data.length
    stats.value.materials = materialRes.data.length
    stats.value.qualityPending = qualityRes.data.filter(q => q.result === 'PENDING').length

    const statusMap = {}
    workRes.data.forEach(wo => {
      statusMap[wo.status] = (statusMap[wo.status] || 0) + 1
    })

    workOrderStats.value = [
      { status: 'PENDING', label: '待处理', count: statusMap['PENDING'] || 0 },
      { status: 'IN_PROGRESS', label: '进行中', count: statusMap['IN_PROGRESS'] || 0 },
      { status: 'MATERIAL_SHORTAGE', label: '缺料', count: statusMap['MATERIAL_SHORTAGE'] || 0 },
      { status: 'COMPLETED', label: '已完成', count: statusMap['COMPLETED'] || 0 },
      { status: 'PAUSED', label: '已暂停', count: statusMap['PAUSED'] || 0 },
      { status: 'SCRAPPED', label: '已报废', count: statusMap['SCRAPPED'] || 0 }
    ]

    recentSalesOrders.value = salesRes.data.slice(-5)
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const getStatusType = (status) => {
  const types = {
    'DRAFT': 'info',
    'CONFIRMED': 'warning',
    'PRODUCTION_PLANNED': 'primary',
    'PENDING': 'info',
    'IN_PROGRESS': 'warning',
    'COMPLETED': 'success',
    'MATERIAL_SHORTAGE': 'danger'
  }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  const labels = {
    'DRAFT': '草稿',
    'CONFIRMED': '已确认',
    'PRODUCTION_PLANNED': '已计划',
    'PENDING': '待处理',
    'IN_PROGRESS': '进行中',
    'COMPLETED': '已完成',
    'MATERIAL_SHORTAGE': '缺料'
  }
  return labels[status] || status
}

const goTo = (path) => {
  router.push(path)
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.box-card {
  margin-bottom: 20px;
}
</style>
