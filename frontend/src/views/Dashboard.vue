<template>
  <div class="ys-page">
    <div class="page-head">
      <div>
        <h2>运营看板</h2>
        <p>今天是 {{ todayText }}，祝饭堂一切顺利</p>
      </div>
      <el-button :icon="Refresh" plain @click="load">刷新数据</el-button>
    </div>

    <!-- KPI 卡片 -->
    <div class="kpi-grid">
      <div v-for="item in kpis" :key="item.label" class="kpi" :class="item.tone">
        <div class="kpi-top">
          <span class="kpi-icon">{{ item.icon }}</span>
          <span class="kpi-label">{{ item.label }}</span>
        </div>
        <div class="kpi-value">
          {{ item.value }}<span class="unit">{{ item.unit }}</span>
        </div>
        <div class="kpi-foot">{{ item.foot }}</div>
      </div>
    </div>

    <!-- 趋势 + 公告 -->
    <div class="row-2">
      <div class="ys-card">
        <div class="ys-card-title">
          近 7 日助餐趋势
          <span class="sub">订单量 / 实收金额</span>
        </div>
        <div ref="trendRef" class="chart"></div>
      </div>

      <div class="ys-card">
        <div class="ys-card-title">
          饭堂公告
          <span class="sub">最新 {{ stats.notices?.length || 0 }} 条</span>
        </div>
        <div v-if="stats.notices?.length" class="notice-list">
          <div v-for="n in stats.notices" :key="n.id" class="notice-item">
            <div class="notice-dot"></div>
            <div>
              <div class="notice-title">{{ n.title }}</div>
              <div class="notice-body">{{ n.content }}</div>
              <div class="notice-meta">{{ n.publisherName }} · {{ n.createdAt }}</div>
            </div>
          </div>
        </div>
        <div v-else class="empty-block">暂无公告</div>
      </div>
    </div>

    <!-- 套餐排行 + 服务概览 -->
    <div class="row-2">
      <div class="ys-card">
        <div class="ys-card-title">
          套餐销量排行
          <span class="sub">按份数统计</span>
        </div>
        <div v-if="stats.topPackages?.length" class="rank-list">
          <div v-for="(p, i) in stats.topPackages" :key="p.packageId" class="rank-item">
            <span class="rank-no" :class="{ top: i < 3 }">{{ i + 1 }}</span>
            <span class="rank-name">{{ p.name }}</span>
            <div class="rank-bar">
              <div class="rank-bar-inner" :style="{ width: barWidth(p.count) }"></div>
            </div>
            <span class="rank-count">{{ p.count }} 份</span>
          </div>
        </div>
        <div v-else class="empty-block">暂无销量数据</div>
      </div>

      <div class="ys-card">
        <div class="ys-card-title">服务概览</div>
        <div class="mini-grid">
          <div class="mini">
            <div class="mini-label">在册长者</div>
            <div class="mini-value">{{ stats.elderCount || 0 }} 人</div>
          </div>
          <div class="mini">
            <div class="mini-label">上架套餐</div>
            <div class="mini-value">{{ stats.packageCount || 0 }} 款</div>
          </div>
          <div class="mini">
            <div class="mini-label">配送中</div>
            <div class="mini-value">{{ stats.deliveringCount || 0 }} 单</div>
          </div>
          <div class="mini">
            <div class="mini-label">平均评分</div>
            <div class="mini-value score">{{ stats.avgScore || 0 }} 分</div>
          </div>
          <div class="mini wide">
            <div class="mini-label">本月补贴支出</div>
            <div class="mini-value money">¥ {{ formatMoney(stats.monthSubsidy) }}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { statsApi } from '@/api'

const stats = reactive({})
const trendRef = ref()
let trendChart = null

const todayText = computed(() => {
  const d = new Date()
  const week = ['日', '一', '二', '三', '四', '五', '六'][d.getDay()]
  return `${d.getFullYear()} 年 ${d.getMonth() + 1} 月 ${d.getDate()} 日 星期${week}`
})

const kpis = computed(() => [
  {
    label: '今日订单',
    icon: '🧾',
    value: stats.todayOrderCount || 0,
    unit: '单',
    foot: `待接单 ${stats.pendingCount || 0} 单`,
    tone: 'warm'
  },
  {
    label: '今日助餐份数',
    icon: '🍚',
    value: stats.todayPortions || 0,
    unit: '份',
    foot: '含堂食与送餐',
    tone: 'green'
  },
  {
    label: '今日实收',
    icon: '💰',
    value: formatMoney(stats.todayAmount),
    unit: '元',
    foot: '已扣除补贴抵扣',
    tone: 'amber'
  },
  {
    label: '配送中',
    icon: '🛵',
    value: stats.deliveringCount || 0,
    unit: '单',
    foot: '配送员正在路上',
    tone: 'blue'
  }
])

const maxRank = computed(() =>
  Math.max(...(stats.topPackages || []).map((p) => p.count), 1)
)

function barWidth(count) {
  return `${Math.max((count / maxRank.value) * 100, 6)}%`
}

function formatMoney(v) {
  const n = Number(v || 0)
  return n.toFixed(2).replace(/\.00$/, '')
}

async function load() {
  const res = await statsApi.overview()
  Object.assign(stats, res.data)
  await nextTick()
  renderTrend()
}

function renderTrend() {
  if (!trendChart) return
  const days = stats.last7Days || []
  trendChart.setOption({
    grid: { left: 8, right: 16, top: 42, bottom: 4, containLabel: true },
    tooltip: {
      trigger: 'axis',
      backgroundColor: '#fff',
      borderColor: '#efe6dc',
      textStyle: { color: '#2b2521', fontSize: 13 },
      extraCssText: 'box-shadow:0 8px 24px rgba(122,82,52,.12);border-radius:10px;'
    },
    legend: {
      right: 6,
      top: 0,
      itemWidth: 10,
      itemHeight: 10,
      textStyle: { color: '#6b6058', fontSize: 12 }
    },
    xAxis: {
      type: 'category',
      data: days.map((d) => d.label),
      axisLine: { lineStyle: { color: '#efe6dc' } },
      axisTick: { show: false },
      axisLabel: { color: '#a2968b', fontSize: 12 }
    },
    yAxis: [
      {
        type: 'value',
        splitLine: { lineStyle: { color: '#f6efe8', type: 'dashed' } },
        axisLabel: { color: '#a2968b', fontSize: 12 }
      },
      {
        type: 'value',
        splitLine: { show: false },
        axisLabel: { color: '#a2968b', fontSize: 12, formatter: '¥{value}' }
      }
    ],
    series: [
      {
        name: '订单量',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 7,
        data: days.map((d) => d.count),
        itemStyle: { color: '#d9643a' },
        lineStyle: { width: 3, color: '#d9643a' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(217,100,58,.26)' },
            { offset: 1, color: 'rgba(217,100,58,0)' }
          ])
        }
      },
      {
        name: '实收金额',
        type: 'bar',
        yAxisIndex: 1,
        barWidth: 16,
        data: days.map((d) => Number(d.amount || 0)),
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#8fc7ad' },
            { offset: 1, color: '#cfe8dd' }
          ])
        }
      }
    ]
  })
}

function handleResize() {
  trendChart?.resize()
}

onMounted(async () => {
  trendChart = echarts.init(trendRef.value)
  window.addEventListener('resize', handleResize)
  await load()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  trendChart = null
})
</script>

<style scoped>
/* KPI */
.kpi-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
  gap: 16px;
  margin-bottom: 18px;
}

.kpi {
  background: #fff;
  border: 1px solid var(--ys-border);
  border-radius: var(--ys-radius-lg);
  padding: 20px 22px;
  box-shadow: var(--ys-shadow-sm);
  position: relative;
  overflow: hidden;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.kpi:hover {
  transform: translateY(-2px);
  box-shadow: var(--ys-shadow);
}

.kpi::after {
  content: '';
  position: absolute;
  right: -30px;
  top: -30px;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  opacity: 0.08;
  background: currentColor;
}

.kpi.warm { color: #d9643a; }
.kpi.green { color: #2e7d5b; }
.kpi.amber { color: #c98a12; }
.kpi.blue { color: #3a6fa8; }

.kpi-top {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.kpi-icon {
  font-size: 17px;
}

.kpi-label {
  font-size: 13.5px;
  color: var(--ys-text-2);
}

.kpi-value {
  font-size: 32px;
  font-weight: 700;
  line-height: 1.1;
  color: var(--ys-text);
  letter-spacing: -0.5px;
}

.kpi-value .unit {
  font-size: 13px;
  font-weight: 500;
  color: var(--ys-text-3);
  margin-left: 4px;
}

.kpi-foot {
  margin-top: 8px;
  font-size: 12px;
  color: var(--ys-text-3);
}

/* 两列布局 */
.row-2 {
  display: grid;
  grid-template-columns: 1.55fr 1fr;
  gap: 16px;
  margin-bottom: 18px;
}

.chart {
  height: 300px;
  width: 100%;
}

/* 公告 */
.notice-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.notice-item {
  display: flex;
  gap: 10px;
  padding-bottom: 14px;
  border-bottom: 1px dashed var(--ys-border);
}

.notice-item:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.notice-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--ys-primary);
  margin-top: 8px;
  flex-shrink: 0;
}

.notice-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}

.notice-body {
  font-size: 13px;
  color: var(--ys-text-2);
  line-height: 1.7;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notice-meta {
  font-size: 11.5px;
  color: var(--ys-text-3);
  margin-top: 6px;
}

/* 排行 */
.rank-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.rank-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rank-no {
  width: 22px;
  height: 22px;
  border-radius: 7px;
  background: #f4ece5;
  color: var(--ys-text-2);
  font-size: 12px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.rank-no.top {
  background: var(--ys-primary-soft);
  color: var(--ys-primary-dark);
}

.rank-name {
  width: 120px;
  font-size: 13.5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.rank-bar {
  flex: 1;
  height: 8px;
  background: #f6efe8;
  border-radius: 999px;
  overflow: hidden;
}

.rank-bar-inner {
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(90deg, #e8a07e, #d9643a);
  transition: width 0.6s cubic-bezier(0.22, 1, 0.36, 1);
}

.rank-count {
  width: 52px;
  text-align: right;
  font-size: 12.5px;
  color: var(--ys-text-2);
}

/* 迷你指标 */
.mini-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.mini {
  background: #fdfaf6;
  border: 1px solid #f4ece5;
  border-radius: var(--ys-radius);
  padding: 14px 16px;
}

.mini.wide {
  grid-column: span 2;
}

.mini-label {
  font-size: 12.5px;
  color: var(--ys-text-3);
  margin-bottom: 6px;
}

.mini-value {
  font-size: 20px;
  font-weight: 700;
}

.mini-value.score {
  color: #c98a12;
}

.mini-value.money {
  color: var(--ys-accent);
}

@media (max-width: 1100px) {
  .row-2 {
    grid-template-columns: 1fr;
  }
}
</style>
