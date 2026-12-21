import { apiGet, apiPostForm, apiPostJson } from './client.js'

// ログイン状態を取得する → { loggedIn: true/false, loginId: 'member01' または null }
export function getAuthStatus() {
  return apiGet('/api/auth/status')
}

// 新規会員登録をする → form は { loginId, password, nickname, email }
export function register(form) {
  return apiPostJson('/api/auth/register', form)
}

// ログインする（Spring Security のフォームログインなので、フォーム形式で送る）
export function login(loginId, password) {
  return apiPostForm('/api/login', { loginId, password })
}

// ログアウトする
export function logout() {
  return apiPostForm('/api/logout')
}
