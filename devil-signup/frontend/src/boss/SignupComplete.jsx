import { formatElapsed } from './bossRules'
import './BossBattle.css'

export default function SignupComplete({ result }) {
  return (
    <section className="panel result passed signup-complete">
      <h2>🎉 가입 완료</h2>
      <p>
        <b>{result.username}</b>님, 악마의 사이트에 오신 것을 환영합니다.
      </p>
      <dl>
        <dt>걸린 시간</dt>
        <dd>{formatElapsed(result.elapsedSeconds)}</dd>
        <dt>결제 수단</dt>
        <dd>영혼 21g</dd>
      </dl>
      <p>악마: &quot;축하합니다. 탈퇴는 가입보다 조금 더 어렵습니다.&quot;</p>
    </section>
  )
}
