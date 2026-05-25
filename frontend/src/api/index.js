
import axios from 'axios'

const instance = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
instance.interceptors.request.use(
  config => {
    const sessionId = localStorage.getItem('sessionId')
    if (sessionId) {
      config.headers['Session-Id'] = sessionId
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
instance.interceptors.response.use(
  response => {
    const data = response.data
    if (data.code === 200) {
      return data.data
    } else {
      return Promise.reject(new Error(data.message || '请求失败'))
    }
  },
  error => {
    if (error.response) {
      const message = error.response.data?.message || '请求失败'
      return Promise.reject(new Error(message))
    }
    return Promise.reject(error)
  }
)

// 用户相关API
export const userAPI = {
  register: data => instance.post('/users/register', data),
  login: data => instance.post('/users/login', data),
  logout: () => instance.post('/users/logout'),
  getUser: id => instance.get(`/users/${id}`),
  updateUser: (id, data) => instance.put(`/users/${id}`, data)
}

// 微博相关API
export const weiboAPI = {
  create: data => instance.post('/weibos', data),
  list: (page, size) => instance.get('/weibos', { params: { page, size } }),
  get: id => instance.get(`/weibos/${id}`),
  getUserWeibos: userId => instance.get(`/weibos/user/${userId}`),
  update: (id, data) => instance.put(`/weibos/${id}`, data),
  delete: id => instance.delete(`/weibos/${id}`)
}

// 评论相关API
export const commentAPI = {
  create: (weiboId, data) => instance.post(`/comments/weibo/${weiboId}`, data),
  list: weiboId => instance.get(`/comments/weibo/${weiboId}`),
  delete: id => instance.delete(`/comments/${id}`)
}

// 点赞相关API
export const likeAPI = {
  toggle: weiboId => instance.post(`/likes/weibo/${weiboId}`),
  isLiked: weiboId => instance.get(`/likes/weibo/${weiboId}`)
}

export default instance