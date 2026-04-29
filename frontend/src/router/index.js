import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', requiresAuth: true }
      },
      {
        path: 'appointment',
        name: 'Appointment',
        component: () => import('@/views/appointment/index.vue'),
        meta: { title: '预约挂号', requiresAuth: true }
      },
      {
        path: 'medical-record',
        name: 'MedicalRecord',
        component: () => import('@/views/medical-record/index.vue'),
        meta: { title: '病历管理', requiresAuth: true }
      },
      {
        path: 'treatment',
        name: 'Treatment',
        component: () => import('@/views/treatment/index.vue'),
        meta: { title: '治疗护理', requiresAuth: true }
      },
      {
        path: 'prescription',
        name: 'Prescription',
        component: () => import('@/views/prescription/index.vue'),
        meta: { title: '药品发放', requiresAuth: true }
      },
      {
        path: 'follow-up',
        name: 'FollowUp',
        component: () => import('@/views/follow-up/index.vue'),
        meta: { title: '康复随访', requiresAuth: true }
      },
      {
        path: 'notification',
        name: 'Notification',
        component: () => import('@/views/notification/index.vue'),
        meta: { title: '待办提醒', requiresAuth: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  document.title = to.meta.title ? `${to.meta.title} - 宠物医院管理系统` : '宠物医院管理系统'
  
  if (to.meta.requiresAuth && !userStore.token) {
    next('/login')
  } else {
    next()
  }
})

export default router
