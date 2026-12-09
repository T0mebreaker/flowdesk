import { createRouter, createWebHistory } from 'vue-router'
import { getSession } from '../utils/session.js'
import AppLayout from '../layouts/AppLayout.vue'
import LoginView from '../views/LoginView.vue'
import DashboardView from '../views/DashboardView.vue'
import TicketsView from '../views/TicketsView.vue'
import UsersView from '../views/UsersView.vue'
import CategoriesView from '../views/CategoriesView.vue'
const router = createRouter({ history: createWebHistory(), routes: [
  { path: '/login', component: LoginView, meta: { public: true } },
  { path: '/', component: AppLayout, children: [
    { path: '', redirect: '/dashboard' },
    { path: 'dashboard', component: DashboardView },
    { path: 'tickets', component: TicketsView },
    { path: 'users', component: UsersView, meta: { admin: true } },
    { path: 'categories', component: CategoriesView, meta: { admin: true } }
  ] },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
] })
router.beforeEach(to => {
  const session = getSession()
  if (!to.meta.public && !session?.token) return '/login'
  if (to.path === '/login' && session?.token) return '/dashboard'
  if (to.meta.admin && session?.user?.role !== 'ADMIN') return '/dashboard'
})
export default router
