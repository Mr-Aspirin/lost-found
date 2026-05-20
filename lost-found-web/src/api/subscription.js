import request from '@/utils/request'

export function createSubscription(data) {
  return request.post('/subscriptions', data)
}

export function fetchMySubscriptions(params) {
  return request.get('/subscriptions/mine', { params })
}

export function deleteSubscription(id) {
  return request.delete(`/subscriptions/${id}`)
}

export function fetchSubscriptionMatches(params) {
  return request.get('/subscriptions/matches', { params })
}
