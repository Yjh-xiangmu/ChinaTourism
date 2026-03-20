<template>
  <div class="min-h-screen bg-rice-paper">
    <div class="relative h-screen w-full flex items-center justify-center text-center overflow-hidden">
      <div class="absolute inset-0 w-full h-full">
        <img
            src="https://picsum.photos/id/1015/1920/1080"
            class="w-full h-full object-cover animate-pulse-slow"
            alt="Hero Background"
        />
        <div class="absolute inset-0 bg-gradient-to-b from-black/30 via-transparent to-rice-paper/90"></div>
      </div>

      <div class="relative z-10 w-full max-w-4xl px-4 mt-[-50px]">
        <h1 class="text-5xl md:text-7xl font-serif font-bold text-white mb-6 drop-shadow-2xl tracking-wider">
          云游山海，智享旅程
        </h1>
        <p class="text-xl text-white/90 mb-12 font-serif tracking-[0.2em] drop-shadow-md">
          · 探 寻 中 华 天 地 之 美 ·
        </p>

        <div class="relative max-w-2xl mx-auto group">
          <div class="flex items-center bg-white/95 backdrop-blur-md rounded-full p-2 shadow-2xl transition-all duration-300 transform group-hover:scale-[1.02] border border-white/50">
            <el-icon class="ml-4 text-cyan-ink" :size="24"><Search /></el-icon>
            <input
                v-model="keyword"
                type="text"
                placeholder="你想去哪里？（如：西安、兵马俑）"
                class="flex-1 bg-transparent px-4 py-3 text-lg text-gray-800 placeholder-gray-500 outline-none border-none"
                @keydown.enter="handleSearch"
            />
            <button
                @click="handleSearch"
                class="bg-cyan-ink text-white px-8 py-3 rounded-full font-bold text-lg hover:bg-cyan-light transition-all duration-300 shadow-lg"
            >
              出发
            </button>
          </div>
        </div>

        <div class="mt-20 text-left">
          <h3 class="text-white/90 uppercase text-xs tracking-[0.3em] mb-6 ml-2 font-bold drop-shadow-md">热门目的地</h3>
          <div class="flex space-x-5 overflow-x-auto pb-6 no-scrollbar">
            <div v-for="(city, idx) in cities" :key="idx"
                 class="flex-shrink-0 w-36 h-48 rounded-2xl overflow-hidden relative cursor-pointer group hover:-translate-y-2 transition-all duration-300 shadow-lg border border-white/20"
                 @click="handleCityClick(city.name)">
              <img :src="city.img" class="w-full h-full object-cover transform group-hover:scale-110 transition duration-700" />
              <div class="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent"></div>
              <span class="absolute bottom-4 left-0 w-full text-center text-white font-bold text-xl tracking-widest">{{ city.name }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="max-w-7xl mx-auto px-6 py-20">
      <div class="flex items-center justify-between mb-10">
        <h2 class="text-3xl font-serif font-bold text-cyan-ink flex items-center gap-3">
          <span class="w-1.5 h-8 bg-gold-accent rounded-full"></span>
          猜你喜欢 (Hot)
        </h2>
        <button class="text-cyan-ink/70 hover:text-cyan-ink hover:underline flex items-center gap-1 transition" @click="handleSearch">
          查看更多 <el-icon><ArrowRight /></el-icon>
        </button>
      </div>

      <div v-if="loading" class="text-center py-10 text-gray-400">正在寻找美景...</div>

      <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-8">
        <div v-for="spot in recommendSpots" :key="spot.id"
             @click="$router.push('/spot/' + spot.id)"
             class="bg-white rounded-2xl shadow-sm hover:shadow-2xl transition-all duration-300 cursor-pointer group overflow-hidden border border-gray-100">
          <div class="h-64 overflow-hidden relative">
            <img
                :src="spot.coverImg || defaultImg"
                class="w-full h-full object-cover transform group-hover:scale-110 transition duration-700"
            />
            <div class="absolute top-3 right-3 bg-white/90 backdrop-blur text-cyan-ink text-xs font-bold px-3 py-1 rounded-full shadow-sm">
              {{ spot.level }}
            </div>
          </div>
          <div class="p-5">
            <div class="flex justify-between items-start mb-3">
              <h3 class="font-bold text-xl text-gray-800 group-hover:text-cyan-ink transition">{{ spot.name }}</h3>
            </div>
            <div class="flex items-center text-gray-500 text-sm mb-4 gap-1">
              <el-icon><Location /></el-icon>
              {{ spot.city }} · {{ spot.province }}
            </div>
            <div class="flex items-center justify-between border-t border-gray-100 pt-3">
              <div class="flex items-center text-red-500 font-medium">
                <el-icon class="mr-1"><TrendCharts /></el-icon> {{ spot.heatValue }}
              </div>
              <span class="text-xs text-gray-400">刚刚有人预订</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, ArrowRight, Location, TrendCharts } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request' // 引入后端请求工具

const router = useRouter()
const keyword = ref('')
const loading = ref(false)
const recommendSpots = ref([])

// 默认山水图
const defaultImg = 'https://picsum.photos/id/1015/1920/1080'

// 热门城市 (为了保证图片都显示，这里用了稳定的 Picsum 随机图)
// 如果你想换成具体的城市图，可以手动替换这里的 url
const cities = [
  { name: '北京', img: 'https://picsum.photos/id/1040/400/600' },
  { name: '成都', img: 'https://picsum.photos/id/1041/400/600' },
  { name: '长沙', img: 'https://picsum.photos/id/1042/400/600' },
  { name: '杭州', img: 'https://picsum.photos/id/1043/400/600' },
  { name: '西安', img: 'https://picsum.photos/id/1044/400/600' },
]

// 跳转搜索
const handleSearch = () => {
  router.push('/spot-list')
}

// 点击热门城市卡片 -> 跳转列表并筛选
const handleCityClick = (cityName) => {
  // 这里可以做带参数跳转，比如 /spot-list?city=北京
  // 目前简单处理，直接去列表页
  router.push('/spot-list')
}

// 获取后端数据 (猜你喜欢)
const fetchRecommend = () => {
  loading.value = true
  request.get('/spot/list').then(res => {
    // 我们的后端默认是按 heatValue 倒序的
    // 所以直接取前 4 个就是最热的
    recommendSpots.value = res.slice(0, 4)
  }).finally(() => {
    loading.value = false
  })
}

onMounted(() => {
  fetchRecommend()
})
</script>

<style scoped>
.animate-pulse-slow {
  animation: pulse-zoom 15s infinite alternate;
}

@keyframes pulse-zoom {
  0% { transform: scale(1); }
  100% { transform: scale(1.1); }
}
</style>