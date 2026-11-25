<template>
  <div class="manager-dashboard">
    <!-- 欢迎区域 -->
    <div class="welcome-banner">
      <div class="welcome-left">
        <h2 class="welcome-title">{{ greeting }}，{{ userStore.userInfo.realName || userStore.userInfo.username }}</h2>
        <p class="welcome-desc">{{ todayStr }} · 您负责 {{ stats.managedProjectCount || 0 }} 个项目，{{ stats.pendingApproveCount || 0 }} 条待审批进度</p>
      </div>
    </div>

    <!-- 核心指标卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6" v-for="card in statCards" :key="card.label">
        <div class="stat-card" @click="card.path && $router.push(card.path)" :class="{ clickable: card.path }">
          <div class="stat-upper">
            <div class="stat-icon-wrap" :style="{ background: card.gradient }">
              <el-icon :size="24" color="#fff"><component :is="card.icon" /></el-icon>
            </div>
            <div class="stat-num" :style="{ color: card.color }">{{ card.value }}</div>
          </div>
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-extra" v-if="card.extra">{{ card.extra }}</div>
        </div>
      </el-col>
    </el-row>

    <!-- 主内容区 -->
    <el-row :gutter="16" class="content-row">
      <!-- 待审批列表 -->
      <el-col :span="14">
        <div class="section-card">
          <div class="section-header">
            <div class="section-title">待审批进度</div>
            <el-button link type="primary" @click="$router.push('/progress/approve')">查看全部</el-button>
          </div>
          <el-table :data="pendingList" stripe size="small" max-height="280" empty-text="暂无待审批进度">
            <el-table-column prop="taskName" label="任务" min-width="120" show-overflow-tooltip />
            <el-table-column prop="workerName" label="提交人" width="90" />
            <el-table-column prop="percentage" label="完成度" width="80">
              <template #default="{ row }">
                <el-progress :percentage="row.percentage || 0" :stroke-width="6" />
              </template>
            </el-table-column>
            <el-table-column prop="reportDate" label="填报日期" width="100" />
            <el-table-column label="状态" width="80">
              <template #default>
                <el-tag type="warning" size="small">待审批</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <!-- 项目进度 -->
      <el-col :span="10">
        <div class="section-card">
          <div class="section-header">
            <div class="section-title">项目进度</div>
            <el-button link type="primary" @click="$router.push('/project/list')">全部项目</el-button>
          </div>
          <div class="project-list">
            <div class="project-item" v-for="p in projectList" :key="p.id" @click="$router.push('/project/detail/' + p.id)">
              <div class="proj-name">{{ p.projectName || p.name }}</div>
              <el-progress :percentage="p.progress || 0" :stroke-width="8"
                :color="(p.progress || 0) >= 100 ? '#52c41a' : (p.status === '已逾期' ? '#f5222d' : '#1890ff')" />
              <div class="proj-meta">
                <span>{{ p.status }}</span>
                <span>{{ p.endDate }}</span>
              </div>
            </div>
            <el-empty v-if="!projectList.length" description="暂无项目" :image-size="60" />
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">任务状态分布</div>
          <div ref="taskStatusRef" class="chart-body" style="height:250px"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">人员任务统计</div>
          <div ref="workerTaskRef" class="chart-body" style="height:250px"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">月度进度趋势</div>
          <div ref="monthlyRef" class="chart-body" style="height:250px"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">问题类型分布</div>
          <div ref="issueTypeRef" class="chart-body" style="height:250px"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">问题严重程度</div>
          <div ref="issueSeverityRef" class="chart-body" style="height:250px"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { Folder, Checked, Warning, Calendar, ArrowRight, List } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { useUserStore } from '@/store/user'
import dayjs from 'dayjs'
import {
  getDashboardStats, getProjectProgressStats, getTaskStatusStats,
  getIssueTypeStats, getIssueSeverityStats, getMonthlyProgressStats, getWorkerTaskStats
} from '@/api/stats'
import { getProgressPage } from '@/api/progress'
import { getProjectPage } from '@/api/project'

const COLORS = ['#1890ff', '#52c41a', '#f5222d', '#13c2c2', '#2f54eb', '#a0d911']
const userStore = useUserStore()
const todayStr = dayjs().format('YYYY年MM月DD日')
const hour = new Date().getHours()
const greeting = hour < 12 ? '上午好' : hour < 18 ? '下午好' : '晚上好'

const stats = reactive({
  projectCount: 0, taskCount: 0, issueCount: 0, progressCount: 0,
  pendingApproveCount: 0, pendingIssueCount: 0, managedProjectCount: 0, dueSoonTaskCount: 0
})

const statCards = computed(() => [
  { label: '负责项目', value: stats.managedProjectCount, icon: 'Folder', color: '#1890ff', gradient: 'linear-gradient(135deg,#1890ff,#36cfc9)', path: '/project/list' },
  { label: '待审批进度', value: stats.pendingApproveCount, icon: 'Checked', color: '#fa8c16', gradient: 'linear-gradient(135deg,#fa8c16,#ffc53d)', path: '/progress/approve', extra: '请及时审批' },
  { label: '待处理问题', value: stats.pendingIssueCount, icon: 'Warning', color: '#f5222d', gradient: 'linear-gradient(135deg,#f5222d,#ff7a45)', path: '/issue/list' },
  { label: '近期到期任务', value: stats.dueSoonTaskCount, icon: 'Calendar', color: '#13c2c2', gradient: 'linear-gradient(135deg,#13c2c2,#36cfc9)', path: '/task/list', extra: '7天内到期' }
])

const pendingList = ref([])
const projectList = ref([])

const taskStatusRef = ref(null)
const workerTaskRef = ref(null)
const monthlyRef = ref(null)
const issueTypeRef = ref(null)
const issueSeverityRef = ref(null)
const chartInstances = []

function initChart(dom) { const c = echarts.init(dom); chartInstances.push(c); return c }

async function loadStats() {
  try {
    const res = await getDashboardStats()
    const d = res.data || res
    Object.assign(stats, {
      projectCount: d.projectCount || 0, taskCount: d.taskCount || 0,
      issueCount: d.issueCount || 0, progressCount: d.progressCount || 0,
      pendingApproveCount: d.pendingApproveCount || 0, pendingIssueCount: d.pendingIssueCount || 0,
      managedProjectCount: d.managedProjectCount || 0, dueSoonTaskCount: d.dueSoonTaskCount || 0
    })
  } catch {}
}

async function loadPending() {
  try {
    const res = await getProgressPage({ pageNum: 1, pageSize: 8, status: 0 })
    pendingList.value = (res.data?.records || res.data?.list || []).slice(0, 8)
  } catch {}
}

async function loadProjects() {
  try {
    const res = await getProjectPage({ pageNum: 1, pageSize: 6 })
    projectList.value = (res.data?.records || res.data?.list || []).slice(0, 6)
  } catch {}
}

async function loadTaskStatus() {
  try {
    const res = await getTaskStatusStats()
    const data = res.data || []
    const colorMap = { '待处理': '#1890ff', '进行中': '#13c2c2', '已完成': '#52c41a', '已逾期': '#f5222d' }
    const chart = initChart(taskStatusRef.value)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
      color: data.map(d => colorMap[d.name] || COLORS[0]),
      series: [{ type: 'pie', radius: ['40%','68%'], center: ['50%','43%'],
        data: data.map(d => ({ name: d.name, value: d.value || d.count || 0 })),
        label: { formatter: '{b}\n{d}%', fontSize: 11 } }]
    })
  } catch {}
}

async function loadWorkerTask() {
  try {
    const res = await getWorkerTaskStats()
    const data = res.data || []
    const chart = initChart(workerTaskRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: 50, right: 15, top: 15, bottom: 40 },
      xAxis: { type: 'category', data: data.map(d => d.name || d.workerName || d.realName), axisLabel: { fontSize: 10, rotate: data.length > 5 ? 30 : 0 } },
      yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      series: [{ type: 'bar', data: data.map(d => d.value || d.count || d.taskCount || 0), barWidth: 22,
        itemStyle: { borderRadius: [4,4,0,0], color: new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'#1890ff'},{offset:1,color:'#2f54eb'}]) } }]
    })
  } catch {}
}

async function loadMonthly() {
  try {
    const res = await getMonthlyProgressStats()
    const data = res.data || []
    const chart = initChart(monthlyRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 45, right: 20, top: 20, bottom: 30 },
      xAxis: { type: 'category', data: data.map(d => d.month || d.name), boundaryGap: false, axisLabel: { fontSize: 10 } },
      yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      series: [{ type: 'line', data: data.map(d => d.value || d.count || 0), smooth: true, symbol: 'circle', symbolSize: 6,
        lineStyle: { width: 2, color: '#1890ff' }, itemStyle: { color: '#1890ff' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'rgba(24,144,255,0.3)'},{offset:1,color:'rgba(24,144,255,0.02)'}]) } }]
    })
  } catch {}
}

async function loadIssueType() {
  try {
    const res = await getIssueTypeStats()
    const data = res.data || []
    const chart = initChart(issueTypeRef.value)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, itemWidth: 10, itemHeight: 10 },
      color: COLORS,
      series: [{ type: 'pie', radius: ['0%','60%'], center: ['50%','45%'],
        data: data.map(d => ({ name: d.name || d.typeName, value: d.value || d.count || 0 })),
        label: { formatter: '{b}\n{d}%', fontSize: 11 } }]
    })
  } catch {}
}

async function loadIssueSeverity() {
  try {
    const res = await getIssueSeverityStats()
    const data = res.data || []
    const colorMap = { '轻微': '#52c41a', '一般': '#1890ff', '严重': '#f5222d' }
    const chart = initChart(issueSeverityRef.value)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, itemWidth: 10, itemHeight: 10 },
      color: data.map(d => colorMap[d.name] || COLORS[0]),
      series: [{ type: 'pie', radius: ['40%','65%'], center: ['50%','43%'],
        data: data.map(d => ({ name: d.name, value: d.value || d.count || 0 })),
        label: { formatter: '{b}\n{d}%', fontSize: 11 } }]
    })
  } catch {}
}

function handleResize() { chartInstances.forEach(c => { if (c && !c.isDisposed()) c.resize() }) }

onMounted(async () => {
  await Promise.all([loadStats(), loadPending(), loadProjects()])
  await nextTick()
  await Promise.all([loadTaskStatus(), loadWorkerTask(), loadMonthly(), loadIssueType(), loadIssueSeverity()])
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(c => { if (c && !c.isDisposed()) c.dispose() })
  chartInstances.length = 0
})
</script>

<style scoped>
.manager-dashboard { padding: 0; }
.welcome-banner {
  background: linear-gradient(135deg, #13c2c2 0%, #096dd9 100%);
  border-radius: 12px; padding: 24px 32px; margin-bottom: 20px; color: #fff;
}
.welcome-title { font-size: 20px; font-weight: 700; margin: 0 0 6px; }
.welcome-desc { font-size: 14px; opacity: 0.85; margin: 0; }
.stat-row { margin-bottom: 16px; }
.stat-card {
  background: #fff; border-radius: 10px; padding: 20px; text-align: center;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06); transition: all 0.3s;
}
.stat-card.clickable { cursor: pointer; }
.stat-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.1); transform: translateY(-2px); }
.stat-upper { display: flex; align-items: center; justify-content: center; gap: 14px; margin-bottom: 10px; }
.stat-icon-wrap { width: 44px; height: 44px; border-radius: 12px; display: flex; align-items: center; justify-content: center; }
.stat-num { font-size: 30px; font-weight: 700; }
.stat-label { font-size: 13px; color: #8c8c8c; }
.stat-extra { font-size: 11px; color: #bbb; margin-top: 4px; }
.content-row { margin-bottom: 16px; }
.section-card {
  background: #fff; border-radius: 10px; padding: 18px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06); height: 360px; display: flex; flex-direction: column;
}
.section-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }
.section-title { font-size: 15px; font-weight: 600; color: #1a1a2e; padding-left: 10px; border-left: 3px solid #1890ff; line-height: 1; }
.project-list { flex: 1; overflow-y: auto; }
.project-item {
  padding: 12px 8px; border-bottom: 1px solid #f5f5f5; cursor: pointer; transition: background 0.2s;
}
.project-item:hover { background: #fafafa; }
.project-item:last-child { border-bottom: none; }
.proj-name { font-size: 14px; font-weight: 500; color: #1a1a2e; margin-bottom: 6px; }
.proj-meta { display: flex; justify-content: space-between; font-size: 12px; color: #8c8c8c; margin-top: 4px; }
.chart-row { margin-bottom: 16px; }
.chart-card {
  background: #fff; border-radius: 10px; padding: 18px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06); height: 310px; display: flex; flex-direction: column;
}
.chart-title { font-size: 15px; font-weight: 600; color: #1a1a2e; padding-left: 10px; border-left: 3px solid #1890ff; line-height: 1; margin-bottom: 8px; }
.chart-body { flex: 1; }
</style>
