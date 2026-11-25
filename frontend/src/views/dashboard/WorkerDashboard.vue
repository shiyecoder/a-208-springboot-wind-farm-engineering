<template>
  <div class="worker-dashboard">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-left">
        <h2 class="welcome-title">{{ greeting }}，{{ userStore.userInfo.realName || userStore.userInfo.username }}</h2>
        <p class="welcome-desc">{{ todayStr }} · 今日{{ stats.myTodoTaskCount > 0 ? '还有 ' + stats.myTodoTaskCount + ' 项待办任务' : '任务已完成，辛苦了！' }}</p>
      </div>
      <el-button type="primary" size="large" round @click="$router.push('/progress/report')">
        <el-icon style="margin-right:6px"><Edit /></el-icon>填报进度
      </el-button>
    </div>

    <!-- 任务统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6" v-for="card in taskStatCards" :key="card.label">
        <div class="task-stat-card" :style="{ borderLeft: '4px solid ' + card.color }" @click="card.path && $router.push(card.path)">
          <div class="tsc-icon" :style="{ background: card.color + '12' }">
            <el-icon :size="28" :color="card.color"><component :is="card.icon" /></el-icon>
          </div>
          <div class="tsc-info">
            <div class="tsc-value" :style="{ color: card.color }">{{ card.value }}</div>
            <div class="tsc-label">{{ card.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 主内容区域 -->
    <el-row :gutter="16" class="main-row">
      <!-- 今日任务 -->
      <el-col :span="14">
        <div class="section-card">
          <div class="section-header">
            <div class="section-title">我的任务</div>
            <el-button link type="primary" @click="$router.push('/task/list')">查看全部</el-button>
          </div>
          <div class="task-list">
            <div class="task-item" v-for="task in myTasks" :key="task.id">
              <div class="task-left">
                <el-tag :type="priorityTag(task.priority)" size="small" effect="dark" class="task-priority">
                  {{ task.priority || '普通' }}
                </el-tag>
                <div class="task-info">
                  <div class="task-name">{{ task.taskName || task.name }}</div>
                  <div class="task-project">{{ task.projectName }}</div>
                </div>
              </div>
              <div class="task-right">
                <el-progress :percentage="task.progress || 0" :stroke-width="6" :width="50" type="circle" :color="statusColor(task.status)" />
                <el-tag :type="statusTag(task.status)" size="small">{{ task.status }}</el-tag>
              </div>
            </div>
            <el-empty v-if="!myTasks.length" description="暂无待办任务" :image-size="80" />
          </div>
        </div>
      </el-col>

      <!-- 最近填报 -->
      <el-col :span="10">
        <div class="section-card">
          <div class="section-header">
            <div class="section-title">最近填报</div>
            <el-button link type="primary" @click="$router.push('/progress/report')">填报进度</el-button>
          </div>
          <div class="report-list">
            <div class="report-item" v-for="r in recentReports" :key="r.id">
              <div class="report-info">
                <div class="report-task">{{ r.taskName }}</div>
                <div class="report-date">{{ r.reportDate }}</div>
              </div>
              <div class="report-right">
                <span class="report-pct">{{ r.percentage || 0 }}%</span>
                <el-tag :type="approveTag(r.status)" size="small">{{ approveLabel(r.status) }}</el-tag>
              </div>
            </div>
            <el-empty v-if="!recentReports.length" description="暂无填报记录" :image-size="60" />
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 个人统计图表 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">任务完成趋势</div>
          <div ref="monthlyRef" class="chart-body" style="height:250px"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-title">我的任务分布</div>
          <div ref="taskPieRef" class="chart-body" style="height:250px"></div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { Edit, Tickets, Clock, CircleCheck, Warning } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { useUserStore } from '@/store/user'
import dayjs from 'dayjs'
import { getDashboardStats, getMyMonthlyProgressStats, getMyTaskStatusStats } from '@/api/stats'
import { getMyTasks } from '@/api/task'
import { getMyProgress } from '@/api/progress'

const userStore = useUserStore()
const todayStr = dayjs().format('YYYY年MM月DD日')
const hour = new Date().getHours()
const greeting = hour < 12 ? '早上好' : hour < 18 ? '下午好' : '晚上好'

const stats = reactive({
  myTodoTaskCount: 0, myCompletedTaskCount: 0, todayNeedReportCount: 0,
  myInProgressCount: 0, myOverdueCount: 0
})

const taskStatCards = computed(() => [
  { label: '待办任务', value: stats.myTodoTaskCount, icon: 'Tickets', color: '#1890ff', path: '/task/list' },
  { label: '进行中', value: stats.myInProgressCount, icon: 'Clock', color: '#13c2c2', path: '/task/list' },
  { label: '已完成', value: stats.myCompletedTaskCount, icon: 'CircleCheck', color: '#52c41a', path: '/task/list' },
  { label: '待填报', value: stats.todayNeedReportCount, icon: 'Edit', color: '#fa8c16', path: '/progress/report' }
])

const myTasks = ref([])
const recentReports = ref([])
const monthlyRef = ref(null)
const taskPieRef = ref(null)
const chartInstances = []

function priorityTag(p) {
  const m = { '高': 'danger', '紧急': 'danger', '中': 'warning', '低': 'info' }
  return m[p] || 'info'
}
function statusTag(s) {
  const m = { '待处理': '', '进行中': 'warning', '已完成': 'success', '已逾期': 'danger' }
  return m[s] || 'info'
}
function statusColor(s) {
  const m = { '待处理': '#1890ff', '进行中': '#13c2c2', '已完成': '#52c41a', '已逾期': '#f5222d' }
  return m[s] || '#1890ff'
}
function approveTag(s) {
  if (s === 1 || s === '已通过') return 'success'
  if (s === 2 || s === '已驳回') return 'danger'
  return 'warning'
}
function approveLabel(s) {
  if (s === 1 || s === '已通过') return '已通过'
  if (s === 2 || s === '已驳回') return '已驳回'
  return '待审批'
}

function initChart(dom) { const c = echarts.init(dom); chartInstances.push(c); return c }

async function loadStats() {
  try {
    const res = await getDashboardStats()
    const d = res.data || res
    stats.myTodoTaskCount = d.myTodoTaskCount || 0
    stats.myCompletedTaskCount = d.myCompletedTaskCount || 0
    stats.todayNeedReportCount = d.todayNeedReportCount || 0
    stats.myInProgressCount = d.myInProgressCount || 0
    stats.myOverdueCount = d.myOverdueCount || 0
  } catch {}
}

async function loadMyTasks() {
  try {
    const res = await getMyTasks({ pageNum: 1, pageSize: 8 })
    myTasks.value = (res.data?.records || res.data?.list || res.data || []).slice(0, 8)
  } catch {}
}

async function loadRecentReports() {
  try {
    const res = await getMyProgress({ pageNum: 1, pageSize: 6 })
    recentReports.value = (res.data?.records || res.data?.list || res.data || []).slice(0, 6)
  } catch {}
}

async function loadMonthly() {
  try {
    const res = await getMyMonthlyProgressStats()
    const data = res.data || []
    if (!monthlyRef.value) return
    const chart = initChart(monthlyRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 45, right: 20, top: 20, bottom: 30 },
      xAxis: { type: 'category', data: data.map(d => d.month || d.name), boundaryGap: false, axisLabel: { fontSize: 10 } },
      yAxis: { type: 'value', axisLabel: { fontSize: 10 } },
      series: [{ type: 'line', data: data.map(d => d.value || d.count || 0), smooth: true, symbol: 'circle', symbolSize: 6,
        lineStyle: { width: 2, color: '#52c41a' }, itemStyle: { color: '#52c41a' },
        areaStyle: { color: new echarts.graphic.LinearGradient(0,0,0,1,[{offset:0,color:'rgba(82,196,26,0.3)'},{offset:1,color:'rgba(82,196,26,0.02)'}]) } }]
    })
  } catch {}
}

async function loadTaskPie() {
  try {
    const res = await getMyTaskStatusStats()
    const data = res.data || []
    if (!taskPieRef.value) return
    const colorMap = { '待处理': '#1890ff', '进行中': '#13c2c2', '已完成': '#52c41a', '已逾期': '#f5222d' }
    const chart = initChart(taskPieRef.value)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
      color: data.map(d => colorMap[d.name] || '#1890ff'),
      series: [{ type: 'pie', radius: ['40%','68%'], center: ['50%','43%'],
        data: data.map(d => ({ name: d.name, value: d.value || d.count || 0 })),
        label: { formatter: '{b}\n{d}%', fontSize: 11 } }]
    })
  } catch {}
}

function handleResize() { chartInstances.forEach(c => { if (c && !c.isDisposed()) c.resize() }) }

onMounted(async () => {
  await Promise.all([loadStats(), loadMyTasks(), loadRecentReports()])
  await nextTick()
  await Promise.all([loadMonthly(), loadTaskPie()])
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(c => { if (c && !c.isDisposed()) c.dispose() })
  chartInstances.length = 0
})
</script>

<style scoped>
.worker-dashboard { padding: 0; }
.welcome-section {
  background: linear-gradient(135deg, #52c41a 0%, #13c2c2 100%);
  border-radius: 14px; padding: 28px 32px; margin-bottom: 20px;
  display: flex; align-items: center; justify-content: space-between; color: #fff;
}
.welcome-title { font-size: 22px; font-weight: 700; margin: 0 0 6px; }
.welcome-desc { font-size: 14px; opacity: 0.88; margin: 0; }
.stat-row { margin-bottom: 20px; }
.task-stat-card {
  background: #fff; border-radius: 12px; padding: 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06); display: flex; align-items: center; gap: 16px;
  cursor: pointer; transition: all 0.3s;
}
.task-stat-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.1); transform: translateY(-2px); }
.tsc-icon { width: 52px; height: 52px; border-radius: 14px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.tsc-value { font-size: 28px; font-weight: 700; line-height: 1; }
.tsc-label { font-size: 13px; color: #8c8c8c; margin-top: 4px; }
.main-row { margin-bottom: 16px; }
.section-card {
  background: #fff; border-radius: 12px; padding: 20px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06); height: 400px; display: flex; flex-direction: column;
}
.section-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 14px; }
.section-title { font-size: 16px; font-weight: 600; color: #1a1a2e; padding-left: 10px; border-left: 3px solid #52c41a; line-height: 1; }
.task-list, .report-list { flex: 1; overflow-y: auto; }
.task-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 12px 8px; border-bottom: 1px solid #f5f5f5; transition: background 0.2s;
}
.task-item:hover { background: #fafafa; }
.task-item:last-child { border-bottom: none; }
.task-left { display: flex; align-items: center; gap: 12px; flex: 1; min-width: 0; }
.task-priority { flex-shrink: 0; }
.task-info { min-width: 0; }
.task-name { font-size: 14px; font-weight: 500; color: #1a1a2e; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.task-project { font-size: 12px; color: #8c8c8c; margin-top: 2px; }
.task-right { display: flex; align-items: center; gap: 12px; flex-shrink: 0; }
.report-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 12px 8px; border-bottom: 1px solid #f5f5f5;
}
.report-item:last-child { border-bottom: none; }
.report-task { font-size: 14px; font-weight: 500; color: #1a1a2e; }
.report-date { font-size: 12px; color: #8c8c8c; margin-top: 2px; }
.report-right { display: flex; align-items: center; gap: 10px; }
.report-pct { font-size: 16px; font-weight: 600; color: #52c41a; }
.chart-row { margin-bottom: 16px; }
.chart-card {
  background: #fff; border-radius: 12px; padding: 18px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06); height: 310px; display: flex; flex-direction: column;
}
.chart-title { font-size: 15px; font-weight: 600; color: #1a1a2e; padding-left: 10px; border-left: 3px solid #52c41a; line-height: 1; margin-bottom: 8px; }
.chart-body { flex: 1; }
</style>
