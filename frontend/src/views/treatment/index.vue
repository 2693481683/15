<template>
  <div class="treatment-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>治疗护理管理</span>
        </div>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="待执行" name="PENDING">
          <el-table :data="pendingTreatments" style="width: 100%" v-loading="loading">
            <el-table-column prop="medicalRecord.pet.name" label="宠物名称" width="120" />
            <el-table-column prop="treatmentDate" label="治疗日期" width="120" />
            <el-table-column prop="treatmentType" label="治疗类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getTypeTagType(row.treatmentType)" size="small">
                  {{ getTypeLabel(row.treatmentType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="treatmentContent" label="治疗内容" min-width="200" show-overflow-tooltip />
            <el-table-column prop="operator.name" label="操作人" width="100" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleStart(row)">开始执行</el-button>
                <el-button type="success" link size="small" @click="handleComplete(row)">完成</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="pendingTreatments.length === 0" description="暂无待执行的治疗" />
        </el-tab-pane>
        
        <el-tab-pane label="进行中" name="IN_PROGRESS">
          <el-table :data="inProgressTreatments" style="width: 100%" v-loading="loading">
            <el-table-column prop="medicalRecord.pet.name" label="宠物名称" width="120" />
            <el-table-column prop="treatmentDate" label="治疗日期" width="120" />
            <el-table-column prop="treatmentType" label="治疗类型" width="120">
              <template #default="{ row }">
                <el-tag type="primary" size="small">{{ getTypeLabel(row.treatmentType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="treatmentContent" label="治疗内容" min-width="200" show-overflow-tooltip />
            <el-table-column prop="operator.name" label="操作人" width="100" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="success" link size="small" @click="handleComplete(row)">完成</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="inProgressTreatments.length === 0" description="暂无进行中的治疗" />
        </el-tab-pane>
        
        <el-tab-pane label="已完成" name="COMPLETED">
          <el-table :data="completedTreatments" style="width: 100%" v-loading="loading">
            <el-table-column prop="medicalRecord.pet.name" label="宠物名称" width="120" />
            <el-table-column prop="treatmentDate" label="治疗日期" width="120" />
            <el-table-column prop="treatmentType" label="治疗类型" width="120">
              <template #default="{ row }">
                <el-tag type="success" size="small">{{ getTypeLabel(row.treatmentType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="treatmentContent" label="治疗内容" min-width="200" show-overflow-tooltip />
            <el-table-column prop="operator.name" label="操作人" width="100" />
            <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
          </el-table>
          <el-empty v-if="completedTreatments.length === 0" description="暂无已完成的治疗" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const activeTab = ref('PENDING')
const treatments = ref([])

const pendingTreatments = computed(() => {
  return treatments.value.filter(t => t.status === 'PENDING')
})

const inProgressTreatments = computed(() => {
  return treatments.value.filter(t => t.status === 'IN_PROGRESS')
})

const completedTreatments = computed(() => {
  return treatments.value.filter(t => t.status === 'COMPLETED')
})

const getTypeTagType = (type) => {
  const types = {
    INJECTION: 'warning',
    INFUSION: 'primary',
    SURGERY: 'danger',
    NURSING: 'success',
    OTHER: 'info'
  }
  return types[type] || 'info'
}

const getTypeLabel = (type) => {
  const labels = {
    INJECTION: '注射',
    INFUSION: '输液',
    SURGERY: '手术',
    NURSING: '护理',
    OTHER: '其他'
  }
  return labels[type] || type
}

const fetchData = async () => {
  loading.value = true
  try {
    treatments.value = []
  } catch (error) {
    console.error('获取治疗记录失败:', error)
  } finally {
    loading.value = false
  }
}

const handleStart = async (row) => {
  try {
    await ElMessageBox.confirm('确定要开始执行该治疗吗？', '提示', { type: 'warning' })
    ElMessage.success('治疗已开始')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleComplete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要完成该治疗吗？', '提示', { type: 'warning' })
    ElMessage.success('治疗已完成')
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
.treatment-page {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
