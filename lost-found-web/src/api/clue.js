import request from '@/utils/request'

export function fetchClues(params) {
  return request.get('/clues', { params })
}

export function searchClues(params) {
  return request.get('/clues/search', { params })
}

export function fetchClueDetail(id) {
  return request.get(`/clues/${id}`)
}

export function fetchRawClueDetail(id) {
  return request.get(`/clues/${id}/raw`)
}

export function fetchMyClues(params) {
  return request.get('/clues/mine', { params })
}

export function publishClue(data) {
  return request.post('/clues', data)
}

export function likeClue(id) {
  return request.post(`/clues/${id}/like`)
}

export function updateClueStatus(id, data) {
  return request.put(`/clues/${id}/status`, data)
}
