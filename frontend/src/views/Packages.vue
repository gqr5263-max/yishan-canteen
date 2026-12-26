<template>
  <div class="ys-page">
    <div class="page-head">
      <div>
        <h2>助餐套餐</h2>
        <p>{{ isManager ? '维护每日供应的助餐套餐与库存' : '看看今天有哪些可口的饭菜' }}</p>
      </div>
      <el-button v-if="isManager" type="primary" :icon="Plus" @click="openDialog">
        新增套餐
      </el-button>
    </div>

    <div class="ys-card">
      <div class="toolbar">
        <el-radio-group v-model="filter.mealType" @change="load">
          <el-radio-button value="">全部餐次</el-radio-button>
          <el-radio-button v-for="m in MEAL_TYPES" :key="m.value" :value="m.value">
            {{ m.label }}
          </el-radio-button>
        </el-radio-group>

        <el-input
          v-model="filter.keyword"
          placeholder="搜索套餐名称"
          clearable
          style="width: 220px"
          :prefix-icon="Search"
          @keyup.enter="load"
          @clear="load"
        />

        <div class="toolbar-right">共 {{ list.length }} 款套餐</div>
      </div>

      <div v-loading="loading" class="pkg-grid">
        <div v-for="p in list" :key="p.id" class="pkg-card" :class="{ off: p.status === 0 }">
          <div class="cover" :style="coverStyle(p)">
            <span class="emoji">{{ mealEmoji(p) }}</span>
            <span class="suit">{{ p.suitTag }}</span>
            <span v-if="p.status === 0" class="off-mask">已下架</span>
          </div>

          <div class="body">
            <div class="title-row">
              <h4>{{ p.name }}</h4>
              <span class="price">¥{{ Number(p.price).toFixed(2) }}</span>
            </div>
            <p class="desc">{{ p.description }}</p>

            <div class="meta">
              <span class="tag-note gray">{{ mealName(p.mealType) }}</span>
              <span class="cal">{{ p.calories }} 千卡</span>
              <span class="stock">余 {{ p.stock }} 份</span>
            </div>

            <div v-if="isManager" class="actions">
              <el-switch
                :model-value="p.status === 1"
                active-text="上架"
                inactive-text="下架"
                inline-prompt
                @change="(v) => toggle(p, v)"
              />
              <span class="update-tip">{{ p.createdAt?.slice(0, 10) }} 创建</span>
            </div>
          </div>
        </div>

        <div v-if="!loading && !list.length" class="empty-block">
          暂无套餐数据{{ isManager ? '，点击右上角新增' : '' }}
        </div>
      </div>
    </div>

    <!-- 新增套餐 -->
    <el-dialog v-model="dialogVisible" title="新增助餐套餐" width="620px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
        <div class="form-grid">
          <el-form-item label="套餐名称" prop="name" class="span-2">
            <el-input v-model="form.name" placeholder="如：低盐控压套餐" />
          </el-form-item>

          <el-form-item label="餐次" prop="mealType">
            <el-select v-model="form.mealType" style="width: 100%">
              <el-option v-for="m in MEAL_TYPES" :key="m.value" :label="m.label" :value="m.value" />
            </el-select>
          </el-form-item>

          <el-form-item label="价格" prop="price">
            <el-input-number
              v-model="form.price"
              :min="0.01"
              :max="999"
              :precision="2"
              :step="1"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="适宜人群" prop="suitTag">
            <el-select v-model="form.suitTag" style="width: 100%">
              <el-option v-for="t in SUIT_TAGS" :key="t" :label="t" :value="t" />
            </el-select>
          </el-form-item>

          <el-form-item label="热量(千卡)">
            <el-input-number v-model="form.calories" :min="0" :max="5000" :step="10" style="width: 100%" />
          </el-form-item>

          <el-form-item label="每日份数" prop="stock">
            <el-input-number v-model="form.stock" :min="0" :max="9999" :step="10" style="width: 100%" />
          </el-form-item>

          <el-form-item label="套餐说明" class="span-2">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="2"
              maxlength="120"
              show-word-limit
              placeholder="如：少盐香菇滑鸡、凉拌菜心、小米粥"
            />
          </el-form-item>
        </div>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { packageApi } from '@/api'
import { MEAL_TYPES, MEAL_TYPE_NAME, SUIT_TAGS } from '@/constants'
import { useUserStore } from '@/store/user'

const store = useUserStore()
const isManager = computed(() => ['ADMIN', 'STAFF'].includes(store.role))

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const filter = reactive({ mealType: '', keyword: '' })

const dialogVisible = ref(false)
const formRef = ref()
const emptyForm = () => ({
  name: '',
  mealType: 'LUNCH',
  price: 18,
  description: '',
  calories: 500,
  suitTag: '普通',
  stock: 80
})
const form = reactive(emptyForm())

const rules = {
  name: [{ required: true, message: '请输入套餐名称', trigger: 'blur' }],
  mealType: [{ required: true, message: '请选择餐次', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'change' }],
  suitTag: [{ required: true, message: '请选择适宜人群', trigger: 'change' }],
  stock: [{ required: true, message: '请输入供应份数', trigger: 'change' }]
}

const mealName = (v) => MEAL_TYPE_NAME[v] || v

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

async function load() {
  loading.value = true
  try {
    const params = {}
    if (filter.mealType) params.mealType = filter.mealType
    if (filter.keyword) params.keyword = filter.keyword
    const res = await packageApi.list(params)
    list.value = res.data
  } finally {
    loading.value = false
  }
}

function openDialog() {
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate().catch(() => Promise.reject())
  saving.value = true
  try {
    await packageApi.create({ ...form })
    ElMessage.success('套餐已创建')
    dialogVisible.value = false
    load()
  } catch (e) {
    /* ignore */
  } finally {
    saving.value = false
  }
}

async function toggle(pkg, enabled) {
  await packageApi.changeStatus(pkg.id, enabled ? 1 : 0)
  ElMessage.success(enabled ? '已上架' : '已下架')
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
  flex-wrap: wrap;
}

.toolbar-right {
  margin-left: auto;
  font-size: 13px;
  color: var(--ys-text-3);
}

.pkg-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 16px;
  min-height: 120px;
}

.pkg-card {
  border: 1px solid var(--ys-border);
  border-radius: var(--ys-radius);
  overflow: hidden;
  background: #fff;
  transition: all 0.2s ease;
}

.pkg-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--ys-shadow);
}

.pkg-card.off {
  opacity: 0.72;
}

.cover {
  position: relative;
  height: 104px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.emoji {
  font-size: 44px;
  filter: drop-shadow(0 4px 8px rgba(0, 0, 0, 0.12));
}

.suit {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 1px 9px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.88);
  font-size: 11.5px;
  font-weight: 600;
  color: #6b6058;
}

.off-mask {
  position: absolute;
  inset: 0;
  background: rgba(60, 45, 35, 0.45);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  letter-spacing: 3px;
  font-size: 13px;
}

.body {
  padding: 14px 16px 16px;
}

.title-row {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
}

.title-row h4 {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
}

.price {
  font-size: 17px;
  font-weight: 700;
  color: var(--ys-primary-dark);
}

.desc {
  margin: 6px 0 10px;
  font-size: 12.5px;
  color: var(--ys-text-3);
  line-height: 1.6;
  min-height: 40px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 11.5px;
  color: var(--ys-text-3);
}

.stock {
  margin-left: auto;
}

.actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
  padding-top: 10px;
  border-top: 1px dashed var(--ys-border);
}

.update-tip {
  font-size: 11.5px;
  color: var(--ys-text-3);
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 18px;
}

.span-2 {
  grid-column: span 2;
}

@media (max-width: 680px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
  .span-2 {
    grid-column: span 1;
  }
}
</style>
