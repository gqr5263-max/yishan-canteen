<template>
  <div class="ys-page">
    <div class="page-head">
      <div>
        <h2>服务评价</h2>
        <p>长者的真实反馈，是饭堂改进菜品和配送服务最重要的依据</p>
      </div>
    </div>

    <div class="ys-card">
      <div class="toolbar">
        <div class="rate-filter">
          <span
            class="rate-chip"
            :class="{ active: filter.score === null }"
            @click="setScore(null)"
          >
            全部
          </span>
          <span
            v-for="s in [5, 4, 3, 2, 1]"
            :key="s"
            class="rate-chip"
            :class="{ active: filter.score === s }"
            @click="setScore(s)"
          >
            {{ s }} 星
          </span>
        </div>
        <div class="toolbar-right">共 {{ total }} 条评价</div>
      </div>

      <div v-loading="loading" class="review-list">
        <div v-for="r in list" :key="r.id" class="review-item">
          <div class="avatar">{{ r.elderName?.slice(0, 1) || '长' }}</div>

          <div class="content">
            <div class="head">
              <div>
                <strong>{{ r.elderName }}</strong>
                <span class="pkg">{{ r.packageName }}</span>
              </div>
              <el-rate :model-value="r.score" disabled size="small" />
            </div>

            <p class="text">{{ r.content || '这位长者没有留下文字评价' }}</p>

            <div class="foot">
              <span>{{ r.orderNo }}</span>
              <span>{{ r.createdAt }}</span>
            </div>

            <div v-if="r.reply" class="reply">
              <strong>饭堂回复</strong>
              {{ r.reply }}
            </div>
          </div>
        </div>

        <div v-if="!loading && !list.length" class="empty-block">
          还没有收到评价，用餐完成后长者的反馈会出现在这里
        </div>
      </div>

      <div class="pager">
        <el-pagination
          v-model:current-page="filter.page"
          v-model:page-size="filter.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          background
          @current-change="load"
          @size-change="reload"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { reviewApi } from '@/api'

const loading = ref(false)
const list = ref([])
const total = ref(0)

const filter = reactive({ page: 1, size: 10, score: null })

async function load() {
  loading.value = true
  try {
    const params = { page: filter.page, size: filter.size }
    if (filter.score) params.score = filter.score
    const res = await reviewApi.page(params)
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function setScore(s) {
  filter.score = s
  reload()
}

function reload() {
  filter.page = 1
  load()
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.rate-filter {
  display: flex;
  gap: 8px;
}

.rate-chip {
  padding: 5px 14px;
  border-radius: 999px;
  border: 1px solid var(--ys-border);
  font-size: 13px;
  color: var(--ys-text-2);
  cursor: pointer;
  transition: all 0.16s ease;
  background: #fff;
}

.rate-chip:hover {
  border-color: #eec9b6;
  color: var(--ys-primary-dark);
}

.rate-chip.active {
  background: var(--ys-primary-ghost);
  border-color: var(--ys-primary);
  color: var(--ys-primary-dark);
  font-weight: 600;
}

.toolbar-right {
  margin-left: auto;
  font-size: 13px;
  color: var(--ys-text-3);
}

.review-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-height: 160px;
}

.review-item {
  display: flex;
  gap: 14px;
  padding: 18px 4px;
  border-bottom: 1px dashed var(--ys-border);
}

.review-item:last-child {
  border-bottom: none;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #f0a882, #d9643a);
  color: #fff;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.content {
  flex: 1;
  min-width: 0;
}

.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 6px;
}

.head strong {
  font-size: 14.5px;
}

.pkg {
  margin-left: 10px;
  font-size: 12px;
  color: var(--ys-text-3);
}

.text {
  margin: 0 0 8px;
  font-size: 14px;
  line-height: 1.75;
  color: var(--ys-text);
}

.foot {
  display: flex;
  gap: 14px;
  font-size: 11.5px;
  color: var(--ys-text-3);
  font-family: 'SFMono-Regular', Consolas, monospace;
}

.reply {
  margin-top: 10px;
  padding: 10px 14px;
  border-radius: var(--ys-radius-sm);
  background: #fdfaf6;
  border-left: 3px solid var(--ys-primary);
  font-size: 13px;
  color: var(--ys-text-2);
  line-height: 1.7;
}

.reply strong {
  color: var(--ys-primary-dark);
  margin-right: 8px;
  font-size: 12.5px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}
</style>
