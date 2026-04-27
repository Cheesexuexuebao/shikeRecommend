<template>
  <section class="login-view">
    <div class="page-container login-view__inner">
      <div class="login-hero">
        <div class="login-hero__badge">账号</div>
        <h1>登录</h1>
        <p>登录后开始使用。</p>

        <div class="login-hero__tips soft-panel">
          <strong>演示账号</strong>
          <span>用户名：`user001` ~ `user100`</span>
          <span>密码：`123456`</span>
        </div>
      </div>

      <div class="soft-panel login-card">
        <div class="login-card__header">
          <div class="login-card__eyebrow">登录</div>
          <h2>账号登录</h2>
          <p>输入用户名和密码。</p>
        </div>

        <el-form label-position="top" :model="form" @submit.prevent>
          <el-form-item label="用户名">
            <el-input
              v-model="form.username"
              size="large"
              placeholder="例如 user001"
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <el-form-item label="密码">
            <el-input
              v-model="form.password"
              show-password
              size="large"
              placeholder="请输入密码"
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <el-button
            class="login-card__submit"
            type="warning"
            size="large"
            :loading="userStore.loginLoading"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form>

        <div class="login-card__quick">
          <span>快捷账号：</span>
          <el-tag
            v-for="account in quickAccounts"
            :key="account.username"
            class="login-card__quick-tag"
            round
            effect="plain"
            type="warning"
            @click="fillQuickAccount(account.username)"
          >
            {{ account.label }}
          </el-tag>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const form = reactive({
  username: 'user001',
  password: '123456'
})

const quickAccounts = [
  { username: 'user001', label: '用户 001' },
  { username: 'user018', label: '用户 018' },
  { username: 'user036', label: '用户 036' },
  { username: 'user072', label: '用户 072' }
]

function fillQuickAccount(username) {
  form.username = username
  form.password = '123456'
}

async function handleLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }

  try {
    await userStore.login({
      username: form.username,
      password: form.password
    })
    await userStore.loadBehaviors()
    ElMessage.success('登录成功')
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.replace(redirect || '/')
  } catch (error) {
    ElMessage.error(error.message || '登录失败')
  }
}
</script>

<style scoped>
.login-view {
  min-height: 100vh;
  display: grid;
  align-items: center;
  padding: 36px 0 52px;
}

.login-view__inner {
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  gap: 28px;
  align-items: stretch;
}

.login-hero {
  padding: 34px 10px 34px 0;
}

.login-hero__badge {
  display: inline-flex;
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(255, 194, 84, 0.2);
  color: #9f6502;
  font-size: 0.82rem;
  font-weight: 700;
}

.login-hero h1 {
  margin: 16px 0 14px;
  font-size: clamp(2.3rem, 5vw, 4.2rem);
  line-height: 1.05;
}

.login-hero p {
  margin: 0;
  max-width: 640px;
  color: var(--mt-subtext);
  font-size: 1.02rem;
}

.login-hero__tips {
  display: grid;
  gap: 8px;
  margin-top: 28px;
  padding: 22px 24px;
  width: min(100%, 360px);
}

.login-hero__tips strong {
  font-size: 1rem;
}

.login-hero__tips span {
  color: var(--mt-subtext);
}

.login-card {
  padding: 28px;
  align-self: center;
}

.login-card__header h2 {
  margin: 10px 0 10px;
  font-size: 2rem;
}

.login-card__header p {
  margin: 0 0 20px;
  color: var(--mt-subtext);
}

.login-card__eyebrow {
  display: inline-flex;
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(255, 194, 84, 0.18);
  color: #9f6502;
  font-size: 0.8rem;
  font-weight: 700;
}

.login-card__submit {
  width: 100%;
  margin-top: 6px;
}

.login-card__quick {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
  margin-top: 18px;
  color: var(--mt-subtext);
}

.login-card__quick-tag {
  cursor: pointer;
}

@media (max-width: 920px) {
  .login-view__inner {
    grid-template-columns: 1fr;
  }

  .login-hero {
    padding-right: 0;
  }
}
</style>
