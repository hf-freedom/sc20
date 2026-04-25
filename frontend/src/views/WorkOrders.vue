<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>工单列表</span>
          <el-button type="primary" link @click="loadWorkOrders">刷新</el-button>
        </div>
      </template>

      <el-alert 
        title="状态说明" 
        type="info" 
        :closable="false"
        style="margin-bottom: 20px"
      >
        <ul>
          <li><strong>缺料</strong>：表示所需物料不足。点击"物料详情"查看具体缺料情况。</li>
          <li>物料锁定后，可用库存会减少，锁定库存会增加。</li>
          <li>如果有多个工单，前面的工单可能会锁定物料，导致后面的工单显示缺料。</li>
        </ul>
      </el-alert>

      <el-table :data="workOrders" border stripe>
        <el-table-column prop="id" label="工单ID" width="100" />
        <el-table-column prop="orderNo" label="工单编号" width="180">
          <template #default="scope">
            <span style="display: flex; align-items: center">
              {{ scope.row.orderNo }}
              <el-tag 
                v-if="scope.row.isRework" 
                type="warning" 
                size="small"
                style="margin-left: 5px"
              >
                返工
              </el-tag>
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="productionPlanNo" label="生产计划号" width="180" />
        <el-table-column prop="productName" label="产品名称" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="productionLineName" label="生产线" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="关联信息" width="200" v-if="hasReworkOrders()">
          <template #default="scope">
            <div v-if="scope.row.isRework">
              <div style="font-size: 12px; color: #606266">
                原始工单：{{ scope.row.originalWorkOrderId }}
              </div>
              <div style="font-size: 12px; color: #606266">
                返工单：{{ scope.row.reworkOrderId }}
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="物料详情" width="100">
          <template #default="scope">
            <el-button 
              type="primary" 
              link 
              @click="showMaterialDetail(scope.row)"
            >
              查看
            </el-button>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === 'PENDING'" 
              type="primary" 
              link 
              @click="startWorkOrder(scope.row.id)"
            >
              开始生产
            </el-button>
            <el-button 
              v-if="scope.row.status === 'IN_PROGRESS'" 
              type="warning" 
              link 
              @click="pauseWorkOrder(scope.row.id)"
            >
              暂停
            </el-button>
            <el-button 
              v-if="scope.row.status === 'PAUSED'" 
              type="success" 
              link 
              @click="resumeWorkOrder(scope.row.id)"
            >
              恢复
            </el-button>
            <el-button 
              v-if="scope.row.status === 'IN_PROGRESS'" 
              type="success" 
              link 
              @click="completeWorkOrder(scope.row.id)"
            >
              完成生产
            </el-button>
            <el-button 
              v-if="scope.row.status === 'PENDING' || scope.row.status === 'PAUSED'" 
              type="danger" 
              link 
              @click="scrapWorkOrder(scope.row.id)"
            >
              报废
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showMaterialDialog" title="工单物料详情" width="800px">
      <div style="margin-bottom: 15px">
        <strong>工单：</strong>{{ selectedWorkOrder?.orderNo }}
        <span style="margin-left: 20px"><strong>状态：</strong>{{ getStatusLabel(selectedWorkOrder?.status) }}</span>
      </div>
      <el-table :data="selectedWorkOrder?.materials" border>
        <el-table-column prop="materialId" label="物料ID" width="120" />
        <el-table-column prop="materialName" label="物料名称" />
        <el-table-column prop="requiredQuantity" label="需求数量" width="100" />
        <el-table-column prop="lockedQuantity" label="已锁定" width="100">
          <template #default="scope">
            <span :style="{color: scope.row.lockedQuantity >= scope.row.requiredQuantity ? '#67C23A' : '#F56C6C'}">
              {{ scope.row.lockedQuantity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="scope">
            <el-tag :type="scope.row.lockedQuantity >= scope.row.requiredQuantity ? 'success' : 'danger'">
              {{ scope.row.lockedQuantity >= scope.row.requiredQuantity ? '已锁定' : '缺料' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="缺料分析" min-width="200">
          <template #default="scope">
            <div v-if="scope.row.lockedQuantity < scope.row.requiredQuantity">
              <el-tag type="danger" size="small">
                缺料 {{ scope.row.requiredQuantity - scope.row.lockedQuantity }}
              </el-tag>
              <div style="color: #909399; font-size: 12px; margin-top: 5px">
                可能原因：物料ID不匹配、可用库存不足、被其他工单锁定
              </div>
            </div>
            <div v-else>
              <el-tag type="success" size="small">物料充足</el-tag>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <div style="margin-top: 15px; padding-top: 15px; border-top: 1px solid #EBEEF5">
        <el-alert 
          :title="getMaterialAlertTitle()" 
          :type="getMaterialAlertType()"
          :closable="false"
        >
          <template #default>
            <div v-if="hasMaterialShortage()">
              建议：
              <ol>
                <li>检查物料库存是否充足（在"物料库存"页面查看）</li>
                <li>确认BOM配置中的"物料ID"是否与物料的"物料编号"完全一致</li>
                <li>检查是否有其他工单已经锁定了该物料</li>
                <li>如果物料不足，请在"采购管理"中进行采购</li>
              </ol>
            </div>
            <div v-else>
              所有物料已锁定，可以开始生产。
            </div>
          </template>
        </el-alert>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { workOrderApi } from '@/api'

const workOrders = ref([])
const showMaterialDialog = ref(false)
const selectedWorkOrder = ref(null)

const loadWorkOrders = async () => {
  try {
    const res = await workOrderApi.getAll()
    workOrders.value = res.data
  } catch (error) {
    ElMessage.error('加载工单列表失败')
  }
}

const showMaterialDetail = (workOrder) => {
  selectedWorkOrder.value = workOrder
  showMaterialDialog.value = true
}

const hasMaterialShortage = () => {
  if (!selectedWorkOrder.value || !selectedWorkOrder.value.materials) {
    return false
  }
  return selectedWorkOrder.value.materials.some(
    m => m.lockedQuantity < m.requiredQuantity
  )
}

const getMaterialAlertTitle = () => {
  return hasMaterialShortage() ? '存在缺料情况' : '物料状态正常'
}

const getMaterialAlertType = () => {
  return hasMaterialShortage() ? 'warning' : 'success'
}

const hasReworkOrders = () => {
  return workOrders.value.some(wo => wo.isRework)
}

const startWorkOrder = async (id) => {
  try {
    await ElMessageBox.confirm('确定要开始生产吗？开始后将无法取消工单。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await workOrderApi.start(id)
    ElMessage.success('工单已开始')
    loadWorkOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

const pauseWorkOrder = async (id) => {
  try {
    await workOrderApi.pause(id)
    ElMessage.success('工单已暂停')
    loadWorkOrders()
  } catch (error) {
    ElMessage.error('操作失败: ' + (error.response?.data?.message || error.message))
  }
}

const resumeWorkOrder = async (id) => {
  try {
    await workOrderApi.resume(id)
    ElMessage.success('工单已恢复')
    loadWorkOrders()
  } catch (error) {
    ElMessage.error('操作失败: ' + (error.response?.data?.message || error.message))
  }
}

const completeWorkOrder = async (id) => {
  try {
    await ElMessageBox.confirm('确定要完成生产吗？完成后将进入质检环节。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await workOrderApi.complete(id)
    ElMessage.success('工单已完成，请进行质检')
    loadWorkOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

const scrapWorkOrder = async (id) => {
  try {
    await ElMessageBox.confirm('确定要报废该工单吗？此操作不可撤销。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await workOrderApi.scrap(id, '用户申请报废')
    ElMessage.success('工单已报废')
    loadWorkOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

const getStatusType = (status) => {
  const types = {
    'PENDING': 'info',
    'IN_PROGRESS': 'primary',
    'PAUSED': 'warning',
    'COMPLETED': 'success',
    'MATERIAL_SHORTAGE': 'danger',
    'IN_QUALITY': 'warning',
    'QUALITY_PASSED': 'success',
    'QUALITY_FAILED': 'danger',
    'SCRAPPED': 'danger'
  }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  const labels = {
    'PENDING': '待处理',
    'IN_PROGRESS': '进行中',
    'PAUSED': '已暂停',
    'COMPLETED': '已完成',
    'MATERIAL_SHORTAGE': '缺料',
    'IN_QUALITY': '质检中',
    'QUALITY_PASSED': '质检通过',
    'QUALITY_FAILED': '质检失败',
    'SCRAPPED': '已报废'
  }
  return labels[status] || status
}

onMounted(() => {
  loadWorkOrders()
})
</script>
