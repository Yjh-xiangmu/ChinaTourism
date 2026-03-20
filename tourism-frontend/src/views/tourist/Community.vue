<template>
  <div class="min-h-screen bg-rice-paper">
    <div class="pt-24 max-w-7xl mx-auto px-4 pb-12">

      <div class="flex justify-between items-center mb-8">
        <h2 class="text-3xl font-serif font-bold text-cyan-ink flex items-center gap-3">
          <span class="w-1.5 h-8 bg-gold-accent rounded-full"></span>
          旅友社区 · 发现
        </h2>
        <button @click="openPublishDialog" class="bg-gold-accent hover:bg-yellow-600 text-white px-6 py-2.5 rounded-full shadow-lg flex items-center gap-2 transition font-medium">
          <el-icon><Camera /></el-icon> 发布探秘
        </button>
      </div>

      <div class="columns-1 sm:columns-2 md:columns-3 gap-6 space-y-6">
        <div v-for="post in posts" :key="post.id" @click="openDetail(post)"
             class="break-inside-avoid bg-white rounded-xl shadow-sm overflow-hidden group hover:shadow-xl transition cursor-pointer border border-gray-100">
          <div class="relative overflow-hidden">
            <img :src="getImage(post.images)[0]" class="w-full h-auto object-cover transform group-hover:scale-105 transition duration-700" />
            <div v-if="post.spotName" class="absolute bottom-2 left-2 bg-black/50 backdrop-blur-sm text-white text-xs px-2 py-1 rounded flex items-center gap-1">
              <el-icon><Location /></el-icon> {{ post.spotName }}
            </div>
          </div>
          <div class="p-4">
            <h4 class="font-bold text-gray-800 mb-2 text-lg line-clamp-2">{{ post.title }}</h4>
            <div class="flex justify-between items-center mt-3 pt-3 border-t border-gray-50">
              <div class="flex items-center gap-2">
                <img :src="post.userAvatar || defaultAvatar" class="w-6 h-6 rounded-full border border-gray-200" />
                <span class="text-xs text-gray-500">{{ post.userNickname || '匿名' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="showDetail" width="900px" align-center class="detail-dialog" :show-close="false">
      <div class="flex h-[80vh] bg-white rounded-xl overflow-hidden" v-if="currentPost">

        <div class="w-3/5 bg-black flex items-center justify-center relative">
          <img :src="currentPost.images[currentImgIdx]" class="max-w-full max-h-full object-contain" />

          <div v-if="currentPost.images.length > 1" class="absolute inset-x-0 bottom-4 flex justify-center gap-2">
            <span v-for="(img, idx) in currentPost.images" :key="idx"
                  class="w-2 h-2 rounded-full cursor-pointer transition"
                  :class="currentImgIdx === idx ? 'bg-white' : 'bg-white/30'"
                  @click="currentImgIdx = idx"
            ></span>
          </div>
          <button v-if="currentImgIdx > 0" @click="currentImgIdx--" class="absolute left-4 text-white/80 hover:text-white p-2 rounded-full bg-black/20 hover:bg-black/50"><el-icon size="24"><ArrowLeft /></el-icon></button>
          <button v-if="currentImgIdx < currentPost.images.length - 1" @click="currentImgIdx++" class="absolute right-4 text-white/80 hover:text-white p-2 rounded-full bg-black/20 hover:bg-black/50"><el-icon size="24"><ArrowRight /></el-icon></button>
        </div>

        <div class="w-2/5 flex flex-col h-full border-l border-gray-100 relative">
          <button @click="showDetail = false" class="absolute top-4 right-4 text-gray-400 hover:text-gray-800 z-10"><el-icon size="20"><Close /></el-icon></button>

          <div class="p-6 border-b border-gray-50 flex items-center gap-3">
            <img :src="currentPost.userAvatar || defaultAvatar" class="w-10 h-10 rounded-full border" />
            <span class="font-bold text-gray-800">{{ currentPost.userNickname }}</span>
          </div>

          <div class="flex-1 overflow-y-auto p-6 scrollbar-hide">
            <h2 class="text-xl font-bold mb-3">{{ currentPost.title }}</h2>
            <p class="text-gray-700 leading-relaxed whitespace-pre-wrap text-sm mb-4">{{ currentPost.content }}</p>
            <p class="text-xs text-gray-400 mb-6">{{ currentPost.publishTime?.replace('T',' ').substring(0,16) }}</p>

            <div class="border-t border-gray-100 pt-6">
              <h3 class="text-sm font-bold text-gray-500 mb-4">共 {{ comments.length }} 条评论</h3>
              <div v-for="c in comments" :key="c.id" class="flex gap-3 mb-4">
                <img :src="c.avatar || defaultAvatar" class="w-8 h-8 rounded-full shrink-0" />
                <div>
                  <p class="text-xs text-gray-500 mb-1">{{ c.nickname }}</p>
                  <p class="text-sm text-gray-800">{{ c.content }}</p>
                </div>
              </div>
              <div v-if="comments.length === 0" class="text-center text-gray-300 text-sm py-4">还没有评论，快来抢沙发</div>
            </div>
          </div>

          <div class="p-4 border-t border-gray-100 bg-white">
            <div class="flex items-center gap-4 mb-3">
              <div class="flex flex-col items-center cursor-pointer group" @click="handleLike">
                <el-icon size="24" :class="isLiked ? 'text-red-500' : 'text-gray-400 group-hover:text-red-400'"><Pointer /></el-icon>
                <span class="text-xs text-gray-500">{{ likeCount }}</span>
              </div>
              <div class="flex flex-col items-center cursor-pointer group" @click="handleCollect">
                <el-icon size="24" :class="isCollected ? 'text-yellow-500' : 'text-gray-400 group-hover:text-yellow-400'"><Star /></el-icon>
                <span class="text-xs text-gray-500">{{ collectCount }}</span>
              </div>
              <div class="flex-1 relative">
                <input
                    v-model="commentText"
                    placeholder="说点什么..."
                    class="w-full bg-gray-100 rounded-full px-4 py-2 text-sm focus:outline-none focus:bg-gray-50 transition"
                    @keydown.enter="sendComment"
                />
                <button v-if="commentText" @click="sendComment" class="absolute right-2 top-1.5 text-cyan-ink font-bold text-xs px-2">发送</button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showPublishDialog" title="发布探秘" width="500px" align-center>
      <div class="space-y-4">
        <el-upload action="http://localhost:8080/file/upload" list-type="picture-card" :on-success="handleUploadSuccess" :limit="3">
          <el-icon><Plus /></el-icon>
        </el-upload>
        <input v-model="form.title" class="w-full border-b p-2 font-bold" placeholder="标题" />
        <textarea v-model="form.content" class="w-full bg-gray-50 p-3 h-32 rounded" placeholder="内容"></textarea>
        <el-select v-model="form.spotId" placeholder="关联景点" class="w-full" clearable>
          <el-option v-for="item in spotOptions" :key="item.id" :label="item.name" :value="item.id"/>
        </el-select>
      </div>
      <template #footer>
        <button @click="handlePublish" class="bg-cyan-ink text-white px-6 py-2 rounded-full">发布</button>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
// 引入新图标 Pointer(点赞), Close, ArrowLeft/Right
import { Camera, Location, Plus, Pointer, Star, Close, ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

// 列表数据
const posts = ref([])
const showPublishDialog = ref(false)

// 详情弹窗数据
const showDetail = ref(false)
const currentPost = ref(null)
const currentImgIdx = ref(0)
const comments = ref([])
const isLiked = ref(false)
const isCollected = ref(false)
const likeCount = ref(0)
const collectCount = ref(0)
const commentText = ref('')

// 1. 打开详情 (核心逻辑)
const openDetail = (post) => {
  // 先把简单的信息展示出来，优化体验
  currentPost.value = {
    ...post,
    images: getImage(post.images) // 解析图片数组
  }
  currentImgIdx.value = 0
  showDetail.value = true

  // 2. 去后端拉取 评论、点赞状态
  const userInfo = JSON.parse(localStorage.getItem('user_info') || '{}')
  const params = { userId: userInfo.id }

  request.get(`/ugc/detail/${post.id}`, { params }).then(res => {
    // 覆盖更详细的信息
    currentPost.value = { ...currentPost.value, ...res.post, images: getImage(res.post.images) }
    comments.value = res.comments
    isLiked.value = res.isLiked
    isCollected.value = res.isCollected
    likeCount.value = res.likeCount
    collectCount.value = res.collectCount
  })
}

// 2. 发送评论
const sendComment = () => {
  if (!commentText.value.trim()) return
  const userInfo = JSON.parse(localStorage.getItem('user_info') || '{}')
  if (!userInfo.id) return ElMessage.warning('请先登录')

  const data = { postId: currentPost.value.id, userId: userInfo.id, content: commentText.value }

  request.post('/ugc/comment/add', data).then(() => {
    ElMessage.success('评论成功')
    // 假更新：直接把评论 push 到数组，省得刷新
    comments.value.unshift({
      id: Date.now(),
      nickname: userInfo.nickname || userInfo.username,
      avatar: userInfo.avatar,
      content: commentText.value
    })
    commentText.value = ''
  })
}

// 3. 点赞
const handleLike = () => {
  toggleInteraction('/ugc/like', isLiked, likeCount)
}

// 4. 收藏
const handleCollect = () => {
  toggleInteraction('/ugc/collect', isCollected, collectCount)
}

// 封装互动逻辑
const toggleInteraction = (url, stateRef, countRef) => {
  const userInfo = JSON.parse(localStorage.getItem('user_info') || '{}')
  if (!userInfo.id) return ElMessage.warning('请先登录')

  const data = { postId: currentPost.value.id, userId: userInfo.id }

  // 乐观更新 UI (先变色，再请求)
  const originalState = stateRef.value
  stateRef.value = !stateRef.value
  countRef.value += stateRef.value ? 1 : -1

  request.post(url, data).catch(() => {
    // 失败回滚
    stateRef.value = originalState
    countRef.value += stateRef.value ? 1 : -1
  })
}

// ... (以下是之前的发布逻辑，保持不变) ...
const form = reactive({ title: '', content: '', spotId: null, images: [] })
const spotOptions = ref([])

const openPublishDialog = () => {
  const token = localStorage.getItem('user_token')
  if (!token) return ElMessage.warning('请先登录')
  showPublishDialog.value = true
  if(spotOptions.value.length === 0) request.get('/spot/list').then(res => spotOptions.value = res)
}
const handleUploadSuccess = (res) => { if(res.code===200) form.images.push('http://localhost:8080'+res.data) }
const handlePublish = () => {
  // ... 之前的发布逻辑 ...
  const userInfo = JSON.parse(localStorage.getItem('user_info')||'{}')
  const data = { userId: userInfo.id, spotId: form.spotId, title: form.title, content: form.content, images: JSON.stringify(form.images) }
  request.post('/ugc/publish', data).then(() => {
    ElMessage.success('发布成功'); showPublishDialog.value=false; fetchPosts()
  })
}

const fetchPosts = () => { request.get('/ugc/community-list').then(res => posts.value = res) }
const getImage = (json) => { try { return JSON.parse(json)||[] } catch { return [] } }

onMounted(() => fetchPosts())
</script>

<style scoped>
/* 去除 Detail Dialog 默认的 Header 和 Padding，实现全屏沉浸感 */
:deep(.detail-dialog .el-dialog__header) { display: none; }
:deep(.detail-dialog .el-dialog__body) { padding: 0; }
.scrollbar-hide::-webkit-scrollbar { display: none; } /* 隐藏滚动条 */
</style>