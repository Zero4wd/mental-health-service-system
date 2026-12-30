import request from './request'

// 学生端接口 /api/*（Web 端一般不直接调用，保留供全局任务的三端对齐与扩展使用）
// 心情打卡
export function moodCheckin(data) {
  return request.post('/mood/checkin', data)
}
export function getMoodToday() {
  return request.get('/mood/today')
}
export function getMoodHistory(params) {
  return request.get('/mood/history', { params })
}
export function getMoodTrend(params) {
  return request.get('/mood/trend', { params })
}

// 心理测评
export function getScaleList(params) {
  return request.get('/scale/list', { params })
}
export function getScaleDetail(id) {
  return request.get('/scale/' + id)
}
export function submitScale(data) {
  return request.post('/scale/submit', data)
}
export function getScaleRecords(params) {
  return request.get('/scale/records', { params })
}
export function getScaleRecordDetail(id) {
  return request.get('/scale/records/' + id)
}
export function getLatestScale() {
  return request.get('/scale/latest')
}

// 心理知识
export function getKnowledgeCategories() {
  return request.get('/knowledge/categories')
}
export function getKnowledgeList(params) {
  return request.get('/knowledge/list', { params })
}
export function getKnowledgeDetail(id) {
  return request.get('/knowledge/' + id)
}

// 自助工具
export function getToolList(params) {
  return request.get('/tool/list', { params })
}
export function getToolDetail(id) {
  return request.get('/tool/' + id)
}

// 个性化推荐
export function generateRecommend() {
  return request.post('/recommend/generate')
}
export function getRecommendList() {
  return request.get('/recommend/my')
}

// 咨询预约
export function bookAppointment(data) {
  return request.post('/appointment/book', data)
}
export function getMyAppointments(params) {
  return request.get('/appointment/my', { params })
}
export function cancelAppointment(id, params) {
  return request.post('/appointment/' + id + '/cancel', null, { params })
}
export function getAppointmentDetail(id) {
  return request.get('/appointment/' + id)
}

// 我的咨询
export function getMyConsultations(params) {
  return request.get('/consultation/my', { params })
}
export function getConsultationDetail(id) {
  return request.get('/consultation/' + id)
}
export function sendMessage(data) {
  return request.post('/consultation/message', data)
}
export function getMessages(id) {
  return request.get('/consultation/' + id + '/messages')
}
export function markRead(id) {
  return request.post('/consultation/' + id + '/read')
}

// 求助
export function submitHelp(data) {
  return request.post('/help/submit', data)
}
export function getMyHelp() {
  return request.get('/help/my')
}

// 数据授权
export function setAuthorization(data) {
  return request.post('/authorization/set', data)
}
export function getMyAuthorizations() {
  return request.get('/authorization/my')
}

// 心理健康档案
export function getMyArchive() {
  return request.get('/archive/mine')
}
