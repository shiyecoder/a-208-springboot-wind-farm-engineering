<template>
  <!-- 操作日志页面（仅查看，不可编辑） -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <!-- 操作用户搜索 -->
        <el-form-item label="操作用户">
          <el-input v-model="queryParams.username" placeholder="请输入用户名" clearable
            @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 操作描述搜索 -->
        <el-form-item label="操作描述">
          <el-input v-model="queryParams.operation" placeholder="请输入操作描述" clearable
            @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 日期范围选择 -->
        <el-form-item label="操作时间">
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至"
            start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD"
            style="width: 260px" />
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
      <!-- 日志列表表格，不设置固定列宽 -->
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="username" label="操作用户" show-overflow-tooltip />
        <el-table-column prop="operation" label="操作描述" show-overflow-tooltip />
        <el-table-column prop="method" label="请求方法" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP地址" show-overflow-tooltip />
        <!-- 操作时间列，使用formatDateTime格式化 -->
        <el-table-column label="操作时间" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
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
  </div>
</template>

<script setup>
/**
 * 操作日志页面
 * 仅查看功能，支持按用户名、操作描述、时间范围筛选
 */
import { ref, reactive, onMounted } from 'vue'
import { Search, Refresh } from '@element-plus/icons-vue'
import { formatDateTime } from '@/utils/date'
import { getLogPage } from '@/api/system'

// ========== 查询参数 ==========
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  operation: '',
  startTime: '',
  endTime: ''
})

// 日期范围绑定
const dateRange = ref(null)

// ========== 数据状态 ==========
const tableData = ref([])   // 日志列表数据
const total = ref(0)        // 数据总数
const loading = ref(false)  // 加载状态

// ========== 加载数据 ==========

/** 加载日志列表 */
async function loadData() {
  loading.value = true
  // 处理日期范围参数
  if (dateRange.value && dateRange.value.length === 2) {
    queryParams.startTime = dateRange.value[0]
    queryParams.endTime = dateRange.value[1]
  } else {
    queryParams.startTime = ''
    queryParams.endTime = ''
  }
  try {
    const res = await getLogPage(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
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
  queryParams.operation = ''
  queryParams.startTime = ''
  queryParams.endTime = ''
  dateRange.value = null
  queryParams.pageNum = 1
  loadData()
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
/* 分页容器 */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
