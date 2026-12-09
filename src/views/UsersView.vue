<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { usersApi } from '../api/index.js'
import { fmtDate } from '../constants.js'
import { getSession } from '../utils/session.js'
const rows=ref([]),total=ref(0),loading=ref(false),dialog=ref(false),saving=ref(false),formRef=ref()
const query=reactive({ page:1,pageSize:10,keyword:'',role:'' })
const form=reactive({username:'',password:'',realName:'',role:'MEMBER'})
const rules={username:[{required:true,message:'请输入用户名',trigger:'blur'},{pattern:/^[a-zA-Z0-9_]{3,30}$/,message:'3-30位字母、数字或下划线',trigger:'blur'}],password:[{required:true,message:'请输入密码',trigger:'blur'},{min:6,max:72,message:'密码长度 6-72',trigger:'blur'}],realName:[{required:true,message:'请输入姓名',trigger:'blur'},{max:50,message:'姓名不超过50字',trigger:'blur'}],role:[{required:true,message:'请选择角色',trigger:'change'}]}
async function load(){loading.value=true;try{const data=await usersApi.list({...query});rows.value=data.records;total.value=data.total}catch(e){ElMessage.error(e.message)}finally{loading.value=false}}
function search(){query.page=1;load()}
function showCreate(){Object.assign(form,{username:'',password:'',realName:'',role:'MEMBER'});dialog.value=true}
async function create(){if(!(await formRef.value.validate().catch(()=>false)))return;saving.value=true;try{await usersApi.create({...form});ElMessage.success('用户创建成功');dialog.value=false;load()}catch(e){ElMessage.error(e.message)}finally{saving.value=false}}
async function changeStatus(row){
  if(row.id===getSession()?.user?.id && row.enabled)return ElMessage.warning('不能停用当前登录账号')
  try{await ElMessageBox.confirm(`确定${row.enabled?'停用':'启用'}用户「${row.realName}」吗？`,'确认操作',{type:'warning'});await usersApi.changeStatus(row.id,!row.enabled);ElMessage.success('状态已更新');load()}
  catch(e){if(e!=='cancel'&&e!=='close')ElMessage.error(e.message)}
}
onMounted(load)
</script>
<template>
<div class="page"><div class="page-head"><div><h1 class="page-title">用户管理</h1><p class="page-subtitle">管理成员账号、角色与账户启用状态（仅管理员可访问）。</p></div><el-button type="primary" :icon="Plus" @click="showCreate">添加用户</el-button></div>
  <div class="panel panel-pad"><div class="filter-title">成员列表 <span>{{total}} 位成员</span></div><div class="filters"><el-input v-model="query.keyword" :prefix-icon="Search" clearable placeholder="按姓名或用户名搜索" @keyup.enter="search" @clear="search"/><el-select v-model="query.role" clearable placeholder="所有角色" @change="search"><el-option label="管理员" value="ADMIN"/><el-option label="普通成员" value="MEMBER"/></el-select><el-button type="primary" @click="search">搜索</el-button></div><el-table v-loading="loading" :data="rows" style="width:100%"><el-table-column label="成员" min-width="190"><template #default="{row}"><div class="person"><div class="initial">{{row.realName?.slice(0,1)}}</div><div><strong>{{row.realName}}</strong><small>@{{row.username}}</small></div></div></template></el-table-column><el-table-column label="角色" width="130"><template #default="{row}"><el-tag :type="row.role==='ADMIN'?'primary':'info'">{{row.role==='ADMIN'?'管理员':'普通成员'}}</el-tag></template></el-table-column><el-table-column label="状态" width="120"><template #default="{row}"><el-tag :type="row.enabled?'success':'danger'">{{row.enabled?'正常':'已停用'}}</el-tag></template></el-table-column><el-table-column label="创建时间" min-width="150"><template #default="{row}">{{fmtDate(row.createdAt)}}</template></el-table-column><el-table-column label="操作" width="120" fixed="right"><template #default="{row}"><el-button :type="row.enabled?'danger':'primary'" text @click="changeStatus(row)">{{row.enabled?'停用账号':'启用账号'}}</el-button></template></el-table-column></el-table><div class="pagination"><el-pagination v-model:current-page="query.page" v-model:page-size="query.pageSize" background layout="total,prev,pager,next" :total="total" @current-change="load"/></div></div>
  <el-dialog v-model="dialog" title="添加团队成员" width="min(480px,94vw)"><el-form ref="formRef" :rules="rules" :model="form" label-position="top"><el-form-item label="用户名" prop="username"><el-input v-model="form.username" maxlength="30" autocomplete="off"/></el-form-item><el-form-item label="初始密码" prop="password"><el-input v-model="form.password" type="password" show-password autocomplete="new-password"/></el-form-item><el-form-item label="姓名" prop="realName"><el-input v-model="form.realName" maxlength="50"/></el-form-item><el-form-item label="角色" prop="role"><el-radio-group v-model="form.role"><el-radio value="MEMBER">普通成员</el-radio><el-radio value="ADMIN">管理员</el-radio></el-radio-group></el-form-item></el-form><template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" :loading="saving" @click="create">创建成员</el-button></template></el-dialog>
</div>
</template>
<style scoped>
.filter-title{display:flex;justify-content:space-between;font-weight:700;margin-bottom:20px}.filter-title span{font-weight:400;color:#a0aaba;font-size:12px}.filters{display:flex;gap:10px;margin-bottom:22px}.filters .el-input{max-width:260px}.filters .el-select{width:150px}.person{display:flex;gap:12px;align-items:center}.initial{width:36px;height:36px;background:#edf1ff;color:#6675d5;border-radius:10px;display:grid;place-items:center;font-weight:700}.person strong{display:block;font-size:12px}.person small{display:block;font-size:11px;color:#99a5b6;margin-top:5px}.pagination{margin-top:23px}@media(max-width:600px){.filters{flex-wrap:wrap}.filters .el-input{max-width:none}.filters .el-select{width:100%}}
</style>
