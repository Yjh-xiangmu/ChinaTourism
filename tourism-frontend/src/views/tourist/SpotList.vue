<template>
  <div class="min-h-screen bg-rice-paper pt-20 pb-12">

    <div class="bg-white shadow-sm pt-8 pb-6 px-4 mb-8">
      <div class="max-w-7xl mx-auto space-y-6">

        <h2 class="text-3xl font-serif font-bold text-gray-800 flex items-center gap-2">
          <el-icon class="text-cyan-ink"><MapLocation /></el-icon> 景点导览
        </h2>

        <div class="flex gap-4 max-w-2xl">
          <div class="flex-1 relative">
            <el-input
                v-model="searchKeyword"
                placeholder="搜索景点名称、城市或省份 (如：故宫、北京、西安...)"
                class="w-full h-12 text-lg"
                clearable
                @clear="handleSearch"
                @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon class="text-gray-400"><Search /></el-icon>
              </template>
            </el-input>
          </div>
          <button
              @click="handleSearch"
              class="bg-cyan-ink text-white px-8 h-12 rounded-lg font-bold hover:bg-cyan-800 transition shadow-md flex items-center gap-2"
          >
            搜索
          </button>
        </div>

        <div>
          <span class="text-gray-500 text-sm font-bold mr-4">主题分类：</span>
          <div class="inline-flex flex-wrap gap-2">
            <button
                v-for="cat in categories" :key="cat"
                @click="selectCategory(cat)"
                :class="['px-4 py-1.5 rounded-full text-sm transition', activeCategory === cat ? 'bg-gold-accent text-black font-bold' : 'bg-gray-100 text-gray-600 hover:bg-gray-200']"
            >
              {{ cat }}
            </button>
          </div>
        </div>

      </div>
    </div>

    <div class="max-w-7xl mx-auto px-4">

      <div v-if="loading" class="py-20 text-center text-gray-400">
        <el-icon class="is-loading text-4xl mb-2"><Loading /></el-icon>
        <p>正在寻找美景...</p>
      </div>

      <div v-else-if="list.length > 0" class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
        <div v-for="item in list" :key="item.id"
             class="bg-white rounded-xl shadow-sm hover:shadow-xl transition-all duration-300 overflow-hidden cursor-pointer group border border-gray-100"
             @click="$router.push(`/spot/${item.id}`)"
        >
          <div class="h-48 overflow-hidden relative">
            <img :src="item.coverImg" class="w-full h-full object-cover group-hover:scale-110 transition duration-700" />
            <div class="absolute top-2 right-2 bg-black/50 text-white text-xs px-2 py-1 rounded backdrop-blur-sm">
              {{ item.level }}景区
            </div>
          </div>

          <div class="p-4">
            <div class="flex justify-between items-start mb-2">
              <h3 class="font-bold text-lg text-gray-800 line-clamp-1 group-hover:text-cyan-ink transition">{{ item.name }}</h3>
            </div>
            <div class="text-xs text-gray-500 flex items-center gap-1 mb-3">
              <el-icon><Location /></el-icon> {{ item.city }} · {{ item.district }}
            </div>

            <div class="flex items-center justify-between border-t border-gray-50 pt-3">
              <span class="text-xs text-cyan-600 bg-cyan-50 px-2 py-0.5 rounded">{{ item.category }}</span>
              <span class="text-xs text-gray-400 flex items-center gap-1">
                     <el-icon><HotWater /></el-icon> {{ item.heatValue }}
                  </span>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="py-20 text-center">
        <el-icon size="64" class="text-gray-200 mb-4"><Search /></el-icon>
        <p class="text-gray-400 text-lg">没有找到相关景点，换个词试试？</p>
        <button @click="resetSearch" class="mt-4 text-cyan-ink underline hover:text-cyan-light">查看全部景点</button>
      </div>

    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, MapLocation, Loading, Location, HotWater } from '@element-plus/icons-vue'
import request from '@/utils/request'

const loading = ref(false)
const list = ref([])
const searchKeyword = ref('')
const activeCategory = ref('全部')

const categories = ['全部', '自然风光', '人文古迹', '网红打卡', '红色旅游']

// 获取数据
const fetchData = () => {
  loading.value = true
  const params = {
    keyword: searchKeyword.value, // 传给后端的 keyword
    category: activeCategory.value === '全部' ? '' : activeCategory.value
  }

  request.get('/spot/list', { params }).then(res => {
    list.value = res
  }).finally(() => {
    loading.value = false
  })
}

// 搜索事件
const handleSearch = () => {
  fetchData()
}

// 切换分类
const selectCategory = (cat) => {
  activeCategory.value = cat
  fetchData()
}

// 重置
const resetSearch = () => {
  searchKeyword.value = ''
  activeCategory.value = '全部'
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>