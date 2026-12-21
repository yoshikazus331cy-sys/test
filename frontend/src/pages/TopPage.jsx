import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { getAuthStatus } from '../api/auth.js'
import Header from '../components/Header.jsx'

export default function TopPage() {
  const [auth, setAuth] = useState({ checked: false, loggedIn: false, loginId: null })
  const [errorMessage, setErrorMessage] = useState('')

  useEffect(() => {
    async function loadStatus() {
      try {
        const status = await getAuthStatus()
        setAuth({ checked: true, loggedIn: status.loggedIn, loginId: status.loginId })
      } catch {
        setAuth({ checked: true, loggedIn: false, loginId: null })
        setErrorMessage('サーバーに接続できません。backend が起動しているか確認してください。')
      }
    }
    loadStatus()
  }, [])

  return (
    <>
      <Header
        loginId={auth.loginId}
        onLogout={() => setAuth({ checked: true, loggedIn: false, loginId: null })}
      />
      <main className="container">
        <h1>MBTI 性格診断</h1>
        <p className="lead">
          質問に答えて、あなたの性格タイプ（16タイプ）を診断します。
        </p>

        {errorMessage && <p className="error">{errorMessage}</p>}

        <section className="menu-card">
          <div className="menu-card-header">
            <h2>かんたん診断（全12問）</h2>
            <span className="badge">ログイン不要</span>
          </div>
          <p className="menu-card-desc">
            各軸3問ずつの手軽な診断です。登録なしですぐに性格タイプの傾向をチェックできます。
          </p>
          <Link to="/diagnosis/simple" className="btn-primary">
            かんたん診断をはじめる
          </Link>
        </section>

        <section className="menu-card">
          <div className="menu-card-header">
            <h2>詳しい診断（全20問）</h2>
            <span className="badge badge-member">会員限定</span>
          </div>
          <p className="menu-card-desc">
            各軸5問ずつの詳しい診断です。診断結果をアカウントに保存してマイページで確認できます。
          </p>

          {auth.checked && auth.loggedIn ? (
            <div className="action-row">
              <Link to="/diagnosis/detail" className="btn-primary">
                詳しい診断をはじめる
              </Link>
              <Link to="/member" className="btn-secondary">
                マイページへ
              </Link>
            </div>
          ) : (
            <>
              <p className="notice-text">
                ※ 詳しい診断を受けるには、アカウント登録またはログインが必要です。
              </p>
              <div className="action-row">
                <Link to="/register" className="btn-primary">
                  アカウント登録する
                </Link>
                <Link to="/login" className="btn-secondary">
                  ログイン
                </Link>
              </div>
            </>
          )}
        </section>
      </main>
    </>
  )
}
