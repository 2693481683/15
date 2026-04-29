<template>
  <div class="notification-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>待办提醒</span>
          <el-button type="primary" size="small" @click="handleMarkAllRead" v-if="unreadCount > 0">
            全部已读
          </el-button>
        </div>
      </template>
      
      <el-tabs v-model="activeTab">
        <el-tab-pane :label="`未读 (${unreadCount})`" name="unread">
          <el-timeline>
            <el-timeline-item
              v-for="(item, index) in unreadNotifications"
              :key="index"
              :type="getNotificationType(item.type)"
              :timestamp="formatTime(item.createdAt)"
              placement="top"
            >
              <el-card :class="['notification-card', 'unread']" shadow="hover">
                <div class="notification-header">
                  <span class="notification-title">{{ item.title }}</span>
                  <el-badge is-dot class="unread-dot" />
                </div>
                <p class="notification-content">{{ item.content }}</p>
                <div class="notification-footer">
                  <el-tag :type="getNotificationType(item.type)" size="small">
                    {{ getTypeLabel(item.type) }}
                  </el-tag>
                  <el-button type="primary" link size="small" @click="handleMarkRead(item)">
                    标记已读
                  </el-button>
                  <el-button type="text" link size="small" @click="handleView(item)" v-if="item.relatedId">
                    查看详情
                  </el-button>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-if="unreadNotifications.length === 0" description="暂无未读消息" />
        </el-tab-pane>
        
        <el-tab-pane label="全部" name="all">
          <el-timeline>
            <el-timeline-item
              v-for="(item, index) in allNotifications"
              :key="index"
              :type="getNotificationType(item.type)"
              :timestamp="formatTime(item.createdAt)"
              placement="top"
            >
              <el-card :class="['notification-card', item.isRead ? '' : 'unread']" shadow="hover">
                <div class="notification-header">
                  <span class="notification-title">{{ item.title }}</span>
                  <el-badge is-dot v-if="!item.isRead" class="unread-dot" />
                </div>
                <p class="notification-content">{{ item.content }}</p>
                <div class="notification-footer">
                  <el-tag :type="getNotificationType(item.type)" size="small">
                    {{ getTypeLabel(item.type) }}
                  </el-tag>
                  <el-button type="primary" link size="small" @click="handleMarkRead(item)" v-if="!item.isRead">
                    标记已读
                  </el-button>
                  <el-button type="text" link size="small" @click="handleView(item)" v-if="item.relatedId">
                    查看详情
                  </el-button>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-if="allNotifications.length === 0" description="暂无消息" />
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-card style="margin-top: 20px">
      <template #header>
        <span>待办事项统计</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="4">
          <el-statistic title="预约待确认" :value="stats.pendingAppointments" value-style="color: #E6A23C">
            <template #suffix>
              <el-icon style="color: #E6A23C"><Calendar /></el-icon>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="4">
          <el-statistic title="今日复诊" :value="stats.todayFollowUps" value-style="color: #F56C6C">
            <template #suffix>
              <el-icon style="color: #F56C6C"><Phone /></el-icon>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="4">
          <el-statistic title="库存预警" :value="stats.lowStockDrugs" value-style="color: #F56C6C">
            <template #suffix>
              <el-icon style="color: #F56C6C"><Warning /></el-icon>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="4">
          <el-statistic title="审批待办" :value="stats.pendingApprovals" value-style="color: #409EFF">
            <template #suffix>
              <el-icon style="color: #409EFF"><Document /></el-icon>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="4">
          <el-statistic title="设备维保" :value="stats.deviceMaintenances" value-style="color: #909399">
            <template #suffix>
              <el-icon style="color: #909399"><Tools /></el-icon>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="4">
          <el-statistic title="预约到诊" :value="stats.todayAppointments" value-style="color: #67C23A">
            <template #suffix>
              <el-icon style="color: #67C23A"><Clock /></el-icon>
            </template>
          </el-statistic>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Calendar, Phone, Warning, Document, Tools, Clock
} from '@element-plus/icons-vue'
import { markAsRead, markAllAsRead } from '@/api/notification'
import { useUserStore } from '@/store/user'
import dayjs from 'dayjs'

const userStore = useUserStore()
const loading = ref(false)
const activeTab = ref('unread')
const notifications = ref([])

const stats = reactive({
  pendingAppointments: 5,
  todayFollowUps: 3,
  lowStockDrugs: 2,
  pendingApprovals: 1,
  deviceMaintenances: 4,
  todayAppointments: 8
})

const unreadCount = computed(() => {
  return notifications.value.filter(n => !n.isRead).length
})

const unreadNotifications = computed(() => {
  return notifications.value.filter(n => !n.isRead)
})

const allNotifications = computed(() => {
  return notifications.value
})

const getNotificationType = (type) => {
  const types = {
    APPOINTMENT: 'primary',
    FOLLOW_UP: 'warning',
    INVENTORY: 'danger',
    APPROVAL: 'success',
    MAINTENANCE: 'info'
  }
  return types[type] || 'info'
}

const getTypeLabel = (type) => {
  const labels = {
    APPOINTMENT: '预约',
    FOLLOW_UP: '随访',
    INVENTORY: '库存',
    APPROVAL: '审批',
    MAINTENANCE: '设备维护'
  }
  return labels[type] || '其他'
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('YYYY-MM-DD HH:mm')
}

const fetchData = async () => {
  loading.value = true
  try {
    notifications.value = [
      {
        id: 1,
        title: '新预约通知',
        content: '您有一个新的预约：旺财 - 预约时间：2024-01-15 10:00',
        type: 'APPOINTMENT',
        isRead: false,
        relatedId: 1,
        createdAt: dayjs().subtract(1, 'hour').toISOString()
      },
      {
        id: 2,
        title: '随访提醒',
        content: '您有5位患者需要进行随访，请及时处理',
        type: 'FOLLOW_UP',
        isRead: false,
        relatedId: null,
        createdAt: dayjs().subtract(2, 'hour').toISOString()
      },
      {
        id: 3,
        title: '库存预警',
        content: '阿莫西林胶囊库存不足，请及时补充',
        type: 'INVENTORY',
        isRead: false,
        relatedId: 1,
        createdAt: dayjs().subtract(5, 'hour').toISOString()
      },
      {
        id: 4,
        title: '设备维保提醒',
        content: '宠物专用X光机需要进行定期维护',
        type: 'MAINTENANCE',
        isRead: true,
        relatedId: 1,
        createdAt: dayjs().subtract(1, 'day').toISOString()
      },
      {
        id: 5,
        title: '审批待办',
        content: '您有一个预算审批需要处理',
        type: 'APPROVAL',
        isRead: true,
        relatedId: 1,
        createdAt: dayjs().subtract(2, 'day').toISOString()
      }
    ]
  } catch (error) {
    console.error('获取通知列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleMarkRead = async (item) => {
  try {
    await markAsRead(item.id)
    item.isRead = true
    ElMessage.success('已标记为已读')
  } catch (error) {
    console.error('标记已读失败:', error)
  }
}

const handleMarkAllRead = async () => {
  try {
    await ElMessageBox.confirm('确定要将所有未读消息标记为已读吗？', '提示', { type: 'warning' })
    if (userStore.userInfo) {
      await markAllAsRead(userStore.userInfo.id)
    }
    notifications.value.forEach(n => n.isRead = true)
    ElMessage.success('已全部标记为已读')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('标记全部已读失败:', error)
    }
  }
}

const handleView = (item) => {
  ElMessage.info('即将跳转到详情页')
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.notification-page {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notification-card {
  transition: all 0.3s;
}

.notification-card.unread {
  border-left: 3px solid #409EFF;
  background-color: #f8f9fa;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.notification-title {
  font-weight: bold;
  color: #303133;
}

.notification-content {
  color: #606266;
  font-size: 14px;
  margin-bottom: 10px;
}

.notification-footer {
  display: flex;
  align-items: center;
  gap: 10px;
}

.unread-dot {
  margin-right: 5px;
}
</style>
