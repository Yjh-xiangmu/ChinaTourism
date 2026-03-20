<template>
  <div class="relative h-screen w-full overflow-hidden font-sans">
    <div class="absolute inset-0">
      <img src="https://images.unsplash.com/photo-1508804185872-d7badad00f7d?q=80&w=2000" class="w-full h-full object-cover"/>
      <div class="absolute inset-0 bg-black/40"></div>
    </div>

    <div class="relative z-10 flex items-center justify-center h-full px-4">
      <div class="bg-white/95 backdrop-blur-md p-8 rounded-2xl shadow-2xl max-w-lg w-full text-left animate-fade-in-up">
        <h2 class="text-2xl font-serif font-bold text-cyan-ink mb-6 text-center border-b border-gray-100 pb-4">新用户注册</h2>

        <div class="grid grid-cols-2 gap-5">
          <div class="col-span-2">
            <label class="text-xs text-gray-500 uppercase font-bold tracking-wider">用户名</label>
            <input v-model="form.username" class="w-full p-2 border-b border-gray-300 bg-transparent focus:outline-none focus:border-cyan-ink transition text-gray-800" placeholder="请输入用户名" />
          </div>
          <div>
            <label class="text-xs text-gray-500 uppercase font-bold tracking-wider">密码</label>
            <input v-model="form.password" type="password" class="w-full p-2 border-b border-gray-300 bg-transparent focus:outline-none focus:border-cyan-ink transition" placeholder="******" />
          </div>
          <div>
            <label class="text-xs text-gray-500 uppercase font-bold tracking-wider">确认密码</label>
            <input v-model="form.confirmPassword" type="password" class="w-full p-2 border-b border-gray-300 bg-transparent focus:outline-none focus:border-cyan-ink transition" placeholder="******" />
          </div>
          <div class="col-span-2">
            <label class="text-xs text-gray-500 uppercase font-bold tracking-wider">常居城市</label>
            <input v-model="form.city" class="w-full p-2 border-b border-gray-300 bg-transparent focus:outline-none focus:border-cyan-ink transition text-gray-800" placeholder="用于计算距离，如：杭州" />
          </div>
          <div class="col-span-2 mt-2">
            <label class="text-xs text-gray-500 uppercase block mb-3 font-bold tracking-wider">偏好标签 (多选)</label>
            <div class="flex flex-wrap gap-2">
              <button
                  v-for="tag in ['古风汉服', '特种兵', '亲子游', '博物馆']"
                  :key="tag"
                  @click="toggleTag(tag)"
                  :class="['px-3 py-1.5 rounded-full border text-xs transition', form.tags.includes(tag) ? 'bg-cyan-ink text-white border-cyan-ink' : 'border-gray-300 text-gray-600 hover:border-cyan-ink']"
              >
                {{ tag }}
              </button>
            </div>
          </div>
        </div>

        <div class="mt-8 flex gap-4">
          <button @click="$router.push('/login')" class="flex-1 py-3 rounded-lg border border-gray-300 text-gray-600 hover:bg-gray-50 transition">返回登录</button>
          <button @click="handleRegister" class="flex-1 bg-cyan-ink text-white py-3 rounded-lg hover:bg-cyan-light transition shadow-lg font-bold">立即注册</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  city: '',
  tags: [] // 数组，存标签
})

// 标签选择逻辑
const toggleTag = (tag) => {
  if (form.tags.includes(tag)) {
    form.tags = form.tags.filter(t => t !== tag)
  } else {
    form.tags.push(tag)
  }
}

const handleRegister = () => {
  if (!form.username || !form.password) {
    ElMessage.warning('请填写用户名和密码')
    return
  }
  if (form.password !== form.confirmPassword) {
    ElMessage.warning('两次密码输入不一致')
    return
  }

  // 构造发送给后端的数据 (把 tags 数组转成逗号分隔的字符串)
  const data = {
    username: form.username,
    password: form.password,
    city: form.city,
    tags: form.tags.join(',')
  }

  request.post('/auth/register', data).then(res => {
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  })
}
</script>

<style scoped>
.animate-fade-in-up { animation: fadeInUp 0.6s ease-out; }
@keyframes fadeInUp { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }
</style>