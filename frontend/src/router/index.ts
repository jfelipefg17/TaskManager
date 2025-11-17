import { createRouter, createWebHistory, type RouteRecordRaw  } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'home',
    redirect: '/tasks/remaining'
  },
  {
    path: '/tasks',
    redirect: '/tasks/remaining'
  },
  {
    path: '/tasks/remaining',
    name: 'tasks-remaining',
    component: () => import('@/pages/RemainingTasksPage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/tasks/create',
    name: 'task-create',
    component: () => import('@/pages/TaskCreatePage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/tasks/:id',
    name: 'task-details',
    component: () => import('@/pages/TaskDetailsPage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/tasks/:id/edit',
    name: 'task-edit',
    component: () => import('@/pages/TaskEditPage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/tasks/completed',
    name: 'tasks-completed',
    component: () => import('@/pages/CompletedTasksPage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/tasks/late',
    name: 'tasks-late',
    component: () => import('@/pages/LateTasksPage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/profile',
    name: 'user-profile',
    component: () => import('@/pages/UserProfilePage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/profile/change-username',
    name: 'change-username',
    component: () => import('@/pages/ChangeUsernamePage.vue'),
    meta: { requiresAuth: false }
  }
  ,
  {
    path: '/profile/email-preferences',
    name: 'email-preferences',
    component: () => import('@/pages/EmailPreferencesPage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/teams/:id',
    name: 'team-details',
    component: () => import('@/pages/TeamDetailsPage.vue'),
    meta: { requiresAuth: false }
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

export default router
