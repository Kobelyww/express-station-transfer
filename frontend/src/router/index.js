import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  { path: '/login', component: () => import('../views/Login.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    redirect: '/station/orders',
    children: [
      { path: 'station/orders', component: () => import('../views/station/Orders.vue') },
      { path: 'dispatch/vehicles', component: () => import('../views/dispatch/Vehicles.vue') },
      { path: 'dispatch/assign', component: () => import('../views/dispatch/Assign.vue') },
      { path: 'dispatch/monitor', component: () => import('../views/dispatch/Monitor.vue') },
      { path: 'stats/ledger', component: () => import('../views/stats/Ledger.vue') },
      { path: 'stats/dashboard', component: () => import('../views/stats/Dashboard.vue') }
    ]
  },
  { path: '/mobile/sign', component: () => import('../views/mobile/Sign.vue'), meta: { public: true } }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
  const store = useUserStore()
  if (!to.meta.public && !store.token) next('/login')
  else next()
})

export default router
