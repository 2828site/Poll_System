import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  response => response,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('admin')
      window.location.href = '/admin/login'
    }
    return Promise.reject(error)
  }
)

export default {
  login(username, password) {
    return api.post('/auth/login', { username, password })
  },
  logout() {
    return api.post('/auth/logout')
  },
  verifyToken() {
    return api.get('/auth/verify')
  },
  getCurrentAdmin() {
    return api.get('/auth/me')
  },
  getPolls() {
    return api.get('/polls')
  },
  getPoll(id) {
    return api.get(`/polls/${id}`)
  },
  createPoll(data) {
    return api.post('/polls', data)
  },
  updatePoll(id, data) {
    return api.put(`/polls/${id}`, data)
  },
  deletePoll(id) {
    return api.delete(`/polls/${id}`)
  },
  vote(pollId, data) {
    return api.post(`/polls/${pollId}/vote`, data)
  },
  getResults(id) {
    return api.get(`/polls/${id}/results`)
  },
  verifyPassword(pollId, password) {
    return api.post(`/polls/${pollId}/verify-password`, { password })
  },
  getAdmins() {
    return api.get('/admins')
  },
  createAdmin(username, password, role) {
    return api.post('/admins', { username, password, role })
  },
  changePassword(id, oldPassword, newPassword) {
    return api.put(`/admins/${id}/password`, { oldPassword, newPassword })
  },
  deleteAdmin(id) {
    return api.delete(`/admins/${id}`)
  }
}
