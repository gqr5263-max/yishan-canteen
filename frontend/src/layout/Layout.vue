<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="brand">
        <div class="logo">颐</div>
        <div class="brand-text">
          <h1>颐膳</h1>
          <span>社区长者饭堂</span>
        </div>
      </div>

      <nav class="menu">
        <router-link
          v-for="item in visibleMenus"
          :key="item.path"
          :to="item.path"
          class="menu-item"
          active-class="active"
        >
          <el-icon class="menu-icon"><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </router-link>
      </nav>

      <div class="sidebar-foot">
        <div class="slogan">爱心助餐 · 温暖到家</div>
        <div class="slogan-sub">长者助餐服务 · 公益惠民</div>
      </div>
    </aside>

    <div class="main">
      <header class="topbar">
        <div class="crumb">
          <span class="dot"></span>
          <h2>{{ currentTitle }}</h2>
        </div>

        <div class="user-area">
          <el-dropdown trigger="click" @command="onCommand">
            <div class="user-chip">
              <div class="avatar">{{ initial }}</div>
              <div class="meta">
                <strong>{{ store.realName }}</strong>
                <small>{{ store.roleName }}</small>
              </div>
              <el-icon class="arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="refresh">
                  <el-icon><Refresh /></el-icon>刷新当前页
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <main class="content">
        <router-view v-slot="{ Component }">
          <transition name="page" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { menus } from '@/router'
import { useUserStore } from '@/store/user'
import {ArrowDown, Refresh, SwitchButton} from "@element-plus/icons-vue";

const store = useUserStore()
const route = useRoute()
const router = useRouter()

const visibleMenus = computed(() => menus.filter((m) => m.roles.includes(store.role)))
const currentTitle = computed(() => route.meta.title || '颐膳')
const initial = computed(() => (store.realName || '颐').slice(0, 1))

function onCommand(cmd) {
  if (cmd === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '退出',
      cancelButtonText: '取消',
      type: 'warning'
    })
      .then(() => {
        store.logout()
        router.replace('/login')
      })
      .catch(() => {})
  }
  if (cmd === 'refresh') {
    router.go(0)
  }
}
</script>

<style scoped>
.layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

/* ------------------------------ 侧边栏 ------------------------------ */
.sidebar {
  width: 236px;
  flex-shrink: 0;
  background: #fff;
  border-right: 1px solid var(--ys-border);
  display: flex;
  flex-direction: column;
  padding: 22px 14px 18px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 8px 20px;
  border-bottom: 1px dashed var(--ys-border);
  margin-bottom: 16px;
}

.logo {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  background: linear-gradient(135deg, #e07a4f, #c9532b);
  color: #fff;
  font-size: 22px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 6px 16px rgba(201, 83, 43, 0.28);
  font-family: 'Songti SC', 'STSong', serif;
}

.brand-text h1 {
  margin: 0;
  font-size: 20px;
  letter-spacing: 3px;
  font-weight: 700;
}

.brand-text span {
  font-size: 12px;
  color: var(--ys-text-3);
  letter-spacing: 1px;
}

.menu {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
  overflow-y: auto;
}

.menu-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 14px;
  border-radius: 12px;
  color: var(--ys-text-2);
  font-size: 14.5px;
  transition: all 0.18s ease;
}

.menu-item:hover {
  background: #fdf6f1;
  color: var(--ys-primary-dark);
}

.menu-item.active {
  background: var(--ys-primary-ghost);
  color: var(--ys-primary-dark);
  font-weight: 600;
}

.menu-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 18px;
  border-radius: 0 3px 3px 0;
  background: var(--ys-primary);
}

.menu-icon {
  font-size: 17px;
}

.sidebar-foot {
  padding: 14px 12px 0;
  border-top: 1px dashed var(--ys-border);
}

.slogan {
  font-size: 12.5px;
  color: var(--ys-primary);
  font-weight: 600;
  letter-spacing: 1px;
}

.slogan-sub {
  font-size: 11.5px;
  color: var(--ys-text-3);
  margin-top: 2px;
}

/* ------------------------------ 右侧主体 ------------------------------ */
.main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.topbar {
  height: 68px;
  flex-shrink: 0;
  background: rgba(255, 255, 255, 0.86);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--ys-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
}

.crumb {
  display: flex;
  align-items: center;
  gap: 10px;
}

.crumb .dot {
  width: 6px;
  height: 18px;
  border-radius: 3px;
  background: linear-gradient(180deg, #e07a4f, #c9532b);
}

.crumb h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 10px 6px 6px;
  border-radius: 999px;
  cursor: pointer;
  transition: background 0.18s ease;
}

.user-chip:hover {
  background: #fdf6f1;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #f0a882, #d9643a);
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
}

.meta {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.meta strong {
  font-size: 14px;
  font-weight: 600;
}

.meta small {
  font-size: 11.5px;
  color: var(--ys-text-3);
}

.arrow {
  font-size: 12px;
  color: var(--ys-text-3);
}

.content {
  flex: 1;
  overflow-y: auto;
  background: var(--ys-bg);
}

@media (max-width: 980px) {
  .sidebar {
    width: 74px;
    padding: 18px 8px;
  }
  .brand-text,
  .menu-item span,
  .sidebar-foot {
    display: none;
  }
  .brand {
    justify-content: center;
    padding: 0 0 16px;
  }
  .menu-item {
    justify-content: center;
    padding: 12px 0;
  }
}
</style>
