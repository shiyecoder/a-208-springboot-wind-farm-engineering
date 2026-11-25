<template>
  <!-- 菜单管理页面（树形表格，无需分页） -->
  <div class="page-container">
    <el-card shadow="never" class="table-card">
      <!-- 新增顶级菜单按钮 -->
      <div class="table-toolbar">
        <el-button type="primary" @click="handleAdd(0)">
          <el-icon><Plus /></el-icon>新增菜单
        </el-button>
      </div>

      <!-- 菜单树形表格，不设置固定列宽 -->
      <el-table :data="tableData" v-loading="loading" row-key="id" border
        :tree-props="{ children: 'children' }">
        <!-- 菜单名称 -->
        <el-table-column prop="menuName" label="菜单名称" show-overflow-tooltip />
        <!-- 图标列 -->
        <el-table-column label="图标">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <!-- 路由路径 -->
        <el-table-column prop="path" label="路由路径" show-overflow-tooltip />
        <!-- 组件路径 -->
        <el-table-column prop="component" label="组件路径" show-overflow-tooltip />
        <!-- 排序号 -->
        <el-table-column prop="sortOrder" label="排序" />
        <!-- 菜单类型：0=目录，1=菜单，2=按钮 -->
        <el-table-column label="类型">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 0" type="primary">目录</el-tag>
            <el-tag v-else-if="row.menuType === 1" type="success">菜单</el-tag>
            <el-tag v-else type="info">按钮</el-tag>
          </template>
        </el-table-column>
        <!-- 可见状态 -->
        <el-table-column label="可见">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'danger'">
              {{ row.visible === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <!-- 非按钮类型才能新增子菜单 -->
            <el-button v-if="row.menuType !== 2" type="primary" link
              @click="handleAdd(row.id)">新增子菜单</el-button>
            <el-button type="warning" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑菜单弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="80px">
        <!-- 父菜单选择 -->
        <el-form-item label="父菜单" prop="parentId">
          <el-select v-model="formData.parentId" placeholder="请选择父菜单(顶级选0)"
            style="width: 180px">
            <el-option label="顶级菜单" :value="0" />
            <!-- 展开所有菜单作为父菜单选项 -->
            <template v-for="menu in flatMenuList" :key="menu.id">
              <el-option :label="menu.label" :value="menu.id" />
            </template>
          </el-select>
        </el-form-item>
        <!-- 菜单名称 -->
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="formData.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <!-- 路由路径 -->
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="formData.path" placeholder="请输入路由路径" />
        </el-form-item>
        <!-- 组件路径 -->
        <el-form-item label="组件路径" prop="component">
          <el-input v-model="formData.component" placeholder="请输入组件路径" />
        </el-form-item>
        <!-- 图标 -->
        <el-form-item label="图标" prop="icon">
          <el-input v-model="formData.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <!-- 排序号 -->
        <el-form-item label="排序号" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <!-- 菜单类型 -->
        <el-form-item label="菜单类型" prop="menuType">
          <el-select v-model="formData.menuType" placeholder="请选择菜单类型"
            style="width: 180px">
            <el-option label="目录" :value="0" />
            <el-option label="菜单" :value="1" />
            <el-option label="按钮" :value="2" />
          </el-select>
        </el-form-item>
        <!-- 是否可见 -->
        <el-form-item label="是否可见" prop="visible">
          <el-select v-model="formData.visible" placeholder="请选择" style="width: 180px">
            <el-option label="显示" :value="1" />
            <el-option label="隐藏" :value="0" />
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
 * 菜单管理页面
 * 使用树形表格展示菜单层级，支持增删改操作
 * 需求12：过滤掉menuName为"菜单管理"的菜单项
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getMenuTree, addMenu, updateMenu, deleteMenu } from '@/api/system'

// ========== 数据状态 ==========
const allMenuData = ref([])     // 原始菜单树数据
const loading = ref(false)      // 加载状态

// ========== 弹窗状态 ==========
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const submitLoading = ref(false)

// 菜单表单数据
const formData = reactive({
  id: undefined,
  parentId: 0,
  menuName: '',
  path: '',
  component: '',
  icon: '',
  sortOrder: 0,
  menuType: 1,
  visible: 1
})

// 表单校验规则
const formRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
}

// ========== 计算属性 ==========

/**
 * 过滤后的菜单表格数据
 * 过滤掉menuName为"菜单管理"的节点（需求12）
 */
const tableData = computed(() => filterMenuTree(allMenuData.value))

/**
 * 扁平化菜单列表，用于父菜单下拉选择
 * 带缩进前缀展示层级关系
 */
const flatMenuList = computed(() => {
  const result = []
  function flatten(menus, level = 0) {
    menus.forEach(m => {
      // 排除"菜单管理"（需求12）
      if (m.menuName === '菜单管理') return
      const prefix = level > 0 ? '　'.repeat(level) + '├ ' : ''
      result.push({ id: m.id, label: prefix + m.menuName })
      if (m.children && m.children.length) {
        flatten(m.children, level + 1)
      }
    })
  }
  flatten(allMenuData.value)
  return result
})

// ========== 工具函数 ==========

/**
 * 递归过滤菜单树：移除menuName为'菜单管理'的节点
 * @param {Array} menus 菜单列表
 * @returns {Array} 过滤后列表
 */
function filterMenuTree(menus) {
  return menus
    .filter(m => m.menuName !== '菜单管理')
    .map(m => ({
      ...m,
      children: m.children ? filterMenuTree(m.children) : []
    }))
}

// ========== 加载数据 ==========

/** 加载菜单树数据 */
async function loadData() {
  loading.value = true
  try {
    const res = await getMenuTree()
    allMenuData.value = res.data || []
  } finally {
    loading.value = false
  }
}

// ========== 新增与编辑 ==========

/** 重置表单 */
function resetForm() {
  formData.id = undefined
  formData.parentId = 0
  formData.menuName = ''
  formData.path = ''
  formData.component = ''
  formData.icon = ''
  formData.sortOrder = 0
  formData.menuType = 1
  formData.visible = 1
}

/** 新增菜单（可指定父ID） */
function handleAdd(parentId) {
  resetForm()
  formData.parentId = parentId
  dialogTitle.value = '新增菜单'
  dialogVisible.value = true
}

/** 编辑菜单 */
function handleEdit(row) {
  resetForm()
  Object.assign(formData, {
    id: row.id,
    parentId: row.parentId,
    menuName: row.menuName,
    path: row.path,
    component: row.component,
    icon: row.icon,
    sortOrder: row.sortOrder,
    menuType: row.menuType,
    visible: row.visible
  })
  dialogTitle.value = '编辑菜单'
  dialogVisible.value = true
}

/** 提交菜单表单 */
async function handleSubmit() {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (formData.id) {
      await updateMenu(formData)
      ElMessage.success('更新成功')
    } else {
      await addMenu(formData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

// ========== 删除菜单 ==========

/** 删除菜单，需确认 */
function handleDelete(row) {
  ElMessageBox.confirm(
    `确定要删除菜单「${row.menuName}」吗？删除后子菜单也将被删除。`, '提示',
    { type: 'warning' }
  ).then(async () => {
    await deleteMenu(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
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
/* 工具栏 */
.table-toolbar {
  margin-bottom: 16px;
}
</style>
