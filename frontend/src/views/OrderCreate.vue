<template>
  <div class="ys-page">
    <div class="page-head">
      <div>
        <h2>预约订餐</h2>
        <p>选择长者与套餐，补贴将在结算时自动抵扣</p>
      </div>
    </div>

    <div class="order-layout">
      <!-- 左侧主流程 -->
      <div class="main-flow">
        <!-- 步骤一 -->
        <section class="ys-card step-card">
          <div class="step-head">
            <span class="step-no">1</span>
            <div>
              <h3>选择就餐长者</h3>
              <p>为哪位长者预订这一餐？</p>
            </div>
          </div>

          <div v-if="elders.length" class="elder-list">
            <div
              v-for="e in elders"
              :key="e.id"
              class="elder-card"
              :class="{ active: form.elderId === e.id }"
              @click="form.elderId = e.id"
            >
              <div class="elder-avatar" :class="e.gender === 2 ? 'female' : 'male'">
                {{ e.name?.slice(0, 1) }}
              </div>
              <div class="elder-info">
                <div class="elder-name">{{ e.name }}</div>
                <div class="elder-sub">{{ e.genderName }} · {{ e.age }} 岁 · {{ e.community }}</div>
              </div>
              <div class="elder-subsidy">
                <span class="tag-note" :class="e.subsidyType === 'NONE' ? 'gray' : ''">
                  {{ e.subsidyType === 'NONE' ? '无补贴' : e.subsidyType }}
                </span>
                <small>余额 ¥{{ Number(e.subsidyBalance || 0).toFixed(2) }}</small>
              </div>
            </div>
          </div>
          <div v-else class="empty-block">
            还没有长者档案，请先前往「长者档案」页面建档
          </div>
        </section>

        <!-- 步骤二 -->
        <section class="ys-card step-card">
          <div class="step-head">
            <span class="step-no">2</span>
            <div>
              <h3>选择用餐时间与餐次</h3>
              <p>可预约今天起 7 天内的餐食</p>
            </div>
          </div>

          <div class="date-chips">
            <div
              v-for="d in dateOptions"
              :key="d.value"
              class="date-chip"
              :class="{ active: form.mealDate === d.value }"
              @click="form.mealDate = d.value"
            >
              <strong>{{ d.label }}</strong>
              <small>{{ d.sub }}</small>
            </div>
          </div>

          <div class="meal-chips">
            <div
              v-for="m in MEAL_TYPES"
              :key="m.value"
              class="meal-chip"
              :class="{ active: form.mealType === m.value }"
              @click="changeMeal(m.value)"
            >
              <span class="meal-emoji">{{ m.icon }}</span>
              {{ m.label }}
            </div>
          </div>
        </section>

        <!-- 步骤三 -->
        <section class="ys-card step-card">
          <div class="step-head">
            <span class="step-no">3</span>
            <div>
              <h3>挑选助餐套餐</h3>
              <p>根据长者的饮食禁忌选择更合适的套餐</p>
            </div>
          </div>

          <div v-loading="pkgLoading" class="pkg-grid">
            <div
              v-for="p in packages"
              :key="p.id"
              class="pkg-card"
              :class="{ active: form.packageId === p.id, soldout: p.stock <= 0 }"
              @click="selectPackage(p)"
            >
              <div class="pkg-cover" :style="coverStyle(p)">
                <span class="pkg-emoji">{{ mealEmoji(p) }}</span>
                <span class="pkg-badge">{{ p.suitTag }}</span>
                <span v-if="p.stock <= 0" class="soldout-mask">今日售罄</span>
              </div>
              <div class="pkg-body">
                <h4>{{ p.name }}</h4>
                <p class="desc">{{ p.description }}</p>
                <div class="pkg-meta">
                  <span class="price">¥{{ Number(p.price).toFixed(2) }}</span>
                  <span class="cal">{{ p.calories }} 千卡</span>
                  <span class="stock">余 {{ p.stock }} 份</span>
                </div>
              </div>
            </div>

            <div v-if="!pkgLoading && !packages.length" class="empty-block">
              当前餐次暂无上架套餐
            </div>
          </div>
        </section>
      </div>

      <!-- 右侧结算 -->
      <aside class="summary">
        <div class="ys-card summary-card">
          <h3 class="summary-title">预约结算</h3>

          <div class="sum-row">
            <span>就餐长者</span>
            <strong>{{ selectedElder?.name || '未选择' }}</strong>
          </div>
          <div class="sum-row">
            <span>用餐时间</span>
            <strong>{{ form.mealDate }} {{ mealLabel }}</strong>
          </div>
          <div class="sum-row">
            <span>已选套餐</span>
            <strong>{{ selectedPackage?.name || '未选择' }}</strong>
          </div>

          <div class="divider"></div>

          <div class="sum-row">
            <span>份数</span>
            <el-input-number v-model="form.quantity" :min="1" :max="10" size="small" />
          </div>

          <div class="delivery-pick">
            <div
              v-for="d in DELIVERY_TYPES"
              :key="d.value"
              class="delivery-item"
              :class="{ active: form.deliveryType === d.value }"
              @click="form.deliveryType = d.value"
            >
              <strong>{{ d.label }}</strong>
              <small>{{ d.desc }}</small>
            </div>
          </div>

          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="2"
            maxlength="100"
            show-word-limit
            placeholder="备注：如少放盐、米饭软一点"
            class="remark"
          />

          <div class="divider"></div>

          <div class="sum-row muted">
            <span>菜品金额</span>
            <span>¥{{ subtotal.toFixed(2) }}</span>
          </div>
          <div class="sum-row muted">
            <span>配送费</span>
            <span>¥{{ fee.toFixed(2) }}</span>
          </div>
          <div class="sum-row muted subsidy-row">
            <span>助餐补贴</span>
            <span>-¥{{ subsidy.toFixed(2) }}</span>
          </div>

          <div class="total-row">
            <span>预估实付</span>
            <strong>¥{{ payable.toFixed(2) }}</strong>
          </div>

          <el-button
            type="primary"
            size="large"
            class="submit"
            :loading="submitting"
            :disabled="!canSubmit"
            @click="submit"
          >
            确认预约
          </el-button>

          <p class="tip">
            补贴按每餐上限抵扣，实际金额以提交后的订单为准。
          </p>
        </div>
      </aside>
    </div>

    <!-- 下单成功 -->
    <el-dialog v-model="successVisible" width="420px" :show-close="false" align-center>
      <div class="success-box">
        <div class="success-icon">✓</div>
        <h3>预约成功</h3>
        <p>请凭取餐码到饭堂取餐，或留意配送员上门</p>
        <div class="pickup-code">{{ lastOrder?.pickupCode }}</div>
        <div class="success-meta">
          订单号 {{ lastOrder?.orderNo }} · 实付 ¥{{ lastOrder?.totalAmount }}
        </div>
      </div>
      <template #footer>
        <el-button @click="resetForm">继续订餐</el-button>
        <el-button type="primary" @click="goOrders">查看订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { elderApi, orderApi, packageApi } from '@/api'
import { DELIVERY_TYPES, MEAL_TYPES, MEAL_TYPE_NAME } from '@/constants'

const router = useRouter()

const elders = ref([])
const packages = ref([])
const pkgLoading = ref(false)
const submitting = ref(false)
const successVisible = ref(false)
const lastOrder = ref(null)

const form = reactive({
  elderId: null,
  packageId: null,
  mealDate: dayjs().format('YYYY-MM-DD'),
  mealType: 'LUNCH',
  quantity: 1,
  deliveryType: 'DINE_IN',
  remark: ''
})

const dateOptions = computed(() =>
  Array.from({ length: 7 }, (_, i) => {
    const d = dayjs().add(i, 'day')
    return {
      value: d.format('YYYY-MM-DD'),
      label: i === 0 ? '今天' : i === 1 ? '明天' : d.format('M月D日'),
      sub: d.format('ddd').replace('周', '周')
    }
  })
)

const selectedElder = computed(() => elders.value.find((e) => e.id === form.elderId))
const selectedPackage = computed(() => packages.value.find((p) => p.id === form.packageId))
const mealLabel = computed(() => MEAL_TYPE_NAME[form.mealType] || '')

const subtotal = computed(() =>
  selectedPackage.value ? Number(selectedPackage.value.price) * form.quantity : 0
)

const subsidyCap = computed(() => {
  const t = selectedElder.value?.subsidyType
  if (t === 'A类') return 6
  if (t === 'B类') return 4
  return 0
})

const subsidy = computed(() => {
  const balance = Number(selectedElder.value?.subsidyBalance || 0)
  return Math.min(subsidyCap.value, subtotal.value, balance)
})

const fee = computed(() => (form.deliveryType === 'DELIVERY' ? 2 : 0))

const payable = computed(() => Math.max(subtotal.value + fee.value - subsidy.value, 0))

const canSubmit = computed(
  () => !!form.elderId && !!form.packageId && !!form.mealDate && form.quantity > 0
)

function mealEmoji(p) {
  if (p.mealType === 'BREAKFAST') return '🥣'
  if (p.mealType === 'DINNER') return '🥗'
  return p.suitTag === '软食' ? '🍲' : '🍚'
}

function coverStyle(p) {
  const map = {
    低盐: 'linear-gradient(135deg,#dff0e6,#b9dcc9)',
    软食: 'linear-gradient(135deg,#fdefe2,#f6d6bb)',
    控糖: 'linear-gradient(135deg,#e6eefc,#c3d5f0)',
    普通: 'linear-gradient(135deg,#fdf1e6,#f7d9c1)'
  }
  return { background: map[p.suitTag] || map['普通'] }
}

async function loadElders() {
  const res = await elderApi.page({ page: 1, size: 100 })
  elders.value = res.data.records
  if (elders.value.length && !form.elderId) {
    form.elderId = elders.value[0].id
  }
}

async function loadPackages() {
  pkgLoading.value = true
  try {
    const res = await packageApi.list({ mealType: form.mealType })
    packages.value = res.data
    // 若已选套餐不属于当前餐次则清空
    if (form.packageId && !packages.value.some((p) => p.id === form.packageId)) {
      form.packageId = null
    }
  } finally {
    pkgLoading.value = false
  }
}

function changeMeal(val) {
  form.mealType = val
  form.packageId = null
  loadPackages()
}

function selectPackage(p) {
  if (p.stock <= 0) {
    ElMessage.warning('该套餐今日已售罄')
    return
  }
  form.packageId = p.id
}

async function submit() {
  if (!canSubmit.value) {
    ElMessage.warning('请完整选择长者、日期与套餐')
    return
  }
  submitting.value = true
  try {
    const res = await orderApi.create({ ...form })
    lastOrder.value = res.data
    successVisible.value = true
    loadPackages()
  } catch (e) {
    /* ignore */
  } finally {
    submitting.value = false
  }
}

function resetForm() {
  successVisible.value = false
  form.packageId = null
  form.quantity = 1
  form.remark = ''
}

function goOrders() {
  successVisible.value = false
  router.push('/orders')
}

onMounted(async () => {
  await Promise.all([loadElders(), loadPackages()])
})
</script>

<style scoped>
.order-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 330px;
  gap: 18px;
  align-items: start;
}

.main-flow {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.step-card {
  padding: 22px 24px 24px;
}

.step-head {
  display: flex;
  gap: 12px;
  margin-bottom: 18px;
}

.step-no {
  width: 26px;
  height: 26px;
  border-radius: 9px;
  background: var(--ys-primary);
  color: #fff;
  font-size: 13px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-top: 2px;
}

.step-head h3 {
  margin: 0;
  font-size: 16.5px;
  font-weight: 600;
}

.step-head p {
  margin: 2px 0 0;
  font-size: 13px;
  color: var(--ys-text-3);
}

/* 长者卡片 */
.elder-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.elder-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border: 1.5px solid var(--ys-border);
  border-radius: var(--ys-radius);
  cursor: pointer;
  transition: all 0.18s ease;
  background: #fff;
}

.elder-card:hover {
  border-color: #eec9b6;
  background: #fffaf7;
}

.elder-card.active {
  border-color: var(--ys-primary);
  background: var(--ys-primary-ghost);
  box-shadow: 0 6px 18px rgba(217, 100, 58, 0.12);
}

.elder-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  color: #fff;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.elder-avatar.male {
  background: linear-gradient(135deg, #8fb8d8, #5b8db8);
}
.elder-avatar.female {
  background: linear-gradient(135deg, #f0a882, #d9643a);
}

.elder-info {
  flex: 1;
  min-width: 0;
}

.elder-name {
  font-size: 15px;
  font-weight: 600;
}

.elder-sub {
  font-size: 12.5px;
  color: var(--ys-text-3);
}

.elder-subsidy {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}

.elder-subsidy small {
  font-size: 11.5px;
  color: var(--ys-accent);
}

/* 日期 / 餐次 */
.date-chips {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
  margin-bottom: 14px;
}

.date-chip {
  text-align: center;
  padding: 10px 4px;
  border-radius: var(--ys-radius-sm);
  border: 1.5px solid var(--ys-border);
  cursor: pointer;
  transition: all 0.16s ease;
  background: #fff;
}

.date-chip strong {
  display: block;
  font-size: 13.5px;
}

.date-chip small {
  font-size: 11.5px;
  color: var(--ys-text-3);
}

.date-chip:hover {
  border-color: #eec9b6;
}

.date-chip.active {
  background: var(--ys-primary);
  border-color: var(--ys-primary);
  color: #fff;
}

.date-chip.active small {
  color: rgba(255, 255, 255, 0.82);
}

.meal-chips {
  display: flex;
  gap: 10px;
}

.meal-chip {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  border-radius: var(--ys-radius-sm);
  border: 1.5px solid var(--ys-border);
  cursor: pointer;
  font-size: 14.5px;
  transition: all 0.16s ease;
  background: #fff;
}

.meal-chip:hover {
  border-color: #eec9b6;
}

.meal-chip.active {
  background: var(--ys-primary-ghost);
  border-color: var(--ys-primary);
  color: var(--ys-primary-dark);
  font-weight: 600;
}

.meal-emoji {
  font-size: 18px;
}

/* 套餐卡片 */
.pkg-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 14px;
  min-height: 80px;
}

.pkg-card {
  border: 1.5px solid var(--ys-border);
  border-radius: var(--ys-radius);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.2s ease;
  background: #fff;
}

.pkg-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--ys-shadow);
}

.pkg-card.active {
  border-color: var(--ys-primary);
  box-shadow: 0 8px 22px rgba(217, 100, 58, 0.16);
}

.pkg-card.soldout {
  opacity: 0.6;
  cursor: not-allowed;
}

.pkg-cover {
  position: relative;
  height: 92px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.pkg-emoji {
  font-size: 40px;
  filter: drop-shadow(0 4px 8px rgba(0, 0, 0, 0.12));
}

.pkg-badge {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 1px 9px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.86);
  font-size: 11.5px;
  color: #6b6058;
  font-weight: 600;
}

.soldout-mask {
  position: absolute;
  inset: 0;
  background: rgba(60, 45, 35, 0.45);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  letter-spacing: 2px;
}

.pkg-body {
  padding: 12px 14px 14px;
}

.pkg-body h4 {
  margin: 0 0 4px;
  font-size: 14.5px;
  font-weight: 600;
}

.desc {
  margin: 0 0 10px;
  font-size: 12px;
  color: var(--ys-text-3);
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 38px;
}

.pkg-meta {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.price {
  font-size: 17px;
  font-weight: 700;
  color: var(--ys-primary-dark);
}

.cal,
.stock {
  font-size: 11.5px;
  color: var(--ys-text-3);
}

.stock {
  margin-left: auto;
}

/* 结算面板 */
.summary {
  position: sticky;
  top: 18px;
}

.summary-card {
  padding: 22px;
}

.summary-title {
  margin: 0 0 16px;
  font-size: 16.5px;
  font-weight: 700;
}

.sum-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 13.5px;
  margin-bottom: 10px;
  gap: 10px;
}

.sum-row span {
  color: var(--ys-text-2);
}

.sum-row.muted span:last-child {
  color: var(--ys-text);
}

.subsidy-row span:last-child {
  color: var(--ys-accent);
  font-weight: 600;
}

.divider {
  height: 1px;
  background: var(--ys-border);
  margin: 14px 0;
}

.delivery-pick {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin: 12px 0;
}

.delivery-item {
  padding: 10px 12px;
  border: 1.5px solid var(--ys-border);
  border-radius: var(--ys-radius-sm);
  cursor: pointer;
  transition: all 0.16s ease;
}

.delivery-item strong {
  display: block;
  font-size: 13.5px;
}

.delivery-item small {
  font-size: 11.5px;
  color: var(--ys-text-3);
}

.delivery-item.active {
  border-color: var(--ys-primary);
  background: var(--ys-primary-ghost);
}

.remark {
  margin-top: 4px;
}

.total-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin: 14px 0 16px;
}

.total-row span {
  font-size: 14px;
  color: var(--ys-text-2);
}

.total-row strong {
  font-size: 26px;
  font-weight: 700;
  color: var(--ys-primary-dark);
}

.submit {
  width: 100%;
  height: 46px;
  border-radius: 12px;
  font-size: 15.5px;
  letter-spacing: 2px;
}

.tip {
  margin: 12px 0 0;
  font-size: 11.5px;
  color: var(--ys-text-3);
  line-height: 1.7;
}

/* 成功弹窗 */
.success-box {
  text-align: center;
  padding: 8px 0 4px;
}

.success-icon {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: var(--ys-accent-soft);
  color: var(--ys-accent);
  font-size: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 14px;
}

.success-box h3 {
  margin: 0 0 6px;
  font-size: 19px;
}

.success-box p {
  margin: 0 0 16px;
  font-size: 13px;
  color: var(--ys-text-2);
}

.pickup-code {
  font-size: 34px;
  font-weight: 700;
  letter-spacing: 10px;
  color: var(--ys-primary-dark);
  background: var(--ys-primary-ghost);
  border-radius: var(--ys-radius);
  padding: 10px 0;
  font-family: 'SFMono-Regular', Consolas, monospace;
}

.success-meta {
  margin-top: 12px;
  font-size: 12px;
  color: var(--ys-text-3);
}

@media (max-width: 1080px) {
  .order-layout {
    grid-template-columns: 1fr;
  }
  .summary {
    position: static;
  }
  .date-chips {
    grid-template-columns: repeat(4, 1fr);
  }
}
</style>
