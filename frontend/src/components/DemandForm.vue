<template>
  <el-form label-width="120px">
    <el-form-item label="标题" required>
      <el-input v-model="form.title" placeholder="给您的需求起一个标题" />
    </el-form-item>
    <el-form-item label="分类" required>
      <el-select v-model="form.category" filterable allow-create style="width:100%;">
        <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
      </el-select>
    </el-form-item>
    <el-form-item label="详细描述" required>
      <el-input v-model="form.description" type="textarea" :rows="6" placeholder="请描述背景、目标、交付物、关键约束等" />
    </el-form-item>
    <el-form-item label="所需技能">
      <el-input v-model="form.skills" placeholder="例：LangChain, RAG, PostgreSQL, FastAPI（逗号分隔）" />
    </el-form-item>
    <el-form-item label="预算范围（元）">
      <el-input-number v-model="form.budgetMin" :min="0" :precision="2" />
      <span style="margin:0 8px;">~</span>
      <el-input-number v-model="form.budgetMax" :min="0" :precision="2" />
    </el-form-item>
    <el-form-item label="期望交付天数">
      <el-input-number v-model="form.expectedDeliveryDays" :min="1" />
    </el-form-item>
    <el-form-item label="远程交付">
      <el-switch v-model="form.remote" />
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
const form = defineModel<any>({ required: true })
const categories = [
  'RAG 知识库', 'Agent 智能体', '大模型部署', 'LLM 微调',
  'ComfyUI', 'Stable Diffusion', '语音/TTS', 'CV/OCR', '数据爬取', '其他'
]
</script>
