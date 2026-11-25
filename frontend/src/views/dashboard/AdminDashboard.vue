<template>
  <div class="admin-dashboard">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="welcome-left">
        <h2 class="welcome-title">系统管理中心</h2>
        <p class="welcome-desc">欢迎回来，{{ userStore.userInfo.realName || userStore.userInfo.username }}。今日是 {{ todayStr }}，系统运行正常。</p>
      </div>
      <div class="welcome-right">
        <img src="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 200 120'%3E%3Cdefs%3E%3ClinearGradient id='g' x1='0' y1='0' x2='1' y2='1'%3E%3Cstop offset='0%25' stop-color='%231890ff' stop-opacity='0.15'/%3E%3Cstop offset='100%25' stop-color='%2336cfc9' stop-opacity='0.15'/%3E%3C/linearGradient%3E%3C/defs%3E%3Crect fill='url(%23g)' width='200' height='120' rx='8'/%3E%3Ccircle cx='50' cy='70' r='25' fill='%231890ff' opacity='0.2'/%3E%3Ccircle cx='130' cy='45' r='35' fill='%2336cfc9' opacity='0.15'/%3E%3Cpath d='M 20 90 Q 60 30 100 60 T 180 40' stroke='%231890ff' fill='none' stroke-width='2' opacity='0.4'/%3E%3C/svg%3E" class="welcome-illustration" />
      </div>
    </div>

    <!-- 统计卡片 - 6个 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="4" v-for="card in statCards" :key="card.label">
        <div class="stat-card" :style="{ borderTop: '3px solid ' + card.color }">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-label">{{ card.label }}</div>
              <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
            </div>
            <div class="stat-icon" :style="{ background: card.color + '15' }">
              <el-icon :size="26" :color="card.color"><component :is="card.icon" /></el-icon>
            </div>
          </div>
          <div class="stat-trend" v-if="card.desc">
            <span class="stat-desc">{{ card.desc }}</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <el-row :gutter="16" class="quick-row">
      <el-col :span="6" v-for="action in quickActions" :key="action.label">
        <div class="quick-card" @click="$router.push(action.path)">
          <div class="quick-icon-box" :style="{ background: action.gradient }">
            <el-icon :size="22" color="#fff"><component :is="action.icon" /></el-icon>
          </div>
          <div class="quick-info">
            <div class="quick-label">{{ action.label }}</div>
            <div class="quick-desc">{{ action.desc }}</div>
          </div>
          <el-icon class="quick-arrow" color="#bfbfbf"><ArrowRight /></el-icon>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="14">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">项目进度概览</div>
            <el-tag size="small" type="info">{{ stats.projectCount || 0 }} 个项目</el-tag>
          </div>
          <div ref="projectProgressRef" class="chart-body" style="height:280px"></div>
        </div>
      </el-col>
      <el-col :span="10">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">任务状态分布</div>
          </div>
          <div ref="taskStatusRef" class="chart-body" style="height:280px"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :span="10">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">月度进度填报趋势</div>
          </div>
          <div ref="monthlyRef" class="chart-body" style="height:260px"></div>
        </div>
      </el-col>
      <el-col :span="7">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">问题类型分布</div>
          </div>
          <div ref="issueTypeRef" class="chart-body" style="height:260px"></div>
        </div>
      </el-col>
      <el-col :span="7">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">问题严重程度</div>
          </div>
          <div ref="issueSeverityRef" class="chart-body" style="height:260px"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">人员任务统计</div>
          </div>
          <div ref="workerTaskRef" class="chart-body" style="height:260px"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">项目状态概况</div>
          </div>
          <div class="project-status-grid">
            <div class="ps-item" v-for="ps in projectStatusList" :key="ps.label">
              <div class="ps-value" :style="{ color: ps.color }">{{ ps.value }}</div>
              <div class="ps-label">
                <span class="ps-dot" :style="{ background: ps.color }"></span>
                {{ ps.label }}
              </div>
            </div>
          </div>
          <div class="overall-progress">
            <span class="op-label">整体完成率</span>
            <el-progress :percentage="overallProgress" :stroke-width="16" color="#1890ff" />
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { Folder, List, Warning, TrendCharts, User, ArrowRight, Notebook,
  UserFilled, DataAnalysis, Setting, Document } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { useUserStore } from '@/store/user'
import dayjs from 'dayjs'
import {
  getDashboardStats, getProjectProgressStats, getTaskStatusStats,
  getIssueTypeStats, getIssueSeverityStats, getMonthlyProgressStats, getWorkerTaskStats
} from '@/api/stats'

const COLORS = ['#1890ff', '#52c41a', '#f5222d', '#13c2c2', '#2f54eb', '#a0d911', '#36cfc9']
const userStore = useUserStore()
const todayStr = dayjs().format('YYYY年MM月DD日 dddd')

const stats = reactive({
  projectCount: 0, taskCount: 0, issueCount: 0, progressCount: 0,
  pendingApproveCount: 0, pendingIssueCount: 0,
  ongoingCount: 0, completedCount: 0, overdueCount: 0, notStartedCount: 0
})
const overallProgress = ref(0)

const statCards = computed(() => [
  { label: '项目总数', value: stats.projectCount, icon: 'Folder', color: '#1890ff', desc: `进行中 ${stats.ongoingCount}` },
  { label: '任务总数', value: stats.taskCount, icon: 'List', color: '#52c41a', desc: '' },
  { label: '问题总数', value: stats.issueCount, icon: 'Warning', color: '#f5222d', desc: `待处理 ${stats.pendingIssueCount}` },
  { label: '进度填报数', value: stats.progressCount, icon: 'TrendCharts', color: '#13c2c2', desc: `待审批 ${stats.pendingApproveCount}` },
  { label: '已完成项目', value: stats.completedCount, icon: 'Document', color: '#2f54eb', desc: '' },
  { label: '逾期项目', value: stats.overdueCount, icon: 'Warning', color: '#f5222d', desc: '' }
])

const quickActions = [
  { label: '用户管理', desc: '管理系统用户与权限', path: '/system/user', icon: 'User', gradient: 'linear-gradient(135deg,#1890ff,#36cfc9)' },
  { label: '角色管理', desc: '配置角色与菜单权限', path: '/system/role', icon: 'UserFilled', gradient: 'linear-gradient(135deg,#52c41a,#a0d911)' },
  { label: '项目总览', desc: '查看全部项目进度', path: '/project/list', icon: 'DataAnalysis', gradient: 'linear-gradient(135deg,#2f54eb,#1890ff)' },
  { label: '操作日志', desc: '查看系统操作记录', path: '/system/log', icon: 'Notebook', gradient: 'linear-gradient(135deg,#13c2c2,#36cfc9)' }
]

const projectStatusList = computed(() => [
  { label: '进行中', value: stats.ongoingCount, color: '#1890ff' },
  { label: '已完成', value: stats.completedCount, color: '#52c41a' },
  { label: '已逾期', value: stats.overdueCount, color: '#f5222d' },
  { label: '未开始', value: stats.notStartedCount, color: '#8c8c8c' }
])

// chart refs
const projectProgressRef = ref(null)
const taskStatusRef = ref(null)
const monthlyRef = ref(null)
const issueTypeRef = ref(null)
const issueSeverityRef = ref(null)
const workerTaskRef = ref(null)
const chartInstances = []

function initChart(dom) {
  const c = echarts.init(dom)
  chartInstances.push(c)
  return c
}

async function loadStats() {
  try {
    const res = await getDashboardStats()
    const d = res.data || res
    Object.assign(stats, {
      projectCount: d.projectCount || 0, taskCount: d.taskCount || 0,
      issueCount: d.issueCount || 0, progressCount: d.progressCount || 0,
      pendingApproveCount: d.pendingApproveCount || 0, pendingIssueCount: d.pendingIssueCount || 0,
      ongoingCount: d.ongoingCount || 0, completedCount: d.completedCount || 0,
      overdueCount: d.overdueCount || 0, notStartedCount: d.notStartedCount || 0
    })
    overallProgress.value = Math.round(((stats.completedCount) / (stats.projectCount || 1)) * 100)
  } catch {}
}

async function loadProjectProgress() {
  try {
    const res = await getProjectProgressStats()
    const data = res.data || []
    const chart = initChart(projectProgressRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: 110, right: 40, top: 10, bottom: 20 },
      xAxis: { type: 'value', max: 100, axisLabel: { formatter: '{value}%' } },
      yAxis: { type: 'category', data: data.map(d => d.name || d.projectName), axisTick: { show: false }, axisLabel: { width: 90, overflow: 'truncate' } },
      series: [{ type: 'bar', data: data.map(d => d.value || d.progress || 0), barWidth: 18,
        itemStyle: { borderRadius: [0,4,4,0], color: new echarts.graphic.LinearGradient(0,0,1,0,[{offset:0,color:'#1890ff'},{offset:1,color:'#36cfc9'}]) },
        label: { show: true, position: 'right', formatter: '{c}%', fontSize: 11, color: '#666' } }]
    })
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
      series: [{ type: 'pie', radius: ['40%','70%'], center: ['50%','45%'],
        data: data.map(d => ({ name: d.name, value: d.value || d.count || 0 })),
        label: { formatter: '{b}\n{d}%', fontSize: 11 },
        emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.2)' } } }]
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
      legend: { bottom: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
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
      legend: { bottom: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
      color: data.map(d => colorMap[d.name] || COLORS[0]),
      series: [{ type: 'pie', radius: ['40%','65%'], center: ['50%','43%'],
        data: data.map(d => ({ name: d.name, value: d.value || d.count || 0 })),
        label: { formatter: '{b}\n{d}%', fontSize: 11 } }]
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

async function loadWorkerTask() {
  try {
    const res = await getWorkerTaskStats()
    const data = res.data || []
    const chart = initChart(workerTaskRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: 50, right: 15, top: 15, bottom: 40 },
      xAxis: { type: 'category', data: data.map(d => d.name || d.workerName || d.realName),
        axisLabel: { fontSize: 10, rotate: data.length > 5 ? 30 : 0, overflow: 'truncate', width: 50 } },
      yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      series: [{ type: 'bar', data: data.map(d => d.value || d.count || d.taskCount || 0), barWidth: 22,
        itemStyle: { borderRadius: [4,4,0,0], color: new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'#1890ff'},{offset:1,color:'#2f54eb'}]) } }]
    })
  } catch {}
}

function handleResize() {
  chartInstances.forEach(c => { if (c && !c.isDisposed()) c.resize() })
}

onMounted(async () => {
  await loadStats()
  await nextTick()
  await Promise.all([loadProjectProgress(), loadTaskStatus(), loadIssueType(), loadIssueSeverity(), loadMonthly(), loadWorkerTask()])
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(c => { if (c && !c.isDisposed()) c.dispose() })
  chartInstances.length = 0
})
</script>

<style scoped>
.admin-dashboard { padding: 0; }
.welcome-banner {
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  border-radius: 12px;
  padding: 28px 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  color: #fff;
  position: relative;
  overflow: hidden;
}
.welcome-title { font-size: 22px; font-weight: 700; margin: 0 0 8px; }
.welcome-desc { font-size: 14px; opacity: 0.85; margin: 0; }
.welcome-illustration { width: 160px; opacity: 0.6; }
.stat-row { margin-bottom: 16px; }
.stat-card {
  background: #fff; border-radius: 10px; padding: 18px 16px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06); transition: box-shadow 0.3s, transform 0.3s;
}
.stat-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.1); transform: translateY(-2px); }
.stat-content { display: flex; justify-content: space-between; align-items: center; }
.stat-info { flex: 1; }
.stat-label { font-size: 12px; color: #8c8c8c; margin-bottom: 6px; }
.stat-value { font-size: 26px; font-weight: 700; line-height: 1; }
.stat-icon { width: 46px; height: 46px; border-radius: 10px; display: flex; align-items: center; justify-content: center; }
.stat-trend { margin-top: 8px; }
.stat-desc { font-size: 11px; color: #8c8c8c; }
.quick-row { margin-bottom: 16px; }
.quick-card {
  background: #fff; border-radius: 10px; padding: 16px 18px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06); display: flex; align-items: center;
  cursor: pointer; transition: all 0.3s;
}
.quick-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.1); transform: translateY(-2px); }
.quick-icon-box { width: 40px; height: 40px; border-radius: 10px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.quick-info { flex: 1; margin-left: 14px; }
.quick-label { font-size: 14px; font-weight: 600; color: #1a1a2e; }
.quick-desc { font-size: 12px; color: #8c8c8c; margin-top: 2px; }
.quick-arrow { font-size: 14px; }
.chart-row { margin-bottom: 16px; }
.chart-card {
  background: #fff; border-radius: 10px; padding: 18px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06); height: 340px; display: flex; flex-direction: column;
}
.chart-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; }
.chart-title { font-size: 15px; font-weight: 600; color: #1a1a2e; padding-left: 10px; border-left: 3px solid #1890ff; line-height: 1; }
.chart-body { flex: 1; }
.project-status-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; padding: 20px 10px; text-align: center; }
.ps-value { font-size: 28px; font-weight: 700; }
.ps-label { font-size: 12px; color: #8c8c8c; margin-top: 4px; display: flex; align-items: center; justify-content: center; gap: 4px; }
.ps-dot { width: 8px; height: 8px; border-radius: 50%; display: inline-block; }
.overall-progress { padding: 0 20px 10px; }
.op-label { font-size: 12px; color: #8c8c8c; display: block; margin-bottom: 6px; }
</style>
