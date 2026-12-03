<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { updatePassword } from '@/api/auth'
import { usePermissionStore } from '@/stores/permission'
import { removeToken } from '@/utils/auth'
import { resetDynamicRoutes } from '@/router/dynamic'

const router = useRouter()
const permissionStore = usePermissionStore()

const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const user = computed(() => permissionStore.user || {})
const roleNames = computed(() =>
  (permissionStore.roles || []).map((role) => role.roleName).join('、') || '-',
)
const avatarText = computed(() =>
  (user.value.nickname || user.value.username || '管').slice(0, 1),
)

const rules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    {
      pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,20}$/,
      message: '密码需为8~20位且同时包含字母和数字',
      trigger: 'blur',
    },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.newPassword) {
          callback(new Error('两次输入的密码不一致'))
          return
        }
        callback()
      },
      trigger: 'blur',
    },
  ],
}

/**
 * 提交修改密码。
 */
async function handleSubmit() {
  if (!formRef.value) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  submitting.value = true
  try {
    await updatePassword({
      oldPassword: form.oldPassword,
      newPassword: form.newPassword,
    })
    removeToken()
    permissionStore.reset()
    resetDynamicRoutes(router)
    ElMessage.success('密码修改成功，请重新登录')
    router.replace('/login')
  } catch {
    // 错误提示由响应拦截器统一处理
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="profile-page">
    <section class="surface-card profile-card">
      <div class="profile-head">
        <div class="avatar">{{ avatarText }}</div>
        <div class="profile-title">
          <h1>{{ user.nickname || user.username || '管理员' }}</h1>
          <span class="tag-pill is-primary">{{ roleNames }}</span>
        </div>
      </div>

      <div class="info-grid">
        <div class="info-item">
          <span class="info-label">用户名</span>
          <span class="info-value mono">{{ user.username || '-' }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">姓名</span>
          <span class="info-value">{{ user.nickname || '-' }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">所属部门</span>
          <span class="info-value">{{ user.deptName || '-' }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">角色</span>
          <span class="info-value">{{ roleNames }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">手机号</span>
          <span class="info-value mono">{{ user.mobile || '-' }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">邮箱</span>
          <span class="info-value mono">{{ user.email || '-' }}</span>
        </div>
      </div>
    </section>

    <section class="surface-card password-card">
      <div class="card-head">
        <h2 class="card-title">修改密码</h2>
        <span class="card-hint">修改成功后需要重新登录</span>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        class="password-form"
      >
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input
            v-model="form.oldPassword"
            type="password"
            placeholder="请输入旧密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="form.newPassword"
            type="password"
            placeholder="8~20 位，需包含字母和数字"
            show-password
          />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            show-password
          />
        </el-form-item>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          保存新密码
        </el-button>
      </el-form>
    </section>
  </div>
</template>

<style scoped>
.profile-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
  max-width: 960px;
}

.profile-card {
  padding: 24px;
}

.profile-head {
  display: flex;
  align-items: center;
  gap: 16px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--ea-border);
}

.avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background-color: var(--ea-primary);
  color: var(--ea-on-primary);
  font-size: 22px;
  font-weight: 600;
}

.profile-title h1 {
  margin: 0 0 6px;
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 22px;
  font-weight: 600;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 20px 32px;
  padding-top: 20px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  color: var(--ea-text-secondary);
  font-size: 12px;
  font-weight: 500;
}

.info-value {
  color: var(--ea-text);
  font-size: 14px;
}

.password-card {
  padding: 24px;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.card-title {
  margin: 0;
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 18px;
  font-weight: 600;
}

.card-hint {
  color: var(--ea-text-secondary);
  font-size: 13px;
}

.password-form {
  max-width: 420px;
}

.password-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

@media (max-width: 768px) {
  .info-grid {
    grid-template-columns: 1fr;
  }
}

/* 编辑部式重构：平面分区与发丝分隔线 */
.profile-page {
  gap: 0;
  max-width: 880px;
}

.profile-card {
  padding: 0 0 32px;
  background-color: transparent;
  border: none;
  border-bottom: 1px solid var(--ea-border);
  border-radius: 0;
}

.profile-head {
  padding-bottom: 24px;
}

.avatar {
  width: 48px;
  height: 48px;
  background-color: var(--ea-text);
  color: var(--ea-background);
  font-size: 18px;
  font-weight: 600;
}

.profile-title h1 {
  font-size: 24px;
  letter-spacing: -0.4px;
}

.info-grid {
  gap: 22px 40px;
  padding-top: 24px;
}

.info-label {
  font-size: 10px;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.info-value {
  font-size: 14px;
}

.password-card {
  padding: 32px 0 0;
  background-color: transparent;
  border: none;
  border-radius: 0;
}

.card-title {
  font-size: 16px;
}

.password-form {
  max-width: 400px;
  margin-top: 4px;
}

/* Editorial Ink 排版 */
.profile-title h1,
.card-title {
  font-family: 'Fraunces', Georgia, serif;
  font-weight: 600;
  letter-spacing: -0.03em;
}

.profile-title h1 {
  font-size: 28px;
}

.info-label {
  font-family: 'IBM Plex Mono', Consolas, monospace;
  font-size: 9px;
  letter-spacing: 0.14em;
}

.info-value {
  font-size: 14px;
}

.avatar {
  border-radius: 2px;
  background-color: var(--ea-text);
  color: var(--ea-background);
  font-family: 'Fraunces', Georgia, serif;
}

.profile-card {
  border-bottom: 2px solid var(--ea-text);
}
</style>

<style scoped>
/* 方案 2：恢复原型卡片与字体 */
.profile-page {
  gap: 24px;
  max-width: 960px;
}

.profile-card {
  padding: 24px;
  background-color: var(--ea-surface);
  border: 1px solid var(--ea-border);
  border-bottom: 1px solid var(--ea-border);
  border-radius: var(--ea-radius);
}

.profile-head {
  padding-bottom: 20px;
  border-bottom: 1px solid var(--ea-border);
}

.avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background-color: var(--ea-primary);
  color: var(--ea-on-primary);
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 22px;
  font-weight: 600;
}

.profile-title h1,
.card-title {
  font-family: 'Wix Madefor Display', sans-serif;
  font-weight: 600;
  letter-spacing: 0;
}

.profile-title h1 {
  font-size: 22px;
}

.info-grid {
  gap: 20px 32px;
  padding-top: 20px;
}

.info-label {
  font-family: inherit;
  font-size: 12px;
  font-weight: 500;
  letter-spacing: 0;
  text-transform: none;
  color: var(--ea-text-secondary);
}

.info-value {
  font-size: 14px;
}

.password-card {
  padding: 24px;
  background-color: var(--ea-surface);
  border: 1px solid var(--ea-border);
  border-radius: var(--ea-radius);
}

.card-title {
  font-size: 18px;
}

.password-form {
  max-width: 420px;
  margin-top: 0;
}
</style>
