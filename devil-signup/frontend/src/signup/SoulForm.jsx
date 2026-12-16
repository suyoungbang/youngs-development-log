import { useState } from 'react'
import { registerSoul } from '../api/signupApi'
import { DevilSays } from '../devil/Devil'
import './Signup.css'

/** 3단계를 통과하면 열리는 결제 수단 칸. 실제 결제 정보는 받지 않고 동의 체크만 한다. */
export default function SoulForm({ signupId, username, soulScaleGameId, onSaved }) {
  const [agreed, setAgreed] = useState(false)
  const [error, setError] = useState(null)
  const [saving, setSaving] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setSaving(true)
    setError(null)
    try {
      onSaved(await registerSoul(signupId, soulScaleGameId, agreed))
    } catch (e) {
      setError(e.message)
      setSaving(false)
    }
  }

  return (
    <section className="panel signup-form">
      <h2>결제 수단 등록</h2>
      <DevilSays>{username}님의 영혼 무게를 확인했어요. 결제 수단으로 등록하시겠어요?</DevilSays>
      <form onSubmit={handleSubmit}>
        <label className="agree">
          <input type="checkbox" checked={agreed} onChange={(e) => setAgreed(e.target.checked)} />
          영혼(21g)을 결제 수단으로 등록하는 것에 동의합니다
        </label>
        {error && <p className="error">{error}</p>}
        <button type="submit" className="submit" disabled={saving}>
          {saving ? '등록 중...' : '영혼 등록하고 다음 단계로'}
        </button>
      </form>
    </section>
  )
}
