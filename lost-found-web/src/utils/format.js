const typeLabelMap = {
  LOST: '我丢了',
  FOUND: '我捡到了',
  SEEN: '我看到了',
  INFO: '我知道线索',
  LEAD: '我知道线索'
}

const statusLabelMap = {
  PENDING: '待审核',
  PUBLISHED: '已发布',
  REJECTED: '已驳回',
  RESOLVED: '已找回',
  EXPIRED: '已失效',
  APPROVED: '已通过'
}

const notificationTypeMap = {
  AUDIT_RESULT: '审核结果',
  SUBSCRIPTION_MATCH: '订阅匹配'
}

const matchedFieldLabelMap = {
  keyword: '关键词',
  location: '地点',
  category: '分类'
}

export function formatDateTime(value) {
  if (!value) {
    return '暂无'
  }

  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return value
  }

  return new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  }).format(date)
}

export function getClueTypeLabel(value) {
  return typeLabelMap[value] ?? value ?? '未知类型'
}

export function getStatusLabel(value) {
  return statusLabelMap[value] ?? value ?? '未知状态'
}

export function getNotificationTypeLabel(value) {
  return notificationTypeMap[value] ?? value ?? '站内消息'
}

export function getMatchedFieldsLabel(value) {
  if (!value) {
    return '暂无'
  }

  return String(value)
    .split(',')
    .map((item) => item.trim())
    .filter(Boolean)
    .map((item) => matchedFieldLabelMap[item] ?? item)
    .join('、')
}

export function getStatusClass(value) {
  return String(value || '').toLowerCase()
}
