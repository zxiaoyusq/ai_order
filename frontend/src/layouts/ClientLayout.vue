<template>
  <el-container class="workspace-shell">
    <el-aside class="workspace-aside" width="240px">
      <div class="workspace-brand">
        需求方工作台
      </div>
      <el-menu
        class="workspace-menu"
        :default-active="route.path"
        background-color="transparent"
        text-color="#9eb3bf"
        active-text-color="#38d8c4"
        router
      >
        <el-menu-item index="/client/dashboard">首页</el-menu-item>
        <el-menu-item index="/client/profile">个人资料</el-menu-item>
        <el-menu-item index="/client/demands">我的需求</el-menu-item>
        <el-menu-item index="/client/demands/create">发布需求</el-menu-item>
        <el-menu-item index="/client/quotes">收到的报价</el-menu-item>
        <el-menu-item index="/client/orders">我的订单</el-menu-item>
        <el-menu-item index="/client/messages">消息中心</el-menu-item>
        <el-menu-item index="/services">浏览服务市场</el-menu-item>
        <el-menu-item index="/developers">浏览工程师</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="workspace-header">
        <div>欢迎，{{ auth.user?.nickname || auth.user?.username }}</div>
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
