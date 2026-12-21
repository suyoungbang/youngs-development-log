import { useEffect, useReducer, useState } from 'react'
import { ApiError, attempt, reveal, startGame } from '../api/memoryPokerApi'
import { DevilSays } from '../devil/Devil'
import GameGuide, { DifficultyPicker } from '../guide/GameGuide'
import { handRankLabel } from './cards'
import CookiePopup from './CookiePopup'
import { gameReducer, initialState } from './gameReducer'
import PlayingCard from './PlayingCard'
import './MemoryPoker.css'

const DIFFICULTIES = [
  { value: 'EASY', name: '쉬움', description: '원페어 이상이면 통과' },
  { value: 'NORMAL', name: '보통', description: '투페어 이상이면 통과. 외우는 동안 공개 카드 1장을 미리 보여준다' },
  { value: 'HARD', name: '어려움', description: '투페어 이상이면 통과. 외우는 중에 쿠키 팝업이 카드를 가린다' },
]

/** 어려움 난이도에서 외우기 시작 후 쿠키 팝업이 뜨는 시각(초) */
const COOKIE_POPUP_AT_SECONDS = 8
/** 서버 시계와 어긋나도 409가 나지 않게, 외우는 시간이 끝나고 조금 뒤에 공개 카드를 요청한다 */
const REVEAL_DELAY_MS = 500

export default function MemoryPoker({ onPass }) {
  const [state, dispatch] = useReducer(gameReducer, initialState)

  async function handleStart(difficulty) {
    dispatch({ type: 'start' })
    try {
      dispatch({ type: 'started', game: await startGame(difficulty) })
    } catch (e) {
      dispatch({ type: 'error', message: e.message })
    }
  }

  async function handleSubmit() {
    dispatch({ type: 'submit' })
    try {
      dispatch({ type: 'attempted', result: await attempt(state.gameId, state.selected) })
    } catch (e) {
      dispatch({ type: 'error', message: e.message })
    }
  }

  if (state.phase === 'select' || (state.phase === 'loading' && !state.error)) {
    return <DifficultySelect onSelect={handleStart} loading={state.phase === 'loading'} />
  }

  if (state.phase === 'loading' && state.error) {
    return <ErrorPanel message={state.error} onRetry={() => dispatch({ type: 'reset' })} />
  }

  if (state.phase === 'memorizing') {
    return <Memorizing state={state} dispatch={dispatch} />
  }

  if (state.phase === 'passed' || state.phase === 'failed') {
    return <Result state={state} onRetry={() => dispatch({ type: 'reset' })} onNext={() => onPass(state.gameId)} />
  }

  return <Picking state={state} dispatch={dispatch} onSubmit={handleSubmit} />
}

const STEPS = [
  <>카드 16장을 <b>20초</b> 동안 외웁니다. 같은 숫자가 어디 있는지 보는 게 요령입니다.</>,
  <>카드가 모두 뒤집히고, 새로운 <b>공개 카드 3장</b>이 나옵니다.</>,
  <>뒤집힌 카드 중 <b>2장</b>을 고릅니다. 공개 카드 3장과 합친 5장으로 족보를 만듭니다.</>,
  <>기회는 <b>3번</b>, 한 번만 성공하면 통과입니다. 틀리면 고른 2장은 앞면으로 남습니다.</>,
]

const EXAMPLE_PUBLIC = [
  { rank: 'SEVEN', suit: 'SPADES' },
  { rank: 'KING', suit: 'HEARTS' },
  { rank: 'TWO', suit: 'DIAMONDS' },
]
const EXAMPLE_PICKS = [
  { rank: 'SEVEN', suit: 'CLUBS' },
  { rank: 'KING', suit: 'CLUBS' },
]

/** 포커를 모르는 사람도 통과 조건을 알 수 있게 원페어와 투페어를 풀어 쓴다. */
function Example() {
  return (
    <>
      <ExampleCards label="공개 카드" cards={EXAMPLE_PUBLIC} />
      <ExampleCards label="내가 고른" cards={EXAMPLE_PICKS} />
      <p>7이 2장, K가 2장이라 <b>투페어</b>로 통과!</p>
      <p>
        <b>원페어</b>는 같은 숫자 2장, <b>투페어</b>는 그런 짝이 두 쌍입니다. 같은 숫자 3장(트리플)처럼 더 센 족보여도 통과합니다.
      </p>
    </>
  )
}

function ExampleCards({ label, cards }) {
  return (
    <div className="guide-row">
      <span className="guide-label">{label}</span>
      {cards.map((card) => (
        <PlayingCard key={card.rank + card.suit} card={card} disabled />
      ))}
    </div>
  )
}

function DifficultySelect({ onSelect, loading }) {
  return (
    <section className="panel">
      <GameGuide
        title="1단계: 아이디 설정"
        story="아이디를 만들고 싶다고요? 그럼 제 기억력 시험부터 통과하세요."
        steps={STEPS}
        example={<Example />}
      />
      <DifficultyPicker difficulties={DIFFICULTIES} onSelect={onSelect} loading={loading} />
    </section>
  )
}

function Memorizing({ state, dispatch }) {
  const [elapsedMs, setElapsedMs] = useState(0)
  const [cookieClosed, setCookieClosed] = useState(false)
  const totalMs = state.memorizeSeconds * 1000

  useEffect(() => {
    const startedAt = Date.now()
    const timer = setInterval(() => setElapsedMs(Date.now() - startedAt), 100)
    return () => clearInterval(timer)
  }, [])

  const timeUp = elapsedMs >= totalMs + REVEAL_DELAY_MS

  useEffect(() => {
    if (!timeUp) return
    let cancelled = false
    revealWithRetry(state.gameId)
      .then((body) => !cancelled && dispatch({ type: 'revealed', publicCards: body.publicCards }))
      .catch((e) => !cancelled && dispatch({ type: 'error', message: e.message }))
    return () => {
      cancelled = true
    }
  }, [timeUp, state.gameId, dispatch])

  const secondsLeft = Math.max(0, Math.ceil((totalMs - elapsedMs) / 1000))
  const showCookie = state.difficulty === 'HARD' && !cookieClosed && elapsedMs >= COOKIE_POPUP_AT_SECONDS * 1000

  return (
    <section className="panel">
      <DevilSays mood="hurry" compact>똑딱똑딱. 벌써 잊어버린 건 아니죠?</DevilSays>
      <div className="status-bar">
        <span>외우세요! 통과 조건: <b>{handRankLabel(state.target)} 이상</b></span>
        <span className={`countdown ${secondsLeft <= 5 ? 'urgent' : ''}`}>{secondsLeft}초</span>
      </div>
      {state.previewCard && (
        <div className="preview">
          미리보기 공개 카드: <PlayingCard card={state.previewCard} disabled />
        </div>
      )}
      <div className="board-wrapper">
        <div className="board">
          {state.cards.map((card, position) => (
            <PlayingCard key={position} card={card} disabled />
          ))}
        </div>
        {showCookie && <CookiePopup onClose={() => setCookieClosed(true)} />}
      </div>
      {state.error && <p className="error">{state.error}</p>}
    </section>
  )
}

/** 내 컴퓨터 시계가 서버보다 빨라서 409가 나면 한 번만 다시 요청한다. */
async function revealWithRetry(gameId) {
  try {
    return await reveal(gameId)
  } catch (e) {
    if (!(e instanceof ApiError) || e.status !== 409) throw e
    await new Promise((resolve) => setTimeout(resolve, 1000))
    return reveal(gameId)
  }
}

function Picking({ state, dispatch, onSubmit }) {
  const checking = state.phase === 'checking'
  return (
    <section className="panel">
      <div className="status-bar">
        <span>2장을 고르세요. 통과 조건: <b>{handRankLabel(state.target)} 이상</b></span>
        <span>남은 기회 <b>{state.remainingAttempts}</b>번</span>
      </div>
      <div className="public-cards">
        <span>공개 카드</span>
        {state.publicCards.map((card) => (
          <PlayingCard key={card.rank + card.suit} card={card} disabled />
        ))}
      </div>
      <div className="board">
        {state.cards.map((_, position) => (
          <PlayingCard
            key={position}
            card={state.opened[position]}
            selected={state.selected.includes(position)}
            disabled={checking || position in state.opened}
            onClick={() => dispatch({ type: 'toggle', position })}
          />
        ))}
      </div>
      <button type="button" className="submit" onClick={onSubmit} disabled={checking || state.selected.length !== 2}>
        {checking ? '악마가 확인 중...' : '이 2장으로 도전하기'}
      </button>
      <AttemptHistory attempts={state.attempts} />
      {state.error && <p className="error">{state.error}</p>}
    </section>
  )
}

function AttemptHistory({ attempts }) {
  if (attempts.length === 0) return null
  return (
    <ul className="attempts">
      {attempts.map((a) => (
        <li key={a.attemptNumber}>
          {a.attemptNumber}번째: {handRankLabel(a.handRank)} {a.passed ? '✅' : '❌'}
        </li>
      ))}
    </ul>
  )
}

function Result({ state, onRetry, onNext }) {
  const passed = state.phase === 'passed'
  const last = state.attempts.at(-1)
  return (
    <section className={`panel result ${passed ? 'passed' : 'failed'}`}>
      <h2>{passed ? '기억력 시험 통과' : '기억력 시험 실패'}</h2>
      <DevilSays mood={passed ? 'shock' : 'laugh'}>
        {passed
          ? `${handRankLabel(last.handRank)}? 어... 제 카드 훔쳐본 거 아니죠?`
          : '푸하하! 기억력이 그 정도면 영혼도 기억 못 하겠네요.'}
      </DevilSays>
      <AttemptHistory attempts={state.attempts} />
      <div className="result-buttons">
        {passed ? (
          <button type="button" className="submit" onClick={onNext}>아이디 정하러 가기</button>
        ) : (
          <button type="button" className="submit" onClick={onRetry}>다시 도전</button>
        )}
      </div>
    </section>
  )
}

function ErrorPanel({ message, onRetry }) {
  return (
    <section className="panel">
      <p className="error">{message}</p>
      <button type="button" className="submit" onClick={onRetry}>처음으로</button>
    </section>
  )
}
