<template>
  <el-container class="workspace-shell">
    <el-aside class="workspace-aside" width="240px">
      <div class="workspace-brand">
        管理后台
      </div>
      <el-menu
        class="workspace-menu"
        :default-active="route.path"
        background-color="transparent"
        text-color="#9eb3bf"
        active-text-color="#38d8c4"
        router
      >
        <el-menu-item index="/admin/dashboard">总览</el-menu-item>
        <el-menu-item index="/admin/users">用户管理</el-menu-item>
        <el-menu-item index="/admin/developers">工程师审核</el-menu-item>
        <el-menu-item index="/admin/services">服务审核</el-menu-item>
        <el-menu-item index="/admin/demands">需求审核</el-menu-item>
        <el-menu-item index="/admin/orders">订单管理</el-menu-item>
        <el-menu-item index="/admin/finance">财务管理</el-menu-item>
        <el-menu-item index="/admin/reviews">评价管理</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="workspace-header">
        <div>欢迎，{{ auth.user?.nickname || auth.user?.username }}（管理员）</div>
        <el-button @click="logout">退出</el-button>
      </el-header>
      <el-main class="workspace-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
const logout = () => { auth.clear(); router.push('/') }
</script>
