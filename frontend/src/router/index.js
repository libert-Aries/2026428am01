import { createRouter, createWebHistory } from 'vue-router'
import Home from '@/views/Home.vue'
import RoomList from '@/views/room/RoomList.vue'
import AvailableRooms from '@/views/room/AvailableRooms.vue'
import ReservationList from '@/views/reservation/ReservationList.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home,
    meta: { title: '首页' }
  },
  {
    path: '/room/list',
    name: 'RoomList',
    component: RoomList,
    meta: { title: '客房列表' }
  },
  {
    path: '/room/available',
    name: 'AvailableRooms',
    component: AvailableRooms,
    meta: { title: '空房查询' }
  },
  {
    path: '/reservation/list',
    name: 'ReservationList',
    component: ReservationList,
    meta: { title: '预约管理' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 酒店客房管理系统` : '酒店客房管理系统'
  next()
})

export default router
