import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Dashboard',
    component: () => import('@/views/Dashboard.vue')
  },
  {
    path: '/boms',
    name: 'Boms',
    component: () => import('@/views/Boms.vue')
  },
  {
    path: '/materials',
    name: 'Materials',
    component: () => import('@/views/Materials.vue')
  },
  {
    path: '/production-lines',
    name: 'ProductionLines',
    component: () => import('@/views/ProductionLines.vue')
  },
  {
    path: '/sales-orders',
    name: 'SalesOrders',
    component: () => import('@/views/SalesOrders.vue')
  },
  {
    path: '/production-plans',
    name: 'ProductionPlans',
    component: () => import('@/views/ProductionPlans.vue')
  },
  {
    path: '/work-orders',
    name: 'WorkOrders',
    component: () => import('@/views/WorkOrders.vue')
  },
  {
    path: '/purchases',
    name: 'Purchases',
    component: () => import('@/views/Purchases.vue')
  },
  {
    path: '/quality',
    name: 'Quality',
    component: () => import('@/views/Quality.vue')
  },
  {
    path: '/schedule',
    name: 'Schedule',
    component: () => import('@/views/Schedule.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
