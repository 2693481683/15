<template>
  <div class="prescription-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>药品发放管理</span>
        </div>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="待审核" name="PENDING">
          <el-table :data="pendingPrescriptions" style="width: 100%" v-loading="loading">
            <el-table-column prop="medicalRecord.pet.name" label="宠物名称" width="120" />
            <el-table-column prop="doctor.name" label="开方医生" width="100" />
            <el-table-column prop="prescriptionDate" label="开方日期" width="120" />
            <el-table-column prop="totalAmount" label="总金额" width="100">
              <template #default="{ row }">
                ¥{{ row.totalAmount?.toFixed(2) || '0.00' }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleView(row)">查看详情</el-button>
                <el-button type="success" link size="small" @click="handleApprove(row)">审核通过</el-button>
                <el-button type="danger" link size="small" @click="handleReject(row)">拒绝</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="pendingPrescriptions.length === 0" description="暂无待审核的处方" />
        </el-tab-pane>
        
        <el-tab-pane label="待发药" name="APPROVED">
          <el-table :data="approvedPrescriptions" style="width: 100%" v-loading="loading">
            <el-table-column prop="medicalRecord.pet.name" label="宠物名称" width="120" />
            <el-table-column prop="doctor.name" label="开方医生" width="100" />
            <el-table-column prop="prescriptionDate" label="开方日期" width="120" />
            <el-table-column prop="totalAmount" label="总金额" width="100">
              <template #default="{ row }">
                ¥{{ row.totalAmount?.toFixed(2) || '0.00' }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleView(row)">查看详情</el-button>
                <el-button type="success" link size="small" @click="handleDispense(row)">发药</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="approvedPrescriptions.length === 0" description="暂无待发药的处方" />
        </el-tab-pane>
        
        <el-tab-pane label="已发药" name="DISPENSED">
          <el-table :data="dispensedPrescriptions" style="width: 100%" v-loading="loading">
            <el-table-column prop="medicalRecord.pet.name" label="宠物名称" width="120" />
            <el-table-column prop="doctor.name" label="开方医生" width="100" />
            <el-table-column prop="prescriptionDate" label="开方日期" width="120" />
            <el-table-column prop="totalAmount" label="总金额" width="100">
              <template #default="{ row }">
                ¥{{ row.totalAmount?.toFixed(2) || '0.00' }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleView(row)">查看详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="dispensedPrescriptions.length === 0" description="暂无已发药的处方" />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="detailVisible" title="处方详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="宠物名称">{{ currentPrescription.medicalRecord?.pet?.name }}</el-descriptions-item>
        <el-descriptions-item label="主人姓名">{{ currentPrescription.medicalRecord?.owner?.name }}</el-descriptions-item>
        <el-descriptions-item label="开方医生">{{ currentPrescription.doctor?.name }}</el-descriptions-item>
        <el-descriptions-item label="开方日期">{{ currentPrescription.prescriptionDate }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ currentPrescription.totalAmount?.toFixed(2) || '0.00' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(currentPrescription.status)">
            {{ getStatusLabel(currentPrescription.status) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      
      <el-divider>药品明细</el-divider>
      
      <el-table :data="currentPrescription.prescriptionItems || []" style="width: 100%">
        <el-table-column prop="drug.name" label="药品名称" width="200" />
        <el-table-column prop="drug.specification" label="规格" width="150" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="drug.unit" label="单位" width="60" />
        <el-table-column prop="dosage" label="用法用量" min-width="150" />
        <el-table-column prop="unitPrice" label="单价" width="100">
          <template #default="{ row }">
            ¥{{ row.unitPrice?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="subtotal" label="小计" width="100">
          <template #default="{ row }">
            ¥{{ row.subtotal?.toFixed(2) || '0.00' }}
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const activeTab = ref('PENDING')
const prescriptions = ref([])
const detailVisible = ref(false)
const currentPrescription = ref({})

const pendingPrescriptions = computed(() => {
  return prescriptions.value.filter(p => p.status === 'PENDING')
})

const approvedPrescriptions = computed(() => {
  return prescriptions.value.filter(p => p.status === 'APPROVED')
})

const dispensedPrescriptions = computed(() => {
  return prescriptions.value.filter(p => p.status === 'DISPENSED')
})

const getStatusTagType = (status) => {
  const types = {
    PENDING: 'warning',
    APPROVED: 'primary',
    DISPENSED: 'success'
  }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  const labels = {
    PENDING: '待审核',
    APPROVED: '已审核',
    DISPENSED: '已发药'
  }
  return labels[status] || status
}

const fetchData = async () => {
  loading.value = true
  try {
    prescriptions.value = []
  } catch (error) {
    console.error('获取处方列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleView = (row) => {
  currentPrescription.value = row
  detailVisible.value = true
}

const handleApprove = async (row) => {
  try {
    await ElMessageBox.confirm('确定要审核通过该处方吗？', '提示', { type: 'warning' })
    ElMessage.success('审核通过')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleReject = async (row) => {
  try {
    await ElMessageBox.confirm('确定要拒绝该处方吗？', '提示', { type: 'warning' })
    ElMessage.success('已拒绝')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleDispense = async (row) => {
  try {
    await ElMessageBox.confirm('确定要发药吗？发药后将扣减库存。', '提示', { type: 'warning' })
    ElMessage.success('发药成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.prescription-page {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
