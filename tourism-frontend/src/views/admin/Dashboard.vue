<template>
  <div>
    <h2 className="text-2xl font-bold text-gray-800 mb-6">数据概览</h2>

    <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
      <div
          className="bg-white p-6 rounded-xl shadow-sm border border-gray-100 flex items-center gap-4 transition hover:shadow-md">
        <div className="w-12 h-12 rounded-full bg-blue-50 text-blue-500 flex items-center justify-center">
          <el-icon size="24">
            <MapLocation/>
          </el-icon>
        </div>
        <div>
          <p className="text-gray-500 text-sm">收录景点</p>
          <p className="text-2xl font-bold text-gray-800">{{ stats.spotCount }}</p>
        </div>
      </div>

      <div
          className="bg-white p-6 rounded-xl shadow-sm border border-gray-100 flex items-center gap-4 transition hover:shadow-md">
        <div className="w-12 h-12 rounded-full bg-purple-50 text-purple-500 flex items-center justify-center">
          <el-icon size="24">
            <DocumentChecked/>
          </el-icon>
        </div>
        <div>
          <p className="text-gray-500 text-sm">累积游记</p>
          <p className="text-2xl font-bold text-gray-800">{{ stats.logCount }}</p>
        </div>
      </div>

      <div
          className="bg-white p-6 rounded-xl shadow-sm border border-gray-100 flex items-center gap-4 transition hover:shadow-md">
        <div className="w-12 h-12 rounded-full bg-orange-50 text-orange-500 flex items-center justify-center">
          <el-icon size="24">
            <User/>
          </el-icon>
        </div>
        <div>
          <p className="text-gray-500 text-sm">注册用户</p>
          <p className="text-2xl font-bold text-gray-800">{{ stats.userCount }}</p>
        </div>
      </div>

      <div
          className="bg-white p-6 rounded-xl shadow-sm border border-gray-100 flex items-center gap-4 transition hover:shadow-md">
        <div className="w-12 h-12 rounded-full bg-green-50 text-green-500 flex items-center justify-center">
          <el-icon size="24">
            <ChatLineSquare/>
          </el-icon>
        </div>
        <div>
          <p className="text-gray-500 text-sm">收到反馈</p>
          <p className="text-2xl font-bold text-gray-800">{{ stats.feedbackCount }}</p>
        </div>
      </div>
    </div>

    <div
        className="bg-gradient-to-r from-cyan-ink to-blue-900 rounded-2xl p-8 text-white shadow-lg relative overflow-hidden">
      <div className="relative z-10">
        <h3 className="text-2xl font-bold mb-2">欢迎回来，管理员</h3>
        <p className="opacity-80">这里是云游山海的控制中心。您可以管理景点数据、审核社区内容、查看用户反馈。</p>
      </div>
      <el-icon className="absolute -right-10 -bottom-10 text-white opacity-10" size="200">
        <DataLine/>
      </el-icon>
    </div>
  </div>
</template>

<script setup>
import {ref, onMounted} from 'vue'
import {MapLocation, DocumentChecked, User, DataLine, ChatLineSquare} from '@element-plus/icons-vue'
import request from '@/utils/request'

const stats = ref({
  spotCount: 0,
  logCount: 0,
  userCount: 0,
  feedbackCount: 0
})

onMounted(() => {
  request.get('/admin/stats').then(res => {
    stats.value = res
  })
})
</script>