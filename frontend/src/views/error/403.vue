<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

/**
 * 返回首页。
 */
function goHome() {
  router.replace('/')
}
</script>

<template>
  <div class="error-page">
    <div class="error-card">
      <span class="error-code">403</span>
      <h1 class="error-title">无访问权限</h1>
      <p class="error-desc">当前账号没有访问该页面的权限，请联系管理员分配菜单权限。</p>
      <el-button type="primary" @click="goHome">返回首页</el-button>
    </div>
  </div>
</template>

<style scoped>
.error-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 24px;
  background-color: var(--ea-background);
}

.error-card {
  width: 100%;
  max-width: 420px;
  padding: 40px 32px;
  text-align: center;
  background-color: var(--ea-surface);
  border: 1px solid var(--ea-border);
  border-radius: var(--ea-radius);
}

.error-code {
  display: block;
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 56px;
  font-weight: 700;
  line-height: 1;
  color: var(--ea-primary);
}

.error-title {
  margin: 16px 0 8px;
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 20px;
  font-weight: 600;
}

.error-desc {
  margin: 0 0 24px;
  color: var(--ea-text-secondary);
  font-size: 14px;
  line-height: 22px;
}
</style>
