<template>
  <!-- 项目列表页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <!-- 项目名称搜索 -->
        <el-form-item label="项目名称">
          <el-input v-model="queryParams.projectName" placeholder="请输入项目名称" clearable
            @keyup.enter="handleSearch" />
        </el-form-item>
        <!-- 状态下拉筛选 -->
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable
            style="width: 180px">
            <el-option label="未开工" :value="0" />
            <el-option label="施工中" :value="1" />
            <el-option label="已竣工" :value="2" />
            <el-option label="已验收" :value="3" />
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
      <!-- 新增项目按钮 -->
      <div class="table-toolbar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增项目
        </el-button>
      </div>

      <!-- 项目列表表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="projectCode" label="项目编号" show-overflow-tooltip />
        <el-table-column prop="projectName" label="项目名称" min-width="160" show-overflow-tooltip />
        <!-- 位置列：省+市+区拼接 -->
        <el-table-column label="位置" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ (row.province || '') + (row.city || '') + (row.district || '') }}
          </template>
        </el-table-column>
        <el-table-column prop="capacity" label="装机容量(MW)" show-overflow-tooltip />
        <el-table-column prop="turbineCount" label="风机数量" show-overflow-tooltip />
        <el-table-column prop="managerName" label="负责人" show-overflow-tooltip />
        <!-- 状态标签列 -->
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 进度条列 -->
        <el-table-column label="进度" min-width="130">
          <template #default="{ row }">
            <el-progress :percentage="row.progress || 0" :stroke-width="14" />
          </template>
        </el-table-column>
        <!-- 计划开工日期 -->
        <el-table-column label="计划开工" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDate(row.planStartDate) }}
          </template>
        </el-table-column>
        <!-- 计划竣工日期 -->
        <el-table-column label="计划竣工" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDate(row.planEndDate) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">查看详情</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <!-- 仅未开工状态可删除 -->
            <el-button v-if="row.status === 0" type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增/编辑项目弹窗 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <!-- 项目名称 -->
        <el-form-item label="项目名称" prop="projectName">
          <el-input v-model="formData.projectName" placeholder="请输入项目名称" />
        </el-form-item>
        <!-- 省市区三个输入框 -->
        <el-form-item label="省份" prop="province">
          <el-input v-model="formData.province" placeholder="请输入省份" />
        </el-form-item>
        <el-form-item label="城市" prop="city">
          <el-input v-model="formData.city" placeholder="请输入城市" />
        </el-form-item>
        <el-form-item label="区县" prop="district">
          <el-input v-model="formData.district" placeholder="请输入区县" />
        </el-form-item>
        <!-- 详细地址 -->
        <el-form-item label="详细地址" prop="address">
          <el-input v-model="formData.address" placeholder="请输入详细地址" />
        </el-form-item>
        <!-- 装机容量 -->
        <el-form-item label="装机容量" prop="capacity">
          <el-input-number v-model="formData.capacity" :min="0" :precision="2"
            placeholder="单位: MW" controls-position="right" style="width: 100%" />
        </el-form-item>
        <!-- 风机数量 -->
        <el-form-item label="风机数量" prop="turbineCount">
          <el-input-number v-model="formData.turbineCount" :min="0" :step="1"
            controls-position="right" style="width: 100%" />
        </el-form-item>
        <!-- 计划开工日期 -->
        <el-form-item label="计划开工" prop="planStartDate">
          <el-date-picker v-model="formData.planStartDate" type="date"
            placeholder="请选择计划开工日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <!-- 计划竣工日期 -->
        <el-form-item label="计划竣工" prop="planEndDate">
          <el-date-picker v-model="formData.planEndDate" type="date"
            placeholder="请选择计划竣工日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <!-- 负责人选择（角色为manager的用户） -->
        <el-form-item label="负责人" prop="managerId">
          <el-select v-model="formData.managerId" placeholder="请选择负责人" style="width: 180px">
            <el-option v-for="item in managerOptions" :key="item.id"
              :label="item.realName" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 项目描述 -->
        <el-form-item label="项目描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3"
            placeholder="请输入项目描述" />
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
 * 项目列表页面
 * 包含项目的查询、新增、编辑、删除、查看详情功能
 */
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { formatDate } from '@/utils/date'
import { getProjectPage, addProject, updateProject, deleteProject } from '@/api/project'
import { getUserList } from '@/api/system'

const router = useRouter()

// ========== 查询参数 ==========
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  projectName: '',
  status: undefined
})

// ========== 数据状态 ==========
const tableData = ref([])         // 表格数据
const total = ref(0)              // 数据总数
const loading = ref(false)        // 加载状态
const managerOptions = ref([])    // 负责人下拉选项

// ========== 弹窗状态 ==========
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const submitLoading = ref(false)

// 表单数据
const formData = reactive({
  id: undefined,
  projectName: '',
  province: '',
  city: '',
  district: '',
  address: '',
  capacity: undefined,
  turbineCount: undefined,
  planStartDate: '',
  planEndDate: '',
  managerId: undefined,
  description: ''
})

// 表单校验规则
const formRules = {
  projectName: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入装机容量', trigger: 'blur' }],
  planStartDate: [{ required: true, message: '请选择计划开工日期', trigger: 'change' }],
  planEndDate: [{ required: true, message: '请选择计划竣工日期', trigger: 'change' }],
  managerId: [{ required: true, message: '请选择负责人', trigger: 'change' }]
}

// ========== 状态辅助方法 ==========

/** 状态文字映射 */
function statusLabel(status) {
  const map = { 0: '未开工', 1: '施工中', 2: '已竣工', 3: '已验收' }
  return map[status] ?? '未知'
}

/** 状态标签颜色映射 */
function statusTagType(status) {
  const map = { 0: 'info', 1: '', 2: 'success', 3: 'success' }
  return map[status] ?? 'info'
}

// ========== 加载数据 ==========

/** 加载项目列表 */
async function loadData() {
  loading.value = true
  try {
    const res = await getProjectPage(queryParams)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

/** 加载负责人下拉选项（角色为manager） */
async function loadManagerOptions() {
  const res = await getUserList('manager')
  managerOptions.value = res.data || []
}

// ========== 搜索与重置 ==========

/** 搜索 */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

/** 重置查询条件 */
function handleReset() {
  queryParams.projectName = ''
  queryParams.status = undefined
  queryParams.pageNum = 1
  loadData()
}

// ========== 查看详情 ==========

/** 跳转到项目详情页 */
function handleDetail(row) {
  router.push(`/project/detail/${row.id}`)
}

// ========== 新增/编辑 ==========

/** 重置表单数据 */
function resetForm() {
  formData.id = undefined
  formData.projectName = ''
  formData.province = ''
  formData.city = ''
  formData.district = ''
  formData.address = ''
  formData.capacity = undefined
  formData.turbineCount = undefined
  formData.planStartDate = ''
  formData.planEndDate = ''
  formData.managerId = undefined
  formData.description = ''
}

/** 打开新增弹窗 */
function handleAdd() {
  resetForm()
  dialogTitle.value = '新增项目'
  dialogVisible.value = true
}

/** 打开编辑弹窗 */
function handleEdit(row) {
  resetForm()
  // 回填表单数据
  Object.assign(formData, {
    id: row.id,
    projectName: row.projectName,
    province: row.province,
    city: row.city,
    district: row.district,
    address: row.address,
    capacity: row.capacity,
    turbineCount: row.turbineCount,
    planStartDate: row.planStartDate,
    planEndDate: row.planEndDate,
    managerId: row.managerId,
    description: row.description
  })
  dialogTitle.value = '编辑项目'
  dialogVisible.value = true
}

/** 提交表单（新增或编辑） */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (formData.id) {
      await updateProject(formData)
      ElMessage.success('编辑成功')
    } else {
      await addProject(formData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    submitLoading.value = false
  }
}

// ========== 删除 ==========

/** 删除项目（仅未开工状态可删除） */
function handleDelete(row) {
  ElMessageBox.confirm(`确认删除项目「${row.projectName}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteProject(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

// ========== 页面初始化 ==========
onMounted(() => {
  loadData()
  loadManagerOptions()
})
</script>

<style scoped>
/* 搜索卡片 */
.search-card {
  margin-bottom: 16px;
}
/* 表格工具栏 */
.table-toolbar {
  margin-bottom: 12px;
}
/* 分页容器 */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
