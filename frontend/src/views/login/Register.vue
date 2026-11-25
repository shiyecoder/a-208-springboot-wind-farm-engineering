<template>
  <div class="register-container">
    <div class="bg-layer"></div>
    <div class="overlay"></div>

    <!-- 左侧品牌 -->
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
          <div class="feature-item"><div class="feature-dot"></div><span>项目进度实时追踪</span></div>
          <div class="feature-item"><div class="feature-dot"></div><span>多角色协同管理</span></div>
          <div class="feature-item"><div class="feature-dot"></div><span>数据可视化分析</span></div>
        </div>
      </div>
    </div>

    <!-- 注册卡片 -->
    <div class="register-card">
      <div class="card-inner">
        <div class="register-header">
          <h2 class="register-title">用户注册</h2>
          <p class="register-subtitle">创建您的账号</p>
        </div>

        <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="registerRules"
          class="register-form"
          label-width="0"
          @keyup.enter="handleRegister"
        >
          <el-form-item prop="username">
            <el-input v-model="registerForm.username" placeholder="用户名" size="large" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="registerForm.password" type="password" placeholder="密码（至少6位）" size="large" show-password :prefix-icon="Lock" />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input v-model="registerForm.confirmPassword" type="password" placeholder="确认密码" size="large" show-password :prefix-icon="Lock" />
          </el-form-item>
          <el-form-item prop="realName">
            <el-input v-model="registerForm.realName" placeholder="真实姓名" size="large" :prefix-icon="UserFilled" />
          </el-form-item>
          <el-form-item prop="phone">
            <el-input v-model="registerForm.phone" placeholder="手机号" size="large" :prefix-icon="Phone" />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" class="register-btn" size="large" :loading="loading" @click="handleRegister">
              {{ loading ? '注册中...' : '注 册' }}
            </el-button>
          </el-form-item>

          <div class="register-footer">
            <span>已有账号？</span>
            <router-link to="/login" class="login-link">返回登录</router-link>
          </div>
        </el-form>
      </div>
    </div>

    <div class="copyright">© 2026 风电场建设工程进度管理平台</div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, UserFilled, Phone } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { register } from '@/api/auth'

const router = useRouter()
const registerFormRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '', password: '', confirmPassword: '', realName: '', phone: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) callback(new Error('两次输入的密码不一致'))
  else callback()
}

const registerRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

async function handleRegister() {
  const valid = await registerFormRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await register({
      username: registerForm.username,
      password: registerForm.password,
      realName: registerForm.realName,
      phone: registerForm.phone
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (err) {
    ElMessage.error(err.response?.data?.msg || err.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  width: 100vw;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  background: #0a1628;
}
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

/* 品牌面板 */
.brand-panel {
  position: relative;
  z-index: 2;
  width: 440px;
  margin-right: 80px;
  color: #fff;
}
.brand-content { animation: fadeInLeft 0.8s ease-out; }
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
.brand-features { display: flex; flex-direction: column; gap: 16px; }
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

/* 注册卡片 */
.register-card {
  position: relative;
  z-index: 2;
  width: 400px;
  padding: 40px 40px 32px;
  background: rgba(255, 255, 255, 0.08);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 20px;
  box-shadow: 0 8px 60px rgba(0, 0, 0, 0.4);
  animation: fadeInRight 0.8s ease-out;
}
.register-header { margin-bottom: 28px; }
.register-title {
  font-size: 26px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 8px;
  letter-spacing: 2px;
}
.register-subtitle {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
  margin: 0;
}

/* 表单 */
.register-form :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 10px;
  box-shadow: none;
  transition: all 0.3s;
}
.register-form :deep(.el-input__wrapper:hover) {
  border-color: rgba(24, 144, 255, 0.4);
}
.register-form :deep(.el-input__wrapper.is-focus) {
  border-color: #1890ff;
  background: rgba(255, 255, 255, 0.1);
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.15);
}
.register-form :deep(.el-input__inner) { color: #fff; }
.register-form :deep(.el-input__inner::placeholder) { color: rgba(255, 255, 255, 0.35); }
.register-form :deep(.el-input__prefix .el-icon) { color: rgba(255, 255, 255, 0.45); }
.register-form :deep(.el-form-item__error) { color: #ff6b6b; }

.register-btn {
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
.register-btn:hover {
  background: linear-gradient(135deg, #40a9ff, #1890ff);
  box-shadow: 0 8px 28px rgba(24, 144, 255, 0.5);
  transform: translateY(-1px);
}

.register-footer {
  text-align: center;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.45);
  margin-top: 12px;
}
.login-link {
  color: #1890ff;
  text-decoration: none;
  margin-left: 4px;
  font-weight: 500;
  transition: color 0.2s;
}
.login-link:hover {
  color: #40a9ff;
  text-decoration: underline;
}

.copyright {
  position: absolute;
  bottom: 24px;
  left: 50%;
  transform: translateX(-50%);
  color: rgba(255, 255, 255, 0.25);
  font-size: 12px;
  z-index: 2;
}

@keyframes fadeInLeft {
  from { opacity: 0; transform: translateX(-40px); }
  to { opacity: 1; transform: translateX(0); }
}
@keyframes fadeInRight {
  from { opacity: 0; transform: translateX(40px); }
  to { opacity: 1; transform: translateX(0); }
}

@media (max-width: 960px) {
  .register-container { flex-direction: column; padding: 40px 20px; }
  .brand-panel { width: auto; margin-right: 0; margin-bottom: 32px; text-align: center; }
  .brand-title { font-size: 26px; }
  .brand-features { align-items: center; }
  .register-card { width: min(400px, 90vw); }
}
</style>
