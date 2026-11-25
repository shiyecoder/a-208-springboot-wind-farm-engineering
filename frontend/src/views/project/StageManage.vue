<template>
  <!-- 阶段管理页面 -->
  <div class="page-container">
    <!-- 顶部操作栏 -->
    <el-card shadow="never" class="toolbar-card">
      <div class="toolbar">
        <!-- 返回按钮 -->
        <el-button @click="router.back()">
          <el-icon><Back /></el-icon>返回
        </el-button>
        <div class="toolbar-right">
          <!-- 导入标准模板 -->
          <el-button type="warning" @click="handleImportTemplate" :loading="importLoading">
            导入标准模板
          </el-button>
          <!-- 新增阶段 -->
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增阶段
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 阶段列表表格 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="sortOrder" label="排序" show-overflow-tooltip />
        <el-table-column prop="stageName" label="阶段名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="description" label="描述" min-width="160" show-overflow-tooltip />
        <!-- 计划开始日期 -->
        <el-table-column label="计划开始" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDate(row.planStartDate) }}
          </template>
        </el-table-column>
        <!-- 计划结束日期 -->
        <el-table-column label="计划结束" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDate(row.planEndDate) }}
          </template>
        </el-table-column>
        <!-- 实际开始日期 -->
        <el-table-column label="实际开始" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDate(row.actualStartDate) }}
          </template>
        </el-table-column>
        <!-- 实际结束日期 -->
        <el-table-column label="实际结束" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDate(row.actualEndDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="weight" label="权重(%)" show-overflow-tooltip />
        <!-- 阶段状态标签 -->
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 进度条 -->
        <el-table-column label="进度" min-width="130">
          <template #default="{ row }">
            <el-progress :percentage="row.progress || 0" :stroke-width="14" />
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="140">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑阶段弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="580px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <!-- 阶段名称 -->
        <el-form-item label="阶段名称" prop="stageName">
          <el-input v-model="formData.stageName" placeholder="请输入阶段名称" />
        </el-form-item>
        <!-- 阶段描述 -->
        <el-form-item label="描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3"
            placeholder="请输入阶段描述" />
        </el-form-item>
        <!-- 计划开始日期 -->
        <el-form-item label="计划开始" prop="planStartDate">
          <el-date-picker v-model="formData.planStartDate" type="date"
            placeholder="请选择计划开始日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <!-- 计划结束日期 -->
        <el-form-item label="计划结束" prop="planEndDate">
          <el-date-picker v-model="formData.planEndDate" type="date"
            placeholder="请选择计划结束日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <!-- 实际开始日期 -->
        <el-form-item label="实际开始" prop="actualStartDate">
          <el-date-picker v-model="formData.actualStartDate" type="date"
            placeholder="请选择实际开始日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <!-- 实际结束日期 -->
        <el-form-item label="实际结束" prop="actualEndDate">
          <el-date-picker v-model="formData.actualEndDate" type="date"
            placeholder="请选择实际结束日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <!-- 权重 -->
        <el-form-item label="权重(%)" prop="weight">
          <el-input-number v-model="formData.weight" :min="0" :max="100" :precision="1"
            controls-position="right" style="width: 100%" />
        </el-form-item>
        <!-- 排序号 -->
        <el-form-item label="排序号" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :step="1"
            controls-position="right" style="width: 100%" />
        </el-form-item>
        <!-- 状态选择 -->
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 180px">
            <el-option label="未开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已延期" :value="3" />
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
 * 阶段管理页面
 * 管理项目的施工阶段，支持新增、编辑、删除、导入标准模板
 */
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Back, Plus } from '@element-plus/icons-vue'
import { formatDate } from '@/utils/date'
import { getStageList, addStage, updateStage, deleteStage, importTemplate } from '@/api/stage'

const route = useRoute()
const router = useRouter()

// 从路由获取项目ID
const projectId = route.params.projectId

// ========== 数据状态 ==========
const tableData = ref([])         // 阶段列表数据
const loading = ref(false)        // 列表加载状态
const importLoading = ref(false)  // 模板导入加载状态

// ========== 弹窗状态 ==========
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: undefined,
  projectId: projectId,
  stageName: '',
  description: '',
  planStartDate: '',
  planEndDate: '',
  actualStartDate: '',
  actualEndDate: '',
  weight: undefined,
  sortOrder: undefined,
  status: 0
})

// 表单校验规则
const formRules = {
  stageName: [{ required: true, message: '请输入阶段名称', trigger: 'blur' }],
  planStartDate: [{ required: true, message: '请选择计划开始日期', trigger: 'change' }],
  planEndDate: [{ required: true, message: '请选择计划结束日期', trigger: 'change' }],
  weight: [{ required: true, message: '请输入权重', trigger: 'blur' }],
  sortOrder: [{ required: true, message: '请输入排序号', trigger: 'blur' }]
}

// ========== 状态辅助方法 ==========

/** 阶段状态文字映射 */
function statusLabel(status) {
  const map = { 0: '未开始', 1: '进行中', 2: '已完成', 3: '已延期' }
  return map[status] ?? '未知'
}

/** 阶段状态标签颜色映射 */
function statusTagType(status) {
  const map = { 0: 'info', 1: '', 2: 'success', 3: 'danger' }
  return map[status] ?? 'info'
}

// ========== 加载数据 ==========

/** 加载阶段列表 */
async function loadData() {
  loading.value = true
  try {
    const res = await getStageList(projectId)
    tableData.value = res.data || []
  } finally {
    loading.value = false
  }
}

// ========== 导入标准模板 ==========

/** 导入标准模板到当前项目 */
async function handleImportTemplate() {
  try {
    await ElMessageBox.confirm('导入标准模板将添加预设阶段到项目中，是否继续？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    })
    importLoading.value = true
    await importTemplate(projectId)
    ElMessage.success('导入模板成功')
    loadData()
  } catch {
    // 用户取消不做处理
  } finally {
    importLoading.value = false
  }
}

// ========== 新增/编辑 ==========

/** 重置表单数据 */
function resetForm() {
  formData.id = undefined
  formData.projectId = projectId
  formData.stageName = ''
  formData.description = ''
  formData.planStartDate = ''
  formData.planEndDate = ''
  formData.actualStartDate = ''
  formData.actualEndDate = ''
  formData.weight = undefined
  formData.sortOrder = undefined
  formData.status = 0
}

/** 打开新增弹窗 */
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增阶段'
  dialogVisible.value = true
}

/** 打开编辑弹窗 */
function handleEdit(row) {
  resetForm()
  // 回填表单数据
  Object.assign(formData, {
    id: row.id,
    projectId: row.projectId,
    stageName: row.stageName,
    description: row.description,
    planStartDate: row.planStartDate,
    planEndDate: row.planEndDate,
    actualStartDate: row.actualStartDate,
    actualEndDate: row.actualEndDate,
    weight: row.weight,
    sortOrder: row.sortOrder,
    status: row.status
  })
  dialogTitle.value = '编辑阶段'
  dialogVisible.value = true
}

/** 提交表单（新增或编辑） */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (formData.id) {
      await updateStage(formData)
      ElMessage.success('编辑成功')
    } else {
      await addStage(formData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

// ========== 删除 ==========

/** 删除阶段 */
function handleDelete(row) {
  ElMessageBox.confirm(`确认删除阶段「${row.stageName}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteStage(row.id)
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
/* 工具栏卡片 */
.toolbar-card {
  margin-bottom: 16px;
}
/* 工具栏布局 */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
/* 工具栏右侧按钮组 */
.toolbar-right {
  display: flex;
  gap: 8px;
}
</style>
