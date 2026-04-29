<template>
  <div class="follow-up-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>康复随访管理</span>
        </div>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane label="待随访" name="PENDING">
          <el-table :data="pendingFollowUps" style="width: 100%" v-loading="loading">
            <el-table-column prop="medicalRecord.pet.name" label="宠物名称" width="120" />
            <el-table-column prop="medicalRecord.owner.name" label="主人姓名" width="100" />
            <el-table-column prop="medicalRecord.owner.phone" label="联系电话" width="130" />
            <el-table-column prop="planDate" label="计划随访日期" width="120" />
            <el-table-column prop="followUpType" label="随访类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getTypeTagType(row.followUpType)" size="small">
                  {{ getTypeLabel(row.followUpType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="operator.name" label="负责人" width="100" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="isOverdue(row.planDate) ? 'danger' : 'warning'" size="small">
                  {{ isOverdue(row.planDate) ? '已逾期' : '待随访' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleView(row)">查看病历</el-button>
                <el-button type="success" link size="small" @click="handleFollowUp(row)">执行随访</el-button>
                <el-button type="danger" link size="small" @click="handleCancel(row)">取消</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="pendingFollowUps.length === 0" description="暂无待随访任务" />
        </el-tab-pane>
        
        <el-tab-pane label="已完成" name="COMPLETED">
          <el-table :data="completedFollowUps" style="width: 100%" v-loading="loading">
            <el-table-column prop="medicalRecord.pet.name" label="宠物名称" width="120" />
            <el-table-column prop="medicalRecord.owner.name" label="主人姓名" width="100" />
            <el-table-column prop="planDate" label="计划日期" width="120" />
            <el-table-column prop="actualDate" label="实际日期" width="120" />
            <el-table-column prop="followUpType" label="随访类型" width="100">
              <template #default="{ row }">
                <el-tag type="info" size="small">{{ getTypeLabel(row.followUpType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="result" label="随访结果" min-width="200" show-overflow-tooltip />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleViewDetail(row)">查看详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="completedFollowUps.length === 0" description="暂无已完成的随访" />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-dialog v-model="followUpDialogVisible" title="执行随访" width="600px">
      <el-form :model="followUpForm" label-width="100px">
        <el-form-item label="随访类型">
          <el-select v-model="followUpForm.followUpType" placeholder="请选择随访类型" style="width: 100%">
            <el-option label="电话随访" value="PHONE" />
            <el-option label="微信随访" value="WECHAT" />
            <el-option label="上门随访" value="VISIT" />
          </el-select>
        </el-form-item>
        <el-form-item label="实际日期">
          <el-date-picker
            v-model="followUpForm.actualDate"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="随访内容">
          <el-input v-model="followUpForm.content" type="textarea" :rows="4" placeholder="请输入随访内容" />
        </el-form-item>
        <el-form-item label="随访结果">
          <el-input v-model="followUpForm.result" type="textarea" :rows="3" placeholder="请输入随访结果" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="followUpDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitFollowUp">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="随访详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="宠物名称">{{ currentFollowUp.medicalRecord?.pet?.name }}</el-descriptions-item>
        <el-descriptions-item label="主人姓名">{{ currentFollowUp.medicalRecord?.owner?.name }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentFollowUp.medicalRecord?.owner?.phone }}</el-descriptions-item>
        <el-descriptions-item label="负责人">{{ currentFollowUp.operator?.name }}</el-descriptions-item>
        <el-descriptions-item label="计划日期">{{ currentFollowUp.planDate }}</el-descriptions-item>
        <el-descriptions-item label="实际日期">{{ currentFollowUp.actualDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="随访类型">
          <el-tag :type="getTypeTagType(currentFollowUp.followUpType)" size="small">
            {{ getTypeLabel(currentFollowUp.followUpType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(currentFollowUp.status)" size="small">
            {{ getStatusLabel(currentFollowUp.status) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <el-divider v-if="currentFollowUp.content || currentFollowUp.result">随访详情</el-divider>
      <el-descriptions :column="1" border v-if="currentFollowUp.content || currentFollowUp.result">
        <el-descriptions-item label="随访内容" v-if="currentFollowUp.content">
          {{ currentFollowUp.content }}
        </el-descriptions-item>
        <el-descriptions-item label="随访结果" v-if="currentFollowUp.result">
          {{ currentFollowUp.result }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const activeTab = ref('PENDING')
const followUps = ref([])
const followUpDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentFollowUp = ref({})

const followUpForm = reactive({
  followUpType: '',
  actualDate: '',
  content: '',
  result: ''
})

const pendingFollowUps = computed(() => {
  return followUps.value.filter(f => f.status === 'PENDING')
})

const completedFollowUps = computed(() => {
  return followUps.value.filter(f => f.status === 'COMPLETED')
})

const isOverdue = (planDate) => {
  if (!planDate) return false
  return dayjs(planDate).isBefore(dayjs(), 'day')
}

const getTypeTagType = (type) => {
  const types = {
    PHONE: 'primary',
    WECHAT: 'success',
    VISIT: 'warning'
  }
  return types[type] || 'info'
}

const getTypeLabel = (type) => {
  const labels = {
    PHONE: '电话随访',
    WECHAT: '微信随访',
    VISIT: '上门随访'
  }
  return labels[type] || type
}

const getStatusTagType = (status) => {
  const types = {
    PENDING: 'warning',
    COMPLETED: 'success',
    CANCELLED: 'info'
  }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  const labels = {
    PENDING: '待随访',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return labels[status] || status
}

const fetchData = async () => {
  loading.value = true
  try {
    followUps.value = []
  } catch (error) {
    console.error('获取随访列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleView = (row) => {
  ElMessage.info('即将跳转到病历详情页')
}

const handleFollowUp = (row) => {
  currentFollowUp.value = row
  followUpForm.followUpType = row.followUpType || 'PHONE'
  followUpForm.actualDate = dayjs().format('YYYY-MM-DD')
  followUpForm.content = ''
  followUpForm.result = ''
  followUpDialogVisible.value = true
}

const handleViewDetail = (row) => {
  currentFollowUp.value = row
  detailDialogVisible.value = true
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该随访吗？', '提示', { type: 'warning' })
    ElMessage.success('已取消')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleSubmitFollowUp = async () => {
  try {
    ElMessage.success('随访记录已保存')
    followUpDialogVisible.value = false
    fetchData()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.follow-up-page {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
