<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, CollectionTag } from '@element-plus/icons-vue'
import { categoriesApi } from '../api/index.js'
const rows=ref([]),loading=ref(false),dialog=ref(false),editing=ref(null),saving=ref(false),formRef=ref()
const form=reactive({name:'',description:''})
const rules={name:[{required:true,message:'请输入分类名称',trigger:'blur'},{max:40,message:'不超过40字',trigger:'blur'}],description:[{max:200,message:'不超过200字',trigger:'blur'}]}
async function load(){loading.value=true;try{rows.value=await categoriesApi.list()}catch(e){ElMessage.error(e.message)}finally{loading.value=false}}
function openCreate(){editing.value=null;Object.assign(form,{name:'',description:''});dialog.value=true}
function openEdit(row){editing.value=row;Object.assign(form,{name:row.name,description:row.description});dialog.value=true}
async function save(){if(!(await formRef.value.validate().catch(()=>false)))return;saving.value=true;try{if(editing.value)await categoriesApi.update(editing.value.id,{...form});else await categoriesApi.create({...form});ElMessage.success('保存成功');dialog.value=false;load()}catch(e){ElMessage.error(e.message)}finally{saving.value=false}}
async function remove(row){try{await ElMessageBox.confirm(`删除分类「${row.name}」？已有工单的分类不能删除。`,'确认删除',{type:'warning'});await categoriesApi.remove(row.id);ElMessage.success('删除成功');load()}catch(e){if(e!=='cancel'&&e!=='close')ElMessage.error(e.message)}}
onMounted(load)
</script>
<template>
<div class="page"><div class="page-head"><div><h1 class="page-title">分类管理</h1><p class="page-subtitle">按照问题类型组织工单，方便团队快速筛选与分流。</p></div><el-button :icon="Plus" type="primary" @click="openCreate">新增分类</el-button></div>
  <div class="panel panel-pad"><div class="category-heading"><div class="mini-icon"><el-icon><CollectionTag/></el-icon></div><div><strong>分类列表</strong><p>已创建 {{rows.length}} 个分类</p></div></div><el-table v-loading="loading" :data="rows" style="width:100%"><el-table-column label="分类名称" width="220"><template #default="{row}"><strong class="cat-name">{{row.name}}</strong></template></el-table-column><el-table-column label="分类描述" min-width="230"><template #default="{row}"><span class="description">{{row.description||'暂无描述'}}</span></template></el-table-column><el-table-column label="操作" width="145" fixed="right"><template #default="{row}"><el-button text type="primary" @click="openEdit(row)">编辑</el-button><el-button text type="danger" @click="remove(row)">删除</el-button></template></el-table-column></el-table></div>
  <el-dialog v-model="dialog" :title="editing?'编辑分类':'新增分类'" width="min(460px,94vw)"><el-form ref="formRef" :model="form" :rules="rules" label-position="top"><el-form-item label="分类名称" prop="name"><el-input v-model="form.name" placeholder="例如：软件与系统" maxlength="40" /></el-form-item><el-form-item label="分类描述" prop="description"><el-input v-model="form.description" type="textarea" :rows="3" maxlength="200" placeholder="简单说明这一分类的使用场景" /></el-form-item></el-form><template #footer><el-button @click="dialog=false">取消</el-button><el-button type="primary" :loading="saving" @click="save">保存分类</el-button></template></el-dialog>
</div>
</template>
<style scoped>
.category-heading{display:flex;align-items:center;gap:12px;margin-bottom:25px}.category-heading strong{font-size:15px}.category-heading p{color:#a0abbd;font-size:12px;margin:6px 0 0}.cat-name{font-size:13px}.description{font-size:12px;color:#77859b}
</style>
