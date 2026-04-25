import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 30000
})

export const bomApi = {
  getAll: () => api.get('/boms'),
  getByProduct: (productId) => api.get(`/boms/product/${productId}`),
  create: (data) => api.post('/boms', data),
  update: (id, data) => api.put(`/boms/${id}`, data),
  delete: (id) => api.delete(`/boms/${id}`)
}

export const materialApi = {
  getAll: () => api.get('/materials'),
  getById: (id) => api.get(`/materials/${id}`),
  create: (data) => api.post('/materials', data),
  update: (id, data) => api.put(`/materials/${id}`, data),
  addStock: (id, quantity) => api.post(`/materials/${id}/add-stock?quantity=${quantity}`),
  delete: (id) => api.delete(`/materials/${id}`)
}

export const productionLineApi = {
  getAll: () => api.get('/production-lines'),
  getById: (id) => api.get(`/production-lines/${id}`),
  create: (data) => api.post('/production-lines', data),
  update: (id, data) => api.put(`/production-lines/${id}`, data),
  delete: (id) => api.delete(`/production-lines/${id}`)
}

export const salesOrderApi = {
  getAll: () => api.get('/sales-orders'),
  getById: (id) => api.get(`/sales-orders/${id}`),
  create: (data) => api.post('/sales-orders', data),
  update: (id, data) => api.put(`/sales-orders/${id}`, data),
  confirm: (id) => api.post(`/sales-orders/${id}/confirm`),
  delete: (id) => api.delete(`/sales-orders/${id}`)
}

export const productionPlanApi = {
  getAll: () => api.get('/production-plans'),
  getById: (id) => api.get(`/production-plans/${id}`),
  generate: (salesOrderId) => api.post(`/production-plans/generate?salesOrderId=${salesOrderId}`),
  updateStatus: (id, status) => api.put(`/production-plans/${id}/status?status=${status}`)
}

export const purchaseApi = {
  getSuggestions: () => api.get('/purchases/suggestions'),
  getOrders: () => api.get('/purchases/orders'),
  createOrder: (id, supplierName) => api.post(`/purchases/suggestions/${id}/create-order?supplierName=${supplierName || '默认供应商'}`),
  receive: (id) => api.post(`/purchases/orders/${id}/receive`)
}

export const workOrderApi = {
  getAll: () => api.get('/work-orders'),
  getById: (id) => api.get(`/work-orders/${id}`),
  start: (id) => api.post(`/work-orders/${id}/start`),
  pause: (id) => api.post(`/work-orders/${id}/pause`),
  resume: (id) => api.post(`/work-orders/${id}/resume`),
  complete: (id) => api.post(`/work-orders/${id}/complete`),
  scrap: (id, reason) => api.post(`/work-orders/${id}/scrap?reason=${reason || '用户申请报废'}`)
}

export const qualityApi = {
  getInspections: () => api.get('/quality/inspections'),
  getReworks: () => api.get('/quality/reworks'),
  getScraps: () => api.get('/quality/scraps'),
  create: (workOrderId) => api.post(`/quality/inspections/create?workOrderId=${workOrderId}`),
  pass: (id, passedQuantity, inspector) => api.post(`/quality/inspections/${id}/pass?passedQuantity=${passedQuantity}&inspector=${inspector || '系统管理员'}`),
  fail: (id, failedQuantity, inspector, remark, createRework) => 
    api.post(`/quality/inspections/${id}/fail?failedQuantity=${failedQuantity}&inspector=${inspector || '系统管理员'}&remark=${remark || '质检不通过'}&createRework=${createRework}`)
}

export const scheduleApi = {
  getLogs: () => api.get('/schedule/logs'),
  executeAll: () => api.post('/schedule/execute-all'),
  scanOverdue: () => api.post('/schedule/scan-overdue'),
  scanShortage: () => api.post('/schedule/scan-shortage'),
  scanQuality: () => api.post('/schedule/scan-quality')
}

export default api
