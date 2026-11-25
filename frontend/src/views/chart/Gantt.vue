<template>
  <div class="gantt-container">
    <!-- 顶部筛选栏 -->
    <div class="gantt-header">
      <div class="header-left">
        <div class="header-icon">
          <el-icon :size="22"><Calendar /></el-icon>
        </div>
        <div class="header-text">
          <h3>项目甘特图</h3>
          <p>可视化展示各阶段计划与实际进度对比</p>
        </div>
      </div>
      <el-select
        v-model="selectedProjectId"
        placeholder="请选择项目"
        clearable
        size="large"
        style="width: 260px"
        @change="handleProjectChange"
      >
        <el-option
          v-for="item in projectList"
          :key="item.id"
          :label="item.projectName"
          :value="item.id"
        />
      </el-select>
    </div>

    <!-- 甘特图区域 -->
    <div class="chart-wrapper">
      <el-empty v-if="!selectedProjectId" description="请先选择一个项目以查看甘特图" :image-size="120" />
      <el-empty v-else-if="stageList.length === 0" description="该项目暂无阶段数据" :image-size="120" />
      <div v-else ref="chartRef" class="gantt-chart"></div>
    </div>

    <!-- 底部图例 -->
    <div v-if="selectedProjectId && stageList.length" class="gantt-legend">
      <div class="legend-item">
        <span class="legend-dot plan"></span>计划时间
      </div>
      <div class="legend-item">
        <span class="legend-dot actual"></span>实际时间
      </div>
      <div class="legend-tip">
        <el-icon :size="14"><InfoFilled /></el-icon>
        鼠标悬停查看详细日期，实际时间未结束的以虚线显示
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { Calendar, InfoFilled } from '@element-plus/icons-vue'
import { getProjectList } from '@/api/project'
import { getStageList } from '@/api/stage'
import { formatDate } from '@/utils/date'

const projectList = ref([])
const selectedProjectId = ref(null)
const stageList = ref([])
const chartRef = ref(null)
let chartInstance = null

const chartHeight = computed(() => {
  const count = stageList.value.length
  return Math.max(400, count * 80 + 100)
})

async function loadProjects() {
  try {
    const res = await getProjectList()
    projectList.value = res.data || []
  } catch {
    projectList.value = []
  }
}

async function handleProjectChange(projectId) {
  if (!projectId) {
    stageList.value = []
    disposeChart()
    return
  }
  await loadStages(projectId)
}

async function loadStages(projectId) {
  try {
    const res = await getStageList(projectId)
    stageList.value = res.data || []
    await nextTick()
    if (chartRef.value) {
      chartRef.value.style.height = chartHeight.value + 'px'
    }
    await nextTick()
    renderChart()
  } catch {
    stageList.value = []
  }
}

function disposeChart() {
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
}

// 颜色方案
const COLORS = {
  planGradient: ['#a8d8ea', '#6ec6e6'],
  actualGradient: ['#4facfe', '#2186d6'],
  actualOngoing: ['#67e8a3', '#38b573'],
  gridLine: '#f0f2f5',
  axisLine: '#d9dce1',
  axisLabel: '#606878',
  tooltipBg: 'rgba(15, 23, 42, 0.92)',
  stripeBg: 'rgba(148, 163, 184, 0.06)'
}

function calcDays(start, end) {
  return Math.ceil((end - start) / (24 * 3600 * 1000))
}

function renderChart() {
  if (!chartRef.value || stageList.value.length === 0) return

  disposeChart()
  chartInstance = echarts.init(chartRef.value)

  const categories = stageList.value.map(s => s.stageName)
  let minDate = null
  let maxDate = null
  const planData = []
  const actualData = []

  stageList.value.forEach((stage, index) => {
    if (stage.planStartDate && stage.planEndDate) {
      const start = new Date(stage.planStartDate).getTime()
      const end = new Date(stage.planEndDate).getTime()
      planData.push({ value: [index, start, end], stage })
      if (!minDate || start < minDate) minDate = start
      if (!maxDate || end > maxDate) maxDate = end
    }
    if (stage.actualStartDate) {
      const start = new Date(stage.actualStartDate).getTime()
      const end = stage.actualEndDate ? new Date(stage.actualEndDate).getTime() : Date.now()
      const ongoing = !stage.actualEndDate
      actualData.push({ value: [index, start, end], stage, ongoing })
      if (!minDate || start < minDate) minDate = start
      if (!maxDate || end > maxDate) maxDate = end
    }
  })

  const timeMargin = 5 * 24 * 3600 * 1000
  if (minDate) minDate -= timeMargin
  if (maxDate) maxDate += timeMargin

  // 交替行背景
  const markAreaData = categories.map((_, i) => {
    if (i % 2 === 0) return null
    return [
      { yAxis: i - 0.5, itemStyle: { color: COLORS.stripeBg } },
      { yAxis: i + 0.5 }
    ]
  }).filter(Boolean)

  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item',
      backgroundColor: COLORS.tooltipBg,
      borderColor: 'transparent',
      borderWidth: 0,
      padding: [14, 18],
      textStyle: { color: '#f1f5f9', fontSize: 13, lineHeight: 22 },
      formatter(params) {
        const item = params.data
        if (!item || !item.value) return ''
        const start = formatDate(new Date(item.value[1]))
        const end = formatDate(new Date(item.value[2]))
        const days = calcDays(item.value[1], item.value[2])
        const name = categories[item.value[0]]
        const color = params.seriesName === '计划时间' ? COLORS.planGradient[1] : COLORS.actualGradient[1]
        const ongoingTag = item.ongoing ? ' <span style="color:#67e8a3;font-size:11px">● 进行中</span>' : ''
        return `<div style="font-weight:600;font-size:14px;margin-bottom:8px;color:#fff">${name}</div>` +
          `<div style="display:flex;align-items:center;gap:6px;margin-bottom:4px">` +
          `<span style="display:inline-block;width:8px;height:8px;border-radius:50%;background:${color}"></span>` +
          `<span style="color:#94a3b8">${params.seriesName}</span>${ongoingTag}</div>` +
          `<div style="color:#e2e8f0;margin-top:6px">` +
          `<div>${start} → ${end}</div>` +
          `<div style="color:#94a3b8;margin-top:2px">共 ${days} 天</div></div>`
      }
    },
    legend: { show: false },
    grid: {
      left: 20,
      right: 40,
      top: 20,
      bottom: 40,
      containLabel: true
    },
    xAxis: {
      type: 'time',
      min: minDate,
      max: maxDate,
      axisLine: { show: true, lineStyle: { color: COLORS.axisLine } },
      axisTick: { show: false },
      splitLine: {
        show: true,
        lineStyle: { color: COLORS.gridLine, type: 'dashed' }
      },
      axisLabel: {
        color: COLORS.axisLabel,
        fontSize: 12,
        formatter(val) {
          const d = new Date(val)
          return `${d.getMonth() + 1}/${d.getDate()}`
        }
      }
    },
    yAxis: {
      type: 'category',
      data: categories,
      inverse: true,
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { show: false },
      axisLabel: {
        color: '#334155',
        fontSize: 13,
        fontWeight: 500,
        width: 140,
        overflow: 'truncate',
        formatter(val) {
          return val.length > 10 ? val.slice(0, 10) + '…' : val
        }
      }
    },
    series: [
      {
        name: '计划时间',
        type: 'custom',
        renderItem: (params, api) => renderPlanBar(params, api),
        encode: { x: [1, 2], y: 0 },
        data: planData
      },
      {
        name: '实际时间',
        type: 'custom',
        renderItem: (params, api) => renderActualBar(params, api),
        encode: { x: [1, 2], y: 0 },
        data: actualData
      },
      {
        type: 'custom',
        renderItem: () => ({ type: 'group', children: [] }),
        data: [],
        markArea: { silent: true, data: markAreaData }
      }
    ]
  }

  chartInstance.setOption(option)
}

function renderPlanBar(params, api) {
  const catIdx = api.value(0)
  const start = api.coord([api.value(1), catIdx])
  const end = api.coord([api.value(2), catIdx])
  const bandH = api.size([0, 1])[1]
  const barH = bandH * 0.35
  const y = start[1] - barH - 2
  const w = Math.max(end[0] - start[0], 4)

  return {
    type: 'rect',
    shape: { x: start[0], y, width: w, height: barH, r: 4 },
    style: {
      fill: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
        { offset: 0, color: COLORS.planGradient[0] },
        { offset: 1, color: COLORS.planGradient[1] }
      ])
    },
    emphasis: {
      style: {
        shadowBlur: 8,
        shadowColor: 'rgba(110,198,230,0.5)',
        shadowOffsetY: 2
      }
    }
  }
}

function renderActualBar(params, api) {
  const catIdx = api.value(0)
  const start = api.coord([api.value(1), catIdx])
  const end = api.coord([api.value(2), catIdx])
  const bandH = api.size([0, 1])[1]
  const barH = bandH * 0.35
  const y = start[1] + 2
  const w = Math.max(end[0] - start[0], 4)

  const item = params.dataInsideLength !== undefined
    ? api.value
    : (actualBarData(params) || {})
  const ongoing = params.dataIndex < stageList.value.length &&
    stageList.value.some((s, i) => {
      const d = actualDataForIndex(i)
      return d && d.ongoing && api.value(0) === i
    })

  const gradient = ongoing ? COLORS.actualOngoing : COLORS.actualGradient

  const children = [
    {
      type: 'rect',
      shape: { x: start[0], y, width: w, height: barH, r: 4 },
      style: {
        fill: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: gradient[0] },
          { offset: 1, color: gradient[1] }
        ])
      }
    }
  ]

  return {
    type: 'group',
    children,
    emphasis: {
      style: {
        shadowBlur: 8,
        shadowColor: ongoing ? 'rgba(56,181,115,0.5)' : 'rgba(79,172,254,0.5)',
        shadowOffsetY: 2
      }
    }
  }
}

function actualDataForIndex(catIdx) {
  const series = chartInstance?.getOption()?.series?.[1]
  if (!series) return null
  return series.data?.find(d => d.value[0] === catIdx)
}

function actualBarData(params) {
  return null
}

function handleResize() {
  chartInstance && chartInstance.resize()
}

onMounted(() => {
  loadProjects()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  disposeChart()
})
</script>

<style scoped>
.gantt-container {
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 头部 */
.gantt-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(135deg, #f8fafc 0%, #eef2ff 100%);
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 18px 24px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}
.header-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  background: linear-gradient(135deg, #4facfe, #2186d6);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}
.header-text h3 {
  margin: 0;
  font-size: 17px;
  font-weight: 600;
  color: #1e293b;
}
.header-text p {
  margin: 3px 0 0;
  font-size: 13px;
  color: #94a3b8;
}

/* 图表区域 */
.chart-wrapper {
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 24px 20px;
  min-height: 420px;
}
.gantt-chart {
  width: 100%;
  height: 500px;
}

/* 底部图例 */
.gantt-legend {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 12px 24px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
}
.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #475569;
  font-weight: 500;
}
.legend-dot {
  display: inline-block;
  width: 24px;
  height: 10px;
  border-radius: 3px;
}
.legend-dot.plan {
  background: linear-gradient(90deg, #a8d8ea, #6ec6e6);
}
.legend-dot.actual {
  background: linear-gradient(90deg, #4facfe, #2186d6);
}
.legend-tip {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #94a3b8;
}
</style>
