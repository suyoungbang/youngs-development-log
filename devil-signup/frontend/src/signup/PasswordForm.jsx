import { useState } from 'react'
import { setPassword } from '../api/signupApi'
import { passwordError } from './rules'
import { DevilSays } from '../devil/Devil'
import './Signup.css'

/** 2단계를 통과하면 열리는 비밀번호 칸 */
export default function PasswordForm({ signupId, username, formulaGameId, onSaved }) {
  const [password, setPasswordValue] = useState('')
  const [confirm, setConfirm] = useState('')
  const [error, setError] = useState(null)
  const [saving, setSaving] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    const ruleError = passwordError(password, confirm)
    if (ruleError) {
      setError(ruleError)
      return
    }
    setSaving(true)
    setError(null)
    try {
      onSaved(await setPassword(signupId, formulaGameId, password))
    } catch (e) {
      setError(e.message)
      setSaving(false)
    }
  }

  return (
    <section className="panel signup-form">
      <h2>비밀번호 정하기</h2>
      <DevilSays>{username}님, 제 비밀번호를 맞혔으니 이제 비밀번호를 정해도 좋아요.</DevilSays>
      <p className="signup-warning">⚠️ 실제로 쓰는 비밀번호는 넣지 마세요. 여기는 악마의 사이트입니다.</p>
      <form onSubmit={handleSubmit}>
        <label>
          비밀번호
          <input
            type="password"
            value={password}
            onChange={(e) => setPasswordValue(e.target.value)}
            placeholder="8~30자"
            autoComplete="new-password"
            autoFocus
          />
        </label>
        <label>
          비밀번호 확인
          <input
            type="password"
            value={confirm}
            onChange={(e) => setConfirm(e.target.value)}
            autoComplete="new-password"
          />
        </label>
        {error && <p className="error">{error}</p>}
        <button type="submit" className="submit" disabled={saving}>
          {saving ? '저장 중...' : '비밀번호 저장하고 다음 단계로'}
        </button>
      </form>
    </section>
  )
}
