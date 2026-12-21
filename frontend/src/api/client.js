// サーバー（Spring Boot）と通信するための共通処理。
// 画面のコンポーネントからは直接 fetch を呼ばず、auth.js や member.js を通して使う。

const CSRF_COOKIE_NAME = 'XSRF-TOKEN'
const CSRF_HEADER_NAME = 'X-XSRF-TOKEN'

// その時点の Cookie から CSRF トークンを読み出す。
// トークンはログイン・ログアウトのたびに入れ替わるので、起動時に1回だけ読んで保存せず、送信のたびに読み直す。
function getCsrfToken() {
  const cookie = document.cookie
    .split('; ')
    .find((item) => item.startsWith(CSRF_COOKIE_NAME + '='))
  if (!cookie) {
    return null
  }
  return decodeURIComponent(cookie.substring(CSRF_COOKIE_NAME.length + 1))
}

// レスポンスを確認し、成功なら JSON を返す。失敗ならステータスコード（401 など）付きのエラーを投げる
async function handleResponse(response) {
  if (!response.ok) {
    const error = new Error(`サーバーからエラーが返りました（${response.status}）`)
    error.status = response.status
    throw error
  }
  const text = await response.text()
  return text ? JSON.parse(text) : null
}

// GET リクエスト（データの取得）。GET には CSRF トークンは要らない
export async function apiGet(path) {
  const response = await fetch(path)
  return handleResponse(response)
}

// POST や DELETE など状態を変更するリクエストの共通処理。
// CSRF トークンと必要なヘッダーを付けて送る。
async function requestWithCsrf(method, path, contentType, body) {
  // トークンの Cookie がまだない場合（ログアウト直後など）は、先に GET を1回送って受け取る
  if (!getCsrfToken()) {
    await fetch('/api/auth/status')
  }

  const headers = {}
  if (contentType) {
    headers['Content-Type'] = contentType
  }
  headers[CSRF_HEADER_NAME] = getCsrfToken()

  const response = await fetch(path, { method, headers, body })
  return handleResponse(response)
}

// フォーム形式で POST する（ログイン・ログアウト。Spring Security はこの形式で受け取る）。
// params は { loginId: 'member01', password: '...' } のようなオブジェクト。送る値がなければ省略できる
export function apiPostForm(path, params = {}) {
  return requestWithCsrf('POST', path, 'application/x-www-form-urlencoded', new URLSearchParams(params))
}

// JSON 形式で POST する（会員情報の更新や診断送信など、自分で作った API）。
// data は { name: '...', email: '...' } のようなオブジェクト
export function apiPostJson(path, data) {
  return requestWithCsrf('POST', path, 'application/json', JSON.stringify(data))
}

// DELETE リクエスト（診断履歴の削除など）
export function apiDelete(path) {
  return requestWithCsrf('DELETE', path)
}
