import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/monitor' },
  { path: '/monitor', component: () => import('@/views/MonitorView.vue') },
  { path: '/novels', component: () => import('@/views/NovelListView.vue') },
  { path: '/novels/:id', component: () => import('@/views/NovelDetailView.vue') },
  { path: '/sync-tasks', component: () => import('@/views/SyncTaskView.vue') }
]

export default createRouter({
  history: createWebHistory(),
  routes
})
