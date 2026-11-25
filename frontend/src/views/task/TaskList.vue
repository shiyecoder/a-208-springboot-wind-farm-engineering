<template>
  <!-- 任务管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <!-- 所属项目 -->
        <el-form-item label="所属项目" v-if="!isWorkerRole">
          <el-select v-model="queryParams.projectId" placeholder="请选择项目" clearable
            style="width: 180px" @change="handleProjectChange">
            <el-option v-for="item in projectOptions" :key="item.id"
              :label="item.projectName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 所属阶段 -->
        <el-form-item label="所属阶段" v-if="!isWorkerRole">
          <el-select v-model="queryParams.stageId" placeholder="请选择阶段" clearable
            style="width: 180px">
            <el-option v-for="item in stageOptions" :key="item.id"
              :label="item.stageName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 状态 -->
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable
            style="width: 180px">
            <el-option label="待处理" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已逾期" :value="3" />
          </el-select>
        </el-form-item>
        <!-- 负责人（仅管理员/经理可见） -->
        <el-form-item label="负责人" v-if="!isWorkerRole">
          <el-select v-model="queryParams.assigneeId" placeholder="请选择负责人" clearable
            style="width: 180px">
            <el-option v-for="item in workerOptions" :key="item.id"
              :label="item.realName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 任务名称 -->
        <el-form-item label="任务名称">
          <el-input v-model="queryParams.taskName" placeholder="请输入任务名称" clearable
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
      <!-- 新增任务按钮（仅管理员/经理可见） -->
      <div class="table-toolbar" v-if="!isWorkerRole">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增任务
        </el-button>
      </div>

      <!-- 任务列表表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="taskName" label="任务名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="projectName" label="所属项目" min-width="140" show-overflow-tooltip />
        <el-table-column prop="stageName" label="所属阶段" min-width="120" show-overflow-tooltip />
        <el-table-column prop="assigneeName" label="负责人" show-overflow-tooltip />
        <!-- 优先级标签 -->
        <el-table-column label="优先级">
          <template #default="{ row }">
            <el-tag :type="priorityTagType(row.priority)">
              {{ priorityLabel(row.priority) }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 状态标签 -->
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
        <!-- 操作列（仅管理员/经理可见） -->
        <el-table-column label="操作" min-width="140" v-if="!isWorkerRole">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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

    <!-- 新增/编辑任务弹窗（仅管理员/经理可用） -->
    <el-dialog v-if="!isWorkerRole" :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <!-- 任务名称 -->
        <el-form-item label="任务名称" prop="taskName">
          <el-input v-model="formData.taskName" placeholder="请输入任务名称" />
        </el-form-item>
        <!-- 所属项目 -->
        <el-form-item label="所属项目" prop="projectId">
          <el-select v-model="formData.projectId" placeholder="请选择项目"
            style="width: 100%" @change="handleDialogProjectChange">
            <el-option v-for="item in projectOptions" :key="item.id"
              :label="item.projectName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 所属阶段 -->
        <el-form-item label="所属阶段" prop="stageId">
          <el-select v-model="formData.stageId" placeholder="请选择阶段" style="width: 100%">
            <el-option v-for="item in dialogStageOptions" :key="item.id"
              :label="item.stageName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 负责人 -->
        <el-form-item label="负责人" prop="assigneeId">
          <el-select v-model="formData.assigneeId" placeholder="请选择负责人" style="width: 100%">
            <el-option v-for="item in workerOptions" :key="item.id"
              :label="item.realName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 任务描述 -->
        <el-form-item label="任务描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3"
            placeholder="请输入任务描述" />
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
        <!-- 优先级 -->
        <el-form-item label="优先级" prop="priority">
          <el-select v-model="formData.priority" placeholder="请选择优先级" style="width: 100%">
            <el-option label="低" :value="0" />
            <el-option label="中" :value="1" />
            <el-option label="高" :value="2" />
          </el-select>
        </el-form-item>
        <!-- 状态 -->
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="待处理" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已逾期" :value="3" />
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
 * 任务管理页面
 * 包含任务的查询、新增、编辑、删除功能
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { formatDate } from '@/utils/date'
import { getTaskPage, getMyTasks, addTask, updateTask, deleteTask } from '@/api/task'
import { getProjectList } from '@/api/project'
import { getStageList } from '@/api/stage'
import { getUserList } from '@/api/system'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const isWorkerRole = computed(() => userStore.userInfo?.roleKey === 'worker')

// ========== 查询参数 ==========
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  projectId: undefined,
  stageId: undefined,
  status: undefined,
  assigneeId: undefined,
  taskName: ''
})

// ========== 数据状态 ==========
const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const projectOptions = ref([])      // 项目下拉
const stageOptions = ref([])        // 搜索栏阶段下拉
const dialogStageOptions = ref([])  // 弹窗阶段下拉
const workerOptions = ref([])       // 负责人下拉

// ========== 弹窗状态 ==========
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: undefined,
  taskName: '',
  projectId: undefined,
  stageId: undefined,
  assigneeId: undefined,
  description: '',
  planStartDate: '',
  planEndDate: '',
  priority: undefined,
  status: undefined
})

// 表单校验规则
const formRules = {
  taskName: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
  projectId: [{ required: true, message: '请选择所属项目', trigger: 'change' }],
  stageId: [{ required: true, message: '请选择所属阶段', trigger: 'change' }],
  assigneeId: [{ required: true, message: '请选择负责人', trigger: 'change' }],
  planStartDate: [{ required: true, message: '请选择计划开始日期', trigger: 'change' }],
  planEndDate: [{ required: true, message: '请选择计划结束日期', trigger: 'change' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// ========== 辅助方法 ==========

/** 优先级文字映射 */
function priorityLabel(val) {
  const map = { 0: '低', 1: '中', 2: '高' }
  return map[val] ?? '未知'
}

/** 优先级标签颜色映射 */
function priorityTagType(val) {
  const map = { 0: 'info', 1: 'warning', 2: 'danger' }
  return map[val] ?? 'info'
}

/** 状态文字映射 */
function statusLabel(val) {
  const map = { 0: '待处理', 1: '进行中', 2: '已完成', 3: '已逾期' }
  return map[val] ?? '未知'
}

/** 状态标签颜色映射 */
function statusTagType(val) {
  const map = { 0: 'info', 1: '', 2: 'success', 3: 'danger' }
  return map[val] ?? 'info'
}

// ========== 加载数据 ==========

/** 加载任务列表（施工人员仅加载自己的任务） */
async function loadData() {
  loading.value = true
  try {
    const apiFn = isWorkerRole.value ? getMyTasks : getTaskPage
    const res = await apiFn(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

/** 加载项目下拉选项 */
async function loadProjectOptions() {
  const res = await getProjectList()
  projectOptions.value = res.data || []
}

/** 根据项目加载阶段下拉（搜索栏） */
async function loadStageOptions(projectId) {
  if (!projectId) {
    stageOptions.value = []
    return
  }
  const res = await getStageList(projectId)
  stageOptions.value = res.data || []
}

/** 根据项目加载阶段下拉（弹窗） */
async function loadDialogStageOptions(projectId) {
  if (!projectId) {
    dialogStageOptions.value = []
    return
  }
  const res = await getStageList(projectId)
  dialogStageOptions.value = res.data || []
}

/** 加载施工人员下拉 */
async function loadWorkerOptions() {
  const res = await getUserList('worker')
  workerOptions.value = res.data || []
}

// ========== 事件处理 ==========

/** 搜索栏项目变化 */
function handleProjectChange(val) {
  queryParams.stageId = undefined
  loadStageOptions(val)
}

/** 弹窗项目变化 */
function handleDialogProjectChange(val) {
  formData.stageId = undefined
  loadDialogStageOptions(val)
}

/** 搜索 */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

/** 重置搜索 */
function handleReset() {
  queryParams.pageNum = 1
  queryParams.pageSize = 10
  queryParams.projectId = undefined
  queryParams.stageId = undefined
  queryParams.status = undefined
  queryParams.assigneeId = undefined
  queryParams.taskName = ''
  stageOptions.value = []
  loadData()
}

/** 新增任务 */
function handleAdd() {
  dialogTitle.value = '新增任务'
  resetForm()
  dialogStageOptions.value = []
  dialogVisible.value = true
}

/** 编辑任务 */
function handleEdit(row) {
  dialogTitle.value = '编辑任务'
  Object.assign(formData, {
    id: row.id,
    taskName: row.taskName,
    projectId: row.projectId,
    stageId: row.stageId,
    assigneeId: row.assigneeId,
    description: row.description,
    planStartDate: row.planStartDate,
    planEndDate: row.planEndDate,
    priority: row.priority,
    status: row.status
  })
  // 加载该项目的阶段
  loadDialogStageOptions(row.projectId)
  dialogVisible.value = true
}

/** 删除任务 */
function handleDelete(row) {
  ElMessageBox.confirm(`确认删除任务「${row.taskName}」？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await deleteTask(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

/** 提交表单 */
async function handleSubmit() {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (formData.id) {
      await updateTask(formData)
      ElMessage.success('更新成功')
    } else {
      await addTask(formData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

/** 重置表单 */
function resetForm() {
  formData.id = undefined
  formData.taskName = ''
  formData.projectId = undefined
  formData.stageId = undefined
  formData.assigneeId = undefined
  formData.description = ''
  formData.planStartDate = ''
  formData.planEndDate = ''
  formData.priority = undefined
  formData.status = undefined
}

// ========== 初始化 ==========
onMounted(() => {
  loadData()
  loadProjectOptions()
  loadWorkerOptions()
})
</script>

<style scoped>
/* 页面容器 */
.page-container {
  padding: 20px;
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
/* 表格工具栏 */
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
