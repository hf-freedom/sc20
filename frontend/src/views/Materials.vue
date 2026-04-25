<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>物料库存管理</span>
          <el-button type="primary" @click="showAddDialog = true">新增物料</el-button>
        </div>
      </template>

      <el-table :data="materials" border stripe>
        <el-table-column prop="id" label="物料编号" />
        <el-table-column prop="materialCode" label="物料编码" />
        <el-table-column prop="materialName" label="物料名称" />
        <el-table-column prop="availableStock" label="可用库存">
          <template #default="scope">
            <el-tag :type="scope.row.availableStock < scope.row.safetyStock ? 'danger' : 'success'">
              {{ scope.row.availableStock }} {{ scope.row.unit }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lockedStock" label="锁定库存">
          <template #default="scope">
            {{ scope.row.lockedStock }} {{ scope.row.unit }}
          </template>
        </el-table-column>
        <el-table-column prop="inTransitStock" label="在途库存">
          <template #default="scope">
            <el-tag type="warning">{{ scope.row.inTransitStock }} {{ scope.row.unit }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="safetyStock" label="安全库存">
          <template #default="scope">
            {{ scope.row.safetyStock }} {{ scope.row.unit }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="primary" link @click="showAddStockDialog(scope.row)">入库</el-button>
            <el-button type="danger" link @click="deleteMaterial(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showAddDialog" title="新增物料" width="500px">
      <el-form :model="addForm" label-width="100px">
        <el-form-item label="物料编码">
          <el-input v-model="addForm.materialCode" placeholder="请输入物料编码" />
        </el-form-item>
        <el-form-item label="物料名称">
          <el-input v-model="addForm.materialName" placeholder="请输入物料名称" />
        </el-form-item>
        <el-form-item label="单位">
          <el-input v-model="addForm.unit" placeholder="如：个、件、kg" />
        </el-form-item>
        <el-form-item label="初始库存">
          <el-input-number v-model="addForm.availableStock" :min="0" />
        </el-form-item>
        <el-form-item label="安全库存">
          <el-input-number v-model="addForm.safetyStock" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAdd">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showAddStockDialogVisible" title="物料入库" width="400px">
      <el-form label-width="100px">
        <el-form-item label="物料名称">
          <el-input :value="selectedMaterial?.materialName" disabled />
        </el-form-item>
        <el-form-item label="当前库存">
          <el-input :value="selectedMaterial?.availableStock" disabled />
        </el-form-item>
        <el-form-item label="入库数量">
          <el-input-number v-model="addStockQuantity" :min="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddStockDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAddStock">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { materialApi } from '@/api'

const materials = ref([])
const showAddDialog = ref(false)
const showAddStockDialogVisible = ref(false)
const selectedMaterial = ref(null)
const addStockQuantity = ref(1)

const addForm = ref({
  materialCode: '',
  materialName: '',
  unit: '个',
  availableStock: 0,
  safetyStock: 10
})

const loadMaterials = async () => {
  try {
    const res = await materialApi.getAll()
    materials.value = res.data
  } catch (error) {
    ElMessage.error('加载物料列表失败')
  }
}

const submitAdd = async () => {
  if (!addForm.value.materialName) {
    ElMessage.warning('请填写物料名称')
    return
  }
  try {
    await materialApi.create(addForm.value)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    resetAddForm()
    loadMaterials()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const showAddStockDialog = (material) => {
  selectedMaterial.value = material
  addStockQuantity.value = 1
  showAddStockDialogVisible.value = true
}

const submitAddStock = async () => {
  try {
    await materialApi.addStock(selectedMaterial.value.id, addStockQuantity.value)
    ElMessage.success('入库成功')
    showAddStockDialogVisible.value = false
    loadMaterials()
  } catch (error) {
    ElMessage.error('入库失败')
  }
}

const deleteMaterial = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该物料吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await materialApi.delete(id)
    ElMessage.success('删除成功')
    loadMaterials()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const resetAddForm = () => {
  addForm.value = {
    materialCode: '',
    materialName: '',
    unit: '个',
    availableStock: 0,
    safetyStock: 10
  }
}

onMounted(() => {
  loadMaterials()
})
</script>
