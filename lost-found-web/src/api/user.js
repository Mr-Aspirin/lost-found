import request from '@/utils/request'

export function registerUser(data) {
  return request.post('/users/register', data)
}

export function loginUser(data) {
  return request.post('/users/login', data)
}

export function fetchCurrentUser() {
  return request.get('/users/me')
}

export function fetchUserById(id) {
  return request.get(`/users/${id}`)
}

export function updateNickname(data) {
  return request.patch('/users/me/nickname', data)
}

export function updatePassword(data) {
  return request.patch('/users/me/password', data)
}
