<template>
  <!-- 项目详情页面 -->
  <div class="page-container">
    <!-- 顶部：项目基本信息 -->
    <el-card shadow="never" class="info-card">
      <template #header>
        <div class="card-header">
          <span>项目基本信息</span>
          <el-button link @click="router.back()">返回列表</el-button>
        </div>
      </template>
      <el-descriptions :column="3" border v-loading="infoLoading">
        <el-descriptions-item label="项目编号">{{ project.id }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ project.projectName }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ project.managerName }}</el-descriptions-item>
        <el-descriptions-item label="位置">
          {{ (project.province || '') + (project.city || '') + (project.district || '') }}
        </el-descriptions-item>
        <el-descriptions-item label="详细地址">{{ project.address }}</el-descriptions-item>
        <el-descriptions-item label="装机容量">{{ project.capacity }} MW</el-descriptions-item>
        <el-descriptions-item label="风机数量">{{ project.turbineCount }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(project.status)">{{ statusLabel(project.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="进度">
          <el-progress :percentage="project.progress || 0" :stroke-width="14" style="width: 200px" />
        </el-descriptions-item>
        <el-descriptions-item label="计划开工">{{ formatDate(project.planStartDate) }}</el-descriptions-item>
        <el-descriptions-item label="计划竣工">{{ formatDate(project.planEndDate) }}</el-descriptions-item>
        <el-descriptions-item label="实际开工">{{ formatDate(project.actualStartDate) }}</el-descriptions-item>
        <el-descriptions-item label="实际竣工">{{ formatDate(project.actualEndDate) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(project.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="项目描述" :span="3">{{ project.description }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 中部：施工阶段列表 -->
    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-header">
          <span>施工阶段列表</span>
          <el-button type="primary" @click="goStageManage">管理阶段</el-button>
        </div>
      </template>
      <el-table :data="stageList" v-loading="stageLoading" stripe border>
        <el-table-column prop="sortOrder" label="排序" show-overflow-tooltip />
        <el-table-column prop="stageName" label="阶段名称" min-width="140" show-overflow-tooltip />
        <!-- 计划时间范围 -->
        <el-table-column label="计划时间" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDate(row.planStartDate) }} ~ {{ formatDate(row.planEndDate) }}
          </template>
        </el-table-column>
        <!-- 阶段状态标签 -->
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="stageStatusTagType(row.status)">
              {{ stageStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 阶段进度条 -->
        <el-table-column label="进度" min-width="130">
          <template #default="{ row }">
            <el-progress :percentage="row.progress || 0" :stroke-width="14" />
          </template>
        </el-table-column>
        <el-table-column prop="weight" label="权重(%)" show-overflow-tooltip />
      </el-table>
    </el-card>

    <!-- 底部：项目成员列表 -->
    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-header">
          <span>项目成员列表</span>
          <el-button type="primary" @click="handleAddMember">
            <el-icon><Plus /></el-icon>添加成员
          </el-button>
        </div>
      </template>
      <el-table :data="memberList" v-loading="memberLoading" stripe border>
        <el-table-column prop="realName" label="姓名" show-overflow-tooltip />
        <el-table-column prop="username" label="用户名" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" show-overflow-tooltip />
        <el-table-column prop="role" label="角色" show-overflow-tooltip />
        <!-- 加入时间列 -->
        <el-table-column label="加入时间" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDateTime(row.joinTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="danger" link @click="handleRemoveMember(row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加成员弹窗 -->
    <el-dialog title="添加成员" v-model="memberDialogVisible" width="480px" destroy-on-close>
      <el-form ref="memberFormRef" :model="memberForm" :rules="memberFormRules" label-width="80px">
        <!-- 选择用户 -->
        <el-form-item label="选择用户" prop="userId">
          <el-select v-model="memberForm.userId" placeholder="请选择用户" filterable
            style="width: 100%">
            <el-option v-for="item in userOptions" :key="item.id"
              :label="item.realName + '（' + item.username + '）'" :value="item.id" />
          </el-select>
        </el-form-item>
        <!-- 角色输入 -->
        <el-form-item label="角色" prop="role">
          <el-input v-model="memberForm.role" placeholder="请输入成员角色" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="memberDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleMemberSubmit" :loading="memberSubmitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 项目详情页面
 * 展示项目信息、施工阶段列表、项目成员列表
 */
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { formatDate, formatDateTime } from '@/utils/date'
import { getProjectById, getProjectMembers, addProjectMember, removeProjectMember } from '@/api/project'
import { getStageList } from '@/api/stage'
import { getUserList } from '@/api/system'

const route = useRoute()
const router = useRouter()

// 从路由获取项目ID
const projectId = route.params.id

// ========== 项目信息 ==========
const project = ref({})
const infoLoading = ref(false)

// ========== 阶段列表 ==========
const stageList = ref([])
const stageLoading = ref(false)

// ========== 成员列表 ==========
const memberList = ref([])
const memberLoading = ref(false)

// ========== 用户选项（添加成员用） ==========
const userOptions = ref([])

// ========== 添加成员弹窗 ==========
const memberDialogVisible = ref(false)
const memberFormRef = ref(null)
const memberSubmitLoading = ref(false)
const memberForm = reactive({
  userId: undefined,
  role: ''
})
const memberFormRules = {
  userId: [{ required: true, message: '请选择用户', trigger: 'change' }],
  role: [{ required: true, message: '请输入成员角色', trigger: 'blur' }]
}

// ========== 项目状态辅助方法 ==========

/** 项目状态文字映射 */
function statusLabel(status) {
  const map = { 0: '未开工', 1: '施工中', 2: '已竣工', 3: '已验收' }
  return map[status] ?? '未知'
}

/** 项目状态标签颜色 */
function statusTagType(status) {
  const map = { 0: 'info', 1: '', 2: 'success', 3: 'success' }
  return map[status] ?? 'info'
}

// ========== 阶段状态辅助方法 ==========

/** 阶段状态文字映射 */
function stageStatusLabel(status) {
  const map = { 0: '未开始', 1: '进行中', 2: '已完成', 3: '已延期' }
  return map[status] ?? '未知'
}

/** 阶段状态标签颜色 */
function stageStatusTagType(status) {
  const map = { 0: 'info', 1: '', 2: 'success', 3: 'danger' }
  return map[status] ?? 'info'
}

// ========== 加载数据 ==========

/** 加载项目详情 */
async function loadProject() {
  infoLoading.value = true
  try {
    const res = await getProjectById(projectId)
    project.value = res.data || {}
  } finally {
    infoLoading.value = false
  }
}

/** 加载施工阶段列表 */
async function loadStages() {
  stageLoading.value = true
  try {
    const res = await getStageList(projectId)
    stageList.value = res.data || []
  } finally {
    stageLoading.value = false
  }
}

/** 加载项目成员列表 */
async function loadMembers() {
  memberLoading.value = true
  try {
    const res = await getProjectMembers(projectId)
    memberList.value = res.data || []
  } finally {
    memberLoading.value = false
  }
}

/** 加载用户下拉选项 */
async function loadUserOptions() {
  const res = await getUserList()
  userOptions.value = res.data || []
}

// ========== 阶段管理跳转 ==========

/** 跳转到阶段管理页面 */
function goStageManage() {
  router.push(`/project/stage/${projectId}`)
}

// ========== 成员管理 ==========

/** 打开添加成员弹窗 */
function handleAddMember() {
  memberForm.userId = undefined
  memberForm.role = ''
  memberDialogVisible.value = true
}

/** 提交添加成员 */
async function handleMemberSubmit() {
  if (!memberFormRef.value) return
  await memberFormRef.value.validate()
  memberSubmitLoading.value = true
  try {
    await addProjectMember(projectId, memberForm)
    ElMessage.success('添加成员成功')
    memberDialogVisible.value = false
    loadMembers()
  } finally {
    memberSubmitLoading.value = false
  }
}

/** 移除成员 */
function handleRemoveMember(row) {
  ElMessageBox.confirm(`确认移除成员「${row.realName}」吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await removeProjectMember(projectId, row.userId)
    ElMessage.success('移除成功')
    loadMembers()
  }).catch(() => {})
}

// ========== 页面初始化 ==========
onMounted(() => {
  loadProject()
  loadStages()
  loadMembers()
  loadUserOptions()
})
</script>

<style scoped>
/* 信息卡片 */
.info-card {
  margin-bottom: 16px;
}
/* 区域卡片 */
.section-card {
  margin-bottom: 16px;
}
/* 卡片头部布局 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
