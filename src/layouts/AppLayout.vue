<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { House, Tickets, User, CollectionTag, SwitchButton, Menu, ArrowDown } from '@element-plus/icons-vue'
import { clearSession, getSession } from '../utils/session.js'
import { isMock } from '../api/index.js'
const route = useRoute(), router = useRouter(), mobileOpen = ref(false)
const user = computed(() => getSession()?.user || {})
const admin = computed(() => user.value.role === 'ADMIN')
const nav = computed(() => [
  { path: '/dashboard', label: '工作台', icon: House },
  { path: '/tickets', label: '工单中心', icon: Tickets },
  ...(admin.value ? [{ path: '/users', label: '用户管理', icon: User }, { path: '/categories', label: '分类管理', icon: CollectionTag }] : [])
])
function logout() { clearSession(); router.replace('/login') }
function go(path) { mobileOpen.value = false; router.push(path) }
</script>
<template>
  <div class="shell">
    <aside class="sidebar">
      <div class="logo"><span class="logo-mark">F</span><div><strong>FlowDesk</strong><small>TEAM WORKSPACE</small></div></div>
      <div class="nav-caption">工作空间</div>
      <nav class="side-nav">
        <router-link v-for="item in nav" :key="item.path" :to="item.path" class="nav-link" :class="{ active: route.path === item.path }">
          <el-icon :size="19"><component :is="item.icon" /></el-icon><span>{{ item.label }}</span>
        </router-link>
      </nav>
      <div class="sidebar-bottom"><div class="help-box"><div class="help-decoration">✦</div><strong>持续追踪每一个问题</strong><p>从提交到解决，让协作清晰有序。</p></div>
        <div class="sidebar-profile"><div class="avatar">{{ user.realName?.slice(0, 1) }}</div><div class="profile-text"><strong>{{ user.realName }}</strong><small>{{ admin ? '管理员' : '普通成员' }}</small></div><el-tooltip content="退出登录"><el-button text circle @click="logout"><el-icon><SwitchButton /></el-icon></el-button></el-tooltip></div>
      </div>
    </aside>
    <div class="main-shell">
      <header class="topbar"><div class="topbar-left"><el-button class="mobile-menu" text @click="mobileOpen=true"><el-icon :size="21"><Menu /></el-icon></el-button><span>团队服务中心</span><el-tag v-if="isMock" type="warning" effect="plain" size="small">Mock 演示</el-tag></div>
        <div class="topbar-right"><span class="topbar-date">欢迎回来，{{ user.realName }}</span><div class="avatar small">{{ user.realName?.slice(0, 1) }}</div><el-dropdown trigger="click"><el-icon class="pointer"><ArrowDown /></el-icon><template #dropdown><el-dropdown-menu><el-dropdown-item @click="logout">退出登录</el-dropdown-item></el-dropdown-menu></template></el-dropdown></div></header>
      <main><router-view /></main>
    </div>
    <el-drawer v-model="mobileOpen" title="菜单" direction="ltr" size="240px"><div class="mobile-nav"><el-button v-for="item in nav" :key="item.path" plain style="width:100%;justify-content:flex-start;margin:0 0 10px" @click="go(item.path)">{{ item.label }}</el-button><el-button style="width:100%;margin:18px 0" @click="logout">退出登录</el-button></div></el-drawer>
  </div>
</template>
<style scoped>
.shell{display:flex;min-height:100vh}.sidebar{flex:0 0 242px;width:242px;background:#fff;border-right:1px solid #e9edf6;min-height:100vh;display:flex;flex-direction:column;position:sticky;top:0;height:100vh;padding:28px 15px 22px}.logo{display:flex;align-items:center;gap:12px;padding:0 18px;margin-bottom:51px}.logo-mark{width:38px;height:38px;background:linear-gradient(140deg,#4a61d8,#8292f3);color:#fff;font-size:24px;font-weight:800;display:grid;place-items:center;border-radius:11px;box-shadow:0 6px 15px #536af045}.logo strong{font-size:20px;letter-spacing:-.5px}.logo small{display:block;font-size:9px;color:#a0aabc;letter-spacing:2px;margin-top:3px}.nav-caption{padding:0 20px 13px;color:#b0b6c5;font-size:11px;letter-spacing:1px}.side-nav{display:flex;flex-direction:column;gap:7px}.nav-link{display:flex;align-items:center;gap:15px;padding:14px 18px;border-radius:11px;color:#8290a5;font-size:14px;font-weight:550;transition:background .2s,color .2s}.nav-link:hover{background:#f6f7ff;color:#4a5ccb}.nav-link.active{background:#edf0ff;color:#445bd4;font-weight:700}.sidebar-bottom{margin-top:auto}.help-box{position:relative;background:#eff1ff;padding:20px 16px;border-radius:13px;margin:0 8px 20px;overflow:hidden}.help-box strong{font-size:13px;color:#4958a6}.help-box p{font-size:11px;color:#939dc2;line-height:1.7;margin:9px 0 0}.help-decoration{position:absolute;right:10px;top:2px;color:#cad1fd;font-size:44px}.sidebar-profile{border-top:1px solid #edf0f6;padding:18px 6px 0;display:flex;align-items:center;gap:10px}.avatar{width:38px;height:38px;border-radius:11px;display:grid;place-items:center;background:#dce5ff;color:#4762c8;font-weight:800;font-size:15px;flex-shrink:0}.avatar.small{width:30px;height:30px;font-size:12px}.profile-text{flex:1;min-width:0}.profile-text strong{display:block;font-size:13px}.profile-text small{display:block;font-size:11px;color:#a1aabc;margin-top:4px}.main-shell{flex:1;min-width:0}.topbar{height:69px;display:flex;justify-content:space-between;align-items:center;background:#fff;border-bottom:1px solid #e9eef5;padding:0 32px}.topbar-left,.topbar-right{display:flex;align-items:center;gap:14px}.topbar-left{font-size:13px;font-weight:650;color:#6c7a94}.topbar-date{font-size:12px;color:#96a1b2}.pointer{cursor:pointer}.mobile-menu{display:none}@media(max-width:930px){.sidebar{display:none}.mobile-menu{display:inline-flex}.topbar{padding:0 16px}.topbar-date{display:none}}@media(max-width:550px){.topbar-left{gap:7px}}
</style>
