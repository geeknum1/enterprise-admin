<script setup>
defineProps({
  /** 模块名称 */
  title: {
    type: String,
    default: '模块',
  },
})
</script>

<template>
  <el-card class="module-placeholder" shadow="never">
    <h2 class="module-title">{{ title }}</h2>
    <p class="module-tip">模块页面建设中</p>
  </el-card>
</template>

<style scoped>
.module-placeholder {
  min-height: 240px;
  border-radius: 8px;
}

.module-title {
  margin: 0 0 8px;
  font-size: 20px;
  color: #303133;
}

.module-tip {
  margin: 0;
  color: #909399;
}
</style>
