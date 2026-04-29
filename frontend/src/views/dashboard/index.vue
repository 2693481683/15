<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409EFF">
              <el-icon :size="24"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.todayAppointments }}</div>
              <div class="stat-label">今日预约</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67C23A">
              <el-icon :size="24"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.todayTreatments }}</div>
              <div class="stat-label">今日诊疗</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #E6A23C">
              <el-icon :size="24"><MedicineBox /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.lowStockDrugs }}</div>
              <div class="stat-label">库存预警</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #F56C6C">
              <el-icon :size="24"><Bell /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.pendingFollowUps }}</div>
              <div class="stat-label">待随访</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>待办事项</span>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="(item, index) in pendingItems"
              :key="index"
              :type="item.type"
              :timestamp="item.time"
              placement="top"
            >
              <el-card>
                <h4>{{ item.title }}</h4>
                <p style="font-size: 12px; color: #909399; margin-top: 8px">{{ item.description }}</p>
              </el-card>
            </el-timeline-item>
            <el-timeline-item v-if="pendingItems.length === 0" type="info">
              <p style="color: #909399; text-align: center; padding: 20px">暂无待办事项</p>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>今日预约列表</span>
            <el-button type="primary" size="small" style="float: right" @click="$router.push('/appointment')">
              查看全部
            </el-button>
          </template>
          <el-table :data="todayAppointments" style="width: 100%">
            <el-table-column prop="pet.name" label="宠物名称" width="100" />
            <el-table-column prop="appointmentTime" label="预约时间" width="100" />
            <el-table-column prop="appointmentType" label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getTypeTagType(row.appointmentType)">
                  {{ getTypeLabel(row.appointmentType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.status)">
                  {{ getStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="todayAppointments.length === 0" description="今日暂无预约" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import {
  Calendar, Document, MedicineBox, Bell
} from '@element-plus/icons-vue'

const statistics = reactive({
  todayAppointments: 0,
  todayTreatments: 0,
  lowStockDrugs: 0,
  pendingFollowUps: 0
})

const pendingItems = ref([
  {
    title: '预约确认',
    description: '有3个新的预约需要确认',
    time: '今天',
    type: 'primary'
  },
  {
    title: '病历待完善',
    description: '有2份病历需要完善诊断信息',
    time: '今天',
    type: 'warning'
  },
  {
    title: '随访提醒',
    description: '有5位患者需要进行随访',
    time: '今天',
    type: 'danger'
  }
])

const todayAppointments = ref([])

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
    PENDING: 'warning',
    CONFIRMED: 'primary',
    IN_PROGRESS: 'info',
    COMPLETED: 'success',
    CANCELLED: 'danger'
  }
  return types[status] || 'info'
}

const getStatusLabel = (status) => {
  const labels = {
    PENDING: '待确认',
    CONFIRMED: '已确认',
    IN_PROGRESS: '进行中',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return labels[status] || status
}

onMounted(() => {
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.stat-card {
  height: 120px;
}

.stat-content {
  display: flex;
  align-items: center;
  height: 100%;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-right: 20px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}
</style>
