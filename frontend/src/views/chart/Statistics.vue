<template>
  <!-- 统计报表页面 - 多维度数据可视化 -->
  <div class="statistics-container">
    <el-row :gutter="16">
      <!-- 项目进度柱状图 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">项目进度概览</span>
          </template>
          <div ref="projectProgressRef" class="chart-box"></div>
        </el-card>
      </el-col>

      <!-- 任务状态饼图 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">任务状态分布</span>
          </template>
          <div ref="taskStatusRef" class="chart-box"></div>
        </el-card>
      </el-col>

      <!-- 问题类型饼图 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">问题类型分布</span>
          </template>
          <div ref="issueTypeRef" class="chart-box"></div>
        </el-card>
      </el-col>

      <!-- 月度进度趋势折线图 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">月度进度趋势</span>
          </template>
          <div ref="monthlyProgressRef" class="chart-box"></div>
        </el-card>
      </el-col>

      <!-- 人员任务统计柱状图 -->
      <el-col :xs="24" :sm="24" :md="24" :lg="24">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <span class="card-title">人员任务统计</span>
          </template>
          <div ref="workerTaskRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
/**
 * 统计报表页面
 * 展示项目进度、任务状态、问题类型、月度趋势、人员任务等多维度统计图表
 */
import { ref, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import {
  getProjectProgressStats,
  getTaskStatusStats,
  getIssueTypeStats,
  getMonthlyProgressStats,
  getWorkerTaskStats
} from '@/api/stats'

// 图表DOM引用
const projectProgressRef = ref(null)
const taskStatusRef = ref(null)
const issueTypeRef = ref(null)
const monthlyProgressRef = ref(null)
const workerTaskRef = ref(null)

// 图表实例集合
const chartInstances = []

/** 初始化一个ECharts实例并记录 */
function initChart(dom) {
  const instance = echarts.init(dom)
  chartInstances.push(instance)
  return instance
}

/** 加载项目进度数据并渲染 */
async function loadProjectProgress() {
  try {
    const res = await getProjectProgressStats()
    const data = res.data || []
    const chart = initChart(projectProgressRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '15%', right: '10%', top: 20, bottom: 30 },
      xAxis: {
        type: 'value',
        max: 100,
        axisLabel: { formatter: '{value}%' }
      },
      yAxis: {
        type: 'category',
        data: data.map(d => d.name || d.projectName),
        inverse: true,
        axisLabel: { width: 80, overflow: 'truncate' }
      },
      series: [{
        type: 'bar',
        data: data.map(d => d.value ?? d.progress ?? 0),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#91d5ff' },
            { offset: 1, color: '#1890ff' }
          ]),
          borderRadius: [0, 4, 4, 0]
        },
        barMaxWidth: 20,
        label: { show: true, position: 'right', formatter: '{c}%' }
      }]
    })
  } catch { /* 数据加载失败静默 */ }
}

/** 加载任务状态数据并渲染 */
async function loadTaskStatus() {
  try {
    const res = await getTaskStatusStats()
    const data = res.data || []
    const chart = initChart(taskStatusRef.value)
    // 蓝色系配色
    const colors = ['#bae7ff', '#91d5ff', '#69c0ff', '#40a9ff', '#1890ff', '#096dd9']
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, type: 'scroll' },
      color: colors,
      series: [{
        type: 'pie',
        radius: ['40%', '65%'],
        center: ['50%', '45%'],
        data: data.map(d => ({ name: d.name || d.status, value: d.value ?? d.count ?? 0 })),
        label: { formatter: '{b}\n{d}%' },
        emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.15)' } }
      }]
    })
  } catch { /* 静默 */ }
}

/** 加载问题类型数据并渲染 */
async function loadIssueType() {
  try {
    const res = await getIssueTypeStats()
    const data = res.data || []
    const chart = initChart(issueTypeRef.value)
    const colors = ['#1890ff', '#36cfc9', '#69c0ff', '#40a9ff', '#096dd9', '#0050b3']
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0, type: 'scroll' },
      color: colors,
      series: [{
        type: 'pie',
        radius: ['40%', '65%'],
        center: ['50%', '45%'],
        data: data.map(d => ({ name: d.name || d.typeName, value: d.value ?? d.count ?? 0 })),
        label: { formatter: '{b}\n{d}%' },
        emphasis: { itemStyle: { shadowBlur: 10, shadowColor: 'rgba(0,0,0,0.15)' } }
      }]
    })
  } catch { /* 静默 */ }
}

/** 加载月度进度趋势并渲染 */
async function loadMonthlyProgress() {
  try {
    const res = await getMonthlyProgressStats()
    const data = res.data || []
    const chart = initChart(monthlyProgressRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: '10%', right: '5%', top: 20, bottom: 30 },
      xAxis: {
        type: 'category',
        data: data.map(d => d.name || d.month),
        axisLabel: { rotate: 30 }
      },
      yAxis: {
        type: 'value',
        axisLabel: { formatter: '{value}%' }
      },
      series: [{
        type: 'line',
        data: data.map(d => d.value ?? d.count ?? 0),
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { color: '#1890ff', width: 3 },
        itemStyle: { color: '#1890ff' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(24,144,255,0.3)' },
            { offset: 1, color: 'rgba(24,144,255,0.02)' }
          ])
        }
      }]
    })
  } catch { /* 静默 */ }
}

/** 加载人员任务统计并渲染 */
async function loadWorkerTask() {
  try {
    const res = await getWorkerTaskStats()
    const data = res.data || []
    const chart = initChart(workerTaskRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
      grid: { left: '5%', right: '5%', top: 20, bottom: 40 },
      xAxis: {
        type: 'category',
        data: data.map(d => d.name || d.realName || d.username),
        axisLabel: { rotate: 30 }
      },
      yAxis: { type: 'value' },
      series: [{
        type: 'bar',
        data: data.map(d => d.value ?? d.count ?? d.taskCount ?? 0),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#1890ff' },
            { offset: 1, color: '#69c0ff' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        barMaxWidth: 30,
        label: { show: true, position: 'top' }
      }]
    })
  } catch { /* 静默 */ }
}

/** 窗口大小变化时重绘所有图表 */
function handleResize() {
  chartInstances.forEach(c => c && c.resize())
}

onMounted(async () => {
  await nextTick()
  // 并发加载所有统计数据
  loadProjectProgress()
  loadTaskStatus()
  loadIssueType()
  loadMonthlyProgress()
  loadWorkerTask()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(c => c && c.dispose())
})
</script>

<style scoped>
.statistics-container {
  padding: 0;
}
.chart-card {
  margin-bottom: 16px;
}
.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}
.chart-box {
  width: 100%;
  height: 340px;
}
</style>
