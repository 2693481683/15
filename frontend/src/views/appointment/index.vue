<template>
  <div class="appointment-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约挂号管理</span>
          <el-button type="primary" @click="handleAdd">新增预约</el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="宠物名称">
          <el-input v-model="searchForm.petName" placeholder="请输入宠物名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="待确认" :value="1" />
            <el-option label="已确认" :value="2" />
            <el-option label="进行中" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="预约日期">
          <el-date-picker
          v-model="searchForm.appointmentDate"
          type="date"
          placeholder="选择日期"
          value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="appointments" style="width: 100%" v-loading="loading">
        <el-table-column prop="pet.name" label="宠物名称" width="120" />
        <el-table-column prop="owner.name" label="主人姓名" width="100" />
        <el-table-column prop="owner.phone" label="联系电话" width="130" />
        <el-table-column prop="department.name" label="科室" width="100" />
        <el-table-column prop="doctor.name" label="预约医生" width="100" />
        <el-table-column prop="appointmentDate" label="预约日期" width="120" />
        <el-table-column prop="appointmentTime" label="预约时间" width="100" />
        <el-table-column prop="appointmentType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.appointmentType)" size="small">
              {{ getTypeLabel(row.appointmentType) }}
            </el-tag>
          </template>
        </el-table-column>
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
            <el-button type="warning" link size="small" @click="handleUpdateStatus(row, 2)" v-if="row.status === 1">
              确认
            </el-button>
            <el-button type="success" link size="small" @click="handleUpdateStatus(row, 3)" v-if="row.status === 2">
              开始就诊
            </el-button>
            <el-button type="danger" link size="small" @click="handleCancel(row)" v-if="row.status === 1 || row.status === 2">
              取消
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="宠物主人" prop="ownerId">
            <el-select 
              v-model="form.ownerId" 
              placeholder="请先选择主人" 
              filterable
              style="width: 100%"
              @change="handleOwnerChange"
            >
              <el-option 
                v-for="owner in owners" 
                :key="owner.id" 
                :label="owner.name + ' - ' + owner.phone" 
                :value="owner.id" 
              />
            </el-select>
          </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="选择宠物" prop="petId">
            <el-select 
              v-model="form.petId" 
              placeholder="选择主人后自动加载" 
              filterable
              style="width: 100%"
              :disabled="!form.ownerId"
              :loading="loadingPets"
            >
              <el-option 
                v-for="pet in filteredPets" 
                :key="pet.id" 
                :label="pet.name + ' (' + getPetLabel(pet) + ')'" 
                :value="pet.id" 
              />
            </el-select>
            <el-text v-if="form.ownerId && filteredPets.length === 0" type="warning" size="small">
              该主人暂无宠物
            </el-text>
          </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="科室" prop="departmentId">
            <el-select v-model="form.departmentId" placeholder="请选择科室" style="width: 100%">
              <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id" />
            </el-select>
          </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预约医生" prop="doctorId">
            <el-select v-model="form.doctorId" placeholder="请选择医生" filterable style="width: 100%">
              <el-option v-for="doctor in doctors" :key="doctor.id" :label="doctor.name" :value="doctor.id" />
            </el-select>
          </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预约日期" prop="appointmentDate">
            <el-date-picker
              v-model="form.appointmentDate"
              type="date"
              placeholder="选择日期"
              value-format="YYYY-MM-DD"
              :disabled-date="disabledDate"
              style="width: 100%"
            />
          </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预约时间" prop="appointmentTime">
            <el-time-select
              v-model="form.appointmentTime"
              placeholder="选择时间"
              start="08:00"
              step="00:30"
              end="18:00"
              style="width: 100%"
            />
          </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预约类型" prop="appointmentType">
            <el-select v-model="form.appointmentType" placeholder="请选择类型" style="width: 100%">
              <el-option label="常规检查" value="ROUTINE" />
              <el-option label="急诊" value="EMERGENCY" />
              <el-option label="复诊" value="FOLLOW_UP" />
              <el-option label="疫苗接种" value="VACCINATION" />
            </el-select>
          </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="症状描述">
          <el-input v-model="form.symptoms" type="textarea" :rows="3" placeholder="请输入症状描述" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="预约详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="宠物名称">{{ currentAppointment.pet?.name }}</el-descriptions-item>
        <el-descriptions-item label="主人姓名">{{ currentAppointment.owner?.name }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentAppointment.owner?.phone }}</el-descriptions-item>
        <el-descriptions-item label="科室">{{ currentAppointment.department?.name }}</el-descriptions-item>
        <el-descriptions-item label="预约医生">{{ currentAppointment.doctor?.name || '未分配' }}</el-descriptions-item>
        <el-descriptions-item label="预约日期">{{ currentAppointment.appointmentDate }}</el-descriptions-item>
        <el-descriptions-item label="预约时间">{{ currentAppointment.appointmentTime }}</el-descriptions-item>
        <el-descriptions-item label="预约类型">
          <el-tag :type="getTypeTagType(currentAppointment.appointmentType)">
            {{ getTypeLabel(currentAppointment.appointmentType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTagType(currentAppointment.status)">
            {{ getStatusLabel(currentAppointment.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="症状描述" :span="2">
          {{ currentAppointment.symptoms || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ currentAppointment.remark || '无' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  getAppointments, createAppointment, updateAppointmentStatus
} from '@/api/appointment'
import { getPetOwners, getPetsByOwnerId } from '@/api/pet'

const loading = ref(false)
const loadingPets = ref(false)
const submitting = ref(false)
const appointments = ref([])
const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('新增预约')
const currentAppointment = ref({})
const formRef = ref(null)
const pets = ref([])
const owners = ref([])
const departments = ref([])
const doctors = ref([])

const searchForm = reactive({
  petName: '',
  status: null,
  appointmentDate: ''
})

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

const form = reactive({
  petId: null,
  ownerId: null,
  departmentId: null,
  doctorId: null,
  appointmentDate: '',
  appointmentTime: '',
  appointmentType: 'ROUTINE',
  symptoms: '',
  remark: ''
})

const rules = {
  ownerId: [{ required: true, message: '请选择宠物主人', trigger: 'change' }],
  petId: [{ required: true, message: '请选择宠物', trigger: 'change' }],
  departmentId: [{ required: true, message: '请选择科室', trigger: 'change' }],
  appointmentDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
  appointmentTime: [{ required: true, message: '请选择预约时间', trigger: 'change' }]
}

const filteredPets = computed(() => {
  if (!form.ownerId) return []
  return pets.value
})

const getPetLabel = (pet) => {
  const breed = pet.breed || '未知品种'
  const species = pet.species === 'DOG' ? '狗' : pet.species === 'CAT' ? '猫' : pet.species || ''
  return species ? `${species} - ${breed}` : breed
}

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const getTypeTagType = (type) => {
  const types = {
    ROUTINE: 'info',
    EMERGENCY: 'danger',
    FOLLOW_UP: 'warning',
    VACCINATION: 'success'
  }
  return types[type] || 'info'
}

const getTypeLabel = (type) => {
  const labels = {
    ROUTINE: '常规检查',
    EMERGENCY: '急诊',
    FOLLOW_UP: '复诊',
    VACCINATION: '疫苗接种'
  }
  return labels[type] || type
}

const getStatusTagType = (status) => {
  const types = {
    1: 'warning',
    2: 'primary',
    3: 'info',
    4: 'success',
    5: 'danger'
  }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  const labels = {
    1: '待确认',
    2: '已确认',
    3: '进行中',
    4: '已完成',
    5: '已取消'
  }
  return labels[status] || status
}

const handleOwnerChange = async (ownerId) => {
  if (!ownerId) {
    pets.value = []
    form.petId = null
    return
  }
  
  loadingPets.value = true
  form.petId = null
  
  try {
    const res = await getPetsByOwnerId(ownerId)
    pets.value = res.data || []
    
    if (pets.value.length === 0) {
      ElMessage.warning('该主人暂无宠物，请先添加宠物')
    } else if (pets.value.length === 1) {
      form.petId = pets.value[0].id
    }
  } catch (error) {
    ElMessage.error('加载宠物列表失败')
    console.error('加载宠物列表失败:', error)
  } finally {
    loadingPets.value = false
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAppointments()
    appointments.value = res.data || []
    pagination.total = appointments.value.length
  } catch (error) {
    console.error('获取预约列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchOwners = async () => {
  try {
    const res = await getPetOwners()
    owners.value = res.data || []
  } catch (error) {
    console.error('获取主人列表失败:', error)
  }
}

const handleSearch = () => {
  fetchData()
}

const handleReset = () => {
  searchForm.petName = ''
  searchForm.status = null
  searchForm.appointmentDate = ''
  fetchData()
}

const handleAdd = () => {
  dialogTitle.value = '新增预约'
  Object.assign(form, {
    petId: null,
    ownerId: null,
    departmentId: null,
    doctorId: null,
    appointmentDate: '',
    appointmentTime: '',
    appointmentType: 'ROUTINE',
    symptoms: '',
    remark: ''
  })
  pets.value = []
  dialogVisible.value = true
}

const handleView = (row) => {
  currentAppointment.value = row
  detailVisible.value = true
}

const handleUpdateStatus = async (row, status) => {
  try {
    await ElMessageBox.confirm(
      `确定要将预约状态更新为"${getStatusLabel(status)}"吗？`,
      '提示',
      { type: 'warning' }
    )
    await updateAppointmentStatus(row.id, status)
    ElMessage.success('状态更新成功')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('状态更新失败')
    }
  }
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', { type: 'warning' })
    await updateAppointmentStatus(row.id, 5)
    ElMessage.success('预约已取消')
    fetchData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
    }
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitting.value = true
  try {
    await createAppointment(form)
    ElMessage.success('预约创建成功')
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    ElMessage.error('创建失败：' + (error.message || '未知错误'))
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchData()
  fetchOwners()
})
</script>

<style scoped>
.appointment-page {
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
