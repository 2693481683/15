<template>
  <div class="medical-record-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>病历管理</span>
          <el-button type="primary" @click="handleAdd">新建病历</el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="宠物名称">
          <el-input v-model="searchForm.petName" placeholder="请输入宠物名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="治疗中" value="IN_PROGRESS" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已出院" value="DISCHARGED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="medicalRecords" style="width: 100%" v-loading="loading">
        <el-table-column prop="pet.name" label="宠物名称" width="120" />
        <el-table-column prop="owner.name" label="主人姓名" width="100" />
        <el-table-column prop="doctor.name" label="接诊医生" width="100" />
        <el-table-column prop="visitDate" label="就诊日期" width="120" />
        <el-table-column prop="chiefComplaint" label="主诉" min-width="150" show-overflow-tooltip />
        <el-table-column prop="diagnosis" label="诊断" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">查看</el-button>
            <el-button type="warning" link size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link size="small" @click="handleComplete(row)" v-if="row.status === 'IN_PROGRESS'">
              完成
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchData"
        @current-change="fetchData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="宠物" prop="petId">
              <el-select v-model="form.petId" placeholder="请选择宠物" filterable style="width: 100%">
                <el-option v-for="pet in pets" :key="pet.id" :label="pet.name" :value="pet.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主人" prop="ownerId">
              <el-select v-model="form.ownerId" placeholder="请选择主人" filterable style="width: 100%">
                <el-option v-for="owner in owners" :key="owner.id" :label="owner.name + ' - ' + owner.phone" :value="owner.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="接诊医生" prop="doctorId">
              <el-select v-model="form.doctorId" placeholder="请选择医生" filterable style="width: 100%">
                <el-option v-for="doctor in doctors" :key="doctor.id" :label="doctor.name" :value="doctor.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="就诊日期" prop="visitDate">
              <el-date-picker
                v-model="form.visitDate"
                type="date"
                placeholder="选择日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="主诉">
          <el-input v-model="form.chiefComplaint" type="textarea" :rows="2" placeholder="请输入主诉" />
        </el-form-item>
        <el-form-item label="现病史">
          <el-input v-model="form.presentIllness" type="textarea" :rows="2" placeholder="请输入现病史" />
        </el-form-item>
        <el-form-item label="既往病史">
          <el-input v-model="form.pastHistory" type="textarea" :rows="2" placeholder="请输入既往病史" />
        </el-form-item>
        <el-form-item label="体格检查">
          <el-input v-model="form.physicalExamination" type="textarea" :rows="2" placeholder="请输入体格检查" />
        </el-form-item>
        <el-form-item label="辅助检查">
          <el-input v-model="form.auxiliaryExamination" type="textarea" :rows="2" placeholder="请输入辅助检查" />
        </el-form-item>
        <el-form-item label="诊断">
          <el-input v-model="form.diagnosis" type="textarea" :rows="2" placeholder="请输入诊断结果" />
        </el-form-item>
        <el-form-item label="治疗方案">
          <el-input v-model="form.treatmentPlan" type="textarea" :rows="2" placeholder="请输入治疗方案" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="病历详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="宠物名称">{{ currentRecord.pet?.name }}</el-descriptions-item>
        <el-descriptions-item label="主人姓名">{{ currentRecord.owner?.name }}</el-descriptions-item>
        <el-descriptions-item label="接诊医生">{{ currentRecord.doctor?.name }}</el-descriptions-item>
        <el-descriptions-item label="就诊日期">{{ currentRecord.visitDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(currentRecord.status)">
            {{ getStatusLabel(currentRecord.status) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      
      <el-divider>病历详情</el-divider>
      
      <el-descriptions :column="1" border>
        <el-descriptions-item label="主诉">{{ currentRecord.chiefComplaint || '无' }}</el-descriptions-item>
        <el-descriptions-item label="现病史">{{ currentRecord.presentIllness || '无' }}</el-descriptions-item>
        <el-descriptions-item label="既往病史">{{ currentRecord.pastHistory || '无' }}</el-descriptions-item>
        <el-descriptions-item label="体格检查">{{ currentRecord.physicalExamination || '无' }}</el-descriptions-item>
        <el-descriptions-item label="辅助检查">{{ currentRecord.auxiliaryExamination || '无' }}</el-descriptions-item>
        <el-descriptions-item label="诊断">{{ currentRecord.diagnosis || '无' }}</el-descriptions-item>
        <el-descriptions-item label="治疗方案">{{ currentRecord.treatmentPlan || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getMedicalRecords, createMedicalRecord, updateMedicalRecord, updateMedicalRecordStatus
} from '@/api/medicalRecord'

const loading = ref(false)
const medicalRecords = ref([])
const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('新建病历')
const currentRecord = ref({})
const formRef = ref(null)
const pets = ref([])
const owners = ref([])
const doctors = ref([])

const searchForm = reactive({
  petName: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  id: null,
  petId: null,
  ownerId: null,
  doctorId: null,
  visitDate: '',
  chiefComplaint: '',
  presentIllness: '',
  pastHistory: '',
  physicalExamination: '',
  auxiliaryExamination: '',
  diagnosis: '',
  treatmentPlan: ''
})

const rules = {
  petId: [{ required: true, message: '请选择宠物', trigger: 'change' }],
  ownerId: [{ required: true, message: '请选择主人', trigger: 'change' }],
  doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
  visitDate: [{ required: true, message: '请选择就诊日期', trigger: 'change' }]
}

const getStatusTagType = (status) => {
  const types = {
    IN_PROGRESS: 'primary',
    COMPLETED: 'success',
    DISCHARGED: 'info'
  }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  const labels = {
    IN_PROGRESS: '治疗中',
    COMPLETED: '已完成',
    DISCHARGED: '已出院'
  }
  return labels[status] || status
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMedicalRecords()
    medicalRecords.value = res.data || []
    pagination.total = medicalRecords.value.length
  } catch (error) {
    console.error('获取病历列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  fetchData()
}

const handleReset = () => {
  searchForm.petName = ''
  searchForm.status = ''
  fetchData()
}

const handleAdd = () => {
  dialogTitle.value = '新建病历'
  Object.assign(form, {
    id: null,
    petId: null,
    ownerId: null,
    doctorId: null,
    visitDate: '',
    chiefComplaint: '',
    presentIllness: '',
    pastHistory: '',
    physicalExamination: '',
    auxiliaryExamination: '',
    diagnosis: '',
    treatmentPlan: ''
  })
  dialogVisible.value = true
}

const handleView = (row) => {
  currentRecord.value = row
  detailVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑病历'
  Object.assign(form, {
    id: row.id,
    petId: row.pet?.id,
    ownerId: row.owner?.id,
    doctorId: row.doctor?.id,
    visitDate: row.visitDate,
    chiefComplaint: row.chiefComplaint,
    presentIllness: row.presentIllness,
    pastHistory: row.pastHistory,
    physicalExamination: row.physicalExamination,
    auxiliaryExamination: row.auxiliaryExamination,
    diagnosis: row.diagnosis,
    treatmentPlan: row.treatmentPlan
  })
  dialogVisible.value = true
}

const handleComplete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要将该病历标记为已完成吗？', '提示', { type: 'warning' })
    await updateMedicalRecordStatus(row.id, 'COMPLETED')
    ElMessage.success('状态更新成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('状态更新失败')
    }
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  try {
    if (form.id) {
      await updateMedicalRecord(form.id, form)
      ElMessage.success('病历更新成功')
    } else {
      await createMedicalRecord(form)
      ElMessage.success('病历创建成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    ElMessage.error('操作失败：' + (error.message || '未知错误'))
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.medical-record-page {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
