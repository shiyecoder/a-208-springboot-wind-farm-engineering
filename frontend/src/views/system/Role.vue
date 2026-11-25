<template>
  <!-- 角色管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <!-- 角色名称搜索 -->
        <el-form-item label="角色名称">
          <el-input v-model="queryParams.roleName" placeholder="请输入角色名称" clearable
            @keyup.enter="handleSearch" />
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
      <!-- 新增角色按钮 -->
      <div class="table-toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增角色
        </el-button>
      </div>

      <!-- 角色列表表格，不设置固定列宽 -->
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="roleName" label="角色名称" show-overflow-tooltip />
        <el-table-column prop="roleKey" label="角色标识" show-overflow-tooltip />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <!-- 状态列 -->
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间列 -->
        <el-table-column label="创建时间" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="180">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link @click="handleAssignMenu(row)">分配菜单</el-button>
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

    <!-- 新增/编辑角色弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="520px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px">
        <!-- 角色名称 -->
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <!-- 角色标识 -->
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="formData.roleKey" placeholder="请输入角色标识(如admin)" />
        </el-form-item>
        <!-- 描述 -->
        <el-form-item label="描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3"
            placeholder="请输入角色描述" />
        </el-form-item>
        <!-- 状态 -->
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 180px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配菜单弹窗 -->
    <el-dialog title="分配菜单" v-model="menuDialogVisible" width="480px" destroy-on-close>
      <!-- 菜单树：使用复选框选择 -->
      <el-tree ref="menuTreeRef" :data="menuTreeData" show-checkbox node-key="id"
        :props="{ label: 'menuName', children: 'children' }"
        :default-checked-keys="checkedMenuIds" v-loading="menuLoading" />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveMenus" :loading="menuSaveLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 角色管理页面
 * 包含角色的增删改查、菜单权限分配功能
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { formatDateTime } from '@/utils/date'
import {
  getRolePage, addRole, updateRole, deleteRole,
  getMenuTree, getRoleMenuIds, assignRoleMenus
} from '@/api/system'

// ========== 查询参数 ==========
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  roleName: ''
})

// ========== 数据状态 ==========
const tableData = ref([])       // 角色列表
const total = ref(0)            // 数据总数
const loading = ref(false)      // 加载状态

// ========== 角色弹窗状态 ==========
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const submitLoading = ref(false)

// 角色表单数据
const formData = reactive({
  id: undefined,
  roleName: '',
  roleKey: '',
  description: '',
  status: 1
})

// 表单校验规则
const formRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

// ========== 菜单分配弹窗状态 ==========
const menuDialogVisible = ref(false)
const menuTreeRef = ref(null)
const menuTreeData = ref([])        // 菜单树数据
const checkedMenuIds = ref([])      // 已勾选的菜单ID
const currentRoleId = ref(null)     // 当前分配菜单的角色ID
const menuLoading = ref(false)
const menuSaveLoading = ref(false)

// ========== 加载数据 ==========

/** 加载角色列表 */
async function loadData() {
  loading.value = true
  try {
    const res = await getRolePage(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

/**
 * 过滤菜单树：移除menuName为'菜单管理'的节点（需求12：隐藏菜单管理）
 * @param {Array} menus 菜单树列表
 * @returns {Array} 过滤后的菜单树
 */
function filterMenuTree(menus) {
  return menus
    .filter(m => m.menuName !== '菜单管理')
    .map(m => ({
      ...m,
      children: m.children ? filterMenuTree(m.children) : []
    }))
}

// ========== 搜索与重置 ==========

/** 搜索 */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

/** 重置查询条件 */
function handleReset() {
  queryParams.roleName = ''
  queryParams.pageNum = 1
  loadData()
}

// ========== 新增与编辑 ==========

/** 重置角色表单 */
function resetForm() {
  formData.id = undefined
  formData.roleName = ''
  formData.roleKey = ''
  formData.description = ''
  formData.status = 1
}

/** 新增角色 */
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增角色'
  dialogVisible.value = true
}

/** 编辑角色 */
function handleEdit(row) {
  resetForm()
  Object.assign(formData, {
    id: row.id,
    roleName: row.roleName,
    roleKey: row.roleKey,
    description: row.description,
    status: row.status
  })
  dialogTitle.value = '编辑角色'
  dialogVisible.value = true
}

/** 提交角色表单 */
async function handleSubmit() {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (formData.id) {
      await updateRole(formData)
      ElMessage.success('更新成功')
    } else {
      await addRole(formData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

// ========== 删除角色 ==========

/** 删除角色，需确认 */
function handleDelete(row) {
  ElMessageBox.confirm(
    `确定要删除角色「${row.roleName}」吗？`, '提示',
    { type: 'warning' }
  ).then(async () => {
    await deleteRole(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

// ========== 分配菜单 ==========

/** 打开分配菜单弹窗 */
async function handleAssignMenu(row) {
  currentRoleId.value = row.id
  menuLoading.value = true
  menuDialogVisible.value = true
  try {
    // 并行加载菜单树和角色已有菜单
    const [treeRes, idsRes] = await Promise.all([
      getMenuTree(),
      getRoleMenuIds(row.id)
    ])
    // 过滤掉"菜单管理"节点（需求12）
    menuTreeData.value = filterMenuTree(treeRes.data || [])
    checkedMenuIds.value = idsRes.data || []
  } finally {
    menuLoading.value = false
  }
}

/** 保存菜单分配 */
async function handleSaveMenus() {
  menuSaveLoading.value = true
  try {
    // 获取勾选的菜单ID（包含半选状态的父节点）
    const checkedIds = menuTreeRef.value.getCheckedKeys()
    const halfCheckedIds = menuTreeRef.value.getHalfCheckedKeys()
    const allIds = [...checkedIds, ...halfCheckedIds]
    await assignRoleMenus(currentRoleId.value, allIds)
    ElMessage.success('菜单分配成功')
    menuDialogVisible.value = false
  } finally {
    menuSaveLoading.value = false
  }
}

// ========== 页面初始化 ==========
onMounted(() => {
  loadData()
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
