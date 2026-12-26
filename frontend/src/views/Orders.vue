<template>
  <div class="ys-page">
    <div class="page-head">
      <div>
        <h2>订单管理</h2>
        <p>{{ subtitleText }}</p>
      </div>
      <el-button v-if="canOrder" type="primary" :icon="Plus" @click="$router.push('/order')">
        去订餐
      </el-button>
    </div>

    <div class="ys-card">
      <div class="toolbar">
        <el-select
          v-model="query.status"
          placeholder="全部状态"
          clearable
          style="width: 140px"
          @change="reload"
        >
          <el-option
            v-for="(v, k) in ORDER_STATUS"
            :key="k"
            :label="v.label"
            :value="k"
          />
        </el-select>

        <el-date-picker
          v-model="query.mealDate"
          type="date"
          placeholder="用餐日期"
          value-format="YYYY-MM-DD"
          clearable
          style="width: 160px"
          @change="reload"
        />

        <el-input
          v-model="query.keyword"
          placeholder="订单号 / 长者姓名"
          clearable
          style="width: 220px"
          :prefix-icon="Search"
          @keyup.enter="reload"
          @clear="reload"
        />

        <el-button type="primary" plain @click="reload">查询</el-button>
      </div>

      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" min-width="180">
          <template #default="{ row }">
            <span class="mono">{{ row.orderNo }}</span>
          </template>
        </el-table-column>

        <el-table-column label="长者" min-width="110">
          <template #default="{ row }">
            <strong>{{ row.elderName }}</strong>
            <div class="sub">{{ row.elderCommunity }}</div>
          </template>
        </el-table-column>

        <el-table-column label="套餐" min-width="170">
          <template #default="{ row }">
            <div>{{ row.packageName }}</div>
            <div class="sub">{{ row.mealTypeName }} · {{ row.packageSuitTag }}</div>
          </template>
        </el-table-column>

        <el-table-column label="用餐日期" min-width="110">
          <template #default="{ row }">
            {{ row.mealDate }}
          </template>
        </el-table-column>

        <el-table-column label="份数" width="70" align="center">
          <template #default="{ row }">×{{ row.quantity }}</template>
        </el-table-column>

        <el-table-column label="金额" min-width="130">
          <template #default="{ row }">
            <div class="money">¥{{ Number(row.totalAmount).toFixed(2) }}</div>
            <div v-if="Number(row.subsidyAmount) > 0" class="sub subsidy">
              补贴 -¥{{ Number(row.subsidyAmount).toFixed(2) }}
            </div>
          </template>
        </el-table-column>

        <el-table-column label="取餐方式" min-width="120">
          <template #default="{ row }">
            <span class="tag-note" :class="row.deliveryType === 'DELIVERY' ? 'soft' : 'gray'">
              {{ row.deliveryTypeName }}
            </span>
            <div v-if="row.pickupCode" class="sub mono">码 {{ row.pickupCode }}</div>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="ORDER_STATUS[row.status]?.type" effect="light" round>
              {{ row.statusName }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="isStaff && row.status === 'PENDING'"
              link
              type="primary"
              @click="confirmOrder(row)"
            >
              接单
            </el-button>

            <el-button
              v-if="isStaff && row.status === 'ACCEPTED'"
              link
              type="success"
              @click="completeOrder(row)"
            >
              核销
            </el-button>

            <el-button
              v-if="canCancel(row)"
              link
              type="danger"
              @click="cancelOrder(row)"
            >
              取消
            </el-button>

            <el-button
              v-if="row.reviewable"
              link
              type="warning"
              @click="openReview(row)"
            >
              评价
            </el-button>

            <span
              v-if="!hasAction(row)"
              class="sub"
            >—</span>
          </template>
        </el-table-column>

        <template #empty>
          <div class="empty-block">暂无订单记录</div>
        </template>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          background
          @current-change="load"
          @size-change="reload"
        />
      </div>
    </div>

    <!-- 评价弹窗 -->
    <el-dialog v-model="reviewVisible" title="用餐评价" width="440px">
      <div class="review-box">
        <p class="review-order">订单号 {{ reviewTarget?.orderNo }} · {{ reviewTarget?.packageName }}</p>
        <el-rate v-model="reviewForm.score" :texts="['很不满意', '不满意', '一般', '满意', '非常满意']" show-text size="large" />
        <el-input
          v-model="reviewForm.content"
          type="textarea"
          :rows="4"
          maxlength="200"
          show-word-limit
          placeholder="说说这一餐的味道、份量和配送体验吧"
          style="margin-top: 16px"
        />
      </div>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" :loading="reviewing" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { deliveryApi, orderApi, reviewApi } from '@/api'
import { ORDER_STATUS } from '@/constants'
import { useUserStore } from '@/store/user'

const store = useUserStore()
const loading = ref(false)
const list = ref([])
const total = ref(0)

const query = reactive({
  page: 1,
  size: 10,
  status: '',
  mealDate: '',
  keyword: ''
})

const isStaff = computed(() => ['ADMIN', 'STAFF'].includes(store.role))
const canOrder = computed(() => ['ADMIN', 'STAFF', 'ELDER', 'FAMILY'].includes(store.role))

const subtitleText = computed(() => {
  if (store.role === 'COURIER') return '以下是分配给你的配送订单'
  if (store.isElderSide) return '这里可以查看并管理你名下的助餐订单'
  return '查看全部预约订单，处理接单与核销'
})

function canCancel(row) {
  if (!['PENDING', 'ACCEPTED'].includes(row.status)) return false
  return isStaff.value || store.isElderSide
}

function hasAction(row) {
  return (
    (isStaff.value && ['PENDING', 'ACCEPTED'].includes(row.status)) ||
    canCancel(row) ||
    row.reviewable
  )
}

async function load() {
  loading.value = true
  try {
    const params = { ...query }
    if (!params.status) delete params.status
    if (!params.mealDate) delete params.mealDate
    if (!params.keyword) delete params.keyword
    const res = await orderApi.page(params)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function reload() {
  query.page = 1
  load()
}

async function confirmOrder(row) {
  await orderApi.confirm(row.id)
  ElMessage.success('已接单')
  load()
}

async function completeOrder(row) {
  await ElMessageBox.confirm(
    `确认已向「${row.elderName}」完成这一单的核销吗？`,
    '核销确认',
    { confirmButtonText: '确认核销', cancelButtonText: '取消', type: 'info' }
  ).catch(() => Promise.reject())
  await deliveryApi.complete(row.id, '饭堂核销')
  ElMessage.success('核销成功')
  load()
}

async function cancelOrder(row) {
  await ElMessageBox.confirm(
    `取消后补贴将自动退回长者账户，确定取消订单 ${row.orderNo} 吗？`,
    '取消订单',
    { confirmButtonText: '确定取消', cancelButtonText: '再想想', type: 'warning' }
  ).catch(() => Promise.reject())
  await orderApi.cancel(row.id)
  ElMessage.success('订单已取消')
  load()
}

/* 评价 */
const reviewVisible = ref(false)
const reviewing = ref(false)
const reviewTarget = ref(null)
const reviewForm = reactive({ orderId: null, score: 5, content: '' })

function openReview(row) {
  reviewTarget.value = row
  reviewForm.orderId = row.id
  reviewForm.score = 5
  reviewForm.content = ''
  reviewVisible.value = true
}

async function submitReview() {
  reviewing.value = true
  try {
    await reviewApi.create({ ...reviewForm })
    ElMessage.success('感谢您的反馈')
    reviewVisible.value = false
    load()
  } catch (e) {
    /* ignore */
  } finally {
    reviewing.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.mono {
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 12.5px;
}

.sub {
  font-size: 12px;
  color: var(--ys-text-3);
}

.subsidy {
  color: var(--ys-accent);
}

.money {
  font-size: 14.5px;
  font-weight: 600;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.review-box {
  padding: 4px 2px;
}

.review-order {
  margin: 0 0 16px;
  font-size: 13px;
  color: var(--ys-text-2);
}
</style>
