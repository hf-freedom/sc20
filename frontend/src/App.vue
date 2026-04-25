<template>
  <el-container style="height: 100vh">
    <el-aside width="200px" style="background-color: #545c64">
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#545c64"
        text-color="#fff"
        active-text-color="#ffd04b"
      >
        <el-menu-item index="/">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-sub-menu index="1">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>基础数据</span>
          </template>
          <el-menu-item index="/boms">BOM配置</el-menu-item>
          <el-menu-item index="/materials">物料库存</el-menu-item>
          <el-menu-item index="/production-lines">生产线</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="2">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>销售与生产</span>
          </template>
          <el-menu-item index="/sales-orders">销售订单</el-menu-item>
          <el-menu-item index="/production-plans">生产计划</el-menu-item>
          <el-menu-item index="/work-orders">工单列表</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="3">
          <template #title>
            <el-icon><ShoppingCart /></el-icon>
            <span>采购与质检</span>
          </template>
          <el-menu-item index="/purchases">采购管理</el-menu-item>
          <el-menu-item index="/quality">质检管理</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/schedule">
          <el-icon><Timer /></el-icon>
          <span>定时任务</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="text-align: right; font-size: 12px; border-bottom: 1px solid #ccc; line-height: 60px; padding: 0 20px">
        <span style="font-size: 20px; font-weight: bold; float: left; color: #409EFF">制造业ERP系统</span>
        <span>当前时间: {{ currentTime }}</span>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { House, Setting, Document, ShoppingCart, Timer } from '@element-plus/icons-vue'

const route = useRoute()
const currentTime = ref('')
let timer = null

const activeMenu = computed(() => {
  return route.path
})

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleString('zh-CN')
}

onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 1000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
}

.el-header {
  background-color: #f5f7fa;
}

.el-main {
  background-color: #f5f7fa;
}

.el-menu {
  border-right: none;
}
</style>
