<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>BOM配置管理</span>
          <el-button type="primary" @click="showAddDialog = true">新增BOM</el-button>
        </div>
      </template>

      <el-alert 
        title="配置说明" 
        type="info" 
        :closable="false" 
        style="margin-bottom: 20px"
      >
        请确保：1) 先在"物料库存"中创建物料；2) BOM配置中的"物料ID"必须与物料的"物料编号"完全一致；3) 建议从下拉列表中选择物料。
      </el-alert>

      <el-table :data="boms" border stripe>
        <el-table-column prop="id" label="BOM编号" width="120" />
        <el-table-column prop="productId" label="产品ID" width="100" />
        <el-table-column prop="productName" label="产品名称" />
        <el-table-column prop="materialId" label="物料ID" width="100" />
        <el-table-column prop="materialName" label="物料名称" />
        <el-table-column prop="quantity" label="用量" width="80" />
        <el-table-column prop="createdAt" label="创建时间">
          <template #default="scope">
            {{ formatTime(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="danger" link @click="deleteBom(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showAddDialog" title="新增BOM配置" width="600px" @open="onDialogOpen">
      <el-form :model="addForm" label-width="100px">
        <el-alert 
          title="提示" 
          type="warning" 
          :closable="false" 
          style="margin-bottom: 20px"
        >
          同一产品ID可以配置多个物料，系统会自动汇总计算总需求。
        </el-alert>
        <el-form-item label="产品ID">
          <el-input v-model="addForm.productId" placeholder="请输入产品ID（如：P001）" />
        </el-form-item>
        <el-form-item label="产品名称">
          <el-input v-model="addForm.productName" placeholder="请输入产品名称" />
        </el-form-item>
        <el-form-item label="选择物料">
          <el-select 
            v-model="addForm.selectedMaterial" 
            placeholder="请从已有的物料中选择" 
            style="width: 100%"
            filterable
            @change="onMaterialSelect"
          >
            <el-option 
              v-for="m in materialList" 
              :key="m.id" 
              :label="`${m.id} - ${m.materialName} (可用:${m.availableStock})`" 
              :value="m" 
            />
          </el-select>
          <div style="color: #909399; font-size: 12px; margin-top: 5px">
            或手动输入：
          </div>
          <el-row :gutter="10" style="margin-top: 5px">
            <el-col :span="12">
              <el-input 
                v-model="addForm.materialId" 
                placeholder="物料ID" 
                @input="onManualInput"
              />
            </el-col>
            <el-col :span="12">
              <el-input 
                v-model="addForm.materialName" 
                placeholder="物料名称" 
              />
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="用量">
          <el-input-number v-model="addForm.quantity" :min="1" label="每个成品需要的物料数量" />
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
import { bomApi, materialApi } from '@/api'

const boms = ref([])
const materialList = ref([])
const showAddDialog = ref(false)
const addForm = ref({
  productId: '',
  productName: '',
  materialId: '',
  materialName: '',
  quantity: 1,
  selectedMaterial: null
})

const loadBoms = async () => {
  try {
    const res = await bomApi.getAll()
    boms.value = res.data
  } catch (error) {
    ElMessage.error('加载BOM列表失败')
  }
}

const loadMaterials = async () => {
  try {
    const res = await materialApi.getAll()
    materialList.value = res.data
  } catch (error) {
    ElMessage.error('加载物料列表失败')
  }
}

const onDialogOpen = () => {
  loadMaterials()
  resetAddForm()
}

const onMaterialSelect = (material) => {
  if (material) {
    addForm.value.materialId = material.id
    addForm.value.materialName = material.materialName
  }
}

const onManualInput = () => {
  addForm.value.selectedMaterial = null
}

const submitAdd = async () => {
  if (!addForm.value.productId) {
    ElMessage.warning('请填写产品ID')
    return
  }
  if (!addForm.value.materialId) {
    ElMessage.warning('请选择或输入物料ID')
    return
  }
  
  const exists = materialList.value.find(m => m.id === addForm.value.materialId)
  if (!exists) {
    try {
      await ElMessageBox.confirm(
        `物料ID "${addForm.value.materialId}" 在物料列表中不存在，确定要继续吗？建议从下拉列表中选择物料。`,
        '警告',
        {
          confirmButtonText: '继续',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )
    } catch (error) {
      if (error === 'cancel') {
        return
      }
    }
  }
  
  try {
    await bomApi.create(addForm.value)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    resetAddForm()
    loadBoms()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const deleteBom = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该BOM配置吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await bomApi.delete(id)
    ElMessage.success('删除成功')
    loadBoms()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const resetAddForm = () => {
  addForm.value = {
    productId: '',
    productName: '',
    materialId: '',
    materialName: '',
    quantity: 1,
    selectedMaterial: null
  }
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  loadBoms()
})
</script>
