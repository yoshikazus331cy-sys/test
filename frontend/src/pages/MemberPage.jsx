import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router'
import { deleteDiagnosisHistory, getDiagnosisHistory } from '../api/diagnosis.js'
import { getMember, updateMember, updateMemberMbti } from '../api/member.js'
import Header from '../components/Header.jsx'
import { findMbtiType, MBTI_TYPES } from '../data/mbtiTypes.js'

// サーバーから受け取った会員情報を、フォームの入力欄に入れる形に変換する。
// ?? は「左側が null か undefined のときだけ右側を使う」演算子。
// 値が未登録（null）の項目は空文字にする（input や select の value に null を渡すと React が警告を出すため）
function toForm(member) {
  return {
    nickname: member.nickname ?? '',
    email: member.email ?? '',
    mbtiType: member.mbtiType ?? '',
    bio: member.bio ?? '',
  }
}

export default function MemberPage() {
  const navigate = useNavigate()
  const [loginId, setLoginId] = useState('')
  const [form, setForm] = useState({ nickname: '', email: '', mbtiType: '', bio: '' })
  const [history, setHistory] = useState([])
  const [message, setMessage] = useState('') // 成功したときのメッセージ（緑で表示）
  const [errorMessage, setErrorMessage] = useState('') // 失敗したときのメッセージ（赤で表示）

  // 画面を開いたときに会員情報と診断履歴を取得する。
  // 未ログイン（401）ならログイン画面へ移動する
  useEffect(() => {
    async function loadMember() {
      try {
        const [member, historyList] = await Promise.all([getMember(), getDiagnosisHistory()])
        setLoginId(member.loginId)
        setForm(toForm(member))
        setHistory(historyList)
      } catch (error) {
        if (error.status === 401) {
          navigate('/login')
        } else {
          setErrorMessage('会員情報を取得できませんでした。')
        }
      }
    }
    loadMember()
  }, [navigate])

  function handleChange(event) {
    setForm({ ...form, [event.target.name]: event.target.value })
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setMessage('')
    setErrorMessage('')
    try {
      const updated = await updateMember(form)
      setForm(toForm(updated))
      setMessage('保存しました。')
    } catch (error) {
      if (error.status === 401) {
        navigate('/login')
      } else if (error.status === 400) {
        setErrorMessage('入力内容を確認してください。')
      } else {
        setErrorMessage(`保存できませんでした（${error.status ?? '通信エラー'}）。`)
      }
    }
  }

  async function handleApplyHistory(mbtiType) {
    setMessage('')
    setErrorMessage('')
    try {
      const updated = await updateMemberMbti(mbtiType)
      setForm(toForm(updated))
      setMessage(`MBTI タイプを ${mbtiType} に更新しました。`)
    } catch (error) {
      if (error.status === 401) {
        navigate('/login')
      } else {
        setErrorMessage('MBTI タイプを更新できませんでした。')
      }
    }
  }

  async function handleDeleteHistory(id) {
    setMessage('')
    setErrorMessage('')
    try {
      await deleteDiagnosisHistory(id)
      setHistory((prev) => prev.filter((item) => item.id !== id))
    } catch (error) {
      if (error.status === 401) {
        navigate('/login')
      } else {
        setErrorMessage('診断履歴を削除できませんでした。')
      }
    }
  }

  // フォームで選択されている MBTI タイプの詳細（日本語名・説明）を取り出す
  const selectedType = findMbtiType(form.mbtiType)

  return (
    <>
      <Header loginId={loginId} />
      <main className="container">
        <h1>MBTI プロフィール</h1>
        <p>ログイン ID：{loginId}</p>

        {/* MBTI タイプが選ばれているときだけ、タイプの説明カードを表示する */}
        {selectedType && (
          <section className="mbti-card">
            <p className="mbti-card-title">
              {selectedType.code}：{selectedType.label}（{selectedType.group}グループ）
            </p>
            <p className="mbti-card-desc">{selectedType.description}</p>
          </section>
        )}

        <form onSubmit={handleSubmit}>
          <label>
            ニックネーム
            <input name="nickname" value={form.nickname} onChange={handleChange} maxLength={50} required />
          </label>
          <label>
            メールアドレス
            <input type="email" name="email" value={form.email} onChange={handleChange} required />
          </label>
          <label>
            MBTI タイプ
            <select name="mbtiType" value={form.mbtiType} onChange={handleChange} required>
              <option value="">選択してください</option>
              {MBTI_TYPES.map((type) => (
                <option key={type.code} value={type.code}>
                  {type.code}（{type.label}）
                </option>
              ))}
            </select>
          </label>
          <label>
            自己紹介（任意・200文字以内）
            <textarea
              name="bio"
              value={form.bio}
              onChange={handleChange}
              maxLength={200}
              rows={3}
              placeholder="好きなことや興味のある診断などを入力"
            />
          </label>
          {message && <p className="message">{message}</p>}
          {errorMessage && <p className="error">{errorMessage}</p>}
          <button type="submit">保存する</button>
        </form>

        <section className="history-section">
          <div className="menu-card-header">
            <h2>詳しい診断の履歴</h2>
            <Link to="/diagnosis/detail" className="btn-secondary">新しく診断する</Link>
          </div>
          {history.length === 0 ? (
            <p className="menu-card-desc">
              まだ詳しい診断の履歴がありません。「新しく診断する」から全20問の診断を試せます。
            </p>
          ) : (
            <ul className="history-list">
              {history.map((item) => {
                const info = findMbtiType(item.mbtiType)
                return (
                  <li key={item.id} className="history-item">
                    <div>
                      <strong>
                        {item.mbtiType}
                        {info ? `（${info.label}）` : ''}
                      </strong>
                      <div className="history-meta">
                        {new Date(item.createdAt).toLocaleString('ja-JP')} ／ E:{item.eiPercent}% S:{item.snPercent}% T:{item.tfPercent}% J:{item.jpPercent}%
                      </div>
                    </div>
                    <div className="action-row">
                      <button
                        type="button"
                        className="btn-secondary"
                        onClick={() => handleApplyHistory(item.mbtiType)}
                      >
                        反映
                      </button>
                      <button
                        type="button"
                        className="btn-secondary"
                        onClick={() => handleDeleteHistory(item.id)}
                      >
                        削除
                      </button>
                    </div>
                  </li>
                )
              })}
            </ul>
          )}
        </section>
      </main>
    </>
  )
}
