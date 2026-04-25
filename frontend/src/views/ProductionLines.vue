<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>生产线管理</span>
          <el-button type="primary" @click="showAddDialog = true">新增生产线</el-button>
        </div>
      </template>

      <el-table :data="lines" border stripe>
        <el-table-column prop="id" label="生产线编号" />
        <el-table-column prop="lineCode" label="生产线编码" />
        <el-table-column prop="lineName" label="生产线名称" />
        <el-table-column prop="dailyCapacity" label="日产能" />
        <el-table-column prop="supportedProductType" label="支持产品类型" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
              {{ scope.row.status === 'ACTIVE' ? '可用' : '维护中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="danger" link @click="deleteLine(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showAddDialog" title="新增生产线" width="500px">
      <el-form :model="addForm" label-width="120px">
        <el-form-item label="生产线编码">
          <el-input v-model="addForm.lineCode" placeholder="请输入生产线编码" />
        </el-form-item>
        <el-form-item label="生产线名称">
          <el-input v-model="addForm.lineName" placeholder="请输入生产线名称" />
        </el-form-item>
        <el-form-item label="日产能">
          <el-input-number v-model="addForm.dailyCapacity" :min="1" />
        </el-form-item>
        <el-form-item label="支持产品类型">
          <el-input v-model="addForm.supportedProductType" placeholder="如：ALL 或 P001,P002" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="addForm.status" style="width: 100%">
            <el-option label="可用" value="ACTIVE" />
            <el-option label="维护中" value="MAINTENANCE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAdd">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { productionLineApi } from '@/api'

const lines = ref([])
const showAddDialog = ref(false)

const addForm = ref({
  lineCode: '',
  lineName: '',
  dailyCapacity: 100,
  supportedProductType: 'ALL',
  status: 'ACTIVE'
})

const loadLines = async () => {
  try {
    const res = await productionLineApi.getAll()
    lines.value = res.data
  } catch (error) {
    ElMessage.error('加载生产线列表失败')
  }
}

const submitAdd = async () => {
  if (!addForm.value.lineName) {
    ElMessage.warning('请填写生产线名称')
    return
  }
  try {
    await productionLineApi.create(addForm.value)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    resetAddForm()
    loadLines()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const deleteLine = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该生产线吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await productionLineApi.delete(id)
    ElMessage.success('删除成功')
    loadLines()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const resetAddForm = () => {
  addForm.value = {
    lineCode: '',
    lineName: '',
    dailyCapacity: 100,
    supportedProductType: 'ALL',
    status: 'ACTIVE'
  }
}

onMounted(() => {
  loadLines()
})
</script>
