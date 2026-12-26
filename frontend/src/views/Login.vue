<template>
  <div class="login-wrap">
    <!-- 左侧品牌区 -->
    <section class="brand-side">
      <div class="glow glow-1"></div>
      <div class="glow glow-2"></div>

      <div class="brand-inner">
        <div class="brand-head">
          <div class="brand-logo">颐</div>
          <div>
            <h1>颐膳</h1>
            <p>社区长者饭堂助餐预约系统</p>
          </div>
        </div>

        <h2 class="slogan">
          让每一顿热饭<br />
          都准时到家
        </h2>
        <p class="slogan-sub">
          为社区长者提供预约订餐、补贴结算、送餐上门的全流程服务，
          让助餐这件小事，做得更省心一点。
        </p>

        <div class="features">
          <div class="feature">
            <span class="f-icon">🍚</span>
            <div>
              <strong>适老套餐</strong>
              <small>低盐 · 软食 · 控糖</small>
            </div>
          </div>
          <div class="feature">
            <span class="f-icon">🎫</span>
            <div>
              <strong>补贴直减</strong>
              <small>下单自动抵扣</small>
            </div>
          </div>
          <div class="feature">
            <span class="f-icon">🛵</span>
            <div>
              <strong>送餐上门</strong>
              <small>全程可追踪</small>
            </div>
          </div>
        </div>
      </div>

      <div class="brand-foot">公益助餐 · 温暖社区 · 民政惠民项目</div>
    </section>

    <!-- 右侧表单区 -->
    <section class="form-side">
      <div class="form-card fade-up">
        <div class="form-head">
          <h3>{{ mode === 'login' ? '欢迎回来' : '创建账号' }}</h3>
          <p>{{ mode === 'login' ? '请使用账号登录助餐服务平台' : '注册后即可为家中长者预约用餐' }}</p>
        </div>

        <el-tabs v-model="mode" class="mode-tabs" stretch>
          <el-tab-pane label="登录" name="login" />
          <el-tab-pane label="注册" name="register" />
        </el-tabs>

        <!-- 登录 -->
        <el-form
          v-if="mode === 'login'"
          ref="loginRef"
          :model="loginForm"
          :rules="loginRules"
          label-position="top"
          size="large"
          @keyup.enter="handleLogin"
        >
          <el-form-item label="账号" prop="username">
            <el-input v-model="loginForm.username" placeholder="请输入登录账号" clearable>
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入登录密码"
              show-password
            >
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>

          <el-button
            type="primary"
            class="submit-btn"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>

          <div class="demo-block">
            <div class="demo-title">演示账号（点击快速填充，密码均为 123456）</div>
            <div class="demo-chips">
              <span
                v-for="d in demoAccounts"
                :key="d.username"
                class="chip"
                @click="fillDemo(d.username)"
              >
                {{ d.label }}
              </span>
            </div>
          </div>
        </el-form>

        <!-- 注册 -->
        <el-form
          v-else
          ref="regRef"
          :model="regForm"
          :rules="regRules"
          label-position="top"
          size="large"
        >
          <el-form-item label="账号" prop="username">
            <el-input v-model="regForm.username" placeholder="字母开头，4-20 位" clearable />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="regForm.password" type="password" placeholder="6-20 位，含字母和数字" show-password />
          </el-form-item>
          <el-form-item label="真实姓名" prop="realName">
            <el-input v-model="regForm.realName" placeholder="请输入真实姓名" clearable />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="regForm.phone" placeholder="用于接收取餐通知" clearable />
          </el-form-item>
          <el-form-item label="身份" prop="role">
            <el-radio-group v-model="regForm.role" class="role-group">
              <el-radio-button value="ELDER">长者本人</el-radio-button>
              <el-radio-button value="FAMILY">长者家属</el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-button type="primary" class="submit-btn" :loading="loading" @click="handleRegister">
            注 册
          </el-button>
        </el-form>

        <p class="agree">
          登录即表示同意《助餐服务协议》与《隐私保护说明》，我们仅收集履约所必需的信息。
        </p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '@/api'
import { useUserStore } from '@/store/user'
import { homePathOf } from '@/router'

const router = useRouter()
const route = useRoute()
const store = useUserStore()

const mode = ref('login')
const loading = ref(false)
const loginRef = ref()
const regRef = ref()

const demoAccounts = [
  { username: 'admin', label: '管理员' },
  { username: 'staff01', label: '饭堂员工' },
  { username: 'courier01', label: '配送员' },
  { username: 'elder01', label: '长者本人' },
  { username: 'family01', label: '长者家属' }
]

const loginForm = reactive({ username: '', password: '' })
const loginRules = {
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入登录密码', trigger: 'blur' }]
}

const regForm = reactive({
  username: '',
  password: '',
  realName: '',
  phone: '',
  role: 'FAMILY'
})

const regRules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    {
      pattern: /^[a-zA-Z][a-zA-Z0-9_]{3,19}$/,
      message: '字母开头，4-20 位字母、数字或下划线',
      trigger: 'blur'
    }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    {
      pattern: /^(?=.*[A-Za-z])(?=.*\d)[\s\S]{6,20}$/,
      message: '6-20 位，需同时包含字母和数字',
      trigger: 'blur'
    }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  role: [{ required: true, message: '请选择身份', trigger: 'change' }]
}

function fillDemo(username) {
  loginForm.username = username
  loginForm.password = '123456'
}

async function handleLogin() {
  await loginRef.value.validate().catch(() => Promise.reject())
  loading.value = true
  try {
    const data = await store.login(loginForm)
    ElMessage.success(`欢迎回来，${data.user.realName}`)
    const redirect = route.query.redirect
    router.replace(redirect && redirect !== '/' ? redirect : homePathOf(data.user.role))
  } catch (e) {
    /* 错误提示已由拦截器统一处理 */
  } finally {
    loading.value = false
  }
}

async function handleRegister() {
  await regRef.value.validate().catch(() => Promise.reject())
  loading.value = true
  try {
    await authApi.register(regForm)
    ElMessage.success('注册成功，请使用新账号登录')
    mode.value = 'login'
    loginForm.username = regForm.username
    loginForm.password = ''
  } catch (e) {
    /* ignore */
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrap {
  display: flex;
  height: 100vh;
  background: #fdf9f5;
}

/* 左侧 */
.brand-side {
  position: relative;
  flex: 1.15;
  background: linear-gradient(150deg, #b8462a 0%, #d9643a 45%, #e8895c 100%);
  color: #fff;
  padding: 52px 60px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  overflow: hidden;
}

.glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.5;
}
.glow-1 {
  width: 380px;
  height: 380px;
  background: #ffb98a;
  top: -110px;
  right: -90px;
}
.glow-2 {
  width: 300px;
  height: 300px;
  background: #8d3018;
  bottom: -90px;
  left: -60px;
  opacity: 0.35;
}

.brand-inner {
  position: relative;
  z-index: 1;
}

.brand-head {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 60px;
}

.brand-logo {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.18);
  border: 1px solid rgba(255, 255, 255, 0.32);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  font-weight: 700;
  font-family: 'Songti SC', 'STSong', serif;
}

.brand-head h1 {
  margin: 0;
  font-size: 22px;
  letter-spacing: 5px;
}

.brand-head p {
  margin: 2px 0 0;
  font-size: 12.5px;
  opacity: 0.82;
  letter-spacing: 1.5px;
}

.slogan {
  font-size: 46px;
  line-height: 1.32;
  margin: 0 0 20px;
  font-weight: 700;
  letter-spacing: 2px;
  font-family: 'Songti SC', 'STSong', serif;
}

.slogan-sub {
  font-size: 15px;
  line-height: 2;
  opacity: 0.86;
  max-width: 460px;
  margin: 0 0 52px;
}

.features {
  display: flex;
  gap: 14px;
  flex-wrap: wrap;
}

.feature {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 18px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.14);
  border: 1px solid rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(6px);
}

.feature strong {
  display: block;
  font-size: 14px;
}

.feature small {
  font-size: 11.5px;
  opacity: 0.8;
}

.f-icon {
  font-size: 22px;
}

.brand-foot {
  position: relative;
  z-index: 1;
  font-size: 12px;
  letter-spacing: 2px;
  opacity: 0.6;
}

/* 右侧 */
.form-side {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #fdf9f5;
}

.form-card {
  width: 100%;
  max-width: 420px;
}

.form-head h3 {
  margin: 0 0 6px;
  font-size: 26px;
  font-weight: 700;
}

.form-head p {
  margin: 0 0 22px;
  color: var(--ys-text-2);
  font-size: 14px;
}

.mode-tabs {
  margin-bottom: 6px;
}

.mode-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background: var(--ys-border);
}

.submit-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  letter-spacing: 4px;
  margin-top: 6px;
  border-radius: 12px;
  box-shadow: 0 8px 20px rgba(217, 100, 58, 0.26);
}

.demo-block {
  margin-top: 26px;
  padding: 14px 16px;
  border-radius: 14px;
  background: #fff8f3;
  border: 1px dashed #f0d5c6;
}

.demo-title {
  font-size: 12.5px;
  color: var(--ys-text-2);
  margin-bottom: 10px;
}

.demo-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.chip {
  padding: 4px 12px;
  border-radius: 999px;
  background: #fff;
  border: 1px solid #f0d5c6;
  font-size: 12.5px;
  color: var(--ys-primary-dark);
  cursor: pointer;
  transition: all 0.16s ease;
}

.chip:hover {
  background: var(--ys-primary);
  color: #fff;
  border-color: var(--ys-primary);
}

.role-group {
  width: 100%;
  display: flex;
}

.role-group :deep(.el-radio-button) {
  flex: 1;
}

.role-group :deep(.el-radio-button__inner) {
  width: 100%;
}

.agree {
  margin-top: 22px;
  font-size: 11.5px;
  line-height: 1.8;
  color: var(--ys-text-3);
  text-align: center;
}

@media (max-width: 900px) {
  .brand-side {
    display: none;
  }
}
</style>
