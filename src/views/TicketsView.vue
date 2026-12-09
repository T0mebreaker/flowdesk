<script setup>
import { reactive, ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import { ticketsApi, categoriesApi, usersApi } from '../api/index.js'
import { statusOptions, priorityOptions, getMeta, fmtDate } from '../constants.js'
import { getSession } from '../utils/session.js'
import TicketFormDialog from '../components/TicketFormDialog.vue'
import TicketDetailDrawer from '../components/TicketDetailDrawer.vue'
const loading=ref(false), rows=ref([]), total=ref(0), categories=ref([]), users=ref([]), editor=ref(false), editing=ref(null), drawer=ref(false), ticketId=ref(null)
const query = reactive({ page:1, pageSize:10, keyword:'', status:'', priority:'', categoryId:null, assigneeId:null })
const user = computed(() => getSession()?.user || {})
const canEdit = t => user.value.role==='ADMIN' || t.creatorId===user.value.id
async function load() {
  loading.value=true
  try { const data = await ticketsApi.list({...query}); rows.value=data.records; total.value=data.total }
  catch(e){ ElMessage.error(e.message) } finally{ loading.value=false }
}
async function loadOptions(){
  try{ [categories.value,users.value]=await Promise.all([categoriesApi.list(),usersApi.options()]) }
  catch(e){ ElMessage.error(e.message) }
}
function search(){ query.page=1; load() }
function reset(){ Object.assign(query,{page:1,pageSize:10,keyword:'',status:'',priority:'',categoryId:null,assigneeId:null});load() }
function openCreate(){ editing.value=null;editor.value=true }
function openEdit(ticket){ editing.value={...ticket};editor.value=true }
function openDetail(ticket){ ticketId.value=ticket.id;drawer.value=true }
async function remove(row){
  try {await ElMessageBox.confirm(`确定删除工单 #${row.id}？评论也会一并删除。`,'删除工单',{type:'warning'}); await ticketsApi.remove(row.id);ElMessage.success('删除成功');if(rows.value.length===1 && query.page>1)query.page--;load()}
  catch(e){ if(e!=='cancel'&&e!=='close')ElMessage.error(e.message) }
}
onMounted(()=>{loadOptions();load()})
</script>
<template>
<div class="page">
  <div class="page-head"><div><h1 class="page-title">工单中心</h1><p class="page-subtitle">集中管理需求，分配任务并追踪处理进度。</p></div><el-button type="primary" :icon="Plus" @click="openCreate">新建工单</el-button></div>
  <div class="panel panel-pad"><div class="filter-title"><strong>筛选工单</strong><span>共 {{total}} 条记录</span></div><div class="filters"><el-input v-model="query.keyword" :prefix-icon="Search" placeholder="搜索标题或问题描述" clearable @keyup.enter="search" @clear="search"/><el-select v-model="query.status" placeholder="全部状态" clearable @change="search"><el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value"/></el-select><el-select v-model="query.priority" placeholder="全部优先级" clearable @change="search"><el-option v-for="p in priorityOptions" :key="p.value" :label="p.label" :value="p.value"/></el-select><el-select v-model="query.categoryId" placeholder="全部分类" clearable @change="search"><el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id"/></el-select><el-button type="primary" @click="search">查询</el-button><el-button :icon="Refresh" @click="reset">重置</el-button></div>
    <div class="table-wrap"><el-table v-loading="loading" :data="rows" style="width:100%" empty-text="没有符合条件的工单"><el-table-column prop="id" label="编号" width="90"><template #default="{row}"><span class="ticket-id">#{{row.id}}</span></template></el-table-column><el-table-column label="工单标题" min-width="250"><template #default="{row}"><div class="main-cell" @click="openDetail(row)"><strong>{{row.title}}</strong><small>{{row.categoryName}} · 由 {{row.creatorName}} 创建</small></div></template></el-table-column><el-table-column label="优先级" width="95"><template #default="{row}"><el-tag :type="getMeta(priorityOptions,row.priority).type" size="small">{{getMeta(priorityOptions,row.priority).label}}</el-tag></template></el-table-column><el-table-column label="状态" width="100"><template #default="{row}"><el-tag :type="getMeta(statusOptions,row.status).type" size="small">{{getMeta(statusOptions,row.status).label}}</el-tag></template></el-table-column><el-table-column label="处理人" width="100" prop="assigneeName"/><el-table-column label="创建时间" width="153"><template #default="{row}"><span class="date-cell">{{fmtDate(row.createdAt)}}</span></template></el-table-column><el-table-column label="操作" width="176" fixed="right"><template #default="{row}"><el-button text type="primary" size="small" @click="openDetail(row)">详情</el-button><el-button v-if="canEdit(row)" text size="small" @click="openEdit(row)">编辑</el-button><el-button v-if="user.role==='ADMIN'" text type="danger" size="small" @click="remove(row)">删除</el-button></template></el-table-column></el-table></div>
    <div class="pagination"><el-pagination v-model:current-page="query.page" v-model:page-size="query.pageSize" background layout="total, prev, pager, next, sizes" :total="total" :page-sizes="[5,10,20,50]" @current-change="load" @size-change="()=>{query.page=1;load()}" /></div>
  </div>
  <TicketFormDialog v-model="editor" :ticket="editing" :categories="categories" :users="users" @saved="load"/>
  <TicketDetailDrawer v-model="drawer" :ticket-id="ticketId" @changed="load" @edit="openEdit"/>
</div>
</template>
<style scoped>
.filter-title{display:flex;justify-content:space-between;align-items:center;font-size:15px;margin-bottom:20px}.filter-title span{font-size:12px;color:#9aa6ba;font-weight:400}.filters{display:flex;align-items:center;gap:10px;flex-wrap:wrap;margin-bottom:24px}.filters .el-input{width:230px}.filters .el-select{width:145px}.filters .el-button+.el-button{margin-left:0}.table-wrap{overflow-x:auto}.main-cell{display:flex;flex-direction:column;gap:8px;cursor:pointer}.main-cell:hover strong{color:#5168dd}.main-cell strong{font-size:12px;font-weight:650}.main-cell small{font-size:11px;color:#a3afc0}.ticket-id{color:#7180a1;font-weight:650}.date-cell{font-size:12px;color:#8590a4}.pagination{padding-top:23px}@media(max-width:680px){.filters .el-input,.filters .el-select{width:100%}.pagination{overflow:auto}}
</style>
