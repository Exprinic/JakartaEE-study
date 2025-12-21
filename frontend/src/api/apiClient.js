import axios from 'axios'

const apiClient = axios.create({
    baseURL: '/api',
    timeout:10000,
    headers:{
        'Content-Type':'application/json'
    },
    withCredentials:true
})

apiClient.interceptors.request.use(
    config => {
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

apiClient.interceptors.response.use(
    response => {
        const res  =response.data
        if(res.code===200){
            return res.data
        }
        return Promise.reject(res.message)
    },
    error => {
        // 增强错误处理
        if (error.response) {
            // 服务器返回了错误状态码
            if (error.response.status === 401) {
                // 处理未授权错误
            }
            return Promise.reject(error)
        } else if (error.request) {
            // 请求已发出但没有收到响应
            console.error('Network Error: No response received')
            return Promise.reject(new Error('网络连接失败，请检查服务器是否运行'))
        } else {
            // 其他错误
            console.error('Error:', error.message)
            return Promise.reject(error)
        }
    }
)

export default apiClient