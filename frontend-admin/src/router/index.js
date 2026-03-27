import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/material'
  },
  {
    path: '/material',
    name: 'material',
    component: () => import('../views/MaterialView.vue')
  },
  {
    path: '/borrow',
    name: 'borrow',
    component: () => import('../views/BorrowView.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
