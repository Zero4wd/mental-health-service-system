import request from './request'

// 管理员端接口 /api/admin

// 统计
export function getAdminStatistics() {
  return request.get('/admin/statistics')
}
export function getUserTrend(params) {
  return request.get('/admin/statistics/user-trend', { params })
}

// 用户管理
export function getUsers(params) {
  return request.get('/admin/users', { params })
}
export function createUser(data) {
  return request.post('/admin/users', data)
}
export function updateUserStatus(id, status) {
  return request.put('/admin/users/' + id + '/status', null, { params: { status } })
}
export function deleteUser(id) {
  return request.delete('/admin/users/' + id)
}

// 角色权限
export function getRoles() {
  return request.get('/admin/roles')
}
export function getRolePermissions(id) {
  return request.get('/admin/roles/' + id + '/permissions')
}
export function assignPermissions(id, permissionIds) {
  return request.put('/admin/roles/' + id + '/permissions', permissionIds)
}

// 量表管理
export function createScale(data) {
  return request.post('/admin/scales', data)
}
export function updateScale(data) {
  return request.put('/admin/scales', data)
}
export function deleteScale(id) {
  return request.delete('/admin/scales/' + id)
}
export function updateScaleStatus(id, status) {
  return request.put('/admin/scales/' + id + '/status', null, { params: { status } })
}

// 知识管理
export function getAdminKnowledgeList(params) {
  return request.get('/admin/knowledge', { params })
}
export function getAdminKnowledgeStats() {
  return request.get('/admin/knowledge/stats')
}
export function createKnowledge(data) {
  return request.post('/admin/knowledge', data)
}
export function updateKnowledge(data) {
  return request.put('/admin/knowledge', data)
}
export function deleteKnowledge(id) {
  return request.delete('/admin/knowledge/' + id)
}
export function getKnowledgeCategories() {
  return request.get('/admin/knowledge/categories')
}

// 工具管理
export function createTool(data) {
  return request.post('/admin/tools', data)
}
export function updateTool(data) {
  return request.put('/admin/tools', data)
}
export function deleteTool(id) {
  return request.delete('/admin/tools/' + id)
}

// 内容审核
export function getReviews(params) {
  return request.get('/admin/reviews', { params })
}
export function reviewContent(id, status, comment) {
  return request.post('/admin/reviews/' + id + '/review', null, { params: { status, comment } })
}

// 系统配置
export function getConfigs() {
  return request.get('/admin/configs')
}
export function setConfig(data) {
  return request.post('/admin/configs', data)
}
export function deleteConfig(key) {
  return request.delete('/admin/configs/' + encodeURIComponent(key))
}

// 服务参数配置（心理咨询开放时间/时长/容量）
export function getServiceConfig() {
  return request.get('/admin/service-config')
}
export function saveServiceConfig(data) {
  return request.post('/admin/service-config', data)
}

// 系统日志
export function getLogs(params) {
  return request.get('/admin/logs', { params })
}

// AI 对话配置（管理员后台）
export function getAiConfig() {
  return request.get('/admin/ai-config')
}
export function saveAiConfig(data) {
  return request.post('/admin/ai-config', data)
}
// AI 网关运行时生效状态（验证后台配置是否真的被对话链路采用）
export function getAiStatus() {
  return request.get('/admin/ai-status')
}

// 用户编辑（管理员修改用户信息）
export function updateUser(id, data) {
  return request.put('/admin/users/' + id, data)
}

// 预约管理（服务管理-预约总览）
export function getAdminAppointments(params) {
  return request.get('/admin/appointments', { params })
}
export function updateAdminAppointment(id, data) {
  return request.put('/admin/appointments/' + id, data)
}
export function deleteAdminAppointment(id) {
  return request.delete('/admin/appointments/' + id)
}

// 知识分类管理
export function createKnowledgeCategory(data) {
  return request.post('/admin/knowledge-category', data)
}
export function updateKnowledgeCategory(data) {
  return request.put('/admin/knowledge-category', data)
}
export function deleteKnowledgeCategory(id) {
  return request.delete('/admin/knowledge-category/' + id)
}

// 数据统计：风险分层 / 量表使用
export function getAdminRiskStats() {
  return request.get('/admin/stats/risk')
}
export function getAdminScaleStats() {
  return request.get('/admin/stats/scale')
}
