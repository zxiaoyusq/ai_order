<template>
  <el-form label-width="120px">
    <el-form-item label="服务标题" required>
      <el-input v-model="form.title" placeholder="例：RAG 知识库系统开发" />
    </el-form-item>
    <el-form-item label="服务分类" required>
      <el-select v-model="form.category" filterable allow-create style="width:100%;">
        <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
      </el-select>
    </el-form-item>
    <el-form-item label="服务描述">
      <el-input v-model="form.description" type="textarea" :rows="5" />
    </el-form-item>
    <el-form-item label="交付内容">
      <el-input v-model="form.deliverables" type="textarea" :rows="3" placeholder="一行一项" />
    </el-form-item>
    <el-form-item label="不包含">
      <el-input v-model="form.exclusions" type="textarea" :rows="3" />
    </el-form-item>
    <el-form-item label="价格（元）" required>
      <el-input-number v-model="form.price" :min="0" :precision="2" />
    </el-form-item>
    <el-form-item label="交付天数" required>
      <el-input-number v-model="form.deliveryDays" :min="1" />
    </el-form-item>
    <el-form-item label="售后说明">
      <el-input v-model="form.afterSales" type="textarea" :rows="2" />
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
