<template>
  <!-- 用户管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <!-- 用户名搜索 -->
        <el-form-item label="用户名">
          <el-input v-model="queryParams.username" placeholder="请输入用户名" clearable
            @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 真实姓名搜索 -->
        <el-form-item label="真实姓名">
          <el-input v-model="queryParams.realName" placeholder="请输入真实姓名" clearable
            @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 角色下拉筛选 -->
        <el-form-item label="角色">
          <el-select v-model="queryParams.roleId" placeholder="请选择角色" clearable
            style="width: 180px">
            <el-option v-for="item in roleOptions" :key="item.id" :label="item.roleName"
              :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 搜索与重置按钮 -->
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格区域 -->
    <el-card shadow="never" class="table-card">
      <!-- 新增用户按钮 -->
      <div class="table-toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增用户
        </el-button>
      </div>

      <!-- 用户列表表格，不设置固定列宽 -->
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="username" label="用户名" show-overflow-tooltip />
        <el-table-column prop="realName" label="真实姓名" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" show-overflow-tooltip />
        <el-table-column prop="email" label="邮箱" show-overflow-tooltip />
        <el-table-column prop="roleName" label="角色" show-overflow-tooltip />
        <!-- 状态列：启用=success标签，禁用=danger标签 -->
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间列，使用formatDateTime -->
        <el-table-column label="创建时间" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="220">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" link @click="handleResetPwd(row)">重置密码</el-button>
            <!-- 启用/禁用开关 -->
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0"
              @change="handleStatusChange(row)" style="margin: 0 8px" />
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-wrapper">
        <el-pagination v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize" :page-sizes="[10, 20, 50]"
          :total="total" layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData" @current-change="loadData" />
      </div>
    </el-card>

    <!-- 新增/编辑用户弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px">
        <!-- 用户名：仅新增时可编辑 -->
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名"
            :disabled="!!formData.id" />
        </el-form-item>
        <!-- 密码：仅新增时显示 -->
        <el-form-item v-if="!formData.id" label="密码" prop="password">
          <el-input v-model="formData.password" type="password" placeholder="请输入密码"
            show-password />
        </el-form-item>
        <!-- 真实姓名 -->
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="formData.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <!-- 手机号 -->
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <!-- 邮箱 -->
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <!-- 角色选择 -->
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="formData.roleId" placeholder="请选择角色" style="width: 180px">
            <el-option v-for="item in roleOptions" :key="item.id" :label="item.roleName"
              :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 用户管理页面
 * 包含用户列表的增删改查、状态切换、密码重置功能
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { formatDateTime } from '@/utils/date'
import {
  getUserPage, addUser, updateUser, deleteUser,
  resetPassword, updateUserStatus, getRoleList
} from '@/api/system'

// ========== 查询参数 ==========
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  realName: '',
  roleId: undefined
})

// ========== 数据状态 ==========
const tableData = ref([])       // 表格数据
const total = ref(0)            // 数据总数
const loading = ref(false)      // 加载状态
const roleOptions = ref([])     // 角色下拉选项

// ========== 弹窗状态 ==========
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: undefined,
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  roleId: undefined
})

// 表单校验规则
const formRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

// ========== 加载数据 ==========

/** 加载用户列表 */
async function loadData() {
  loading.value = true
  try {
    const res = await getUserPage(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

/** 加载角色下拉选项 */
async function loadRoleOptions() {
  const res = await getRoleList()
  roleOptions.value = res.data || []
}

// ========== 搜索与重置 ==========

/** 搜索 */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

/** 重置查询条件 */
function handleReset() {
  queryParams.username = ''
  queryParams.realName = ''
  queryParams.roleId = undefined
  queryParams.pageNum = 1
  loadData()
}

// ========== 新增与编辑 ==========

/** 重置表单数据 */
function resetForm() {
  formData.id = undefined
  formData.username = ''
  formData.password = ''
  formData.realName = ''
  formData.phone = ''
  formData.email = ''
  formData.roleId = undefined
}

/** 新增用户 */
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增用户'
  dialogVisible.value = true
}

/** 编辑用户 */
function handleEdit(row) {
  resetForm()
  Object.assign(formData, {
    id: row.id,
    username: row.username,
    realName: row.realName,
    phone: row.phone,
    email: row.email,
    roleId: row.roleId
  })
  dialogTitle.value = '编辑用户'
  dialogVisible.value = true
}

/** 提交表单（新增或更新） */
async function handleSubmit() {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (formData.id) {
      // 编辑：调用更新接口
      await updateUser(formData, formData.roleId)
      ElMessage.success('更新成功')
    } else {
      // 新增：调用添加接口
      await addUser(formData, formData.roleId)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

// ========== 状态切换 ==========

/** 切换用户启用/禁用状态 */
async function handleStatusChange(row) {
  try {
    await updateUserStatus(row.id, row.status)
    ElMessage.success(row.status === 1 ? '已启用' : '已禁用')
  } catch {
    // 失败时恢复原状态
    row.status = row.status === 1 ? 0 : 1
  }
}

// ========== 重置密码 ==========

/** 重置用户密码，需确认 */
function handleResetPwd(row) {
  ElMessageBox.confirm(
    `确定要重置用户「${row.username}」的密码吗？`, '提示',
    { type: 'warning' }
  ).then(async () => {
    await resetPassword(row.id)
    ElMessage.success('密码已重置')
  }).catch(() => {})
}

// ========== 删除用户 ==========

/** 删除用户，需确认 */
function handleDelete(row) {
  ElMessageBox.confirm(
    `确定要删除用户「${row.username}」吗？`, '提示',
    { type: 'warning' }
  ).then(async () => {
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

// ========== 页面初始化 ==========
onMounted(() => {
  loadData()
  loadRoleOptions()
})
</script>

<style scoped>
/* 页面容器 */
.page-container {
  padding: 16px;
}
/* 搜索卡片 */
.search-card {
  margin-bottom: 16px;
}
.search-card .el-form {
  display: flex;
  flex-wrap: wrap;
  gap: 0;
}
/* 表格卡片 */
.table-card {
  /* 无额外样式 */
}
/* 工具栏 */
.table-toolbar {
  margin-bottom: 16px;
}
/* 分页容器 */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
