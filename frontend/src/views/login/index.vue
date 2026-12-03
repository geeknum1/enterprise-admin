<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  CircleCheck,
  Document,
  Lock,
  Management,
  User,
  WarningFilled,
} from '@element-plus/icons-vue'
import { login } from '@/api/auth'
import { setToken, setUserInfo } from '@/utils/auth'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const errorMessage = ref('')

const form = reactive({
  username: '',
  password: '',
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, max: 20, message: '密码长度需为8~20位', trigger: 'blur' },
  ],
}

/**
 * 提交登录。
 */
async function handleLogin() {
  if (!formRef.value) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  errorMessage.value = ''
  loading.value = true
  try {
    const data = await login(form)
    setToken(data.token)
    setUserInfo(data.user)
    ElMessage.success('登录成功')
    router.replace('/dashboard')
  } catch (error) {
    errorMessage.value = error?.message || '登录失败，请稍后重试'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <section class="login-brand">
      <div class="brand-head">
        <div class="brand-logo">
          <el-icon aria-hidden="true"><Management /></el-icon>
        </div>
        <div>
          <span class="brand-name">enterprise-admin</span>
          <span class="brand-sub">中小企业通用后台管理系统</span>
        </div>
      </div>

      <div class="brand-hero">
        <h1 class="brand-title">组织、权限与审计，<br>开箱即用。</h1>
        <p class="brand-desc">
          统一账号认证与 RBAC 菜单按钮级权限控制，覆盖部门组织架构与全链路操作、登录审计日志。
        </p>

        <div class="brand-features">
          <div class="feature-item">
            <div class="feature-title">
              <el-icon aria-hidden="true"><CircleCheck /></el-icon>
              <span>RBAC 细粒度权限</span>
            </div>
            <p>菜单、按钮与接口三重校验</p>
          </div>
          <div class="feature-item">
            <div class="feature-title">
              <el-icon aria-hidden="true"><Document /></el-icon>
              <span>全链路审计留痕</span>
            </div>
            <p>敏感参数自动脱敏，90 天可溯</p>
          </div>
        </div>
      </div>

      <footer class="brand-footer">
        <span class="mono">v1.0 · SINGLE-TENANT</span>
        <span>JWT 会话校验</span>
      </footer>
    </section>

    <section class="login-panel">
      <div class="login-card">
        <div class="mobile-brand">
          <div class="brand-logo">
            <el-icon aria-hidden="true"><Management /></el-icon>
          </div>
          <span>enterprise-admin</span>
        </div>

        <div class="login-head">
          <h2 class="login-title">登录后台管理系统</h2>
          <p class="login-subtitle">请输入管理员或内部员工账号密码</p>
        </div>

        <div v-if="errorMessage" class="login-alert" role="alert">
          <el-icon class="alert-icon" aria-hidden="true"><WarningFilled /></el-icon>
          <span>{{ errorMessage }}</span>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          @keyup.enter="handleLogin"
        >
          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="form.username"
              :prefix-icon="User"
              size="large"
              name="username"
              autocomplete="username"
              placeholder="4~20 位字母、数字或下划线"
              clearable
            />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              :prefix-icon="Lock"
              size="large"
              type="password"
              name="password"
              autocomplete="current-password"
              placeholder="8~20 位，包含字母和数字"
              show-password
            />
          </el-form-item>
          <el-button
            class="login-button"
            type="primary"
            size="large"
            :loading="loading"
            @click="handleLogin"
          >
            登录系统
          </el-button>
        </el-form>

        <div class="login-foot">
          <span class="foot-item">
            <el-icon aria-hidden="true"><Lock /></el-icon>
            <span>连续失败 5 次将锁定 10 分钟</span>
          </span>
          <span>有效期 24 小时</span>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.login-page {
  display: grid;
  grid-template-columns: 5fr 7fr;
  min-height: 100vh;
  background-color: var(--ea-background);
}

.login-brand {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 32px;
  background-color: #27272a;
  color: #fafafa;
}

.brand-head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 6px;
  background-color: var(--ea-primary);
  color: var(--ea-on-primary);
  font-size: 20px;
}

.brand-name {
  display: block;
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 18px;
  font-weight: 600;
}

.brand-sub {
  display: block;
  color: #d4d4d8;
  font-size: 11px;
  letter-spacing: 0.2px;
}

.brand-hero {
  max-width: 460px;
}

.brand-title {
  margin: 0;
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 36px;
  line-height: 44px;
  font-weight: 700;
  letter-spacing: -0.5px;
}

.brand-desc {
  margin: 20px 0 0;
  color: #e4e4e7;
  font-size: 15px;
  line-height: 22px;
}

.brand-features {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid rgba(113, 113, 122, 0.3);
}

.feature-title {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #b7c4ff;
  font-size: 12px;
  font-weight: 500;
}

.feature-item p {
  margin: 4px 0 0;
  color: #d4d4d8;
  font-size: 13px;
}

.brand-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #d4d4d8;
  font-size: 13px;
}

.brand-footer .mono {
  font-size: 12px;
}

.login-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.login-card {
  width: 100%;
  max-width: 448px;
  padding: 32px;
  background-color: #ffffff;
  border: 1px solid var(--ea-border);
  border-radius: var(--ea-radius);
}

.login-head {
  margin-bottom: 24px;
}

.login-title {
  margin: 0;
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 24px;
  line-height: 32px;
  font-weight: 600;
}

.login-subtitle {
  margin: 6px 0 0;
  color: var(--ea-text-secondary);
  font-size: 14px;
}

.login-alert {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 16px;
  padding: 10px 14px;
  border: 1px solid rgba(186, 26, 26, 0.3);
  border-radius: 6px;
  background-color: var(--ea-error-container);
  color: var(--ea-on-error-container);
  font-size: 13px;
}

.alert-icon {
  margin-top: 2px;
  color: var(--ea-error);
  flex-shrink: 0;
}

.login-button {
  width: 100%;
  margin-top: 8px;
}

.login-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--ea-border);
  color: var(--ea-text-secondary);
  font-size: 13px;
}

.foot-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.mobile-brand {
  display: none;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 14px;
  font-weight: 600;
}

.mobile-brand .brand-logo {
  width: 32px;
  height: 32px;
  font-size: 18px;
}

@media (max-width: 1024px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .login-brand {
    display: none;
  }

  .mobile-brand {
    display: flex;
  }
}
</style>
