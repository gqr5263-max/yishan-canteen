<template>
  <div class="ys-page">
    <div class="page-head">
      <div>
        <h2>长者档案</h2>
        <p>维护社区长者的基本信息、饮食禁忌与助餐补贴资格</p>
      </div>
      <el-button v-if="canEdit" type="primary" :icon="Plus" @click="openDialog()">
        新增长者
      </el-button>
    </div>

    <div class="ys-card">
      <div class="toolbar">
        <el-input
          v-model="query.keyword"
          placeholder="搜索姓名 / 社区 / 电话"
          clearable
          style="width: 260px"
          :prefix-icon="Search"
          @keyup.enter="reload"
          @clear="reload"
        />
        <el-input
          v-model="query.community"
          placeholder="所属社区"
          clearable
          style="width: 180px"
          @keyup.enter="reload"
          @clear="reload"
        />
        <el-button type="primary" plain @click="reload">查询</el-button>
        <div class="toolbar-right">
          共 {{ total }} 位在册长者
        </div>
      </div>

      <el-table v-loading="loading" :data="list" style="width: 100%">
        <el-table-column label="长者" min-width="150">
          <template #default="{ row }">
            <div class="person">
              <div class="avatar-sm" :class="row.gender === 2 ? 'female' : 'male'">
                {{ row.name?.slice(0, 1) }}
              </div>
              <div>
                <div class="name">{{ row.name }}</div>
                <div class="sub">{{ row.genderName }} · {{ row.age }} 岁</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="idCardMasked" label="身份证号" min-width="180" />

        <el-table-column prop="community" label="所属社区" min-width="120" />

        <el-table-column label="联系电话" min-width="130">
          <template #default="{ row }">
            <span class="mono">{{ row.phone || '—' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="饮食标签" width="110">
          <template #default="{ row }">
            <span class="tag-note" :class="row.healthTag === '普通' ? 'gray' : 'soft'">
              {{ row.healthTag }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="助餐补贴" min-width="150">
          <template #default="{ row }">
            <div class="subsidy">
              <span class="tag-note" :class="row.subsidyType === 'NONE' ? 'gray' : ''">
                {{ row.subsidyType === 'NONE' ? '无补贴' : row.subsidyType }}
              </span>
              <span class="balance">¥ {{ Number(row.subsidyBalance || 0).toFixed(2) }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="address" label="送餐地址" min-width="200" show-overflow-tooltip />

        <el-table-column v-if="canEdit" label="操作" width="90" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
          </template>
        </el-table-column>

        <template #empty>
          <div class="empty-block">暂无长者档案，点击右上角「新增长者」开始建档</div>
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

    <!-- 新增 / 编辑 -->
    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑长者档案' : '新增长者档案'"
      width="720px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <div class="form-grid">
          <el-form-item label="姓名" prop="name">
            <el-input v-model="form.name" placeholder="请输入长者姓名" />
          </el-form-item>

          <el-form-item label="性别" prop="gender">
            <el-radio-group v-model="form.gender">
              <el-radio-button :value="1">男</el-radio-button>
              <el-radio-button :value="2">女</el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="出生日期" prop="birthDate">
            <el-date-picker
              v-model="form.birthDate"
              type="date"
              placeholder="选择日期"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>

          <el-form-item label="联系电话" prop="phone">
            <el-input v-model="form.phone" placeholder="长者本人手机号" />
          </el-form-item>

          <el-form-item label="身份证号" prop="idCard" class="span-2">
            <el-input
              v-model="form.idCard"
              :placeholder="form.id ? '留空表示不修改原身份证号' : '请输入 18 位身份证号'"
            />
          </el-form-item>

          <el-form-item label="所属社区" prop="community">
            <el-input v-model="form.community" placeholder="如：幸福里社区" />
          </el-form-item>

          <el-form-item label="饮食标签" prop="healthTag">
            <el-select v-model="form.healthTag" style="width: 100%">
              <el-option v-for="t in HEALTH_TAGS" :key="t" :label="t" :value="t" />
            </el-select>
          </el-form-item>

          <el-form-item label="送餐地址" prop="address" class="span-2">
            <el-input v-model="form.address" placeholder="楼栋、单元、门牌号，务必填写详细" />
          </el-form-item>

          <el-form-item label="补贴类型" prop="subsidyType">
            <el-select v-model="form.subsidyType" style="width: 100%">
              <el-option
                v-for="s in SUBSIDY_TYPES"
                :key="s.value"
                :label="s.label"
                :value="s.value"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="紧急联系人">
            <el-input v-model="form.emergencyContact" placeholder="姓名" />
          </el-form-item>

          <el-form-item label="紧急电话">
            <el-input v-model="form.emergencyPhone" placeholder="联系电话" />
          </el-form-item>
        </div>

        <el-alert
          v-if="form.subsidyType !== 'NONE'"
          type="success"
          :closable="false"
          show-icon
          title="补贴将在下单时自动抵扣，无需长者另行申请"
          style="margin-top: 4px"
        />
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
import { elderApi } from '@/api'
import { HEALTH_TAGS, SUBSIDY_TYPES } from '@/constants'
import { useUserStore } from '@/store/user'

const store = useUserStore()
const canEdit = computed(() => ['ADMIN', 'ELDER', 'FAMILY'].includes(store.role))

const loading = ref(false)
const saving = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ page: 1, size: 10, keyword: '', community: '' })

const dialogVisible = ref(false)
const formRef = ref()
const emptyForm = () => ({
  id: null,
  name: '',
  gender: 1,
  idCard: '',
  birthDate: '',
  phone: '',
  community: '',
  address: '',
  healthTag: '普通',
  subsidyType: 'NONE',
  emergencyContact: '',
  emergencyPhone: ''
})
const form = reactive(emptyForm())

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  birthDate: [{ required: true, message: '请选择出生日期', trigger: 'change' }],
  community: [{ required: true, message: '请填写所属社区', trigger: 'blur' }],
  address: [{ required: true, message: '请填写送餐地址', trigger: 'blur' }],
  idCard: [
    {
      pattern: /^$|^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/,
      message: '身份证号格式不正确',
      trigger: 'blur'
    }
  ]
}

async function load() {
  loading.value = true
  try {
    const res = await elderApi.page(query)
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

function openDialog(row) {
  Object.assign(form, emptyForm())
  if (row) {
    Object.assign(form, {
      id: row.id,
      name: row.name,
      gender: row.gender,
      idCard: '',
      birthDate: row.birthDate,
      phone: row.phone || '',
      community: row.community,
      address: row.address,
      healthTag: row.healthTag,
      subsidyType: row.subsidyType,
      emergencyContact: row.emergencyContact || '',
      emergencyPhone: row.emergencyPhone || ''
    })
  }
  dialogVisible.value = true
}

async function submit() {
  await formRef.value.validate().catch(() => Promise.reject())
  if (!form.id && !form.idCard) {
    ElMessage.warning('新增档案需要填写身份证号')
    return Promise.reject()
  }
  saving.value = true
  try {
    const payload = { ...form }
    delete payload.id
    if (form.id) {
      await elderApi.update(form.id, payload)
      ElMessage.success('档案已更新')
    } else {
      await elderApi.create(payload)
      ElMessage.success('建档成功')
    }
    dialogVisible.value = false
    load()
  } catch (e) {
    /* ignore */
  } finally {
    saving.value = false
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

.toolbar-right {
  margin-left: auto;
  font-size: 13px;
  color: var(--ys-text-3);
}

.person {
  display: flex;
  align-items: center;
  gap: 10px;
}

.avatar-sm {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  flex-shrink: 0;
}

.avatar-sm.male {
  background: linear-gradient(135deg, #8fb8d8, #5b8db8);
}

.avatar-sm.female {
  background: linear-gradient(135deg, #f0a882, #d9643a);
}

.name {
  font-size: 14px;
  font-weight: 600;
}

.sub {
  font-size: 12px;
  color: var(--ys-text-3);
}

.mono {
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 13px;
}

.subsidy {
  display: flex;
  align-items: center;
  gap: 8px;
}

.balance {
  font-size: 13px;
  font-weight: 600;
  color: var(--ys-accent);
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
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
