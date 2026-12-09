export const statusOptions = [
  { value: 'OPEN', label: '待处理', type: 'info' },
  { value: 'IN_PROGRESS', label: '处理中', type: 'warning' },
  { value: 'RESOLVED', label: '已解决', type: 'success' },
  { value: 'CLOSED', label: '已关闭', type: '' }
]
export const priorityOptions = [
  { value: 'LOW', label: '低', type: 'info' },
  { value: 'MEDIUM', label: '中', type: '' },
  { value: 'HIGH', label: '高', type: 'warning' },
  { value: 'URGENT', label: '紧急', type: 'danger' }
]
export const getMeta = (items, value) => items.find(item => item.value === value) || { label: value || '—', type: '' }
export const fmtDate = (value) => value ? String(value).replace('T', ' ').slice(0, 16) : '—'
