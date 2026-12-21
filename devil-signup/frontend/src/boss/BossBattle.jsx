import { useEffect, useState } from 'react'
import { attemptBoss, completeSignup, startBoss } from '../api/bossApi'
import { DevilSays } from '../devil/Devil'
import GameGuide from '../guide/GameGuide'
import CookiePopup from '../memoryPoker/CookiePopup'
import { attemptText, cardName, equationText, togglePick } from './bossRules'
import './BossBattle.css'

/** 외우기 시작 후 쿠키 팝업이 뜨는 시각(초) */
const COOKIE_POPUP_AT_SECONDS = 4

/**
 * 보스 "영혼 21g 계약". 앞의 세 게임을 하나로 합쳤다.
 * 카드를 외우고(메모리 포커), □+□+□=21을 완성하고(수식 신호등), 틀리면 합만 알려준다(영혼 저울).
 */
export default function BossBattle({ signupId, onCompleted }) {
  const [game, setGame] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  async function run(action) {
    setLoading(true)
    setError(null)
    try {
      await action()
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  const start = () => run(async () => setGame(await startBoss(signupId)))
  const complete = () => run(async () => onCompleted(await completeSignup(signupId)))

  if (!game) {
    return <Intro onStart={start} loading={loading} error={error} />
  }
  return (
    <>
      <Contract
        key={game.gameId}
        signupId={signupId}
        game={game}
        loading={loading}
        onComplete={complete}
        onRestart={start}
      />
      {error && <p className="error">{error}</p>}
    </>
  )
}

const STEPS = [
  <>1~9가 하나씩 적힌 카드 9장을 <b>10초</b> 동안 외웁니다. 카드마다 A~I 이름이 붙어 있습니다.</>,
  <>카드가 뒤집히면 3장을 골라 <b>□ + □ + □ = 21</b>을 완성합니다.</>,
  <>틀리면 저울이 고른 3장의 <b>합만</b> 알려줍니다. 카드는 다시 보여주지 않습니다.</>,
  <>기회는 <b>3번</b>입니다. 다 틀리면 새로 섞은 카드로 다시 합니다.</>,
]

const EXAMPLE = (
  <>
    <p>A, H, F를 골랐더니 <b>A + H + F = 18g (3g 부족)</b>이 나왔다면:</p>
    <p>셋 중 한 장을 3만큼 더 큰 카드로 바꾸면 21이 됩니다.</p>
  </>
)

function Intro({ onStart, loading, error }) {
  return (
    <section className="panel">
      <GameGuide
        title="👹 최종 가입: 영혼 21g 계약"
        story="마지막이에요. 지금까지 배운 걸 한 번에 보여주시죠."
        steps={STEPS}
        example={EXAMPLE}
      />
      <button type="button" className="submit" onClick={onStart} disabled={loading}>
        {loading ? '악마를 부르는 중...' : '보스에 도전하기'}
      </button>
      {error && <p className="error">{error}</p>}
    </section>
  )
}

/** 계약 한 판. 외우기 → 고르기 → 결과 */
function Contract({ signupId, game, loading, onComplete, onRestart }) {
  const { gameId, cards, memorizeSeconds, pickCount, target, maxAttempts } = game
  const [memorizing, setMemorizing] = useState(true)
  const [selected, setSelected] = useState([])
  const [attempts, setAttempts] = useState([])
  const [status, setStatus] = useState('PLAYING')
  const [checking, setChecking] = useState(false)
  const [message, setMessage] = useState(null)

  async function handleSubmit() {
    setChecking(true)
    setMessage(null)
    try {
      const response = await attemptBoss(signupId, gameId, selected)
      setAttempts([...attempts, { positions: selected, sum: response.sum }])
      setSelected([])
      setStatus(response.status)
    } catch (e) {
      setMessage(e.message)
    } finally {
      setChecking(false)
    }
  }

  if (memorizing) {
    return (
      <Memorizing cards={cards} memorizeSeconds={memorizeSeconds} target={target} onDone={() => setMemorizing(false)} />
    )
  }

  if (status !== 'PLAYING') {
    return (
      <Result
        passed={status === 'PASSED'}
        cards={cards}
        attempts={attempts}
        target={target}
        loading={loading}
        onComplete={onComplete}
        onRestart={onRestart}
      />
    )
  }

  return (
    <section className="panel">
      <div className="status-bar">
        <span>합이 <b>{target}</b>이 되는 카드 {pickCount}장을 고르세요</span>
        <span>남은 기회 <b>{maxAttempts - attempts.length}</b>번</span>
      </div>
      <p className="boss-equation">{equationText(selected, pickCount, target)}</p>
      <div className="boss-board">
        {cards.map((_, position) => (
          <BossCard
            key={position}
            position={position}
            selected={selected.includes(position)}
            disabled={checking}
            onClick={() => setSelected(togglePick(selected, position, pickCount))}
          />
        ))}
      </div>
      <button type="button" className="submit" onClick={handleSubmit} disabled={checking || selected.length !== pickCount}>
        {checking ? '저울이 흔들리는 중...' : '이 3장으로 계약하기'}
      </button>
      <AttemptLog attempts={attempts} target={target} />
      {message && <p className="error">{message}</p>}
    </section>
  )
}

function Memorizing({ cards, memorizeSeconds, target, onDone }) {
  const [elapsedMs, setElapsedMs] = useState(0)
  const [cookieClosed, setCookieClosed] = useState(false)

  useEffect(() => {
    const startedAt = Date.now()
    const timer = setInterval(() => setElapsedMs(Date.now() - startedAt), 100)
    return () => clearInterval(timer)
  }, [])

  const timeUp = elapsedMs >= memorizeSeconds * 1000

  useEffect(() => {
    if (timeUp) onDone()
  }, [timeUp, onDone])

  const secondsLeft = Math.max(0, Math.ceil(memorizeSeconds - elapsedMs / 1000))
  const showCookie = !cookieClosed && elapsedMs >= COOKIE_POPUP_AT_SECONDS * 1000

  return (
    <section className="panel">
      <DevilSays mood="hurry" compact>똑딱똑딱. 21이 되는 3장, 찾았어요?</DevilSays>
      <div className="status-bar">
        <span>외우세요! 합이 <b>{target}</b>이 되는 3장을 찾아 두세요</span>
        <span className={`countdown ${secondsLeft <= 3 ? 'urgent' : ''}`}>{secondsLeft}초</span>
      </div>
      <div className="board-wrapper">
        <OpenBoard cards={cards} />
        {showCookie && <CookiePopup onClose={() => setCookieClosed(true)} />}
      </div>
    </section>
  )
}

function OpenBoard({ cards }) {
  return (
    <div className="boss-board">
      {cards.map((number, position) => (
        <BossCard key={position} position={position} number={number} disabled />
      ))}
    </div>
  )
}

/** 카드 한 장. number가 없으면 뒷면을 보여준다. 이름(A~I)은 항상 보인다. */
function BossCard({ position, number, selected = false, disabled = false, onClick }) {
  const classes = ['boss-card', number ? 'open' : 'closed']
  if (selected) classes.push('selected')
  return (
    <button type="button" className={classes.join(' ')} onClick={onClick} disabled={disabled}>
      <span className="boss-card-name">{cardName(position)}</span>
      {number ?? '😈'}
    </button>
  )
}

function AttemptLog({ attempts, target }) {
  if (attempts.length === 0) return null
  return (
    <ul className="attempts">
      {attempts.map((attempt, index) => (
        <li key={index}>{attemptText(attempt, target)}</li>
      ))}
    </ul>
  )
}

function Result({ passed, cards, attempts, target, loading, onComplete, onRestart }) {
  return (
    <section className={`panel result ${passed ? 'passed' : 'failed'}`}>
      <h2>{passed ? '계약 성립' : '계약 실패'}</h2>
      <DevilSays mood={passed ? 'shock' : 'laugh'}>
        {passed
          ? '저, 정확히 21g... 계약이 성립해 버렸어요.'
          : '푸하하! 영혼 무게가 안 맞네요. 카드를 다시 섞어 드리죠.'}
      </DevilSays>
      <OpenBoard cards={cards} />
      <AttemptLog attempts={attempts} target={target} />
      <div className="result-buttons">
        {passed ? (
          <button type="button" className="submit" onClick={onComplete} disabled={loading}>가입 완료하기</button>
        ) : (
          <button type="button" className="submit" onClick={onRestart} disabled={loading}>다시 도전</button>
        )}
      </div>
    </section>
  )
}
