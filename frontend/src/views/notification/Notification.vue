<template>
  <!-- 通知中心页面 -->
  <div class="notification-container">
    <el-card shadow="never">
      <!-- 顶部操作栏 -->
      <div class="top-bar">
        <span class="page-title">通知中心</span>
        <el-button type="primary" plain size="small" @click="handleMarkAllRead">
          全部标记已读
        </el-button>
      </div>

      <!-- 通知列表表格 -->
      <el-table
        :data="tableData"
        :row-class-name="rowClassName"
        stripe
        @row-click="handleRowClick"
        style="width: 100%"
      >
        <el-table-column label="通知标题" prop="title" min-width="160" show-overflow-tooltip />
        <el-table-column label="通知内容" prop="content" min-width="260" show-overflow-tooltip />
        <el-table-column label="通知类型" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="typeTagMap[row.type] || 'info'" size="small">
              {{ typeNameMap[row.type] || row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" min-width="80" align="center">
          <template #default="{ row }">
            <span class="status-dot" :class="row.isRead ? 'read' : 'unread'"></span>
            {{ row.isRead ? '已读' : '未读' }}
          </template>
        </el-table-column>
        <el-table-column label="时间" min-width="160" align="center">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center">
          <template #default="{ row }">
            <el-button
              v-if="!row.isRead"
              type="primary"
              link
              size="small"
              @click.stop="handleMarkRead(row)"
            >
              标为已读
            </el-button>
            <span v-else class="read-text">已读</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-box">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
/**
 * 通知中心页面
 * 展示系统通知列表，支持标记已读和全部已读
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getNotificationPage, markAsRead, markAllRead } from '@/api/notification'
import { formatDateTime } from '@/utils/date'

// 通知类型 -> 标签颜色映射
const typeTagMap = {
  task: '',           // 蓝色（默认primary）
  progress: 'success', // 绿色
  issue: 'danger'      // 红色
}
// 通知类型 -> 中文名称映射
const typeNameMap = {
  task: '任务',
  progress: '进度',
  issue: '问题'
}

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})
// 表格数据
const tableData = ref([])
// 数据总数
const total = ref(0)

/** 加载通知列表 */
async function loadData() {
  try {
    const res = await getNotificationPage(queryParams)
    const page = res.data || {}
    tableData.value = page.records || page.list || []
    total.value = page.total || 0
  } catch {
    tableData.value = []
    total.value = 0
  }
}

/** 标记单条为已读 */
async function handleMarkRead(row) {
  try {
    await markAsRead(row.id)
    row.isRead = true
    ElMessage.success('已标记为已读')
  } catch {
    ElMessage.error('操作失败')
  }
}

/** 全部标记已读 */
async function handleMarkAllRead() {
  try {
    await markAllRead()
    tableData.value.forEach(item => { item.isRead = true })
    ElMessage.success('已全部标记为已读')
  } catch {
    ElMessage.error('操作失败')
  }
}

/** 点击行标记已读 */
function handleRowClick(row) {
  if (!row.isRead) {
    handleMarkRead(row)
  }
}

/** 行样式：未读行浅蓝背景 */
function rowClassName({ row }) {
  return row.isRead ? '' : 'unread-row'
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.notification-container {
  padding: 0;
}
.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.page-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

/* 状态圆点 */
.status-dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-right: 6px;
  vertical-align: middle;
}
.status-dot.unread {
  background: #1890ff;
}
.status-dot.read {
  background: #c0c4cc;
}
.read-text {
  color: #c0c4cc;
  font-size: 13px;
}

/* 未读行浅蓝背景 */
:deep(.unread-row) {
  background-color: #e6f7ff !important;
}
:deep(.unread-row td) {
  font-weight: 500;
}

/* 分页 */
.pagination-box {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
