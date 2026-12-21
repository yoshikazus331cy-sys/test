import { useEffect, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { getAuthStatus, login } from '../api/auth.js'
import Header from '../components/Header.jsx'

export default function LoginPage() {
  const navigate = useNavigate()
  const location = useLocation()
  const [loginId, setLoginId] = useState('')
  const [password, setPassword] = useState('')
  const [errorMessage, setErrorMessage] = useState('')

  useEffect(() => {
    async function checkLoginStatus() {
      try {
        const status = await getAuthStatus()
        if (status.loggedIn) {
          navigate('/member')
        }
      } catch {
        setErrorMessage('サーバーに接続できません。backend が起動しているか確認してください。')
      }
    }
    checkLoginStatus()
  }, [navigate])

  async function handleSubmit(event) {
    event.preventDefault()
    setErrorMessage('')
    try {
      await login(loginId, password)
      navigate(location.state?.from || '/')
    } catch (error) {
      if (error.status === 401) {
        setErrorMessage('ログイン ID またはパスワードが違います。')
      } else {
        setErrorMessage(`ログインできませんでした（${error.status ?? '通信エラー'}）。`)
      }
    }
  }

  return (
    <>
      <Header loginId={null} />
      <main className="container">
        <h1>ログイン</h1>
        <p>ログイン ID とパスワードを入力してください。</p>
        <form onSubmit={handleSubmit}>
          <label>
            ログイン ID
            <input value={loginId} onChange={(event) => setLoginId(event.target.value)} required />
          </label>
          <label>
            パスワード
            <input type="password" value={password} onChange={(event) => setPassword(event.target.value)} required />
          </label>
          {errorMessage && <p className="error">{errorMessage}</p>}
          <button type="submit">ログイン</button>
        </form>
        <p className="sub-links">
          アカウントをお持ちでない方は <Link to="/register">新規登録</Link> ／{' '}
          <Link to="/">トップへ戻る</Link>
        </p>
      </main>
    </>
  )
}
