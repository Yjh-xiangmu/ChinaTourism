<template>
  <div class="flex h-screen bg-gray-100">
    <div class="w-64 bg-cyan-ink text-white flex flex-col shadow-xl z-20">
      <div class="h-16 flex items-center justify-center font-serif text-xl font-bold border-b border-cyan-800 tracking-widest">
        云游山海 · 管理
      </div>

      <div class="flex-1 py-6">
        <router-link
            to="/admin/dashboard"
            class="flex items-center px-6 py-3 hover:bg-cyan-800 transition text-gray-300 hover:text-white"
            active-class="bg-cyan-800 text-white border-r-4 border-gold-accent"
        >
          <el-icon class="mr-3"><DataLine /></el-icon> 数据概览
        </router-link>

        <router-link
            to="/admin/scenic-manage"
            class="flex items-center px-6 py-3 hover:bg-cyan-800 transition text-gray-300 hover:text-white"
            active-class="bg-cyan-800 text-white border-r-4 border-gold-accent"
        >
          <el-icon class="mr-3"><MapLocation /></el-icon> 景点管理
        </router-link>

        <router-link
            to="/admin/ugc-audit"
            class="flex items-center px-6 py-3 hover:bg-cyan-800 transition text-gray-300 hover:text-white"
            active-class="bg-cyan-800 text-white border-r-4 border-gold-accent"
        >
          <el-icon class="mr-3"><DocumentChecked /></el-icon> 内容审核
        </router-link>
      </div>
      <router-link
          to="/admin/user-manage"
          class="flex items-center px-6 py-3 hover:bg-cyan-800 transition text-gray-300 hover:text-white"
          active-class="bg-cyan-800 text-white border-r-4 border-gold-accent"
      >
        <el-icon class="mr-3"><User /></el-icon> 用户管理
      </router-link>

      <router-link
          to="/admin/feedback-manage"
          class="flex items-center px-6 py-3 hover:bg-cyan-800 transition text-gray-300 hover:text-white"
          active-class="bg-cyan-800 text-white border-r-4 border-gold-accent"
      >
        <el-icon class="mr-3"><ChatLineSquare /></el-icon> 意见反馈
      </router-link>

      <div class="p-4 border-t border-cyan-800">
        <button @click="handleLogout" class="flex items-center text-gray-400 hover:text-white transition text-sm">
          <el-icon class="mr-2"><SwitchButton /></el-icon> 退出登录
        </button>
      </div>
    </div>

    <div class="flex-1 flex flex-col overflow-hidden">
      <div class="h-16 bg-white shadow-sm flex items-center justify-between px-8 z-10">
        <span class="text-gray-500 text-sm">欢迎回来，管理员</span>
        <div class="flex items-center gap-3">
          <div class="w-8 h-8 rounded-full bg-cyan-100 flex items-center justify-center text-cyan-ink font-bold">
            A
          </div>
          <span class="font-bold text-gray-700">Admin</span>
        </div>
      </div>

      <div class="flex-1 overflow-auto p-8">
        <router-view></router-view>
      </div>
    </div>
  </div>
</template>

<script setup>
import { DataLine, MapLocation, DocumentChecked, SwitchButton } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()

const handleLogout = () => {
  localStorage.removeItem('user_token')
  localStorage.removeItem('user_info')
  ElMessage.success('已退出管理后台')
  router.push('/login')
}
</script>