<template>
  <div>
    <div class="flex justify-between items-center mb-6">
      <h2 class="text-2xl font-bold text-gray-800">景点管理</h2>
      <button @click="handleAdd" class="bg-cyan-ink text-white px-4 py-2 rounded-lg hover:bg-cyan-800 transition flex items-center gap-2">
        <el-icon><Plus /></el-icon> 新增景点
      </button>
    </div>

    <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
      <el-table :data="tableData" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="封面图" width="120">
          <template #default="scope">
            <img :src="scope.row.coverImg || defaultImg" class="w-16 h-12 object-cover rounded" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="景点名称" width="150" font-weight="bold" />
        <el-table-column prop="level" label="等级" width="100" />
        <el-table-column label="位置"><template #default="scope">{{ scope.row.city }} · {{ scope.row.district }}</template></el-table-column>
        <el-table-column prop="category" label="分类" width="120" />

        <el-table-column label="操作" width="280">
          <template #default="scope">
            <el-button link type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button link type="warning" size="small" @click="openResourceManage(scope.row)">周边资源</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑景点' : '新增景点'" width="600px" align-center>
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <div class="flex gap-4">
          <el-form-item label="省份" class="flex-1"><el-input v-model="form.province" /></el-form-item>
          <el-form-item label="城市" class="flex-1"><el-input v-model="form.city" /></el-form-item>
        </div>
        <div class="flex gap-4">
          <el-form-item label="区域" class="flex-1"><el-input v-model="form.district" /></el-form-item>
          <el-form-item label="等级" class="flex-1"><el-select v-model="form.level"><el-option v-for="l in ['5A','4A','3A','未评级']" :key="l" :label="l" :value="l"/></el-select></el-form-item>
        </div>
        <el-form-item label="分类"><el-select v-model="form.category"><el-option v-for="c in ['自然风光','人文古迹','网红打卡','红色旅游']" :key="c" :label="c" :value="c"/></el-select></el-form-item>
        <el-form-item label="封面图">
          <el-upload action="http://localhost:8080/file/upload" :show-file-list="false" :on-success="(res)=>{if(res.code===200)form.coverImg='http://localhost:8080'+res.data}">
            <img v-if="form.coverImg" :src="form.coverImg" class="w-32 h-20 object-cover rounded border" />
            <el-icon v-else class="border border-dashed p-4 rounded text-gray-400"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" /></el-form-item>
        <el-form-item label="时间"><el-input v-model="form.openTime" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.intro" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" class="bg-cyan-ink border-none">保存</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="resourceDrawerVisible" title="周边资源管理" size="600px">
      <template #header>
        <div class="font-bold text-lg text-gray-800">周边管理 - {{ currentSpotName }}</div>
      </template>

      <el-tabs v-model="resourceTab">
        <el-tab-pane label="周边·下榻" name="hotel">
          <div class="mb-4"><el-button type="primary" size="small" @click="openResDialog('hotel')">新增酒店</el-button></div>
          <el-table :data="hotelList" size="small" border>
            <el-table-column label="图片" width="80"><template #default="s"><img :src="s.row.coverImg" class="w-10 h-10 object-cover"/></template></el-table-column>
            <el-table-column prop="name" label="名称" />
            <el-table-column prop="price" label="价格" width="80" />
            <el-table-column label="操作" width="120">
              <template #default="s">
                <el-button link type="primary" size="small" @click="editRes(s.row, 'hotel')">编辑</el-button>
                <el-button link type="danger" size="small" @click="delRes(s.row.id, 'hotel')">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="周边·寻味" name="food">
          <div class="mb-4"><el-button type="primary" size="small" @click="openResDialog('food')">新增美食</el-button></div>
          <el-table :data="foodList" size="small" border>
            <el-table-column label="图片" width="80"><template #default="s"><img :src="s.row.coverImg" class="w-10 h-10 object-cover"/></template></el-table-column>
            <el-table-column prop="name" label="名称" />
            <el-table-column prop="avgCost" label="人均" width="80" />
            <el-table-column label="操作" width="120">
              <template #default="s">
                <el-button link type="primary" size="small" @click="editRes(s.row, 'food')">编辑</el-button>
                <el-button link type="danger" size="small" @click="delRes(s.row.id, 'food')">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-drawer>

    <el-dialog v-model="resDialogVisible" :title="resType==='hotel'?'酒店编辑':'美食编辑'" width="500px" align-center append-to-body>
      <el-form :model="resForm" label-width="80px">
        <el-form-item label="名称"><el-input v-model="resForm.name" /></el-form-item>
        <el-form-item label="图片">
          <el-upload action="http://localhost:8080/file/upload" :show-file-list="false" :on-success="(res)=>{if(res.code===200)resForm.coverImg='http://localhost:8080'+res.data}">
            <img v-if="resForm.coverImg" :src="resForm.coverImg" class="w-24 h-24 object-cover rounded border" />
            <el-icon v-else class="border border-dashed p-4"><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <template v-if="resType === 'hotel'">
          <el-form-item label="价格"><el-input v-model="resForm.price" type="number" /></el-form-item>
          <el-form-item label="距离"><el-input v-model="resForm.distanceDesc" placeholder="如：距景区步行5分钟" /></el-form-item>
          <el-form-item label="电话"><el-input v-model="resForm.contactInfo" /></el-form-item>
        </template>

        <template v-else>
          <el-form-item label="人均"><el-input v-model="resForm.avgCost" type="number" /></el-form-item>
          <el-form-item label="位置"><el-input v-model="resForm.locationDesc" placeholder="如：南门出口左转" /></el-form-item>
          <el-form-item label="推荐菜"><el-input v-model="resForm.recommendDishes" placeholder="逗号分隔" /></el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="resDialogVisible=false">取消</el-button>
        <el-button type="primary" @click="submitRes" class="bg-cyan-ink border-none">保存</el-button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const defaultImg = 'https://picsum.photos/id/1015/200/200'
const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({})

// 景点基础管理
const fetchList = () => { loading.value=true; request.get('/spot/list').then(res => tableData.value=res).finally(()=>loading.value=false) }
const handleAdd = () => { isEdit.value=false; Object.keys(form).forEach(k=>delete form[k]); dialogVisible.value=true }
const handleEdit = (row) => { isEdit.value=true; Object.assign(form, row); dialogVisible.value=true }
const handleSubmit = () => {
  const url = isEdit.value ? '/admin/spot/update' : '/admin/spot/add'
  request.post(url, form).then(() => { ElMessage.success('保存成功'); dialogVisible.value=false; fetchList() })
}
const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除?').then(()=>request.delete(`/admin/spot/delete/${id}`).then(()=>{ ElMessage.success('删除成功'); fetchList() }))
}

// ================= 周边资源管理逻辑 =================
const resourceDrawerVisible = ref(false)
const currentSpotId = ref(null)
const currentSpotName = ref('')
const resourceTab = ref('hotel')
const hotelList = ref([])
const foodList = ref([])

// 打开资源抽屉
const openResourceManage = (row) => {
  currentSpotId.value = row.id
  currentSpotName.value = row.name
  resourceDrawerVisible.value = true
  fetchResources()
}

// 获取该景点的资源
const fetchResources = () => {
  request.get(`/spot/hotels/${currentSpotId.value}`).then(res => hotelList.value = res)
  request.get(`/spot/foods/${currentSpotId.value}`).then(res => foodList.value = res)
}

// 资源增删改
const resDialogVisible = ref(false)
const resType = ref('hotel') // 'hotel' or 'food'
const resForm = reactive({})

const openResDialog = (type) => {
  resType.value = type
  Object.keys(resForm).forEach(k => delete resForm[k])
  resForm.spotId = currentSpotId.value // 自动关联当前景点
  resDialogVisible.value = true
}

const editRes = (row, type) => {
  resType.value = type
  Object.assign(resForm, row)
  resDialogVisible.value = true
}

const submitRes = () => {
  const url = `/admin/${resType.value}/${resForm.id ? 'update' : 'add'}`
  request.post(url, resForm).then(() => {
    ElMessage.success('保存成功')
    resDialogVisible.value = false
    fetchResources() // 刷新列表
  })
}

const delRes = (id, type) => {
  ElMessageBox.confirm('确定删除?').then(() => {
    request.delete(`/admin/${type}/delete/${id}`).then(() => {
      ElMessage.success('删除成功')
      fetchResources()
    })
  })
}

onMounted(() => fetchList())
</script>