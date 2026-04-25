<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <span>采购建议列表</span>
      </template>

      <el-table :data="suggestions" border stripe>
        <el-table-column prop="id" label="建议ID" />
        <el-table-column prop="suggestionNo" label="建议编号" />
        <el-table-column prop="materialId" label="物料ID" />
        <el-table-column prop="materialName" label="物料名称" />
        <el-table-column prop="requiredQuantity" label="需求数量" />
        <el-table-column prop="availableStock" label="可用库存" />
        <el-table-column prop="lockedStock" label="锁定库存" />
        <el-table-column prop="suggestedQuantity" label="建议采购量" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'PENDING' ? 'warning' : 'success'">
              {{ scope.row.status === 'PENDING' ? '待处理' : '已下单' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === 'PENDING'" 
              type="primary" 
              link 
              @click="createPurchaseOrder(scope.row)"
            >
              生成采购单
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card>
      <template #header>
        <span>采购订单列表</span>
      </template>

      <el-table :data="orders" border stripe>
        <el-table-column prop="id" label="订单ID" />
        <el-table-column prop="orderNo" label="订单号" />
        <el-table-column prop="materialId" label="物料ID" />
        <el-table-column prop="materialName" label="物料名称" />
        <el-table-column prop="quantity" label="采购数量" />
        <el-table-column prop="supplierName" label="供应商" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ORDERED' ? 'warning' : 'success'">
              {{ scope.row.status === 'ORDERED' ? '已下单' : '已到货' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === 'ORDERED'" 
              type="success" 
              link 
              @click="receivePurchase(scope.row.id)"
            >
              采购到货
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showCreateOrderDialog" title="生成采购订单" width="400px">
      <el-form label-width="100px">
        <el-form-item label="物料名称">
          <el-input :value="selectedSuggestion?.materialName" disabled />
        </el-form-item>
        <el-form-item label="采购数量">
          <el-input-number v-model="orderQuantity" :min="1" />
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="supplierName" placeholder="请输入供应商名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateOrderDialog = false">取消</el-button>
        <el-button type="primary" @click="submitCreateOrder">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { purchaseApi } from '@/api'

const suggestions = ref([])
const orders = ref([])
const showCreateOrderDialog = ref(false)
const selectedSuggestion = ref(null)
const orderQuantity = ref(1)
const supplierName = ref('默认供应商')

const loadData = async () => {
  try {
    const [suggestionRes, orderRes] = await Promise.all([
      purchaseApi.getSuggestions(),
      purchaseApi.getOrders()
    ])
    suggestions.value = suggestionRes.data
    orders.value = orderRes.data
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const createPurchaseOrder = (suggestion) => {
  selectedSuggestion.value = suggestion
  orderQuantity.value = suggestion.suggestedQuantity
  supplierName.value = '默认供应商'
  showCreateOrderDialog.value = true
}

const submitCreateOrder = async () => {
  try {
    await purchaseApi.createOrder(selectedSuggestion.value.id, supplierName.value)
    ElMessage.success('采购订单已生成')
    showCreateOrderDialog.value = false
    loadData()
  } catch (error) {
    ElMessage.error('生成采购订单失败')
  }
}

const receivePurchase = async (id) => {
  try {
    await ElMessageBox.confirm('确定要确认采购到货吗？到货后将自动入库并触发缺料工单检查。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await purchaseApi.receive(id)
    ElMessage.success('采购到货已确认，物料已入库')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

onMounted(() => {
  loadData()
})
</script>
