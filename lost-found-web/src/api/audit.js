import request from '@/utils/request'

export function fetchPendingAudits(params) {
  return request.get('/audits/pending', { params })
}

export function fetchAuditRecords(params) {
  return request.get('/audits/records', { params })
}

export function approveAudit(clueId, data = {}) {
  return request.post(`/audits/${clueId}/approve`, data)
}

export function rejectAudit(clueId, data) {
  return request.post(`/audits/${clueId}/reject`, data)
}
