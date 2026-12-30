// 通用格式化工具

// 时间格式化 yyyy-MM-dd HH:mm:ss（兼容后端 LocalDateTime 序列化字符串）
export function formatDateTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

export function formatDate(value) {
  if (!value) return '-'
  return String(value).slice(0, 10)
}

// 预约/咨询状态映射
export const APPOINTMENT_STATUS = {
  0: '待确认',
  1: '已确认',
  2: '已完成',
  3: '已取消'
}

export function appointmentStatusText(status) {
  return APPOINTMENT_STATUS[status] ?? String(status ?? '-')
}

export function appointmentStatusTag(status) {
  return `tag-status-${status ?? 3}`
}

// 求助状态映射 0待处理 1处理中 2已处理
export const HELP_STATUS = {
  0: '待处理',
  1: '处理中',
  2: '已处理'
}

export function helpStatusText(status) {
  return HELP_STATUS[status] ?? String(status ?? '-')
}

// 回访状态 0待回访 1已回访
export const FOLLOWUP_STATUS = {
  0: '待回访',
  1: '已回访'
}

export function followUpStatusText(status) {
  return FOLLOWUP_STATUS[status] ?? String(status ?? '-')
}

// 用户状态 0禁用 1正常
export const USER_STATUS = {
  0: '禁用',
  1: '正常'
}

export function userStatusText(status) {
  return USER_STATUS[status] ?? String(status ?? '-')
}

// 量表状态 0下架 1上架
export const SCALE_STATUS = {
  0: '下架',
  1: '上架'
}

export function scaleStatusText(status) {
  return SCALE_STATUS[status] ?? String(status ?? '-')
}

// 量表类型 1趣味 2专业
export const SCALE_TYPE = {
  1: '趣味',
  2: '专业'
}

export function scaleTypeText(type) {
  return SCALE_TYPE[type] ?? String(type ?? '-')
}

// 内容审核状态 0待审核 1通过 2驳回
export const REVIEW_STATUS = {
  0: '待审核',
  1: '已通过',
  2: '已驳回'
}

export function reviewStatusText(status) {
  return REVIEW_STATUS[status] ?? String(status ?? '-')
}

// 内容类型 1知识 2工具 3量表
export const REVIEW_CONTENT_TYPE = {
  1: '知识',
  2: '工具',
  3: '量表'
}

export function reviewContentTypeText(type) {
  return REVIEW_CONTENT_TYPE[type] ?? String(type ?? '-')
}

// 风险分层 1-4
export function riskLevelText(level) {
  const map = { 1: '低风险', 2: '中风险', 3: '较高风险', 4: '高风险' }
  return map[level] ?? String(level ?? '-')
}

export function riskLevelClass(level) {
  return `risk-${level}`
}
