<template>
  <div class="login-container">
    <!-- SVG 风电场背景 -->
    <div class="bg-layer"></div>
    <!-- 半透明遮罩层 -->
    <div class="overlay"></div>

    <!-- 左侧品牌区域 -->
    <div class="brand-panel">
      <div class="brand-content">
        <div class="wind-icon">
          <svg viewBox="0 0 80 80" width="80" height="80">
            <circle cx="40" cy="30" r="5" fill="#1890ff"/>
            <line x1="40" y1="30" x2="40" y2="-10" stroke="#1890ff" stroke-width="3" stroke-linecap="round"/>
            <line x1="40" y1="30" x2="74" y2="50" stroke="#1890ff" stroke-width="3" stroke-linecap="round"/>
            <line x1="40" y1="30" x2="6" y2="50" stroke="#1890ff" stroke-width="3" stroke-linecap="round"/>
            <rect x="37" y="30" width="6" height="45" rx="3" fill="#1890ff" opacity="0.6"/>
          </svg>
        </div>
        <h1 class="brand-title">风电场建设工程<br/>进度管理平台</h1>
        <p class="brand-en">Wind Power Construction<br/>Progress Management System</p>
        <div class="brand-features">
          <div class="feature-item">
            <div class="feature-dot"></div>
            <span>项目进度实时追踪</span>
          </div>
          <div class="feature-item">
            <div class="feature-dot"></div>
            <span>多角色协同管理</span>
          </div>
          <div class="feature-item">
            <div class="feature-dot"></div>
            <span>数据可视化分析</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录卡片 -->
    <div class="login-card">
      <div class="card-inner">
        <div class="login-header">
          <h2 class="login-title">欢迎登录</h2>
          <p class="login-subtitle">请输入您的账号信息</p>
        </div>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="用户名"
              size="large"
              :prefix-icon="User"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="密码"
              size="large"
              show-password
              :prefix-icon="Lock"
            />
          </el-form-item>

          <div class="login-options">
            <el-checkbox v-model="rememberPwd">记住密码</el-checkbox>
          </div>

          <el-form-item>
            <el-button
              type="primary"
              class="login-btn"
              size="large"
              :loading="loading"
              @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>

          <div class="login-footer">
            <span>还没有账号？</span>
            <router-link to="/register" class="register-link">立即注册</router-link>
          </div>
        </el-form>
      </div>
    </div>

    <!-- 底部版权 -->
    <div class="copyright">© 2026 风电场建设工程进度管理平台</div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const loading = ref(false)
const rememberPwd = ref(false)

const loginForm = reactive({ username: '', password: '' })
const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.loginAction(loginForm.username, loginForm.password)
    if (rememberPwd.value) {
      localStorage.setItem('remember_user', loginForm.username)
    } else {
      localStorage.removeItem('remember_user')
    }
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (err) {
    ElMessage.error(err.response?.data?.msg || err.message || '登录失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  const saved = localStorage.getItem('remember_user')
  if (saved) {
    loginForm.username = saved
    rememberPwd.value = true
  }
})
</script>

<style scoped>
.login-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: #0a1628;
}

/* SVG 背景层 */
.bg-layer {
  position: absolute;
  inset: 0;
  background: url('@/assets/wind-farm-bg.svg') center/cover no-repeat;
  z-index: 0;
}
.overlay {
  position: absolute;
  inset: 0;
  background: rgba(8, 22, 48, 0.35);
  z-index: 1;
}

/* 左侧品牌面板 */
.brand-panel {
  position: relative;
  z-index: 2;
  width: 440px;
  margin-right: 80px;
  color: #fff;
}
.brand-content {
  animation: fadeInLeft 0.8s ease-out;
}
.wind-icon {
  margin-bottom: 24px;
  filter: drop-shadow(0 0 20px rgba(24, 144, 255, 0.5));
}
.brand-title {
  font-size: 36px;
  font-weight: 700;
  line-height: 1.4;
  margin: 0 0 12px;
  letter-spacing: 2px;
  text-shadow: 0 2px 20px rgba(0, 0, 0, 0.5);
}
.brand-en {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.55);
  line-height: 1.8;
  margin: 0 0 40px;
  letter-spacing: 1px;
}
.brand-features {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
  color: rgba(255, 255, 255, 0.75);
}
.feature-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #1890ff;
  box-shadow: 0 0 10px rgba(24, 144, 255, 0.6);
  flex-shrink: 0;
}

/* 右侧登录卡片 */
.login-card {
  position: relative;
  z-index: 2;
  width: 400px;
  padding: 48px 40px 40px;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 20px;
  box-shadow: 0 8px 60px rgba(0, 0, 0, 0.4);
  animation: fadeInRight 0.8s ease-out;
}
.card-inner {
  position: relative;
}

/* 标题 */
.login-header {
  margin-bottom: 36px;
}
.login-title {
  font-size: 26px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 8px;
  letter-spacing: 2px;
}
.login-subtitle {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
  margin: 0;
}

/* 表单样式 */
.login-form :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 10px;
  box-shadow: none;
  transition: all 0.3s;
}
.login-form :deep(.el-input__wrapper:hover) {
  border-color: rgba(24, 144, 255, 0.4);
}
.login-form :deep(.el-input__wrapper.is-focus) {
  border-color: #1890ff;
  background: rgba(255, 255, 255, 0.1);
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.15);
}
.login-form :deep(.el-input__inner) {
  color: #fff;
}
.login-form :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.35);
}
.login-form :deep(.el-input__prefix .el-icon) {
  color: rgba(255, 255, 255, 0.45);
}
.login-form :deep(.el-form-item__error) {
  color: #ff6b6b;
}

/* 记住密码 */
.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}
.login-options :deep(.el-checkbox__label) {
  color: rgba(255, 255, 255, 0.6);
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  border-radius: 10px;
  background: linear-gradient(135deg, #1890ff, #096dd9);
  border: none;
  letter-spacing: 6px;
  font-weight: 600;
  box-shadow: 0 6px 20px rgba(24, 144, 255, 0.35);
  transition: all 0.3s;
}
.login-btn:hover {
  background: linear-gradient(135deg, #40a9ff, #1890ff);
  box-shadow: 0 8px 28px rgba(24, 144, 255, 0.5);
  transform: translateY(-1px);
}

/* 注册链接 */
.login-footer {
  text-align: center;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.45);
  margin-top: 16px;
}
.register-link {
  color: #1890ff;
  text-decoration: none;
  margin-left: 4px;
  font-weight: 500;
  transition: color 0.2s;
}
.register-link:hover {
  color: #40a9ff;
  text-decoration: underline;
}

/* 底部版权 */
.copyright {
  position: absolute;
  bottom: 24px;
  left: 50%;
  transform: translateX(-50%);
  color: rgba(255, 255, 255, 0.25);
  font-size: 12px;
  z-index: 2;
}

/* 动画 */
@keyframes fadeInLeft {
  from { opacity: 0; transform: translateX(-40px); }
  to { opacity: 1; transform: translateX(0); }
}
@keyframes fadeInRight {
  from { opacity: 0; transform: translateX(40px); }
  to { opacity: 1; transform: translateX(0); }
}

/* 响应式适配 */
@media (max-width: 960px) {
  .login-container {
    flex-direction: column;
    padding: 40px 20px;
  }
  .brand-panel {
    width: auto;
    margin-right: 0;
    margin-bottom: 40px;
    text-align: center;
  }
  .brand-title {
    font-size: 26px;
  }
  .brand-features {
    align-items: center;
  }
  .login-card {
    width: min(400px, 90vw);
  }
}
</style>
