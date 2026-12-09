<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi, isMock } from '../api/index.js'
import { setSession } from '../utils/session.js'
const router = useRouter(), loading = ref(false), formRef = ref()
const form = reactive({ username: isMock ? 'admin' : '', password: isMock ? '123456' : '' })
const rules = { username: [{required:true,message:'请输入用户名',trigger:'blur'}], password:[{required:true,message:'请输入密码',trigger:'blur'}] }
async function login() {
  if (!(await formRef.value.validate().catch(() => false))) return
  loading.value = true
  try {
    const data = await authApi.login(form)
    setSession({ token: data.token, user: data.user })
    ElMessage.success('登录成功')
    router.replace('/dashboard')
  } catch (e) { ElMessage.error(e.message) } finally { loading.value = false }
}
</script>
<template>
  <div class="login-root">
    <section class="login-brand"><div class="brand-top"><span class="mark">F</span><strong>FlowDesk</strong></div>
      <div class="brand-center"><div class="eyebrow">SIMPLIFY TEAM OPERATIONS</div><h1>让每一项工作<br/>都<span>有迹可循。</span></h1><p>统一管理团队问题与工单，追踪进度、分配任务、沉淀协作过程。</p><div class="brand-cards"><div><b>01</b><span>提交需求</span></div><div><b>02</b><span>协作处理</span></div><div><b>03</b><span>完成闭环</span></div></div></div>
      <div class="brand-foot">FLOWDESK · JAVA WEB PRACTICE</div>
    </section>
    <section class="login-content"><div class="login-box"><div class="mobile-brand">FlowDesk</div><div class="welcome-pill">欢迎使用 FlowDesk</div><h2>登录工作空间</h2><p class="intro">输入账号信息，进入你的团队协作平台。</p>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @submit.prevent="login">
        <el-form-item label="用户名" prop="username"><el-input v-model="form.username" size="large" placeholder="请输入用户名" autocomplete="username" /></el-form-item>
        <el-form-item label="密码" prop="password"><el-input v-model="form.password" size="large" type="password" show-password placeholder="请输入密码" autocomplete="current-password" @keyup.enter="login" /></el-form-item>
        <el-button native-type="submit" type="primary" size="large" class="submit" :loading="loading">登录平台</el-button>
      </el-form>
      <div v-if="isMock" class="demo"><strong>演示账号（仅 Mock）</strong><p><button @click="form.username='admin';form.password='123456'">管理员 admin / 123456</button><button @click="form.username='member';form.password='123456'">成员 member / 123456</button></p><small>切换真实后端模式后，需使用你自己创建的真实账号。</small></div>
      <p class="footer">FlowDesk © 2026 · 前端演示 / 后端自主实现</p>
    </div></section>
  </div>
</template>
<style scoped>
.login-root{display:grid;grid-template-columns:49% 51%;min-height:100vh}.login-brand{background:linear-gradient(145deg,#344cc2 0%,#5369da 62%,#7080dd 100%);color:#fff;padding:43px 58px;display:flex;flex-direction:column;position:relative;overflow:hidden}.login-brand:after{content:'';position:absolute;width:600px;height:600px;border:1px solid #ffffff1a;border-radius:50%;right:-270px;bottom:-240px;box-shadow:0 0 0 90px #ffffff05,0 0 0 185px #ffffff04}.brand-top{display:flex;gap:11px;align-items:center;font-size:22px;letter-spacing:-1px}.mark{display:grid;place-items:center;font-size:22px;width:37px;height:37px;background:#ffffff2c;border:1px solid #ffffff5a;border-radius:10px}.brand-center{margin:auto 0;position:relative;z-index:1}.eyebrow{font-size:11px;letter-spacing:3px;color:#c8d1ff}.brand-center h1{font-size:clamp(38px,4.1vw,62px);line-height:1.35;letter-spacing:-2px;margin:23px 0}.brand-center h1 span{color:#cdd7ff}.brand-center p{font-size:15px;color:#d3dbff;line-height:2;max-width:430px}.brand-cards{display:flex;gap:18px;margin-top:62px}.brand-cards>div{background:#ffffff19;border:1px solid #ffffff2b;border-radius:13px;padding:18px;min-width:124px;backdrop-filter:blur(5px)}.brand-cards b{display:block;font-size:22px}.brand-cards span{font-size:12px;color:#d4dcff;margin-top:6px;display:block}.brand-foot{font-size:10px;letter-spacing:2px;color:#afbdff}.login-content{background:#fafbfe;display:flex;align-items:center;justify-content:center;padding:40px 30px}.login-box{width:100%;max-width:420px}.welcome-pill{display:inline-block;color:#586bd3;background:#eaf0ff;padding:8px 13px;border-radius:30px;font-size:12px;font-weight:600;margin-bottom:23px}.login-box h2{font-size:32px;margin:0 0 13px;letter-spacing:-1px}.intro{color:#9da7b8;font-size:13px;margin-bottom:38px}.login-box :deep(.el-form-item){margin-bottom:23px}.login-box :deep(.el-form-item__label){font-weight:650;color:#5a6981}.submit{width:100%;height:46px;margin-top:8px;font-weight:650;box-shadow:0 8px 20px #445ad52b}.demo{background:#f0f3fc;border-radius:13px;padding:17px;margin-top:28px;color:#5d6b83;font-size:12px}.demo p{display:flex;flex-wrap:wrap;gap:10px;margin:12px 0}.demo button{background:#fff;border:1px solid #dfe6f7;border-radius:8px;padding:7px 9px;cursor:pointer;color:#4255ac;font-size:11px}.demo small{color:#96a3b6}.footer{font-size:11px;color:#b2bbca;margin:50px 0 0;text-align:center}.mobile-brand{display:none}@media(max-width:900px){.login-root{grid-template-columns:1fr}.login-brand{display:none}.login-content{min-height:100vh}.mobile-brand{display:block;color:#455aca;font-size:22px;font-weight:800;margin-bottom:46px}}
</style>
