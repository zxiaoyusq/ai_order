export const orderStatusLabel = (s?: string): string => {
  switch (s) {
    case 'WAIT_CONFIRM': return '待确认'
    case 'WAIT_PAY': return '待支付'
    case 'PAID_ESCROW': return '担保已支付'
    case 'PAID': return '已支付'
    case 'IN_PROGRESS': return '进行中'
    case 'WAIT_ACCEPTANCE': return '待验收'
    case 'COMPLETED': return '已完成'
    case 'REFUNDING': return '退款中'
    case 'REFUNDED': return '已退款'
    case 'DISPUTING': return '纠纷中'
    case 'CANCELLED': return '已取消'
    default: return s || '-'
  }
}

export const demandStatusLabel = (s?: string): string => {
  switch (s) {
    case 'DRAFT': return '草稿'
    case 'PUBLISHED': return '已发布'
    case 'COMMUNICATING': return '沟通中'
    case 'SELECTED': return '已选定'
    case 'IN_PROGRESS': return '进行中'
    case 'COMPLETED': return '已完成'
    case 'CLOSED': return '已关闭'
    default: return s || '-'
  }
}

export const auditStatusLabel = (s?: string): string => {
  switch (s) {
    case 'PENDING': return '待审核'
    case 'APPROVED': return '已通过'
    case 'REJECTED': return '已驳回'
    default: return s || '-'
  }
}

export const quoteStatusLabel = (s?: string): string => {
  switch (s) {
    case 'PENDING': return '待处理'
    case 'VIEWED': return '已查看'
    case 'ACCEPTED': return '已接受'
    case 'REJECTED': return '已拒绝'
    case 'WITHDRAWN': return '已撤回'
    default: return s || '-'
  }
}

export const splitTags = (s?: string | null): string[] => {
  if (!s) return []
  return s.split(/[,，;；\s|]+/).map(x => x.trim()).filter(Boolean)
}

export const formatDate = (s?: string): string => {
  if (!s) return '-'
  try {
    const d = new Date(s)
    if (isNaN(d.getTime())) return s
    const pad = (n: number) => n < 10 ? '0' + n : '' + n
    return `${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
  } catch { return s }
}

export const formatMoney = (n?: number | string): string => {
  if (n === null || n === undefined || n === '') return '-'
  const v = typeof n === 'string' ? parseFloat(n) : n
  if (isNaN(v as number)) return String(n)
  return '¥' + (v as number).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}
