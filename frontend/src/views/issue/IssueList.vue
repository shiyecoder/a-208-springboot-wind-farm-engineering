<template>
  <!-- 问题管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <!-- 所属项目 -->
        <el-form-item label="所属项目" v-if="!isWorkerRole">
          <el-select v-model="queryParams.projectId" placeholder="请选择项目" clearable
            style="width: 180px">
            <el-option v-for="item in projectOptions" :key="item.id"
              :label="item.projectName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 问题类型 -->
        <el-form-item label="问题类型">
          <el-select v-model="queryParams.issueType" placeholder="请选择类型" clearable
            style="width: 180px">
            <el-option label="质量问题" :value="0" />
            <el-option label="安全隐患" :value="1" />
            <el-option label="设备故障" :value="2" />
            <el-option label="天气影响" :value="3" />
            <el-option label="其他" :value="4" />
          </el-select>
        </el-form-item>
        <!-- 严重程度 -->
        <el-form-item label="严重程度" v-if="!isWorkerRole">
          <el-select v-model="queryParams.severity" placeholder="请选择严重程度" clearable
            style="width: 180px">
            <el-option label="轻微" :value="0" />
            <el-option label="一般" :value="1" />
            <el-option label="严重" :value="2" />
          </el-select>
        </el-form-item>
        <!-- 状态 -->
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable
            style="width: 180px">
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已解决" :value="2" />
            <el-option label="已关闭" :value="3" />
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
      <!-- 新增问题按钮 -->
      <div class="table-toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增问题
        </el-button>
      </div>

      <!-- 问题列表表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="title" label="问题标题" min-width="160" show-overflow-tooltip />
        <el-table-column prop="projectName" label="项目名称" min-width="140" show-overflow-tooltip />
        <!-- 问题类型标签 -->
        <el-table-column label="问题类型">
          <template #default="{ row }">
            <el-tag>{{ issueTypeLabel(row.issueType) }}</el-tag>
          </template>
        </el-table-column>
        <!-- 严重程度标签 -->
        <el-table-column label="严重程度">
          <template #default="{ row }">
            <el-tag :type="severityTagType(row.severity)">
              {{ severityLabel(row.severity) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reporterName" label="上报人" show-overflow-tooltip />
        <el-table-column prop="handlerName" label="处理人" show-overflow-tooltip />
        <!-- 状态标签 -->
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间 -->
        <el-table-column label="创建时间" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="160">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">查看</el-button>
            <el-button v-if="(row.status === 0 || row.status === 1) && !isWorkerRole" type="warning" link @click="handleHandle(row)">处理</el-button>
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

    <!-- 新增问题弹窗 -->
    <el-dialog title="新增问题" v-model="addDialogVisible" width="600px" destroy-on-close>
      <el-form ref="addFormRef" :model="addForm" :rules="addFormRules" label-width="100px">
        <!-- 所属项目 -->
        <el-form-item label="所属项目" prop="projectId">
          <el-select v-model="addForm.projectId" placeholder="请选择项目"
            style="width: 100%" @change="handleAddProjectChange">
            <el-option v-for="item in projectOptions" :key="item.id"
              :label="item.projectName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 所属阶段 -->
        <el-form-item label="所属阶段" prop="stageId">
          <el-select v-model="addForm.stageId" placeholder="请选择阶段" style="width: 100%">
            <el-option v-for="item in addStageOptions" :key="item.id"
              :label="item.stageName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 问题标题 -->
        <el-form-item label="问题标题" prop="title">
          <el-input v-model="addForm.title" placeholder="请输入问题标题" />
        </el-form-item>
        <!-- 问题描述 -->
        <el-form-item label="问题描述" prop="description">
          <el-input v-model="addForm.description" type="textarea" :rows="3"
            placeholder="请输入问题描述" />
        </el-form-item>
        <!-- 问题类型 -->
        <el-form-item label="问题类型" prop="issueType">
          <el-select v-model="addForm.issueType" placeholder="请选择问题类型" style="width: 100%">
            <el-option label="质量问题" :value="0" />
            <el-option label="安全隐患" :value="1" />
            <el-option label="设备故障" :value="2" />
            <el-option label="天气影响" :value="3" />
            <el-option label="其他" :value="4" />
          </el-select>
        </el-form-item>
        <!-- 严重程度 -->
        <el-form-item label="严重程度" prop="severity">
          <el-select v-model="addForm.severity" placeholder="请选择严重程度" style="width: 100%">
            <el-option label="轻微" :value="0" />
            <el-option label="一般" :value="1" />
            <el-option label="严重" :value="2" />
          </el-select>
        </el-form-item>
        <!-- 上传图片 -->
        <el-form-item label="现场照片">
          <ImageUpload v-model="addForm.imageUrls" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAddSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情弹窗 -->
    <el-dialog title="问题详情" v-model="detailVisible" width="600px">
      <el-descriptions :column="1" border v-if="currentRow">
        <el-descriptions-item label="问题标题">{{ currentRow.title }}</el-descriptions-item>
        <el-descriptions-item label="所属项目">{{ currentRow.projectName }}</el-descriptions-item>
        <el-descriptions-item label="所属阶段">{{ currentRow.stageName }}</el-descriptions-item>
        <el-descriptions-item label="问题类型">
          <el-tag>{{ issueTypeLabel(currentRow.issueType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="严重程度">
          <el-tag :type="severityTagType(currentRow.severity)">
            {{ severityLabel(currentRow.severity) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="上报人">{{ currentRow.reporterName }}</el-descriptions-item>
        <el-descriptions-item label="处理人">{{ currentRow.handlerName || '未指派' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(currentRow.status)">
            {{ statusLabel(currentRow.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="问题描述">{{ currentRow.description || '无' }}</el-descriptions-item>
        <el-descriptions-item label="处理方案">{{ currentRow.solution || '无' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(currentRow.createTime) }}</el-descriptions-item>
        <!-- 现场照片展示 -->
        <el-descriptions-item label="现场照片">
          <div v-if="currentRow.images && currentRow.images.length > 0" class="image-list">
            <el-image v-for="(img, index) in currentRow.images" :key="index"
              :src="resolveIssueImageUrl(img.imageUrl)"
              :preview-src-list="currentRow.images.map(i => resolveIssueImageUrl(i.imageUrl))"
              :initial-index="index"
              fit="cover" style="width: 100px; height: 100px; margin-right: 8px; border-radius: 4px;" />
          </div>
          <span v-else>暂无照片</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 处理问题弹窗 -->
    <el-dialog title="处理问题" v-model="handleDialogVisible" width="500px" destroy-on-close>
      <el-form ref="handleFormRef" :model="handleForm" :rules="handleFormRules" label-width="100px">
        <!-- 指派处理人 -->
        <el-form-item label="处理人" prop="handlerId">
          <el-select v-model="handleForm.handlerId" placeholder="请选择处理人" style="width: 100%">
            <el-option v-for="item in userOptions" :key="item.id"
              :label="item.realName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 处理方案 -->
        <el-form-item label="处理方案" prop="solution">
          <el-input v-model="handleForm.solution" type="textarea" :rows="4"
            placeholder="请输入处理方案" />
        </el-form-item>
        <!-- 状态 -->
        <el-form-item label="状态" prop="status">
          <el-select v-model="handleForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已解决" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 问题管理页面
 * 包含问题的查询、新增、查看详情、处理功能
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { formatDateTime } from '@/utils/date'
import { getIssuePage, getMyIssues, getIssueById, addIssue, updateIssue } from '@/api/issue'
import { getProjectList } from '@/api/project'
import { getStageList } from '@/api/stage'
import { getUserList } from '@/api/system'
import ImageUpload from '@/components/ImageUpload.vue'
import { useUserStore } from '@/store/user'
import { resolveUploadUrl } from '@/utils/file'

const userStore = useUserStore()
const isWorkerRole = computed(() => userStore.userInfo?.roleKey === 'worker')

// ========== 查询参数 ==========
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  projectId: undefined,
  issueType: undefined,
  severity: undefined,
  status: undefined
})

// ========== 数据状态 ==========
const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const projectOptions = ref([])
const addStageOptions = ref([])  // 新增弹窗阶段下拉
const userOptions = ref([])      // 处理人下拉

// ========== 弹窗状态 ==========
const submitLoading = ref(false)

// ---- 新增问题 ----
const addDialogVisible = ref(false)
const addFormRef = ref(null)
const addForm = reactive({
  projectId: undefined,
  stageId: undefined,
  title: '',
  description: '',
  issueType: undefined,
  severity: undefined,
  imageUrls: []
})
const addFormRules = {
  projectId: [{ required: true, message: '请选择所属项目', trigger: 'change' }],
  title: [{ required: true, message: '请输入问题标题', trigger: 'blur' }],
  issueType: [{ required: true, message: '请选择问题类型', trigger: 'change' }],
  severity: [{ required: true, message: '请选择严重程度', trigger: 'change' }]
}

// ---- 查看详情 ----
const detailVisible = ref(false)
const currentRow = ref(null)

// ---- 处理问题 ----
const handleDialogVisible = ref(false)
const handleFormRef = ref(null)
const handleForm = reactive({
  id: undefined,
  handlerId: undefined,
  solution: '',
  status: undefined
})
const handleFormRules = {
  handlerId: [{ required: true, message: '请选择处理人', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

// ========== 辅助方法 ==========

/** 问题类型文字映射 */
function issueTypeLabel(val) {
  const map = { 0: '质量问题', 1: '安全隐患', 2: '设备故障', 3: '天气影响', 4: '其他' }
  return map[val] ?? '未知'
}

/** 严重程度文字映射 */
function severityLabel(val) {
  const map = { 0: '轻微', 1: '一般', 2: '严重' }
  return map[val] ?? '未知'
}

/** 严重程度标签颜色映射 */
function severityTagType(val) {
  const map = { 0: 'info', 1: 'warning', 2: 'danger' }
  return map[val] ?? 'info'
}

/** 状态文字映射 */
function statusLabel(val) {
  const map = { 0: '待处理', 1: '处理中', 2: '已解决', 3: '已关闭' }
  return map[val] ?? '未知'
}

/** 状态标签颜色映射 */
function statusTagType(val) {
  const map = { 0: 'info', 1: '', 2: 'success', 3: 'info' }
  return map[val] ?? 'info'
}

function resolveIssueImageUrl(imageUrl) {
  return resolveUploadUrl(imageUrl)
}

// ========== 加载数据 ==========

/** 加载问题列表（施工人员仅加载自己上报的问题） */
async function loadData() {
  loading.value = true
  try {
    const apiFn = isWorkerRole.value ? getMyIssues : getIssuePage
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

/** 根据项目加载阶段（新增弹窗） */
async function loadAddStageOptions(projectId) {
  if (!projectId) {
    addStageOptions.value = []
    return
  }
  const res = await getStageList(projectId)
  addStageOptions.value = res.data || []
}

/** 加载用户下拉（处理人） */
async function loadUserOptions() {
  const res = await getUserList()
  userOptions.value = res.data || []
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
  queryParams.issueType = undefined
  queryParams.severity = undefined
  queryParams.status = undefined
  loadData()
}

/** 新增问题弹窗项目变化 */
function handleAddProjectChange(val) {
  addForm.stageId = undefined
  loadAddStageOptions(val)
}

/** 打开新增弹窗 */
function handleAdd() {
  addForm.projectId = undefined
  addForm.stageId = undefined
  addForm.title = ''
  addForm.description = ''
  addForm.issueType = undefined
  addForm.severity = undefined
  addForm.imageUrls = []
  addStageOptions.value = []
  addDialogVisible.value = true
}

/** 提交新增问题 */
async function handleAddSubmit() {
  await addFormRef.value.validate()
  submitLoading.value = true
  try {
    await addIssue(addForm)
    ElMessage.success('新增成功')
    addDialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

/** 查看详情 */
async function handleDetail(row) {
  try {
    const res = await getIssueById(row.id)
    currentRow.value = res.data || row
  } catch {
    currentRow.value = row
  }
  detailVisible.value = true
}

/** 打开处理弹窗 */
function handleHandle(row) {
  handleForm.id = row.id
  handleForm.handlerId = row.handlerId
  handleForm.solution = row.solution || ''
  handleForm.status = row.status
  loadUserOptions()
  handleDialogVisible.value = true
}

/** 提交处理 */
async function submitHandle() {
  await handleFormRef.value.validate()
  submitLoading.value = true
  try {
    await updateIssue(handleForm)
    ElMessage.success('处理成功')
    handleDialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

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
/* 图片列表 */
.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
