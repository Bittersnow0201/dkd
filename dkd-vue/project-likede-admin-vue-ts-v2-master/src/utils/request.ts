import axios from 'axios'
import { Message } from 'element-ui'
import { UserModule } from '@/store/modules/user'

const request = axios.create({
  baseURL: process.env.VUE_APP_BASE_API,
  timeout: 30000
})
request.defaults.headers.post['Content-Type'] = 'application/json'

// Request interceptors
request.interceptors.request.use(
  config => {
    // Add X-Access-Token header to every request, you can add other custom headers here
    if (UserModule.token) {
      config.headers['accessToken'] = UserModule.token
    }
    return config
  },
  error => {
    Promise.reject(error)
  }
)

// Response interceptors
request.interceptors.response.use(
  response => response,
  error => {
    if (!error.response) {
      Message({
        message: '网络错误，请检查网络连接',
        type: 'error',
        duration: 5 * 1000
      })
      return Promise.reject(error)
    }

    // Status Code 401 - token expired or invalid
    if (error.response.status === 401) {
      const msg = error.response.data && error.response.data.message
        ? error.response.data.message
        : '登录已过期，请重新登录'
      Message({
        message: msg,
        type: 'error',
        duration: 5 * 1000
      })
      UserModule.ResetToken()
      window.location.href = '/login'
      return Promise.reject(error)
    }

    // Status Code 500
    if (error.response.status === 500) {
      Message({
        message: error.response.data,
        type: 'error',
        duration: 5 * 1000
      })
      return Promise.reject(error.response.data)
    }

    // Status Code 404, 503...
    const message = '服务器开小差了，请稍后重试'
    Message({
      message: message, // error.response.statusText,
      type: 'error',
      duration: 5 * 1000
    })
    // eslint-disable-next-line prefer-promise-reject-errors
    return Promise.reject(message)
  }
)

export default request
