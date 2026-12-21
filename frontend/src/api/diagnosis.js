import { apiDelete, apiGet, apiPostJson } from './client.js'

// 診断モード（'simple' | 'detail'）に応じた質問一覧を取得する
export function getDiagnosisQuestions(mode) {
  return apiGet(`/api/diagnosis/${mode}/questions`)
}

// 診断の回答を送信して結果を取得する
export function submitDiagnosis(mode, answers) {
  return apiPostJson(`/api/diagnosis/${mode}`, { answers })
}

// ログイン中の会員の診断履歴を取得する
export function getDiagnosisHistory() {
  return apiGet('/api/diagnosis/history')
}

// 指定 ID の診断履歴を削除する
export function deleteDiagnosisHistory(id) {
  return apiDelete(`/api/diagnosis/history/${id}`)
}
