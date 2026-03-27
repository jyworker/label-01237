<template>
  <div class="page-card">
    <div class="page-header">
      <h2>教辅资料管理</h2>
      <el-button type="primary" @click="showAddModal">
        <el-icon><Plus /></el-icon> 新增资料
      </el-button>
    </div>
    <el-table :data="materialStore.materials" v-loading="materialStore.loading" stripe style="width: 100%">
      <el-table-column prop="id" label="ID" min-width="60" align="center" />
      <el-table-column label="资料图片" min-width="90" align="center">
        <template #default="{ row }">
          <el-image :src="row.materialImage" :preview-src-list="[row.materialImage]" preview-teleported style="width: 60px; height: 80px; border-radius: 4px; cursor: zoom-in" fit="cover">
            <template #error>
              <div class="img-fallback">无图</div>
            </template>
          </el-image>
        </template>
      </el-table-column>
      <el-table-column prop="materialName" label="资料名称" min-width="180" show-overflow-tooltip />
      <el-table-column prop="materialSubject" label="资料科目" min-width="100" align="center" />
      <el-table-column label="库存数量" min-width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.stockCount > 5 ? 'success' : row.stockCount > 0 ? 'warning' : 'danger'">
            {{ row.stockCount }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="140" align="center">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="showEditModal(row)">编辑</el-button>
          <el-popconfirm title="确定删除该资料？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button type="danger" link size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="modalVisible" :title="isEdit ? '编辑资料' : '新增资料'" width="500px">
      <el-form :model="formData" label-width="80px">
        <el-form-item label="资料名称" required>
          <el-input v-model="formData.materialName" placeholder="请输入资料名称" />
        </el-form-item>
        <el-form-item label="资料科目" required>
          <el-input v-model="formData.materialSubject" placeholder="请输入资料科目" />
        </el-form-item>
        <el-form-item label="库存数量" required>
          <el-input-number v-model="formData.stockCount" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="资料图片" required>
          <div class="upload-area">
            <el-upload :before-upload="beforeUpload" :show-file-list="false" :http-request="handleUpload">
              <div v-if="formData.materialImage" class="upload-card has-image">
                <img :src="formData.materialImage" class="upload-img" />
                <div class="upload-mask">
                  <span class="mask-btn" @click.stop="previewVisible = true"><el-icon><ZoomIn /></el-icon> 预览</span>
                  <span class="mask-divider">|</span>
                  <span class="mask-btn"><el-icon><Upload /></el-icon> 替换</span>
                </div>
              </div>
              <div v-else class="upload-card">
                <el-icon :size="28" color="#909399"><Upload /></el-icon>
                <span class="upload-text">{{ uploadLoading ? '上传中...' : '点击上传图片' }}</span>
              </div>
            </el-upload>
          </div>
          <el-image-viewer v-if="previewVisible" :url-list="[formData.materialImage]" @close="previewVisible = false" teleported />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="modalVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElImageViewer } from 'element-plus'
import { Plus, Upload, ZoomIn } from '@element-plus/icons-vue'
import { useMaterialStore } from '../store/material'
import { uploadApi } from '../api'
const materialStore = useMaterialStore()
const modalVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const uploadLoading = ref(false)
const previewVisible = ref(false)
const formData = ref({ materialName: '', materialSubject: '', stockCount: 0, materialImage: '' })
onMounted(() => { materialStore.fetchMaterials() })
const showAddModal = () => {
  isEdit.value = false
  formData.value = { materialName: '', materialSubject: '', stockCount: 0, materialImage: '' }
  modalVisible.value = true
}
const showEditModal = (record) => {
  isEdit.value = true
  formData.value = { ...record }
  modalVisible.value = true
}
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) ElMessage.error('只能上传图片文件')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isLt5M) ElMessage.error('图片大小不能超过5MB')
  return isImage && isLt5M
}
const handleUpload = async ({ file }) => {
  uploadLoading.value = true
  try {
    const res = await uploadApi.image(file)
    formData.value.materialImage = res.data
    ElMessage.success('图片上传成功')
  } catch (e) { /* interceptor */ } finally { uploadLoading.value = false }
}
const handleSubmit = async () => {
  if (!formData.value.materialName || !formData.value.materialSubject) {
    ElMessage.warning('请填写完整信息'); return
  }
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await materialStore.updateMaterial(formData.value)
      ElMessage.success('修改成功')
    } else {
      if (!formData.value.materialImage) { ElMessage.warning('请上传资料图片'); submitLoading.value = false; return }
      await materialStore.addMaterial(formData.value)
      ElMessage.success('新增成功')
    }
    modalVisible.value = false
  } finally { submitLoading.value = false }
}
const handleDelete = async (id) => {
  await materialStore.deleteMaterial(id)
  ElMessage.success('删除成功')
}
</script>
<style scoped lang="scss">
.page-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px;
  h2 { margin: 0; font-size: 20px; color: #333; }
}
.img-fallback {
  width: 60px; height: 80px; background: #f5f7fa;
  display: flex; align-items: center; justify-content: center;
  font-size: 12px; color: #909399;
}
.upload-card {
  width: 104px; height: 104px; border: 1px dashed #dcdfe6; border-radius: 6px;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  gap: 6px; cursor: pointer; position: relative; overflow: hidden;
  background: #fafbfc; transition: border-color 0.2s;
  &:hover { border-color: #409eff; }
  &.has-image { border-style: solid; padding: 0; }
  .upload-text { font-size: 12px; color: #909399; }
  .upload-img { width: 100%; height: 100%; object-fit: cover; display: block; }
  .upload-mask {
    position: absolute; inset: 0;
    background: rgba(0,0,0,0.5); opacity: 0;
    display: flex; align-items: center; justify-content: center; gap: 6px;
    transition: opacity 0.2s;
    .mask-btn {
      color: #fff; font-size: 12px; cursor: pointer;
      display: inline-flex; align-items: center; gap: 2px;
      &:hover { color: #409eff; }
    }
    .mask-divider { color: rgba(255,255,255,0.3); font-size: 12px; }
  }
  &:hover .upload-mask { opacity: 1; }
}
</style>
