<template>
  <!-- 任务看板页面 -->
  <div class="page-container">
    <!-- 筛选栏 -->
    <el-card shadow="never" class="search-card">
      <el-form inline>
        <el-form-item label="所属项目">
          <el-select v-model="projectId" placeholder="全部项目" clearable
            style="width: 180px" @change="loadData">
            <el-option v-for="item in projectOptions" :key="item.id"
              :label="item.projectName" :value="item.id" />
          </el-select>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 看板区域 -->
    <div class="board-wrapper" v-loading="loading">
      <!-- 待处理列 -->
      <div class="board-column">
        <div class="column-header" style="border-top: 3px solid #909399;">
          <span>待处理</span>
          <el-tag type="info" size="small">{{ pendingTasks.length }}</el-tag>
        </div>
        <div class="column-body">
          <div class="task-card" v-for="task in pendingTasks" :key="task.id"
            style="border-left: 4px solid #909399;" @click="handleCardClick(task)">
            <div class="card-title">{{ task.taskName }}</div>
            <div class="card-info">
              <span>{{ task.assigneeName }}</span>
              <el-tag :type="priorityTagType(task.priority)" size="small">
                {{ priorityLabel(task.priority) }}
              </el-tag>
            </div>
            <el-progress :percentage="task.progress || 0" :stroke-width="8" />
          </div>
          <el-empty v-if="pendingTasks.length === 0" description="暂无任务" :image-size="60" />
        </div>
      </div>

      <!-- 进行中列 -->
      <div class="board-column">
        <div class="column-header" style="border-top: 3px solid #1890ff;">
          <span>进行中</span>
          <el-tag size="small">{{ inProgressTasks.length }}</el-tag>
        </div>
        <div class="column-body">
          <div class="task-card" v-for="task in inProgressTasks" :key="task.id"
            style="border-left: 4px solid #1890ff;" @click="handleCardClick(task)">
            <div class="card-title">{{ task.taskName }}</div>
            <div class="card-info">
              <span>{{ task.assigneeName }}</span>
              <el-tag :type="priorityTagType(task.priority)" size="small">
                {{ priorityLabel(task.priority) }}
              </el-tag>
            </div>
            <el-progress :percentage="task.progress || 0" :stroke-width="8" />
          </div>
          <el-empty v-if="inProgressTasks.length === 0" description="暂无任务" :image-size="60" />
        </div>
      </div>

      <!-- 已完成列 -->
      <div class="board-column">
        <div class="column-header" style="border-top: 3px solid #67c23a;">
          <span>已完成</span>
          <el-tag type="success" size="small">{{ completedTasks.length }}</el-tag>
        </div>
        <div class="column-body">
          <div class="task-card" v-for="task in completedTasks" :key="task.id"
            style="border-left: 4px solid #67c23a;" @click="handleCardClick(task)">
            <div class="card-title">{{ task.taskName }}</div>
            <div class="card-info">
              <span>{{ task.assigneeName }}</span>
              <el-tag :type="priorityTagType(task.priority)" size="small">
                {{ priorityLabel(task.priority) }}
              </el-tag>
            </div>
            <el-progress :percentage="task.progress || 0" :stroke-width="8" status="success" />
          </div>
          <el-empty v-if="completedTasks.length === 0" description="暂无任务" :image-size="60" />
        </div>
      </div>

      <!-- 已逾期列 -->
      <div class="board-column">
        <div class="column-header" style="border-top: 3px solid #f56c6c;">
          <span>已逾期</span>
          <el-tag type="danger" size="small">{{ overdueTasks.length }}</el-tag>
        </div>
        <div class="column-body">
          <div class="task-card" v-for="task in overdueTasks" :key="task.id"
            style="border-left: 4px solid #f56c6c;" @click="handleCardClick(task)">
            <div class="card-title">{{ task.taskName }}</div>
            <div class="card-info">
              <span>{{ task.assigneeName }}</span>
              <el-tag :type="priorityTagType(task.priority)" size="small">
                {{ priorityLabel(task.priority) }}
              </el-tag>
            </div>
            <el-progress :percentage="task.progress || 0" :stroke-width="8" status="exception" />
          </div>
          <el-empty v-if="overdueTasks.length === 0" description="暂无任务" :image-size="60" />
        </div>
      </div>
    </div>

    <!-- 任务详情弹窗 -->
    <el-dialog title="任务详情" v-model="detailVisible" width="500px">
      <el-descriptions :column="1" border v-if="currentTask">
        <el-descriptions-item label="任务名称">{{ currentTask.taskName }}</el-descriptions-item>
        <el-descriptions-item label="所属项目">{{ currentTask.projectName }}</el-descriptions-item>
        <el-descriptions-item label="所属阶段">{{ currentTask.stageName }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ currentTask.assigneeName }}</el-descriptions-item>
        <el-descriptions-item label="优先级">
          <el-tag :type="priorityTagType(currentTask.priority)" size="small">
            {{ priorityLabel(currentTask.priority) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(currentTask.status)" size="small">
            {{ statusLabel(currentTask.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="进度">
          <el-progress :percentage="currentTask.progress || 0" :stroke-width="14" />
        </el-descriptions-item>
        <el-descriptions-item label="计划开始">{{ formatDate(currentTask.planStartDate) }}</el-descriptions-item>
        <el-descriptions-item label="计划结束">{{ formatDate(currentTask.planEndDate) }}</el-descriptions-item>
        <el-descriptions-item label="任务描述">{{ currentTask.description || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 任务看板页面
 * 按状态分四栏展示任务卡片，点击查看详情
 */
import { ref, computed, onMounted } from 'vue'
import { formatDate } from '@/utils/date'
import { getTaskPage, getMyTasks } from '@/api/task'
import { getProjectList } from '@/api/project'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const isWorkerRole = computed(() => userStore.userInfo?.roleKey === 'worker')

// ========== 筛选 ==========
const projectId = ref(undefined)
const projectOptions = ref([])

// ========== 数据状态 ==========
const allTasks = ref([])
const loading = ref(false)

// 按状态分组
const pendingTasks = computed(() => allTasks.value.filter(t => t.status === 0))
const inProgressTasks = computed(() => allTasks.value.filter(t => t.status === 1))
const completedTasks = computed(() => allTasks.value.filter(t => t.status === 2))
const overdueTasks = computed(() => allTasks.value.filter(t => t.status === 3))

// ========== 详情弹窗 ==========
const detailVisible = ref(false)
const currentTask = ref(null)

// ========== 辅助方法 ==========

/** 优先级文字映射 */
function priorityLabel(val) {
  const map = { 0: '低', 1: '中', 2: '高' }
  return map[val] ?? '未知'
}

/** 优先级标签颜色 */
function priorityTagType(val) {
  const map = { 0: 'info', 1: 'warning', 2: 'danger' }
  return map[val] ?? 'info'
}

/** 状态文字映射 */
function statusLabel(val) {
  const map = { 0: '待处理', 1: '进行中', 2: '已完成', 3: '已逾期' }
  return map[val] ?? '未知'
}

/** 状态标签颜色 */
function statusTagType(val) {
  const map = { 0: 'info', 1: '', 2: 'success', 3: 'danger' }
  return map[val] ?? 'info'
}

// ========== 加载数据 ==========

/** 加载全部任务（施工人员仅加载自己的任务） */
async function loadData() {
  loading.value = true
  try {
    const params = { pageNum: 1, pageSize: 100 }
    if (projectId.value) {
      params.projectId = projectId.value
    }
    const apiFn = isWorkerRole.value ? getMyTasks : getTaskPage
    const res = await apiFn(params)
    allTasks.value = res.data.records || []
  } finally {
    loading.value = false
  }
}

/** 加载项目下拉选项 */
async function loadProjectOptions() {
  const res = await getProjectList()
  projectOptions.value = res.data || []
}

/** 点击卡片查看详情 */
function handleCardClick(task) {
  currentTask.value = task
  detailVisible.value = true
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
/* 看板主体 */
.board-wrapper {
  display: flex;
  gap: 16px;
  min-height: calc(100vh - 240px);
}
/* 看板列 */
.board-column {
  flex: 1;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  min-width: 0;
}
/* 列标题 */
.column-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  font-size: 15px;
  font-weight: 600;
  background: #fff;
  border-radius: 8px 8px 0 0;
}
/* 列内容区 */
.column-body {
  flex: 1;
  padding: 12px;
  overflow-y: auto;
}
/* 任务卡片 */
.task-card {
  background: #fff;
  border-radius: 6px;
  padding: 14px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: box-shadow 0.2s;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}
.task-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
/* 卡片标题 */
.card-title {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
/* 卡片信息行 */
.card-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-size: 13px;
  color: #666;
}
</style>
