import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { getAuthStatus } from '../api/auth.js'
import { getDiagnosisQuestions, submitDiagnosis } from '../api/diagnosis.js'
import { updateMemberMbti } from '../api/member.js'
import Header from '../components/Header.jsx'
import { findMbtiType } from '../data/mbtiTypes.js'

const CHOICES = [
  { value: 2, label: 'そう思う' },
  { value: 1, label: 'ややそう思う' },
  { value: -1, label: 'あまり思わない' },
  { value: -2, label: 'そう思わない' },
]

const AXIS_LABELS = [
  { key: 'eiPercent', left: 'E（外向）', right: 'I（内向）' },
  { key: 'snPercent', left: 'S（感覚）', right: 'N（直観）' },
  { key: 'tfPercent', left: 'T（思考）', right: 'F（感情）' },
  { key: 'jpPercent', left: 'J（判断）', right: 'P（知覚）' },
]

export default function DiagnosisPage({ mode }) {
  const isDetail = mode === 'detail'
  const [auth, setAuth] = useState({ checked: false, loggedIn: false, loginId: null })
  const [questions, setQuestions] = useState([])
  const [answers, setAnswers] = useState({})
  const [result, setResult] = useState(null)
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [errorMessage, setErrorMessage] = useState('')
  const [profileMessage, setProfileMessage] = useState('')

  useEffect(() => {
    let active = true

    async function load() {
      try {
        const status = await getAuthStatus()
        if (!active) return
        setAuth({ checked: true, loggedIn: status.loggedIn, loginId: status.loginId })

        if (isDetail && !status.loggedIn) {
          setQuestions([])
          setLoading(false)
          return
        }

        const loadedQuestions = await getDiagnosisQuestions(mode)
        if (!active) return
        setQuestions(loadedQuestions)
      } catch (error) {
        if (!active) return
        if (error.status === 401) {
          setAuth({ checked: true, loggedIn: false, loginId: null })
        } else {
          setErrorMessage('質問を読み込めませんでした。backend が起動しているか確認してください。')
        }
      } finally {
        if (active) setLoading(false)
      }
    }

    load()
    return () => {
      active = false
    }
  }, [mode, isDetail])

  function handleSelect(questionId, value) {
    setAnswers((prev) => ({ ...prev, [questionId]: value }))
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setErrorMessage('')
    setProfileMessage('')

    if (Object.keys(answers).length !== questions.length) {
      setErrorMessage('すべての質問に回答してください。')
      return
    }

    setSubmitting(true)
    try {
      const payload = questions.map((q) => ({
        questionId: q.id,
        score: answers[q.id],
      }))
      const diagnosed = await submitDiagnosis(mode, payload)
      setResult(diagnosed)
    } catch (error) {
      if (error.status === 401) {
        setAuth({ checked: true, loggedIn: false, loginId: null })
        setErrorMessage('ログインの有効期限が切れました。再度ログインしてください。')
      } else {
        setErrorMessage(`診断を実行できませんでした（${error.status ?? '通信エラー'}）。`)
      }
    } finally {
      setSubmitting(false)
    }
  }

  async function handleApplyProfile() {
    if (!result) return
    setProfileMessage('')
    try {
      await updateMemberMbti(result.mbtiType)
      setProfileMessage('マイページの MBTI タイプに反映しました。')
    } catch {
      setErrorMessage('プロフィールに反映できませんでした。')
    }
  }

  function handleRetry() {
    setResult(null)
    setAnswers({})
    setErrorMessage('')
    setProfileMessage('')
  }

  const answeredCount = Object.keys(answers).length
  const typeInfo = result ? findMbtiType(result.mbtiType) : null

  return (
    <>
      <Header
        loginId={auth.loginId}
        onLogout={() => setAuth({ checked: true, loggedIn: false, loginId: null })}
      />
      <main className="container">
        <h1>{isDetail ? '詳しい診断（全20問）' : 'かんたん診断（全12問）'}</h1>

        {loading && <p>読み込み中...</p>}

        {!loading && isDetail && !auth.loggedIn && (
          <section className="menu-card">
            <p>詳しい診断（全20問）はログイン会員専用です。</p>
            <p className="menu-card-desc">
              アカウントを登録またはログインすると、全20問の診断と結果の保存ができます。
            </p>
            <div className="action-row">
              <Link to="/register" state={{ from: '/diagnosis/detail' }} className="btn-primary">
                アカウント登録する
              </Link>
              <Link to="/login" state={{ from: '/diagnosis/detail' }} className="btn-secondary">
                ログイン
              </Link>
            </div>
            <p className="sub-links">
              ログイン不要の <Link to="/diagnosis/simple">かんたん診断（全12問）</Link> もお試しいただけます。
            </p>
          </section>
        )}

        {!loading && (!isDetail || auth.loggedIn) && !result && questions.length > 0 && (
          <form onSubmit={handleSubmit}>
            <p className="progress-text">
              回答済み：{answeredCount} / {questions.length} 問
            </p>

            {questions.map((q, index) => (
              <fieldset key={q.id} className="question-card">
                <legend className="question-title">
                  Q{index + 1}. {q.text}
                </legend>
                <div className="choice-group">
                  {CHOICES.map((choice) => (
                    <label key={choice.value} className="choice-option">
                      <input
                        type="radio"
                        name={`question-${q.id}`}
                        value={choice.value}
                        checked={answers[q.id] === choice.value}
                        onChange={() => handleSelect(q.id, choice.value)}
                      />
                      <span>{choice.label}</span>
                    </label>
                  ))}
                </div>
              </fieldset>
            ))}

            {errorMessage && <p className="error">{errorMessage}</p>}
            <div className="action-row">
              <button type="submit" disabled={submitting}>
                {submitting ? '診断中...' : '診断結果を見る'}
              </button>
              <Link to="/" className="btn-secondary">トップへ戻る</Link>
            </div>
          </form>
        )}

        {!loading && result && (
          <section className="result-section">
            <div className="mbti-card">
              <p className="mbti-card-title">
                診断結果：{result.mbtiType}
                {typeInfo ? `（${typeInfo.label}・${typeInfo.group}グループ）` : ''}
              </p>
              {typeInfo && <p className="mbti-card-desc">{typeInfo.description}</p>}
            </div>

            <div className="axis-list">
              {AXIS_LABELS.map((axis) => {
                const leftPercent = result[axis.key]
                const rightPercent = 100 - leftPercent
                return (
                  <div key={axis.key} className="axis-item">
                    <div className="axis-labels">
                      <span>{axis.left} {leftPercent}%</span>
                      <span>{axis.right} {rightPercent}%</span>
                    </div>
                    <div className="axis-bar">
                      <div className="axis-bar-fill" style={{ width: `${leftPercent}%` }} />
                    </div>
                  </div>
                )
              })}
            </div>

            {isDetail ? (
              <>
                <p className="message">診断結果をマイページに保存しました。</p>
                {profileMessage && <p className="message">{profileMessage}</p>}
                {errorMessage && <p className="error">{errorMessage}</p>}
                <div className="action-row">
                  <button type="button" onClick={handleApplyProfile}>
                    プロフィールに反映する
                  </button>
                  <Link to="/member" className="btn-secondary">マイページへ</Link>
                  <button type="button" onClick={handleRetry} className="btn-secondary">
                    もう一度診断する
                  </button>
                </div>
              </>
            ) : (
              <>
                {!auth.loggedIn && (
                  <p className="notice-text">
                    アカウント登録・ログインすると、全20問の詳しい診断と結果の保存ができます。
                  </p>
                )}
                <div className="action-row">
                  {auth.loggedIn ? (
                    <Link to="/diagnosis/detail" className="btn-primary">
                      詳しい診断（20問）も受ける
                    </Link>
                  ) : (
                    <Link to="/register" className="btn-primary">
                      アカウント登録して20問診断へ
                    </Link>
                  )}
                  <button type="button" onClick={handleRetry} className="btn-secondary">
                    もう一度診断する
                  </button>
                  <Link to="/" className="btn-secondary">トップへ戻る</Link>
                </div>
              </>
            )}
          </section>
        )}

        {!loading && errorMessage && !result && questions.length === 0 && (
          <p className="error">{errorMessage}</p>
        )}
      </main>
    </>
  )
}
