<template>
  <el-container class="app-layout">
    <el-aside :width="collapsed ? '64px' : '200px'" class="app-sider">
      <div class="logo">
        <el-icon :size="24" color="#fff"><Reading /></el-icon>
        <span v-if="!collapsed" class="logo-text">教辅借阅系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        background-color="#001529"
        text-color="#ffffffa6"
        active-text-color="#fff"
        :collapse="collapsed"
        router
      >
        <el-menu-item index="/material">
          <el-icon><Document /></el-icon>
          <span>教辅资料管理</span>
        </el-menu-item>
        <el-menu-item index="/borrow">
          <el-icon><Sort /></el-icon>
          <span>借阅记录管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="app-header">
        <el-icon class="trigger" @click="collapsed = !collapsed">
          <Fold v-if="!collapsed" />
          <Expand v-else />
        </el-icon>
        <span class="header-title">书店教辅资料借阅管理系统</span>
      </el-header>
      <el-main class="app-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>
<script setup>
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { Document, Sort, Reading, Fold, Expand } from '@element-plus/icons-vue'
const collapsed = ref(false)
const route = useRoute()
const activeMenu = computed(() => route.path)
</script>