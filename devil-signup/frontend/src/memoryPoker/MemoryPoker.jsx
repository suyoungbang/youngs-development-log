import { useEffect, useReducer, useState } from 'react'
import { ApiError, attempt, reveal, startGame } from '../api/memoryPokerApi'
import { handRankLabel } from './cards'
import CookiePopup from './CookiePopup'
import { createState, gameReducer } from './gameReducer'
import PlayingCard from './PlayingCard'
import './MemoryPoker.css'

const DIFFICULTIES = [
  { value: 'EASY', name: '쉬움', description: '원페어 이상 만들기' },
  { value: 'NORMAL', name: '보통', description: '투페어 이상 + 공개 카드 1장 미리보기' },
  { value: 'HARD', name: '어려움', description: '투페어 이상 + 외우는 중 쿠키 팝업' },
]

/** 외우기 시작 후 쿠키 팝업이 뜨는 시각(초). 어려움과 보스에서만 뜬다 */
const COOKIE_POPUP_AT_SECONDS = 8
/** 서버 시계와 어긋나도 409가 나지 않게, 외우는 시간이 끝나고 조금 뒤에 공개 카드를 요청한다 */
const REVEAL_DELAY_MS = 500

export default function MemoryPoker({ onPass }) {
  const [game, setGame] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  async function handleStart(difficulty) {
    setLoading(true)
    setError(null)
    try {
      setGame(await startGame(difficulty))
    } catch (e) {
      setError(e.message)
    } finally {
      setLoading(false)
    }
  }

  if (!game) {
    return <DifficultySelect onSelect={handleStart} loading={loading} error={error} />
  }
  return (
    <MemoryPokerPlay
      key={game.gameId}
      game={game}
      cookiePopup={game.difficulty === 'HARD'}
      nextLabel="아이디 정하러 가기"
      onPass={() => onPass(game.gameId)}
      onRestart={() => setGame(null)}
    />
  )
}

/** 받은 게임 한 판을 진행한다. 보스에서도 그대로 쓴다. */
export function MemoryPokerPlay({ game, cookiePopup, nextLabel, onPass, onRestart }) {
  const [state, dispatch] = useReducer(gameReducer, game, createState)

  async function handleSubmit() {
    dispatch({ type: 'submit' })
    try {
      dispatch({ type: 'attempted', result: await attempt(state.gameId, state.selected) })
    } catch (e) {
      dispatch({ type: 'error', message: e.message })
    }
  }

  if (state.phase === 'memorizing') {
    return <Memorizing state={state} dispatch={dispatch} cookiePopup={cookiePopup} />
  }

  if (state.phase === 'passed' || state.phase === 'failed') {
    return <Result state={state} onRetry={onRestart} onNext={onPass} nextLabel={nextLabel} />
  }

  return <Picking state={state} dispatch={dispatch} onSubmit={handleSubmit} />
}

function DifficultySelect({ onSelect, loading, error }) {
  return (
    <section className="panel">
      <h2>1단계: 아이디 설정</h2>
      <p>
        아이디를 정하려면 먼저 악마의 기억력 시험을 통과해야 합니다. 카드 16장을 20초 동안 외운 뒤, 뒤집힌 카드 중 2장을 골라
        공개 카드 3장과 함께 족보를 만드세요. 기회는 3번입니다.
      </p>
      <div className="difficulty-list">
        {DIFFICULTIES.map((d) => (
          <button key={d.value} type="button" className="difficulty" onClick={() => onSelect(d.value)} disabled={loading}>
            <strong>{d.name}</strong>
            <span>{d.description}</span>
          </button>
        ))}
      </div>
      {error && <p className="error">{error}</p>}
    </section>
  )
}

function Memorizing({ state, dispatch, cookiePopup }) {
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
  const showCookie = cookiePopup && !cookieClosed && elapsedMs >= COOKIE_POPUP_AT_SECONDS * 1000

  return (
    <section className="panel">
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

function Result({ state, onRetry, onNext, nextLabel }) {
  const passed = state.phase === 'passed'
  const last = state.attempts.at(-1)
  return (
    <section className={`panel result ${passed ? 'passed' : 'failed'}`}>
      <h2>{passed ? '기억력 시험 통과' : '기억력 시험 실패'}</h2>
      <p>
        {passed
          ? `${handRankLabel(last.handRank)}! 악마가 마지못해 당신을 인정했습니다.`
          : '악마: "기억력이 그 정도면 영혼도 기억 못 하겠군요."'}
      </p>
      <AttemptHistory attempts={state.attempts} />
      <div className="result-buttons">
        {passed ? (
          <button type="button" className="submit" onClick={onNext}>{nextLabel}</button>
        ) : (
          <button type="button" className="submit" onClick={onRetry}>다시 도전</button>
        )}
      </div>
    </section>
  )
}
