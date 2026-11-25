<template>
  <!-- 进度审批页面 -->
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
      <!-- 进度审批表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="reporterName" label="填报人" show-overflow-tooltip />
        <el-table-column prop="taskName" label="任务名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="projectName" label="项目名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="stageName" label="阶段名称" min-width="120" show-overflow-tooltip />
        <!-- 完成百分比 -->
        <el-table-column label="完成百分比" min-width="130">
          <template #default="{ row }">
            <el-progress :percentage="row.percentage || 0" :stroke-width="14" />
          </template>
        </el-table-column>
        <!-- 工作描述 -->
        <el-table-column prop="workDescription" label="工作描述" min-width="160" show-overflow-tooltip />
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
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">查看详情</el-button>
            <el-button v-if="row.status === 0" type="success" link @click="handleApprove(row)">通过</el-button>
            <el-button v-if="row.status === 0" type="danger" link @click="handleReject(row)">驳回</el-button>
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

    <!-- 查看详情弹窗 -->
    <el-dialog title="进度详情" v-model="detailVisible" width="600px">
      <el-descriptions :column="1" border v-if="currentRow">
        <el-descriptions-item label="填报人">{{ currentRow.reporterName }}</el-descriptions-item>
        <el-descriptions-item label="任务名称">{{ currentRow.taskName }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ currentRow.projectName }}</el-descriptions-item>
        <el-descriptions-item label="阶段名称">{{ currentRow.stageName }}</el-descriptions-item>
        <el-descriptions-item label="完成百分比">
          <el-progress :percentage="currentRow.percentage || 0" :stroke-width="14" />
        </el-descriptions-item>
        <el-descriptions-item label="工作描述">{{ currentRow.workDescription || '无' }}</el-descriptions-item>
        <el-descriptions-item label="填报日期">{{ formatDate(currentRow.reportDate) }}</el-descriptions-item>
        <el-descriptions-item label="审批状态">
          <el-tag :type="approvalTagType(currentRow.status)">
            {{ approvalLabel(currentRow.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentRow.rejectReason" label="驳回原因">
          {{ currentRow.rejectReason }}
        </el-descriptions-item>
        <!-- 现场照片展示 -->
        <el-descriptions-item label="现场照片">
          <div v-if="currentRow.images && currentRow.images.length > 0" class="image-list">
            <el-image v-for="(img, index) in currentRow.images" :key="index"
              :src="resolveUploadUrl(img.imageUrl)"
              :preview-src-list="currentRow.images.map(i => resolveUploadUrl(i.imageUrl))"
              :initial-index="index"
              fit="cover" style="width: 100px; height: 100px; margin-right: 8px; border-radius: 4px;" />
          </div>
          <span v-else>暂无照片</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 驳回弹窗 -->
    <el-dialog title="驳回进度" v-model="rejectVisible" width="500px" destroy-on-close>
      <el-form ref="rejectFormRef" :model="rejectForm" :rules="rejectRules" label-width="100px">
        <el-form-item label="驳回原因" prop="rejectReason">
          <el-input v-model="rejectForm.rejectReason" type="textarea" :rows="4"
            placeholder="请输入驳回原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="submitReject" :loading="submitLoading">确认驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 进度审批页面
 * 项目经理审批施工人员提交的进度报告
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { formatDate } from '@/utils/date'
import { getProgressPage, approveProgress } from '@/api/progress'
import { getProjectList } from '@/api/project'
import { resolveUploadUrl } from '@/utils/file'

// ========== 查询参数 ==========
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  projectId: undefined,
  status: 0  // 默认查待审批
})

// ========== 数据状态 ==========
const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const projectOptions = ref([])

// ========== 详情弹窗 ==========
const detailVisible = ref(false)
const currentRow = ref(null)

// ========== 驳回弹窗 ==========
const rejectVisible = ref(false)
const rejectFormRef = ref(null)
const submitLoading = ref(false)
const rejectForm = reactive({
  id: undefined,
  rejectReason: ''
})
const rejectRules = {
  rejectReason: [{ required: true, message: '请输入驳回原因', trigger: 'blur' }]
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

/** 加载进度审批列表 */
async function loadData() {
  loading.value = true
  try {
    const res = await getProgressPage(queryParams)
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
  queryParams.status = 0
  loadData()
}

/** 查看详情 */
function handleDetail(row) {
  currentRow.value = row
  detailVisible.value = true
}

/** 审批通过 */
function handleApprove(row) {
  ElMessageBox.confirm('确认通过该进度报告？', '提示', {
    type: 'warning'
  }).then(async () => {
    await approveProgress({ id: row.id, status: 1 })
    ElMessage.success('审批通过')
    loadData()
  }).catch(() => {})
}

/** 打开驳回弹窗 */
function handleReject(row) {
  rejectForm.id = row.id
  rejectForm.rejectReason = ''
  rejectVisible.value = true
}

/** 提交驳回 */
async function submitReject() {
  await rejectFormRef.value.validate()
  submitLoading.value = true
  try {
    await approveProgress({
      id: rejectForm.id,
      status: 2,
      rejectReason: rejectForm.rejectReason
    })
    ElMessage.success('已驳回')
    rejectVisible.value = false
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
