import axios from 'axios'
import { getSession, clearSession } from '../utils/session.js'
import { mockRequest } from './mock.js'
const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'
const http = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL || '/api/v1', timeout: 15000 })
http.interceptors.request.use(config => {
  const token = getSession()?.token
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})
http.interceptors.response.use(
  response => {
    const body = response.data
    if (!body || typeof body.code !== 'number') throw new Error('后端响应不符合统一格式 {code,message,data}')
    if (body.code !== 0) throw new Error(body.message || '请求失败')
    return body.data
  },
  error => {
    if (error.response?.status === 401) {
      clearSession()
      if (location.pathname !== '/login') location.replace('/login')
    }
    return Promise.reject(new Error(error.response?.data?.message || error.message || '网络异常'))
  }
)
async function call(method, url, data, params) {
  if (USE_MOCK) return mockRequest({ method, url, data, params, token: getSession()?.token })
  return http({ method, url, ...(method === 'get' ? { params } : { data }) })
}
export const authApi = {
  login: payload => call('post', '/auth/login', payload),
  me: () => call('get', '/auth/me')
}
export const dashboardApi = { summary: () => call('get', '/dashboard/summary') }
export const ticketsApi = {
  list: params => call('get', '/tickets', null, params),
  detail: id => call('get', `/tickets/${id}`),
  create: payload => call('post', '/tickets', payload),
  update: (id, payload) => call('put', `/tickets/${id}`, payload),
  updateStatus: (id, status) => call('patch', `/tickets/${id}/status`, { status }),
  remove: id => call('delete', `/tickets/${id}`),
  comments: id => call('get', `/tickets/${id}/comments`),
  addComment: (id, content) => call('post', `/tickets/${id}/comments`, { content }),
  removeComment: (id, commentId) => call('delete', `/tickets/${id}/comments/${commentId}`)
}
export const usersApi = {
  list: params => call('get', '/users', null, params),
  options: () => call('get', '/users/options'),
  create: payload => call('post', '/users', payload),
  changeStatus: (id, enabled) => call('patch', `/users/${id}/status`, { enabled })
}
export const categoriesApi = {
  list: () => call('get', '/categories'),
  create: payload => call('post', '/categories', payload),
  update: (id, payload) => call('put', `/categories/${id}`, payload),
  remove: id => call('delete', `/categories/${id}`)
}
export async function uploadImage(file) {
  if (USE_MOCK) return mockRequest({ method: 'post', url: '/files/upload', data: file, token: getSession()?.token })
  const formData = new FormData()
  formData.append('file', file)
  return http.post('/files/upload', formData)
}
export const isMock = USE_MOCK
