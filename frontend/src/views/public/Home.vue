<template>
  <div>
    <section class="home-hero">
      <div class="home-hero__content">
        <span class="hero-eyebrow">AI 服务协作市场</span>
        <h1>让 AI 工程师和高质量需求更快匹配</h1>
        <p>面向 RAG、Agent、大模型部署、ComfyUI、CV/OCR 等落地场景，集中发现工程师、服务包和可交付项目。</p>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="$router.push('/demands')">浏览需求</el-button>
          <el-button size="large" @click="$router.push('/developers')">找 AI 工程师</el-button>
        </div>
        <div class="hero-metrics">
          <div class="hero-metric">
            <strong>RAG</strong>
            <span>知识库与检索增强</span>
          </div>
          <div class="hero-metric">
            <strong>Agent</strong>
            <span>自动化工作流开发</span>
          </div>
          <div class="hero-metric">
            <strong>LLM</strong>
            <span>模型部署与集成</span>
          </div>
        </div>
      </div>
    </section>
    <div class="page-container">
      <div class="section-head">
        <div>
          <h2>热门服务</h2>
          <p>快速采购标准化 AI 交付能力</p>
        </div>
        <el-button @click="$router.push('/services')">查看全部</el-button>
      </div>
      <el-row :gutter="16" v-loading="loading">
        <el-col :span="8" v-for="s in services" :key="s.id" style="margin-bottom:16px;">
          <el-card shadow="hover" @click="$router.push('/services/'+s.id)" style="cursor:pointer;">
            <h3 class="market-card-title">{{ s.title }}</h3>
            <div class="muted" style="margin-bottom:8px;">{{ s.category }} · 交付 {{ s.deliveryDays }} 天</div>
            <div class="price">{{ formatMoney(s.price) }} 起</div>
            <div style="margin-top:8px;" class="muted">服务商：{{ s.developerNickname || s.developerUsername }}</div>
          </el-card>
        </el-col>
        <el-empty v-if="!loading && services.length === 0" description="暂无服务" />
      </el-row>

      <div class="section-head" style="margin-top:34px;">
        <div>
          <h2>最新需求</h2>
          <p>发现真实项目，评估预算与技能匹配度</p>
        </div>
        <el-button @click="$router.push('/demands')">进入需求大厅</el-button>
      </div>
      <el-row :gutter="16" v-loading="dLoading">
        <el-col :span="12" v-for="d in demands" :key="d.id" style="margin-bottom:16px;">
          <el-card shadow="hover" @click="$router.push('/demands/'+d.id)" style="cursor:pointer;">
            <h3 class="market-card-title">{{ d.title }}</h3>
            <div class="muted">{{ d.category }}</div>
            <div class="market-card-desc">{{ truncate(d.description) }}</div>
            <div class="price">预算 {{ formatMoney(d.budgetMin) }} ~ {{ formatMoney(d.budgetMax) }}</div>
          </el-card>
        </el-col>
        <el-empty v-if="!dLoading && demands.length === 0" description="暂无需求" />
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { serviceApi } from '@/api/service'
import { demandApi } from '@/api/demand'
import { formatMoney } from '@/utils/format'

const loading = ref(false)
const dLoading = ref(false)
const services = ref<any[]>([])
const demands = ref<any[]>([])

const truncate = (s: string) => s && s.length > 80 ? s.substring(0, 80) + '...' : s

onMounted(async () => {
  loading.value = true
  try {
    const r = await serviceApi.listPublic({ page: 1, pageSize: 6 })
    services.value = r.list || []
  } finally { loading.value = false }
  dLoading.value = true
  try {
    const r = await demandApi.listPublic({ page: 1, pageSize: 6 })
    demands.value = r.list || []
  } finally { dLoading.value = false }
})
</script>
