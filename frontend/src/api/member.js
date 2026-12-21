import { apiGet, apiPostJson } from './client.js'

// ログイン中の会員の情報を取得する
export function getMember() {
  return apiGet('/api/member')
}

// 会員情報を更新する。form は { nickname, email, mbtiType, bio }
export function updateMember(form) {
  return apiPostJson('/api/member/update', form)
}

// 診断結果の MBTI タイプをプロフィールに反映する
export function updateMemberMbti(mbtiType) {
  return apiPostJson('/api/member/mbti', { mbtiType })
}
