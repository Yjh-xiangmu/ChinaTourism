import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建 axios 实例
const request = axios.create({
    baseURL: 'http://localhost:8080', // 后端接口地址
    timeout: 5000
})

// 响应拦截器：自动处理后端返回的结果
request.interceptors.response.use(
    response => {
        const res = response.data
        // 如果后端返回 code 不是 200，说明出错了 (比如密码错误)
        if (res.code !== 200) {
            ElMessage.error(res.msg || '系统异常')
            return Promise.reject(new Error(res.msg || 'Error'))
        }
        return res.data // 直接把数据层剥离出来返回
    },
    error => {
        ElMessage.error(error.message || '网络连接失败')
        return Promise.reject(error)
    }
)

export default request