<template>
  <!-- 个人中心页面 -->
  <div class="profile-container">
    <el-row :gutter="16">
      <!-- 左侧：头像卡片 -->
      <el-col :xs="24" :sm="24" :md="8" :lg="6">
        <el-card shadow="never" class="avatar-card">
          <div class="avatar-section">
            <!-- 头像展示 -->
            <el-avatar :size="100" :src="avatarUrl" class="user-avatar">
              <el-icon :size="40"><UserFilled /></el-icon>
            </el-avatar>
            <h3 class="user-name">{{ profileData.realName || profileData.username }}</h3>
            <p class="user-role">{{ profileData.username }}</p>
            <!-- 上传头像 -->
            <el-upload
              :action="'#'"
              :http-request="handleAvatarUpload"
              :show-file-list="false"
              :before-upload="beforeAvatarUpload"
              accept=".jpg,.jpeg,.png"
            >
              <el-button type="primary" plain size="small" style="margin-top: 12px">
                <el-icon><Upload /></el-icon>
                更换头像
              </el-button>
            </el-upload>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：信息与密码Tabs -->
      <el-col :xs="24" :sm="24" :md="16" :lg="18">
        <el-card shadow="never">
          <el-tabs v-model="activeTab">
            <!-- Tab1 - 基本信息 -->
            <el-tab-pane label="基本信息" name="info">
              <el-form
                ref="infoFormRef"
                :model="infoForm"
                :rules="infoRules"
                label-width="90px"
                style="max-width: 500px; margin-top: 16px"
              >
                <el-form-item label="用户名">
                  <el-input :model-value="profileData.username" disabled />
                </el-form-item>
                <el-form-item label="真实姓名" prop="realName">
                  <el-input v-model="infoForm.realName" placeholder="请输入真实姓名" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="infoLoading" @click="handleSaveInfo">
                    保存修改
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- Tab2 - 修改密码 -->
            <el-tab-pane label="修改密码" name="password">
              <el-form
                ref="pwdFormRef"
                :model="pwdForm"
                :rules="pwdRules"
                label-width="110px"
                style="max-width: 500px; margin-top: 16px"
              >
                <el-form-item label="当前密码" prop="oldPassword">
                  <el-input
                    v-model="pwdForm.oldPassword"
                    type="password"
                    show-password
                    placeholder="请输入当前密码"
                  />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input
                    v-model="pwdForm.newPassword"
                    type="password"
                    show-password
                    placeholder="请输入新密码（至少6位）"
                  />
                </el-form-item>
                <el-form-item label="确认新密码" prop="confirmNewPassword">
                  <el-input
                    v-model="pwdForm.confirmNewPassword"
                    type="password"
                    show-password
                    placeholder="请再次输入新密码"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="pwdLoading" @click="handleSavePassword">
                    修改密码
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
/**
 * 个人中心页面
 * 包含头像上传、基本信息修改、密码修改功能
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled, Upload } from '@element-plus/icons-vue'
import { getProfile, updateProfile, updatePassword, updateAvatar } from '@/api/profile'
import { uploadFile } from '@/api/file'
import { useUserStore } from '@/store/user'
import { resolveUploadUrl } from '@/utils/file'

const userStore = useUserStore()

// 当前Tab
const activeTab = ref('info')
// 个人信息原始数据
const profileData = ref({})

// 头像地址（计算属性）
const avatarUrl = computed(() => {
  const avatar = profileData.value.avatar
  return resolveUploadUrl(avatar)
})

// === 基本信息表单 ===
const infoFormRef = ref(null)
const infoLoading = ref(false)
const infoForm = reactive({
  realName: '',
  phone: '',
  email: ''
})
const infoRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

// === 密码表单 ===
const pwdFormRef = ref(null)
const pwdLoading = ref(false)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmNewPassword: ''
})
// 确认密码校验器
const validateConfirmPwd = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmNewPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPwd, trigger: 'blur' }
  ]
}

/** 加载个人信息 */
async function loadProfile() {
  try {
    const res = await getProfile()
    profileData.value = res.data || {}
    // 同步到表单
    infoForm.realName = profileData.value.realName || ''
    infoForm.phone = profileData.value.phone || ''
    infoForm.email = profileData.value.email || ''
  } catch {
    ElMessage.error('获取个人信息失败')
  }
}

/** 头像上传前校验 */
function beforeAvatarUpload(file) {
  const validTypes = ['image/jpeg', 'image/jpg', 'image/png']
  if (!validTypes.includes(file.type)) {
    ElMessage.error('只支持 JPG/PNG 格式图片')
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('头像大小不能超过5MB')
    return false
  }
  return true
}

/** 自定义头像上传 */
async function handleAvatarUpload(options) {
  try {
    // 先上传文件
    const uploadRes = await uploadFile(options.file)
    const fileUrl = uploadRes.data
    // 再更新头像
    await updateAvatar(fileUrl)
    profileData.value.avatar = fileUrl
    // 同步到全局用户信息
    await userStore.refreshUserInfo()
    ElMessage.success('头像更新成功')
  } catch {
    ElMessage.error('头像上传失败')
  }
}

/** 保存基本信息 */
async function handleSaveInfo() {
  const valid = await infoFormRef.value.validate().catch(() => false)
  if (!valid) return

  infoLoading.value = true
  try {
    await updateProfile(infoForm)
    ElMessage.success('信息更新成功')
    // 同步到全局用户信息
    await userStore.refreshUserInfo()
    await loadProfile()
  } catch (err) {
    ElMessage.error(err.response?.data?.msg || '更新失败')
  } finally {
    infoLoading.value = false
  }
}

/** 修改密码 */
async function handleSavePassword() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return

  pwdLoading.value = true
  try {
    await updatePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功')
    // 清空密码表单
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmNewPassword = ''
  } catch (err) {
    ElMessage.error(err.response?.data?.msg || '密码修改失败')
  } finally {
    pwdLoading.value = false
  }
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.profile-container {
  padding: 0;
}

/* 头像卡片 */
.avatar-card {
  margin-bottom: 16px;
}
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}
.user-avatar {
  border: 3px solid #e6f7ff;
}
.user-name {
  margin: 12px 0 4px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}
.user-role {
  margin: 0;
  font-size: 13px;
  color: #909399;
}
</style>
