import request from './request'

// 认证模块 /api/auth
export function login(data) {
  return request.post('/auth/login', data)
}

export function register(data) {
  return request.post('/auth/register', data)
}

export function logout() {
  return request.post('/auth/logout')
}

export function updatePassword(data) {
  return request.post('/auth/password', data)
}

export function forgotPassword(data) {
  return request.post('/auth/forgot-password', data)
}

export function resetPassword(data) {
  return request.post('/auth/reset-password', data)
}

export function getMe() {
  return request.get('/auth/me')
}

export function getRole() {
  return request.get('/auth/role')
}

export function getUid() {
  return request.get('/auth/uid')
}
