<script setup>
import { reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { ticketsApi, uploadImage } from '../api/index.js'
const props = defineProps({ modelValue: Boolean, ticket: {type:Object,default:null}, categories:{type:Array,default:()=>[]}, users:{type:Array,default:()=>[]} })
const emit = defineEmits(['update:modelValue','saved'])
const formRef = ref(), saving = ref(false), uploading = ref(false)
const blank = () => ({ title:'', description:'', categoryId:null, assigneeId:null, priority:'MEDIUM', dueAt:null, imageUrl:'' })
const form = reactive(blank())
const rules = { title:[{ required:true, message:'请输入标题', trigger:'blur' },{max:100,message:'标题不超过 100 字',trigger:'blur'}], description:[{required:true,message:'请输入问题描述',trigger:'blur'},{max:2000,message:'描述不超过 2000 字',trigger:'blur'}], categoryId:[{required:true,message:'请选择分类',trigger:'change'}], priority:[{required:true,message:'请选择优先级',trigger:'change'}] }
watch(() => [props.modelValue, props.ticket], () => {
  if (props.modelValue) Object.assign(form, blank(), props.ticket || {})
}, { immediate:true })
async function onFile(event) {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (!file) return
  if (!['image/png','image/jpeg','image/webp'].includes(file.type) || file.size > 2*1024*1024) return ElMessage.warning('图片仅支持 PNG/JPG/WebP，大小不超过 2MB')
  uploading.value = true
  try { const result = await uploadImage(file); form.imageUrl = result.url; ElMessage.success('图片上传成功') }
  catch(e) { ElMessage.error(e.message) } finally { uploading.value = false }
}
async function save() {
  if (!(await formRef.value.validate().catch(() => false))) return
  saving.value = true
  try {
    const payload = { title:form.title.trim(), description:form.description.trim(), categoryId:form.categoryId, assigneeId:form.assigneeId || null, priority:form.priority, dueAt:form.dueAt || null, imageUrl:form.imageUrl || '' }
    if (props.ticket?.id) await ticketsApi.update(props.ticket.id, payload)
    else await ticketsApi.create(payload)
    ElMessage.success(props.ticket ? '工单更新成功' : '工单创建成功')
    emit('update:modelValue',false); emit('saved')
  } catch(e) { ElMessage.error(e.message) } finally { saving.value = false }
}
</script>
<template>
  <el-dialog :model-value="modelValue" :title="ticket ? '编辑工单' : '创建新工单'" width="min(640px, 94vw)" destroy-on-close @update:model-value="emit('update:modelValue',$event)">
    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="ticket-form">
      <el-form-item label="工单标题" prop="title"><el-input v-model="form.title" maxlength="100" show-word-limit placeholder="简要描述需要解决的问题" /></el-form-item>
      <el-form-item label="问题描述" prop="description"><el-input v-model="form.description" type="textarea" :rows="4" maxlength="2000" show-word-limit placeholder="提供场景、复现过程和预期结果..." /></el-form-item>
      <div class="form-grid"><el-form-item label="工单分类" prop="categoryId"><el-select v-model="form.categoryId" placeholder="选择分类"><el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" /></el-select></el-form-item>
      <el-form-item label="优先级" prop="priority"><el-select v-model="form.priority"><el-option label="低" value="LOW"/><el-option label="中" value="MEDIUM"/><el-option label="高" value="HIGH"/><el-option label="紧急" value="URGENT"/></el-select></el-form-item>
      <el-form-item label="指派处理人（可选）"><el-select v-model="form.assigneeId" clearable placeholder="暂不指派"><el-option v-for="u in users" :key="u.id" :label="u.realName" :value="u.id"/></el-select></el-form-item>
      <el-form-item label="期望完成时间（可选）"><el-date-picker v-model="form.dueAt" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" format="YYYY-MM-DD HH:mm" placeholder="选择日期时间" style="width:100%"/></el-form-item></div>
      <el-form-item label="相关截图（可选）"><div class="upload-wrap"><label class="upload-button"><input type="file" accept="image/png,image/jpeg,image/webp" @change="onFile"/><span>{{uploading?'上传中...':'选择图片上传'}}</span></label><span class="upload-tip">PNG/JPG/WebP，最大 2MB</span></div><div v-if="form.imageUrl" class="upload-preview"><el-image :src="form.imageUrl" fit="contain" style="width:110px;height:75px" :preview-src-list="[form.imageUrl]"/><el-button text type="danger" @click="form.imageUrl=''">移除</el-button></div></el-form-item>
    </el-form>
    <template #footer><el-button @click="emit('update:modelValue',false)">取消</el-button><el-button type="primary" :loading="saving||uploading" @click="save">{{ticket?'保存修改':'创建工单'}}</el-button></template>
  </el-dialog>
</template>
<style scoped>
.form-grid{display:grid;grid-template-columns:1fr 1fr;gap:0 18px}.form-grid .el-select{width:100%}.upload-wrap{display:flex;gap:13px;align-items:center;flex-wrap:wrap}.upload-button{border:1px dashed #aeb9db;color:#4e60ce;border-radius:10px;padding:8px 14px;cursor:pointer;background:#f7f8ff;line-height:20px}.upload-button input{display:none}.upload-tip{color:#a0aaba;font-size:11px}.upload-preview{width:100%;display:flex;align-items:center;gap:18px;margin-top:13px}@media(max-width:600px){.form-grid{grid-template-columns:1fr}}
</style>
