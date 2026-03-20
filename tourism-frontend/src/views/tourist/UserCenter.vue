<template>
  <div class="min-h-screen bg-rice-paper">
    <div class="pt-24 max-w-5xl mx-auto px-4 pb-12">

      <div class="bg-white rounded-2xl shadow-sm overflow-hidden mb-8 border border-gray-100">
        <div class="h-32 bg-cyan-ink relative">
          <div class="absolute -bottom-10 left-8 group cursor-pointer" @click="openEditDialog">
            <img :src="userInfo.avatar || defaultAvatar" class="w-24 h-24 rounded-full border-4 border-white bg-white object-cover transition duration-300 group-hover:brightness-90" />
            <div class="absolute inset-0 bg-black/30 rounded-full flex items-center justify-center opacity-0 group-hover:opacity-100 transition duration-300">
              <el-icon class="text-white font-bold"><Edit /></el-icon>
            </div>
          </div>
        </div>
        <div class="pt-12 pb-6 px-8 flex justify-between items-end">
          <div>
            <h2 class="text-2xl font-bold text-gray-800 mb-1">{{ userInfo.nickname || userInfo.username || '云游居士' }}</h2>
            <p class="text-gray-500 text-sm flex items-center gap-2">
              <span>{{ userInfo.tags || '暂无个性签名' }}</span>
              <span class="w-px h-3 bg-gray-300"></span>
              <span>ID: {{ userInfo.username }}</span>
            </p>
          </div>
          <button @click="openEditDialog" class="border border-gray-300 px-5 py-1.5 rounded-full text-sm hover:bg-gray-50 hover:text-cyan-ink transition text-gray-600">编辑资料</button>
        </div>
      </div>

      <div class="grid grid-cols-1 md:grid-cols-4 gap-6">
        <div class="md:col-span-1">
          <div class="bg-white p-2 rounded-xl shadow-sm border border-gray-100 sticky top-24">
            <ul class="space-y-1">
              <li v-for="tab in tabs" :key="tab.id" @click="currentTab = tab.id"
                  :class="['flex items-center gap-3 p-3 rounded-lg cursor-pointer transition-all duration-200 text-sm font-medium', currentTab === tab.id ? 'bg-cyan-50 text-cyan-ink' : 'text-gray-600 hover:bg-gray-50']">
                <el-icon :size="18"><component :is="tab.icon" /></el-icon>
                {{ tab.label }}
              </li>

              <div class="h-px bg-gray-100 my-2 mx-2"></div>

              <li @click="handleLogout" class="flex items-center gap-3 p-3 rounded-lg cursor-pointer transition-all duration-200 text-sm font-medium text-red-500 hover:bg-red-50">
                <el-icon :size="18"><SwitchButton /></el-icon>
                退出登录
              </li>
            </ul>
          </div>
        </div>

        <div class="md:col-span-3">
          <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-100 min-h-[400px]">

            <h3 class="font-bold text-lg mb-6 border-l-4 border-cyan-ink pl-3 flex items-center justify-between">
              {{ currentTabLabel }}
              <span v-if="currentTab !== 'feedback'" class="text-xs font-normal text-gray-400 bg-gray-50 px-2 py-1 rounded">共 {{ displayList.length }} 条记录</span>
            </h3>

            <div v-if="currentTab !== 'feedback'">
              <div v-if="displayList.length > 0" class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div v-for="item in displayList" :key="item.id" class="flex gap-4 border border-gray-100 p-3 rounded-lg hover:shadow-md transition cursor-pointer group bg-white" @click="handleCardClick(item)">
                  <div class="w-24 h-24 rounded-lg overflow-hidden shrink-0 bg-gray-100">
                    <img :src="item.img" class="w-full h-full object-cover group-hover:scale-110 transition duration-500" />
                  </div>
                  <div class="flex flex-col justify-between py-1 flex-1 min-w-0">
                    <div>
                      <h4 class="font-bold text-gray-800 text-sm line-clamp-1 mb-1">{{ item.title }}</h4>
                      <div class="text-xs text-gray-500 bg-gray-50 inline-block px-1.5 py-0.5 rounded truncate max-w-full">{{ item.subTitle }}</div>
                    </div>
                    <div class="flex justify-between items-end">
                      <span class="text-xs text-gray-400">{{ item.date }}</span>

                      <span v-if="currentTab === 'posts'" class="text-xs font-medium px-2 py-0.5 rounded" :class="item.status === 1 ? 'text-green-600 bg-green-50' : 'text-orange-500 bg-orange-50'">
                        {{ item.status === 1 ? '已发布' : '审核中' }}
                      </span>
                      <span v-else-if="currentTab === 'favorites'" class="text-xs font-medium text-red-500 flex items-center gap-1">
                        <el-icon><StarFilled /></el-icon> 收藏
                      </span>
                      <span v-else class="text-xs font-medium text-cyan-600 flex items-center gap-1">
                         <el-icon><Location /></el-icon> 足迹
                      </span>
                    </div>
                  </div>
                </div>
              </div>
              <div v-else class="flex flex-col items-center justify-center h-64 text-gray-400">
                <el-icon size="48" class="mb-2 opacity-20"><Box /></el-icon>
                <p>暂无相关记录</p>
              </div>
            </div>

            <div v-else class="max-w-lg mx-auto py-4">
              <textarea v-model="feedbackForm.content" rows="5" class="w-full p-4 border border-gray-200 rounded-xl bg-gray-50 mb-4 focus:outline-none focus:border-cyan-ink focus:bg-white transition resize-none" placeholder="请详细描述您遇到的问题或建议，我们会认真倾听..."></textarea>
              <input v-model="feedbackForm.contact" class="w-full p-4 border border-gray-200 rounded-xl bg-gray-50 mb-8 focus:outline-none focus:border-cyan-ink focus:bg-white transition" placeholder="联系方式 (手机/邮箱, 选填)" />
              <button @click="submitFeedback" class="w-full bg-cyan-ink text-white py-3 rounded-full font-bold hover:bg-cyan-light transition shadow-lg transform active:scale-95">提交反馈</button>
            </div>

          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="editDialogVisible" title="编辑资料" width="480px" align-center class="rounded-2xl">
      <el-form :model="editForm" label-width="70px" class="mt-4">
        <el-form-item label="头像">
          <el-upload action="http://localhost:8080/file/upload" :show-file-list="false" :on-success="handleAvatarSuccess">
            <img v-if="editForm.avatar" :src="editForm.avatar" class="w-20 h-20 rounded-full object-cover border border-gray-200 shadow-sm" />
            <div v-else class="w-20 h-20 rounded-full border border-dashed border-gray-300 flex items-center justify-center text-gray-400 hover:border-cyan-ink hover:text-cyan-ink transition"><Plus /></div>
          </el-upload>
        </el-form-item>
        <el-form-item label="昵称"><el-input v-model="editForm.nickname" placeholder="怎么称呼您" /></el-form-item>
        <el-form-item label="签名"><el-input v-model="editForm.tags" placeholder="一句话介绍自己" /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="editForm.password" placeholder="不填则不修改" show-password /></el-form-item>
      </el-form>
      <template #footer>
          <span class="dialog-footer">
            <el-button @click="editDialogVisible = false" class="rounded-full">取消</el-button>
            <el-button type="primary" @click="saveProfile" class="bg-cyan-ink border-none rounded-full px-6">保存修改</el-button>
          </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Star, MapLocation, Document, ChatLineSquare, Box, TrendCharts, SwitchButton, Edit, Plus, StarFilled, Location } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
const currentTab = ref('favorites')

const tabs = [
  { id: 'favorites', label: '我的收藏', icon: Star },
  { id: 'footprints', label: '我的足迹', icon: MapLocation },
  { id: 'posts', label: '我的发布', icon: Document },
  { id: 'feedback', label: '意见反馈', icon: ChatLineSquare }
]

// 真实数据状态
const userInfo = ref({})
const rawData = reactive({
  favorites: [],
  footprints: [],
  posts: []
})

// 表单状态
const editDialogVisible = ref(false)
const editForm = reactive({})
const feedbackForm = reactive({ content: '', contact: '' })

// === 1. 初始化加载 ===
const init = () => {
  const localUser = JSON.parse(localStorage.getItem('user_info') || '{}')
  if (!localUser.id) return

  // 并发请求
  request.get('/user/info', { params: { userId: localUser.id } }).then(res => {
    userInfo.value = res
    localStorage.setItem('user_info', JSON.stringify(res))
  })

  request.get('/user/my-posts', { params: { userId: localUser.id } }).then(res => rawData.posts = res)
  request.get('/user/my-collects', { params: { userId: localUser.id } }).then(res => rawData.favorites = res)
  request.get('/user/my-footprints', { params: { userId: localUser.id } }).then(res => rawData.footprints = res)
}

// === 2. 数据转换 (把后端不同的数据结构统一转成前端列表需要的格式) ===
// 解析 JSON 图片工具
const getFirstImg = (json) => {
  try { return JSON.parse(json)[0] || 'https://picsum.photos/200/200' } catch { return 'https://picsum.photos/200/200' }
}

const displayList = computed(() => {
  if (currentTab.value === 'posts') {
    // 转换“我的发布”
    return rawData.posts.map(item => ({
      id: item.id,
      title: item.title,
      subTitle: item.content, // 用内容做副标题
      date: item.publishTime?.substring(0, 10),
      img: getFirstImg(item.images),
      status: item.status, // 0审核中 1已发布
      type: 'post'
    }))
  } else if (currentTab.value === 'favorites') {
    // 转换“我的收藏”
    return rawData.favorites.map(item => ({
      id: item.id,
      title: item.title,
      subTitle: '精彩游记',
      date: item.publishTime?.substring(0, 10),
      img: getFirstImg(item.images),
      type: 'post'
    }))
  } else if (currentTab.value === 'footprints') {
    // 转换“我的足迹”
    return rawData.footprints.map(item => ({
      id: item.spotId, // 足迹点击跳转景点，所以存 spotId
      title: item.spot?.name || '未知景点',
      subTitle: item.spot?.intro || '暂无简介',
      date: item.createTime?.replace('T', ' '),
      img: item.spot?.coverImg || 'https://picsum.photos/200/200',
      type: 'spot'
    }))
  }
  return []
})

const currentTabLabel = computed(() => tabs.find(t => t.id === currentTab.value)?.label || '')

// === 3. 交互逻辑 ===

// 点击卡片跳转
const handleCardClick = (item) => {
  if (item.type === 'spot') {
    router.push(`/spot/${item.id}`)
  } else {
    // 如果是帖子，去社区页面 (或者如果你做了帖子详情页，也可以跳详情)
    // 这里简单处理：去社区
    router.push(`/community`)
  }
}

// 打开编辑弹窗
const openEditDialog = () => {
  Object.assign(editForm, userInfo.value)
  editForm.password = '' // 密码不回显
  editDialogVisible.value = true
}

// 头像上传成功
const handleAvatarSuccess = (res) => {
  if (res.code === 200) editForm.avatar = 'http://localhost:8080' + res.data
}

// 保存资料
const saveProfile = () => {
  request.post('/user/update', editForm).then(() => {
    ElMessage.success('资料已更新')
    editDialogVisible.value = false
    init() // 刷新
  })
}

// 提交反馈
const submitFeedback = () => {
  if (!feedbackForm.content.trim()) return ElMessage.warning('内容不能为空')
  const localUser = JSON.parse(localStorage.getItem('user_info') || '{}')

  request.post('/user/feedback', { ...feedbackForm, userId: localUser.id }).then(res => {
    ElMessage.success(res) // 后端返回了提示语
    feedbackForm.content = ''
    feedbackForm.contact = ''
  })
}

// 退出登录
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗?', '提示', { type: 'warning' }).then(() => {
    localStorage.removeItem('user_token')
    localStorage.removeItem('user_info')
    ElMessage.success('已安全退出')
    router.push('/login')
  }).catch(() => {})
}

onMounted(() => {
  init()
})
</script>