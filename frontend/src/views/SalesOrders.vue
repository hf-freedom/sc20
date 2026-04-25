<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>销售订单管理</span>
          <el-button type="primary" @click="showAddDialog = true">新增订单</el-button>
        </div>
      </template>

      <el-table :data="orders" border stripe>
        <el-table-column prop="id" label="订单ID" />
        <el-table-column prop="orderNo" label="订单号" />
        <el-table-column prop="customerName" label="客户名称" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderDate" label="订单日期">
          <template #default="scope">
            {{ formatTime(scope.row.orderDate) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === 'DRAFT'" 
              type="success" 
              link 
              @click="confirmOrder(scope.row.id)"
            >
              确认订单
            </el-button>
            <el-button 
              v-if="scope.row.status === 'CONFIRMED'" 
              type="primary" 
              link 
              @click="generatePlan(scope.row.id)"
            >
              生成生产计划
            </el-button>
            <el-button 
              v-if="scope.row.status === 'DRAFT'" 
              type="danger" 
              link 
              @click="deleteOrder(scope.row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showAddDialog" title="新增销售订单" width="600px">
      <el-form :model="addForm" label-width="100px">
        <el-form-item label="客户名称">
          <el-input v-model="addForm.customerName" placeholder="请输入客户名称" />
        </el-form-item>
        <el-form-item label="产品明细">
          <div style="margin-bottom: 10px">
            <el-button type="primary" size="small" @click="addOrderItem">+ 添加产品</el-button>
          </div>
          <el-table :data="addForm.items" border size="small">
            <el-table-column prop="productId" label="产品ID">
              <template #default="scope">
                <el-input v-model="scope.row.productId" size="small" placeholder="产品ID" />
              </template>
            </el-table-column>
            <el-table-column prop="productName" label="产品名称">
              <template #default="scope">
                <el-input v-model="scope.row.productName" size="small" placeholder="产品名称" />
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量">
              <template #default="scope">
                <el-input-number v-model="scope.row.quantity" :min="1" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="scope">
                <el-button type="danger" link size="small" @click="removeOrderItem(scope.$index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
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
import { salesOrderApi, productionPlanApi } from '@/api'
import { useRouter } from 'vue-router'

const router = useRouter()

const orders = ref([])
const showAddDialog = ref(false)

const addForm = ref({
  customerName: '',
  items: []
})

const loadOrders = async () => {
  try {
    const res = await salesOrderApi.getAll()
    orders.value = res.data
  } catch (error) {
    ElMessage.error('加载销售订单列表失败')
  }
}

const addOrderItem = () => {
  addForm.value.items.push({
    productId: '',
    productName: '',
    quantity: 1,
    unit: '个'
  })
}

const removeOrderItem = (index) => {
  addForm.value.items.splice(index, 1)
}

const submitAdd = async () => {
  if (!addForm.value.customerName) {
    ElMessage.warning('请填写客户名称')
    return
  }
  if (addForm.value.items.length === 0) {
    ElMessage.warning('请至少添加一个产品')
    return
  }
  try {
    await salesOrderApi.create(addForm.value)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    resetAddForm()
    loadOrders()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const confirmOrder = async (id) => {
  try {
    await ElMessageBox.confirm('确定要确认该订单吗？确认后将无法修改。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await salesOrderApi.confirm(id)
    ElMessage.success('订单已确认')
    loadOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('确认失败')
    }
  }
}

const generatePlan = async (id) => {
  try {
    await ElMessageBox.confirm('确定要为该订单生成生产计划吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await productionPlanApi.generate(id)
    ElMessage.success('生产计划已生成')
    router.push('/production-plans')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('生成生产计划失败: ' + (error.response?.data?.message || error.message))
    }
  }
}

const deleteOrder = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await salesOrderApi.delete(id)
    ElMessage.success('删除成功')
    loadOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const resetAddForm = () => {
  addForm.value = {
    customerName: '',
    items: []
  }
}

const getStatusType = (status) => {
  const types = {
    'DRAFT': 'info',
    'CONFIRMED': 'warning',
    'PRODUCTION_PLANNED': 'primary'
  }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  const labels = {
    'DRAFT': '草稿',
    'CONFIRMED': '已确认',
    'PRODUCTION_PLANNED': '已计划'
  }
  return labels[status] || status
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  loadOrders()
})
</script>
