<template>
  <div class="relative h-screen w-full overflow-hidden font-sans">
    <div class="absolute inset-0">
      <img src="https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?q=80&w=2021&auto=format&fit=crop" class="w-full h-full object-cover animate-pulse-slow"/>
      <div class="absolute inset-0 bg-cyan-900/40 mix-blend-multiply"></div>
    </div>

    <div class="relative z-10 flex items-center justify-center h-full px-4">
      <div class="bg-white/10 backdrop-blur-md p-8 rounded-2xl shadow-2xl max-w-md w-full border border-white/20 text-center animate-fade-in-up">
        <h2 class="text-3xl font-serif font-bold text-white mb-2 tracking-widest">欢迎归来</h2>
        <p class="text-gray-200 mb-8 font-serif tracking-wide text-sm">云游山海 · 智享旅程</p>

        <div class="space-y-5">
          <input v-model="form.username" type="text" placeholder="用户名 / 手机号" class="w-full px-5 py-3 rounded-lg bg-white/20 border border-white/30 text-white placeholder-gray-300 focus:outline-none focus:bg-white/30 focus:border-white transition" />
          <input v-model="form.password" type="password" placeholder="密码" class="w-full px-5 py-3 rounded-lg bg-white/20 border border-white/30 text-white placeholder-gray-300 focus:outline-none focus:bg-white/30 focus:border-white transition" />

          <button @click="handleLogin" class="w-full bg-cyan-ink hover:bg-cyan-light text-white font-bold py-3 rounded-lg transition-all duration-300 shadow-lg transform hover:scale-[1.02] mt-4">
            登 录
          </button>

          <div class="flex justify-between text-sm text-gray-200 mt-6 px-1">
            <span class="cursor-pointer hover:text-white hover:underline transition" @click="$router.push('/register')">游客注册</span>
            <span class="cursor-pointer hover:text-white hover:underline transition">忘记密码?</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request' // 引入刚才写的工具

const router = useRouter()
const form = reactive({
  username: '',
  password: ''
})

const handleLogin = () => {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }

  request.post('/auth/login', form).then(user => {
    ElMessage.success('欢迎回来，' + (user.nickname || user.username))

    // 保存 Token 和用户信息
    localStorage.setItem('user_token', 'token_' + user.id)
    localStorage.setItem('user_info', JSON.stringify(user))

    // === 核心修改：根据角色跳转 ===
    if (user.role === 'ADMIN') {
      // 如果是管理员，跳去数据看板
      router.push('/admin/dashboard')
    } else {
      // 如果是普通用户，跳去游客首页
      router.push('/')
    }
  })
}
</script>

<style scoped>
/* 保持原有样式 */
.animate-pulse-slow { animation: zoom-pulse 20s infinite alternate; }
@keyframes zoom-pulse { 0% { transform: scale(1); } 100% { transform: scale(1.1); } }
.animate-fade-in-up { animation: fadeInUp 0.8s ease-out; }
@keyframes fadeInUp { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }
</style>