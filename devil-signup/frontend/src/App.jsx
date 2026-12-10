import { useState } from 'react'
import './App.css'
import FormulaSignal from './formula/FormulaSignal'
import MemoryPoker from './memoryPoker/MemoryPoker'
import PasswordForm from './signup/PasswordForm'
import SoulForm from './signup/SoulForm'
import UsernameForm from './signup/UsernameForm'
import SoulScale from './soulScale/SoulScale'

const STEPS = ['본인 인증', '비밀번호 설정', '결제 수단 등록', '최종 가입']

/**
 * 가입 흐름. 게임을 통과하면 입력칸이 열린다.
 * 게임 → 아이디 → 게임 → 비밀번호 → 게임 → 영혼 등록 → (보스 준비 중)
 */
const STAGE_TO_STEP = { memoryPoker: 0, username: 0, formula: 1, password: 1, soulScale: 2, soul: 2, final: 3 }

export default function App() {
  const [stage, setStage] = useState('memoryPoker')
  const [passedGameId, setPassedGameId] = useState(null)
  const [signup, setSignup] = useState(null)
  const step = STAGE_TO_STEP[stage]

  function passGame(nextStage) {
    return (gameId) => {
      setPassedGameId(gameId)
      setStage(nextStage)
    }
  }

  return (
    <div className="app">
      <header className="app-header">
        <h1>😈 악마의 사이트 회원가입</h1>
        <p className="app-tagline">문제는 공정합니다. 조작은 최악입니다.</p>
        <ol className="steps">
          {STEPS.map((name, index) => (
            <li key={name} className={index === step ? 'current' : index < step ? 'done' : ''}>
              {index + 1}. {name}
            </li>
          ))}
        </ol>
        {signup && <p className="app-signup">가입 신청서: <b>{signup.username}</b></p>}
      </header>

      <main className="app-main">
        {stage === 'memoryPoker' && <MemoryPoker onPass={passGame('username')} />}
        {stage === 'username' && (
          <UsernameForm
            memoryPokerGameId={passedGameId}
            onSaved={(saved) => {
              setSignup(saved)
              setStage('formula')
            }}
          />
        )}
        {stage === 'formula' && <FormulaSignal onPass={passGame('password')} />}
        {stage === 'password' && (
          <PasswordForm
            signupId={signup.signupId}
            username={signup.username}
            formulaGameId={passedGameId}
            onSaved={() => setStage('soulScale')}
          />
        )}
        {stage === 'soulScale' && <SoulScale onPass={passGame('soul')} />}
        {stage === 'soul' && (
          <SoulForm
            signupId={signup.signupId}
            username={signup.username}
            soulScaleGameId={passedGameId}
            onSaved={() => setStage('final')}
          />
        )}
        {stage === 'final' && (
          <section className="panel">
            <h2>결제 수단 등록 완료</h2>
            <p>마지막 관문인 보스는 준비 중입니다.</p>
          </section>
        )}
      </main>
    </div>
  )
}
