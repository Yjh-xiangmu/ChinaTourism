<template>
  <div class="min-h-screen flex flex-col">
    <header :class="['fixed top-0 left-0 right-0 z-50 transition-all duration-300', isScrolled ? 'bg-white/90 backdrop-blur-md shadow-sm py-2' : 'bg-transparent py-4']">
      <div class="max-w-7xl mx-auto px-4 flex justify-between items-center">

        <div class="flex items-center gap-2 cursor-pointer" @click="$router.push('/')">
          <div class="w-8 h-8 bg-cyan-ink rounded-lg flex items-center justify-center text-white font-serif font-bold">云</div>
          <span :class="['text-xl font-serif font-bold tracking-widest', isScrolled ? 'text-cyan-ink' : 'text-white drop-shadow-md']">云游山海</span>
        </div>

        <nav class="hidden md:flex items-center gap-8">
          <router-link to="/" :class="navClass">首页</router-link>
          <router-link to="/spot-list" :class="navClass">景点导览</router-link>
          <router-link to="/community" :class="navClass">旅友社区</router-link>
        </nav>

        <div class="flex items-center gap-4">
          <div v-if="userInfo.id" class="flex items-center gap-3">
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="flex items-center gap-2 cursor-pointer transition hover:opacity-80">
                <img :src="userInfo.avatar || defaultAvatar" class="w-9 h-9 rounded-full object-cover border-2 border-white shadow-sm" />
                <span :class="['font-bold text-sm max-w-[100px] truncate', isScrolled ? 'text-gray-700' : 'text-white drop-shadow-md']">
                     {{ userInfo.nickname || userInfo.username }}
                   </span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="center"><el-icon><User /></el-icon> 个人中心</el-dropdown-item>
                  <el-dropdown-item command="logout" divided class="text-red-500"><el-icon><SwitchButton /></el-icon> 退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>

          <div v-else>
            <button
                @click="$router.push('/login')"
                :class="['px-5 py-1.5 rounded-full text-sm font-bold transition', isScrolled ? 'bg-cyan-ink text-white' : 'bg-white/20 text-white backdrop-blur hover:bg-white/30']"
            >
              登录 / 注册
            </button>
          </div>
        </div>
      </div>
    </header>

    <main class="flex-1">
      <router-view />
    </main>

    <footer class="bg-gray-900 text-gray-400 py-8 text-center text-sm">
      <p>© 2026 云游山海 · 智享旅程</p>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { User, SwitchButton } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

// 用户状态
const userInfo = ref({})
const isScrolled = ref(false) // 滚动检测，用于变色

// 动态计算导航文字颜色
const navClass = computed(() => {
  return [
    'text-sm font-bold transition hover:opacity-70',
    isScrolled.value ? 'text-gray-600' : 'text-white drop-shadow-md'
  ]
})

// 监听滚动，改变 Header 样式
const handleScroll = () => {
  isScrolled.value = window.scrollY > 50
}

// 核心：加载用户信息
const loadUser = () => {
  const str = localStorage.getItem('user_info')
  if (str) {
    try {
      userInfo.value = JSON.parse(str)
    } catch (e) {
      userInfo.value = {}
    }
  } else {
    userInfo.value = {}
  }
}

// 下拉菜单操作
const handleCommand = (cmd) => {
  if (cmd === 'center') {
    router.push('/user')
  } else if (cmd === 'logout') {
    localStorage.removeItem('user_token')
    localStorage.removeItem('user_info')
    userInfo.value = {}
    ElMessage.success('已退出登录')
    router.push('/login')
  }
}

onMounted(() => {
  loadUser()
  window.addEventListener('scroll', handleScroll)
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>