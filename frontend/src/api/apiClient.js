import axios from 'axios'

const apiClient = axios.create({
    baseURL: '/api',
    timeout: 10000,
    headers: {
        'Content-Type': 'application/json'
    },
    withCredentials: true
})

apiClient.interceptors.request.use(
    config => {
        config.withCredentials = true;
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

apiClient.interceptors.response.use(
    response => {
        const res = response.data
        if (res.code === 200) {
            return res.data
        }
        return Promise.reject(res.message)
    },
    error => {
        if (error.response) {
            if (error.response.status === 401) {
                console.log('Unauthorized access, redirecting to login...');
                localStorage.removeItem('user')
                localStorage.removeItem('cart')
            }
            return Promise.reject(error)
        } else if (error.request) {
            console.error('Network Error: No response received')
            return Promise.reject(new Error('网络连接失败，请检查服务器是否运行'))
        } else {
            console.error('Error:', error.message)
            return Promise.reject(error)
        }
    }
)

export default apiClient