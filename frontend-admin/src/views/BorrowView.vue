<template>
  <div class="page-card">
    <div class="page-header">
      <h2>借阅记录管理</h2>
      <el-button type="primary" @click="showCreateModal">
        <el-icon><Plus /></el-icon> 创建借阅
      </el-button>
    </div>
    <el-table :data="borrowStore.borrows" v-loading="borrowStore.loading" stripe style="width: 100%">
      <el-table-column prop="borrowId" label="借阅ID" min-width="70" align="center" />
      <el-table-column prop="materialName" label="资料名称" min-width="160" show-overflow-tooltip />
      <el-table-column prop="borrower" label="借阅人" min-width="100" />
      <el-table-column label="剩余库存" min-width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="row.stockCount > 5 ? 'success' : row.stockCount > 0 ? 'warning' : 'danger'">
            {{ row.stockCount }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="borrowDate" label="借阅日期" min-width="110" align="center" />
      <el-table-column label="格式化输出" min-width="250" show-overflow-tooltip>
        <template #default="{ row }">
          <el-text type="info" tag="code">{{ row.formatted }}</el-text>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="modalVisible" title="创建借阅记录" width="500px">
      <el-form :model="formData" label-width="80px">
        <el-form-item label="教辅资料" required>
          <el-select v-model="formData.materialId" placeholder="请选择教辅资料" :loading="materialLoading" style="width: 100%">
            <el-option v-for="m in materials" :key="m.id" :label="`${m.materialName}（库存: ${m.stockCount}）`" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="借阅人" required>
          <el-input v-model="formData.borrower" placeholder="请输入借阅人姓名" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="modalVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleCreate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useBorrowStore } from '../store/borrow'
import { materialApi } from '../api'
const borrowStore = useBorrowStore()
const modalVisible = ref(false)
const submitLoading = ref(false)
const materialLoading = ref(false)
const materials = ref([])
const formData = ref({ materialId: undefined, borrower: '' })
onMounted(() => { borrowStore.fetchBorrows() })
const showCreateModal = async () => {
  formData.value = { materialId: undefined, borrower: '' }
  modalVisible.value = true
  materialLoading.value = true
  try {
    const res = await materialApi.list()
    materials.value = res.data || []
  } finally { materialLoading.value = false }
}
const handleCreate = async () => {
  if (!formData.value.materialId || !formData.value.borrower) {
    ElMessage.warning('请填写完整信息'); return
  }
  submitLoading.value = true
  try {
    await borrowStore.createBorrow(formData.value)
    ElMessage.success('创建成功')
    modalVisible.value = false
  } finally { submitLoading.value = false }
}
</script>
<style scoped lang="scss">
.page-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px;
  h2 { margin: 0; font-size: 20px; color: #333; }
}
</style>