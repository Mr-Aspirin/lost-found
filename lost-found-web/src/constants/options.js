export const CLUE_TYPE_OPTIONS = [
  { label: '我丢了', value: 'LOST' },
  { label: '我捡到了', value: 'FOUND' },
  { label: '我看到了', value: 'SEEN' },
  { label: '我知道线索', value: 'LEAD' }
]

export const CATEGORY_OPTIONS = [
  '证件',
  '电子设备',
  '书籍资料',
  '钥匙',
  '服饰',
  '钱包',
  '其他'
]

export const CLUE_STATUS_OPTIONS = [
  { label: '待审核', value: 'PENDING' },
  { label: '已发布', value: 'PUBLISHED' },
  { label: '已驳回', value: 'REJECTED' },
  { label: '已找回', value: 'RESOLVED' },
  { label: '已失效', value: 'EXPIRED' }
]

export const AUDIT_STATUS_OPTIONS = [
  { label: '待审核', value: 'PENDING' },
  { label: '已通过', value: 'APPROVED' },
  { label: '已驳回', value: 'REJECTED' }
]
