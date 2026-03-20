<template>
  <div>
    <h2 class="text-2xl font-bold text-gray-800 mb-6">用户管理</h2>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />

        <el-table-column label="头像" width="80">
          <template #default="scope">
            <img :src="scope.row.avatar || defaultAvatar" class="w-10 h-10 rounded-full border border-gray-100" />
          </template>
        </el-table-column>

        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />

        <el-table-column prop="role" label="角色" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.role === 'ADMIN' ? 'danger' : 'info'" effect="light" size="small">
              {{ scope.row.role === 'ADMIN' ? '管理员' : '游客' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="注册时间" width="170">
          <template #default="scope">{{ scope.row.createTime?.replace('T',' ') }}</template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template #default="scope">
            <el-tag v-if="scope.row.status === 0" type="danger" size="small">已封禁</el-tag>
            <el-tag v-else type="success" size="small">正常</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" min-width="200">
          <template #default="scope">
            <div v-if="scope.row.role !== 'ADMIN'">
              <el-button
                  v-if="scope.row.status !== 0"
                  size="small"
                  type="danger"
                  plain
                  @click="handleStatus(scope.row, 0)"
              >
                封禁
              </el-button>
              <el-button
                  v-else
                  size="small"
                  type="success"
                  plain
                  @click="handleStatus(scope.row, 1)"
              >
                解封
              </el-button>

              <el-button
                  size="small"
                  type="warning"
                  link
                  @click="handleResetPwd(scope.row)"
              >
                重置密码
              </el-button>
            </div>
            <div v-else class="text-gray-400 text-xs italic">不可操作</div>
          </template>
        </el-table-column>

      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

const fetchList = () => {
  loading.value = true
  request.get('/admin/user/list').then(res => {
    tableData.value = res
  }).finally(() => {
    loading.value = false
  })
}

// 修改状态 (0禁用 1正常)
const handleStatus = (row, status) => {
  const action = status === 0 ? '封禁' : '解封'
  ElMessageBox.confirm(`确定要${action}用户 "${row.nickname || row.username}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: status === 0 ? 'warning' : 'success'
  }).then(() => {
    request.post('/admin/user/status', { id: row.id, status: status }).then(() => {
      ElMessage.success(`${action}成功`)
      fetchList() // 刷新列表
    })
  })
}

// 重置密码
const handleResetPwd = (row) => {
  ElMessageBox.confirm(`确定将用户 "${row.username}" 的密码重置为 123456 吗？`, '高风险操作', {
    confirmButtonText: '重置',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.post('/admin/user/reset-pwd', { id: row.id }).then(() => {
      ElMessage.success('密码已重置')
    })
  })
}

onMounted(() => {
  fetchList()
})
</script>