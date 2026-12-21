import { Link, useNavigate } from 'react-router'
import { logout } from '../api/auth.js'

// 画面上部の共通ヘッダー。loginId の有無でログイン中／未ログインの表示を切り替える
export default function Header({ loginId, onLogout }) {
  const navigate = useNavigate()

  async function handleLogout() {
    try {
      await logout()
      onLogout?.()
      navigate('/')
    } catch {
      alert('ログアウトできませんでした。もう一度お試しください。')
    }
  }

  return (
    <header className="header">
      <Link to="/" className="header-title">MBTI 性格診断</Link>
      {loginId ? (
        <>
          <Link to="/member" className="header-link">マイページ</Link>
          <span className="header-user">{loginId} さん</span>
          <button type="button" onClick={handleLogout}>ログアウト</button>
        </>
      ) : (
        <div className="header-actions">
          <Link to="/login" className="header-link">ログイン</Link>
          <Link to="/register" className="header-link">新規登録</Link>
        </div>
      )}
    </header>
  )
}
