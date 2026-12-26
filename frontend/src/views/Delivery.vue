<template>
  <div class="ys-page">
    <div class="page-head">
      <div>
        <h2>配送工作台</h2>
        <p>接到餐品后尽快送达，送达时请点击「确认送达」完成核销</p>
      </div>
      <el-button :icon="Refresh" plain @click="load">刷新</el-button>
    </div>

    <div class="metric-row">
      <div class="metric">
        <div class="metric-label">待配送</div>
        <div class="metric-value">{{ board.available?.length || 0 }}<span>单</span></div>
      </div>
      <div class="metric">
        <div class="metric-label">今日已送达</div>
        <div class="metric-value green">{{ board.finishedToday || 0 }}<span>单</span></div>
      </div>
      <div class="metric">
        <div class="metric-label">覆盖社区</div>
        <div class="metric-value">{{ communityCount }}<span>个</span></div>
      </div>
    </div>

    <div class="board">
      <!-- 待配送 -->
      <section class="ys-card column">
        <div class="ys-card-title">
          <span>待配送任务</span>
          <span class="sub">点击「确认送达」后订单自动完成</span>
        </div>

        <div v-loading="loading" class="task-list">
          <div v-for="t in board.available" :key="t.id" class="task-card">
            <div class="task-top">
              <span class="tag-note">{{ t.mealTypeName }}</span>
              <span class="code">取餐码 {{ t.pickupCode }}</span>
            </div>

            <div class="addr">
              <el-icon><LocationFilled /></el-icon>
              <span>{{ t.address || '未填写地址' }}</span>
            </div>

            <div class="task-info">
              <span>{{ t.elderName }}</span>
              <span class="dot-line">·</span>
              <span>{{ t.packageName }} ×{{ t.quantity }}</span>
            </div>

            <div v-if="t.remark" class="remark">备注：{{ t.remark }}</div>

            <div class="task-foot">
              <span class="order-no">{{ t.orderNo }}</span>
              <el-button type="primary" size="small" round @click="complete(t)">
                确认送达
              </el-button>
            </div>
          </div>

          <div v-if="!loading && !board.available?.length" class="empty-block">
            <div class="empty-emoji">🛵</div>
            暂时没有待配送的订单，休息一下吧
          </div>
        </div>
      </section>

      <!-- 已完成 -->
      <section class="ys-card column">
        <div class="ys-card-title">
          <span>我今日已送达</span>
          <span class="sub">{{ board.mine?.length || 0 }} 单</span>
        </div>

        <div class="task-list">
          <div v-for="t in board.mine" :key="t.id" class="done-card">
            <div class="done-head">
              <span class="done-addr">{{ t.address }}</span>
              <span class="done-badge">已送达</span>
            </div>
            <div class="task-info">
              <span>{{ t.elderName }}</span>
              <span class="dot-line">·</span>
              <span>{{ t.packageName }} ×{{ t.quantity }}</span>
            </div>
            <div class="done-foot">{{ t.orderNo }}</div>
          </div>

          <div v-if="!board.mine?.length" class="empty-block">
            <div class="empty-emoji">✅</div>
            今天还没有完成的订单
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { LocationFilled, Refresh } from '@element-plus/icons-vue'
import { deliveryApi } from '@/api'

const loading = ref(false)
const board = reactive({ available: [], mine: [], finishedToday: 0 })

const communityCount = computed(() => {
  const set = new Set(
    (board.available || []).map((t) => t.elderCommunity).filter((v) => !!v)
  )
  return set.size
})

async function load() {
  loading.value = true
  try {
    const res = await deliveryApi.todo()
    Object.assign(board, res.data)
  } finally {
    loading.value = false
  }
}

async function complete(task) {
  await ElMessageBox.confirm(
    `确认已将餐品送达「${task.address}」吗？核销后订单将标记为已完成。`,
    '送达确认',
    { confirmButtonText: '确认送达', cancelButtonText: '取消', type: 'info' }
  ).catch(() => Promise.reject())

  await deliveryApi.complete(task.id, '配送员送达')
  ElMessage.success('已确认送达')
  load()
}

onMounted(load)
</script>

<style scoped>
.metric-row {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
  margin-bottom: 18px;
}

.metric {
  background: #fff;
  border: 1px solid var(--ys-border);
  border-radius: var(--ys-radius-lg);
  padding: 16px 20px;
  box-shadow: var(--ys-shadow-sm);
}

.metric-label {
  font-size: 13px;
  color: var(--ys-text-2);
}

.metric-value {
  font-size: 28px;
  font-weight: 700;
  margin-top: 4px;
  color: var(--ys-primary-dark);
}

.metric-value.green {
  color: var(--ys-accent);
}

.metric-value span {
  font-size: 13px;
  font-weight: 500;
  color: var(--ys-text-3);
  margin-left: 4px;
}

.board {
  display: grid;
  grid-template-columns: 1.3fr 1fr;
  gap: 16px;
  align-items: start;
}

.column {
  min-height: 320px;
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 120px;
}

.task-card {
  border: 1px solid var(--ys-border);
  border-radius: var(--ys-radius);
  padding: 14px 16px;
  transition: all 0.18s ease;
  background: #fff;
}

.task-card:hover {
  border-color: #eec9b6;
  box-shadow: var(--ys-shadow-sm);
}

.task-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.code {
  font-size: 12px;
  color: var(--ys-primary-dark);
  font-weight: 600;
  font-family: 'SFMono-Regular', Consolas, monospace;
}

.addr {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  font-size: 15px;
  font-weight: 600;
  line-height: 1.5;
  margin-bottom: 8px;
}

.addr .el-icon {
  color: var(--ys-primary);
  margin-top: 4px;
  flex-shrink: 0;
}

.task-info {
  font-size: 13px;
  color: var(--ys-text-2);
}

.dot-line {
  margin: 0 6px;
  color: var(--ys-text-3);
}

.remark {
  margin-top: 8px;
  font-size: 12.5px;
  color: #a8761a;
  background: #fdf3dd;
  border-radius: 8px;
  padding: 6px 10px;
}

.task-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px dashed var(--ys-border);
}

.order-no {
  font-size: 11.5px;
  color: var(--ys-text-3);
  font-family: 'SFMono-Regular', Consolas, monospace;
}

.done-card {
  border: 1px solid var(--ys-border);
  border-radius: var(--ys-radius);
  padding: 14px 16px;
  background: #fbfdfb;
}

.done-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 6px;
}

.done-addr {
  font-size: 13.5px;
  font-weight: 600;
  line-height: 1.5;
}

.done-badge {
  flex-shrink: 0;
  padding: 1px 9px;
  border-radius: 999px;
  background: var(--ys-accent-soft);
  color: var(--ys-accent);
  font-size: 11.5px;
  font-weight: 600;
}

.done-foot {
  margin-top: 8px;
  font-size: 11.5px;
  color: var(--ys-text-3);
  font-family: 'SFMono-Regular', Consolas, monospace;
}

.empty-emoji {
  font-size: 34px;
  margin-bottom: 8px;
  opacity: 0.7;
}

@media (max-width: 1000px) {
  .board {
    grid-template-columns: 1fr;
  }
}
</style>
