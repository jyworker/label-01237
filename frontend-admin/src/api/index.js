import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message))
    }
    return res
  },
  (error) => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

// 教辅资料 API
export const materialApi = {
  list: () => request.get('/material/list'),
  getById: (id) => request.get(`/material/get/${id}`),
  add: (data) => request.post('/material/add', data),
  update: (data) => request.put('/material/update', data),
  delete: (id) => request.delete(`/material/delete/${id}`)
}

// 借阅记录 API
export const borrowApi = {
  list: () => request.get('/borrow/list'),
  detail: (id) => request.get(`/borrow/detail/${id}`),
  create: (data) => request.post('/borrow/create', data)
}

// 上传 API
export const uploadApi = {
  image: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/upload/image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

export default request
