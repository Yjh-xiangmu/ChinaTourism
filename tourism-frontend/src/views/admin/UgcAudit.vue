<template>
  <div>
    <h2 class="text-2xl font-bold text-gray-800 mb-6">内容审核</h2>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />

        <el-table-column label="首图" width="100">
          <template #default="scope">
            <img :src="getImage(scope.row.images)[0]" class="w-16 h-12 object-cover rounded border border-gray-200" />
          </template>
        </el-table-column>

        <el-table-column prop="title" label="标题" width="200" show-overflow-tooltip font-weight="bold" />

        <el-table-column label="作者" width="150">
          <template #default="scope">
            <div class="flex items-center gap-2">
              <img :src="scope.row.userAvatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" class="w-6 h-6 rounded-full" />
              <span class="text-sm text-gray-600">{{ scope.row.userNickname }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="publishTime" label="发布时间" width="180">
          <template #default="scope">
            {{ scope.row.publishTime?.replace('T', ' ').substring(0, 16) }}
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 1" type="success">已发布</el-tag>
            <el-tag v-else-if="scope.row.status === 2" type="danger">已驳回</el-tag>
            <el-tag v-else type="warning">待审核</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" min-width="200">
          <template #default="scope">
            <el-button size="small" type="primary" plain @click="openDetail(scope.row)">查看详情</el-button>

            <template v-if="scope.row.status === 0">
              <el-button size="small" type="success" @click="handleAudit(scope.row, 1)">通过</el-button>
              <el-button size="small" type="warning" @click="handleAudit(scope.row, 2)">驳回</el-button>
            </template>

            <el-button v-else size="small" type="danger" link @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="detailVisible" title="帖子详情审核" width="700px" align-center destroy-on-close>
      <div v-if="currentPost" class="space-y-6">

        <div class="flex justify-between items-center border-b border-gray-100 pb-4">
          <div class="flex items-center gap-3">
            <img :src="currentPost.userAvatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" class="w-10 h-10 rounded-full border border-gray-200" />
            <div>
              <p class="font-bold text-gray-800">{{ currentPost.userNickname }}</p>
              <p class="text-xs text-gray-500">发布于 {{ currentPost.publishTime?.replace('T', ' ') }}</p>
            </div>
          </div>
          <div v-if="currentPost.spotName" class="bg-gray-100 text-gray-600 px-3 py-1 rounded-full text-xs font-bold">
            📍 {{ currentPost.spotName }}
          </div>
        </div>

        <div>
          <h3 class="text-xl font-bold text-gray-900 mb-3">{{ currentPost.title }}</h3>
          <div class="text-gray-700 leading-relaxed whitespace-pre-wrap bg-gray-50 p-4 rounded-lg">
            {{ currentPost.content }}
          </div>
        </div>

        <div>
          <h4 class="text-sm font-bold text-gray-500 mb-3">配图 ({{ getImage(currentPost.images).length }}张)</h4>
          <div class="grid grid-cols-3 gap-4">
            <div v-for="(img, idx) in getImage(currentPost.images)" :key="idx" class="aspect-square rounded-lg overflow-hidden border border-gray-200 bg-gray-100 relative group">
              <img :src="img" class="w-full h-full object-cover cursor-zoom-in" @click="handlePreview(img)" />
            </div>
          </div>
        </div>

      </div>

      <template #footer>
        <div class="flex justify-between items-center w-full">
          <span class="text-sm text-gray-400">请仔细核对内容合规性</span>
          <div>
            <el-button @click="detailVisible = false">取消</el-button>
            <template v-if="currentPost?.status === 0">
              <el-button type="warning" @click="handleAudit(currentPost, 2)">驳回</el-button>
              <el-button type="success" @click="handleAudit(currentPost, 1)">通过审核</el-button>
            </template>
          </div>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="previewVisible" width="800px" align-center class="bg-transparent shadow-none">
      <img :src="previewUrl" class="w-full h-auto rounded-lg" />
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const tableData = ref([])
const detailVisible = ref(false)
const previewVisible = ref(false)
const previewUrl = ref('')
const currentPost = ref(null)

// 获取列表
const fetchList = () => {
  loading.value = true
  request.get('/ugc/admin/list').then(res => {
    tableData.value = res
  }).finally(() => {
    loading.value = false
  })
}

// 打开详情弹窗
const openDetail = (row) => {
  currentPost.value = row
  detailVisible.value = true
}

// 预览大图
const handlePreview = (url) => {
  previewUrl.value = url
  previewVisible.value = true
}

// 审核操作 (status: 1通过, 2驳回)
const handleAudit = (row, status) => {
  const actionText = status === 1 ? '通过' : '驳回'

  // 如果是在弹窗里操作，不需要二次确认，直接操作更爽快
  // 这里为了安全还是保留确认框，或者你可以去掉
  ElMessageBox.confirm(`确定要${actionText}这篇帖子吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: status === 1 ? 'success' : 'warning'
  }).then(() => {
    request.post('/ugc/admin/audit', { id: row.id, status: status }).then(res => {
      ElMessage.success('操作成功')
      detailVisible.value = false // 关闭弹窗
      fetchList() // 刷新列表
    })
  })
}

// 删除操作
const handleDelete = (id) => {
  ElMessageBox.confirm('确定要彻底删除吗？不可恢复', '警告', { type: 'error' })
      .then(() => {
        request.delete(`/ugc/admin/delete/${id}`).then(res => {
          ElMessage.success('删除成功')
          fetchList()
        })
      })
}

// 解析 JSON 图片数组
const getImage = (json) => {
  try {
    const arr = JSON.parse(json)
    return Array.isArray(arr) ? arr : []
  } catch (e) {
    return []
  }
}

onMounted(() => {
  fetchList()
})
</script>