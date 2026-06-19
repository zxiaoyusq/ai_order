<template>
  <el-container class="public-layout">
    <el-header class="public-header">
      <div class="public-header__left">
        <router-link to="/" class="brand-link">AI 研发者接单平台</router-link>
        <el-menu class="public-menu" mode="horizontal" :default-active="active" router :ellipsis="false">
          <el-menu-item index="/developers">AI 工程师</el-menu-item>
          <el-menu-item index="/services">服务市场</el-menu-item>
          <el-menu-item index="/demands">需求大厅</el-menu-item>
        </el-menu>
      </div>
      <div class="public-actions">
        <template v-if="auth.isLoggedIn">
          <el-dropdown>
            <el-button>
              {{ auth.user?.nickname || auth.user?.username }} ({{ roleLabel }})
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goWorkspace">进入工作台</el-dropdown-item>
                <el-dropdown-item divided @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button @click="$router.push('/login')">登录</el-button>
          <el-button type="primary" @click="$router.push('/register')">注册</el-button>
        </template>
      </div>
    </el-header>
    <el-main class="public-main">
      <router-view />
    </el-main>
    <el-footer class="public-footer">
      © {{ new Date().getFullYear() }} AI 研发者接单平台 - MVP
    </el-footer>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const active = computed(() => route.path)

const roleLabel = computed(() => {
  switch (auth.role) {
    case 'CLIENT': return '需求方'
    case 'DEVELOPER': return '工程师'
    case 'ADMIN': return '管理员'
    default: return ''
  }
})

const goWorkspace = () => {
  if (auth.role === 'CLIENT') router.push('/client/dashboard')
  else if (auth.role === 'DEVELOPER') router.push('/dev/dashboard')
  else if (auth.role === 'ADMIN') router.push('/admin/dashboard')
}

const logout = () => {
  auth.clear()
  router.push('/')
}
</script>
