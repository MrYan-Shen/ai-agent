import { createRouter, createWebHistory } from 'vue-router'

import Home from '../pages/Home.vue'
import LoveChat from '../pages/LoveChat.vue'
import ManusChat from '../pages/ManusChat.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'Home',
      component: Home
    },
    {
      path: '/love',
      name: 'LoveChat',
      component: LoveChat
    },
    {
      path: '/manus',
      name: 'ManusChat',
      component: ManusChat
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/'
    }
  ]
})

export default router

