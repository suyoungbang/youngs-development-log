import { useState } from 'react'
import './App.css'
import FormulaSignal from './formula/FormulaSignal'
import MemoryPoker from './memoryPoker/MemoryPoker'

const STEPS = ['본인 인증', '비밀번호 설정', '결제 수단 등록', '최종 가입']

/** 개발할 때만 주소에 ?step=2 처럼 붙여 원하는 단계부터 시작한다. */
function initialStep() {
  if (!import.meta.env.DEV) return 0
  const step = Number(new URLSearchParams(window.location.search).get('step'))
  return step >= 1 && step <= STEPS.length ? step - 1 : 0
}

export default function App() {
  const [step, setStep] = useState(initialStep)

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
      </header>

      <main className="app-main">
        {step === 0 && <MemoryPoker onPass={() => setStep(1)} />}
        {step === 1 && <FormulaSignal onPass={() => setStep(2)} />}
        {step > 1 && (
          <section className="panel">
            <h2>비밀번호 설정 완료</h2>
            <p>다음 단계는 준비 중입니다.</p>
          </section>
        )}
      </main>
    </div>
  )
}
