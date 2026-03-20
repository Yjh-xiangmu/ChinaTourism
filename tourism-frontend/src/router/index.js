import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes = [
    // ----------------- 游客端路由 (需要登录才能看) -----------------
    {
        path: '/',
        component: () => import('../views/layout/TouristLayout.vue'),
        redirect: '/home',
        meta: { requiresAuth: true }, // 标记：这个父路由下的所有子页面都需要登录
        children: [
            { path: 'home', component: () => import('../views/tourist/Home.vue') },
            { path: 'spot-list', component: () => import('../views/tourist/SpotList.vue') },
            { path: 'spot/:id', component: () => import('../views/tourist/SpotDetail.vue') },
            { path: 'community', component: () => import('../views/tourist/Community.vue') },
            { path: 'user', component: () => import('../views/tourist/UserCenter.vue') }
        ]
    },

    // ----------------- 登录注册 (白名单，不需要登录) -----------------
    { path: '/login', component: () => import('../views/login/Login.vue') },
    { path: '/register', component: () => import('../views/login/Register.vue') },

    // ----------------- 管理员路由 (需要登录) -----------------
    {
        path: '/admin',
        component: () => import('../views/layout/AdminLayout.vue'),
        meta: { requiresAuth: true }, // 记得这里有登录守卫
        children: [
            { path: 'dashboard', component: () => import('../views/admin/Dashboard.vue') },
            { path: 'scenic-manage', component: () => import('../views/admin/ScenicManage.vue') },
            { path: 'ugc-audit', component: () => import('../views/admin/UgcAudit.vue') },
            { path: 'user-manage', component: () => import('../views/admin/UserManage.vue') },
            { path: 'feedback-manage', component: () => import('../views/admin/FeedbackManage.vue') },

        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// === 核心：全局前置守卫 (门禁系统) ===
router.beforeEach((to, from, next) => {
    // 1. 获取 token (假设存在 localStorage 里)
    const token = localStorage.getItem('user_token')

    // 2. 判断去的页面是否需要权限
    if (to.matched.some(record => record.meta.requiresAuth)) {
        // 如果需要权限，但没有 token
        if (!token) {
            ElMessage.warning('请先登录')
            next('/login') // 踢回登录页
        } else {
            next() // 有 token，放行
        }
    } else {
        // 不需要权限的页面 (如登录、注册)，直接放行
        next()
    }
})

export default router