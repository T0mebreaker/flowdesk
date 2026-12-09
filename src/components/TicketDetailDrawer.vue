<script setup>
import { ref, watch, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ticketsApi } from '../api/index.js'
import { getSession } from '../utils/session.js'
import { getMeta, priorityOptions, statusOptions, fmtDate } from '../constants.js'
const props = defineProps({ modelValue:Boolean, ticketId:{type:Number,default:null} })
const emit = defineEmits(['update:modelValue','changed','edit'])
const ticket = ref(null), comments = ref([]), content = ref(''), loading = ref(false), posting = ref(false), changing = ref(false)
const current = computed(() => getSession()?.user || {})
const canEdit = computed(() => ticket.value && (current.value.role === 'ADMIN' || ticket.value.creatorId === current.value.id))
const canAccess = computed(() => ticket.value && (canEdit.value || ticket.value.assigneeId === current.value.id))
async function reload() {
  if (!props.ticketId) return
  loading.value = true
  try { const [t,c] = await Promise.all([ticketsApi.detail(props.ticketId), ticketsApi.comments(props.ticketId)]); ticket.value = t; comments.value = c }
  catch(e){ ElMessage.error(e.message) } finally{ loading.value=false }
}
watch(() => [props.modelValue, props.ticketId], () => { if (props.modelValue) reload() })
async function changeStatus(value){
  changing.value=true
  try{ await ticketsApi.updateStatus(ticket.value.id,value); ElMessage.success('状态更新成功'); await reload(); emit('changed') }
  catch(e){ ElMessage.error(e.message) } finally { changing.value=false }
}
async function addComment(){
  if (!content.value.trim()) return ElMessage.warning('评论不能为空')
  posting.value=true
  try{ await ticketsApi.addComment(ticket.value.id,content.value.trim()); content.value=''; await reload(); emit('changed'); ElMessage.success('评论已发布') }
  catch(e){ ElMessage.error(e.message) } finally{ posting.value=false }
}
async function removeComment(id){
  try { await ElMessageBox.confirm('确定删除这条评论吗？','确认删除',{type:'warning'}); await ticketsApi.removeComment(ticket.value.id,id); await reload(); ElMessage.success('已删除') }
  catch(e) { if(e !== 'cancel' && e !== 'close') ElMessage.error(e.message) }
}
function edit() { emit('update:modelValue',false); emit('edit',ticket.value) }
</script>
<template>
  <el-drawer :model-value="modelValue" size="min(620px, 100vw)" direction="rtl" :with-header="false" @update:model-value="emit('update:modelValue',$event)">
    <div v-loading="loading" class="detail" v-if="ticket"><div class="detail-header"><div><div class="ticket-number">工单 #{{ticket.id}}</div><h2>{{ticket.title}}</h2></div><el-button text @click="emit('update:modelValue',false)">关闭 ✕</el-button></div>
      <div class="pill-row"><el-tag :type="getMeta(statusOptions,ticket.status).type">{{getMeta(statusOptions,ticket.status).label}}</el-tag><el-tag :type="getMeta(priorityOptions,ticket.priority).type" effect="plain">{{getMeta(priorityOptions,ticket.priority).label}}优先级</el-tag></div>
      <section class="detail-section"><h3>问题描述</h3><p class="description">{{ticket.description}}</p><div v-if="ticket.imageUrl" class="screenshot"><el-image :src="ticket.imageUrl" fit="contain" :preview-src-list="[ticket.imageUrl]" style="width:200px;height:125px"/></div></section>
      <section class="detail-section"><h3>工单信息</h3><div class="meta-grid"><div><small>所属分类</small><strong>{{ticket.categoryName}}</strong></div><div><small>指派处理人</small><strong>{{ticket.assigneeName}}</strong></div><div><small>创建人</small><strong>{{ticket.creatorName}}</strong></div><div><small>截止时间</small><strong>{{fmtDate(ticket.dueAt)}}</strong></div><div><small>创建时间</small><strong>{{fmtDate(ticket.createdAt)}}</strong></div><div><small>最后更新</small><strong>{{fmtDate(ticket.updatedAt)}}</strong></div></div></section>
      <section v-if="canAccess" class="detail-section"><div class="status-row"><h3>工单操作</h3><el-button v-if="canEdit" plain size="small" @click="edit">编辑内容</el-button></div><el-select :model-value="ticket.status" :loading="changing" style="width:200px" @change="changeStatus"><el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value"/></el-select><p class="tip">状态变更由后端校验权限，并记录更新时间。</p></section>
      <section class="detail-section"><h3>讨论记录 <span class="count">{{comments.length}}</span></h3><div v-if="!comments.length" class="empty-state">暂无评论，发布第一条讨论吧。</div><div v-for="c in comments" :key="c.id" class="comment"><div class="comment-avatar">{{c.userName?.slice(0,1)}}</div><div class="comment-main"><div class="comment-top"><strong>{{c.userName}}</strong><small>{{fmtDate(c.createdAt)}}</small><el-button v-if="current.role==='ADMIN'||current.id===c.userId" text type="danger" size="small" @click="removeComment(c.id)">删除</el-button></div><p>{{c.content}}</p></div></div><el-input v-model="content" type="textarea" maxlength="1000" show-word-limit :rows="3" placeholder="写下你的处理建议或进展..."/><div class="comment-submit"><el-button type="primary" :loading="posting" @click="addComment">发布评论</el-button></div></section>
    </div><div v-else class="empty-state">正在加载工单...</div>
  </el-drawer>
</template>
<style scoped>
.detail-header{display:flex;justify-content:space-between;align-items:flex-start;gap:10px;margin:3px 0 17px}.ticket-number{font-size:12px;font-weight:650;color:#6c7ed9}.detail-header h2{font-size:23px;line-height:1.45;margin:9px 0 0}.pill-row{display:flex;gap:9px}.detail-section{border-top:1px solid #edf0f7;margin-top:28px;padding-top:24px}.detail-section h3{font-size:15px;margin:0 0 15px}.description{white-space:pre-wrap;font-size:13px;line-height:1.9;color:#58677e}.screenshot{margin-top:16px}.meta-grid{display:grid;grid-template-columns:1fr 1fr;gap:20px}.meta-grid small{display:block;color:#a1adbd;font-size:11px;margin-bottom:7px}.meta-grid strong{font-weight:600;font-size:13px}.status-row{display:flex;align-items:center;justify-content:space-between}.status-row h3{margin:0 0 13px}.tip{font-size:11px;color:#aab4c2;margin:13px 0 0}.count{font-size:12px;color:#a2adbc;font-weight:500}.comment{display:flex;gap:10px;margin:0 0 20px}.comment-avatar{background:#eaf0ff;color:#536acc;font-weight:700;border-radius:10px;display:grid;place-items:center;width:33px;height:33px;flex-shrink:0}.comment-main{flex:1}.comment-top{display:flex;align-items:center;gap:11px}.comment-top strong{font-size:12px}.comment-top small{font-size:11px;color:#a2adbb}.comment-top .el-button{margin-left:auto}.comment-main p{font-size:12px;white-space:pre-wrap;line-height:1.7;color:#65738a;margin:7px 0 0}.comment-submit{display:flex;justify-content:flex-end;margin-top:12px}
</style>
