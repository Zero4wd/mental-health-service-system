import request from './request'

// 心理服务人员端接口 /api/counselor

// 预约管理
export function getCounselorAppointments(params) {
  return request.get('/counselor/appointments', { params })
}
export function getTodaySchedule() {
  return request.get('/counselor/appointments/today')
}
export function confirmAppointment(id) {
  return request.post('/counselor/appointments/' + id + '/confirm')
}
export function completeAppointment(id) {
  return request.post('/counselor/appointments/' + id + '/complete')
}

// 咨询记录
export function saveConsultation(data) {
  return request.post('/counselor/consultations', data)
}
export function getCounselorConsultations(params) {
  return request.get('/counselor/consultations', { params })
}
export function getConsultationDetail(id) {
  return request.get('/counselor/consultations/' + id)
}

// 授权学生数据
export function getAuthorizedStudents() {
  return request.get('/counselor/students')
}
export function getStudentData(studentId) {
  return request.get('/counselor/students/' + studentId + '/data')
}

// 紧急求助
export function getCounselorHelp(params) {
  return request.get('/counselor/help', { params })
}
export function processHelp(id, status) {
  return request.post('/counselor/help/' + id + '/process', null, { params: { status } })
}

// 回访
export function getFollowUps(params) {
  return request.get('/counselor/followups', { params })
}
export function createFollowUp(data) {
  return request.post('/counselor/followups', data)
}
export function updateFollowUp(id, status) {
  return request.put('/counselor/followups/' + id, null, { params: { status } })
}
export function getFollowUpReminders() {
  return request.get('/counselor/followups/reminders')
}

// 预约取消
export function cancelAppointmentByCounselor(id, cancelReason) {
  return request.post('/counselor/appointments/' + id + '/cancel', null, { params: { cancelReason } })
}

// 咨询安排（真实预约管理）
export function getCounselorSchedule() {
  return request.get('/counselor/schedule')
}
export function saveCounselorSchedule(data) {
  return request.post('/counselor/schedule', data)
}

// 心理服务资源（自助工具）
export function getCounselorResources(params) {
  return request.get('/counselor/resources', { params })
}
export function getCounselorResourceDetail(id) {
  return request.get('/counselor/resources/' + id)
}
export function createCounselorResource(data) {
  return request.post('/counselor/resources', data)
}
export function updateCounselorResource(id, data) {
  return request.put('/counselor/resources/' + id, data)
}
export function deleteCounselorResource(id) {
  return request.delete('/counselor/resources/' + id)
}

// 工作台 / 重点关注 / 服务统计 / 回访提醒
export function getCounselorDashboard() {
  return request.get('/counselor/dashboard')
}
export function getFocusStudents() {
  return request.get('/counselor/focus-students')
}
// 可手动标记的学生候选（与本人有过预约的学生）
export function getFocusCandidates() {
  return request.get('/counselor/focus-students/candidates')
}
// 手动标记重点关注
export function markFocusStudent(studentId, reason) {
  return request.post('/counselor/focus-students/' + studentId, null, { params: { reason } })
}
// 移出重点关注
export function unmarkFocusStudent(studentId) {
  return request.delete('/counselor/focus-students/' + studentId)
}
export function getCounselorStats() {
  return request.get('/counselor/stats')
}
export function remindFollowUp(id) {
  return request.post('/counselor/followups/' + id + '/remind')
}
