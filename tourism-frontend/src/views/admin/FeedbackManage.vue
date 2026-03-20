<template>
  <div>
    <h2 class="text-2xl font-bold text-gray-800 mb-6">意见反馈</h2>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />

        <el-table-column prop="userId" label="用户ID" width="100" />

        <el-table-column prop="content" label="反馈内容">
          <template #default="scope">
            <p class="line-clamp-2">{{ scope.row.content }}</p>
          </template>
        </el-table-column>

        <el-table-column prop="contact" label="联系方式" width="200" />

        <el-table-column prop="createTime" label="提交时间" width="180">
          <template #default="scope">{{ scope.row.createTime?.replace('T',' ') }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])

const fetchList = () => {
  loading.value = true
  request.get('/admin/feedback/list').then(res => {
    tableData.value = res
  }).finally(() => {
    loading.value = false
  })
}

onMounted(() => {
  fetchList()
})
</script>