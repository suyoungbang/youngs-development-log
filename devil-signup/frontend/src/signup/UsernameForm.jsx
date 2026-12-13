import { useState } from 'react'
import { createSignup } from '../api/signupApi'
import { usernameError } from './rules'
import './Signup.css'

/** 1단계를 통과하면 열리는 아이디 칸. 통과한 게임 번호를 같이 보낸다. */
export default function UsernameForm({ memoryPokerGameId, onSaved }) {
  const [username, setUsername] = useState('')
  const [error, setError] = useState(null)
  const [saving, setSaving] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    const ruleError = usernameError(username)
    if (ruleError) {
      setError(ruleError)
      return
    }
    setSaving(true)
    setError(null)
    try {
      onSaved(await createSignup(memoryPokerGameId, username))
    } catch (e) {
      setError(e.message)
      setSaving(false)
    }
  }

  return (
    <section className="panel signup-form">
      <h2>아이디 정하기</h2>
      <p>기억력 시험을 통과했습니다. 이제 아이디를 정할 수 있습니다.</p>
      <form onSubmit={handleSubmit}>
        <label>
          아이디
          <input
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            placeholder="영어 소문자와 숫자 4~12자"
            autoComplete="off"
            maxLength={12}
            autoFocus
          />
        </label>
        {error && <p className="error">{error}</p>}
        <button type="submit" className="submit" disabled={saving}>
          {saving ? '저장 중...' : '아이디 저장하고 다음 단계로'}
        </button>
      </form>
    </section>
  )
}
