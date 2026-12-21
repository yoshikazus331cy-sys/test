import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { getAuthStatus, login, register } from '../api/auth.js'
import Header from '../components/Header.jsx'

export default function RegisterPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const [form, setForm] = useState({
    loginId: '',
    password: '',
    nickname: '',
    email: '',
  })
  const [errorMessage, setErrorMessage] = useState('')
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    async function checkStatus() {
      try {
        const status = await getAuthStatus()
        if (status.loggedIn) {
          navigate('/')
        }
      } catch {
        setErrorMessage('サーバーに接続できません。backend が起動しているか確認してください。')
      }
    }
    checkStatus()
  }, [navigate])

  function handleChange(event) {
    setForm({ ...form, [event.target.name]: event.target.value })
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setErrorMessage('')
    setSubmitting(true)
    try {
      await register(form)
      await login(form.loginId, form.password)
      navigate(location.state?.from || '/')
    } catch (error) {
      if (error.status === 409) {
        setErrorMessage('このログイン ID はすでに使われています。別の ID を入力してください。')
      } else if (error.status === 400) {
        setErrorMessage('入力内容を確認してください（ID は半角英数字・_・- で3文字以上、パスワードは6文字以上）。')
      } else {
        setErrorMessage(`登録できませんでした（${error.status ?? '通信エラー'}）。`)
      }
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <>
      <Header loginId={null} />
      <main className="container">
        <h1>新規アカウント登録</h1>
        <p className="lead">
          アカウントを登録すると、全20問の詳しい診断と結果の保存ができます。
        </p>
        <form onSubmit={handleSubmit}>
          <label>
            ログイン ID（半角英数字・_・-、3〜50文字）
            <input
              name="loginId"
              value={form.loginId}
              onChange={handleChange}
              minLength={3}
              maxLength={50}
              pattern="[a-zA-Z0-9_-]+"
              required
            />
          </label>
          <label>
            パスワード（6文字以上）
            <input
              type="password"
              name="password"
              value={form.password}
              onChange={handleChange}
              minLength={6}
              maxLength={100}
              required
            />
          </label>
          <label>
            ニックネーム
            <input
              name="nickname"
              value={form.nickname}
              onChange={handleChange}
              maxLength={50}
              required
            />
          </label>
          <label>
            メールアドレス
            <input
              type="email"
              name="email"
              value={form.email}
              onChange={handleChange}
              required
            />
          </label>
          {errorMessage && <p className="error">{errorMessage}</p>}
          <button type="submit" disabled={submitting}>
            {submitting ? '登録中...' : '登録してはじめる'}
          </button>
        </form>
        <p className="sub-links">
          すでにアカウントをお持ちの方は <Link to="/login">ログイン</Link> ／{' '}
          <Link to="/">トップへ戻る</Link>
        </p>
      </main>
    </>
  )
}
