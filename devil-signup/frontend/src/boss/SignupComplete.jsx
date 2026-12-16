import { DevilSays } from '../devil/Devil'
import { formatElapsed } from './bossRules'
import './BossBattle.css'

export default function SignupComplete({ result }) {
  return (
    <section className="panel result passed signup-complete">
      <h2>가입 완료</h2>
      <DevilSays mood="defeat">졌어요... 가입시켜 드릴게요. 그래도 탈퇴는 가입보다 조금 더 어려울 거예요!</DevilSays>
      <p>
        <b>{result.username}</b>님, 악마의 사이트에 오신 것을 환영합니다.
      </p>
      <dl>
        <dt>걸린 시간</dt>
        <dd>{formatElapsed(result.elapsedSeconds)}</dd>
        <dt>결제 수단</dt>
        <dd>영혼 21g</dd>
      </dl>
    </section>
  )
}
