import { useState } from 'react'
import './App.css'
import MemoryPoker from './memoryPoker/MemoryPoker'

const STEPS = ['본인 인증', '비밀번호 설정', '결제 수단 등록', '최종 가입']

export default function App() {
  const [step, setStep] = useState(0)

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
        {step > 0 && (
          <section className="panel">
            <h2>본인 인증 완료</h2>
            <p>다음 단계는 준비 중입니다.</p>
          </section>
        )}
      </main>
    </div>
  )
}
