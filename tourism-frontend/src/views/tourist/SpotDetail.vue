<template>
  <div class="min-h-screen bg-rice-paper pb-20">
    <div class="relative h-[50vh] w-full">
      <img :src="spot.coverImg || 'https://picsum.photos/id/1015/1920/1080'" class="w-full h-full object-cover" />
      <div class="absolute inset-0 bg-gradient-to-t from-black/80 to-transparent"></div>
      <div class="absolute bottom-0 left-0 w-full p-8 text-white max-w-7xl mx-auto">
        <div class="flex items-end gap-4 mb-2">
          <h1 class="text-4xl md:text-5xl font-serif font-bold">{{ spot.name }}</h1>
          <span class="px-3 py-1 bg-gold-accent text-black font-bold rounded text-sm">{{ spot.level }}</span>
        </div>
        <p class="flex items-center opacity-90 gap-2">
          <el-icon><Location /></el-icon> {{ spot.province }} · {{ spot.city }} · {{ spot.district }}
        </p>
      </div>
    </div>

    <div class="max-w-7xl mx-auto px-4 -mt-8 relative z-10">
      <div class="bg-white rounded-xl shadow-xl overflow-hidden min-h-[600px]">
        <div class="flex border-b border-gray-100">
          <button
              v-for="tab in tabs" :key="tab.id"
              @click="activeTab = tab.id"
              :class="[
              'flex-1 py-4 flex items-center justify-center font-medium transition cursor-pointer',
              activeTab === tab.id ? 'text-cyan-ink border-b-2 border-cyan-ink bg-cyan-50/50' : 'text-gray-500 hover:text-cyan-light'
            ]"
          >
            <el-icon class="mr-2" size="18"><component :is="tab.icon" /></el-icon>
            {{ tab.label }}
          </button>
        </div>

        <div class="p-6 md:p-8 animate-fade-in" v-loading="loading">

          <div v-if="activeTab === 'info'" class="space-y-8">
            <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
              <div class="bg-stone-50 p-4 rounded-lg border border-stone-200 text-center">
                <p class="text-gray-500 text-sm mb-1">开放时间</p>
                <p class="font-bold text-cyan-ink">{{ spot.openTime }}</p>
              </div>
              <div class="bg-stone-50 p-4 rounded-lg border border-stone-200 text-center">
                <p class="text-gray-500 text-sm mb-1">建议游玩</p>
                <p class="font-bold text-cyan-ink">{{ spot.playTime }}</p>
              </div>
              <div class="bg-stone-50 p-4 rounded-lg border border-stone-200 text-center cursor-pointer hover:bg-stone-100" @click="copyAddress">
                <p class="text-gray-500 text-sm mb-1">详细地址 (点击复制)</p>
                <p class="font-bold text-cyan-ink truncate">{{ spot.address }}</p>
              </div>
            </div>
            <div class="bg-cyan-ink/5 border border-cyan-ink/20 rounded-xl p-6 flex items-start gap-4">
              <el-icon class="text-cyan-ink mt-1" size="20"><Warning /></el-icon>
              <div>
                <h3 class="font-bold text-cyan-ink text-lg mb-2">官方购票指引</h3>
                <p class="text-gray-700 leading-relaxed">{{ spot.ticketGuide }}</p>
              </div>
            </div>
            <div class="prose max-w-none text-gray-700">
              <h3 class="text-xl font-serif font-bold mb-4 text-cyan-ink border-l-4 border-gold-accent pl-3">景点介绍</h3>
              <p class="leading-loose">{{ spot.intro }}</p>
            </div>
          </div>

          <div v-if="activeTab === 'hotel'" class="space-y-6">
            <div v-if="hotels.length === 0" class="text-center text-gray-400 py-10">暂无关联酒店信息</div>
            <div v-else v-for="hotel in hotels" :key="hotel.id" class="flex flex-col md:flex-row bg-white border border-gray-100 rounded-lg hover:shadow-md transition overflow-hidden">
              <div class="w-full md:w-48 h-40">
                <img :src="hotel.coverImg" class="w-full h-full object-cover"/>
              </div>
              <div class="p-4 flex-1 flex flex-col justify-between">
                <div>
                  <div class="flex justify-between">
                    <h4 class="font-bold text-lg">{{ hotel.name }}</h4>
                    <span class="text-red-500 font-bold">¥{{ hotel.price }} <span class="text-xs text-gray-400 font-normal">起</span></span>
                  </div>
                  <span class="inline-block bg-cyan-50 text-cyan-700 text-xs px-2 py-0.5 rounded mt-2">{{ hotel.distanceDesc }}</span>
                </div>
                <button @click="showContact(hotel.contactInfo)" class="self-end bg-cyan-ink text-white px-4 py-2 rounded text-sm hover:bg-cyan-800 transition">预订/咨询</button>
              </div>
            </div>
          </div>

          <div v-if="activeTab === 'food'" class="space-y-6">
            <div v-if="foods.length === 0" class="text-center text-gray-400 py-10">暂无关联美食信息</div>
            <div v-else v-for="food in foods" :key="food.id" class="flex flex-col md:flex-row bg-white border border-gray-100 rounded-lg hover:shadow-md transition overflow-hidden">
              <div class="w-full md:w-48 h-40">
                <img :src="food.coverImg" class="w-full h-full object-cover"/>
              </div>
              <div class="p-4 flex-1">
                <div class="flex justify-between mb-2">
                  <h4 class="font-bold text-lg">{{ food.name }}</h4>
                  <span class="text-gray-600 text-sm">人均 ¥{{ food.avgCost }}</span>
                </div>
                <p class="text-sm text-gray-500 mb-2"><el-icon><Location /></el-icon> {{ food.locationDesc }}</p>
                <div class="flex flex-wrap gap-2 mt-2">
                  <span v-for="dish in food.recommendDishes.split(',')" :key="dish" class="text-xs bg-orange-50 text-orange-600 px-2 py-1 rounded">{{ dish }}</span>
                </div>
              </div>
            </div>
          </div>

          <div v-if="activeTab === 'ugc'">
            <div v-if="reviews.length === 0" class="text-center py-20 text-gray-400">
              <el-empty description="这里静悄悄的，快去社区发布第一篇探秘吧！" />
            </div>

            <div v-else class="columns-1 md:columns-2 gap-6 space-y-6">
              <div v-for="review in reviews" :key="review.id" @click="openPostDetail(review)"
                   class="break-inside-avoid bg-white border border-gray-100 rounded-xl shadow-sm overflow-hidden hover:shadow-md transition cursor-pointer">
                <div class="h-48 overflow-hidden">
                  <img :src="getImage(review.images)[0]" class="w-full h-full object-cover transform hover:scale-105 transition duration-500" />
                </div>
                <div class="p-4">
                  <h4 class="font-bold text-gray-900 mb-2 line-clamp-1">{{ review.title }}</h4>
                  <p class="text-gray-600 text-sm line-clamp-2 mb-3">{{ review.content }}</p>
                  <div class="flex items-center gap-2 pt-3 border-t border-gray-50">
                    <img :src="review.userAvatar || defaultAvatar" class="w-6 h-6 rounded-full border border-gray-200" />
                    <span class="text-xs text-gray-500">{{ review.userNickname }}</span>
                    <span class="ml-auto text-xs text-gray-400">{{ review.publishTime.replace('T', ' ').substring(0, 10) }}</span>
                  </div>
                </div>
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

  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Location, Compass, House, Bowl, Camera, Warning, Close, ArrowLeft, ArrowRight, Pointer, Star } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const route = useRoute()
const loading = ref(false)
const activeTab = ref('info')
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

const spot = ref({})
const hotels = ref([])
const foods = ref([])
const reviews = ref([])

const tabs = [
  { id: 'info', label: '概况与指引', icon: Compass },
  { id: 'hotel', label: '周边·下榻', icon: House },
  { id: 'food', label: '周边·寻味', icon: Bowl },
  { id: 'ugc', label: '旅友·实探', icon: Camera }
]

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

// 获取所有数据 (包含修复足迹记录)
const fetchData = async () => {
  loading.value = true
  const id = route.params.id

  // 核心修复：获取当前登录用户ID
  const userInfo = JSON.parse(localStorage.getItem('user_info') || '{}')
  const userId = userInfo.id

  try {
    // 核心修复：传递 userId 以触发足迹记录
    spot.value = await request.get(`/spot/detail/${id}`, { params: { userId } }) || {}

    hotels.value = await request.get(`/spot/hotels/${id}`) || []
    foods.value = await request.get(`/spot/foods/${id}`) || []
    reviews.value = await request.get(`/spot/ugc/${id}`) || []
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

const copyAddress = () => { navigator.clipboard.writeText(spot.value.address); ElMessage.success('地址已复制') }
const showContact = (info) => { ElMessageBox.alert(info, '联系方式', { confirmButtonText: '知道了' }) }
const getImage = (json) => { try { return JSON.parse(json)||[] } catch { return [] } }

// --- 互动逻辑 ---
const openPostDetail = (post) => {
  currentPost.value = { ...post, images: getImage(post.images) }
  currentImgIdx.value = 0
  showDetail.value = true

  const userInfo = JSON.parse(localStorage.getItem('user_info') || '{}')
  const params = { userId: userInfo.id }

  request.get(`/ugc/detail/${post.id}`, { params }).then(res => {
    currentPost.value = { ...currentPost.value, ...res.post, images: getImage(res.post.images) }
    comments.value = res.comments
    isLiked.value = res.isLiked
    isCollected.value = res.isCollected
    likeCount.value = res.likeCount
    collectCount.value = res.collectCount
  })
}

const sendComment = () => {
  if (!commentText.value.trim()) return
  const userInfo = JSON.parse(localStorage.getItem('user_info') || '{}')
  if (!userInfo.id) return ElMessage.warning('请先登录')
  const data = { postId: currentPost.value.id, userId: userInfo.id, content: commentText.value }
  request.post('/ugc/comment/add', data).then(() => {
    ElMessage.success('评论成功')
    comments.value.unshift({ id: Date.now(), nickname: userInfo.nickname, avatar: userInfo.avatar, content: commentText.value })
    commentText.value = ''
  })
}

const handleLike = () => toggleInteraction('/ugc/like', isLiked, likeCount)
const handleCollect = () => toggleInteraction('/ugc/collect', isCollected, collectCount)

const toggleInteraction = (url, stateRef, countRef) => {
  const userInfo = JSON.parse(localStorage.getItem('user_info') || '{}')
  if (!userInfo.id) return ElMessage.warning('请先登录')
  const data = { postId: currentPost.value.id, userId: userInfo.id }
  const originalState = stateRef.value
  stateRef.value = !stateRef.value
  countRef.value += stateRef.value ? 1 : -1
  request.post(url, data).catch(() => { stateRef.value = originalState; countRef.value += stateRef.value ? 1 : -1 })
}

onMounted(() => fetchData())
</script>

<style scoped>
.animate-fade-in { animation: fadeIn 0.5s ease-out; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
:deep(.detail-dialog .el-dialog__header) { display: none; }
:deep(.detail-dialog .el-dialog__body) { padding: 0; }
.scrollbar-hide::-webkit-scrollbar { display: none; }
</style>