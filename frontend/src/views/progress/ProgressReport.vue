<template>
  <!-- 进度填报页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <!-- 所属项目 -->
        <el-form-item label="所属项目">
          <el-select v-model="queryParams.projectId" placeholder="请选择项目" clearable
            style="width: 180px">
            <el-option v-for="item in projectOptions" :key="item.id"
              :label="item.projectName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 审批状态 -->
        <el-form-item label="审批状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable
            style="width: 180px">
            <el-option label="待审批" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已驳回" :value="2" />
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
      <!-- 提交进度按钮 -->
      <div class="table-toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>提交进度
        </el-button>
      </div>

      <!-- 进度列表表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="taskName" label="任务名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="projectName" label="项目名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="stageName" label="阶段名称" min-width="120" show-overflow-tooltip />
        <!-- 完成百分比 -->
        <el-table-column label="完成百分比(%)" min-width="130">
          <template #default="{ row }">
            <el-progress :percentage="row.percentage || 0" :stroke-width="14" />
          </template>
        </el-table-column>
        <!-- 填报日期 -->
        <el-table-column label="填报日期" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDate(row.reportDate) }}
          </template>
        </el-table-column>
        <!-- 审批状态标签 -->
        <el-table-column label="审批状态">
          <template #default="{ row }">
            <el-tag :type="approvalTagType(row.status)">
              {{ approvalLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 驳回原因 -->
        <el-table-column prop="rejectReason" label="驳回原因" min-width="140" show-overflow-tooltip />
        <!-- 操作时间 -->
        <el-table-column label="操作时间" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDateTime(row.updateTime) }}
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

    <!-- 提交进度弹窗 -->
    <el-dialog title="提交进度" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <!-- 选择任务 -->
        <el-form-item label="所属任务" prop="taskId">
          <el-select v-model="formData.taskId" placeholder="请选择任务" style="width: 100%">
            <el-option v-for="item in myTasks" :key="item.id"
              :label="item.taskName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 工作描述 -->
        <el-form-item label="工作描述" prop="workDescription">
          <el-input v-model="formData.workDescription" type="textarea" :rows="3"
            placeholder="请输入工作内容描述" />
        </el-form-item>
        <!-- 完成百分比 -->
        <el-form-item label="完成百分比" prop="percentage">
          <div class="percentage-field">
            <el-slider v-model="formData.percentage" :min="minimumPercentage" :max="100" show-input />
            <div class="field-tip">已自动带出该任务上一次提交的进度，新的填报值不能低于 {{ minimumPercentage }}%</div>
          </div>
        </el-form-item>
        <!-- 填报日期 -->
        <el-form-item label="填报日期" prop="reportDate">
          <el-input v-model="formData.reportDate" disabled />
        </el-form-item>
        <!-- 上传图片 -->
        <el-form-item label="现场照片">
          <ImageUpload v-model="formData.imageUrls" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 进度填报页面
 * 施工人员提交进度报告，查看自己的进度记录
 */
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { formatDate, formatDateTime } from '@/utils/date'
import { getMyProgress, submitProgress } from '@/api/progress'
import { getMyTasks, getTaskPage } from '@/api/task'
import { getProjectList } from '@/api/project'
import { useUserStore } from '@/store/user'
import ImageUpload from '@/components/ImageUpload.vue'

const userStore = useUserStore()

// ========== 查询参数 ==========
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  projectId: undefined,
  status: undefined
})

// ========== 数据状态 ==========
const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const projectOptions = ref([])
const myTasks = ref([])
const minimumPercentage = ref(0)
const latestProgressByTask = ref({})

// ========== 弹窗状态 ==========
const dialogVisible = ref(false)
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  taskId: undefined,
  workDescription: '',
  percentage: 0,
  reportDate: '',
  imageUrls: []
})

// 表单校验规则
const formRules = {
  taskId: [{ required: true, message: '请选择所属任务', trigger: 'change' }],
  workDescription: [{ required: true, message: '请输入工作描述', trigger: 'blur' }],
  percentage: [{ required: true, message: '请设置完成百分比', trigger: 'change' }]
}

// ========== 辅助方法 ==========

/** 审批状态文字映射 */
function approvalLabel(val) {
  const map = { 0: '待审批', 1: '已通过', 2: '已驳回' }
  return map[val] ?? '未知'
}

/** 审批状态标签颜色映射 */
function approvalTagType(val) {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[val] ?? 'info'
}

// ========== 加载数据 ==========

/** 加载我的进度列表 */
async function loadData() {
  loading.value = true
  try {
    const res = await getMyProgress(queryParams)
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

/** 加载我的任务列表 */
async function loadMyTasks() {
  const roleKey = userStore.userInfo?.roleKey
  if (roleKey === 'admin' || roleKey === 'manager') {
    const res = await getTaskPage({ pageNum: 1, pageSize: 1000 })
    myTasks.value = (res.data && res.data.records) || []
    return
  }

  const res = await getMyTasks()
  myTasks.value = (res.data && res.data.records) || []
}

async function loadProgressHistory() {
  const res = await getMyProgress({ pageNum: 1, pageSize: 1000 })
  const records = (res.data && res.data.records) || []
  const latestMap = {}

  records.forEach(record => {
    if (record.taskId != null && latestMap[record.taskId] == null) {
      latestMap[record.taskId] = Number(record.percentage) || 0
    }
  })

  latestProgressByTask.value = latestMap
}

function getCurrentReportTime() {
  return formatDateTime(new Date())
}

function resolveMinimumPercentage(taskId) {
  if (!taskId) return 0

  const historyPercentage = latestProgressByTask.value[taskId]
  if (historyPercentage != null) {
    return Math.min(100, Math.max(0, historyPercentage))
  }

  return 0
}

// ========== 事件处理 ==========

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
  queryParams.status = undefined
  loadData()
}

/** 打开提交弹窗 */
async function handleAdd() {
  resetForm()
  await Promise.all([loadMyTasks(), loadProgressHistory()])
  dialogVisible.value = true
}

/** 提交表单 */
async function handleSubmit() {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    // 查找选中任务的projectId和stageId
    const selectedTask = myTasks.value.find(t => t.id === formData.taskId)
    if (!selectedTask) {
      ElMessage.error('所选任务不存在')
      return
    }

    if (formData.percentage < minimumPercentage.value) {
      ElMessage.warning(`完成百分比不能低于 ${minimumPercentage.value}%`)
      return
    }

    const payload = {
      taskId: formData.taskId,
      workDescription: formData.workDescription,
      percentage: formData.percentage,
      imageUrls: formData.imageUrls,
      projectId: selectedTask?.projectId,
      stageId: selectedTask?.stageId
    }
    await submitProgress(payload)
    ElMessage.success('提交成功')
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

/** 重置表单 */
function resetForm() {
  formData.taskId = undefined
  formData.workDescription = ''
  formData.percentage = 0
  formData.reportDate = getCurrentReportTime()
  formData.imageUrls = []
  minimumPercentage.value = 0
}

watch(() => formData.taskId, (taskId) => {
  const nextMinimum = resolveMinimumPercentage(taskId)
  minimumPercentage.value = nextMinimum
  formData.percentage = nextMinimum
})

// ========== 初始化 ==========
onMounted(() => {
  loadData()
  loadProjectOptions()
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

.percentage-field {
  width: 100%;
}

.field-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
}
</style>
