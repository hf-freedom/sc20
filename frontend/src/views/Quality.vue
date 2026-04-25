<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>质检单列表</span>
          <el-button type="primary" @click="showCreateDialog = true">创建质检单</el-button>
        </div>
      </template>

      <el-table :data="inspections" border stripe>
        <el-table-column prop="id" label="质检单ID" />
        <el-table-column prop="inspectionNo" label="质检编号" />
        <el-table-column prop="workOrderNo" label="工单号" />
        <el-table-column prop="productName" label="产品名称" />
        <el-table-column prop="totalQuantity" label="总数量" />
        <el-table-column prop="passedQuantity" label="合格数量" />
        <el-table-column prop="failedQuantity" label="不合格数量" />
        <el-table-column prop="result" label="质检结果">
          <template #default="scope">
            <el-tag :type="getResultType(scope.row.result)">
              {{ getResultLabel(scope.row.result) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button 
              v-if="scope.row.result === 'PENDING'" 
              type="success" 
              link 
              @click="showPassDialog(scope.row)"
            >
              质检通过
            </el-button>
            <el-button 
              v-if="scope.row.result === 'PENDING'" 
              type="danger" 
              link 
              @click="showFailDialog(scope.row)"
            >
              质检不通过
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>返工单列表</span>
          </template>
          <el-table :data="reworks" border stripe size="small">
            <el-table-column prop="id" label="返工单ID" />
            <el-table-column prop="workOrderNo" label="工单号" />
            <el-table-column prop="productName" label="产品名称" />
            <el-table-column prop="quantity" label="数量" />
            <el-table-column prop="status" label="状态" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>报废单列表</span>
          </template>
          <el-table :data="scraps" border stripe size="small">
            <el-table-column prop="id" label="报废单ID" />
            <el-table-column prop="workOrderNo" label="工单号" />
            <el-table-column prop="productName" label="产品名称" />
            <el-table-column prop="quantity" label="数量" />
            <el-table-column prop="reason" label="原因" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="showCreateDialog" title="创建质检单" width="500px">
      <el-form :model="createForm" label-width="100px">
        <el-form-item label="选择工单">
          <el-select v-model="createForm.workOrderId" placeholder="请选择已完成的工单" style="width: 100%">
            <el-option 
              v-for="wo in completedWorkOrders" 
              :key="wo.id" 
              :label="`${wo.orderNo} - ${wo.productName} (${wo.quantity}件)`" 
              :value="wo.id" 
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showPassDialogVisible" title="质检通过" width="400px">
      <el-form label-width="100px">
        <el-form-item label="产品名称">
          <el-input :value="selectedInspection?.productName" disabled />
        </el-form-item>
        <el-form-item label="总数量">
          <el-input :value="selectedInspection?.totalQuantity" disabled />
        </el-form-item>
        <el-form-item label="合格数量">
          <el-input-number 
            v-model="passQuantity" 
            :min="0" 
            :max="selectedInspection?.totalQuantity || 0" 
          />
        </el-form-item>
        <el-form-item label="质检员">
          <el-input v-model="inspector" placeholder="请输入质检员姓名" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPassDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPass">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showFailDialogVisible" title="质检不通过" width="450px">
      <el-form label-width="100px">
        <el-form-item label="不合格数量">
          <el-input-number 
            v-model="failQuantity" 
            :min="1" 
            :max="selectedInspection?.totalQuantity || 0" 
          />
        </el-form-item>
        <el-form-item label="质检员">
          <el-input v-model="inspector" placeholder="请输入质检员姓名" />
        </el-form-item>
        <el-form-item label="备注原因">
          <el-input 
            v-model="failRemark" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入不合格原因" 
          />
        </el-form-item>
        <el-form-item label="处理方式">
          <el-radio-group v-model="createRework">
            <el-radio :label="true">返工</el-radio>
            <el-radio :label="false">报废</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showFailDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="submitFail">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { qualityApi, workOrderApi } from '@/api'

const inspections = ref([])
const reworks = ref([])
const scraps = ref([])
const workOrders = ref([])

const showCreateDialog = ref(false)
const showPassDialogVisible = ref(false)
const showFailDialogVisible = ref(false)

const createForm = ref({
  workOrderId: ''
})

const selectedInspection = ref(null)
const passQuantity = ref(0)
const failQuantity = ref(1)
const inspector = ref('系统管理员')
const failRemark = ref('质检不通过')
const createRework = ref(true)

const completedWorkOrders = computed(() => {
  return workOrders.value.filter(wo => wo.status === 'COMPLETED')
})

const loadData = async () => {
  try {
    const [inspectionRes, reworkRes, scrapRes, woRes] = await Promise.all([
      qualityApi.getInspections(),
      qualityApi.getReworks(),
      qualityApi.getScraps(),
      workOrderApi.getAll()
    ])
    inspections.value = inspectionRes.data
    reworks.value = reworkRes.data
    scraps.value = scrapRes.data
    workOrders.value = woRes.data
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const submitCreate = async () => {
  if (!createForm.value.workOrderId) {
    ElMessage.warning('请选择工单')
    return
  }
  try {
    await qualityApi.create(createForm.value.workOrderId)
    ElMessage.success('质检单已创建')
    showCreateDialog.value = false
    createForm.value.workOrderId = ''
    loadData()
  } catch (error) {
    ElMessage.error('创建质检单失败: ' + (error.response?.data?.message || error.message))
  }
}

const showPassDialog = (inspection) => {
  selectedInspection.value = inspection
  passQuantity.value = inspection.totalQuantity
  inspector.value = '系统管理员'
  showPassDialogVisible.value = true
}

const showFailDialog = (inspection) => {
  selectedInspection.value = inspection
  failQuantity.value = inspection.totalQuantity
  inspector.value = '系统管理员'
  failRemark.value = '质检不通过'
  createRework.value = true
  showFailDialogVisible.value = true
}

const submitPass = async () => {
  try {
    await qualityApi.pass(selectedInspection.value.id, passQuantity.value, inspector.value)
    ElMessage.success('质检通过')
    showPassDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const submitFail = async () => {
  try {
    await qualityApi.fail(
      selectedInspection.value.id, 
      failQuantity.value, 
      inspector.value, 
      failRemark.value, 
      createRework.value
    )
    ElMessage.success(createRework.value ? '质检不通过，已生成返工单' : '质检不通过，已生成报废单')
    showFailDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const getResultType = (result) => {
  const types = {
    'PENDING': 'warning',
    'PASSED': 'success',
    'FAILED': 'danger'
  }
  return types[result] || 'info'
}

const getResultLabel = (result) => {
  const labels = {
    'PENDING': '待质检',
    'PASSED': '通过',
    'FAILED': '不通过'
  }
  return labels[result] || result
}

onMounted(() => {
  loadData()
})
</script>
